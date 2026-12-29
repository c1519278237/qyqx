// pages/mycar/mycar.js
const request = require('../utils/request.js');

Page({
  data: {
    vehicles: [] // 假设这里存储用户车辆信息
  },

  //跳转车辆审核
  navigateToVehicleAudit: function () {
    wx.navigateTo({
      url: '/pages/vehicleAudit/vehicleAudit',
    });
  },

  // 获取用户车辆信息
  getUserVehicles() {
    request.request('/user/vehicles').then((res) => {
      if (res.code === 1) {
        this.setData({
          vehicles: res.data
        });
      }
    }).catch((err) => {
    });
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.getUserVehicles();
  },

  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady() {

  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {

  },

  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide() {

  },

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload() {

  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {

  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {

  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage() {

  }
});
