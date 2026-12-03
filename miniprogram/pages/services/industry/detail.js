const http = require('../../../utils/request')
const { loginDialog, requireLogin, loginOptions } = require('../../../utils/service-login')
const { imageUrl, onImageError } = require('../../../utils/image')

Page({
  ...loginDialog,
  data: { entry: null, image: '', loading: true, failed: false },
  onImageError,
  onLoad(options) {
    this.recordId = options.id
    this.machine = options.machine === '1'
    if (this.machine) requireLogin(this, () => this.load())
  },
  onShow() {
    if (!this.machine || wx.getStorageSync('token')) return this.load()
    this.setData({ loading: false, entry: null, needsLogin: true })
  },
  async load() {
    if (this.machine && !requireLogin(this, () => this.load())) return
    this.setData({ loading: true, failed: false, needsLogin: false })
    try {
      const rows = this.machine
        ? await http.get('/industry/machines', {}, loginOptions(this))
        : await http.get('/home/industry')
      const entry = rows.find(row => String(row.id) === this.recordId) || null
      if (entry) {
        const category = ['供应', '求购'].includes(entry.kind) ? '农产品供需' : entry.kind
        wx.setNavigationBarTitle({ title: category + '详情' })
      }
      this.setData({ entry, image: entry && entry.kind === '企业品牌' && entry.imageUrl ? imageUrl(entry.imageUrl) : '' })
    } catch (error) {
      this.setData({ entry: null, failed: true, needsLogin: this.machine && error.code === 401 })
    } finally {
      this.setData({ loading: false })
    }
  }
})
