const miniProgramLinks = require('../../utils/mini-program-links')
const http = require('../../utils/http')
const { imageUrl, onImageError } = require('../../utils/image')

const latestPolicyLimit = 6
const buttonRefreshInterval = 30000

const services = [
  { name: '社会治理', key: '功能模块:社会治理', icon: 'legal', group: 'core', desc: '民生诉求', targetType: 'mini' },
  { name: '惠民服务', key: '功能模块:惠民服务', icon: 'housekeeping', group: 'core', desc: '飞鸟e家', targetType: 'mini' },
  { name: '数字劳务', key: '功能模块:数字劳务', icon: 'recruitment', group: 'core', desc: '安定零工宝', targetType: 'mini' },
  { name: '政府通讯录', key: '政务服务:政府通讯录', icon: 'daily-affairs', group: 'core', desc: '查询部门电话', path: 'services/directory/directory' },
  { name: '产业发展', key: '民生服务:产业发展', icon: 'township', group: 'core', desc: '供需、农技与品牌', path: 'services/industry/industry' },
  { name: '招商服务', key: '政务服务:招商服务', icon: 'venue-booking', group: 'core', desc: '招商政策与咨询', path: 'services/investment/investment' },
  { name: '甘快办', key: '政务服务:甘快办', icon: 'daily-affairs', group: 'quick', appId: 'wx0c420300ea704fe7', required: true },
  { name: '菜鸟速递', key: '民生服务:菜鸟速递', icon: 'express', group: 'quick', appId: 'wx99007df82e840301', required: true },
  { name: '公交查询', key: '交通出行:实时公交', icon: 'bus-realtime', group: 'quick', appId: 'wxb9e506ed4f66afc4' },
  { name: '找充电桩', key: '交通出行:找充电桩', icon: 'navigation', group: 'quick', appId: 'wx7643d5f831302ab0' },
  { name: '出行导航', key: '交通出行:出行导航', icon: 'navigation', group: 'quick', appId: 'wx7643d5f831302ab0' },
  { name: '客运中心', key: '交通出行:客运停车', icon: 'passenger-transport', group: 'quick' },
  { name: '交管12123', key: '交通出行:交管12123', icon: 'traffic-12123', group: 'quick', appId: 'wx49a80525eebd2583' },
  { name: '法律咨询', key: '便民服务:法律咨询', icon: 'legal', group: 'extra', path: 'services/legal/legal' },
  { name: '招聘服务', key: '民生服务:招聘服务', icon: 'recruitment', group: 'extra', appId: 'wxebef735baa48c8fb' },
  { name: '学区划分', key: '文化教育:学区划分', icon: 'school-district', group: 'extra' },
  { name: '三馆预约', key: '文化教育:三馆预约', icon: 'venue-booking', group: 'extra', path: 'services/venue-booking/venue-booking' },
  { name: '招聘公告', id: 'recruitment-notice', icon: 'recruitment', group: 'extra', desc: '凤城人力资源报名入口', path: 'http://www.adsdic.com/', targetType: 'web' },
  { name: '政策速递', key: '政务服务:智慧政策', icon: 'news-active', group: 'policy', desc: '惠民政策与惠企政策', path: 'services/smart-policy/smart-policy' },
  { name: '动态资讯', id: 'local-news', icon: 'news-active', group: 'news', path: 'news/news' },
]

const aliases = { 实时公交: '公交查询', 客运停车: '客运中心', 智慧政策: '政策速递' }
const legacyKeys = {
  '便民服务:法律咨询': '政务服务:法律咨询'
}
function getBuiltinEntry(service, saved, configLoaded) {
  const fixed = service.group === 'core' || service.required
  if (saved?.deleted) return null
  const targetType = service.targetType || (service.appId ? 'mini' : 'internal')
  const fallback = { name: service.name, targetType, appId: service.appId || '', path: targetType === 'internal' && service.path ? 'pages/' + service.path : service.path || '' }
  fallback.opensMiniProgram = Boolean(miniProgramLinks.miniProgramTarget(fallback))
  const legacyName = service.key?.split(':')[1]
  return {
    id: service.key || service.id,
    name: fixed || aliases[legacyName] ? service.name : saved?.name || service.name,
    sourceName: legacyName || '',
    desc: saved?.description ?? service.desc ?? '',
    backgroundImage: saved?.backgroundImage ? imageUrl(saved.backgroundImage) : '',
    icon: saved ? saved.imageUrl : (configLoaded ? '/images/' + service.icon + '.png' : ''),
    button: saved || fallback,
    useLinkPath: !saved && Boolean(service.appId)
  }
}

function customGroup(section, name) {
  if (section === '功能模块') return 'core'
  if (section === '今日安定') return 'news'
  if (section === '政策速递' || section === '智慧政策' || ['政策速递', '政府通讯录'].includes(name)) return 'policy'
  if (['快捷服务', '首页快捷服务', '便民导航'].includes(section) || services.some(service => service.group === 'quick' && service.name === name)) return 'quick'
  return 'extra'
}

function buildHome(builtinButtons = null, customButtons = {}, priorities = {}) {
  const groups = { core: [], quick: [], extra: [], policy: [], news: [] }
  const ads = []
  services.forEach(service => {
    const override = builtinButtons?.[service.key]
    const legacyKey = legacyKeys[service.key]
    const entry = override?.deleted && legacyKey
      ? getBuiltinEntry({ ...service, key: legacyKey }, builtinButtons[legacyKey], true)
      : getBuiltinEntry(service, override, Boolean(builtinButtons))
    if (entry) groups[service.group].push(entry)
  })
  const defaultAd = builtinButtons?.['首页广告位:垠上鲜']
  if (defaultAd && !defaultAd.deleted) ads.push(defaultAd)

  Object.keys(customButtons).forEach(section => {
    customButtons[section].forEach(button => {
      if (section === '首页广告位') {
        ads.push(button)
        return
      }
      const name = section === '功能模块' ? button.name : aliases[button.name] || button.name
      const entry = { id: 'custom-' + button.id, name, desc: button.description || '', icon: button.imageUrl,
        backgroundImage: button.backgroundImage ? imageUrl(button.backgroundImage) : '', button }
      const group = customGroup(section, name)
      const index = group === 'quick' ? groups.quick.findIndex(item => item.name === name) : -1
      if (index < 0) groups[group].push(entry)
      else groups.quick[index] = entry
    })
  })
  const priority = key => priorities[key] ?? 100
  for (const entries of Object.values(groups)) {
    entries.sort((a, b) => priority(a.id) - priority(b.id))
  }
  const adPriority = ad => priority(ad.builtinKey || 'custom-' + ad.id)
  ads.sort((a, b) => adPriority(a) - adPriority(b))
  const policyEntry = groups.policy.find(entry => entry.id === '政务服务:智慧政策')
  return { groups, policyEntry: policyEntry || null, ads: ads.map(ad => ({ ...ad, fallbackSrc: bundledHomeImage(ad.imageUrl) })) }
}

// 只为已随包提供原图副本的资源兜底，管理员新上传的内容仍使用自己的地址。
const bundledImages = new Map()
function bundledHomeImage(url) {
  return bundledImages.get((url || '').split(/[?#]/)[0]) || ''
}

const fallbackBanners = [
  ['city', '智慧城市服务平台', '/pages/index/index', '2026-05/1fabc623430f4f4390549952bc67e326.jpg'],
  ['lake', '便民服务大厅', '/pages/index/index'],
  ['crop', '美丽乡村风光', ''],
  ['gym', '数字化政务服务', '/pages/index/index'],
  ['square', '绿色生态发展', ''],
  ['temple', '传统文化传承', '']
].map(([id, title, linkUrl, filename = id + '.jpg']) => {
  const url = '/images/home/' + id + '.jpg'
  bundledImages.set(imageUrl('/images/banners/' + filename), url)
  return { id, title, linkUrl, url }
})
for (const path of ['home/yinshangxian-banner.webp', 'buttons/2026-11/yinshangxian-banner.webp']) {
  bundledImages.set(imageUrl(path), '/images/home/yinshangxian-banner.jpg')
}

Component({
  data: {
    ...buildHome(),
    contentSections: miniProgramLinks.contentSections(),
    builtinButtons: null,
    customButtons: {},
    buttonPriorities: {},
    otherSectionHidden: false,
    buttonLoadFailed: false,
    refresherTriggered: false,
    searchKeyword: '',
    showSearchResults: false,
    searchResults: [],
    carouselImages: fallbackBanners,
    latestPolicies: [],
    policyState: 'loading',
    searchTop: 24,
    searchRight: 104,
    searchHeight: 32
  },

  observers: {
    'builtinButtons, customButtons, buttonPriorities': function (builtin, custom, priorities) {
      this.setData(buildHome(builtin, custom, priorities))
    }
  },

  lifetimes: {
    detached() {
      clearInterval(this.buttonRefreshTimer)
      this.buttonLoadVersion = (this.buttonLoadVersion || 0) + 1
    },
    attached() {
      const capsule = wx.getMenuButtonBoundingClientRect()
      const { windowWidth } = wx.getWindowInfo ? wx.getWindowInfo() : wx.getSystemInfoSync()
      if (capsule.left > 0 && capsule.height > 0) {
        this.setData({ searchTop: capsule.top, searchRight: windowWidth - capsule.left + 10, searchHeight: capsule.height })
      }
      this.loadHomeContent()
    }
  },

  methods: {
    onShow() {
      this.refreshButtons()
      this.loadLatestPolicies()
      clearInterval(this.buttonRefreshTimer)
      this.buttonRefreshTimer = setInterval(() => miniProgramLinks.loadButtons(this, true), buttonRefreshInterval)
    },
    onHide() {
      clearInterval(this.buttonRefreshTimer)
    },
    onAppButtonTap() {},
    onLaunchAppError: miniProgramLinks.showAppUnavailable,
    onCustomButtonTap: miniProgramLinks.openButton,
    onImageError,

    refreshButtons() {
      miniProgramLinks.refresh()
      return miniProgramLinks.loadButtons(this)
    },

    async loadHomeContent() {
      const version = (this.contentVersion || 0) + 1
      this.contentVersion = version
      try {
        const result = await http.get('/home/banners', {})
        if (result?.success && this.contentVersion === version && Array.isArray(result.data)) {
          const carouselImages = result.data.map(({ id, title, image, linkUrl, link_url }) => {
            const url = imageUrl(image)
            return { id, title, url, fallbackSrc: bundledHomeImage(url), linkUrl: linkUrl || link_url }
          })
          this.setData({ carouselImages: carouselImages.length ? carouselImages : fallbackBanners })
        }
      } catch (error) {
        console.warn('首页轮播图加载失败', error)
      }
    },

    async loadLatestPolicies() {
      const version = (this.policyVersion || 0) + 1
      this.policyVersion = version
      this.setData({ policyState: 'loading' })
      try {
        const result = await http.get('/news/policies', { category: '政策速递', page: 0, size: latestPolicyLimit })
        if (version !== this.policyVersion) return
        if (!result?.success || !Array.isArray(result.data?.content)) throw new Error('政策列表加载失败')
        const latestPolicies = result.data.content.slice(0, latestPolicyLimit).map(({ id, title, publishTime }) => ({
          id, title, date: String(publishTime || '').slice(0, 10)
        }))
        this.setData({ latestPolicies, policyState: 'ready' })
      } catch {
        if (version === this.policyVersion) this.setData({ policyState: 'error' })
      }
    },

    onPolicyTap(event) {
      wx.navigateTo({ url: '/pages/news/detail/detail?id=' + encodeURIComponent(event.currentTarget.dataset.id) })
    },

    onCarouselTap(event) {
      const banner = this.data.carouselImages[event.currentTarget.dataset.index]
      if (typeof banner?.linkUrl !== 'string' || /^\/?pages\/services\/(town-culture|anti-fraud|elderly-care|children-vaccine|housekeeping|insurance)\//.test(banner.linkUrl)) return
      if (/^https?:\/\//i.test(banner.linkUrl)) return this.openDestination({ name: banner.title, targetType: 'web', path: banner.linkUrl })
      if (/^\/?pages\//.test(banner.linkUrl)) this.openDestination({ targetType: 'internal', path: banner.linkUrl })
    },

    openDestination(button) {
      miniProgramLinks.openButton({ currentTarget: { dataset: { button } } })
    },

    onEntryTap(event) {
      const { item } = event.currentTarget.dataset
      const { button, useLinkPath } = item
      this.onCloseSearch()
      if (button.targetType === 'mini' && !button.appId && !miniProgramLinks.isShortLink(button.path)) {
        return wx.showToast({ title: (item.desc || item.name) + '暂未开放', icon: 'none' })
      }
      this.openDestination(useLinkPath ? { ...button, path: miniProgramLinks.pathFor(button.appId) } : button)
    },

    onSearchInput(event) {
      const searchKeyword = event.detail.value
      this.setData({ searchKeyword, showSearchResults: Boolean(searchKeyword.trim()) })
      this.performSearch(searchKeyword)
    },

    performSearch(keyword) {
      const term = keyword.trim().toLowerCase()
      const searchResults = term ? Object.values(this.data.groups).flat().filter(service =>
        [service.name, service.desc, service.sourceName].some(text => text && text.toLowerCase().includes(term))
      ) : []
      this.setData({ searchResults })
    },

    onCloseSearch() {
      if (this.data.searchKeyword || this.data.showSearchResults) {
        this.setData({ searchKeyword: '', showSearchResults: false, searchResults: [] })
      }
    },

    onScanTap() {
      wx.scanCode({
        success: () => wx.showToast({ title: '扫码成功', icon: 'success' }),
        fail: error => {
          if (!/cancel/i.test(error.errMsg || '')) wx.showToast({ title: '扫码失败', icon: 'none' })
        }
      })
    },

    async onPullDownRefresh() {
      if (this.data.refresherTriggered) return
      this.setData({ refresherTriggered: true })
      try {
        await Promise.all([this.refreshButtons(), this.loadHomeContent(), this.loadLatestPolicies()])
      } finally {
        this.setData({ refresherTriggered: false })
      }
    }
  }
})
