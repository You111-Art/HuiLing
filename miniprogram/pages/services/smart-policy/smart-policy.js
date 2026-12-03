const http = require('../../../utils/request.js')
const { imageUrl, onImageError } = require('../../../utils/image')
const policyCategories = new Set(['惠民政策', '惠企政策', '政策公告', '政策速递'])

Page({
  onImageError,
  data: {
    categories: [
      { name: '惠民政策', description: '民生保障' },
      { name: '惠企政策', description: '企业支持' }
    ],
    activeCategory: '政策速递',
    keyword: '',
    policies: [],
    loading: false,
    error: false,
    hasMore: true,
    page: 0
  },

  onLoad() {
    this.requestId = 0
  },

  onShow() {
    this.loadPolicies(true)
  },

  onUnload() {
    this.requestId += 1
  },

  onInput(event) {
    this.setData({ keyword: event.detail.value })
  },

  onSearch() {
    this.loadPolicies(true)
  },

  onClear() {
    this.setData({ keyword: '' })
    this.loadPolicies(true)
  },

  onCategoryTap(event) {
    const category = event.currentTarget.dataset.category
    this.setData({ activeCategory: this.data.activeCategory === category ? '政策速递' : category })
    this.loadPolicies(true)
  },

  async loadPolicies(reset) {
    if (!reset && (this.data.loading || !this.data.hasMore)) return
    const requestId = ++this.requestId
    const page = reset ? 0 : this.data.page
    this.setData({ loading: true, error: false })
    if (reset) this.setData({ policies: [], page: 0, hasMore: true })
    try {
      const category = this.data.activeCategory
      const keyword = this.data.keyword.trim()
      const result = await http.get('/news/policies', { category, keyword, page, size: 30 })
      if (requestId !== this.requestId) return
      // 旧接口可能按历史标题选编文章，已明确设置的政策分类以管理端保存值为准。
      const visible = category === '政策速递' ? result.content : result.content.filter(item =>
        !policyCategories.has(item.category) || item.category === category)
      const policies = visible.map(item => ({
        ...item,
        image: item.image && item.image.trim() ? imageUrl(item.image) : '',
        category: item.category === '政策速递' ? '政策公告' : item.category,
        date: String(item.publishTime || item.createdAt || '').slice(0, 10)
      }))
      this.setData({
        policies: reset ? policies : this.data.policies.concat(policies),
        page: page + 1,
        hasMore: !result.last
      })
    } catch (error) {
      if (requestId === this.requestId) this.setData({ error: true })
    } finally {
      if (requestId === this.requestId) {
        this.setData({ loading: false })
        wx.stopPullDownRefresh()
      }
    }
  },

  onRetry() {
    this.loadPolicies(this.data.policies.length === 0)
  },

  onPullDownRefresh() {
    this.loadPolicies(true)
  },

  onReachBottom() {
    if (!this.data.error) this.loadPolicies(false)
  },

  onPolicyTap(event) {
    wx.navigateTo({ url: `/pages/news/detail/detail?id=${encodeURIComponent(event.currentTarget.dataset.id)}` })
  }
})
