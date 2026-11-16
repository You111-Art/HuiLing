const config = require('./config')
let paths = {}
let pending = false

function apiBase() {
  const local = 
    wx.getSystemInfoSync().platform === 'devtools'
  return local ? 'http://127.0.0.1:8094/api' : config.baseURL
}

function refresh() {
  if (pending) return
  pending = true
  const base = apiBase()
  wx.request({
    url: base + '/home/mini-program-links',
    timeout: 4000,
    success({ data }) {
      if (!data || !data.success || !Array.isArray(data.data)) return
      const updated = {}
      data.data.forEach(link => { updated[link.appId] = link.path })
      paths = updated
    },
    complete() { pending = false }
  })
}

function showAppUnavailable() {
  wx.showModal({ title: '无法打开该 App', content: '请先从目标 App 进入此小程序，再点击按钮返回。', showCancel: false })
}

function loadButtons(page) {
  const base = apiBase()
  const version = (page.buttonLoadVersion || 0) + 1
  page.buttonLoadVersion = version
  return new Promise(resolve => {
    wx.request({
      url: base + '/home/mini-program-buttons',
      success({ data }) {
        if (page.buttonLoadVersion !== version || !data || !data.success || !Array.isArray(data.data)) return resolve(false)
        const entry = wx.getEnterOptionsSync ? wx.getEnterOptionsSync() : wx.getLaunchOptionsSync()
        const sourceAppId = entry && entry.referrerInfo && entry.referrerInfo.appId
        const groups = {}
        const builtinButtons = {}
        for (const button of data.data) {
          if (button.deleted) {
            builtinButtons[button.builtinKey] = { deleted: true }
            continue
          }
          const imageUrl = button.image.startsWith('/service-icons/')
            ? button.image.replace('/service-icons/', '/images/') : base + button.image
          const entry = { ...button, imageUrl, launchApp: button.targetType === 'app' && sourceAppId === button.appId }
          if (button.builtinKey) {
            builtinButtons[button.builtinKey] = entry
          } else {
            if (!groups[button.section]) groups[button.section] = []
            groups[button.section].push(entry)
          }
        }
        const state = { customButtons: groups, builtinButtons }
        if (Array.isArray(page.data.homeConvenienceButtons)) {
          state.homeConvenienceButtons = [...(groups['便民服务'] || []), ...(groups['首页便民服务'] || [])]
        }
        page.setData(state, () => {
          resolve(true)
          if (page.data.showSearchResults && page.data.searchKeyword) page.performSearch(page.data.searchKeyword)
        })
      },
      fail(error) {
        require('./network-diagnostic')(error)
        resolve(false)
      }
    })
  })
}

function openButton(event) {
  const { appId, path, targetType } = event.currentTarget.dataset.button
  const fail = err => {
    if (!/cancel/i.test(err.errMsg || '')) wx.showToast({ title: '无法打开目标页面', icon: 'none' })
  }
  if (targetType === 'web') {
    return wx.navigateTo({ url: '/pages/webview/webview?url=' + encodeURIComponent(path), fail })
  }
  if (targetType === 'app') {
    return showAppUnavailable()
  }
  if (appId) return wx.navigateToMiniProgram({ appId, path, fail })
  const url = ('/' + path).replace(/^\/pages\/services\/services(?=\?|$)/, '/pages/index/index')
  const tabs = ['/pages/index/index', '/pages/news/news', '/pages/profile/profile']
  if (tabs.includes(url.split('?')[0])) return wx.switchTab({ url: url.split('?')[0], fail })
  wx.navigateTo({ url, fail })
}

module.exports = { showAppUnavailable, loadButtons, openButton, refresh, pathFor: appId => paths[appId] || '' }
