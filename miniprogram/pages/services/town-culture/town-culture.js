const http = require('../../../utils/request')
const { imageUrl, onImageError } = require('../../../utils/image')
const defaultSettings = require('./page-defaults.js')
const categories = ['towns', 'attractions', 'specialties']
const bannerTargets = { TOWN: 'towns', ATTRACTION: 'attractions', SPECIALTY: 'specialties' }

function openDetail(type, id) {
  if (categories.includes(type) && id) {
    wx.navigateTo({ url: '/pages/services/town-culture/detail?type=' + type + '&id=' + encodeURIComponent(id) })
  }
}

Page({
  data: { settings: defaultSettings, currentTab: 0, searchKeyword: '', currentData: [], carouselImages: [], loading: true, failed: false },
  onImageError,
  onShow() {
    this.refresh()
    http.get('/town-culture/page-settings').then(overrides => {
      const settings = { ...defaultSettings, ...overrides }
      this.setData({ settings })
      wx.setNavigationBarTitle({ title: settings.pageTitle })
    }).catch(console.warn)
  },
  onPullDownRefresh() { this.refresh().finally(() => wx.stopPullDownRefresh()) },
  async refresh() {
    const version = this.version = (this.version || 0) + 1
    this.setData({ loading: true, failed: false })
    try {
      const [banners, ...lists] = await Promise.all(['banners/active', ...categories].map(path => http.get('/town-culture/' + path)))
      if (version !== this.version) return
      this.lists = lists.map(list => list.map(item => ({ ...item, image: imageUrl(item.image) })))
      this.setData({ carouselImages: banners.map(item => ({ ...item, url: imageUrl(item.image) })), loading: false })
      this.performSearch()
    } catch (error) {
      if (version === this.version) this.setData({ failed: true, loading: false })
    }
  },
  switchTab(e) {
    this.setData({ currentTab: Number(e.currentTarget.dataset.tab) })
    this.performSearch()
  },
  onSearchInput(e) {
    this.setData({ searchKeyword: e.detail.value })
    this.performSearch()
  },
  performSearch() {
    const list = this.lists ? this.lists[this.data.currentTab] : []
    const keyword = this.data.searchKeyword.trim().toLowerCase()
    this.setData({ currentData: list.filter(item => [item.name, item.shortDesc, item.description, item.location,
      item.industry, item.origin, item.category, item.type, ...(item.features || [])]
      .some(value => value && value.toLowerCase().includes(keyword))) })
  },
  viewDetail(e) { openDetail(categories[this.data.currentTab], e.currentTarget.dataset.id) },
  onBannerTap(e) {
    const banner = this.data.carouselImages[e.currentTarget.dataset.index]
    http.post('/town-culture/banners/' + banner.id + '/click').catch(console.warn)
    if (banner.linkType === 'EXTERNAL' && /^https?:\/\//i.test(banner.externalUrl)) {
      wx.navigateTo({ url: '/pages/webview/webview?url=' + encodeURIComponent(banner.externalUrl) })
    } else {
      openDetail(bannerTargets[banner.linkType], banner.targetId)
    }
  },
  onShareAppMessage() { return { title: this.data.settings.pageTitle, path: '/pages/services/town-culture/town-culture' } }
})
