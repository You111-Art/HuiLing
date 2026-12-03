const config = require('./config')
const placeholder = '/images/image-placeholder.png'
const pendingDownloads = new Map()
const downloadedImages = new Map()

function imageBase() {
  return (config.imageBaseURL || config.baseURL).replace(/\/+$/, '')
}

function imageUrl(value) {
  let path = typeof value === 'string' ? value.trim() : ''
  if (!path) return placeholder
  if (/^\/?service-icons\//.test(path)) return path.replace(/^\/?service-icons\//, '/images/')
  if (/^(?:wxfile:|data:|http:\/\/tmp\/)/i.test(path)) return path
  const absolute = path.match(/^https?:\/\/([^/?#]+)(\/[^?#]*)?([?#].*)?$/i)
  if (absolute) {
    const authority = absolute[1].toLowerCase()
    const baseAuthority = imageBase().match(/^https?:\/\/([^/]+)/i)[1].toLowerCase()
    const ownServer = authority === baseAuthority || authority === 'zhad.fbtohome.cn' ||
      /^(?:localhost|127\.0\.0\.1|\[::1\]|192\.168\.\d+\.\d+|10\.\d+\.\d+\.\d+|172\.(?:1[6-9]|2\d|3[01])\.\d+\.\d+):(?:8086|8094)$/.test(authority)
    if (!ownServer || !/^\/(?:api\/)?images\//.test(absolute[2] || '')) return path
    path = absolute[2] + (absolute[3] || '')
  }
  const relative = path.replace(/^\/?(?:api\/)?(?:images\/)?/, '')
  return imageBase() + '/images/' + relative
}

function downloadImage(url) {
  if (downloadedImages.has(url)) return Promise.resolve(downloadedImages.get(url))
  if (pendingDownloads.has(url)) return pendingDownloads.get(url)
  const task = new Promise((resolve, reject) => {
    wx.downloadFile({
      url,
      timeout: config.timeout || 10000,
      success(result) {
        if (result.statusCode >= 200 && result.statusCode < 300 && result.tempFilePath) resolve(result.tempFilePath)
        else reject(new Error('图片下载失败：HTTP ' + result.statusCode))
      },
      fail: reject
    })
  }).then(file => {
    // 仅保存本次运行中的临时文件引用；限制数量，避免列表滚动无限增长。
    if (downloadedImages.size >= 32) downloadedImages.delete(downloadedImages.keys().next().value)
    downloadedImages.set(url, file)
    return file
  }).finally(() => pendingDownloads.delete(url))
  pendingDownloads.set(url, task)
  return task
}

function valueAt(data, path) {
  return path.replace(/\[(\d+)\]/g, '.$1').split('.').reduce((value, key) =>
    value && Object.prototype.hasOwnProperty.call(value, key) ? value[key] : undefined, data)
}

async function onImageError(event) {
  const { list, index, path, src, fallback, hideOnError } = event.currentTarget.dataset
  const field = list === 'carouselImages' ? 'url' : 'image'
  const target = path || (list && index !== undefined ? list + '[' + index + '].' + field : '')
  if (!target) return
  const source = valueAt(this.data, target)
  if (!source || source === placeholder || (src && src !== source)) return
  console.warn('图片加载失败', source, event.detail && event.detail.errMsg)
  let replacement = hideOnError ? '' : (fallback && fallback !== source ? fallback : placeholder)
  if (/^https?:\/\//i.test(source) && !/^http:\/\/tmp\//i.test(source)) {
    try {
      replacement = await downloadImage(imageUrl(source))
    } catch (error) {
      console.warn('图片下载重试失败', source, error.errMsg || error.message)
    }
  } else {
    // 临时文件若已失效，清除缓存，下拉刷新后可重新下载。
    downloadedImages.forEach((file, url) => { if (file === source) downloadedImages.delete(url) })
  }
  // 请求期间可能刷新、换页或更换图片，旧响应不能覆盖新内容。
  if (valueAt(this.data, target) === source) {
    this.setData({ [target]: replacement })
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
