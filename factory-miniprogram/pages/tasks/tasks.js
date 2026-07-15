const app = getApp();
const request = require('../../utils/request');

Page({
  data: {
    tasks: [],
    loading: false,
    currentStep: null,
    showReport: false,
    startLoading: false,
    submitLoading: false,
    scanCode: '',
    reportForm: {
      workOrderStepId: null,
      reportType: 2,
      goodQty: 0,
      defectQty: 0,
      remark: '',
      defects: []
    }
  },

  onShow() {
    if (!app.globalData.token) {
      wx.reLaunch({ url: '/pages/login/login' });
      return;
    }
    this.loadTasks();
  },

  onPullDownRefresh() {
    this.loadTasks().then(() => {
      wx.stopPullDownRefresh();
    }).catch(() => {
      wx.stopPullDownRefresh();
    });
  },

  loadTasks() {
    if (this.data.loading) return Promise.resolve();
    this.setData({ loading: true });

    return request.get('/api/operator/tasks')
      .then(res => {
        const list = res.data || res || [];
        this.setData({
          tasks: list,
          loading: false
        });

        // Sync current selected task if it still exists in the task list
        if (this.data.currentStep) {
          const matched = list.find(t => t.id === this.data.currentStep.id);
          if (matched) {
            this.setData({ currentStep: matched });
          } else {
            this.setData({ currentStep: null, showReport: false });
          }
        }
      })
      .catch(err => {
        this.setData({ loading: false });
        console.error('Operator tasks loading failed', err);
      });
  },

  onScanInput(e) {
    this.setData({ scanCode: e.detail.value });
  },

  triggerScan() {
    wx.scanCode({
      onlyFromCamera: false,
      scanType: ['barCode', 'qrCode'],
      success: (res) => {
        const code = res.result ? res.result.trim() : '';
        if (!code) return;
        this.matchAndSelectTask(code);
      },
      fail: () => {
        wx.showToast({ title: '扫码取消', icon: 'none' });
      }
    });
  },

  matchAndSelectTask(code) {
    const matched = this.data.tasks.find(t => t.workOrderId == code || t.id == code || t.stepName.indexOf(code) >= 0);
    if (matched) {
      this.doSelectTask(matched);
      wx.showToast({
        title: `已选中: ${matched.stepName}`,
        icon: 'success'
      });
    } else {
      wx.showToast({
        title: '未匹配到任何待办工序',
        icon: 'none'
      });
    }
  },

  selectTask(e) {
    const item = e.currentTarget.dataset.item;
    this.doSelectTask(item);
  },

  doSelectTask(item) {
    this.setData({
      currentStep: item,
      showReport: false,
      reportForm: {
        workOrderStepId: item.id,
        reportType: 2,
        goodQty: 0,
        defectQty: 0,
        remark: '',
        defects: []
      }
    });
  },

  clearSelectedTask() {
    this.setData({
      currentStep: null,
      showReport: false
    });
  },

  handleStartWork() {
    this.setData({ startLoading: true });
    
    request.post('/api/operator/start', {
      workOrderStepId: this.data.currentStep.id,
      reportType: 1
    })
      .then(() => {
        this.setData({ startLoading: false });
        wx.showToast({ title: '已开工', icon: 'success' });
        
        // Reload list to update status
        this.loadTasks();
      })
      .catch(() => {
        this.setData({ startLoading: false });
      });
  },

  openReport() {
    this.setData({ showReport: true });
  },

  closeReport() {
    this.setData({ showReport: false });
  },

  adjustQty(e) {
    const { field, amt } = e.currentTarget.dataset;
    const currentVal = parseInt(this.data.reportForm[field] || 0, 10);
    const newVal = Math.max(0, currentVal + parseInt(amt, 10));
    
    this.setData({
      [`reportForm.${field}`]: newVal
    });

    // If defectQty is adjusted and is larger than defects array length, auto-add a row
    if (field === 'defectQty' && newVal > this.data.reportForm.defects.length) {
      this.addDefect();
    }
  },

  onQtyInput(e) {
    const { field } = e.currentTarget.dataset;
    const val = Math.max(0, parseInt(e.detail.value || 0, 10));
    
    this.setData({
      [`reportForm.${field}`]: val
    });

    if (field === 'defectQty' && val > this.data.reportForm.defects.length) {
      this.addDefect();
    }
  },

  onRemarkInput(e) {
    this.setData({
      'reportForm.remark': e.detail.value
    });
  },

  onDefectCodeInput(e) {
    const idx = e.currentTarget.dataset.idx;
    this.setData({
      [`reportForm.defects[${idx}].defectCode`]: e.detail.value
    });
  },

  onDefectQtyInput(e) {
    const idx = e.currentTarget.dataset.idx;
    const qty = Math.max(1, parseInt(e.detail.value || 1, 10));
    this.setData({
      [`reportForm.defects[${idx}].quantity`]: qty
    });
  },

  addDefect() {
    const defects = this.data.reportForm.defects;
    defects.push({ defectCode: '', quantity: 1 });
    this.setData({
      'reportForm.defects': defects
    });
  },

  removeDefect(e) {
    const idx = e.currentTarget.dataset.idx;
    const defects = this.data.reportForm.defects;
    defects.splice(idx, 1);
    this.setData({
      'reportForm.defects': defects
    });
  },

  submitWorkReport() {
    const { goodQty, defectQty, defects, remark } = this.data.reportForm;
    const totalQty = goodQty + defectQty;
    
    if (totalQty <= 0) {
      wx.showToast({
        title: '报工总数量必须大于0',
        icon: 'none'
      });
      return;
    }

    if (defectQty > 0) {
      // Validate defect codes
      for (let i = 0; i < defects.length; i++) {
        if (!defects[i].defectCode.trim()) {
          wx.showToast({
            title: '请输入完整的不良代码原因',
            icon: 'none'
          });
          return;
        }
      }
    }

    this.setData({ submitLoading: true });

    const payload = {
      workOrderStepId: this.data.currentStep.id,
      reportType: 2,
      goodQty,
      defectQty,
      remark,
      defects: defectQty > 0 ? defects : null
    };

    request.post('/api/operator/report', payload)
      .then(() => {
        this.setData({
          submitLoading: false,
          showReport: false,
          currentStep: null
        });
        wx.showToast({ title: '报工成功', icon: 'success' });
        
        // Reload list
        this.loadTasks();
      })
      .catch(() => {
        this.setData({ submitLoading: false });
      });
  }
});
