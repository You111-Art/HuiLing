// my-points.js
Page({
  data: {
    currentPoints: 2580,
    
    userLevel: {
      name: '黄金会员',
      level: 3,
      minPoints: 2000,
      maxPoints: 5000,
      benefits: [
        { icon: '🎁', name: '专属礼品' },
        { icon: '⚡', name: '优先办理' },
        { icon: '💰', name: '积分翻倍' },
        { icon: '🏆', name: '专属客服' }
      ]
    },
    
    nextLevelPoints: 2420,
    progressPercent: 19.3,
    
    monthStats: {
      earned: 320,
      used: 150
    },
    
    totalStats: {
      earned: 5680,
      used: 3100
    },
    
    availableTasks: [
      {
        id: 1,
        name: '每日签到',
        desc: '每天签到可获得积分奖励',
        icon: '📅',
        points: 10,
        type: 'daily',
        completed: false
      },
      {
        id: 2,
        name: '完善个人信息',
        desc: '完善头像、昵称等个人信息',
        icon: '👤',
        points: 50,
        type: 'profile',
        completed: false
      },
      {
        id: 3,
        name: '办事服务',
        desc: '使用政务服务办理业务',
        icon: '📋',
        points: 20,
        type: 'service',
        completed: false,
        progress: {
          current: 2,
          total: 5,
          percent: 40
        }
      },
      {
        id: 4,
        name: '分享小程序',
        desc: '分享小程序给好友',
        icon: '📤',
        points: 15,
        type: 'share',
        completed: false,
        progress: {
          current: 1,
          total: 3,
          percent: 33.3
        }
      },
      {
        id: 5,
        name: '评价服务',
        desc: '对使用的服务进行评价',
        icon: '⭐',
        points: 25,
        type: 'review',
        completed: false
      }
    ],
    
    recordFilter: 'all',
    pointsRecords: [
      {
        id: 1,
        title: '每日签到',
        desc: '连续签到第7天',
        icon: '📅',
        points: 10,
        type: 'earned',
        time: '2024-01-22 09:15'
      },
      {
        id: 2,
        title: '兑换话费',
        desc: '兑换10元话费充值',
        icon: '📱',
        points: 100,
        type: 'used',
        time: '2024-01-21 14:30'
      },
      {
        id: 3,
        title: '办事服务',
        desc: '完成居住证申请',
        icon: '📋',
        points: 20,
        type: 'earned',
        time: '2024-01-20 16:45'
      },
      {
        id: 4,
        title: '分享小程序',
        desc: '成功邀请1位好友',
        icon: '📤',
        points: 15,
        type: 'earned',
        time: '2024-01-19 11:20'
      },
      {
        id: 5,
        title: '兑换优惠券',
        desc: '兑换商超5元优惠券',
        icon: '🎫',
        points: 50,
        type: 'used',
        time: '2024-01-18 13:10'
      },
      {
        id: 6,
        title: '完善资料',
        desc: '完善个人基本信息',
        icon: '👤',
        points: 50,
        type: 'earned',
        time: '2024-01-17 10:30'
      },
      {
        id: 7,
        title: '服务评价',
        desc: '对社保查询服务评价',
        icon: '⭐',
        points: 25,
        type: 'earned',
        time: '2024-01-16 15:25'
      },
      {
        id: 8,
        title: '兑换礼品',
        desc: '兑换精美笔记本',
        icon: '🎁',
        points: 200,
        type: 'used',
        time: '2024-01-15 09:40'
      }
    ],
    
    filteredRecords: [],
    
    mallItems: [
      {
        id: 1,
        name: '话费充值',
        desc: '10元话费直充',
        image: '/images/phone-recharge.png',
        points: 100,
        stock: 999
      },
      {
        id: 2,
        name: '商超优惠券',
        desc: '满50减10优惠券',
        image: '/images/coupon.png',
        points: 50,
        stock: 500
      },
      {
        id: 3,
        name: '精美笔记本',
        desc: '政务服务纪念笔记本',
        image: '/images/notebook.png',
        points: 200,
        stock: 100
      },
      {
        id: 4,
        name: '环保购物袋',
        desc: '可重复使用环保袋',
        image: '/images/eco-bag.png',
        points: 80,
        stock: 200
      }
    ],
    
    pointsRules: [
      {
        category: '日常任务',
        rules: [
          { action: '每日签到', points: 10 },
          { action: '完善个人信息', points: 50 },
          { action: '分享小程序', points: 15 }
        ]
      },
      {
        category: '政务服务',
        rules: [
          { action: '使用办事服务', points: 20 },
          { action: '服务评价', points: 25 },
          { action: '投诉建议', points: 30 }
        ]
      },
      {
        category: '特殊奖励',
        rules: [
          { action: '连续签到7天', points: 50 },
          { action: '连续签到30天', points: 200 },
          { action: '首次使用服务', points: 100 }
        ]
      }
    ]
  },

  onLoad(options) {
    // 设置导航栏
    wx.setNavigationBarTitle({
      title: '我的积分'
    })
    
    // 检查登录状态
    this.checkLoginStatus()
    
    // 初始化数据
    this.initData()
  },

  // 检查登录状态
  checkLoginStatus() {
    const userInfo = wx.getStorageSync('userInfo')
    if (!userInfo) {
      wx.showModal({
        title: '提示',
        content: '请先登录后查看积分',
        confirmText: '去登录',
        success: (res) => {
          if (res.confirm) {
            wx.navigateBack({
              delta: 1
            })
          }
        }
      })
      return
    }
  },

  // 初始化数据
  initData() {
    this.calculateProgress()
    this.filterRecords()
  },

  // 计算等级进度
  calculateProgress() {
    const { currentPoints, userLevel } = this.data
    const levelRange = userLevel.maxPoints - userLevel.minPoints
    const currentProgress = currentPoints - userLevel.minPoints
    const progressPercent = (currentProgress / levelRange * 100).toFixed(1)
    const nextLevelPoints = userLevel.maxPoints - currentPoints
    
    this.setData({
      progressPercent: progressPercent,
      nextLevelPoints: nextLevelPoints
    })
  },

  // 筛选积分记录
  filterRecords() {
    const { pointsRecords, recordFilter } = this.data
    let filteredRecords = pointsRecords
    
    if (recordFilter !== 'all') {
      filteredRecords = pointsRecords.filter(record => record.type === recordFilter)
    }
    
    // 按时间倒序排列
    filteredRecords.sort((a, b) => new Date(b.time) - new Date(a.time))
    
    this.setData({
      filteredRecords: filteredRecords
    })
  },

  // 返回上一页
  goBack() {
    wx.navigateBack({
      delta: 1
    })
  },

  // 切换记录筛选
  switchRecordFilter(e) {
    const filter = e.currentTarget.dataset.filter
    
    this.setData({
      recordFilter: filter
    }, () => {
      this.filterRecords()
    })
  },

  // 执行任务
  doTask(e) {
    const task = e.currentTarget.dataset.task
    
    if (task.completed) {
      wx.showToast({
        title: '任务已完成',
        icon: 'none'
      })
      return
    }
    
    // 根据任务类型执行不同操作
    switch (task.type) {
      case 'daily':
        this.dailySignIn(task)
        break
      case 'profile':
        this.completeProfile(task)
        break
      case 'service':
        this.goToServices(task)
        break
      case 'share':
        this.shareApp(task)
        break
      case 'review':
        this.reviewService(task)
        break
      default:
        wx.showToast({
          title: '功能开发中',
          icon: 'none'
        })
    }
  },

  // 每日签到
  dailySignIn(task) {
    wx.showLoading({
      title: '签到中...'
    })
    
    // 模拟签到
    setTimeout(() => {
      wx.hideLoading()
      
      // 更新积分
      const newPoints = this.data.currentPoints + task.points
      
      // 添加积分记录
      const newRecord = {
        id: Date.now(),
        title: '每日签到',
        desc: '今日签到奖励',
        icon: '📅',
        points: task.points,
        type: 'earned',
        time: new Date().toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        }).replace(/\//g, '-')
      }
      
      // 更新任务状态
      const tasks = this.data.availableTasks
      const taskIndex = tasks.findIndex(t => t.id === task.id)
      if (taskIndex !== -1) {
        tasks[taskIndex].completed = true
      }
      
      this.setData({
        currentPoints: newPoints,
        availableTasks: tasks,
        pointsRecords: [newRecord, ...this.data.pointsRecords]
      }, () => {
        this.calculateProgress()
        this.filterRecords()
      })
      
      wx.showToast({
        title: `签到成功，获得${task.points}积分`,
        icon: 'success'
      })
    }, 1500)
  },

  // 完善个人资料
  completeProfile(task) {
    wx.showModal({
      title: '完善个人资料',
      content: '前往个人中心完善头像、昵称等信息',
      confirmText: '去完善',
      success: (res) => {
        if (res.confirm) {
          wx.navigateBack({
            delta: 1
          })
        }
      }
    })
  },

  // 前往服务页面
  goToServices(task) {
    wx.switchTab({
      url: '/pages/services/services'
    })
  },

  // 分享小程序
  shareApp(task) {
    wx.showShareMenu({
      withShareTicket: true,
      menus: ['shareAppMessage', 'shareTimeline']
    })
    
    wx.showToast({
      title: '请分享给好友',
      icon: 'none'
    })
  },

  // 评价服务
  reviewService(task) {
    wx.showToast({
      title: '评价功能开发中',
      icon: 'none'
    })
  },

  // 兑换商品
  exchangeItem(e) {
    const item = e.currentTarget.dataset.item
    
    if (this.data.currentPoints < item.points) {
      wx.showModal({
        title: '积分不足',
        content: `兑换${item.name}需要${item.points}积分，您当前积分为${this.data.currentPoints}`,
        showCancel: false,
        confirmText: '知道了'
      })
      return
    }
    
    wx.showModal({
      title: '确认兑换',
      content: `确定要用${item.points}积分兑换${item.name}吗？`,
      confirmText: '确认兑换',
      success: (res) => {
        if (res.confirm) {
          this.confirmExchange(item)
        }
      }
    })
  },

  // 确认兑换
  confirmExchange(item) {
    wx.showLoading({
      title: '兑换中...'
    })
    
    // 模拟兑换
    setTimeout(() => {
      wx.hideLoading()
      
      // 扣除积分
      const newPoints = this.data.currentPoints - item.points
      
      // 添加积分记录
      const newRecord = {
        id: Date.now(),
        title: `兑换${item.name}`,
        desc: item.desc,
        icon: '🎁',
        points: item.points,
        type: 'used',
        time: new Date().toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        }).replace(/\//g, '-')
      }
      
      this.setData({
        currentPoints: newPoints,
        pointsRecords: [newRecord, ...this.data.pointsRecords]
      }, () => {
        this.calculateProgress()
        this.filterRecords()
      })
      
      wx.showToast({
        title: '兑换成功',
        icon: 'success'
      })
    }, 2000)
  },

  // 前往积分商城
  goToMall() {
    wx.showToast({
      title: '功能开发中',
      icon: 'none'
    })
  },

  // 下拉刷新
  onPullDownRefresh() {
    // 模拟刷新数据
    setTimeout(() => {
      this.initData()
      wx.stopPullDownRefresh()
      wx.showToast({
        title: '刷新成功',
        icon: 'success'
      })
    }, 1000)
  },

  // 分享配置
  onShareAppMessage() {
    return {
      title: '智慧城市积分系统',
      path: '/pages/index/index',
      imageUrl: '/images/share-points.png'
    }
  }
})