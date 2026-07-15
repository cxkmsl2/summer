const app = getApp();
const request = require('../../utils/request');

Page({
  data: {
    activeTab: 0,
    inspections: [],
    loading: false,
    submitLoading: false,
    typeNames: ['IQC (来料检验)', 'IPQC (过程检验)', 'OQC (出货检验)'],
    resultNames: ['合格 (PASS)', '不合格 (FAIL)'],
    form: {
      typeIndex: 1, // default IPQC
      sourceId: '',
      sampleQty: 5,
      defectQty: 0,
      resultIndex: 0 // default PASS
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

  switchTab(e) {
    const idx = parseInt(e.currentTarget.dataset.idx, 10);
    this.setData({ activeTab: idx });
    if (idx === 0) {
      this.loadData();
    }
  },

  loadData() {
    if (this.data.loading) return Promise.resolve();
    this.setData({ loading: true });

    return request.get('/api/qc', { page: 1, pageSize: 30 })
      .then(res => {
        const pageData = res.data || res;
        const records = pageData.records || [];
        this.setData({
          inspections: records,
          loading: false
        });
      })
      .catch(err => {
        this.setData({ loading: false });
        console.error('QA records load failed', err);
      });
  },

  onInputVal(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({
      [`form.${field}`]: e.detail.value
    });
  },

  onTypeChange(e) {
    this.setData({
      'form.typeIndex': parseInt(e.detail.value, 10)
    });
  },

  onResultChange(e) {
    this.setData({
      'form.resultIndex': parseInt(e.detail.value, 10)
    });
  },

  adjustQty(e) {
    const { field, amt } = e.currentTarget.dataset;
    const currentVal = parseInt(this.data.form[field] || 0, 10);
    const newVal = Math.max(0, currentVal + parseInt(amt, 10));

    this.setData({
      [`form.${field}`]: newVal
    });

    // If defectQty is adjusted to be > 0, auto-switch result to FAIL
    if (field === 'defectQty') {
      if (newVal > 0) {
        this.setData({ 'form.resultIndex': 1 }); // FAIL
      } else {
        this.setData({ 'form.resultIndex': 0 }); // PASS
      }
    }
  },

  onQtyInput(e) {
    const { field } = e.currentTarget.dataset;
    const val = Math.max(0, parseInt(e.detail.value || 0, 10));
    
    this.setData({
      [`form.${field}`]: val
    });

    if (field === 'defectQty') {
      if (val > 0) {
        this.setData({ 'form.resultIndex': 1 });
      } else {
        this.setData({ 'form.resultIndex': 0 });
      }
    }
  },

  submitQc() {
    const { typeIndex, sourceId, sampleQty, defectQty, resultIndex } = this.data.form;
    
    if (!sourceId.toString().trim()) {
      wx.showToast({ title: '请输入关联单据编号ID', icon: 'none' });
      return;
    }
    if (sampleQty <= 0) {
      wx.showToast({ title: '抽样数必须大于0', icon: 'none' });
      return;
    }
    if (defectQty > sampleQty) {
      wx.showToast({ title: '不合格数不能大于抽样数', icon: 'none' });
      return;
    }

    this.setData({ submitLoading: true });

    const payload = {
      inspectionType: typeIndex + 1,
      sourceId: parseInt(sourceId, 10),
      sampleQty,
      defectQty,
      result: resultIndex === 0 ? 1 : 2
    };

    request.post('/api/qc', payload)
      .then(() => {
        this.setData({
          submitLoading: false,
          activeTab: 0,
          form: {
            typeIndex: 1,
            sourceId: '',
            sampleQty: 5,
            defectQty: 0,
            resultIndex: 0
          }
        });
        wx.showToast({ title: '检验报告已提交', icon: 'success' });
        this.loadData();
      })
      .catch(() => {
        this.setData({ submitLoading: false });
      });
  }
});
