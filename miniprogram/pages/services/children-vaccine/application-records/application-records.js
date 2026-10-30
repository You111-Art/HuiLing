// application-records.js - 申请记录页面
Page({
  data: {
    loading: false,
    showDetailModal: false,
    selectedRecord: null,
    currentFilter: 'all',
    
    // 申请记录列表
    applicationRecords: [],
    filteredRecords: [],
    
    // 统计数据
    totalApplications: 0,
    pendingApplications: 0,
    approvedApplications: 0,
    reviewingApplications: 0,
    rejectedApplications: 0
  },

  onLoad(options) {
    this.loadApplicationRecords()
  },

  onShow() {
    // 页面显示时刷新数据
    this.loadApplicationRecords()
  },

  onPullDownRefresh() {
    this.loadApplicationRecords()
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 1000)
  },

  // 加载申请记录
  loadApplicationRecords() {
    this.setData({ loading: true })
    
    try {
      // 从本地存储获取申请记录
      const savedRecords = wx.getStorageSync('applicationRecords')
      let records = []
      
      if (savedRecords && Array.isArray(savedRecords)) {
        records = savedRecords
      }
      
      // 计算统计数据
      const stats = this.calculateStats(records)
      
      this.setData({
        applicationRecords: records,
        ...stats,
        loading: false
      })
      
      // 应用当前筛选条件
      this.applyFilter()
      
      console.log('加载申请记录:', records)
    } catch (error) {
      console.error('加载申请记录失败:', error)
      this.setData({ loading: false })
      wx.showToast({ title: '加载失败', icon: 'none' })
    }
  },

  // 计算统计数据
  calculateStats(records) {
    const total = records.length
    const pending = records.filter(r => r.status === 'pending').length
    const reviewing = records.filter(r => r.status === 'reviewing').length
    const approved = records.filter(r => r.status === 'approved').length
    const rejected = records.filter(r => r.status === 'rejected').length
    
    return {
      totalApplications: total,
      pendingApplications: pending,
      reviewingApplications: reviewing,
      approvedApplications: approved,
      rejectedApplications: rejected
    }
  },

  // 切换筛选条件
  changeFilter(e) {
    const filter = e.currentTarget.dataset.filter
    this.setData({ currentFilter: filter })
    this.applyFilter()
  },

  // 应用筛选条件
  applyFilter() {
    const { currentFilter, applicationRecords } = this.data
    let filteredRecords = []
    
    if (currentFilter === 'all') {
      filteredRecords = applicationRecords
    } else {
      filteredRecords = applicationRecords.filter(record => record.status === currentFilter)
    }
    
    // 按提交时间倒序排列
    filteredRecords.sort((a, b) => {
      const dateA = new Date(a.submitDate + ' ' + a.submitTime)
      const dateB = new Date(b.submitDate + ' ' + b.submitTime)
      return dateB - dateA
    })
    
    this.setData({ filteredRecords })
  },

  // 查看申请详情
  viewRecordDetail(e) {
    const record = e.currentTarget.dataset.record
    this.setData({
      selectedRecord: record,
      showDetailModal: true
    })
  },

  // 隐藏详情弹窗
  hideDetailModal() {
    this.setData({
      showDetailModal: false,
      selectedRecord: null
    })
  },

  // 撤销申请
  cancelApplication(e) {
    const id = e.currentTarget.dataset.id
    
    wx.showModal({
      title: '确认撤销',
      content: '确定要撤销这个申请吗？撤销后无法恢复。',
      confirmText: '确认撤销',
      confirmColor: '#e74c3c',
      success: (res) => {
        if (res.confirm) {
          this.performCancelApplication(id)
        }
      }
    })
  },

  // 执行撤销申请
  performCancelApplication(id) {
    wx.showLoading({ title: '撤销中...' })
    
    setTimeout(() => {
      try {
        // 从记录列表中移除
        const updatedRecords = this.data.applicationRecords.filter(record => record.id !== id)
        
        // 更新本地存储
        wx.setStorageSync('applicationRecords', updatedRecords)
        
        // 重新计算统计数据
        const stats = this.calculateStats(updatedRecords)
        
        // 更新页面数据
        this.setData({
          applicationRecords: updatedRecords,
          ...stats
        })
        
        // 重新应用筛选
        this.applyFilter()
        
        wx.hideLoading()
        wx.showToast({ title: '申请已撤销', icon: 'success' })
        
        console.log('撤销申请成功，剩余记录:', updatedRecords)
      } catch (error) {
        wx.hideLoading()
        console.error('撤销申请失败:', error)
        wx.showToast({ title: '撤销失败', icon: 'none' })
      }
    }, 1000)
  },

  // 跳转到申请页面
  goToApplication() {
    wx.navigateBack({
      delta: 1
    })
  },

  // 返回上一页
  goBack() {
    if (getCurrentPages().length > 1) {
      wx.navigateBack()
    } else {
      wx.switchTab({
        url: '/pages/index/index'
      })
    }
  },

  // 阻止事件冒泡
  stopPropagation() {},

  // 页面分享
  onShareAppMessage() {
    return {
      title: '申请记录 - 儿童帮扶',
      path: '/pages/services/children-vaccine/application-records/application-records'
    }
  }
})
