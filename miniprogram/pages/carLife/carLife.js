// pages/carLife/carLife.js
const request = require('../utils/request.js');

Page({
  data: {
    articles: []
  },

  onLoad() {
    this.fetchArticles();
  },

  // 获取资讯列表
  fetchArticles() {
    request.request('/user/car-life-articles')
      .then((res) => {
        if (res.code === 1 && res.data) {
          const articles = res.data.map(article => {
            const createTime = new Date(article.createTime);
            const formattedTime = `${createTime.getFullYear()}-${(createTime.getMonth() + 1).toString().padStart(2, '0')}-${createTime.getDate().toString().padStart(2, '0')} ${createTime.getHours().toString().padStart(2, '0')}:${createTime.getMinutes().toString().padStart(2, '0')}`;
            return {
              ...article,
              formattedTime
            };
          });
          this.setData({
            articles
          });
        } else {
          wx.showToast({
            title: '获取资讯失败',
            icon: 'none'
          });
        }
      })
      .catch((err) => {
        wx.showToast({
          title: '获取资讯失败',
          icon: 'none'
        });
      });
  },

  // 跳转到资讯详情
  navigateToArticleDetail(e) {
    const articleId = e.currentTarget.dataset.id;
    const article = this.data.articles.find(item => item.id === articleId);
    if (article) {
      wx.navigateTo({
        url: `/pages/articleDetail/articleDetail?article=${encodeURIComponent(JSON.stringify(article))}`
      });
    }
  },

  // 返回上一页
  navigateBack() {
    wx.navigateBack();
  }
});
