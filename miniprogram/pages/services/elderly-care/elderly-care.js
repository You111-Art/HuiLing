// elderly-care.js
const elderlyService = require('../../../services/elderlyService')

Page({
  data: {
    activeTab: 0,
    loading: false,
    searchKeyword: '',

    // 服务分类（静态配置，无需 API）
    serviceCategories: [
      {
        id: 1,
        name: '居家养老',
        icon: '🏠',
        description: '专业的居家养老服务',
        services: ['生活照料', '医疗护理', '精神慰藉', '紧急救援'],
        price: '80-150元/小时',
        available: true
      },
      {
        id: 2,
        name: '社区养老',
        icon: '🏘️',
        description: '就近享受社区养老服务',
        services: ['日间照料', '康复训练', '文娱活动', '营养配餐'],
        price: '50-100元/天',
        available: true
      },
      {
        id: 3,
        name: '机构养老',
        icon: '🏥',
        description: '专业养老机构服务',
        services: ['全天候照护', '医疗保健', '康复理疗', '文化娱乐'],
        price: '3000-8000元/月',
        available: true
      },
      {
        id: 4,
        name: '医养结合',
        icon: '⚕️',
        description: '医疗与养老相结合',
        services: ['健康管理', '慢病照护', '康复治疗', '心理疏导'],
        price: '100-200元/次',
        available: true
      }
    ],

    // 养老机构（从 API 获取）
    institutions: [],

    // 政策资讯（静态配置）
    policies: [
      {
        id: 1,
        title: '关于进一步完善养老服务体系的实施意见',
        summary: '加强养老服务设施建设，提升服务质量，完善保障制度',
        publishTime: '2024-01-15',
        department: '市民政局',
        type: 'policy',
        important: true
      },
      {
        id: 2,
        title: '养老服务补贴申请指南',
        summary: '符合条件的老年人可申请养老服务补贴，最高每月1000元',
        publishTime: '2024-01-10',
        department: '市财政局',
        type: 'guide',
        important: false
      },
      {
        id: 3,
        title: '智慧养老平台正式上线',
        summary: '通过信息化手段提升养老服务效率和质量',
        publishTime: '2024-01-08',
        department: '市科技局',
        type: 'news',
        important: false
      }
    ],

    // 我的预约（从 API 获取）
    myApplications: []
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    // 每次页面显示都刷新，确保状态最新
    this.loadData()
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 加载所有数据
  loadData() {
    this.setData({ loading: true })

    return Promise.all([
      this.loadInstitutions(),
      this.loadMyApplications()
    ]).catch(e => {
      console.error('加载数据失败', e)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // ==================== 养老机构 ====================

  async loadInstitutions() {
    try {
      const institutions = await elderlyService.getInstitutions({ page: 0, size: 20 })
      const list = Array.isArray(institutions) ? institutions : []

      const formatted = list.map(inst => ({
        id: inst.id,
        name: inst.name,
        type: inst.type,
        address: inst.address,
        phone: inst.phone,
        rating: inst.rating || 4.5,
        bedCount: inst.totalBeds || inst.bedCount,
        availableBeds: inst.availableBeds,
        price: inst.priceRange || '价格面议',
        features: Array.isArray(inst.features) ? inst.features : ['专业服务'],
        images: Array.isArray(inst.images) ? inst.images : ['/images/default-institution.jpg'],
        status: inst.status === 'AVAILABLE' ? 'available' : 'unavailable',
        description: inst.description || '专业的养老服务机构',
        establishedYear: inst.establishedDate
          ? new Date(inst.establishedDate).getFullYear() + '年'
          : '未知',
        staffCount: inst.staffCount || 0,
        services: this.getInstitutionServices(inst)
      }))

      this.setData({ institutions: formatted })
    } catch (e) {
      console.error('加载机构数据失败', e)
      wx.showToast({ title: '机构数据加载失败', icon: 'none' })
    }
  },

  // 根据机构属性推断服务类型
  getInstitutionServices(inst) {
    const services = []
    if (inst.medicalServices) services.push('医疗服务')
    if (inst.rehabilitationServices) services.push('康复服务')
    if (inst.mealServices) services.push('餐饮服务')
    if (inst.entertainmentServices) services.push('娱乐服务')
    if (services.length === 0) {
      const typeMap = {
        '综合型': ['居家养老', '机构养老'],
        '医养结合': ['医养结合', '康复护理'],
        '社区型': ['社区养老', '日间照料']
      }
      return typeMap[inst.type] || ['养老服务']
    }
    return services
  },

  // ==================== 我的预约 ====================

  async loadMyApplications() {
    try {
      // 直接从后端获取，不再读写本地缓存
      const result = await elderlyService.getUserAppointments({ page: 0, size: 5 })
      const list = Array.isArray(result) ? result : []

      const formatted = list
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
        .map(item => ({
          id: item.id,
          appointmentNo: item.appointmentNo,
          type: item.serviceType,
          status: this.getStatusText(item.status),
          statusCode: item.status,
          applyTime: this.formatDateTime(item.createdAt),
          serviceTime: `${item.appointmentDate || ''} ${item.appointmentTime || ''}`.trim(),
          provider: item.institutionName || '—',
          elderName: item.elderName || '—',
          elderAge: item.elderAge || 0,
          applicantName: item.applicantName || '—',
          applicantPhone: item.applicantPhone || '—',
          remark: item.remark || '',
          canCancel: item.status === 'PENDING',
          canRate: item.status === 'COMPLETED' && !item.rating
        }))

      this.setData({ myApplications: formatted })
    } catch (e) {
      console.error('加载预约记录失败', e)
      this.setData({ myApplications: [] })
    }
  },

  // ==================== 工具方法 ====================

  formatDateTime(value) {
    if (!value) return ''
    try {
      const date = new Date(value)
      if (isNaN(date.getTime())) return value
      const pad = n => n.toString().padStart(2, '0')
      return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
    } catch (e) {
      return value
    }
  },

  getStatusText(status) {
    return { PENDING: '待确认', CONFIRMED: '已确认', COMPLETED: '已完成', CANCELLED: '已取消' }[status] || '未知'
  },

  // ==================== 交互事件 ====================

  switchTab(e) {
    this.setData({ activeTab: parseInt(e.currentTarget.dataset.index) })
  },

  onSearchInput(e) {
    this.setData({ searchKeyword: e.detail.value })
  },

  onSearch() {
    const kw = this.data.searchKeyword.trim()
    if (!kw) {
      wx.showToast({ title: '请输入搜索关键词', icon: 'none' })
      return
    }
    wx.showToast({ title: `搜索: ${kw}`, icon: 'none' })
  },

  onServiceClick(e) {
    const service = e.currentTarget.dataset.service
    wx.showModal({
      title: service.name,
      content: `服务内容：${service.services.join('、')}\n价格范围：${service.price}`,
      confirmText: '立即预约',
      success: res => {
        if (res.confirm) {
          wx.navigateTo({
            url: `./appointment/appointment?serviceType=${encodeURIComponent(service.name)}`
          })
        }
      }
    })
  },

  onInstitutionClick(e) {
    const institution = e.currentTarget.dataset.institution
    wx.navigateTo({
      url: `/pages/services/elderly-care/institution-detail?id=${institution.id}`
    })
  },

  onPolicyClick(e) {
    const policy = e.currentTarget.dataset.policy
    wx.navigateTo({
      url: `/pages/news/detail?id=${policy.id}&type=policy`
    })
  },

  navigateToAppointment(e) {
    const serviceType = e.currentTarget.dataset.serviceType
    wx.navigateTo({
      url: `./appointment/appointment?serviceType=${encodeURIComponent(serviceType)}`
    })
  },

  applyService() {
    wx.navigateTo({ url: './appointment/appointment' })
  },

  viewAppointmentRecords() {
    wx.navigateTo({ url: './appointment-records/appointment-records' })
  },

  // 查看申请详情
  viewApplicationDetail(e) {
    if (e && e.stopPropagation) e.stopPropagation()
    const app = e.currentTarget.dataset.application
    wx.showModal({
      title: '申请详情',
      content: [
        `预约号：${app.appointmentNo || '无'}`,
        `服务类型：${app.type}`,
        `申请时间：${app.applyTime}`,
        `预约时间：${app.serviceTime}`,
        `服务机构：${app.provider}`,
        `服务对象：${app.elderName}（${app.elderAge}岁）`,
        `申请人：${app.applicantName}`,
        app.remark ? `备注：${app.remark}` : ''
      ].filter(Boolean).join('\n'),
      showCancel: false,
      confirmText: '知道了'
    })
  },

  // 取消申请
  cancelApplication(e) {
    if (e && e.stopPropagation) e.stopPropagation()
    const application = e.currentTarget.dataset.application

    if (application.statusCode !== 'PENDING') {
      wx.showToast({ title: '当前状态无法取消', icon: 'none' })
      return
    }

    wx.showModal({
      title: '取消申请',
      content: '确定要取消这个预约申请吗？取消后不可恢复。',
      confirmText: '确定取消',
      confirmColor: '#ff4444',
      success: res => {
        if (res.confirm) this.performCancelApplication(application)
      }
    })
  },

  async performCancelApplication(application) {
    wx.showLoading({ title: '取消中...', mask: true })
    try {
      await elderlyService.cancelAppointment(application.id, '用户主动取消')
      wx.hideLoading()
      wx.showToast({ title: '申请已取消', icon: 'success' })
      await this.loadMyApplications()
    } catch (e) {
      wx.hideLoading()
      console.error('取消申请失败', e)
      wx.showToast({ title: '取消失败，请重试', icon: 'none' })
    }
  },

  // 评价申请
  rateApplication(e) {
    if (e && e.stopPropagation) e.stopPropagation()
    wx.showModal({
      title: '服务评价',
      content: '该功能正在开发中，敬请期待！',
      showCancel: false,
      confirmText: '知道了'
    })
  },

  viewApplication(e) {
    wx.navigateTo({ url: './appointment-records/appointment-records' })
  },

  goBack() {
    wx.navigateBack()
  }
})
