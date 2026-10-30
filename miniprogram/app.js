// app.js
const authService = require('./services/authService.js')
const config = require('./utils/config.js')

App({
  globalData: {
    userInfo: null,
    cityInfo: {
      name: '智慧城市',
      code: '001'
    },
    baseURL: config.baseURL
  },

  onLaunch() {
    console.log('小程序启动')

    // 展示本地存储能力
    const logs = wx.getStorageSync('logs') || []
    logs.unshift(Date.now())
    wx.setStorageSync('logs', logs)

    // 初始化应用
    this.initApp()

    // 检查更新
    this.checkUpdate()
  },

  async initApp() {
    try {
      // 1. 检查本地登录状态
      const hasLocalAuth = await authService.checkAutoLogin()

      if (hasLocalAuth) {
        console.log('自动登录成功')
        this.globalData.userInfo = authService.getLocalUserInfo()
      } else {
        console.log('需要重新登录')
        // 获取微信登录code，但不立即登录
        this.getWechatCode()
      }
    } catch (error) {
      console.error('应用初始化失败:', error)
      // 获取微信登录code作为备选方案
      this.getWechatCode()
    }
  },

  // 获取微信登录code
  getWechatCode() {
    wx.login({
      success: res => {
        console.log('获取微信code成功:', res.code)
        // 将code存储起来，供登录时使用
        wx.setStorageSync('wechatCode', res.code)
      },
      fail: error => {
        console.error('获取微信code失败:', error)
      }
    })
  },

  // 执行微信登录
  async doWechatLogin(userInfo = null) {
    try {
      // 获取最新的code
      const code = await this.getLatestWechatCode()

      // 调用登录API
      const loginResult = await authService.wechatLogin(code, userInfo)

      // 更新全局用户信息
      this.globalData.userInfo = loginResult.userInfo

      console.log('微信登录成功:', loginResult)
      return loginResult
    } catch (error) {
      console.error('微信登录失败:', error)
      throw error
    }
  },

  // 获取最新的微信code
  getLatestWechatCode() {
    return new Promise((resolve, reject) => {
      wx.login({
        success: res => {
          if (res.code) {
            resolve(res.code)
          } else {
            reject(new Error('获取微信code失败'))
          }
        },
        fail: reject
      })
    })
  },

  checkUpdate() {
    const updateManager = wx.getUpdateManager()
    updateManager.onCheckForUpdate(function (res) {
      console.log('检查更新结果:', res.hasUpdate)
    })
    updateManager.onUpdateReady(function () {
      wx.showModal({
        title: '更新提示',
        content: '新版本已经准备好，是否重启应用？',
        success: function (res) {
          if (res.confirm) {
            updateManager.applyUpdate()
          }
        }
      })
    })
  }
})