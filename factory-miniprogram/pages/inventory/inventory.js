const app = getApp();
const request = require('../../utils/request');

Page({
  data: {
    list: [],
    filteredList: [],
    searchKeyword: '',
    loading: false
  },

  onShow() {
    if (!app.globalData.token) {
      wx.reLaunch({ url: '/pages/login/login' });
      return;
    }
    this.loadInventory();
  },

  loadInventory() {
    this.setData({ loading: true });

    // Request large page size for client-side search convenience
    request.get('/api/inventory', { page: 1, pageSize: 100 })
      .then(res => {
        const pageData = res.data || res;
        const records = pageData.records || [];
        this.setData({
          list: records,
          loading: false
        }, () => {
          this.filterList();
        });
      })
      .catch(err => {
        this.setData({ loading: false });
        console.error('Inventory load failed', err);
      });
  },

  onSearchInput(e) {
    this.setData({
      searchKeyword: e.detail.value
    }, () => {
      this.filterList();
    });
  },

  filterList() {
    const kw = this.data.searchKeyword.trim().toLowerCase();
    if (!kw) {
      this.setData({
        filteredList: this.data.list
      });
      return;
    }

    const filtered = this.data.list.filter(item => {
      const name = (item.materialName || '').toLowerCase();
      const code = (item.materialCode || '').toLowerCase();
      const batch = (item.batchNo || '').toLowerCase();
      return name.includes(kw) || code.includes(kw) || batch.includes(kw);
    });

    this.setData({
      filteredList: filtered
    });
  }
});
