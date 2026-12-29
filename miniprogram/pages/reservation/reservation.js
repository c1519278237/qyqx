// pages/reservation/reservation.js
Page({
  data: {
    parkingLots: ['请选择停车场', '示例停车场 A', '示例停车场 B'],
    selectedParkingLotIndex: 0,
    reservationDate: new Date().toISOString().split('T')[0],
    reservationTime: '08:00',
    form: {
      plateNumber: ''
    },
    reservationHistory: []
  },

  // 返回上一页
  navigateBack() {
    wx.navigateBack();
  },

  // 停车场选择
  bindParkingLotChange(e) {
    this.setData({
      selectedParkingLotIndex: e.detail.value
    });
  },

  // 日期选择
  bindDateChange(e) {
    this.setData({
      reservationDate: e.detail.value
    });
  },

  // 时间选择
  bindTimeChange(e) {
    this.setData({
      reservationTime: e.detail.value
    });
  },

  // 车牌号输入
  bindPlateNumberInput(e) {
    this.setData({
      'form.plateNumber': e.detail.value
    });
  },

  // 表单提交
  formSubmit(e) {
    const form_data = e.detail.value;

    // 表单验证
    if (this.data.selectedParkingLotIndex === 0) {
      wx.showToast({
        title: '请选择停车场',
        icon: 'none'
      });
      return;
    }

    if (!form_data.plateNumber) {
      wx.showToast({
        title: '请填写车牌号',
        icon: 'none'
      });
      return;
    }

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
      this.addReservationHistory(form_data);
    }, 1500);
  },

  // 添加预约记录
  addReservationHistory(form_data) {
    const newReservation = {
      parkingLot: this.data.parkingLots[this.data.selectedParkingLotIndex],
      date: this.data.reservationDate,
      time: this.data.reservationTime,
      plateNumber: form_data.plateNumber,
      status: '已预约'
    };
    this.setData({
      reservationHistory: [newReservation, ...this.data.reservationHistory]
    });
  }
});
