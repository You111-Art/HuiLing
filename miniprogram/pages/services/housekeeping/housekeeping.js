// housekeeping.js - 家政服务页面
const http = require('../../../utils/request.js');

Component({
  data: {
    currentTab: 0,
    tabs: [
      { id: 0, name: '家政公司' },
      { id: 1, name: '服务人员' },
      { id: 2, name: '我的预约' }
    ],
    housekeepingCompanies: [],
    serviceProviders: [],
    myAppointments: [],
    loading: false,
    companiesLoading: false,
    providersLoading: false
  },

  lifetimes: {
    attached() {
      // 清除旧的本地缓存，确保只显示后端真实数据
      try { wx.removeStorageSync('housekeepingBookings') } catch (e) {}
      this.loadData()
      this.loadMyAppointments()

      // 如果从预约页跳转回来，自动切换到"我的预约"标签
      const app = getApp()
      if (app.globalData._housekeepingTab === 2) {
        app.globalData._housekeepingTab = null
        this.setData({ currentTab: 2 })
      }
    }
  },

  pageLifetimes: {
    show() {
      this.loadMyAppointments()
    }
  },

  methods: {
    // ==================== 数据加载 ====================

    loadData() {
      this.loadHousekeepingCompanies()
      this.loadServiceProviders()
    },

    loadHousekeepingCompanies() {
      this.setData({ companiesLoading: true })
      http.get('/housekeeping/companies', { page: 0, size: 20 })
        .then(res => {
          const list = (res && res.content) ? res.content : (Array.isArray(res) ? res : [])
          const companies = list.map(c => ({
            id: c.id,
            name: c.name,
            contactPerson: c.contactPerson,
            phone: c.phone,
            workTime: c.workTime || c.businessHours,
            address: c.address,
            services: c.services || [],
            rating: c.rating || 0,
            orderCount: c.orderCount || 0,
            description: c.description,
            verified: c.verified,
            staffCount: c.staffCount || 0,
            hourlyRate: c.hourlyRate || 0
          }))
          this.setData({ housekeepingCompanies: companies, companiesLoading: false })
        })
        .catch(err => {
          console.error('加载家政公司失败:', err)
          this.setData({ housekeepingCompanies: [], companiesLoading: false })
          wx.showToast({ title: '加载公司数据失败', icon: 'none' })
        })
    },

    loadServiceProviders() {
      this.setData({ providersLoading: true })
      http.get('/housekeeping/staff', { page: 0, size: 20 })
        .then(res => {
          const list = (res && res.content) ? res.content : (Array.isArray(res) ? res : [])
          const providers = list.map(s => {
            let specialty = '家政服务'
            if (s.specialties) {
              try {
                const parsed = typeof s.specialties === 'string' ? JSON.parse(s.specialties) : s.specialties
                specialty = Array.isArray(parsed) ? (parsed[0] || specialty) : parsed
              } catch (e) { specialty = s.specialties }
            }
            let tags = []
            if (s.certifications) {
              try {
                const parsed = typeof s.certifications === 'string' ? JSON.parse(s.certifications) : s.certifications
                tags = Array.isArray(parsed) ? parsed.slice(0, 3) : [parsed]
              } catch (e) { tags = [s.certifications] }
            }
            return {
              id: s.id,
              name: s.name || '未知',
              age: s.age || 0,
              experience: `${s.experienceYears || 0}年`,
              specialty,
              rating: (parseFloat(s.rating) || 0).toFixed(1),
              orderCount: s.serviceCount || 0,
              price: `${s.hourlyRate || 0}元/小时`,
              tags,
              available: s.status === 'ACTIVE',
              phone: s.phone || ''
            }
          })
          this.setData({ serviceProviders: providers, providersLoading: false })
        })
        .catch(err => {
          console.error('加载服务人员失败:', err)
          this.setData({ serviceProviders: [], providersLoading: false })
          wx.showToast({ title: '加载人员数据失败', icon: 'none' })
        })
    },

    // 加载我的预约（从后端按当前登录用户过滤）
    loadMyAppointments() {
      http.get('/housekeeping/bookings', { page: 0, size: 50 })
        .then(res => {
          const list = (res && res.content) ? res.content : (Array.isArray(res) ? res : [])
          const formatted = list.map(b => ({
            id: b.id,
            bookingNo: b.bookingNo,
            serviceName: b.serviceType || '家政服务',
            companyName: b.company ? b.company.name : '—',
            providerName: b.staff ? b.staff.name : (b.staffName || '—'),
            appointmentTime: `${b.serviceDate || ''} ${b.serviceTime || ''}`.trim(),
            serviceDate: b.serviceDate,
            serviceTime: b.serviceTime,
            duration: b.duration,
            address: b.serviceAddress || '—',
            contactName: b.contactName || '—',
            contactPhone: b.contactPhone || '—',
            remark: b.specialRequirements || '',
            status: (b.status || '').toLowerCase(),
            statusText: this.getStatusText(b.status),
            price: b.totalFee ? `${b.totalFee}元` : (b.estimatedPrice ? `${b.estimatedPrice}元` : '—'),
            createTime: b.createdAt ? new Date(b.createdAt).getTime() : 0
          }))
          formatted.sort((a, b) => b.createTime - a.createTime)
          this.setData({ myAppointments: formatted })
        })
        .catch(err => {
          console.error('加载我的预约失败:', err)
          this.setData({ myAppointments: [] })
        })
    },

    getStatusText(status) {
      const map = {
        PENDING: '待确认', CONFIRMED: '已确认',
        IN_SERVICE: '服务中', COMPLETED: '已完成', CANCELLED: '已取消'
      }
      return map[(status || '').toUpperCase()] || status || '未知'
    },

    // ==================== 标签页切换 ====================

    onTabChange(e) {
      const index = parseInt(e.currentTarget.dataset.index)
      this.setData({ currentTab: index })
      if (index === 0 && this.data.housekeepingCompanies.length === 0) {
        this.loadHousekeepingCompanies()
      } else if (index === 1 && this.data.serviceProviders.length === 0) {
        this.loadServiceProviders()
      } else if (index === 2) {
        this.loadMyAppointments()
      }
    },

    switchToMyBookings() {
      this.setData({ currentTab: 2 })
      this.loadMyAppointments()
    },

    // ==================== 家政公司 ====================

    onCompanyTap(e) {
      const { company } = e.currentTarget.dataset
      wx.navigateTo({ url: `/pages/services/housekeeping/booking/booking?companyId=${company.id}&companyName=${company.name}` })
    },

    bookCompanyService(e) {
      if (e && typeof e.stopPropagation === 'function') e.stopPropagation()
      const { company } = e.currentTarget.dataset
      wx.navigateTo({ url: `/pages/services/housekeeping/booking/booking?companyId=${company.id}&companyName=${company.name}` })
    },

    viewCompanyDetail(e) {
      const company = e.currentTarget.dataset.company
      wx.navigateTo({ url: `./booking/booking?companyId=${company.id}&companyName=${company.name}` })
    },

    bookCompany(e) {
      const company = e.currentTarget.dataset.company
      wx.navigateTo({ url: `./booking/booking?companyId=${company.id}&companyName=${company.name}` })
    },

    // ==================== 服务人员 ====================

    onProviderTap(e) {
      const { provider } = e.currentTarget.dataset
      wx.navigateTo({ url: `/pages/services/housekeeping/booking/booking?providerId=${provider.id}&providerName=${provider.name}&specialty=${provider.specialty}` })
    },

    contactProvider(e) {
      if (e && typeof e.stopPropagation === 'function') e.stopPropagation()
      wx.showToast({ title: '消息功能开发中', icon: 'none' })
    },

    bookProvider(e) {
      if (e && typeof e.stopPropagation === 'function') e.stopPropagation()
      const { provider } = e.currentTarget.dataset
      if (!provider.available) {
        wx.showToast({ title: '该服务人员暂不可预约', icon: 'none' })
        return
      }
      wx.showModal({
        title: '预约服务',
        content: `确定要预约${provider.name}的${provider.specialty}吗？`,
        success: res => {
          if (res.confirm) {
            wx.navigateTo({ url: `/pages/services/housekeeping/booking/booking?providerId=${provider.id}&providerName=${provider.name}` })
          }
        }
      })
    },

    // ==================== 我的预约 ====================

    viewAppointment(e) {
      const { appointment } = e.currentTarget.dataset
      wx.showModal({
        title: '预约详情',
        content: `服务：${appointment.serviceName}\n时间：${appointment.appointmentTime}\n地址：${appointment.address}\n状态：${appointment.statusText}`,
        showCancel: false,
        confirmText: '知道了'
      })
    },

    cancelAppointment(e) {
      if (e && typeof e.stopPropagation === 'function') e.stopPropagation()
      const { appointment } = e.currentTarget.dataset
      if (appointment.status !== 'pending') {
        wx.showToast({ title: '当前状态不可取消', icon: 'none' })
        return
      }
      wx.showModal({
        title: '取消预约',
        content: '确定要取消这个预约吗？',
        confirmColor: '#f5222d',
        success: res => {
          if (res.confirm) {
            wx.showLoading({ title: '取消中...', mask: true })
            http.request({
              url: `/housekeeping/bookings/${appointment.id}/cancel?reason=${encodeURIComponent('用户主动取消')}`,
              method: 'PUT'
            })
              .then(() => {
                wx.hideLoading()
                wx.showToast({ title: '预约已取消', icon: 'success' })
                this.loadMyAppointments()
              })
              .catch(err => {
                wx.hideLoading()
                console.error('取消失败', err)
                wx.showToast({ title: '取消失败，请重试', icon: 'none' })
              })
          }
        }
      })
    },

    rateService(e) {
      if (e && typeof e.stopPropagation === 'function') e.stopPropagation()
      wx.showModal({
        title: '服务评价',
        content: '评价功能正在开发中，敬请期待。',
        showCancel: false,
        confirmText: '知道了'
      })
    },

    // ==================== 其他 ====================

    onSearch(e) {
      const keyword = e.detail.value
      if (keyword.trim()) {
        wx.showToast({ title: `搜索: ${keyword}`, icon: 'none' })
      }
    },

    refreshData() {
      const tab = this.data.currentTab
      if (tab === 0) this.loadHousekeepingCompanies()
      else if (tab === 1) this.loadServiceProviders()
      else this.loadMyAppointments()
    },

    navigateBack() {
      wx.navigateBack({ delta: 1 })
    }
  }
})
