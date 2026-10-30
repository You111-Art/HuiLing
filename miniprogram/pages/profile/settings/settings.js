// settings.js
const app = getApp()

Page({
  data: {
    hasUserInfo: false,
    userInfo: {}
  },

  onLoad() {
    this.checkLoginStatus()
  },

  onShow() {
    this.checkLoginStatus()
  },

  // 检查登录状态
  checkLoginStatus() {
    const userInfo = wx.getStorageSync('userInfo')
    if (userInfo) {
      this.setData({
        userInfo: userInfo,
        hasUserInfo: true
      })
    } else {
      this.setData({
        hasUserInfo: false,
        userInfo: {}
      })
    }
  },

  // 返回上一页
  goBack() {
    wx.navigateBack()
  },

  // 清除缓存
  clearCache() {
    wx.showModal({
      title: '提示',
      content: '确定要清除缓存吗？',
      success: (res) => {
        if (res.confirm) {
          // 清除本地存储（除了用户信息）
          const userInfo = wx.getStorageSync('userInfo')
          wx.clearStorageSync()
          if (userInfo) {
            wx.setStorageSync('userInfo', userInfo)
          }
          wx.showToast({
            title: '缓存已清除',
            icon: 'success'
          })
        }
      }
    })
  },

  // 检查更新
  checkUpdate() {
    if (wx.canIUse('getUpdateManager')) {
      const updateManager = wx.getUpdateManager()
      updateManager.checkForUpdate({
        success: (res) => {
          if (res.hasUpdate) {
            wx.showModal({
              title: '更新提示',
              content: '新版本已经准备好，是否重启应用？',
              success: (res) => {
                if (res.confirm) {
                  updateManager.applyUpdate()
                }
              }
            })
          } else {
            wx.showToast({
              title: '已是最新版本',
              icon: 'success'
            })
          }
        },
        fail: () => {
          wx.showToast({
            title: '检查更新失败',
            icon: 'none'
          })
        }
      })
    } else {
      wx.showToast({
        title: '当前版本不支持',
        icon: 'none'
      })
    }
  },

  // 显示关于我们
  showAbout() {
    wx.showModal({
      title: '关于我们',
      content: '智慧城市小程序\n版本：1.0.0\n为您提供便民服务',
      showCancel: false
    })
  },

  // 显示隐私政策
  showPrivacy() {
    wx.showModal({
      title: '隐私政策',
      content: '我们重视您的隐私保护，详细政策请查看相关页面。',
      showCancel: false
    })
  },

  // 退出登录
  logout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          // 清除用户信息
          wx.removeStorageSync('userInfo')
          app.globalData.userInfo = null
          
          // 更新状态
          this.setData({
            userInfo: {},
            hasUserInfo: false
          })
          
          wx.showToast({
            title: '已退出登录',
            icon: 'success'
          })
          
          // 返回个人中心页面
          setTimeout(() => {
            wx.navigateBack()
          }, 1500)
        }
      }
    })
  }
})