// The API reports local wall-clock times. Avoid parsing SQL dates as UTC.
function displayTime(value) {
  const parts = typeof value === 'string' &&
    value.match(/^(\d{4}-\d{2}-\d{2})[ T](\d{2}:\d{2})(?::\d{2}(?:\.\d+)?)?$/);
  return parts ? parts[1] + ' ' + parts[2] : '暂无';
}

function count(value, total) {
  if (!Number.isInteger(value)) return '暂无';
  if (value < 0 || (Number.isInteger(total) && total >= 0 && value > total)) return '越界';
  return value;
}

function toForecastView(item) {
  const lot = item.parkingLot || {};
  const rating = typeof lot.rating === 'string' && lot.rating.trim()
    ? Number(lot.rating) : lot.rating;
  return {
    id: item.id,
    parkingLot: lot,
    forecastTime: displayTime(item.ds),
    predicted: count(item.yhat, lot.total),
    recorded: count(lot.leftNum, lot.total),
    capacity: count(lot.total),
    recordedAt: displayTime(lot.updateTime),
    position: Number.isFinite(item.probability) ? item.probability.toFixed(3) : '暂无',
    rating: Number.isFinite(rating) && rating >= 0 && rating <= 5 ? rating : '暂无'
  };
}

module.exports = { toForecastView };
