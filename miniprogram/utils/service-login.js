const loginDialog = {
  showLoginDialog(afterLogin) {
    if (this.data.showLogin) return
    this.afterLogin = afterLogin
    this.setData({ showLogin: true })
  },
  hideLoginModal() {
    this.afterLogin = null
    this.setData({ showLogin: false })
  },
  onLoginSuccess() {
    const resume = this.afterLogin
    this.hideLoginModal()
    if (resume) return resume()
  }
}

function requireLogin(page, afterLogin) {
  if (wx.getStorageSync('token')) return true
  page.showLoginDialog(afterLogin)
  return false
}

function loginOptions(page, isCurrent = () => true) {
  return {
    onUnauthorized() {
      const pages = getCurrentPages()
      if (pages[pages.length - 1] === page && isCurrent()) requireLogin(page, () => page.load())
    }
  }
}

function currentPage() {
  const pages = getCurrentPages()
  return pages[pages.length - 1]
}

function promptLogin(page) {
  if (!page || currentPage() !== page || page.route === 'pages/login/login') return
  if (page.showLoginDialog) {
    page.showLoginDialog()
    return
  }
  if (page.openingLogin) return
  page.openingLogin = true
  wx.navigateTo({
    url: '/pages/login/login',
    fail: () => wx.showToast({ title: '登录页打开失败，请重试', icon: 'none' }),
    complete: () => { page.openingLogin = false }
  })
}

function handleUnauthorized(requestToken, page, onUnauthorized) {
  if ((wx.getStorageSync('token') || '') !== (requestToken || '')) return
  wx.removeStorageSync('token')
  wx.removeStorageSync('userInfo')
  getApp().globalData.userInfo = null
  if (onUnauthorized) onUnauthorized()
  else promptLogin(page)
}

module.exports = { loginDialog, requireLogin, loginOptions, currentPage, handleUnauthorized }
