// pages/customerService/customerService.js
const request = require('../utils/request.js');

Page({
  data: {
    form: {
      name: '',
      phone: '',
      content: ''
    },
    faqs: [
      {
        question: "如何查询停车记录？",
        answer: "您可以在首页的停车记录模块中查询您的停车记录。"
      },
      {
        question: "如何开具发票？",
        answer: "您可以在功能菜单中选择开具发票，填写相关信息后提交申请。"
      },
      {
        question: "如何联系客服？",
        answer: "您可以拨打客服电话未配置，或在本页面提交咨询。"
      }
    ],
    question: '',
    chatHistory: [],
    isSending: false,
    isLoading: false
  },

  // 返回上一页
  navigateBack() {
    wx.navigateBack();
  },

  // 姓名输入
  bindNameInput(e) {
    this.setData({
      'form.name': e.detail.value
    });
  },

  // 电话输入
  bindPhoneInput(e) {
    this.setData({
      'form.phone': e.detail.value
    });
  },

  // 咨询内容输入
  bindContentInput(e) {
    this.setData({
      'form.content': e.detail.value
    });
  },

  // 表单提交
  formSubmit(e) {
    const form_data = e.detail.value;

    if (!form_data.name) {
      wx.showToast({
        title: '请填写您的姓名',
        icon: 'none'
      });
      return;
    }

    if (!form_data.phone) {
      wx.showToast({
        title: '请填写联系电话',
        icon: 'none'
      });
      return;
    }

    if (!form_data.content) {
      wx.showToast({
        title: '请填写咨询内容',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({
      title: '提交中...'
    });

    setTimeout(() => {
      wx.hideLoading();
      wx.showToast({
        title: '提交成功',
        icon: 'success'
      });
    }, 1500);
  },

  // AI智能问答相关函数
  bindQuestionInput(e) {
    this.setData({
      question: e.detail.value
    });
  },

  sendQuestion() {
    const question = this.data.question.trim();
    if (!question) {
      return;
    }

    if (this.data.isSending) {
      return;
    }

    this.setData({
      question: '',
      isSending: true,
      isLoading: true
    });

    const newChatHistory = [...this.data.chatHistory, { type: 'user', content: question }];
    this.setData({
      chatHistory: newChatHistory
    });

    this.getAIAnswer(question).then(aiAnswer => {
      const updatedChatHistory = [...newChatHistory, { type: 'ai', content: aiAnswer }];
      this.setData({
        chatHistory: updatedChatHistory,
        isSending: false,
        isLoading: false
      });
    });
  },

  getAIAnswer(question) {
    return new Promise((resolve) => {
      request.request('/zhipuai/generate', 'POST', { prompt: question })
        .then((res) => {
          if (res.choices && res.choices.length > 0) {
            let aiAnswer = res.choices[0].message.content;
            aiAnswer = this.convertMarkdownToHTML(aiAnswer);
            aiAnswer = aiAnswer.replace(/<br>/g, '\n');
            aiAnswer = aiAnswer.replace(/<[^>]+>/g, '');
            resolve(aiAnswer);
          } else {
            resolve('获取AI回答失败，请稍后再试。');
          }
        })
        .catch(() => {
          resolve('网络错误，请检查网络连接。');
        });
    });
  },

  // 将 Markdown 格式转换为 HTML 格式
  convertMarkdownToHTML(text) {
    text = text.replace(/^###\s+(.*)/gm, '<h3>$1</h3>');
    text = text.replace(/^##\s+(.*)/gm, '<h2>$1</h2>');
    text = text.replace(/^#\s+(.*)/gm, '<h1>$1</h1>');
    text = text.replace(/\*\*\*(.*?)\*\*\*/g, '<strong>$1</strong>');
    text = text.replace(/^-{3,}/g, '<hr>');
    text = text.replace(/^\s*-\s+(.*)/gm, '<li>$1</li>');
    text = text.replace(/(<li>.*<\/li>)+/g, '<ul>$&<\/ul>');
    text = text.replace(/\n/g, '<br>');
    return text;
  },

  // 跳转到常见问题详情
  navigateToFAQDetail(e) {
    const index = e.currentTarget.dataset.index;
    const faq = this.data.faqs[index];
    wx.navigateTo({
      url: `/pages/faqDetail/faqDetail?question=${encodeURIComponent(faq.question)}&answer=${encodeURIComponent(faq.answer)}`
    });
  }
});
