// pages/personalInfo/personalInfo.js
const request = require('../utils/request.js');

Page({
  /**
   * 页面的初始数据
   */
  data: {
    user: { avatar: '', name: '', phone: '', company: '', gender: '', birthday: '' }
  },

  // 退出登录
  logout: function () {
    wx.setStorageSync('isLogin', false);
    wx.removeStorageSync('username');
    wx.removeStorageSync('token');

    wx.navigateBack({
      delta: 1
    });

    wx.showToast({
      title: '退出登录成功',
      icon: 'success'
    });
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo) {
      this.setData({
        'user.name': userInfo.name,
        'user.phone': userInfo.phone,
        'user.company': userInfo.company,
        'user.gender': userInfo.gender,
        'user.birthday': userInfo.birthday
      });
    }
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {},

  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady() {},

  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide() {},

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload() {},

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {},

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {},

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage() {}
});
