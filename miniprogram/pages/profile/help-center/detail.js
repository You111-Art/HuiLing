const http = require('../../../utils/request')
Page({
  data: { loading: true, failed: false, item: null },
  onLoad(options) {
    this.articleId = options.id || ''
    this.loadContent()
  },
  async onPullDownRefresh() {
    await this.loadContent()
    wx.stopPullDownRefresh()
  },
  async loadContent() {
    this.setData({ loading: true, failed: false, item: null })
    try {
      if (!this.articleId) return
      const items = await http.get('/home/help-center/articles')
      const item = Array.isArray(items) ? items.find(row => String(row.id) === String(this.articleId)) : null
      this.setData({ item: item || null })
    } catch (e) {
      this.setData({ failed: true })
    } finally {
      this.setData({ loading: false })
    }
  }
})
