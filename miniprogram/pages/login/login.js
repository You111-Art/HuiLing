Page({
  closeLogin() {
    const pages = getCurrentPages()
    if (pages[pages.length - 1] !== this) return
    if (pages.length === 1) {
      wx.switchTab({ url: '/pages/index/index' })
      return
    }
    wx.navigateBack({ delta: 1 })
  },
  onLoginSuccess() {
    this.getOpenerEventChannel()?.emit('loggedIn')
    this.closeLogin()
  }
})
