const request = require('../utils/request.js');

Page({
  /**
   * 页面的初始数据
   */
  data: {
    currentTab: 0,
    start: "",
    end: "",
    timeValue: "",
    parkingListInfo: [],
    // 功能图标数据
    featureIcons: [],
    // 历史记录
    history: [],
    // 公告数据
    announcements: []
  },

  // 获取当前时间
  getCurrentTime() {
    const now = new Date();
    return `${now.getFullYear()}-${("0" + (now.getMonth() + 1)).slice(-2)}-${("0" + now.getDate()).slice(-2)} ${("0" + now.getHours()).slice(-2)}:${("0" + now.getMinutes()).slice(-2)}`;
  },

  // 日期选择
  handleChange(e) {
    this.setData({
      timeValue: e.detail.dateString
    });
  },

  /**
   * 车辆管理测试
   */
  vehicle() {
    wx.navigateTo({ // 跳转车辆管理页面
      url: '../vehicle/vehicle'
    });
  },

  // 地图测试
  getMap() {
    wx.navigateTo({
      url: '/pages/location/location.js',
    });
  },

  switchNav(e) {
    this.setData({
      currentTab: e.currentTarget.id
    });
  },

  bindStartInput(e) {
    this.setData({
      start: e.detail.value
    });
  },

  bindEndInput(e) {
    this.setData({
      end: e.detail.value
    });
  },

  // 交换起始地点
  changeStartAndEnd(e) {
    const start = this.data.end;
    const end = this.data.start;
    this.setData({
      start,
      end
    });
  },

  longPressHandler(event) {
    wx.showToast({
      title: '长按生效！',
      icon: 'success',
      duration: 1000
    });
    return '长按测试';
  },

  formSubmit(e) {
    const startStation = e.detail.value.startStation; // 始发地
    const endStation = e.detail.value.endStation; // 目的地
    const timeValue = this.data.timeValue; // 日期

    if (!endStation || !endStation.trim() || !timeValue) {
      wx.showToast({title: '请填写目的地和到达时间', icon: 'none'});
      return;
    }

    // 添加到历史记录
    const newHistoryItem = `${startStation}->${endStation}`;
    let history = this.data.history;
    // 检查是否已存在，避免重复
    if (!history.includes(newHistoryItem)) {
      history.unshift(newHistoryItem); // 添加到数组开头
      this.setData({
        history
      });
      // 保存到本地存储
      wx.setStorageSync('searchHistory', history);
    }

    wx.navigateTo({ // 跳转到查询结果页面
      url: '../parkingList/parkingList?startStation=' + encodeURIComponent(startStation || '') + '&endStation=' + encodeURIComponent(endStation.trim()) + '&timeValue=' + encodeURIComponent(timeValue),
    });
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.setData({
      timeValue: this.getCurrentTime()
    });
    this.loadAnnouncements(); // 加载公告数据
    this.loadFeatureIcons(); // 加载功能图标
    // 从本地存储加载历史记录
    const storedHistory = wx.getStorageSync('searchHistory') || [];
    this.setData({
      history: storedHistory
    });
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    this.setData({
      timeValue: this.getCurrentTime()
    });
  },

  // 加载公告数据（从服务器获取）
  loadAnnouncements() {
    const that = this;
    request.request('/announcements', 'GET').then((res) => {
      if (res.code === 1 && res.data) {
        const announcements = res.data.map(item => {
          return {
            id: item.id,
            title: item.title,
            date: item.createTime,
            content: item.content,
            image: item.imageUrl
          };
        });
        that.setData({
          announcements
        });
      }
    }).catch((err) => {
    });
  },

  // 加载功能图标数据
  loadFeatureIcons() {
    const that = this;
    request.request('/featureicon', 'GET').then((res) => {
      if (res.code === 1 && res.data) {
        const featureIcons = res.data.map(item => {
          return {
            name: item.name,
            iconPath: item.iconPath
          };
        });
        that.setData({
          featureIcons
        });
      }
    }).catch((err) => {
    });
  },

   // 跳转到功能图标对应页面
   navigateToFeature(e) {
    const featureId = e.currentTarget.dataset.id;
    const featureName = e.currentTarget.dataset.name;
    // 根据功能图标的不同，跳转到不同的页面
    switch (featureName) {
      case '开具发票':
        wx.navigateTo({
          url: '/pages/parkingInvoice/parkingInvoice',
        });
        break;
      case '停车缴费':
        wx.navigateTo({
          url: '/pages/parkingPayment/parkingPayment',
        });
        break;
      case '客户服务':
        wx.navigateTo({
          url: '/pages/customerService/customerService',
        });
        break;
      case '我的卡券':
        wx.navigateTo({
          url: '/pages/myCoupons/myCoupons',
        });
        break;
      case '车位预约':
        wx.navigateTo({
          url: '/pages/reservation/reservation',
        });
        break;
      case '月卡购买':
        wx.navigateTo({
          url: '/pages/monthlyCard/monthlyCard',
        });
        break;
      case '车生活':
        wx.navigateTo({
          url: '/pages/carLife/carLife',
        });
        break;
      //case '易充':
        wx.navigateTo({
          url: '/pages/recharge/recharge',
        });
        break;
      case '挪车':
        wx.navigateTo({
          url: '/pages/moveCar/moveCar',
        });
        break;
      //case '年检年审':
        wx.navigateTo({
          url: '/pages/annualReview/annualReview',
        });
        break;
      default:
        wx.showToast({
          title: '功能更新中...',
          icon: 'none'
        });
    }
  },

  // 跳转到服务公告详情页
  navigateToAnnouncementDetail(e) {
    const announcementId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/announcementDetail/announcementDetail?id=${announcementId}`,
    });
  },

  // 清除历史记录
  clearHistory() {
    this.setData({
      history: []
    });
    // 清除本地存储
    wx.removeStorageSync('searchHistory');
    wx.showToast({
      title: '历史记录已清除',
      icon: 'success'
    });
  }
});
