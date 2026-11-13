const http = require('../../../utils/http')

function normalize(value) {
  return value.replace(/[\s()（）-]/g, '')
}

Page({
  data: { categories: ['全部', '部门', '窗口'], category: '全部', query: '', results: [], loading: true, failed: false },
  onShow() {
    this.load()
  },
  async load() {
    const sequence = (this.sequence || 0) + 1
    this.sequence = sequence
    this.setData({ loading: true, failed: false })
    try {
      const response = await http.get('/home/government-directory')
      if (this.sequence !== sequence) return
      if (!response.success || !Array.isArray(response.data)) throw new Error('通讯录读取失败')
      this.contacts = response.data
      this.filter(this.data.category, this.data.query)
    } catch (error) {
      if (this.sequence === sequence) {
        this.contacts = []
        this.setData({ results: [], failed: true })
      }
    } finally {
      if (this.sequence === sequence) this.setData({ loading: false })
    }
  },
  search(event) {
    this.filter(this.data.category, event.detail.value)
  },
  changeCategory(event) {
    this.filter(event.currentTarget.dataset.category, this.data.query)
  },
  filter(category, query) {
    const term = normalize(query)
    const results = (this.contacts || []).filter(item =>
      (category === '全部' || category === item.category) &&
      [item.name, item.service, item.phone].some(value => normalize(value).includes(term))
    )
    this.setData({ category, query, results })
  },
  dial(event) {
    wx.makePhoneCall({
      phoneNumber: normalize(event.currentTarget.dataset.phone),
      fail(error) {
        if (!/cancel/i.test(error.errMsg)) wx.showToast({ title: '未能拨号，请稍后重试', icon: 'none' })
      }
    })
  },
  copySource(event) {
    wx.setClipboardData({ data: event.currentTarget.dataset.url })
  }
})
