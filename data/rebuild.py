"""Rebuild the Parking Birmingham derivative. Python 3.10+, standard library only."""
import argparse
from collections import Counter, defaultdict
from datetime import datetime
import csv
from hashlib import sha256
from io import BytesIO, StringIO, TextIOWrapper
from pathlib import Path
from urllib.request import urlopen
from zipfile import ZipFile

BASE = Path(__file__).resolve().parent
URL = "https://archive.ics.uci.edu/static/public/482/parking+birmingham.zip"
ZIP_SHA = "af7d1b1b5bb85aa6cbf0e5212d06e76470a7fbe6c42c86ea01bf4c36d3a56ad8"
CSV_SHA = "f1e28b9c697769a1a05cd20148241b60b1a73fee4907611163efc6fd9d12770a"
TIME = "%Y-%m-%d %H:%M:%S"
HEADER = ["SystemCodeNumber", "LastUpdated", "Capacity", "Occupancy", "Available"]


def verified(data, digest):
    if sha256(data).hexdigest() != digest:
        raise ValueError("Checksum mismatch; check the source before rebuilding.")
    return data


def source(download):
    path = BASE / "uci482.zip"
    if download:
        with urlopen(URL, timeout=45) as response:
            payload = verified(response.read(2_000_000), ZIP_SHA)
        path.write_bytes(payload)
    else:
        payload = verified(path.read_bytes(), ZIP_SHA)
    with ZipFile(BytesIO(payload)) as archive:
        data = verified(archive.read("dataset.csv"), CSV_SHA)
    reader = csv.DictReader(StringIO(data.decode("utf-8-sig")))
    if reader.fieldnames != ["SystemCodeNumber", "Capacity", "Occupancy", "LastUpdated"]:
        raise ValueError("Unexpected UCI schema")
    for r in reader:
        yield (r["SystemCodeNumber"], datetime.strptime(r["LastUpdated"], TIME),
               int(r["Capacity"]), int(r["Occupancy"]))


def compare_legacy(rows, path):
    # Read only the 30 named aggregate series, never extract user archive paths.
    expected = Counter((site, t.replace(second=0), occ) for site, t, _, occ in rows)
    observed = Counter()
    with ZipFile(path) as outer:
        member = outer.getinfo("qyqx/fbprophet/pythonProject7 (2).zip")
        if member.file_size > 50_000_000:
            raise ValueError("Unexpected nested archive size")
        nested = outer.read(member)
    with ZipFile(BytesIO(nested)) as archive:
        for site in sorted({r[0] for r in rows}):
            entry = archive.getinfo(f"pythonProject7/车库信息/车库信息/{site}.csv")
            if entry.file_size > 1_000_000:
                raise ValueError("Unexpected legacy series size")
            with archive.open(entry) as stream:
                for i, fields in enumerate(csv.reader(TextIOWrapper(stream, encoding="utf-8-sig"))):
                    if i == 0 and fields == ["LastUpdated", "Occupancy"]:
                        continue
                    stamp, count = fields
                    observed[site, datetime.strptime(stamp, "%Y/%m/%d %H:%M"), int(count)] += 1
    print("Legacy rows:", observed.total(), "matched:", (expected & observed).total(),
          "legacy only:", (observed - expected).total(), "UCI only:", (expected - observed).total())


def clean(rows):
    groups = defaultdict(set)
    for site, t, capacity, count in rows:
        groups[site, t].add((capacity, count))
    rejected = Counter()
    output = []
    for (site, t), values in sorted(groups.items()):
        if len(values) != 1:
            rejected["conflicting keys"] += 1
            continue
        capacity, count = next(iter(values))
        if capacity <= 0:
            rejected["nonpositive capacity"] += 1
        elif count < 0:
            rejected["negative"] += 1
        elif count > capacity:
            rejected["overflow"] += 1
        else:
            output.append((site, t.strftime(TIME), capacity, count, capacity - count))
    print("UCI rows:", len(rows), "identical duplicates:", len(rows) - len(set(rows)),
          "rejected keys:", dict(rejected), "clean rows:", len(output))
    return output


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--download", action="store_true", help="Refresh pinned UCI ZIP over HTTPS")
    parser.add_argument("--compare-legacy", type=Path, metavar="QYQX_ZIP",
                        help="Optional local comparison only; does not affect output")
    args = parser.parse_args()
    rows = list(source(args.download))
    if args.compare_legacy:
        compare_legacy(rows, args.compare_legacy)
    output = clean(rows)
    stream = StringIO(newline="")
    writer = csv.writer(stream, lineterminator="\n")
    writer.writerow(HEADER)
    writer.writerows(output)
    data = stream.getvalue().encode("utf-8")
    (BASE / "parking_clean.csv").write_bytes(data)
    print("parking_clean.csv SHA-256:", sha256(data).hexdigest())


if __name__ == "__main__":
    main()
