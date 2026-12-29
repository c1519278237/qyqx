// pages/monthlyCard/monthlyCard.js
const request = require('../utils/request.js');

Page({
  data: {
    form: {
      plateNumber: '',
      phone: '',
      startDate: '',
      duration: 1
    },
    durationOptions: [1, 2, 3, 6, 12],
    selectedDurationIndex: 0,
    monthlyPrice: 299,
    purchaseHistory: []
  },

  onLoad() {
    const startDate = new Date();
    startDate.setDate(startDate.getDate() + 1);
    this.setData({
      'form.startDate': startDate.toISOString().split('T')[0]
    });
  },

  // 返回上一页
  navigateBack() {
    wx.navigateBack();
  },

  // 车牌号输入
  bindPlateNumberInput(e) {
    this.setData({
      'form.plateNumber': e.detail.value
    });
  },

  // 联系电话输入
  bindPhoneInput(e) {
    this.setData({
      'form.phone': e.detail.value
    });
  },

  // 开始日期选择
  bindStartDateChange(e) {
    this.setData({
      'form.startDate': e.detail.value
    });
  },

  // 购买时长选择
  bindDurationChange(e) {
    this.setData({
      selectedDurationIndex: e.detail.value,
      'form.duration': this.data.durationOptions[e.detail.value]
    });
  },

  // 计算总金额
  calculateTotalAmount() {
    return this.data.monthlyPrice * this.data.form.duration;
  },

  // 表单提交
  formSubmit(e) {
    const form_data = e.detail.value;

    // 表单验证
    if (!form_data.plateNumber) {
      wx.showToast({
        title: '请填写车牌号',
        icon: 'none'
      });
      return;
    }

    if (!form_data.phone) {
      wx.showToast({
        title: '请填写联系电话',
        icon: 'none'
      });
      return;
    }

    if (!form_data.startDate) {
      wx.showToast({
        title: '请选择开始日期',
        icon: 'none'
      });
      return;
    }

    // 计算结束日期
    const startDate = new Date(form_data.startDate);
    startDate.setMonth(startDate.getMonth() + this.data.form.duration);
    const endDate = new Date(startDate);
    endDate.setDate(endDate.getDate() - 1);

    // 模拟提交
    wx.showLoading({
      title: '提交中...'
    });

    setTimeout(() => {
      wx.hideLoading();
      wx.showToast({
        title: '提交成功',
        icon: 'success'
      });
      this.addPurchaseHistory(form_data, endDate);
    }, 1500);
  },

  // 添加购买记录
  addPurchaseHistory(form_data, endDate) {
    const newPurchase = {
      plateNumber: form_data.plateNumber,
      startDate: form_data.startDate,
      endDate: endDate.toISOString().split('T')[0],
      totalAmount: this.calculateTotalAmount(),
      status: '有效'
    };
    this.setData({
      purchaseHistory: [newPurchase, ...this.data.purchaseHistory]
    });
  }
});
