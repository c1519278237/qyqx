// pages/parkingPayment/parkingPayment.js
const request = require('../utils/request.js');

Page({
  data: {
    form: {
      plateNumber: '',
      parkingLot: '',
      duration: '',
      amount: '',
      coupon: '无优惠券',
      paymentMethod: 'wechat'
    },
    parkingLots: ['请选择停车场', '示例停车场 A', '示例停车场 B'],
    selectedParkingLotIndex: 0,
    coupons: ['无优惠券', '满50减10', '满30减5', '新人优惠券'],
    selectedCouponIndex: 0,
    paymentHistory: []
  },

  navigateBack() {
    wx.navigateBack();
  },

  bindPlateNumberInput(e) {
    this.setData({
      'form.plateNumber': e.detail.value
    });
  },

  bindParkingLotChange(e) {
    this.setData({
      selectedParkingLotIndex: e.detail.value,
      'form.parkingLot': this.data.parkingLots[e.detail.value]
    });
  },

  bindDurationInput(e) {
    this.setData({
      'form.duration': e.detail.value
    });
  },

  bindAmountInput(e) {
    this.setData({
      'form.amount': e.detail.value
    });
  },

  bindCouponChange(e) {
    this.setData({
      selectedCouponIndex: e.detail.value,
      'form.coupon': this.data.coupons[e.detail.value]
    });
  },

  bindPaymentMethodChange(e) {
    this.setData({
      'form.paymentMethod': e.detail.value
    });
  },

  formSubmit(e) {
    const form_data = e.detail.value;

    if (!form_data.plateNumber) {
      wx.showToast({
        title: '请填写车牌号',
        icon: 'none'
      });
      return;
    }

    if (this.data.selectedParkingLotIndex === 0) {
      wx.showToast({
        title: '请选择停车场',
        icon: 'none'
      });
      return;
    }

    if (!form_data.duration) {
      wx.showToast({
        title: '请填写停车时长',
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

    wx.showLoading({
      title: '支付中...'
    });

    setTimeout(() => {
      wx.hideLoading();
      wx.showToast({
        title: '支付成功',
        icon: 'success'
      });
      this.addPaymentHistory(form_data);
    }, 1500);
  },

  addPaymentHistory(form_data) {
    const newPayment = {
      plateNumber: form_data.plateNumber,
      parkingLot: this.data.form.parkingLot,
      time: new Date().toLocaleString(),
      amount: form_data.amount,
      status: '支付成功'
    };
    this.setData({
      paymentHistory: [newPayment, ...this.data.paymentHistory]
    });
  }
});
