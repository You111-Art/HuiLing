// webview.js
Page({
  data: {
    webUrl: '',
    pageTitle: '加载中...'
  },

  onLoad(options) {
    const { url, title } = options;
    
    if (url) {
      const decodedUrl = decodeURIComponent(url);
      this.setData({
        webUrl: decodedUrl,
        pageTitle: title || '网页浏览'
      });
    } else {
      wx.showToast({
        title: '链接地址错误',
        icon: 'none'
      });
      
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }
  },

  onShow() {
    // 页面显示时的逻辑
  },

  onHide() {
    // 页面隐藏时的逻辑
  },

  onUnload() {
    // 页面卸载时的逻辑
  },

  // 分享功能
  onShareAppMessage() {
    return {
      title: this.data.pageTitle,
      path: `/pages/webview/webview?url=${encodeURIComponent(this.data.webUrl)}&title=${this.data.pageTitle}`
    };
  },

  onShareTimeline() {
    return {
      title: this.data.pageTitle
    };
  }
});