const http = require('../../../utils/request')
Page({
  data: { loading: true, failed: false, item: null },
  onLoad(options) {
    this.articleId = options.id || ''
  },
  onShow() { this.loadContent() },
  async onPullDownRefresh() {
    await this.loadContent()
    wx.stopPullDownRefresh()
  },
  async loadContent() {
    const version = this.loadVersion = (this.loadVersion || 0) + 1
    this.setData({ loading: true, failed: false, item: null })
    try {
      if (!this.articleId) return
      const items = await http.get('/home/help-center/articles')
      if (version !== this.loadVersion) return
      if (!Array.isArray(items)) throw new Error('帮助信息格式错误')
      const item = items.find(row => String(row.id) === String(this.articleId))
      this.setData({ item: item || null })
    } catch (e) {
      if (version === this.loadVersion) this.setData({ failed: true })
    } finally {
      if (version === this.loadVersion) this.setData({ loading: false })
    }
  }
})
