// pages/feedback/feedback.js
const request = require('../utils/request.js');

Page({
  data: {
    feedbackText: "", // 用于存储用户输入的反馈信息
  },
  inputFeedback: function (e) {
    this.setData({
      feedbackText: e.detail.value,
    });
  },
  submitFeedback: function () {
    const feedback = this.data.feedbackText;

    if (feedback) {
      // 发送 POST 请求到后端接口
      let userInfo = wx.getStorageSync('userInfo');  // 获取 userInfo
      let token = wx.getStorageSync('token');        // 获取 token
      let isLogin = wx.getStorageSync('isLogin');    // 获取 isLogin

      // 如果数据存在，则可以使用它们进行后续操作
      if (userInfo && token && isLogin) {

        request.request('/user/feedback/create/', 'POST', {
          message: feedback,
          userId: userInfo.id,
        }, {
          'token': token
        }).then((res) => {
          wx.showToast({
            title: '反馈已提交',
            icon: 'success',
            duration: 1000
          });

          // 提交成功后清空 feedbackText
          this.setData({
            feedbackText: ''
          });
        }).catch((err) => {
          wx.showToast({
            title: '提交失败，请重试',
            icon: 'none',
            duration: 1000
          });
        });

      } else {
        wx.showToast({
          title: '登录信息丢失，请重新登录',
          icon: 'none',
          duration: 1000
        });
      }

    } else {
      wx.showToast({
        title: '请填写反馈信息',
        icon: 'none',
        duration: 1000
      });
    }
  },
  onLoad: function (options) {
    // 页面初始化 options为页面跳转所带来的参数
  },
  onReady: function () {
    // 页面渲染完成
  },
  onShow: function () {
    // 页面显示
  },
  onHide: function () {
    // 页面隐藏
  },
  onUnload: function () {
    // 页面关闭
  }
});
