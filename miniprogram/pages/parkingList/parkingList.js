// pages/parkingList/parkingList.js
const request = require('../utils/request.js');
const { toForecastView } = require('./forecast-view.js');

Page({
  data: {
    parkingList: [],
    startStation: '',
    endStation: '',
    startTime: '',
    date: "",
    items: [
      { name: 'time_priority', value: '接近到达时间' },
      { name: 'interval_position', value: '区间位置降序' }
    ],
    radio: 'time_priority',
    sortTypeMap: {
      'time_priority': 1,
      'interval_position': 3
    },
    pageNum: 1,
    pageSize: 10,
    total: 0,
    loadFailed: false,
    isLoading: false,
    isNoMore: false,
    showDetail: false,
    selectedParking: null
  },

  radioChange(e) {
    const priority = e.detail.value;
    if (this.data.isLoading || !this.data.sortTypeMap[priority]) return;
    this.setData({
      radio: priority,
      pageNum: 1,
      isNoMore: false,
      parkingList: []
    }, () => {
      this.fetchParkingList(priority);
    });
  },

  fetchParkingList(priority, page = 1) {
    const sortType = this.data.sortTypeMap[priority];
    if (this.data.isLoading || (sortType !== 1 && sortType !== 3)) return;
    this.setData({ isLoading: true, loadFailed: false });
    const params = {
      arrivalTime: this.data.startTime,
      location: this.data.endStation,
      sortType: sortType.toString(),
      page: page.toString(),
      pageSize: this.data.pageSize.toString()
    };

    return request.request('/forecast/resultAndSort', 'GET', params)
      .then((result) => {
        if (result.code !== 1 || !result.data || !Array.isArray(result.data.list)) {
          throw new Error('无效预测响应');
        }
        const formatted = result.data.list.map(toForecastView);
        const rows = page === 1 ? formatted : [...this.data.parkingList, ...formatted];
        const total = result.data.total;
        this.setData({
          parkingList: rows,
          pageNum: page,
          total,
          isNoMore: formatted.length < this.data.pageSize || rows.length >= total
        });
      })
      .catch(() => {
        this.setData({loadFailed: true});
      })
      .finally(() => {
        this.setData({isLoading: false});
      });
  },

  loadNext() {
    if (this.data.isLoading || this.data.isNoMore) return;
    const next = this.data.parkingList.length ? this.data.pageNum + 1 : 1;
    return this.fetchParkingList(this.data.radio, next);
  },

  onReachBottom() {
    if (!this.data.loadFailed) return this.loadNext();
  },

  showDetailModal(e) {
    this.setData({
      showDetail: true,
      selectedParking: e.currentTarget.dataset.item
    });
  },

  hideDetailModal() {
    this.setData({
      showDetail: false,
      selectedParking: null
    });
  },

  stopPropagation() {},

  // 导航到腾讯地图
  handleNavigation() {
    const { selectedParking } = this.data;
    if (!selectedParking) return;

    const { parkingLot } = selectedParking;
    const { latitude, longitude, address, name } = parkingLot;

    if (!latitude || !longitude) {
      wx.showToast({
        title: '缺少导航信息',
        icon: 'none'
      });
      return;
    }

    wx.openLocation({
      latitude: parseFloat(latitude),
      longitude: parseFloat(longitude),
      name: name,
      address: address,
      scale: 18,
      success: () => {
      },
      fail: (err) => {
        wx.showToast({
          title: '导航失败',
          icon: 'none'
        });
      }
    });
  },

  onLoad(options) {
    this.setData({
      startStation: decodeURIComponent(options.startStation || ""),
      endStation: decodeURIComponent(options.endStation || ""),
      startTime: decodeURIComponent(options.timeValue || "")
    });
    this.fetchParkingList(this.data.radio);
  },

  onReady() {},
  onShow() {},
  onHide() {},
  onUnload() {}
});
