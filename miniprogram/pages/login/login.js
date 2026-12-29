// pages/login/login.js
const request = require('../utils/request.js');

Page({
  data: {
    username: '',
    password: '',
    phone: '',
  },

  inputUsername(e) {
    this.setData({
      username: e.detail.value
    })
  },
  inputPassword(e) {
    this.setData({
      password: e.detail.value
    })
  },
  login() {
    // 在此处编写登录逻辑，可以调用后台接口进行验证
    const username = this.data.username;
    const password = this.data.password;
    const phone = this.data.phone;

    if (username && password) {
      // 发起登录请求
      request.request('/user/login', 'POST', {
        name: username,
        password: password,
        phone: phone,
      }).then((res) => {
        if (res.code === 1) {
          // 假设后端返回的数据中包含用户信息和token
          wx.setStorageSync('userInfo', res.data);
          wx.setStorageSync('token', res.data.token);
          wx.setStorageSync('isLogin', true);
          // 登录成功后的操作，返回
          wx.navigateBack({
            delta: 1 // 返回页面数，1 表示返回上一级页面
          });
          wx.showToast({
            title: '登录成功！',
            icon: 'success',
            duration: 1000
          });
        } else {
          // 登录失败，提示错误信息
          wx.showToast({
            title: res.message || '登录失败',
            icon: 'none'
          });
        }
      }).catch((err) => {
        // 请求失败，提示错误信息
        wx.showToast({
          title: '登录请求失败',
          icon: 'none'
        });
      });
    } else {
      // 输入不完整，提示用户
      wx.showToast({
        title: '用户名或密码不能为空',
        icon: 'none'
      });
    }
  },
  register(){
    wx.navigateTo({
      url: '/pages/register/register',
    })
  }
});
