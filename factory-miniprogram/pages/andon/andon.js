const app = getApp();
const request = require('../../utils/request');

Page({
  data: {
    calls: [],
    loading: false,
    showTriggerModal: false,
    submitLoading: false,
    callTypes: ['缺料', '设备故障', '质量问题', '其他'],
    typeIndex: 0,
    andonForm: {
      workCenter: '',
      callType: '缺料',
      description: ''
    },
    statusStyles: {
      1: 'badge-danger',
      2: 'badge-warning',
      3: 'badge-success'
    }
  },

  onShow() {
    if (!app.globalData.token) {
      wx.reLaunch({ url: '/pages/login/login' });
      return;
    }
    this.loadData();
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh();
    }).catch(() => {
      wx.stopPullDownRefresh();
    });
  },

  loadData() {
    if (this.data.loading) return Promise.resolve();
    this.setData({ loading: true });

    return request.get('/api/andon/active')
      .then(res => {
        const list = res.data || res || [];
        this.setData({
          calls: list,
          loading: false
        });
      })
      .catch(err => {
        this.setData({ loading: false });
        console.error('Active Andon loading failed', err);
      });
  },

  openTrigger() {
    this.setData({
      showTriggerModal: true,
      typeIndex: 0,
      andonForm: {
        workCenter: '',
        callType: this.data.callTypes[0],
        description: ''
      }
    });
  },

  closeTrigger() {
    this.setData({ showTriggerModal: false });
  },

  onInputCenter(e) {
    this.setData({
      'andonForm.workCenter': e.detail.value
    });
  },

  onTypeChange(e) {
    const val = parseInt(e.detail.value, 10);
    this.setData({
      typeIndex: val,
      'andonForm.callType': this.data.callTypes[val]
    });
  },

  onInputDesc(e) {
    this.setData({
      'andonForm.description': e.detail.value
    });
  },

  submitTrigger() {
    const { workCenter, callType, description } = this.data.andonForm;
    if (!workCenter.trim()) {
      wx.showToast({ title: '请输入工作中心', icon: 'none' });
      return;
    }

    this.setData({ submitLoading: true });

    const payload = {
      workCenter: workCenter.trim(),
      callType,
      description: description.trim()
    };

    request.post('/api/andon', payload)
      .then(() => {
        this.setData({
          submitLoading: false,
          showTriggerModal: false
        });
        wx.showToast({ title: '异常已上报', icon: 'success' });
        this.loadData();
      })
      .catch(() => {
        this.setData({ submitLoading: false });
      });
  },

  handleCall(e) {
    const id = e.currentTarget.dataset.id;
    wx.showLoading({ title: '处理中...' });
    
    request.put(`/api/andon/${id}/handle`)
      .then(() => {
        wx.hideLoading();
        wx.showToast({ title: '已成功接单', icon: 'success' });
        this.loadData();
      })
      .catch(() => {
        wx.hideLoading();
      });
  },

  resolveCall(e) {
    const id = e.currentTarget.dataset.id;
    wx.showLoading({ title: '处理中...' });
    
    // Resolve requires an empty body (or DTO with handlerId, backend automatically gets principal)
    request.put(`/api/andon/${id}/resolve`, {})
      .then(() => {
        wx.hideLoading();
        wx.showToast({ title: '异常已标记解决', icon: 'success' });
        this.loadData();
      })
      .catch(() => {
        wx.hideLoading();
      });
  }
});
