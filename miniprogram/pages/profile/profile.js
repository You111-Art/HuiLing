// profile.js
const app = getApp()
const authService = require('../../services/authService.js')
const config = require('../../utils/config.js')
const http = require('../../utils/request')

// 默认头像
const DEFAULT_AVATAR = '/images/user-default.png'

// 用户协议与隐私政策文本
const AGREEMENT_TEXTS = {
  user: {
    title: '用户服务协议',
    content: '欢迎使用智慧安定小程序。在使用本小程序前，请您仔细阅读并充分理解本用户服务协议。\n\n1. 服务内容：本小程序为您提供本地生活服务信息，包括养老服务、家政服务、快递代收、场馆预订、招聘信息、防诈骗知识及儿童帮扶等服务。\n\n2. 账号使用：您应妥善保管账号信息，不得将账号出借、转让或售卖给他人。通过您的账号进行的一切操作均视为您本人的行为。\n\n3. 用户行为规范：您承诺不利用本小程序从事任何违法违规活动，不发布虚假信息，不侵害他人合法权益。\n\n4. 服务变更与中止：我们有权根据业务发展需要变更、暂停或终止部分或全部服务，并将通过适当方式通知您。\n\n5. 免责声明：因不可抗力、系统维护等原因导致服务中断或数据丢失，我们不承担相应责任，但将尽力减少给您造成的损失。\n\n6. 协议更新：我们可能适时修订本协议，修订后的协议将在本页面公布。若您继续使用本小程序，即视为您接受修订后的协议。'
  },
  privacy: {
    title: '隐私政策',
    content: '我们深知个人信息对您的重要性，将按照法律法规要求，采取相应安全保护措施保护您的个人信息。\n\n1. 信息收集：在您使用本小程序时，仅在您主动授权后，我们会收集您设置的昵称、头像及授权的手机号等基本信息，用于创建和管理您的账号。我们不会在您未授权的情况下强制收集上述信息。\n\n2. 信息使用：我们收集的信息仅用于为您提供本地生活服务、改善服务质量、向您发送服务通知等目的。\n\n3. 信息存储：您的个人信息存储于安全的服务器中，我们采用加密技术和其他安全措施保护您的信息不被未经授权访问、使用或泄露。\n\n4. 信息共享：未经您的同意，我们不会向任何第三方共享、出售您的个人信息，法律法规另有规定的除外。\n\n5. 信息删除：您可以通过退出登录或联系我们删除您的个人信息。删除后，我们将停止为您提供服务。\n\n6. 未成年人保护：我们非常重视未成年人个人信息的保护，若您为未成年人，请在监护人指导下使用本小程序。'
  }
}

// 将后端返回的相对路径图片转换为可访问的绝对URL
function resolveImageUrl(path) {
  if (!path) return DEFAULT_AVATAR
  if (path.indexOf('http') === 0) return path
  return config.baseURL.replace(/\/$/, '') + path
}

Component({
  data: {
    hasUnreadNotifications: false,
    userInfo: {},
    hasUserInfo: false,
    showLogin: false,

    // 登录表单数据
    avatarUrl: DEFAULT_AVATAR,
    nickName: '',
    phoneCode: '',       // 微信手机号动态令牌 code
    hasPhone: false,     // 是否已授权手机号
    logging: false,

    // 协议弹窗数据
    showAgreementModal: false,
    agreementTitle: '',
    agreementContent: '',

    // 协议勾选（默认不勾选，由用户自主同意）
    agreedToTerms: false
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
    // 规范化用户信息：头像相对路径转绝对URL、统一 nickName/avatarUrl 字段
    normalizeUserInfo(userInfo) {
      if (!userInfo) return userInfo
      const result = { ...userInfo }

      // 统一头像字段并转绝对URL
      const rawAvatar = result.avatarUrl || result.avatar
      if (rawAvatar) {
        const abs = resolveImageUrl(rawAvatar)
        result.avatarUrl = abs
        result.avatar = abs
      }

      // 统一昵称字段
      if (!result.nickName && result.nickname) {
        result.nickName = result.nickname
      }

      return result
    },

    // 刷新用户信息
    async refreshUserInfo() {
      try {
        // 检查是否需要强制刷新
        const needRefresh = wx.getStorageSync('needRefreshProfile')
        if (needRefresh) {
          wx.removeStorageSync('needRefreshProfile')
        }

        // 首先从本地存储获取最新的用户信息
        const localUserInfo = wx.getStorageSync('userInfo')

        if (localUserInfo && Object.keys(localUserInfo).length > 0) {
          const normalized = this.normalizeUserInfo(localUserInfo)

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
            const normalized = this.normalizeUserInfo(userInfo)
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
      this.setData({
        showLogin: true,
        avatarUrl: DEFAULT_AVATAR,
        nickName: '',
        phoneCode: '',
        hasPhone: false,
        agreedToTerms: false
      })
    },

    // 隐藏登录弹窗
    hideLoginModal() {
      if (this.data.logging) return
      this.setData({
        showLogin: false,
        logging: false
      })
    },

    stopPropagation() {},

    // ==================== 微信一键登录相关 ====================

    // 点击头像：弹出操作菜单（使用当前头像 / 相册 / 拍照）
    // 说明：不使用 button open-type="chooseAvatar"，因为开发者工具中
    // “用微信头像”依赖的临时文件缓存易失效，导致渲染层 ENOENT 错误
    onChooseAvatarTap() {
      wx.showActionSheet({
        itemList: ['使用当前头像', '从相册选择', '拍照'],
        success: (res) => {
          if (res.tapIndex === 0) {
            this.useWechatProfile()
          } else {
            this.chooseAvatarFromMedia(res.tapIndex === 1 ? 'album' : 'camera')
          }
        }
      })
    },

    // 通过 wx.getUserProfile 获取头像和昵称
    useWechatProfile() {
      wx.getUserProfile({
        desc: '用于设置头像和昵称',
        success: (res) => {
          const info = res.userInfo || {}
          const patch = {}
          if (info.avatarUrl) patch.avatarUrl = info.avatarUrl
          if (info.nickName && !this.data.nickName) patch.nickName = info.nickName
          if (Object.keys(patch).length > 0) {
            this.setData(patch)
            wx.showToast({ title: '头像已设置', icon: 'success' })
          }
        },
        fail: (err) => {
          console.warn('获取微信头像失败，改用相册/拍照:', err)
          this.chooseAvatarFromMedia('album')
        }
      })
    },

    // 从相册或拍照选择头像，并复制到用户目录持久化
    chooseAvatarFromMedia(sourceType) {
      wx.chooseMedia({
        count: 1,
        mediaType: ['image'],
        sourceType: [sourceType],
        sizeType: ['compressed'],
        success: (res) => {
          const tempFile = res.tempFiles && res.tempFiles[0]
          if (!tempFile || !tempFile.tempFilePath) return
          this.persistAvatar(tempFile.tempFilePath)
        },
        fail: (err) => {
          // 用户取消不提示
          if (err && err.errMsg && err.errMsg.includes('cancel')) return
          console.error('选择头像失败:', err)
          wx.showToast({ title: '选择头像失败', icon: 'none' })
        }
      })
    },

    // 将头像临时文件复制到用户目录，避免临时路径失效
    persistAvatar(tempPath) {
      try {
        const fs = wx.getFileSystemManager()
        const match = tempPath.match(/\.(\w+)$/)
        const ext = (match && match[1]) || 'png'
        const savedPath = `${wx.env.USER_DATA_PATH}/avatar_${Date.now()}.${ext}`

        fs.copyFile({
          srcPath: tempPath,
          destPath: savedPath,
          success: () => {
            this.setData({ avatarUrl: savedPath })
            wx.showToast({ title: '头像已设置', icon: 'success' })
          },
          fail: (err) => {
            console.warn('头像文件复制失败，使用临时路径:', err)
            this.setData({ avatarUrl: tempPath })
          }
        })
      } catch (err) {
        console.warn('处理头像文件异常:', err)
        this.setData({ avatarUrl: tempPath })
      }
    },

    // 输入昵称（input type="nickname" 支持键盘快捷填入微信昵称）
    onNicknameInput(e) {
      this.setData({
        nickName: (e.detail.value || '').trim()
      })
    },

    // 微信手机号快捷授权（button open-type="getPhoneNumber" 回调）
    onGetPhoneNumber(e) {
      const detail = e.detail || {}
      if (detail.code && detail.errMsg === 'getPhoneNumber:ok') {
        this.setData({
          phoneCode: detail.code,
          hasPhone: true
        })
        wx.showToast({
          title: '手机号授权成功',
          icon: 'success'
        })
      } else if (detail.errMsg && detail.errMsg.includes('deny')) {
        // 用户拒绝授权
        this.setData({
          phoneCode: '',
          hasPhone: false
        })
        wx.showToast({
          title: '已取消手机号授权',
          icon: 'none'
        })
      }
    },

    // 协议勾选切换（用户自主同意，不默认勾选）
    toggleAgreement() {
      this.setData({
        agreedToTerms: !this.data.agreedToTerms
      })
    },

    // 快捷登录
    async wechatLogin() {
      const { nickName, avatarUrl, phoneCode, logging, agreedToTerms } = this.data

      if (logging) return

      // 未勾选协议时禁止登录
      if (!agreedToTerms) {
        wx.showToast({
          title: '请先阅读并勾选同意用户协议和隐私政策',
          icon: 'none'
        })
        return
      }

      const userInfo = {
        nickName: nickName || '新用户',
        avatarUrl: avatarUrl || DEFAULT_AVATAR
      }

      // 记录本地选择的头像（非微信默认头像），登录成功后上传到后端
      const isLocalAvatar = avatarUrl && avatarUrl.indexOf('wxfile://') === 0 ||
        (avatarUrl && avatarUrl.indexOf('http://usr/') === 0) ||
        (avatarUrl && avatarUrl.indexOf(DEFAULT_AVATAR) !== 0 && avatarUrl.indexOf('http') !== 0)

      this.setData({ logging: true })
      wx.showLoading({ title: '登录中...', mask: true })

      try {
        // 1. 调用 wx.login 获取 code
        const loginCode = await new Promise((resolve, reject) => {
          wx.login({
            success: (res) => {
              if (res.code) {
                resolve(res.code)
              } else {
                reject(new Error('wx.login 获取 code 失败'))
              }
            },
            fail: (err) => reject(err)
          })
        })

        // 2. 调用后端微信登录接口（code + 头像昵称 + 手机号code）
        const loginResult = await authService.wechatLogin(loginCode, userInfo, phoneCode || null)

        // 3. 登录成功后，如果头像是本地文件则上传到后端
        if (isLocalAvatar && avatarUrl) {
          try {
            const uploadResult = await authService.uploadAvatar(avatarUrl)
            if (uploadResult && uploadResult.url) {
              userInfo.avatarUrl = uploadResult.url
            }
          } catch (uploadErr) {
            console.warn('头像上传失败，使用本地头像:', uploadErr)
          }
        }

        wx.hideLoading()

        // 兼容两种返回格式
        const serverUserInfo = loginResult.userInfo ||
          (loginResult.data && loginResult.data.userInfo) ||
          authService.getLocalUserInfo()

        // 服务器返回的头像可能是相对路径，转换为绝对URL
        const finalUserInfo = serverUserInfo || userInfo
        if (finalUserInfo && finalUserInfo.avatar && finalUserInfo.avatar.indexOf('http') !== 0) {
          finalUserInfo.avatar = resolveImageUrl(finalUserInfo.avatar)
          finalUserInfo.avatarUrl = finalUserInfo.avatar
        }
        // 用上传后的头像覆盖服务器返回的头像
        if (userInfo.avatarUrl && userInfo.avatarUrl.indexOf('http') === 0) {
          finalUserInfo.avatarUrl = userInfo.avatarUrl
          finalUserInfo.avatar = userInfo.avatarUrl
        }

        this.loginSuccess(this.normalizeUserInfo(finalUserInfo))
      } catch (error) {
        wx.hideLoading()
        console.error('微信登录失败:', error)

        // 后端不可用时降级为本地模拟登录，保证开发调试可用
        if (error && error.message && error.message.includes('登录失败')) {
          wx.showToast({
            title: error.message,
            icon: 'none'
          })
        } else {
          wx.showModal({
            title: '登录失败',
            content: '无法连接登录服务，是否使用访客身份登录？',
            confirmText: '访客登录',
            cancelText: '取消',
            success: (res) => {
              if (res.confirm) {
                const guestUserInfo = {
                  ...userInfo,
                  loginType: 'wechat-guest',
                  loginTime: new Date().toISOString()
                }
                this.loginSuccess(guestUserInfo)
              }
            }
          })
        }
      } finally {
        this.setData({ logging: false })
      }
    },

    // 登录成功处理
    loginSuccess(userInfo) {
      this.setData({
        userInfo,
        hasUserInfo: true,
        showLogin: false
      })

      wx.setStorageSync('userInfo', userInfo)
      app.globalData.userInfo = userInfo

      wx.showToast({
        title: '登录成功',
        icon: 'success'
      })
    },

    // 头像加载失败时回退为默认头像
    onAvatarError() {
      this.setData({
        'userInfo.avatarUrl': DEFAULT_AVATAR,
        'userInfo.avatar': DEFAULT_AVATAR
      })
    },

    // 显示协议弹窗
    showAgreement(e) {
      const type = e.currentTarget.dataset.type
      const agreement = AGREEMENT_TEXTS[type]
      if (agreement) {
        this.setData({
          showAgreementModal: true,
          agreementTitle: agreement.title,
          agreementContent: agreement.content
        })
      }
    },

    // 隐藏协议弹窗
    hideAgreement() {
      this.setData({
        showAgreementModal: false
      })
    },

    // 功能卡片点击
    onFunctionCardTap(e) {
      const type = e.currentTarget.dataset.type

      // 检查登录状态
      if (!this.data.hasUserInfo && type !== 'messages') {
        wx.showModal({
          title: '提示',
          content: '此功能需要登录后使用',
          confirmText: '去登录',
          success: (res) => {
            if (res.confirm) {
              this.showLoginModal()
            }
          }
        })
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

    // 底部菜单点击
    onBottomMenuTap(e) {
      const type = e.currentTarget.dataset.type

      switch (type) {
        case 'share':
          wx.showShareMenu({
            withShareTicket: true,
            success: () => {
              wx.showToast({
                title: '请点击右上角分享',
                icon: 'none'
              })
            }
          })
          break
        case 'help':
          wx.showToast({
            title: '帮助中心功能开发中',
            icon: 'none'
          })
          break
        case 'feedback':
          wx.navigateTo({
            url: '/pages/profile/feedback/feedback'
          })
          break
        case 'about':
          wx.showModal({
            title: '关于我们',
            content: '智慧安定小程序版本：1.0.0\n\n开发者：四川维恩景坤科技有限公司',
            showCancel: false,
            confirmText: '知道了'
          })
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
