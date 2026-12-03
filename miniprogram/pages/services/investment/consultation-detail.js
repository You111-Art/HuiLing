const http = require('../../../utils/request')
const { loginDialog, requireLogin, loginOptions } = require('../../../utils/service-login')
const formatTime = require('./consultation-time')

Page({
  ...loginDialog,
  data: { loading: true, error: '', record: null },
  onLoad(options) {
    this.recordId = options.id
    requireLogin(this, () => this.load())
  },
  onShow() {
    if (wx.getStorageSync('token')) return this.load()
    this.setData({ loading: false, record: null, needsLogin: true })
  },
  async onPullDownRefresh() {
    try { await this.load() } finally { wx.stopPullDownRefresh() }
  },
  async load() {
    if (!requireLogin(this, () => this.load())) return
    const version = this.version = (this.version || 0) + 1
    this.setData({ loading: true, error: '', needsLogin: false })
    try {
      if (!this.recordId) throw new Error('缺少咨询记录编号')
      const rows = await http.get('/investment/consultations', {}, loginOptions(this))
      const row = rows.find(item => String(item.id) === this.recordId)
      if (!row) throw new Error('咨询记录不存在或无法查看')
      if (version === this.version) {
        this.setData({ record: { ...row, createdText: formatTime(row.created), repliedText: formatTime(row.replied_at) } })
      }
    } catch (error) {
      if (version === this.version) this.setData({ record: null, needsLogin: error.code === 401, error: error.message || '加载失败，请重试' })
    } finally {
      if (version === this.version) this.setData({ loading: false })
    }
  }
})
