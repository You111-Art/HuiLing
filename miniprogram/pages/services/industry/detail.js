const http = require('../../../utils/request')
const { imageUrl, onImageError } = require('../../../utils/image')

Page({
  data: { entry: null, image: '', loading: true, failed: false },
  onImageError,
  onLoad(options) {
    this.recordId = options.id
    this.machine = options.machine === '1'
    return this.load()
  },
  async load() {
    this.setData({ loading: true, failed: false })
    try {
      const rows = await http.get(this.machine ? '/industry/machines' : '/home/industry')
      const entry = rows.find(row => String(row.id) === this.recordId) || null
      if (entry) {
        const category = ['供应', '求购'].includes(entry.kind) ? '农产品供需' : entry.kind
        wx.setNavigationBarTitle({ title: category + '详情' })
      }
      this.setData({ entry, image: entry && entry.kind === '企业品牌' && entry.imageUrl ? imageUrl(entry.imageUrl) : '' })
    } catch (error) {
      this.setData({ failed: true })
    } finally {
      this.setData({ loading: false })
    }
  }
})
