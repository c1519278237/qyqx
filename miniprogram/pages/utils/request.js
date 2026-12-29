// utils/request.js
const BASE_URL = 'http://127.0.0.1:8080';

// 统一的请求方法
function request(url, method = 'GET', data = {}, header = {}) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: BASE_URL + url, // 拼接完整的接口地址
      method: method,
      data: data,
      header: {
        'Content-Type': 'application/json',
        ...header // 合并自定义header
      },
      success: (res) => {
        if (res.statusCode === 200) {
          resolve(res.data);
        } else {
          reject(new Error('请求失败，状态码: ' + res.statusCode));
        }
      },
      fail: (err) => {
        reject(err);
      }
    });
  });
}

// 导出公共方法
module.exports = {
  BASE_URL,
  request: request
};
