// pages/parkingList/parkingList.js
const request = require('../utils/request.js');

Page({
  data: {
    parkingList: [],
    startStation: '',
    endStation: '',
    startTime: '',
    date: "",
    items: [
      { name: 'fast_parking', value: '快捷停车' },
      { name: 'probability_priority', value: '概率优先' },
      { name: 'time_priority', value: '时间优先' },
      { name: 'distance_priority', value: '距离优先' },
    ],
    radio: 'fast_parking',
    sortTypeMap: {
      'fast_parking': 4,
      'probability_priority': 3,
      'time_priority': 1,
      'distance_priority': 2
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
    this.setData({
      radio: priority,
      pageNum: 1,
      isNoMore: false,
      parkingList: []
    }, () => {
      this.fetchParkingList(priority);
    });
  },

  // 格式化到达时间，只显示时分
  formatTime(timeStr) {
    if (!timeStr) return null;

    // 确保 timeStr 是有效的日期时间字符串
    const date = new Date(timeStr);
    if (isNaN(date.getTime())) {
      return null;
    }

    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    return `${hours}:${minutes}`;
  },

  // 随机生成评分
  generateRandomRating() {
    // 生成 3.8 到 5.0 之间的随机评分，保留一位小数
    return (Math.random() * 1.2 + 3.8).toFixed(1);
  },

  fetchParkingList(priority) {
    if (this.data.isLoading) return;

    this.setData({ isLoading: true });

    const sortType = this.data.sortTypeMap[priority];
    const params = {
      arrivalTime: this.data.startTime,
      location: this.data.endStation,
      sortType: sortType.toString(),
      page: this.data.pageNum.toString(),
      pageSize: this.data.pageSize.toString()
    };

    request.request('/forecast/resultAndSort', 'GET', params)
      .then((result) => {
        if (result.code === 1 && result.data) {
          const formattedList = result.data.list.map(item => {
            // 格式化到达时间
            const formattedDs = this.formatTime(item.ds);

            // 生成随机评分
            const randomRating = this.generateRandomRating();

            return {
              ...item,
              probability: (item.probability * 100).toFixed(1) + '%',
              parkingLot: {
                ...item.parkingLot,
                distance: item.parkingLot.distance ? item.parkingLot.distance + '米' : '距离计算中',
                rating: item.parkingLot.rating || randomRating // 如果评分为空，使用随机评分
              },
              formattedDs // 添加格式化后的到达时间
            };
          });

          this.setData({
            parkingList: this.data.pageNum === 1
              ? formattedList
              : [...this.data.parkingList, ...formattedList],
            total: result.data.total,
            isNoMore: this.data.pageNum * this.data.pageSize >= result.data.total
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
    if (true) {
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
    this.fetchParkingList('fast_parking');
  },

  onReady() {},
  onShow() {},
  onHide() {},
  onUnload() {}
});
