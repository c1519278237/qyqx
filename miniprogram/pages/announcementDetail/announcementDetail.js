// pages/announcementDetail/announcementDetail.js
const request = require('../utils/request.js');

Page({
  data: {
    announcement: {
      title: '',
      content: '',
      date: '',
      image: ''
    }
  },

  onLoad(options) {
    const announcementId = options.id;
    this.fetchAnnouncementDetail(announcementId);
  },

  // 获取公告详情数据
  fetchAnnouncementDetail(id) {
    request.request(`/announcements/${id}`)
      .then((res) => {
        if (res.code === 1 && res.data) {
          const announcementData = res.data;
          this.setData({
            announcement: {
              title: announcementData.title,
              content: announcementData.content,
              date: announcementData.createTime,
              image: announcementData.imageUrl
            }
          });
        } else {
          wx.showToast({
            title: '获取公告失败',
            icon: 'none'
          });
        }
      })
      .catch((err) => {
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        });
      });
  }
});
