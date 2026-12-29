// pages/myCoupons/myCoupons.js
const request = require('../utils/request.js');

Page({
  data: {
    activeTab: 'unused',
    coupons: [
      {
        type: '停车优惠券',
        title: '5元停车优惠券',
        desc: '满30元可用',
        expiryDate: '2025-05-31',
        status: 'unused'
      },
      {
        type: '停车优惠券',
        title: '10元停车优惠券',
        desc: '满50元可用',
        expiryDate: '2025-06-30',
        status: 'unused'
      },
      {
        type: '停车优惠券',
        title: '5元停车优惠券',
        desc: '满30元可用',
        expiryDate: '2025-03-31',
        status: 'expired'
      },
      {
        type: '停车优惠券',
        title: '10元停车优惠券',
        desc: '满50元可用',
        expiryDate: '2025-02-28',
        status: 'expired'
      },
      {
        type: '停车优惠券',
        title: '15元停车优惠券',
        desc: '满80元可用',
        expiryDate: '2025-04-30',
        status: 'used'
      }
    ]
  },

  // 返回上一页
  navigateBack() {
    wx.navigateBack();
  },

  // 切换卡券状态标签
  switchTab(e) {
    const status = e.currentTarget.dataset.status;
    this.setData({
      activeTab: status
    });
  },

  // 跳转到卡券详情
  navigateToCouponDetail(e) {
    const index = e.currentTarget.dataset.index;
    const coupon = this.data.coupons[index];
    wx.navigateTo({
      url: `/pages/couponDetail/couponDetail?coupon=${JSON.stringify(coupon)}`
    });
  }
});
