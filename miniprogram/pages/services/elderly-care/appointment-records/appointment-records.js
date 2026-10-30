// appointment-records.js
const http = require('../../../../utils/request.js')

Page({
  data: {
    activeTab: 0,
    loading: false,
    appointmentList: [],
    filteredList: [],

    // 状态选项卡
    statusTabs: [
      { label: '全部', value: 'all' },
      { label: '待确认', value: 'PENDING' },
      { label: '已确认', value: 'CONFIRMED' },
      { label: '已完成', value: 'COMPLETED' },
      { label: '已取消', value: 'CANCELLED' }
    ],

    currentStatus: 'all'
  },

  onLoad() {
    this.loadAppointmentRecords()
  },

  onShow() {
    // 每次页面显示都从后端刷新，确保状态最新
    this.loadAppointmentRecords()
  },

  onPullDownRefresh() {
    this.loadAppointmentRecords().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 从后端接口加载预约记录
  loadAppointmentRecords() {
    this.setData({ loading: true })

    return http.get('/elderly/appointments', { page: 0, size: 50 })
      .then(res => {
        // 后端返回 Page<ElderlyAppointment>，取 content 数组
        const list = (res && res.content) ? res.content : (Array.isArray(res) ? res : [])

        // 按创建时间倒序
        list.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))

        const formattedList = list.map(item => this.formatAppointment(item))

        this.setData({
          appointmentList: formattedList,
          loading: false
        })
        this.filterAppointments()
      })
      .catch(err => {
        console.error('加载预约记录失败', err)
        this.setData({ loading: false })
        // 后端失败时降级读本地缓存
        this.loadFromLocalStorage()
      })
  },

  // 降级：从本地缓存读取（兼容旧数据）
  loadFromLocalStorage() {
    try {
      const appointments = wx.getStorageSync('elderlyAppointments') || []
      appointments.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
      const formattedList = appointments.map(item => this.formatLocalAppointment(item))
      this.setData({ appointmentList: formattedList })
      this.filterAppointments()
    } catch (e) {
      console.error('读取本地缓存失败', e)
    }
  },

  // 格式化后端返回的预约数据
  formatAppointment(item) {
    return {
      ...item,
      // 兼容 wxml 中的字段访问
      institution: {
        name: item.institutionName || '—'
      },
      applicant: {
        name: item.applicantName || item.contactName || '—',
        phone: item.applicantPhone || item.contactPhone || '—'
      },
      elder: {
        name: item.elderName || '—',
        age: item.elderAge || '—',
        gender: item.elderGender === 'MALE' ? '男' : item.elderGender === 'FEMALE' ? '女' : ''
      },
      appointmentDateTimeStr: `${item.appointmentDate || ''} ${item.appointmentTime || ''}`.trim(),
      createTimeStr: this.formatDateTime(item.createdAt),
      statusText: this.getStatusText(item.status),
      canCancel: item.status === 'PENDING',
      canRate: item.status === 'COMPLETED' && !item.rating
    }
  },

  // 格式化本地缓存的旧格式数据
  formatLocalAppointment(item) {
    return {
      ...item,
      institution: item.institution || { name: item.institutionName || '—' },
      applicant: item.applicant || { name: item.applicantName || '—' },
      elder: item.elder || { name: item.elderName || '—', age: item.elderAge || '—' },
      appointmentDateTimeStr: item.appointmentDateTimeStr ||
        `${item.appointmentDate || ''} ${item.appointmentTime || ''}`.trim(),
      createTimeStr: this.formatDateTime(item.createTime || item.createdAt),
      statusText: this.getStatusText(item.status),
      canCancel: item.status === 'PENDING',
      canRate: item.status === 'COMPLETED' && !item.rating
    }
  },

  // 格式化日期时间
  formatDateTime(value) {
    if (!value) return '—'
    try {
      // 兼容 "2026-05-11T09:24:33" 和时间戳
      const date = new Date(value)
      if (isNaN(date.getTime())) return value
      const year = date.getFullYear()
      const month = (date.getMonth() + 1).toString().padStart(2, '0')
      const day = date.getDate().toString().padStart(2, '0')
      const hours = date.getHours().toString().padStart(2, '0')
      const minutes = date.getMinutes().toString().padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}`
    } catch (e) {
      return value
    }
  },

  // 获取状态文本
  getStatusText(status) {
    const statusMap = {
      'PENDING': '待确认',
      'CONFIRMED': '已确认',
      'COMPLETED': '已完成',
      'CANCELLED': '已取消'
    }
    return statusMap[status] || '未知状态'
  },

  // 切换状态选项卡
  switchStatusTab(e) {
    const index = parseInt(e.currentTarget.dataset.index)
    const status = this.data.statusTabs[index].value
    this.setData({ activeTab: index, currentStatus: status })
    this.filterAppointments()
  },

  // 筛选预约记录
  filterAppointments() {
    const { appointmentList, currentStatus } = this.data
    let filteredList = [...appointmentList]

    if (currentStatus !== 'all') {
      filteredList = filteredList.filter(item => item.status === currentStatus)
    }

    this.setData({ filteredList })
  },

  // 查看预约详情
  viewDetail(e) {
    const appointment = e.currentTarget.dataset.appointment
    wx.navigateTo({
      url: `./appointment-detail/appointment-detail?id=${appointment.id}`
    })
  },

  // 取消预约
  cancelAppointment(e) {
    e.stopPropagation()
    const appointment = e.currentTarget.dataset.appointment

    if (appointment.status !== 'PENDING') {
      wx.showToast({ title: '当前状态无法取消', icon: 'none' })
      return
    }

    wx.showModal({
      title: '取消预约',
      content: '确定要取消这个预约吗？取消后不可恢复。',
      confirmText: '确定取消',
      confirmColor: '#ff4444',
      success: (res) => {
        if (res.confirm) {
          this.performCancelAppointment(appointment)
        }
      }
    })
  },

  // 执行取消预约（调用后端接口）
  performCancelAppointment(appointment) {
    wx.showLoading({ title: '取消中...', mask: true })

    // 后端接口：PUT /elderly/appointments/{id}/cancel?reason=xxx
    http.request({
      url: `/elderly/appointments/${appointment.id}/cancel?reason=${encodeURIComponent('用户主动取消')}`,
      method: 'PUT'
    })
      .then(() => {
        wx.hideLoading()
        wx.showToast({ title: '预约已取消', icon: 'success' })
        this.updateLocalCache(appointment.id, 'CANCELLED')
        this.loadAppointmentRecords()
      })
      .catch(err => {
        wx.hideLoading()
        console.error('取消预约失败', err)
        wx.showToast({ title: '取消失败，请重试', icon: 'none' })
      })
  },

  // 同步更新本地缓存（保持兼容）
  updateLocalCache(id, status) {
    try {
      const appointments = wx.getStorageSync('elderlyAppointments') || []
      const index = appointments.findIndex(item => item.id === id)
      if (index !== -1) {
        appointments[index].status = status
        wx.setStorageSync('elderlyAppointments', appointments)
      }
    } catch (e) {
      // ignore
    }
  },

  // 预约评价
  rateAppointment(e) {
    e.stopPropagation()
    const appointment = e.currentTarget.dataset.appointment
    wx.navigateTo({
      url: `./appointment-rate/appointment-rate?id=${appointment.id}`
    })
  },

  // 重新预约
  rebookAppointment(e) {
    const appointment = e.currentTarget && e.currentTarget.dataset
      ? e.currentTarget.dataset.appointment
      : null
    const serviceType = appointment ? appointment.serviceType : ''
    wx.navigateTo({
      url: `../appointment/appointment${serviceType ? '?serviceType=' + encodeURIComponent(serviceType) : ''}`
    })
  },

  // 返回上一页
  navigateBack() {
    wx.navigateBack()
  }
})
