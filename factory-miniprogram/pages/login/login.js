const app = getApp();

Page({
  data: {
    username: '',
    password: '',
    captchaCode: '',
    captchaKey: '',
    captchaImage: '',
    loading: false,
    showSettings: false,
    statusBarHeight: 20,
    tempBaseUrl: '',
    testUsers: [
      { name: '管理员', username: 'admin' },
      { name: '计划员', username: 'planner' },
      { name: '操作工', username: 'operator' },
      { name: '质检员', username: 'qa' },
      { name: '仓管员', username: 'warehouse' }
    ]
  },

  onLoad() {
    // Get status bar height
    try {
      const sysInfo = wx.getSystemInfoSync();
      this.setData({
        statusBarHeight: sysInfo.statusBarHeight || 20,
        tempBaseUrl: app.globalData.baseUrl
      });
    } catch (e) {
      // ignore
    }

    // Load captcha
    this.loadCaptcha();
  },

  onShow() {
    // Refresh captcha on view show (e.g. returning after logout)
    this.loadCaptcha();
  },

  loadCaptcha() {
    const url = `${app.globalData.baseUrl}/api/auth/captcha`;
    wx.request({
      url,
      method: 'GET',
      success: (res) => {
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          const { captchaKey, captchaImage } = res.data.data || res.data;
          this.setData({
            captchaKey,
            captchaImage,
            captchaCode: '' // clear previous code
          });
        } else {
          wx.showToast({
            title: '验证码加载失败',
            icon: 'none'
          });
        }
      },
      fail: () => {
        wx.showToast({
          title: '服务器连接失败',
          icon: 'none'
        });
      }
    });
  },

  onInputUsername(e) {
    this.setData({ username: e.detail.value });
  },

  onInputPassword(e) {
    this.setData({ password: e.detail.value });
  },

  onInputCaptcha(e) {
    this.setData({ captchaCode: e.detail.value });
  },

  onInputBaseUrl(e) {
    this.setData({ tempBaseUrl: e.detail.value });
  },

  fillQuickUser(e) {
    const { user } = e.currentTarget.dataset;
    this.setData({
      username: user.username,
      password: '123456',
      captchaCode: ''
    });
    this.loadCaptcha();
  },

  openSettings() {
    this.setData({
      showSettings: true,
      tempBaseUrl: app.globalData.baseUrl
    });
  },

  closeSettings() {
    this.setData({ showSettings: false });
  },

  saveSettings() {
    let url = this.data.tempBaseUrl.trim();
    if (!url) {
      wx.showToast({
        title: '地址不能为空',
        icon: 'none'
      });
      return;
    }
    // Automatically add http if missing
    if (!/^https?:\/\//i.test(url)) {
      url = 'http://' + url;
    }
    // Remove trailing slash
    if (url.endsWith('/')) {
      url = url.substring(0, url.length - 1);
    }
    app.setBaseUrl(url);
    this.setData({ showSettings: false });
    wx.showToast({
      title: '配置已更新',
      icon: 'success'
    });
    // Reload captcha from new server
    this.loadCaptcha();
  },

  handleLogin() {
    const { username, password, captchaCode, captchaKey } = this.data;
    if (!username.trim()) {
      wx.showToast({ title: '请输入用户名', icon: 'none' });
      return;
    }
    if (!password.trim()) {
      wx.showToast({ title: '请输入密码', icon: 'none' });
      return;
    }
    if (!captchaCode.trim()) {
      wx.showToast({ title: '请输入验证码', icon: 'none' });
      return;
    }

    this.setData({ loading: true });
    
    const loginUrl = `${app.globalData.baseUrl}/api/auth/login`;
    wx.request({
      url: loginUrl,
      method: 'POST',
      data: {
        username: username.trim(),
        password: password,
        captchaKey: captchaKey,
        captchaCode: captchaCode.trim()
      },
      success: (res) => {
        this.setData({ loading: false });
        const resData = res.data;
        if (res.statusCode === 200 && resData && resData.code === 200) {
          const loginInfo = resData.data;
          
          app.setToken(loginInfo.token);
          app.setUserInfo(loginInfo);
          
          wx.showToast({
            title: '登录成功',
            icon: 'success',
            duration: 1000
          });
          
          setTimeout(() => {
            wx.switchTab({
              url: '/pages/dashboard/dashboard'
            });
          }, 1000);
        } else {
          const msg = resData ? resData.msg : '登录失败';
          wx.showToast({
            title: msg || '账号或验证码错误',
            icon: 'none'
          });
          // Refresh captcha on failure
          this.loadCaptcha();
        }
      },
      fail: () => {
        this.setData({ loading: false });
        wx.showToast({
          title: '网络连接异常',
          icon: 'none'
        });
      }
    });
  }
});
