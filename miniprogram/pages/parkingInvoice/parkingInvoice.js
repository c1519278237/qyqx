// pages/parkingInvoice/parkingInvoice.js
const request = require('../utils/request.js');

Page({
  data: {
    invoiceTypes: ['个人', '企业'],
    selectedTypeIndex: 0,
    form: {
      type: '个人',
      title: '',
      taxId: '',
      amount: '',
      method: 'email',
      email: ''
    }
  },

  navigateBack() {
    wx.navigateBack();
  },

  bindTypeChange(e) {
    this.setData({
      selectedTypeIndex: e.detail.value,
      'form.type': e.detail.value === '0' ? '个人' : '企业'
    });
  },

  bindTitleInput(e) {
    this.setData({
      'form.title': e.detail.value
    });
  },

  bindTaxIdInput(e) {
    this.setData({
      'form.taxId': e.detail.value
    });
  },

  bindAmountInput(e) {
    this.setData({
      'form.amount': e.detail.value
    });
  },

  bindMethodChange(e) {
    this.setData({
      'form.method': e.detail.value
    });
  },

  bindEmailInput(e) {
    this.setData({
      'form.email': e.detail.value
    });
  },

  formSubmit(e) {
    const form_data = e.detail.value;

    if (!form_data.title) {
      wx.showToast({
        title: '请填写发票抬头',
        icon: 'none'
      });
      return;
    }

    if (this.data.selectedTypeIndex === 1 && !form_data.taxId) {
      wx.showToast({
        title: '请填写纳税人识别号',
        icon: 'none'
      });
      return;
    }

    if (!form_data.amount) {
      wx.showToast({
        title: '请填写金额',
        icon: 'none'
      });
      return;
    }

    if (this.data.form.method === 'email' && !form_data.email) {
      wx.showToast({
        title: '请填写邮箱地址',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({
      title: '提交中...'
    });

    setTimeout(() => {
      wx.hideLoading();
      wx.showToast({
        title: '提交成功',
        icon: 'success'
      });
    }, 1500);
  }
});
