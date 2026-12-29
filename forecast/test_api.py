from io import BytesIO
from pathlib import Path
import pandas as pd
import pytest
from api import app, COLUMNS
from demo import samples, TOTALS


@pytest.mark.parametrize("bad", [b"", b"ds,y\n", b"2024/01/01 12:00,0\n" * 2,
                                 b"2024/01/01 12:00,-1\n2024/01/01 13:00,20\n",
                                 b"2024/01/01 12:00,nan\n2024/01/01 13:00,20\n"])
def test_invalid(bad):
    client = app.test_client()
    assert client.post("/forecast").status_code == 400
    assert client.post("/forecast", data={"file": (BytesIO(bad), "test.csv")}).status_code == 400


def test_seed():
    for lot, total in enumerate(TOTALS, 1):
        rows = list(samples(lot))
        assert len(rows) == len(dict(rows)) == 720
        assert all(0 <= n <= total for _, n in rows)


def test_forecast():
    client = app.test_client()
    with Path(__file__).with_name("sample.csv").open("rb") as src:
        response = client.post("/forecast", data={"file": (src, "data.csv")})
    assert response.status_code == 200
    frame = pd.read_csv(BytesIO(response.data), sep="\t", parse_dates=["ds"])
    assert list(frame.columns) == COLUMNS
    assert len(frame) == 720 and not frame.isna().any().any()
    assert (frame.ds == pd.date_range("2024-07-01", periods=720, freq="h")).all()
    assert (frame.yhat_lower <= frame.yhat_upper).all()
