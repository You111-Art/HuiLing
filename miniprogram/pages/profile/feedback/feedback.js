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
    choosingImages: false,
    uploadingImages: false,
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
    const canSubmit = this.data.content.trim().length > 0 && !this.data.submitting && !this.data.choosingImages
    this.setData({
      canSubmit: canSubmit
    })
  },

  // 选择图片
  chooseImage() {
    if (this.data.submitting || this.data.choosingImages) return
    const remainCount = 3 - this.data.images.length
    if (remainCount <= 0) return
    this.setData({ choosingImages: true })
    this.updateCanSubmit()
    
    wx.chooseImage({
      count: remainCount,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const oversized = (res.tempFiles || []).filter(file => file.size > 5 * 1024 * 1024)
        const tempFilePaths = res.tempFilePaths
          .filter(path => !oversized.some(file => file.path === path))
          .slice(0, remainCount)
        const newImages = [...this.data.images, ...tempFilePaths]
        
        this.setData({
          images: newImages
        })
        if (oversized.length) {
          wx.showToast({ title: '单张截图不能超过5MB', icon: 'none' })
        }
      },
      fail: (err) => {
        if ((err.errMsg || '').includes('cancel')) return
        console.error('选择图片失败:', err)
        wx.showToast({
          title: '选择图片失败',
          icon: 'none'
        })
      },
      complete: () => {
        this.setData({ choosingImages: false })
        this.updateCanSubmit()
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
    if (this.data.submitting) return
    const index = e.currentTarget.dataset.index
    const images = [...this.data.images]
    
    images.splice(index, 1)
    
    this.setData({
      images: images
    })
  },

  // 本地路径只用于预览；缓存已上传地址，提交失败重试时不重复上传。
  async uploadFeedbackImages(images) {
    this.uploadedImageUrls = this.uploadedImageUrls || Object.create(null)
    const urls = []
    for (const filePath of images) {
      if (!this.uploadedImageUrls[filePath]) {
        const result = await http.uploadFile('/feedback/images', filePath)
        const relativePath = result && result.relativePath
        if (typeof relativePath !== 'string' ||
            !/^\/images\/feedback\/\d{4}-\d{2}\/[a-f0-9]{32}\.(jpg|png|webp)$/.test(relativePath)) {
          throw new Error('截图上传未返回有效地址，请重试')
        }
        // 使用当前 API 域名，兼容开发环境和生产环境的访问地址。
        this.uploadedImageUrls[filePath] = http.baseURL.replace(/\/+$/, '') + relativePath
      }
      urls.push(this.uploadedImageUrls[filePath])
    }
    return urls
  },

  // 提交反馈
  async submitFeedback() {
    if (!this.data.canSubmit || this.data.submitting || this.data.choosingImages) {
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
      submitting: true,
      uploadingImages: images.length > 0
    })
    this.updateCanSubmit()

    let uploadedImages
    try {
      uploadedImages = await this.uploadFeedbackImages([...images])
    } catch (error) {
      this.setData({ submitting: false, uploadingImages: false })
      this.updateCanSubmit()
      wx.showModal({
        title: '截图上传失败',
        content: (error.message || '请检查网络后重试') + '。反馈尚未提交，请重试或删除该截图后提交。',
        showCancel: false
      })
      return
    }
    this.setData({ uploadingImages: false })

    // 构建后端API需要的数据格式
    const feedbackData = {
      feedbackType: feedbackTypes[currentType].value.toUpperCase(), // 转换为后端枚举格式
      content: content.trim(),
      contactInfo: contact.trim() || null,
      images: uploadedImages.length > 0 ? uploadedImages : null,
      source: 'miniprogram',
      version: wx.getSystemInfoSync().version || '1.0.0',
      deviceInfo: this.getDeviceInfo()
    }

    console.log('提交反馈数据到后端:', feedbackData)

    // 调用后端API提交反馈
    return http.post('/feedback', feedbackData)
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
        content: '您的反馈仅保存在本机，尚未提交给客服，请网络恢复后重新提交。',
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
