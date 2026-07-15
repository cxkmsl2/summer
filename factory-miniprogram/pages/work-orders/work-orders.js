const app = getApp();
const request = require('../../utils/request');
const util = require('../../utils/util');

Page({
  data: {
    list: [],
    page: 1,
    pageSize: 10,
    total: 0,
    loading: false,
    noMore: false,
    activeTab: 0,
    queryWoNo: '',
    isPlannerOrAdmin: false,
    tabs: [
      { name: '全部', value: 0 },
      { name: '待下达', value: 1 },
      { name: '生产中', value: 3 },
      { name: '已完工', value: 4 }
    ],
    statusStyles: {
      1: 'badge-warning',
      2: 'badge-info',
      3: 'badge-info',
      4: 'badge-success',
      5: 'badge-danger'
    },
    // Release modal state
    showReleaseModal: false,
    planStartDate: '',
    planEndDate: '',
    currentReleaseId: null,
    submitLoading: false
  },

  onShow() {
    if (!app.globalData.token) {
      wx.reLaunch({ url: '/pages/login/login' });
      return;
    }

    // Role check
    const role = app.globalData.userInfo?.roleCode || '';
    const isPlannerOrAdmin = role === 'admin' || role === 'planner';
    
    this.setData({
      isPlannerOrAdmin,
      page: 1,
      list: [],
      noMore: false
    }, () => {
      this.loadData(true);
    });
  },

  onPullDownRefresh() {
    this.setData({
      page: 1,
      list: [],
      noMore: false
    }, () => {
      this.loadData(true).then(() => {
        wx.stopPullDownRefresh();
      }).catch(() => {
        wx.stopPullDownRefresh();
      });
    });
  },

  loadData(isRefresh = false) {
    if (this.data.loading) return Promise.resolve();
    this.setData({ loading: true });

    const params = {
      page: this.data.page,
      pageSize: this.data.pageSize,
      woNo: this.data.queryWoNo
    };

    if (this.data.activeTab > 0) {
      params.status = this.data.activeTab;
    }

    return request.get('/api/work-orders', params)
      .then(res => {
        const pageData = res.data || res;
        const records = pageData.records || [];
        const total = pageData.total || 0;
        
        // Map percent progress
        const mappedRecords = records.map(item => {
          const qty = item.quantity || 1;
          const comp = item.completedQty || 0;
          return {
            ...item,
            percent: Math.min(Math.round((comp / qty) * 100), 100)
          };
        });

        const newList = isRefresh ? mappedRecords : this.data.list.concat(mappedRecords);
        const noMore = newList.length >= total;

        this.setData({
          list: newList,
          total,
          noMore,
          loading: false
        });
      })
      .catch(err => {
        this.setData({ loading: false });
        console.error('Work orders loading failed', err);
      });
  },

  loadMore() {
    if (this.data.noMore || this.data.loading) return;
    this.setData({
      page: this.data.page + 1
    }, () => {
      this.loadData();
    });
  },

  onSearchInput(e) {
    this.setData({ queryWoNo: e.detail.value });
  },

  searchData() {
    this.setData({
      page: 1,
      list: [],
      noMore: false
    }, () => {
      this.loadData(true);
    });
  },

  onTabChange(e) {
    const val = e.currentTarget.dataset.val;
    this.setData({
      activeTab: val,
      page: 1,
      list: [],
      noMore: false
    }, () => {
      this.loadData(true);
    });
  },

  viewDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/work-order-detail/work-order-detail?id=${id}`
    });
  },

  openRelease(e) {
    const id = e.currentTarget.dataset.id;
    const today = new Date();
    const tomorrow = new Date();
    tomorrow.setDate(today.getDate() + 1);

    this.setData({
      currentReleaseId: id,
      showReleaseModal: true,
      planStartDate: util.formatDate(today),
      planEndDate: util.formatDate(tomorrow)
    });
  },

  closeRelease() {
    this.setData({ showReleaseModal: false });
  },

  onStartDateChange(e) {
    this.setData({ planStartDate: e.detail.value });
  },

  onEndDateChange(e) {
    this.setData({ planEndDate: e.detail.value });
  },

  doRelease() {
    const { currentReleaseId, planStartDate, planEndDate } = this.data;
    if (!planStartDate || !planEndDate) {
      wx.showToast({ title: '日期选择不完整', icon: 'none' });
      return;
    }

    this.setData({ submitLoading: true });
    
    // Release API requires planStartTime and planEndTime
    const releaseData = {
      planStartTime: `${planStartDate} 08:00:00`,
      planEndTime: `${planEndDate} 18:00:00`
    };

    request.put(`/api/work-orders/${currentReleaseId}/release`, releaseData)
      .then(() => {
        this.setData({
          submitLoading: false,
          showReleaseModal: false
        });
        wx.showToast({ title: '下达成功', icon: 'success' });
        // Refresh list
        this.searchData();
      })
      .catch(() => {
        this.setData({ submitLoading: false });
      });
  },

  handleClose(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定要关闭该工单吗？关闭后将无法再修改和报工。',
      success: (res) => {
        if (res.confirm) {
          request.put(`/api/work-orders/${id}/close`)
            .then(() => {
              wx.showToast({ title: '已关闭', icon: 'success' });
              this.searchData();
            });
        }
      }
    });
  }
});
