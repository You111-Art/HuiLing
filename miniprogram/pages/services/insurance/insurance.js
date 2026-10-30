// insurance.js
const insuranceService = require('../../../services/insuranceService')

Page({
  data: {
    statusBarHeight: 20,
    navBarHeight: 64,
    capsuleRect: { height: 32, top: 0, left: 0, bottom: 0 },
    capsuleLeft: 8,
    showPurchaseModal: false,
    selectedProduct: {},
    purchaseForm: {
      area: '',
      contactName: '',
      contactPhone: ''
    },
    totalPremium: 0,
    canPurchase: false,
    
    // 保险产品
    insuranceProducts: [
      {
        id: 1,
        name: '种植业保险',
        description: '保障农作物因自然灾害造成的损失',
        premium: 50,
        coverage: '自然灾害、病虫害'
      },
      {
        id: 2,
        name: '养殖业保险',
        description: '保障畜禽养殖因疫病造成的损失',
        premium: 80,
        coverage: '疫病、自然灾害'
      },
      {
        id: 3,
        name: '设施农业保险',
        description: '保障大棚等农业设施损失',
        premium: 120,
        coverage: '自然灾害、意外事故'
      },
      {
        id: 4,
        name: '农机具保险',
        description: '保障农业机械设备损失',
        premium: 200,
        coverage: '意外事故、盗抢'
      }
    ],
    
    // 我的保单
    myPolicies: [
      {
        id: 1,
        productName: '种植业保险',
        area: 10,
        status: 'active',
        statusText: '保障中',
        purchaseTime: '2024-03-15',
        expiryTime: '2025-03-15'
      },
      {
        id: 2,
        productName: '设施农业保险',
        area: 5,
        status: 'expired',
        statusText: '已到期',
        purchaseTime: '2023-06-20',
        expiryTime: '2024-06-20'
      }
    ],
    
    // 服务指南
    serviceGuides: [
      {
        id: 1,
        title: '如何购买农业保险',
        description: '了解农业保险购买流程和注意事项'
      },
      {
        id: 2,
        title: '理赔申请指南',
        description: '学习如何快速申请保险理赔'
      },
      {
        id: 3,
        title: '保险条款解读',
        description: '详细了解各类保险的保障范围'
      },
      {
        id: 4,
        title: '常见问题解答',
        description: '农业保险相关的常见问题'
      }
    ]
  },

  onLoad(options) {
    // 获取状态栏高度和胶囊按钮位置，用于自定义导航栏
    const systemInfo = wx.getSystemInfoSync()
    const statusBarHeight = systemInfo.statusBarHeight || 20
    const capsuleRect = wx.getMenuButtonBoundingClientRect()
    // 导航栏高度 = 状态栏 + 胶囊高度 + 上下间距（胶囊上边距到状态栏底部的距离 × 2）
    const navBarHeight = statusBarHeight + (capsuleRect.bottom - statusBarHeight) + (capsuleRect.top - statusBarHeight)
    // 返回按钮左边距：胶囊左边 - 按钮宽度 - 间距（与胶囊右边对称）
    const capsuleLeft = capsuleRect.left - capsuleRect.height - 8

    this.setData({
      statusBarHeight,
      navBarHeight,
      capsuleRect,
      capsuleLeft: capsuleLeft > 0 ? capsuleLeft : 8
    })

    // 页面加载时的初始化
    this.checkCanPurchase()
    this.loadInsuranceProducts()
    this.loadUserPolicies()
  },

  // 加载保险产品
  async loadInsuranceProducts() {
    try {
      const response = await insuranceService.getProducts({
        page: 0,
        size: 20
      })
      
      if (response.success && response.data && response.data.content) {
        // 转换后端数据格式为前端格式
        const products = response.data.content.map(product => ({
          id: product.id,
          name: product.name,
          description: product.shortDesc || product.description,
          premium: product.premiumRate || 50, // 默认费率
          coverage: product.coverageItems ? product.coverageItems.join('、') : '综合保障',
          premiumCalcMethod: product.premiumCalcMethod,
          unit: product.unit || '亩',
          coverageAmountMin: product.coverageAmountMin,
          coverageAmountMax: product.coverageAmountMax
        }))
        
        this.setData({
          insuranceProducts: products
        })
      }
    } catch (error) {
      console.error('加载保险产品失败:', error)
      // 保持使用模拟数据作为备用
    }
  },

  // 加载用户保单
  async loadUserPolicies() {
    try {
      // 获取当前用户ID
      const userId = this.getCurrentUserId()
      if (!userId) {
        console.log('用户未登录，使用模拟数据')
        return
      }

      console.log('开始加载用户保单，用户ID:', userId)
      const response = await insuranceService.getUserPolicies({
        userId: userId,
        page: 0,
        size: 20
      })
      
      console.log('保单列表响应:', response)
      
      if (response.success && response.data) {
        let policies = []
        
        // 处理分页数据
        if (response.data.content && Array.isArray(response.data.content)) {
          policies = response.data.content.map(policy => this.convertPolicyData(policy))
        } 
        // 处理直接数组数据
        else if (Array.isArray(response.data)) {
          policies = response.data.map(policy => this.convertPolicyData(policy))
        }
        
        console.log('转换后的保单数据:', policies)
        this.setData({
          myPolicies: policies
        })
      } else {
        console.log('保单数据格式异常或为空，保持现有数据')
      }
    } catch (error) {
      console.error('加载用户保单失败:', error)
      // 发生错误时保持现有数据，不清空
      wx.showToast({
        title: '加载保单失败',
        icon: 'none'
      })
    }
  },

  // 转换保单数据格式
  convertPolicyData(policy) {
    return {
      id: policy.id,
      productName: policy.product ? policy.product.name : (policy.productName || '未知产品'),
      area: policy.areaSize || policy.area || 0,
      status: policy.status ? policy.status.toLowerCase() : 'active',
      statusText: this.getStatusText(policy.status || 'ACTIVE'),
      purchaseTime: policy.createdAt ? policy.createdAt.split('T')[0] : (policy.purchaseTime || new Date().toISOString().split('T')[0]),
      expiryTime: policy.endDate || policy.expiryTime || new Date(Date.now() + 365 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
    }
  },

  // 获取当前用户ID
  getCurrentUserId() {
    try {
      const userInfo = wx.getStorageSync('userInfo')
      console.log('获取到的用户信息:', userInfo)
      
      if (userInfo && userInfo.id) {
        return userInfo.id
      }
      
      // 如果没有用户信息，返回测试用户ID（开发阶段）
      console.log('未找到用户信息，使用测试用户ID: 1')
      return 1
    } catch (error) {
      console.error('获取用户信息失败:', error)
      // 返回测试用户ID
      return 1
    }
  },

  // 获取状态文本
  getStatusText(status) {
    const statusMap = {
      'PENDING_PAYMENT': '待付款',
      'ACTIVE': '保障中',
      'EXPIRED': '已到期',
      'CANCELLED': '已取消'
    }
    return statusMap[status] || '未知状态'
  },

  // 选择保险产品
  selectProduct(e) {
    const productId = e.currentTarget.dataset.id
    const product = this.data.insuranceProducts.find(p => p.id == productId)
    
    if (product) {
      this.setData({
        selectedProduct: product,
        showPurchaseModal: true,
        purchaseForm: {
          area: '',
          contactName: '',
          contactPhone: ''
        },
        totalPremium: 0
      })
      this.checkCanPurchase()
    }
  },

  // 隐藏购买弹窗
  hidePurchaseModal() {
    this.setData({
      showPurchaseModal: false,
      selectedProduct: {},
      purchaseForm: {
        area: '',
        contactName: '',
        contactPhone: ''
      },
      totalPremium: 0,
      canPurchase: false
    })
  },

  // 输入投保面积
  onAreaInput(e) {
    const area = e.detail.value
    this.setData({
      'purchaseForm.area': area
    })
    this.calculateTotalPremium()
    this.checkCanPurchase()
  },

  // 输入联系人姓名
  onContactNameInput(e) {
    this.setData({
      'purchaseForm.contactName': e.detail.value
    })
    this.checkCanPurchase()
  },

  // 输入联系电话
  onContactPhoneInput(e) {
    this.setData({
      'purchaseForm.contactPhone': e.detail.value
    })
    this.checkCanPurchase()
  },

  // 计算总保费
  calculateTotalPremium() {
    const { selectedProduct, purchaseForm } = this.data
    const area = parseFloat(purchaseForm.area) || 0
    const premium = selectedProduct.premium || 0
    const total = area * premium
    
    this.setData({
      totalPremium: total.toFixed(2)
    })
  },

  // 返回上一页
  goBack() {
    wx.navigateBack()
  },

  // 检查是否可以购买
  checkCanPurchase() {
    const { purchaseForm } = this.data
    const canPurchase = purchaseForm.area && 
                       purchaseForm.contactName && 
                       purchaseForm.contactPhone &&
                       parseFloat(purchaseForm.area) > 0
    
    this.setData({
      canPurchase: canPurchase
    })
  },

  // 确认购买
  async confirmPurchase() {
    const { selectedProduct, purchaseForm, totalPremium } = this.data
    
    if (!this.data.canPurchase) {
      wx.showToast({
        title: '请完善购买信息',
        icon: 'none'
      })
      return
    }

    // 验证手机号格式
    const phoneRegex = /^1[3-9]\d{9}$/
    if (!phoneRegex.test(purchaseForm.contactPhone)) {
      wx.showToast({
        title: '请输入正确的手机号',
        icon: 'none'
      })
      return
    }

    // 获取当前用户ID
    const userId = this.getCurrentUserId()
    console.log('当前用户ID:', userId)

    wx.showLoading({
      title: '购买中...'
    })

    try {
      // 构建保单数据
      const policyData = {
        productId: selectedProduct.id,
        userId: userId,
        insuredName: purchaseForm.contactName,
        phone: purchaseForm.contactPhone,
        address: '用户地址', // 这里可以从用户信息中获取或让用户填写
        farmType: '农业种植', // 根据产品类型设置
        areaSize: parseFloat(purchaseForm.area),
        sumAssured: this.calculateSumAssured(selectedProduct, parseFloat(purchaseForm.area)),
        startDate: new Date().toISOString().split('T')[0],
        endDate: new Date(Date.now() + 365 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
      }

      console.log('创建保单请求数据:', policyData)

      // 调用后端API创建保单
      const response = await insuranceService.createPolicy(policyData)
      
      wx.hideLoading()

      if (response.success) {
        console.log('保单创建成功:', response.data)
        
        wx.showToast({
          title: '购买成功',
          icon: 'success'
        })

        // 立即将新保单添加到本地数据中，提供即时反馈
        if (response.data) {
          const newPolicy = this.convertPolicyData(response.data)
          const updatedPolicies = [newPolicy, ...this.data.myPolicies]
          this.setData({
            myPolicies: updatedPolicies
          })
        }

        // 异步重新加载用户保单列表以确保数据同步
        setTimeout(async () => {
          await this.loadUserPolicies()
        }, 1000)
        
        this.hidePurchaseModal()
      } else {
        console.error('保单创建失败:', response.message)
        wx.showToast({
          title: response.message || '购买失败',
          icon: 'none'
        })
      }
    } catch (error) {
      wx.hideLoading()
      console.error('购买保险失败:', error)
      
      wx.showToast({
        title: '购买失败，请重试',
        icon: 'none'
      })
    }
  },

  // 计算保险金额
  calculateSumAssured(product, area) {
    // 根据产品的计算方式和面积计算保险金额
    const baseAmount = 5000 // 每亩基础保额
    return area * baseAmount
  },

  // 查看保单详情
  viewPolicy(e) {
    const policyId = e.currentTarget.dataset.id
    const policy = this.data.myPolicies.find(p => p.id == policyId)
    
    if (policy) {
      wx.showModal({
        title: '保单详情',
        content: `产品名称：${policy.productName}\n投保面积：${policy.area}亩\n保单状态：${policy.statusText}\n购买时间：${policy.purchaseTime}\n到期时间：${policy.expiryTime}`,
        confirmText: '知道了',
        showCancel: false
      })
    } else {
      wx.showToast({
        title: '保单信息不存在',
        icon: 'none'
      })
    }
  },

  // 申请理赔
  applyForClaim() {
    if (this.data.myPolicies.length === 0) {
      wx.showToast({
        title: '请先购买保险',
        icon: 'none'
      })
      return
    }

    wx.showModal({
      title: '理赔申请',
      content: '请联系客服电话：400-123-4567 或前往线下服务点办理理赔申请',
      confirmText: '知道了',
      showCancel: false
    })
  },

  // 查看理赔记录
  viewClaimHistory() {
    wx.showToast({
      title: '理赔记录功能开发中',
      icon: 'none'
    })
  },

  // 查看服务指南
  viewGuide(e) {
    const guideId = e.currentTarget.dataset.id
    const guide = this.data.serviceGuides.find(g => g.id == guideId)
    
    if (guide) {
      wx.showModal({
        title: guide.title,
        content: guide.description + '\n\n详细内容请咨询当地农业保险服务站或拨打客服电话：400-123-4567',
        confirmText: '知道了',
        showCancel: false
      })
    }
  },

  // 分享页面
  onShareAppMessage() {
    return {
      title: '农业保险服务 - 保障农业生产',
      path: '/pages/services/insurance/insurance',
      imageUrl: '/images/share-insurance.jpg'
    }
  },

  // 分享到朋友圈
  onShareTimeline() {
    return {
      title: '农业保险服务 - 保障农业生产',
      imageUrl: '/images/share-insurance.jpg'
    }
  }
})
