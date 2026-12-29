// pages/register/register.js
const request = require('../utils/request.js');

Page({
  data: {
    name: '',
    password: '',
    sex: 1
  },

  inputName(e) {
    this.setData({ name: e.detail.value });
  },

  inputPassword(e) {
    this.setData({ password: e.detail.value });
  },

  selectMale() {
    this.setData({ sex: 1 });
  },

  selectFemale() {
    this.setData({ sex: 0 });
  },

  register() {
    const { name, password, sex } = this.data;

    if (!name || !password) {
      wx.showToast({
        title: '请填写完整信息',
        icon: 'none'
      });
      return;
    }

    // 调用注册接口
    request.request('/user/register', 'POST', {
      name: name,
      password: password,
      sex: sex,
    }).then((res) => {
      if (res.code === 1) {
        // 登录成功后的操作，返回
        wx.navigateBack({
          delta: 1 // 返回页面数，1 表示返回上一级页面
        });
        wx.showToast({
          title: '注册成功！',
          icon: 'success',
          duration: 1000
        });
      } else {
        // 登录失败，提示错误信息
        wx.showToast({
          title: res.message || '注册失败',
          icon: 'none'
        });
      }
    }).catch((err) => {
      // 请求失败，提示错误信息
      wx.showToast({
        title: '注册请求失败',
        icon: 'none'
      });
    });
  }
})
