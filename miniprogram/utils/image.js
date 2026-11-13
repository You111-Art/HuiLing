const config = require('./config')
const placeholder = '/images/image-placeholder.png'

function imageUrl(value) {
  const path = (value || '').trim()
  if (!path) return placeholder
  if (/^https?:\/\//i.test(path)) return path
  const relative = path.replace(/^\/?(?:api\/)?(?:images\/)?/, '')
  return config.baseURL + '/images/' + relative
}

function onImageError(event) {
  const { list, index } = event.currentTarget.dataset
  const field = list === 'carouselImages' ? 'url' : 'image'
  const item = this.data[list][index]
  if (item && item[field] !== placeholder) {
    this.setData({ [list + '[' + index + '].' + field]: placeholder })
  }
}

function compressAvatar(src) {
  return new Promise((resolve, reject) => wx.compressImage({
    src, quality: 80,
    success: result => resolve(result.tempFilePath),
    fail: reject
  }))
}

module.exports = { imageUrl, onImageError, compressAvatar }
