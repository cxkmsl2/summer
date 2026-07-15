const app = getApp();
const request = require('../../utils/request');

Page({
  data: {
    realName: '',
    roleName: '',
    avatarLetter: '',
    yieldRate: 0,
    strokeDashArray: 251.2, // 2 * Math.PI * 40
    strokeDashOffset: 251.2,
    chartPoints: '',
    chartAreaPoints: '',
    chartDots: [],
    activeAlarms: [],
    metrics: [
      { title: '今日订单', value: '--', iconLetter: '订', color: '#3b82f6' },
      { title: '活跃工单', value: '--', iconLetter: '单', color: '#8b5cf6' },
      { title: '待检任务', value: '--', iconLetter: '检', color: '#f59e0b' },
      { title: '合格率', value: '--', iconLetter: '良', color: '#10b981' }
    ],
    menuItems: [
      { name: '库存检索', icon: '📦', color: '#3b82f6', url: '/pages/inventory/inventory', type: 'navigate' },
      { name: '质检录入', icon: '🧪', color: '#10b981', url: '/pages/qc/qc', type: 'navigate' },
      { name: '安灯警报', icon: '🚨', color: '#ef4444', url: '/pages/andon/andon', type: 'switch' },
      { name: '工单管理', icon: '📋', color: '#8b5cf6', url: '/pages/work-orders/work-orders', type: 'switch' },
      { name: '我的任务', icon: '🛠️', color: '#f59e0b', url: '/pages/tasks/tasks', type: 'switch' },
      { name: 'AI 助手', icon: '🤖', color: '#0ea5e9', url: '/pages/ai/ai', type: 'switch' }
    ]
  },

  onShow() {
    // Check if token exists
    if (!app.globalData.token) {
      wx.reLaunch({
        url: '/pages/login/login'
      });
      return;
    }

    // Set User Info
    const userInfo = app.globalData.userInfo || {};
    const name = userInfo.realName || '未知用户';
    this.setData({
      realName: name,
      roleName: userInfo.roleName || '操作工',
      avatarLetter: name.charAt(0)
    });

    this.loadAllData();
  },

  onPullDownRefresh() {
    this.loadAllData(() => {
      wx.stopPullDownRefresh();
    });
  },

  loadAllData(cb) {
    Promise.all([
      this.loadMetrics(),
      this.loadTrend(),
      this.loadActiveAlarms()
    ]).then(() => {
      if (cb) cb();
    }).catch(() => {
      if (cb) cb();
    });
  },

  loadMetrics() {
    return request.get('/api/dashboard/metrics')
      .then(res => {
        const m = res.data || res;
        const metrics = [
          { title: '今日订单', value: m.todayOrders || 0, iconLetter: '订', color: '#3b82f6' },
          { title: '活跃工单', value: m.activeWorkOrders || 0, iconLetter: '单', color: '#8b5cf6' },
          { title: '待检任务', value: m.pendingQC || 0, iconLetter: '检', color: '#f59e0b' },
          { title: '合格率', value: (m.yieldRate || 100) + '%', iconLetter: '良', color: '#10b981' }
        ];

        this.setData({
          metrics,
          yieldRate: m.yieldRate || 100
        });

        this.updateCircleProgress(m.yieldRate || 100);
      })
      .catch(err => {
        console.error('Metrics loading failed', err);
      });
  },

  loadTrend() {
    return request.get('/api/dashboard/production-trend')
      .then(res => {
        const list = res.data || res || [];
        if (list.length === 0) return;
        
        // Render custom SVG line trend
        const width = 250; // width inside SVG coordinate
        const height = 80; // height inside SVG coordinate
        const startX = 30;
        const startY = 20;

        const maxVal = Math.max(...list.map(d => d.quantity || 0), 100) * 1.15;
        const points = [];
        const dots = [];

        list.forEach((item, index) => {
          const stepX = list.length > 1 ? width / (list.length - 1) : width;
          const x = startX + index * stepX;
          const qty = item.quantity || 0;
          // Invert y because (0,0) is top-left in SVG
          const y = startY + height - (qty / maxVal) * height;
          
          points.push(`${x},${y}`);
          dots.push({
            x,
            y,
            val: qty,
            label: item.date || ''
          });
        });

        const chartPoints = points.join(' ');
        const chartAreaPoints = `30,${startY + height} ${chartPoints} ${startX + width},${startY + height}`;

        this.setData({
          chartPoints,
          chartAreaPoints,
          chartDots: dots
        });
      })
      .catch(err => {
        console.error('Trend loading failed', err);
      });
  },

  loadActiveAlarms() {
    return request.get('/api/andon/active')
      .then(res => {
        const alarms = res.data || res || [];
        this.setData({
          activeAlarms: alarms
        });
      })
      .catch(err => {
        console.error('Alarms loading failed', err);
      });
  },

  updateCircleProgress(rate) {
    const r = 40;
    const perimeter = 2 * Math.PI * r;
    const offset = perimeter - (rate / 100) * perimeter;
    this.setData({
      strokeDashOffset: offset
    });
  },

  handleMenuClick(e) {
    const { item } = e.currentTarget.dataset;
    if (item.type === 'switch') {
      wx.switchTab({
        url: item.url
      });
    } else {
      wx.navigateTo({
        url: item.url
      });
    }
  },

  navToAndon() {
    wx.switchTab({
      url: '/pages/andon/andon'
    });
  },

  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          app.logout();
        }
      }
    });
  }
});
