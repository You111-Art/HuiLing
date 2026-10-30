// booking.js
const http = require('../../../../utils/request.js');

Page({
  data: {
    company: null,
    companyId: null,

    serviceTypes: [],           // 从后端分类动态加载
    serviceTypeItems: [],       // 完整分类对象（含 basePrice）
    selectedServiceType: '',
    selectedServiceBasePrice: 0,

    bookingDate: '',
    bookingTime: '',
    minDate: '',
    maxDate: '',

    durationOptions: [
      { value: 2, label: '2小时' },
      { value: 3, label: '3小时' },
      { value: 4, label: '4小时' },
      { value: 6, label: '6小时' },
      { value: 8, label: '8小时' }
    ],
    duration: 2,

    contactName: '',
    contactPhone: '',
    address: '',
    remark: '',

    // 费用（与 wxml 字段名对齐）
    serviceInfo: { price: '¥0' },
    additionalFee: 0,
    totalPrice: '¥0',

    // 内部计算用
    serviceFee: 0,
    materialFee: 0,
    totalFee: 0,

    submitting: false,
    canSubmit: true
  },

  onLoad(options) {
    if (options.companyId) {
      this.setData({ companyId: options.companyId })
      this.loadCompanyInfo(options.companyId)
    }

    const today = new Date()
    const maxDate = new Date(today)
    maxDate.setDate(today.getDate() + 30)

    const nextHour = new Date(today)
    nextHour.setHours(nextHour.getHours() + 1)
    nextHour.setMinutes(0)

    this.setData({
      minDate: this.formatDate(today),
      maxDate: this.formatDate(maxDate),
      bookingDate: this.formatDate(today),
      bookingTime: this.formatTime(nextHour)
    })

    // 从后端加载服务分类
    this.loadServiceCategories()
  },

  // 从后端加载服务分类
  loadServiceCategories() {
    http.get('/housekeeping/categories')
      .then(res => {
        const list = Array.isArray(res) ? res : (res && res.data ? res.data : [])
        if (list.length > 0) {
          const serviceTypes = list.map(c => c.name)
          const firstItem = list[0]
          this.setData({
            serviceTypes,
            serviceTypeItems: list,
            selectedServiceType: firstItem.name,
            selectedServiceBasePrice: firstItem.basePrice || 50
          })
          this.calculateFees()
        } else {
          // 后端无数据时用默认值
          this.setData({
            serviceTypes: ['保洁', '月嫂', '育儿嫂', '养老护理', '家电维修', '管道疏通'],
            selectedServiceType: '保洁',
            selectedServiceBasePrice: 50
          })
          this.calculateFees()
        }
      })
      .catch(() => {
        this.setData({
          serviceTypes: ['保洁', '月嫂', '育儿嫂', '养老护理', '家电维修', '管道疏通'],
          selectedServiceType: '保洁',
          selectedServiceBasePrice: 50
        })
        this.calculateFees()
      })
  },

  // 从后端加载公司信息（获取真实时薪）
  loadCompanyInfo(companyId) {
    http.get(`/housekeeping/companies/${companyId}`)
      .then(res => {
        // request.js 已解包，res 就是 HousekeepingCompany 对象
        const company = res && res.id ? res : (res && res.data ? res.data : null)
        if (company) {
          this.setData({ company })
          this.calculateFees()
        }
      })
      .catch(err => {
        console.error('加载公司信息失败:', err)
        // 失败时用默认费率，calculateFees 已有默认值
        this.calculateFees()
      })
  },

  selectServiceType(e) {
    const type = e.currentTarget.dataset.type
    // 找到对应分类的基础价格
    const item = this.data.serviceTypeItems.find(c => c.name === type)
    this.setData({
      selectedServiceType: type,
      selectedServiceBasePrice: item ? (item.basePrice || 50) : 50
    })
    this.calculateFees()
  },

  onDateChange(e) {
    this.setData({ bookingDate: e.detail.value })
  },

  onTimeChange(e) {
    this.setData({ bookingTime: e.detail.value })
  },

  selectDuration(e) {
    this.setData({ duration: e.currentTarget.dataset.duration })
    this.calculateFees()
  },

  onContactNameInput(e) { this.setData({ contactName: e.detail.value }) },
  onContactPhoneInput(e) { this.setData({ contactPhone: e.detail.value }) },
  onAddressInput(e) { this.setData({ address: e.detail.value }) },
  onRemarkInput(e) { this.setData({ remark: e.detail.value }) },

  // 计算费用，结果同时写入 wxml 绑定字段
  calculateFees() {
    const { selectedServiceType, selectedServiceBasePrice, duration, company } = this.data

    // 优先用分类的 basePrice，其次用公司时薪，最后用默认值
    let hourlyRate = selectedServiceBasePrice || 50
    if (company && company.hourlyRate && !selectedServiceBasePrice) {
      hourlyRate = parseFloat(company.hourlyRate) || 50
    }

    // 服务类型费率调整（在 basePrice 基础上）
    const rateMap = { '月嫂': 1.0, '育儿嫂': 1.0, '家电维修': 1.0, '管道疏通': 1.0 }
    const rateAdj = rateMap[selectedServiceType] || 1.0
    const serviceFee = Math.round(hourlyRate * duration * rateAdj)

    // 材料费
    const materialFeeMap = { '家电维修': 50, '管道疏通': 30 }
    const materialFee = materialFeeMap[selectedServiceType] || 0
    const totalFee = serviceFee + materialFee

    this.setData({
      serviceFee,
      materialFee,
      totalFee,
      serviceInfo: { price: `¥${serviceFee}` },
      additionalFee: materialFee,
      totalPrice: `¥${totalFee}`
    })
  },

  // 提交预约
  submitBooking() {
    const { selectedServiceType, bookingDate, bookingTime, duration,
            contactName, contactPhone, address, totalFee } = this.data

    if (!contactName.trim()) { wx.showToast({ title: '请输入联系人姓名', icon: 'none' }); return }
    if (!contactPhone.trim()) { wx.showToast({ title: '请输入联系电话', icon: 'none' }); return }
    if (!/^1[3-9]\d{9}$/.test(contactPhone)) { wx.showToast({ title: '请输入正确的手机号', icon: 'none' }); return }
    if (!address.trim()) { wx.showToast({ title: '请输入服务地址', icon: 'none' }); return }

    wx.showModal({
      title: '确认预约',
      content: `您即将预约${bookingDate} ${bookingTime}的${selectedServiceType}服务，时长${duration}小时，预估费用¥${totalFee}元，是否确认？`,
      success: res => {
        if (res.confirm) this.doSubmitBooking()
      }
    })
  },

  doSubmitBooking() {
    this.setData({ submitting: true, canSubmit: false })
    wx.showLoading({ title: '提交中...', mask: true })

    const apiData = {
      companyId: parseInt(this.data.companyId) || 1,
      serviceType: this.data.selectedServiceType,
      serviceDate: this.data.bookingDate,
      serviceTime: this.data.bookingTime + ':00',
      duration: this.data.duration,
      contactName: this.data.contactName,
      contactPhone: this.data.contactPhone,
      serviceAddress: this.data.address,
      specialRequirements: this.data.remark || '',
      serviceFee: this.data.serviceFee,
      materialFee: this.data.materialFee,
      totalFee: this.data.totalFee,
      hourlyRate: this.data.company ? (parseFloat(this.data.company.hourlyRate) || 50) : 50,
      urgent: false,
      urgentFee: 0
    }

    http.post('/housekeeping/bookings', apiData)
      .then(res => {
        wx.hideLoading()
        this.setData({ submitting: false, canSubmit: true })

        const bookingNo = (res && res.bookingNo) ? res.bookingNo : '—'

        wx.showModal({
          title: '预约成功',
          content: `预约编号：${bookingNo}\n我们会尽快与您联系确认服务时间。`,
          showCancel: false,
          confirmText: '查看预约',
          success: () => {
            // 跳转回家政服务主页并切换到"我的预约"标签
            wx.redirectTo({
              url: '/pages/services/housekeeping/housekeeping',
              success: () => {
                // redirectTo 后新页面是 Component，通过 getCurrentPages 拿到实例
                const pages = getCurrentPages()
                const page = pages[pages.length - 1]
                // Component 的方法挂在 selectComponent 上，这里直接触发 tab 切换
                // 通过全局变量传递意图
                getApp().globalData._housekeepingTab = 2
              }
            })
          }
        })
      })
      .catch(err => {
        wx.hideLoading()
        this.setData({ submitting: false, canSubmit: true })
        console.error('预约失败:', err)
        wx.showModal({
          title: '预约失败',
          content: err.message || '服务器错误，请稍后重试',
          showCancel: false,
          confirmText: '知道了'
        })
      })
  },

  formatDate(date) {
    const y = date.getFullYear()
    const m = (date.getMonth() + 1).toString().padStart(2, '0')
    const d = date.getDate().toString().padStart(2, '0')
    return `${y}-${m}-${d}`
  },

  formatTime(date) {
    const h = date.getHours().toString().padStart(2, '0')
    const min = date.getMinutes().toString().padStart(2, '0')
    return `${h}:${min}`
  },

  navigateBack() {
    wx.navigateBack()
  }
})
