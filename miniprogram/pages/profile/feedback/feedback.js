// feedback.js

// 引入HTTP请求工具
const http = require('../../../utils/request.js');

Page({
  data: {
    feedbackTypes: [
      { name: '功能建议', value: 'suggestion' },
      { name: '问题反馈', value: 'bug' },
      { name: '服务投诉', value: 'complaint' },
      { name: '其他', value: 'other' }
    ],
    currentType: 0,
    content: '',
    contact: '',
    images: [],
    submitting: false,
    canSubmit: false
  },


  onLoad(options) {
    this.updateCanSubmit()
  },

  // 返回上一页
  goBack() {
    wx.navigateBack({
      delta: 1
    })
  },

  // 阻止事件冒泡
  stopPropagation() {},

  // 选择反馈类型
  selectType(e) {
    const index = e.currentTarget.dataset.index
    this.setData({
      currentType: index
    })
  },

  // 内容输入
  onContentInput(e) {
    this.setData({
      content: e.detail.value
    })
    this.updateCanSubmit()
  },

  // 联系方式输入
  onContactInput(e) {
    this.setData({
      contact: e.detail.value
    })
  },

  // 更新提交按钮状态
  updateCanSubmit() {
    const canSubmit = this.data.content.trim().length > 0 && !this.data.submitting
    this.setData({
      canSubmit: canSubmit
    })
  },

  // 选择图片
  chooseImage() {
    const remainCount = 3 - this.data.images.length
    
    wx.chooseImage({
      count: remainCount,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePaths = res.tempFilePaths
        const newImages = [...this.data.images, ...tempFilePaths]
        
        this.setData({
          images: newImages
        })
      },
      fail: (err) => {
        console.error('选择图片失败:', err)
        wx.showToast({
          title: '选择图片失败',
          icon: 'none'
        })
      }
    })
  },

  // 预览图片
  previewImage(e) {
    const url = e.currentTarget.dataset.url
    
    wx.previewImage({
      current: url,
      urls: this.data.images
    })
  },

  // 删除图片
  deleteImage(e) {
    const index = e.currentTarget.dataset.index
    const images = this.data.images
    
    images.splice(index, 1)
    
    this.setData({
      images: images
    })
  },

  // 提交反馈
  submitFeedback() {
    if (!this.data.canSubmit) {
      return
    }

    const { feedbackTypes, currentType, content, contact, images } = this.data
    
    if (content.trim().length === 0) {
      wx.showToast({
        title: '请输入问题描述',
        icon: 'none'
      })
      return
    }

    this.setData({
      submitting: true
    })
    this.updateCanSubmit()

    // 构建后端API需要的数据格式
    const feedbackData = {
      feedbackType: feedbackTypes[currentType].value.toUpperCase(), // 转换为后端枚举格式
      content: content.trim(),
      contactInfo: contact.trim() || null,
      images: images.length > 0 ? images : null,
      source: 'miniprogram',
      version: wx.getSystemInfoSync().version || '1.0.0',
      deviceInfo: this.getDeviceInfo()
    }

    console.log('提交反馈数据到后端:', feedbackData)

    // 调用后端API提交反馈
    http.post('/feedback', feedbackData)
      .then((response) => {
        this.setData({
          submitting: false
        })
        this.updateCanSubmit()

        console.log('反馈提交成功:', response)

        // 同时保存到本地存储（用于离线查看）
        this.saveFeedbackToLocal({
          ...feedbackData,
          id: response.id,
          status: 'pending',
          statusText: '待处理',
          typeName: feedbackTypes[currentType].name,
          createTime: new Date().getTime(),
          backendSynced: true
        })

        wx.showModal({
          title: '提交成功',
          content: `您的反馈已提交成功！\n反馈编号：${response.id}\n我们会尽快处理您的反馈。`,
          showCancel: false,
          confirmText: '确定',
          success: () => {
            // 返回上一页
            wx.navigateBack({
              delta: 1
            })
          }
        })
      })
      .catch((error) => {
        this.setData({
          submitting: false
        })
        this.updateCanSubmit()

        console.error('反馈提交失败:', error)

        // 检查是否为网络连接错误
        if (error.message && (error.message.includes('网络请求失败') || 
            error.message.includes('网络连接失败'))) {
          
          console.log('检测到网络错误，启用本地模式')
          
          // 使用本地模式
          this.fallbackToLocalMode(feedbackData)
          
        } else {
          // 显示具体错误信息
          wx.showModal({
            title: '提交失败',
            content: error.message || '服务器错误，请稍后重试',
            showCancel: true,
            confirmText: '重试',
            cancelText: '本地保存',
            success: (res) => {
              if (res.confirm) {
                // 用户选择重试
                this.submitFeedback()
              } else {
                // 用户选择本地保存
                this.fallbackToLocalMode(feedbackData)
              }
            }
          })
        }
      })
  },

  // 本地模式（当后端不可用时使用）
  fallbackToLocalMode(feedbackData) {
    console.log('启用本地模式，保存反馈数据到本地存储')
    
    wx.showLoading({ title: '本地保存中...' })
    
    // 模拟网络延迟
    setTimeout(() => {
      wx.hideLoading()
      
      // 保存反馈信息到本地存储
      this.saveFeedbackToLocal({
        ...feedbackData,
        id: Date.now(), // 使用时间戳作为本地ID
        status: 'pending',
        statusText: '待处理',
        typeName: this.data.feedbackTypes[this.data.currentType].name,
        createTime: new Date().getTime(),
        backendSynced: false // 标记为未同步
      })
      
      // 显示成功提示（本地模式）
      wx.showModal({
        title: '本地保存成功',
        content: '您的反馈已保存到本地，网络恢复后将自动同步到服务器。',
        showCancel: false,
        confirmText: '确定',
        success: () => {
          // 返回上一页
          wx.navigateBack({
            delta: 1
          })
        }
      })
    }, 800)
  },

  // 保存反馈到本地存储
  saveFeedbackToLocal(feedbackData) {
    try {
      // 获取现有的反馈记录
      let feedbacks = wx.getStorageSync('user_feedbacks') || []
      
      // 添加新反馈到列表开头
      feedbacks.unshift(feedbackData)
      
      // 限制最多保存50条记录
      if (feedbacks.length > 50) {
        feedbacks = feedbacks.slice(0, 50)
      }
      
      // 保存到本地存储
      wx.setStorageSync('user_feedbacks', feedbacks)
      
      console.log('反馈信息已保存到本地存储:', feedbackData)
    } catch (error) {
      console.error('保存反馈到本地存储失败:', error)
    }
  },

  // 获取设备信息
  getDeviceInfo() {
    try {
      const systemInfo = wx.getSystemInfoSync()
      
      // 构建简洁的设备信息，避免过长
      const platform = systemInfo.platform || 'Unknown'
      const system = this.extractSystemVersion(systemInfo.system || 'Unknown')
      const model = this.truncateString(systemInfo.model || 'Unknown', 20)
      const wechatVersion = this.extractVersion(systemInfo.version || 'Unknown')
      
      const deviceInfo = `${platform} ${system} | ${model} | 微信${wechatVersion}`
      
      // 确保总长度不超过180个字符（为数据库200字符限制留缓冲）
      return this.truncateString(deviceInfo, 180)
    } catch (error) {
      console.error('获取设备信息失败:', error)
      return 'Unknown Device'
    }
  },

  // 提取系统版本号（简化）
  extractSystemVersion(system) {
    if (!system) return 'Unknown'
    // 提取主要版本号，如 "iOS 16.6.1" -> "iOS 16.6"
    const match = system.match(/^(\w+)\s+(\d+\.\d+)/)
    if (match) {
      return `${match[1]} ${match[2]}`
    }
    return this.truncateString(system, 15)
  },

  // 提取版本号（简化）
  extractVersion(version) {
    if (!version) return 'Unknown'
    // 提取主要版本号，如 "8.0.32" -> "8.0"
    const match = version.match(/^(\d+\.\d+)/)
    if (match) {
      return match[1]
    }
    return this.truncateString(version, 10)
  },

  // 截断字符串到指定长度
  truncateString(str, maxLength) {
    if (!str || str.length <= maxLength) {
      return str
    }
    return str.substring(0, maxLength - 3) + '...'
  }
})