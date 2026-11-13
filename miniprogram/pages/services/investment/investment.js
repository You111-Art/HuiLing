const http = require('../../../utils/request')
const formatDetail = require('./detail-content')
const formatTime = require('./consultation-time')
Page({
  data: {
    categories: ['招商政策', '涉企事项', '营商环境', '人才招商', '在线咨询'],
    category: '招商政策', keyword: '', content: '', rows: [], selected: null,
    loading: false, saving: false, error: ''
  },
  onShow() { this.load() },
  select(e) {
    this.setData({ category: e.currentTarget.dataset.category, rows: [], selected: null })
    this.load()
  },
  input(e) { this.setData({ [e.currentTarget.dataset.field]: e.detail.value }) },
  async load() {
    const version = this.version = (this.version || 0) + 1
    this.setData({ loading: true, error: '' })
    try {
      const rows = this.data.category === '在线咨询'
        ? await http.get('/investment/consultations')
        : await http.get('/home/investment', { category: this.data.category, keyword: this.data.keyword })
      if (version === this.version) this.setData({ rows: rows.map(row => ({ ...row, createdText: formatTime(row.created) })) })
    } catch (e) {
      if (version === this.version) this.setData({ rows: [], error: e.message || '加载失败，请重试' })
    } finally {
      if (version === this.version) this.setData({ loading: false })
    }
  },
  async submit() {
    if (this.data.saving) return
    const content = this.data.content.trim()
    if (!content) return wx.showToast({ title: '请输入咨询内容', icon: 'none' })
    this.setData({ saving: true })
    try {
      await http.post('/investment/consultations', { content })
      this.setData({ content: '' })
      wx.showToast({ title: '已提交' })
      await this.load()
    } catch (e) {
      wx.showToast({ title: e.message || '提交失败', icon: 'none' })
    } finally { this.setData({ saving: false }) }
  },
  detail(e) {
    const row = this.data.rows[e.currentTarget.dataset.index]
    if (row) this.setData({ selected: formatDetail(row) })
  },
  consultationDetail(e) {
    wx.navigateTo({ url: '/pages/services/investment/consultation-detail?id=' + encodeURIComponent(e.currentTarget.dataset.id) })
  },
  copyLink(e) { wx.setClipboardData({ data: e.currentTarget.dataset.url }) },
  preventMove() {},
  close() { this.setData({ selected: null }) }
})
