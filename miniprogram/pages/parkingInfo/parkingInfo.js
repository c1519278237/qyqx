// pages/parkingInfo/parkingInfo.js
const request = require('../utils/request.js');

Page({
  data: {
    garageInfo: {},
    garageImage: ''
  },
  onLoad: function (e) {
    const garageInfo = JSON.parse(e.parkingInfo);
    this.setData({
      garageInfo: garageInfo.parking.parkingLot
    });
  },
  reserve: function(){
    wx.showToast({
      title: '预约成功！',
      icon: 'success',
      duration: 1000
    });
  },
  onShow: function () {}
});
