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
      { name: 'time_priority', value: '接近当前时间' },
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

  fetchParkingList(priority) {
    const sortType = this.data.sortTypeMap[priority];
    if (this.data.isLoading || (sortType !== 1 && sortType !== 3)) return;
    this.setData({ isLoading: true });
    const params = {
      arrivalTime: this.data.startTime,
      location: this.data.endStation,
      sortType: sortType.toString(),
      page: this.data.pageNum.toString(),
      pageSize: this.data.pageSize.toString()
    };

    return request.request('/forecast/resultAndSort', 'GET', params)
      .then((result) => {
        if (result.code === 1 && result.data) {
          const formattedList = result.data.list.map(toForecastView);

          this.setData({
            parkingList: this.data.pageNum === 1
              ? formattedList
              : [...this.data.parkingList, ...formattedList],
            total: result.data.total,
            // The server sometimes reports only the current page's length.
            isNoMore: formattedList.length < this.data.pageSize
          });
        }
      })
      .catch(err => {
        wx.showToast({
          title: '加载失败',
          icon: 'none'
        });
      })
      .finally(() => {
        this.setData({ isLoading: false });
      });
  },

  onReachBottom() {
    if (!this.data.isLoading && !this.data.isNoMore) {
      this.setData({ pageNum: this.data.pageNum + 1 }, () => {
        this.fetchParkingList(this.data.radio);
      });
    }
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
      startStation: options.startStation,
      endStation: options.endStation,
      startTime: options.timeValue
    });
    this.fetchParkingList(this.data.radio);
  },

  onReady() {},
  onShow() {},
  onHide() {},
  onUnload() {}
});
