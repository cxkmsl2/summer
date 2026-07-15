App({
  onLaunch() {
    // Load stored values
    const token = wx.getStorageSync('token') || '';
    const userInfo = wx.getStorageSync('userInfo') || null;
    const baseUrl = wx.getStorageSync('baseUrl') || 'http://localhost:8080';

    this.globalData.token = token;
    this.globalData.userInfo = userInfo;
    this.globalData.baseUrl = baseUrl;
  },

  globalData: {
    token: '',
    userInfo: null,
    baseUrl: 'http://localhost:8080'
  },

  setToken(token) {
    this.globalData.token = token;
    wx.setStorageSync('token', token);
  },

  setUserInfo(userInfo) {
    this.globalData.userInfo = userInfo;
    wx.setStorageSync('userInfo', userInfo);
  },

  setBaseUrl(url) {
    this.globalData.baseUrl = url;
    wx.setStorageSync('baseUrl', url);
  },

  logout() {
    this.globalData.token = '';
    this.globalData.userInfo = null;
    wx.removeStorageSync('token');
    wx.removeStorageSync('userInfo');
    wx.reLaunch({
      url: '/pages/login/login'
    });
  }
});
