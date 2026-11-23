const http = require('../../../utils/request')
Page({
  data: { loading: true, failed: false, items: [], filteredItems: [], keyword: '', searching: false },
  onShow() { this.loadContent() },
  async onPullDownRefresh() { await this.loadContent(); wx.stopPullDownRefresh() },
  onSearchInput(e) {
    this.setData({ keyword: e.detail.value })
    this.filterItems()
  },
  clearSearch() {
    this.setData({ keyword: '' })
    this.filterItems()
  },
  filterItems() {
    const keyword = this.data.keyword.trim().toLowerCase()
    this.setData({
      searching: !!keyword,
      filteredItems: this.data.items.filter(item => !keyword ||
        (item.title || '').toLowerCase().includes(keyword) ||
        (item.content || '').toLowerCase().includes(keyword))
    })
  },
  openDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/profile/help-center/detail?id=' + encodeURIComponent(id) })
  },
  async loadContent() {
    const version = this.loadVersion = (this.loadVersion || 0) + 1
    this.setData({ loading: true, failed: false })
    try {
      const data = await http.get('/home/help-center/articles')
      if (version !== this.loadVersion) return
      if (!Array.isArray(data)) throw new Error('帮助信息格式错误')
      this.setData({ items: data.map(item => ({
        ...item,
        summary: (item.content || '').replace(/\s+/g, ' ').trim().slice(0, 80) + ((item.content || '').replace(/\s+/g, ' ').trim().length > 80 ? '…' : '')
      })) })
      this.filterItems()
    } catch (e) {
      if (version === this.loadVersion) this.setData({ failed: true, items: [], filteredItems: [] })
    } finally {
      if (version === this.loadVersion) this.setData({ loading: false })
    }
  }
})
