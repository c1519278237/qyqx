const test = require('node:test');
const assert = require('node:assert/strict');
const { toForecastView } = require('../pages/parkingList/forecast-view.js');
const sample = require('../../forecast/example-response.json');

test('联调样例分别保留预测、记录、容量及各自的时间', () => {
  assert.equal(sample.length, 3);
  for (const row of sample) {
    const view = toForecastView(row);
    assert.equal(view.predicted, row.yhat);
    assert.equal(view.recorded, row.parkingLot.leftNum);
    assert.equal(view.capacity, row.parkingLot.total);
    assert.equal(view.position, row.probability.toFixed(3));
    assert.equal(view.forecastTime, row.ds.slice(0, 16));
    assert.equal(view.recordedAt, row.parkingLot.updateTime.slice(0, 16));
    assert.equal(view.rating, '暂无');
  }
});

test('零值、缺失与越界分别处理；不会用历史余位填充预测', () => {
  const map = (yhat, rating) => toForecastView({
    yhat, probability: 0, parkingLot: {total: 10, leftNum: 0, rating}
  });
  assert.equal(map(0).predicted, 0);
  assert.equal(map(10).predicted, 10);
  assert.equal(map(10).recorded, 0);
  assert.equal(map(10).position, '0.000');
  for (const value of [-1, 11]) assert.equal(map(value).predicted, '越界');
  for (const value of [null, undefined, NaN, '']) {
    assert.equal(map(value, value).predicted, '暂无');
    assert.equal(map(value, value).rating, '暂无');
  }
  assert.equal(map(1, 0).rating, 0);
  assert.equal(map(1, 4.2).rating, 4.2);
  assert.equal(toForecastView({}).position, '暂无');
});

test('页面只发送两种有效排序，使用本地请求替身', async () => {
  const calls = [];
  const api = require('../pages/utils/request.js');
  const original = api.request;
  const originalPage = global.Page;
  let page;
  try {
    global.Page = definition => { page = definition; };
    api.request = async (url, method, params) => {
      calls.push({url, method, params});
      return {code: 1, data: {list: sample, total: sample.length}};
    };
    require('../pages/parkingList/parkingList.js');
    page.setData = (values, next) => {
      Object.assign(page.data, values);
      if (next) next();
    };
    page.setData({endStation: '演示园区', startTime: '2024-07-01 09:00:00'});
    assert.equal(page.data.radio, 'time_priority');
    for (const item of page.data.items) await page.fetchParkingList(item.name);
    for (const name of ['fast_parking', 'distance_priority']) await page.fetchParkingList(name);
    assert.deepEqual(calls.map(call => call.params.sortType), ['1', '3']);
    assert.deepEqual(calls[0], {
      url: '/forecast/resultAndSort', method: 'GET',
      params: {location: '演示园区', arrivalTime: '2024-07-01 09:00:00', sortType: '1', page: '1', pageSize: '10'}
    });
    assert.deepEqual(page.data.parkingList, sample.map(toForecastView));
    assert.equal(page.data.isNoMore, true);
    page.setData({pageSize: 2, isNoMore: false});
    const attempts = [];
    api.request = async (_, __, params) => {
      attempts.push(params.page);
      if (attempts.length === 2) return {code: 0};
      return {code: 1, data: {list: sample.slice(0, 2), total: 4}};
    };
    await page.fetchParkingList('time_priority');
    await page.onReachBottom();
    assert.equal(page.data.loadFailed, true);
    assert.equal(page.data.pageNum, 1);
    assert.equal(page.data.parkingList.length, 2);
    await page.loadNext();
    await page.onReachBottom();
    assert.deepEqual(attempts, ['1', '2', '2']);
    assert.equal(page.data.parkingList.length, 4);
    assert.equal(page.data.isNoMore, true);
    assert.equal(page.data.loadFailed, false);
  } finally {
    api.request = original;
    if (originalPage === undefined) delete global.Page;
    else global.Page = originalPage;
  }
});
