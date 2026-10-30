// compliance.js
Page({
  data: {},

  // 同意条款并返回
  agreeAndBack() {
    // 设置已同意标志
    wx.setStorageSync('agreeCompliance', true);
    
    // 返回上一页
    wx.navigateBack();
  },

  // 返回上一页
  goBack() {
    wx.navigateBack();
  }
});