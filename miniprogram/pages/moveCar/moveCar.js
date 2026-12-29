// pages/moveCar/moveCar.js
const request = require('../utils/request.js');

Page({
  data: {
    provinces: ['京', '津', '沪', '渝', '冀', '豫', '云', '辽', '黑', '湘', '皖', '鲁', '新', '苏', '浙', '赣', '鄂', '桂', '甘', '晋', '蒙', '陕', '吉', '闽', '贵', '粤', '青', '藏', '川', '宁', '琼'],
    selectedProvince: '云',
    carNumber: ''
  },

  // 返回上一页
  navigateBack() {
    wx.navigateBack();
  },

  // 选择车牌号省份
  bindProvinceChange(e) {
    this.setData({
      selectedProvince: this.data.provinces[e.detail.value]
    });
  },

  // 输入车牌号
  bindCarNumberInput(e) {
    const carNumber = e.detail.value;
    this.setData({
      carNumber
    });

    // 实时验证车牌号格式
    const isValid = this.validateLicensePlate(carNumber);
    if (!isValid) {
      wx.showToast({
        title: '车牌号格式不正确',
        icon: 'none'
      });
    }
  },

  // 验证车牌号格式
  validateLicensePlate(licensePlate) {
    // 车牌号主体部分的正则表达式（1到7位字母或数字）
    const regex = /^[A-Za-z0-9]{1,7}$/;
    return regex.test(licensePlate);
  },

  // 表单提交
  formSubmit(e) {
    const form_data = e.detail.value;
    const licensePlate = `${this.data.selectedProvince}${this.data.carNumber}`;

    // 验证车牌号格式
    if (!this.validateLicensePlate(this.data.carNumber)) {
      wx.showToast({
        title: '车牌号格式不正确',
        icon: 'none'
      });
      return;
    }

    // 继续处理表单提交逻辑
    wx.showToast({
      title: '提交成功',
      icon: 'success'
    });
  },

  // 拨打电话
  makePhoneCall() {
    wx.showToast({ title: '演示版未配置联系电话', icon: 'none' });
  },

  // 发送微信消息
  sendWechatMessage() {
    wx.showToast({
      title: '微信通知功能开发中',
      icon: 'none'
    });
  },

  // 发送短信
  sendSms() {
    wx.showToast({
      title: '短信通知功能开发中',
      icon: 'none'
    });
  },

  // 免费领取挪车码
  getFreeMoveCode() {
    wx.showToast({
      title: '免费领取功能开发中',
      icon: 'none'
    });
  }
});
