const app = getApp();
const request = require('../../utils/request');

Page({
  data: {
    messages: [],
    inputPrompt: '',
    loading: false,
    scrollToMessage: '',
    quickPrompts: [
      '今日生产数据分析报告',
      '当前有未处理的安灯异常报警吗？',
      '帮我总结今天的计划工单和完工进度'
    ]
  },

  onShow() {
    if (!app.globalData.token) {
      wx.reLaunch({ url: '/pages/login/login' });
      return;
    }
  },

  onInputPrompt(e) {
    this.setData({ inputPrompt: e.detail.value });
  },

  sendQuickPrompt(e) {
    if (this.data.loading) return;
    const prompt = e.currentTarget.dataset.prompt;
    this.setData({ inputPrompt: prompt }, () => {
      this.sendMessage();
    });
  },

  sendMessage() {
    const prompt = this.data.inputPrompt.trim();
    if (!prompt || this.data.loading) return;

    const messages = this.data.messages;
    const userMsgIndex = messages.length;
    
    // Add user message
    messages.push({
      role: 'user',
      content: prompt
    });

    this.setData({
      messages,
      inputPrompt: '',
      loading: true,
      scrollToMessage: `msg-${userMsgIndex}`
    }, () => {
      this.scrollToBottom();
    });

    // Request backend AI API
    request.post('/api/ai/chat', { prompt })
      .then(res => {
        // Backend returns: { code: 200, data: "Response text", msg: "success" }
        const aiResponse = res.data || res.message || res;
        const responseText = typeof aiResponse === 'string' ? aiResponse : (aiResponse.data || 'AI 响应格式解析错误');
        
        const msgs = this.data.messages;
        const aiMsgIndex = msgs.length;
        msgs.push({
          role: 'assistant',
          content: responseText
        });

        this.setData({
          messages: msgs,
          loading: false,
          scrollToMessage: `msg-${aiMsgIndex}`
        }, () => {
          this.scrollToBottom();
        });
      })
      .catch(err => {
        const msgs = this.data.messages;
        msgs.push({
          role: 'assistant',
          content: `⚠️ 对话失败: ${err.message || '网络连接异常，请确保后端服务正常开启且配置了正确的 AI Key。'}`
        });

        this.setData({
          messages: msgs,
          loading: false,
          scrollToMessage: 'scroll-bottom'
        }, () => {
          this.scrollToBottom();
        });
      });
  },

  scrollToBottom() {
    setTimeout(() => {
      this.setData({
        scrollToMessage: 'scroll-bottom'
      });
    }, 100);
  }
});
