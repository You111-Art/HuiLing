const http = require('../../../utils/request')
const { imageUrl, onImageError } = require('../../../utils/image')
const labels = {
  townName: '所属乡镇', area: '面积', population: '人口', industry: '主要产业', attractions: '代表景点',
  specialties: '地方特产', location: '地理位置', coordinates: '地理坐标', type: '景点类型', rating: '景点评分',
  openTime: '开放时间', ticket: '门票', bestSeason: '推荐季节', facilities: '配套设施', origin: '产地',
  category: '特产分类', price: '参考价格', season: '供应季节', certification: '产品认证',
  nutritionalValue: '营养价值', productionProcess: '制作工艺', storageMethod: '保存方式', purchaseChannels: '购买渠道',
  contactPhone: '联系电话', contactAddress: '联系地址', website: '网站'
}
function mapPosition(coordinates) {
  if (typeof coordinates !== 'string') return null
  const pair = coordinates.split(/[,，]/).map(part => part.trim())
  if (pair.length !== 2 || !pair.every(part => /^[-+]?\d+(?:\.\d+)?$/.test(part))) return null
  const [longitude, latitude] = pair.map(Number)
  return Math.abs(longitude) <= 180 && Math.abs(latitude) <= 90 ? { longitude, latitude } : null
}

Page({
  data: { loading: true, error: '', item: null, photos: [], facts: [] },
  onImageError,
  onLoad({ type, id }) {
    const capsule = wx.getMenuButtonBoundingClientRect()
    this.setData({
      navTop: capsule.top || 28,
      navHeight: capsule.height || 32
    })
    if (!['towns', 'attractions', 'specialties'].includes(type) || !/^[1-9]\d*$/.test(id)) {
      this.setData({ loading: false, error: '详情链接无效' })
      return
    }
    this.path = '/town-culture/' + type + '/' + id
    this.load()
  },
  async load() {
    if (!this.path) return
    this.setData({ loading: true, error: '' })
    try {
      const item = await http.get(this.path)
      const photos = [...new Set([item.image, ...(item.images || [])].filter(Boolean).map(imageUrl))]
      const facts = Object.keys(labels).flatMap(key => {
        let value = item[key]
        if (Array.isArray(value)) value = value.join('、')
        if (value == null || value === '') return []
        const unit = { area: ' km²', population: ' 万人' }[key] || ''
        return [{ key, label: labels[key], value: value + unit }]
      })
      this.setData({ item, photos, facts, position: mapPosition(item.coordinates), loading: false })
    } catch (error) {
      this.setData({ loading: false, error: '内容暂时无法查看', retry: true })
    }
  },
  goBack() {
    if (getCurrentPages().length > 1) wx.navigateBack()
    else wx.switchTab({ url: '/pages/index/index' })
  },
  openMap() {
    const { position, item } = this.data
    if (!position) return
    wx.openLocation({
      ...position,
      name: item.name,
      address: item.contactAddress || item.location || '',
      fail: () => wx.showToast({ title: '地图打开失败，请重试', icon: 'none' })
    })
  },
  preview(e) { wx.previewImage({ current: e.currentTarget.dataset.src, urls: this.data.photos }) }
})
