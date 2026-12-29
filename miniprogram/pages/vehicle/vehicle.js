const { BASE_URL } = require('../utils/request.js');
// pages/vehicle/vehicle.js
Page({

  /**
   * 页面的初始数据
   */
  data: {
    carList: [
      {
        parkingLotId: '',
        licensePlate: '',
        entryTime: '',
        totalCost: 0
      },
    ]
      // 添加更多车辆信息...

  },
  edit: function (e) {
  },

  // 获取车辆信息的方法
  getCarList: function () {
    let token = wx.getStorageSync('token');        // 获取 token
    let that = this;  // 保存当前页面对象的引用

    // 发起网络请求
    wx.request({
      url: BASE_URL + '/admin/parkingRecords/listAll',
      method: 'GET',  // 请求方法为GET
      header: {
        'content-type': 'application/json', // 根据后端要求设置合适的 content-type
        token: token || ''
      },
      success: function (res) {
        // 更新页面数据，将获取到的车辆信息存入 carList 中
        that.setData({
          carList: res.data.data.list // 假设后端返回的车辆信息在 res.data.data 中
        });
      },
      fail: function (error) {
        // 可以根据业务需求处理请求失败的情况，比如弹窗提示用户或者重新尝试请求等
      }
    });
  },

  search(e) {
    // 搜索逻辑，根据输入的内容过滤车辆列表
    const keyword = e.detail.value.trim().toLowerCase();
    const filteredCarList = this.data.carList.filter(item => {
      return item.parkingLotId.toString().toLowerCase().includes(keyword) || item.licensePlate.toString().toLowerCase().includes(keyword);
    });
    this.setData({
      carList: filteredCarList
    });
  },



  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.getCarList();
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
})
