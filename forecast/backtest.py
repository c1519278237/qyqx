"""One fixed seven-day holdout on restored UCI 482 data. No imputation."""
import json
from pathlib import Path
import numpy as np
import pandas as pd
from api import fit_model

BASE = Path(__file__).resolve().parent
CUTOFF = pd.Timestamp("2016-12-13")
END = CUTOFF + pd.Timedelta(days=7)


def evaluate():
    raw = pd.read_csv(BASE.parent / "data" / "parking_clean.csv", parse_dates=["LastUpdated"])
    raw = raw.rename(columns={"LastUpdated": "ds", "Available": "y"})
    results, skipped = [], []
    for name, group in raw.groupby("SystemCodeNumber"):
        group = group.sort_values("ds")
        train = group[group.ds < CUTOFF][["ds", "y"]]
        test = group[(group.ds >= CUTOFF) & (group.ds < END)].copy()
        if len(train) < 2 or test.empty:
            skipped.append({"lot": name, "train": len(train), "test": len(test)})
            continue
        print(name, len(train), len(test), flush=True)
        model = fit_model(train)
        model.uncertainty_samples = 0  # Only evaluate point forecasts.
        test["prophet"] = model.predict(test[["ds"]]).yhat.to_numpy()
        test["last"] = train.y.iloc[-1]
        # For each test observation use the closest logged reading from one week
        # earlier (within 15 min, same garage, before cutoff) or the last value.
        week = pd.merge_asof(pd.DataFrame({"ds": test.ds - pd.Timedelta(days=7)}),
                             train, on="ds", direction="nearest",
                             tolerance=pd.Timedelta(minutes=15))
        test["week_available"] = week.y.notna().to_numpy()
        test["weekly"] = week.y.fillna(train.y.iloc[-1]).to_numpy()
        results.append(test)
    scores = pd.concat(results, ignore_index=True)
    def metrics(rows):
        return {k: round(float((rows[k] - rows.y).abs().mean()), 3)
                for k in ("prophet", "last", "weekly")}
    report = dict(cutoff=str(CUTOFF), end_exclusive=str(END), skipped=skipped,
                  lots=len(results), n=len(scores), weekly_hits=int(scores.week_available.sum()),
                  mae=metrics(scores), per_lot=[])
    for name, rows in scores.groupby("SystemCodeNumber"):
        report["per_lot"].append(dict(lot=name, n=len(rows), mae=metrics(rows)))
    # Publish complete predictions to allow independent re-calculation.
    cols = ["SystemCodeNumber", "ds", "Capacity", "y", "prophet", "last", "weekly", "week_available"]
    scores[cols].to_csv(BASE / "holdout.csv", index=False, float_format="%.6f", lineterminator="\n")
    (BASE / "metrics.json").write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print({k:v for k,v in report.items() if k != "per_lot"})


if __name__ == "__main__":
    evaluate()
