"""Build synthetic free-space counts for three fictional garages. No live DB access."""
from datetime import datetime, timedelta
from math import exp
from pathlib import Path
from random import Random

ROOT = Path(__file__).resolve().parents[1]
START = datetime(2024, 6, 1)
TOTALS = (120, 180, 240)


def samples(lot):
    rng = Random(20240601 + lot)
    total = TOTALS[lot - 1]
    for t in range(720):
        ds = START + timedelta(hours=t)
        peak = 12 + lot / 2
        amplitude = .62 if ds.weekday() < 5 else .39
        busy = .12 + amplitude * exp(-((ds.hour - peak) / 4.5)**2)
        available = round(total * (1 - busy) + rng.gauss(0, 2.5))
        yield ds, min(total, max(0, available))


def build():
    statements = ["-- Synthetic hourly free-space counts for demo garages 1 to 3.",
                  "-- Apply once to a new demo schema after 01 and 02.", "START TRANSACTION;"]
    for lot in range(1, 4):
        rows = list(samples(lot))
        values = [f"('{t:%Y-%m-%d %H:%M:%S}', {n}, {lot})" for t, n in rows]
        statements.extend(["INSERT INTO parking (\x60time\x60, capacity, parking_lot_id) VALUES",
                           ",\n".join(values) + ";"])
    statements.append("COMMIT;")
    path = ROOT / "database" / "03_history.sql"
    path.write_bytes(("\n".join(statements) + "\n").encode())
    out = ROOT / "forecast" / "sample.csv"
    out.write_bytes("".join(f"{t:%Y/%m/%d %H:%M},{n}\n" for t, n in samples(1)).encode())


if __name__ == "__main__":
    build()
