const http = require('../../../utils/request')
const formatTime = require('./consultation-time')

Page({
  data: { loading: true, error: '', record: null },
  onLoad(options) { this.recordId = options.id },
  onShow() { this.load() },
  async onPullDownRefresh() {
    try { await this.load() } finally { wx.stopPullDownRefresh() }
  },
  async load() {
    const version = this.version = (this.version || 0) + 1
    this.setData({ loading: true, error: '' })
    try {
      if (!this.recordId) throw new Error('缺少咨询记录编号')
      const rows = await http.get('/investment/consultations')
      const row = rows.find(item => String(item.id) === this.recordId)
      if (!row) throw new Error('咨询记录不存在或无法查看')
      if (version === this.version) {
        this.setData({ record: { ...row, createdText: formatTime(row.created), repliedText: formatTime(row.replied_at) } })
      }
    } catch (error) {
      if (version === this.version) this.setData({ record: null, error: error.message || '加载失败，请重试' })
    } finally {
      if (version === this.version) this.setData({ loading: false })
    }
  }
})
