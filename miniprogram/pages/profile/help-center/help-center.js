const http = require('../../../utils/request')
Page({
  data: { loading: true, failed: false, items: [], filteredItems: [], keyword: '', searching: false },
  onLoad() { this.loadContent() },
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
    this.setData({ loading: true, failed: false })
    try {
      const data = await http.get('/home/help-center/articles')
      this.setData({ items: Array.isArray(data) ? data.map(item => ({
        ...item,
        summary: (item.content || '').replace(/\s+/g, ' ').trim().slice(0, 80) + ((item.content || '').replace(/\s+/g, ' ').trim().length > 80 ? '…' : '')
      })) : [] })
      this.filterItems()
    } catch (e) {
      this.setData({ failed: true })
    } finally {
      this.setData({ loading: false })
    }
  }
})
