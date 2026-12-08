// profile.js
const authService = require('../../services/authService.js')
const { DEFAULT_AVATAR, normalizeUserInfo } = require('../../utils/user-info')
const http = require('../../utils/request')
const { loginDialog } = require('../../utils/service-login')
const { imageUrl, onImageError } = require('../../utils/image')
const DEFAULT_BANNER = '/images/home/lake.jpg'

Component({
  data: {
    bannerImage: DEFAULT_BANNER,
    hasUnreadNotifications: false,
    userInfo: {},
    hasUserInfo: false,
    showLogin: false
  },

  lifetimes: {
    detached() { clearInterval(this.notificationTimer) },
    attached() {
      this.checkLoginStatus()
    }
  },

  pageLifetimes: {
    show() {
      // 页面显示时刷新用户信息
      this.refreshUserInfo()
      this.refreshUnreadNotifications()
      clearInterval(this.notificationTimer)
      this.notificationTimer = setInterval(() => this.refreshUnreadNotifications(), 15000)
    },
    hide() {
      clearInterval(this.notificationTimer)
    }
  },

  methods: {
    ...loginDialog,
    onImageError,
    async onShow() {
      const version = this.bannerVersion = (this.bannerVersion || 0) + 1
      try {
        const settings = await http.get('/profile/page-settings', {}, { silentHttpStatuses: [404, 500] })
        if (version === this.bannerVersion) {
          this.setData({ bannerImage: settings.bannerImage ? imageUrl(settings.bannerImage) : DEFAULT_BANNER })
        }
      } catch (error) {
        console.warn('获取我的页顶部横幅失败', error)
      }
    },
    async refreshUnreadNotifications() {
      const token = wx.getStorageSync('token')
      if (!token) {
        this.setData({ hasUnreadNotifications: false })
        return
      }
      try {
        const count = await http.get('/notifications/unread-count')
        if (wx.getStorageSync('token') === token) this.setData({ hasUnreadNotifications: Number(count) > 0 })
      } catch (error) {
        console.warn('获取未读消息失败', error)
      }
    },
    // 刷新用户信息
    async refreshUserInfo() {
      if (!authService.isLoggedIn()) {
        this.setData({ userInfo: {}, hasUserInfo: false }); return
      }
      try {
        // 检查是否需要强制刷新
        const needRefresh = wx.getStorageSync('needRefreshProfile')
        if (needRefresh) {
          wx.removeStorageSync('needRefreshProfile')
        }

        // 首先从本地存储获取最新的用户信息
        const localUserInfo = wx.getStorageSync('userInfo')

        if (localUserInfo && Object.keys(localUserInfo).length > 0) {
          const normalized = normalizeUserInfo(localUserInfo)

          // 同步到全局数据
          const app = getApp()
          if (app) {
            app.globalData.userInfo = normalized
          }

          // 强制更新页面数据
          this.setData({
            userInfo: normalized,
            hasUserInfo: true
          })
        } else {
          // 如果本地没有数据，检查登录状态
          await this.checkLoginStatus()
        }
      } catch (error) {
        console.error('刷新用户信息失败:', error)
        await this.checkLoginStatus()
      }
    },

    // 检查登录状态
    async checkLoginStatus() {
      if (!authService.isLoggedIn()) {
        this.setData({ userInfo: {}, hasUserInfo: false }); return
      }
      try {
        // 如果已经有用户信息，不要覆盖
        if (this.data.hasUserInfo && this.data.userInfo && Object.keys(this.data.userInfo).length > 0) {
          return
        }

        // 先从全局数据获取用户信息
        const app = getApp()
        if (app && app.globalData.userInfo && Object.keys(app.globalData.userInfo).length > 0) {
          this.setData({
            userInfo: app.globalData.userInfo,
            hasUserInfo: true
          })
          return
        }

        // 检查本地登录状态
        if (authService.isLoggedIn()) {
          const userInfo = authService.getLocalUserInfo()

          if (userInfo && Object.keys(userInfo).length > 0) {
            const normalized = normalizeUserInfo(userInfo)
            this.setData({
              userInfo: normalized,
              hasUserInfo: true
            })

            // 确保全局数据也被更新
            if (app) {
              app.globalData.userInfo = normalized
            }
          }
        } else {
          this.setData({
            userInfo: {},
            hasUserInfo: false
          })
        }
      } catch (error) {
        console.error('检查登录状态失败:', error)
        this.setData({
          userInfo: {},
          hasUserInfo: false
        })
      }
    },

    // 显示登录弹窗
    showLoginModal() {
      // 已登录则直接跳编辑资料
      if (this.data.hasUserInfo) {
        this.editProfile()
        return
      }
      this.showLoginDialog()
    },
    onLoginSuccess(event) {
      this.setData({ userInfo: event.detail, hasUserInfo: true })
      loginDialog.onLoginSuccess.call(this)
    },

    // 头像加载失败时回退为默认头像
    onAvatarError() {
      this.setData({
        'userInfo.avatarUrl': DEFAULT_AVATAR,
        'userInfo.avatar': DEFAULT_AVATAR
      })
    },

    // 功能卡片点击
    onFunctionCardTap(e) {
      const type = e.currentTarget.dataset.type

      // 检查登录状态
      if (!this.data.hasUserInfo && type !== 'messages') {
        this.showLoginDialog(() => this.onFunctionCardTap(e))
        return
      }

      switch (type) {
        case 'profile':
          if (this.data.hasUserInfo) {
            wx.navigateTo({
              url: '/pages/profile-edit/profile-edit'
            })
          }
          break
        case 'tasks':
          wx.showToast({
            title: '该功能开发中',
            icon: 'none'
          })
          break
        case 'messages':
          wx.navigateTo({ url: '/pages/profile/notifications/list' })
          break
        default:
          wx.showToast({
            title: '功能开发中',
            icon: 'none'
          })
      }
    },

    // Component 构造的页面需在 methods 中声明页面分享回调。
    onShareAppMessage() {
      return {
        title: '智慧安定 · 让生活更便捷，让服务更贴心',
        path: '/pages/index/index',
        // 使用公共图片，避免默认截图包含个人中心的昵称、头像或手机号。
        imageUrl: '/images/fenghuilin-share.png'
      }
    },

    // 底部菜单点击
    onBottomMenuTap(e) {
      const type = e.currentTarget.dataset.type

      switch (type) {
        case 'help':
          wx.navigateTo({ url: '/pages/profile/help-center/help-center' })
          break
        case 'feedback':
          wx.navigateTo({
            url: '/pages/profile/feedback/feedback'
          })
          break
        case 'about':
          wx.navigateTo({ url: '/pages/profile/about/about' })
          break
        default:
          wx.showToast({
            title: '功能开发中',
            icon: 'none'
          })
      }
    },

    // 编辑资料
    editProfile() {
      if (!this.data.hasUserInfo) {
        this.showLoginModal()
        return
      }

      wx.navigateTo({
        url: '/pages/profile-edit/profile-edit'
      })
    },

    // 退出登录
    async logout() {
      wx.showModal({
        title: '退出登录',
        content: '确定要退出登录吗？',
        confirmColor: '#ff4d4f',
        success: async (res) => {
          if (res.confirm) {
            try {
              wx.showLoading({
                title: '退出中...',
                mask: true
              })

              // 调用后端退出登录API
              await authService.logout()

              wx.hideLoading()

              // 更新页面状态
              this.setData({
                userInfo: {},
                hasUserInfo: false
              })

              wx.showToast({
                title: '已退出登录',
                icon: 'success'
              })
            } catch (error) {
              wx.hideLoading()
              console.error('退出登录失败:', error)

              // 即使API调用失败，也要清除本地数据
              authService.clearLocalAuth()
              this.setData({
                userInfo: {},
                hasUserInfo: false
              })

              wx.showToast({
                title: '已退出登录',
                icon: 'success'
              })
            }
          }
        }
      })
    }
  }
})
