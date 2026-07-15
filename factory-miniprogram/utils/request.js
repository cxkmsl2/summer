function request(options = {}) {
  const app = getApp();
  const url = `${app.globalData.baseUrl}${options.url}`;
  
  const headers = {
    'content-type': 'application/json',
    ...(options.header || {})
  };

  if (app.globalData.token) {
    headers['Authorization'] = `Bearer ${app.globalData.token}`;
  }

  return new Promise((resolve, reject) => {
    wx.request({
      url,
      method: options.method || 'GET',
      data: options.data || {},
      header: headers,
      timeout: 15000,
      success(res) {
        const { statusCode, data } = res;
        
        if (statusCode === 401) {
          wx.showToast({
            title: '登录已过期，请重新登录',
            icon: 'none',
            duration: 2000
          });
          app.logout();
          reject(new Error('Unauthorized'));
          return;
        }

        if (statusCode !== 200) {
          const errMsg = data.msg || data.message || `请求失败(${statusCode})`;
          wx.showToast({
            title: errMsg,
            icon: 'none',
            duration: 2000
          });
          reject(new Error(errMsg));
          return;
        }

        // Handle standard backend Result wrapper { code, data, msg }
        if (data && data.code !== undefined && data.code !== 200) {
          wx.showToast({
            title: data.msg || '操作失败',
            icon: 'none',
            duration: 2000
          });
          if (data.code === 401) {
            app.logout();
          }
          reject(new Error(data.msg || 'Business Error'));
          return;
        }

        resolve(data);
      },
      fail(err) {
        wx.showToast({
          title: '网络连接失败，请检查设置',
          icon: 'none',
          duration: 2000
        });
        reject(err);
      }
    });
  });
}

module.exports = {
  get(url, data = {}, header = {}) {
    return request({ url, method: 'GET', data, header });
  },
  post(url, data = {}, header = {}) {
    return request({ url, method: 'POST', data, header });
  },
  put(url, data = {}, header = {}) {
    return request({ url, method: 'PUT', data, header });
  },
  delete(url, data = {}, header = {}) {
    return request({ url, method: 'DELETE', data, header });
  }
};
