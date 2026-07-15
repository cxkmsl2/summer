const app = getApp();
const request = require('../../utils/request');

Page({
  data: {
    id: null,
    detail: null,
    loading: true,
    percent: 0,
    statusStyles: {
      1: 'badge-warning',
      2: 'badge-info',
      3: 'badge-info',
      4: 'badge-success',
      5: 'badge-danger'
    },
    stepStyles: {
      1: 'step-pending',
      2: 'step-running',
      3: 'step-completed'
    }
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ id: options.id }, () => {
        this.loadDetail();
      });
    } else {
      wx.showToast({
        title: '无效的工单ID',
        icon: 'none'
      });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }
  },

  loadDetail() {
    this.setData({ loading: true });
    
    request.get(`/api/work-orders/${this.data.id}`)
      .then(res => {
        const detail = res.data || res;
        const qty = detail.quantity || 1;
        const comp = detail.completedQty || 0;
        const percent = Math.min(Math.round((comp / qty) * 100), 100);

        this.setData({
          detail,
          percent,
          loading: false
        });
      })
      .catch(err => {
        this.setData({ loading: false });
        console.error('Work order details loading failed', err);
      });
  }
});
