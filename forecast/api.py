"""Parking forecast service. The Java client sends one car park per request."""
import io
import numpy as np
import pandas as pd
from flask import Flask, request, Response
from prophet import Prophet

app = Flask(__name__)
app.config["MAX_CONTENT_LENGTH"] = 10 * 1024 * 1024
COLUMNS = ["ds", "yhat", "yhat_lower", "yhat_upper"]


def parse(stream):
    df = pd.read_csv(stream, header=None, dtype=str, encoding="utf-8-sig")
    df.columns = ["ds", "y"]
    df["ds"] = pd.to_datetime(df["ds"], format="%Y/%m/%d %H:%M", errors="raise")
    df["y"] = pd.to_numeric(df["y"], errors="raise")
    if df.isna().any().any() or not np.isfinite(df.y).all() or (df.y < 0).any():
        raise ValueError("invalid count")
    if len(df) < 2 or df.ds.duplicated().any() or (df.y % 1 != 0).any():
        raise ValueError("invalid series")
    return df.sort_values("ds").reset_index(drop=True)


def fit_model(df):
    model = Prophet(changepoint_prior_scale=0.15, interval_width=0.6,
                    growth="linear", changepoint_range=1)
    model.fit(df)
    return model


def forecast_frame(df):
    model = fit_model(df)
    future = model.make_future_dataframe(periods=720, freq="h", include_history=False)
    return model.predict(future)[COLUMNS]


@app.post("/forecast")
def forecast():
    if "file" not in request.files:
        return {"error": "missing multipart field file"}, 400
    try:
        df = parse(request.files["file"].stream)
    except (ValueError, OverflowError, UnicodeError, pd.errors.ParserError):
        return {"error": "expected unique YYYY/MM/DD HH:MM,count rows without a header"}, 400
    try:
        result = forecast_frame(df)
        expected = pd.date_range(df.ds.max(), periods=721, freq="h")[1:]
        if (list(result.columns) != COLUMNS or len(result) != 720
                or not (result.ds == expected).all()
                or not np.isfinite(result[COLUMNS[1:]].to_numpy()).all()
                or (result.yhat_lower > result.yhat_upper).any()):
            return {"error": "invalid prediction series"}, 422
    except (ValueError, OverflowError, FloatingPointError, RuntimeError):
        return {"error": "could not produce hourly predictions"}, 422
    body = io.StringIO()
    result.to_csv(body, sep="\t", index=False, lineterminator="\n",
                  date_format="%Y-%m-%d %H:%M:%S")
    return Response(body.getvalue(), mimetype="text/tab-separated-values",
                    headers={"Content-Disposition": "attachment; filename=forecast.tsv"})


if __name__ == "__main__":
    app.run(host="127.0.0.1", port=5000, debug=False)
