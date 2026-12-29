// pages/location.js
const request = require('../utils/request.js');

Page({
  /**
   * 页面的初始数据
   */
  data: {
    markers: [],
    latitude: '',
    longitude: '',
    scale: 14, // 地图缩放级别
    parkingLots: [],
    page: 1,
    pageSize: 10,
    total: 0,
    isLoadingMore: false,
    hasMore: true,
    isAuthorized: false, // 用户是否已授权位置
    isGettingLocation: false, // 是否正在获取位置
    locationErrorMsg: '', // 定位错误信息
    reservedIndex: -1 // 记录已预约的停车场索引
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function () {
    var that = this;

    // 检查用户是否已授权位置
    wx.getSetting({
      success: function (res) {
        if (res.authSetting['scope.userLocation']) {
          that.setData({
            isAuthorized: true
          });
          that.getUserLocation();
        } else {
          // 用户未授权，请求授权
          wx.authorize({
            scope: 'scope.userLocation',
            success: function () {
              that.setData({
                isAuthorized: true
              });
              that.getUserLocation();
            },
            fail: function () {
              // 用户拒绝授权，提示用户手动开启
              wx.showModal({
                title: '提示',
                content: '需要获取您的位置权限，请在设置中开启',
                showCancel: false,
                confirmText: '去设置',
                success: function (res) {
                  if (res.confirm) {
                    wx.openSetting({
                      success: function (res) {
                        if (res.authSetting['scope.userLocation']) {
                          that.setData({
                            isAuthorized: true
                          });
                          that.getUserLocation();
                        } else {
                          wx.showToast({
                            title: '请开启位置权限',
                            icon: 'none',
                            duration: 2000
                          });
                        }
                      }
                    });
                  }
                }
              });
            }
          });
        }
      }
    });
  },

  /**
   * 获取用户位置
   */
  getUserLocation: function () {
    var that = this;
    if (that.data.isGettingLocation) {
      return;
    }
    that.setData({
      isGettingLocation: true,
      locationErrorMsg: ''
    });

    wx.showToast({
      title: '正在获取位置...',
      icon: 'loading'
    });

    wx.getFuzzyLocation({
      type: 'gcj02',
      timeout: 10000, // 设置超时时间
      success: function (res) {
        that.setData({
          latitude: res.latitude,
          longitude: res.longitude,
          isGettingLocation: false
        });

        // 初始化地图
        var mapContext = wx.createMapContext('map');
        mapContext.moveToLocation({
          latitude: res.latitude,
          longitude: res.longitude
        });

        // 加载停车点数据
        that.loadParkingLots();
      },
      fail: function (err) {
        that.setData({
          isGettingLocation: false,
          locationErrorMsg: '获取位置失败，请检查权限或网络'
        });
        wx.showToast({
          title: '获取位置失败',
          icon: 'none',
          duration: 2000
        });
      }
    });
  },

  /**
   * 加载停车点数据
   */
  loadParkingLots: function () {
    var that = this;
    request.request('/admin/parking/nearby', 'GET', {
      latitude: that.data.latitude,
      longitude: that.data.longitude,
      page: that.data.page,
      pageSize: that.data.pageSize
    }).then((res) => {
      if (res.code === 1) {
        var parkingLots = res.data;
        // 将距离转换为字符串格式
        parkingLots.forEach(item => {
          // 计算距离
          var distance = that.calculateDistance(
            that.data.latitude,
            that.data.longitude,
            item.latitude,
            item.longitude
          );
          item.distance = distance + 'km';
        });

        that.setData({
          parkingLots: that.data.parkingLots.concat(parkingLots),
          total: res.data.total,
          page: that.data.page + 1,
          isLoadingMore: false
        });

        // 判断是否还有更多数据
        if (that.data.parkingLots.length >= res.data.total) {
          that.setData({
            hasMore: false
          });
        }

        if (parkingLots.length === 0) {
          wx.showToast({
            title: '没有更多数据',
            icon: 'none',
            duration: 2000
          });
        }
      } else {
        wx.showToast({
          title: '获取数据失败',
          icon: 'none',
          duration: 2000
        });
      }
    }).catch((err) => {
      that.setData({
        isLoadingMore: false
      });
      wx.showToast({
        title: '获取数据失败',
        icon: 'none',
        duration: 2000
      });
    });
  },

  /**
   * 计算距离
   */
  calculateDistance: function (lat1, lon1, lat2, lon2) {
    var R = 6371; // 地球半径（单位：公里）
    var dLat = this.deg2rad(lat2 - lat1);
    var dLon = this.deg2rad(lon2 - lon1);
    var a =
      Math.sin(dLat / 2) * Math.sin(dLat / 2) +
      Math.cos(this.deg2rad(lat1)) * Math.cos(this.deg2rad(lat2)) *
      Math.sin(dLon / 2) * Math.sin(dLon / 2);
    var c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    var distance = R * c;
    return distance.toFixed(2);
  },

  /**
   * 将角度转换为弧度
   */
  deg2rad: function (deg) {
    return deg * (Math.PI / 180);
  },

  /**
   * 搜索地址
   */
  searchPlace: function () {
    const that = this;
    wx.chooseLocation({
      type: 'gcj02',
      success: function (res) {
        that.setData({
          longitude: res.longitude,
          latitude: res.latitude,
          scale: 14, // 重置地图缩放级别
          parkingLots: [],
          page: 1,
          hasMore: true,
          reservedIndex: -1 // 重置预约状态
        });

        // 移动地图到新位置
        var mapContext = wx.createMapContext('map');
        mapContext.moveToLocation({
          latitude: res.latitude,
          longitude: res.longitude
        });

        // 加载新位置附近的停车点数据
        that.loadParkingLots();
      },
      fail: function (err) {
      }
    });
  },

  /**
   * 预约
   */
  reserveParking: function (e) {
    var index = e.currentTarget.dataset.index;
    var parkingLot = this.data.parkingLots[index];
    wx.showToast({
      title: '预约成功',
      icon: 'success',
      duration: 2000
    });

    // 更新预约状态
    this.setData({
      reservedIndex: index
    });
  },

  /**
   * 页面滚动到底部时加载更多
   */
  onReachBottom: function () {
    if (this.data.hasMore && !this.data.isLoadingMore) {
      this.setData({
        isLoadingMore: true
      });
      this.loadParkingLots();
    }
  },

  /**
   * 地图区域变化事件
   */
  regionChange: function (e) {
    if (e.detail.type === 'end') {
      this.setData({
        scale: e.detail.scale
      });
    }
  },

  /**
   * 点击地图事件
   */
  mapTap: function () {
    var mapContext = wx.createMapContext('map');
    mapContext.getCenterLocation({
      success: function (res) {
      }
    });
  }
});
