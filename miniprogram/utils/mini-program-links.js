const config = require('./config')
const { imageUrl } = require('./image')
const defaultSectionOrder = ['search', 'carousel', 'modules', 'ads', 'quick', 'life', 'policy', 'news']
// 微信「复制链接」得到的小程序链接，例如 #小程序://腾讯地图/找充电桩/b6FqXv830qJDpsr。
const shortLinkPattern = /^#(?:小程序|小游戏):\/\//
let paths = {}
let pending = false

function isShortLink(value) {
  return typeof value === 'string' && shortLinkPattern.test(value.trim())
}

function contentSections(order) {
  const valid = Array.isArray(order) && order.length === defaultSectionOrder.length &&
    order[0] === 'search' && order[1] === 'carousel' && defaultSectionOrder.every(section => order.includes(section))
  return (valid ? order : defaultSectionOrder).slice(2)
}

function refresh() {
  if (pending) return
  pending = true
  const base = config.baseURL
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
  const url = config.baseURL + '/home/mini-program-buttons?includeVisibility=true'
  const version = (page.buttonLoadVersion || 0) + 1
  page.buttonLoadVersion = version
  return new Promise(resolve => {
    wx.request({
      url,
      timeout: config.timeout || 10000,
      success({ statusCode, data }) {
        if (page.buttonLoadVersion !== version) return resolve(false)
        const homeConfig = data && data.data
        const legacy = Array.isArray(homeConfig)
        const buttons = legacy ? homeConfig : homeConfig && homeConfig.buttons
        if (statusCode < 200 || statusCode >= 300 || !data || !data.success || !Array.isArray(buttons) ||
            (!legacy && typeof homeConfig.otherSectionHidden !== 'boolean')) {
          console.error('首页服务配置加载失败', url, statusCode)
          page.setData({ buttonLoadFailed: true })
          return resolve(false)
        }
        const entry = wx.getEnterOptionsSync ? wx.getEnterOptionsSync() : wx.getLaunchOptionsSync()
        const sourceAppId = entry && entry.referrerInfo && entry.referrerInfo.appId
        const groups = {}
        const builtinButtons = {}
        for (const button of buttons) {
          if (button.deleted) {
            builtinButtons[button.builtinKey] = { deleted: true }
            continue
          }
          const entry = { ...button, imageUrl: imageUrl(button.image), launchApp: button.targetType === 'app' && sourceAppId === button.appId }
          if (button.builtinKey) {
            builtinButtons[button.builtinKey] = entry
          } else {
            if (!groups[button.section]) groups[button.section] = []
            groups[button.section].push(entry)
          }
        }
        const state = {
          customButtons: groups,
          builtinButtons,
          buttonLoadFailed: false,
          otherSectionHidden: legacy ? false : homeConfig.otherSectionHidden,
          contentSections: contentSections(legacy ? undefined : homeConfig.sectionOrder)
        }
        if (Array.isArray(page.data.homeConvenienceButtons)) {
          state.homeConvenienceButtons = [...(groups['便民服务'] || []), ...(groups['首页便民服务'] || [])]
        }
        page.setData(state, () => {
          resolve(true)
          if (page.data.showSearchResults && page.data.searchKeyword) page.performSearch(page.data.searchKeyword)
        })
      },
      fail(error) {
        if (page.buttonLoadVersion !== version) return resolve(false)
        page.setData({ buttonLoadFailed: true })
        require('./network-diagnostic')(error)
        resolve(false)
      }
    })
  })
}

function openButton(event) {
  const { appId, path = '', targetType, name } = event.currentTarget.dataset.button
  const fail = err => {
    if (!/cancel/i.test(err.errMsg || '')) wx.showToast({ title: '无法打开目标页面', icon: 'none' })
  }
  if (targetType === 'web') {
    const title = name ? '&title=' + encodeURIComponent(name) : ''
    return wx.navigateTo({ url: '/pages/webview/webview?url=' + encodeURIComponent(path) + title, fail })
  }
  if (targetType === 'app') {
    return showAppUnavailable()
  }
  if (isShortLink(path)) {
    // 小程序链接只能用 shortLink 打开，不能再传 appId/path。
    return wx.navigateToMiniProgram({ shortLink: path.trim(), fail })
  }
  if (appId) {
    // 管理端把小程序链接的短码单独存成了页面路径，微信会忽略它并打开首页。
    if (path && !/[/?]/.test(path)) {
      return wx.showToast({ title: '跳转链接配置不完整，请联系管理员', icon: 'none' })
    }
    return wx.navigateToMiniProgram({ appId, path, fail })
  }
  const url = ('/' + path.replace(/^\/+/, '')).replace(/^\/pages\/services\/services(?=\?|$)/, '/pages/index/index')
  const tabs = ['/pages/index/index', '/pages/news/news', '/pages/profile/profile']
  if (tabs.includes(url.split('?')[0])) return wx.switchTab({ url: url.split('?')[0], fail })
  wx.navigateTo({ url, fail })
}

module.exports = {
  contentSections, isShortLink, showAppUnavailable, loadButtons, openButton, refresh,
  pathFor: appId => paths[appId] || ''
}
