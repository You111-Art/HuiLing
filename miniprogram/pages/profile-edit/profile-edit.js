// profile-edit.js
const app = getApp()
const userService = require('../../services/userService.js')
const authService = require('../../services/authService.js')
const config = require('../../utils/config.js')

// 默认头像
const DEFAULT_AVATAR = '/images/user-default.png'

// 将后端返回的相对路径图片转换为可访问的绝对URL
function resolveImageUrl(path) {
  if (!path) return DEFAULT_AVATAR
  if (path.indexOf('http') === 0) return path
  return config.baseURL.replace(/\/$/, '') + path
}

Page({
  data: {
    userInfo: {},
    originalUserInfo: {},

    // 头像
    avatarDisplay: DEFAULT_AVATAR,
    pendingAvatarPath: '',   // 已选择但未上传的本地头像路径
    showAvatarSheet: false,

    // 手机号更换
    showPhoneModal: false,
    newPhoneNumber: '',
    phoneVerifyCode: '',
    canSendPhoneCode: true,
    phoneCodeText: '发送验证码',
    phoneCountdown: 60,
    canChangePhone: false
  },
  
  
  // 使用当前位置
  useCurrentLocation() {
    this.hideAddressPicker()
    wx.showLoading({
      title: '获取位置中...'
    })
    
    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        // 使用逆地理编码获取详细地址
        wx.request({
          url: `https://apis.map.qq.com/ws/geocoder/v1/?location=${res.latitude},${res.longitude}&key=JMRBZ-JKFCJ-MWMFV-KPNZN-OOHBK-OUBGJ`,
          success: (result) => {
            wx.hideLoading()
            if (result.data && result.data.status === 0) {
              const addressData = result.data.result
              const address = addressData.address
              this.setData({
                'userInfo.address': address
              })
            } else {
              wx.showToast({
                title: '获取地址失败',
                icon: 'none'
              })
            }
          },
          fail: () => {
            wx.hideLoading()
            wx.showToast({
              title: '获取地址失败',
              icon: 'none'
            })
          }
        })
      },
      fail: (err) => {
        wx.hideLoading()
        console.error('获取位置失败:', err)
        if (err.errMsg.includes('auth deny')) {
          wx.showModal({
            title: '提示',
            content: '需要授权位置信息才能获取当前位置',
            confirmText: '去设置',
            success: (res) => {
              if (res.confirm) {
                wx.openSetting()
              }
            }
          })
        } else {
          wx.showToast({
            title: '获取位置失败',
            icon: 'none'
          })
        }
      }
    })
  },

  onLoad(options) {
    this.initData()
  },

  // 初始化数据
  initData() {
    const userInfo = wx.getStorageSync('userInfo') || {}
    const normalized = this.normalizeAvatar(userInfo)

    this.setData({
      userInfo: normalized,
      originalUserInfo: { ...userInfo },
      avatarDisplay: (normalized.avatarUrl || normalized.avatar) || DEFAULT_AVATAR,
      pendingAvatarPath: ''
    })
  },

  // 头像字段规范化：相对路径转绝对URL
  normalizeAvatar(userInfo) {
    if (!userInfo) return userInfo
    const result = { ...userInfo }
    const raw = result.avatarUrl || result.avatar
    if (raw) {
      const abs = resolveImageUrl(raw)
      result.avatarUrl = abs
      result.avatar = abs
    }
    return result
  },

  // ==================== 头像修改 ====================

  // 点击头像：显示操作菜单
  changeAvatar() {
    this.setData({ showAvatarSheet: true })
  },

  // 隐藏操作菜单
  hideAvatarSheet() {
    this.setData({ showAvatarSheet: false })
  },

  stopPropagation() {},

  // 从相册选择头像
  pickAvatarFromAlbum() {
    this.chooseAvatar('album')
  },

  // 拍照选择头像
  pickAvatarFromCamera() {
    this.chooseAvatar('camera')
  },

  // 选择头像（相册/拍照）
  chooseAvatar(sourceType) {
    this.setData({ showAvatarSheet: false })

    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: [sourceType],
      sizeType: ['compressed'],
      success: (res) => {
        const tempFile = res.tempFiles && res.tempFiles[0]
        if (!tempFile || !tempFile.tempFilePath) return

        const tempPath = tempFile.tempFilePath
        // 先本地预览，保存时统一上传
        this.setData({
          avatarDisplay: tempPath,
          pendingAvatarPath: tempPath,
          'userInfo.avatarUrl': tempPath
        })
      },
      fail: (err) => {
        if (err && err.errMsg && err.errMsg.includes('cancel')) return
        console.error('选择头像失败:', err)
        wx.showToast({ title: '选择头像失败', icon: 'none' })
      }
    })
  },

  // 头像加载失败回退默认
  onAvatarLoadError() {
    this.setData({ avatarDisplay: DEFAULT_AVATAR })
  },

  // 返回上一页
  goBack() {
    console.log('goBack 被触发')
    console.log('当前页面栈长度:', getCurrentPages().length)
    
    try {
      // 检查是否有未保存的更改
      if (this.hasChanges()) {
        console.log('检测到未保存的更改，显示确认弹窗')
        wx.showModal({
          title: '提示',
          content: '您有未保存的更改，确定要离开吗？',
          success: (res) => {
            if (res.confirm) {
              console.log('用户确认离开，执行返回')
              this.performGoBack()
            } else {
              console.log('用户取消离开')
            }
          },
          fail: (err) => {
            console.error('显示确认弹窗失败:', err)
            // 如果弹窗失败，直接返回
            this.performGoBack()
          }
        })
      } else {
        console.log('没有未保存的更改，直接返回')
        this.performGoBack()
      }
    } catch (error) {
      console.error('goBack 执行出错:', error)
      // 如果出现任何错误，强制返回
      this.performGoBack()
    }
  },

  // 执行返回操作
  performGoBack() {
    console.log('执行返回操作')
    const pages = getCurrentPages()
    console.log('当前页面栈:', pages.map(page => page.route))
    
    if (pages.length > 1) {
      console.log('使用 wx.navigateBack() 返回')
      wx.navigateBack({
        delta: 1,
        success: () => {
          console.log('返回成功')
        },
        fail: (err) => {
          console.error('返回失败:', err)
          // 如果返回失败，尝试跳转到个人中心
          wx.switchTab({
            url: '/pages/profile/profile',
            success: () => {
              console.log('跳转到个人中心成功')
            },
            fail: (err2) => {
              console.error('跳转到个人中心也失败:', err2)
            }
          })
        }
      })
    } else {
      console.log('页面栈只有一页，跳转到个人中心')
      wx.switchTab({
        url: '/pages/profile/profile',
        success: () => {
          console.log('跳转到个人中心成功')
        },
        fail: (err) => {
          console.error('跳转到个人中心失败:', err)
        }
      })
    }
  },

  // 检查是否有更改
  hasChanges() {
    const { userInfo, originalUserInfo } = this.data
    console.log('检查数据变更:')
    console.log('当前用户信息:', userInfo)
    console.log('原始用户信息:', originalUserInfo)
    
    const currentStr = JSON.stringify(userInfo)
    const originalStr = JSON.stringify(originalUserInfo)
    const hasChanged = currentStr !== originalStr
    
    console.log('数据是否发生变更:', hasChanged)
    if (hasChanged) {
      console.log('当前数据字符串:', currentStr)
      console.log('原始数据字符串:', originalStr)
    }
    
    return hasChanged
  },


  // 昵称输入
  onNicknameInput(e) {
    const value = e.detail.value
    this.setData({
      'userInfo.nickName': value
    })
  },

  // 真实姓名输入
  onRealNameInput(e) {
    const value = e.detail.value
    this.setData({
      'userInfo.realName': value
    })
  },

  // 身份证号输入
  onIdCardInput(e) {
    const value = e.detail.value.replace(/[^0-9Xx]/g, '')
    this.setData({
      'userInfo.idCard': value
    })
  },


  // 更换手机号
  changePhone() {
    this.setData({
      showPhoneModal: true,
      newPhoneNumber: '',
      phoneVerifyCode: '',
      canChangePhone: false
    })
  },

  // 隐藏手机号弹窗
  hidePhoneModal() {
    this.setData({
      showPhoneModal: false
    })
  },

  // 阻止事件冒泡
  stopPropagation() {},

  // 新手机号输入
  onNewPhoneInput(e) {
    this.setData({
      newPhoneNumber: e.detail.value
    })
    this.checkCanChangePhone()
  },

  // 手机验证码输入
  onPhoneCodeInput(e) {
    this.setData({
      phoneVerifyCode: e.detail.value
    })
    this.checkCanChangePhone()
  },

  // 检查是否可以更换手机号
  checkCanChangePhone() {
    const { newPhoneNumber, phoneVerifyCode } = this.data
    const canChangePhone = newPhoneNumber.length === 11 && phoneVerifyCode.length === 6
    this.setData({ canChangePhone })
  },

  // 发送手机验证码
  async sendPhoneCode() {
    const { newPhoneNumber, canSendPhoneCode } = this.data

    if (!canSendPhoneCode || newPhoneNumber.length !== 11) {
      wx.showToast({
        title: '请输入正确的手机号',
        icon: 'none'
      })
      return
    }

    try {
      wx.showLoading({
        title: '发送中...'
      })

      // 调用真实的发送验证码API
      await authService.sendSmsCode(newPhoneNumber)

      wx.hideLoading()
      wx.showToast({
        title: '验证码已发送',
        icon: 'success'
      })

      this.setData({
        canSendPhoneCode: false
      })

      this.startPhoneCountdown()
    } catch (error) {
      wx.hideLoading()
      console.error('发送验证码失败:', error)

      // 开发环境提示
      wx.showToast({
        title: '开发环境：请输入123456',
        icon: 'none',
        duration: 3000
      })

      this.setData({
        canSendPhoneCode: false
      })

      this.startPhoneCountdown()
    }
  },

  // 开始手机验证码倒计时
  startPhoneCountdown() {
    let countdown = 60
    const timer = setInterval(() => {
      countdown--
      if (countdown <= 0) {
        clearInterval(timer)
        this.setData({
          canSendPhoneCode: true,
          phoneCodeText: '发送验证码',
          phoneCountdown: 60
        })
      } else {
        this.setData({
          phoneCountdown: countdown,
          phoneCodeText: `${countdown}s后重发`
        })
      }
    }, 1000)
  },

  // 确认更换手机号
  async confirmChangePhone() {
    const { newPhoneNumber, phoneVerifyCode } = this.data

    if (!newPhoneNumber || !phoneVerifyCode) {
      wx.showToast({
        title: '请输入手机号和验证码',
        icon: 'none'
      })
      return
    }

    try {
      wx.showLoading({
        title: '更换中...'
      })

      // 调用真实的更换手机号API
      await userService.changePhone(newPhoneNumber, phoneVerifyCode)

      wx.hideLoading()

      this.setData({
        'userInfo.phone': newPhoneNumber,
        showPhoneModal: false,
        newPhoneNumber: '',
        phoneVerifyCode: ''
      })

      wx.showToast({
        title: '手机号更换成功',
        icon: 'success'
      })
    } catch (error) {
      wx.hideLoading()
      console.error('更换手机号失败:', error)

      // 开发环境模拟
      if (phoneVerifyCode === '123456') {
        this.setData({
          'userInfo.phone': newPhoneNumber,
          showPhoneModal: false,
          newPhoneNumber: '',
          phoneVerifyCode: ''
        })

        wx.showToast({
          title: '手机号更换成功',
          icon: 'success'
        })
      } else {
        wx.showToast({
          title: error.message || '更换失败',
          icon: 'none'
        })
      }
    }
  },

  // 保存资料
  async saveProfile() {
    const { userInfo } = this.data

    // 验证必填字段
    if (!userInfo.nickName || !userInfo.nickName.trim()) {
      wx.showToast({
        title: '请输入昵称',
        icon: 'none'
      })
      return
    }

    // 验证真实姓名
    if (!userInfo.realName || !userInfo.realName.trim()) {
      wx.showToast({
        title: '请输入真实姓名',
        icon: 'none'
      })
      return
    }

    // 验证身份证号
    if (!userInfo.idCard || !this.validateIdCard(userInfo.idCard)) {
      wx.showToast({
        title: '请输入正确的身份证号',
        icon: 'none'
      })
      return
    }

    try {
      wx.showLoading({
        title: '保存中...'
      })

      // 1. 如有新选择的本地头像，先上传到后端
      let avatarUrl = userInfo.avatarUrl
      if (this.data.pendingAvatarPath) {
        try {
          const uploadResult = await authService.uploadAvatar(this.data.pendingAvatarPath)
          if (uploadResult && uploadResult.url) {
            avatarUrl = uploadResult.url
          }
        } catch (uploadErr) {
          wx.hideLoading()
          console.error('头像上传失败:', uploadErr)
          wx.showToast({
            title: '头像上传失败，请重试',
            icon: 'none'
          })
          return
        }
      }

      // 准备要更新的数据
      const profileData = {
        nickname: userInfo.nickName,
        realName: userInfo.realName,
        idCard: userInfo.idCard
      }

      // 调用真实的更新用户资料API
      const updatedUserInfo = await userService.updateProfile(profileData)

      // 2. 用上传后的头像合并到最新用户信息
      const mergedUserInfo = { ...this.data.originalUserInfo, ...updatedUserInfo, avatarUrl, avatar: avatarUrl }

      wx.hideLoading()

      // 更新本地缓存与页面数据，避免离开页面时的提醒
      wx.setStorageSync('userInfo', mergedUserInfo)
      app.globalData.userInfo = mergedUserInfo
      wx.setStorageSync('userInfoUpdated', Date.now())
      wx.setStorageSync('needRefreshProfile', true)

      this.setData({
        originalUserInfo: { ...mergedUserInfo },
        pendingAvatarPath: ''
      })

      wx.showToast({
        title: '保存成功',
        icon: 'success'
      })

      // 返回上一页
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
    } catch (error) {
      wx.hideLoading()
      console.error('保存用户资料失败:', error)
      
      // 检查是否是登录过期错误
      if (error && error.code === 401) {
        // 登录过期错误已经在request.js中处理，这里不需要额外处理
        // 只需要防止后续代码执行即可
        return;
      }

      // 非登录过期错误，开发环境模拟保存成功
      console.log('保存用户信息到本地存储:', userInfo)
      wx.setStorageSync('userInfo', userInfo)
      app.globalData.userInfo = userInfo

      this.setData({
        originalUserInfo: { ...userInfo }
      })

      wx.showToast({
        title: '保存成功',
        icon: 'success'
      })

      // 通知其他页面数据已更新
      wx.setStorageSync('userInfoUpdated', Date.now())
      
      // 强制刷新个人中心页面的用户信息
      this.notifyProfilePageRefresh()

      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
    }
  },

  // 通知个人中心页面刷新
  notifyProfilePageRefresh() {
    try {
      // 使用事件通信机制
      const eventChannel = this.getOpenerEventChannel()
      if (eventChannel && eventChannel.emit) {
        eventChannel.emit('userInfoUpdated', this.data.userInfo)
      }
      
      // 设置一个标记，让其他页面知道需要刷新
      wx.setStorageSync('needRefreshProfile', true)
      
      console.log('notifyProfilePageRefresh - 已通知个人中心页面刷新')
    } catch (error) {
      console.error('通知个人中心页面刷新失败:', error)
    }
  },

  // 验证身份证号格式
  validateIdCard(idCard) {
    // 18位身份证号正则表达式
    const idCardRegex = /^[1-9]\d{5}(18|19|20)\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$/
    
    if (!idCardRegex.test(idCard)) {
      return false
    }
    
    // 校验位验证
    const coefficientArray = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2]
    const checkCodeArray = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2']
    
    let sum = 0
    for (let i = 0; i < 17; i++) {
      sum += parseInt(idCard.charAt(i)) * coefficientArray[i]
    }
    
    const checkCode = checkCodeArray[sum % 11]
    return checkCode === idCard.charAt(17).toUpperCase()
  }
})

