const miniProgramLinks = require('../../utils/mini-program-links')
const http = require('../../utils/http')
const { imageUrl, onImageError } = require('../../utils/image')

const services = [
  { name: '家政服务', key: '便民服务:家政服务', icon: 'housekeeping', group: 'life', path: 'services/housekeeping/housekeeping' },
  { name: '养老服务', key: '便民服务:养老服务', icon: 'elderly-care', group: 'life', path: 'services/elderly-care/elderly-care' },
  { name: '儿童帮扶', key: '便民服务:儿童帮扶', icon: 'children-vaccine', group: 'life', path: 'services/children-vaccine/children-vaccine' },
  { name: '社会治理', key: '功能模块:社会治理', icon: 'legal', group: 'core', desc: '民生诉求', targetType: 'mini' },
  { name: '惠民服务', key: '功能模块:惠民服务', icon: 'housekeeping', group: 'core', desc: '飞鸟e家', targetType: 'mini' },
  { name: '数字劳务', key: '功能模块:数字劳务', icon: 'recruitment', group: 'core', desc: '安定零工宝', targetType: 'mini' },
  { name: '智慧政务', key: '功能模块:智慧政务', icon: 'daily-affairs', group: 'core', desc: '政策与部门通讯录', path: 'services/smart-government/smart-government' },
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
  { name: '反诈宣传', key: '政务服务:反诈宣传', icon: 'anti-fraud', group: 'extra', path: 'services/anti-fraud/anti-fraud' },
  { name: '招聘服务', key: '民生服务:招聘服务', icon: 'recruitment', group: 'extra', appId: 'wxebef735baa48c8fb' },
  { name: '学区划分', key: '文化教育:学区划分', icon: 'school-district', group: 'extra' },
  { name: '三馆预约', key: '文化教育:三馆预约', icon: 'venue-booking', group: 'extra', path: 'services/venue-booking/venue-booking' },
  { name: '招聘公告', id: 'recruitment-notice', icon: 'recruitment', group: 'extra', desc: '凤城人力资源报名入口', path: 'http://www.adsdic.com/', targetType: 'web' },
  { name: '政策速递', key: '政务服务:智慧政策', icon: 'news-active', group: 'policy', desc: '惠民政策与惠企政策', path: 'services/smart-policy/smart-policy' },
  { name: '政府通讯录', key: '政务服务:政府通讯录', icon: 'daily-affairs', group: 'policy', path: 'services/directory/directory' },
  { name: '动态资讯', id: 'local-news', icon: 'news-active', group: 'news', path: 'news/news' },
  { name: '乡镇风采', key: '文化教育:乡镇风采', icon: 'township', group: 'news', path: 'services/town-culture/town-culture' }
]

const aliases = { 实时公交: '公交查询', 客运停车: '客运中心', 智慧政策: '政策速递' }
const legacyKeys = {
  '便民服务:家政服务': '民生服务:家政服务',
  '便民服务:养老服务': '民生服务:养老服务',
  '便民服务:儿童帮扶': '民生服务:儿童帮扶',
  '便民服务:法律咨询': '政务服务:法律咨询'
}
const appIdPattern = /^wx[0-9a-f]{16}$/i
function isMiniProgram(button) {
  return button && (!button.targetType || button.targetType === 'mini') &&
    (appIdPattern.test(button.appId) || miniProgramLinks.isShortLink(button.path))
}

function getBuiltinEntry(service, override) {
  const fixed = service.group === 'core' || service.required
  if (override?.deleted && !fixed) return null
  const targetType = service.targetType || (service.appId ? 'mini' : 'internal')
  const fallback = { name: service.name, targetType, appId: service.appId || '', path: targetType === 'internal' && service.path ? 'pages/' + service.path : service.path || '' }
  const saved = override && !override.deleted ? override : null
  const useSavedTarget = saved && (!fixed || (targetType === 'mini' && isMiniProgram(saved)))
  const legacyName = service.key?.split(':')[1]
  return {
    id: service.key || service.id,
    name: fixed || aliases[legacyName] ? service.name : saved?.name || service.name,
    sourceName: legacyName || '',
    desc: service.desc || '',
    icon: saved ? saved.imageUrl : '/images/' + service.icon + '.png',
    button: useSavedTarget ? saved : fallback,
    useLinkPath: !useSavedTarget && Boolean(service.appId)
  }
}

function customGroup(section, name) {
  // 分类名称和旧记录同时兼容。固定模块由各自的内置标识管理。
  if (['生活信息', '首页便民服务', '便民服务'].includes(section) || ['家政服务', '养老服务', '儿童帮扶'].includes(name)) return 'life'
  if (section === '今日安定' || name === '乡镇风采') return 'news'
  if (section === '政策速递' || section === '智慧政策' || ['政策速递', '政府通讯录'].includes(name)) return 'policy'
  if (['快捷服务', '首页快捷服务', '便民导航'].includes(section) || services.some(service => service.group === 'quick' && service.name === name)) return 'quick'
  return 'extra'
}

function buildHome(builtinButtons = {}, customButtons = {}) {
  const groups = { life: [], core: [], quick: [], extra: [], policy: [], news: [] }
  const ads = []
  services.forEach(service => {
    const override = builtinButtons[service.key]
    const legacyKey = legacyKeys[service.key]
    const entry = override?.deleted && legacyKey
      ? getBuiltinEntry({ ...service, key: legacyKey }, builtinButtons[legacyKey])
      : getBuiltinEntry(service, override)
    if (entry) groups[service.group].push(entry)
  })
  const defaultAd = builtinButtons['首页广告位:垠上鲜']
  if (isMiniProgram(defaultAd)) ads.push(defaultAd)

  Object.keys(customButtons).forEach(section => {
    customButtons[section].forEach(button => {
      if (section === '首页广告位' && isMiniProgram(button)) {
        ads.push(button)
        return
      }
      const name = aliases[button.name] || button.name
      const entry = { id: 'custom-' + button.id, name, icon: button.imageUrl, button }
      const group = section === '首页广告位' ? 'extra' : customGroup(section, name)
      const index = group === 'quick' ? groups.quick.findIndex(item => item.name === name) : -1
      if (index < 0) groups[group].push(entry)
      else if (!['甘快办', '菜鸟速递'].includes(name) || isMiniProgram(button)) groups.quick[index] = entry
      else groups.extra.push(entry)
    })
  })
  return { groups, ads }
}

const fallbackBanners = [
  ['crop', '智慧城市服务平台', '/pages/index/index'],
  ['gym', '便民服务大厅', '/pages/index/index'],
  ['lake', '美丽乡村风光', '/pages/services/town-culture/town-culture'],
  ['night', '数字化政务服务', '/pages/index/index'],
  ['square', '绿色生态发展', '/pages/services/town-culture/town-culture'],
  ['temple', '传统文化传承', '/pages/services/town-culture/town-culture']
].map(([id, title, linkUrl]) => ({ id, title, linkUrl, url: imageUrl('/images/banners/' + id + '.jpg') }))

Component({
  data: {
    ...buildHome(),
    contentSections: miniProgramLinks.contentSections(),
    builtinButtons: {},
    customButtons: {},
    otherSectionHidden: false,
    buttonLoadFailed: false,
    refresherTriggered: false,
    searchKeyword: '',
    showSearchResults: false,
    searchResults: [],
    carouselImages: fallbackBanners,
    policyItems: [],
    localNewsItems: [],
    searchTop: 24,
    searchRight: 104,
    searchHeight: 32
  },

  observers: {
    'builtinButtons, customButtons': function (builtin, custom) {
      this.setData(buildHome(builtin, custom))
    }
  },

  lifetimes: {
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
    onShow() { this.refreshButtons() },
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
      const load = async (path, query, field, select) => {
        try {
          const result = await http.get(path, query)
          if (result?.success && this.contentVersion === version) {
            const items = select(result.data)
            if (items) this.setData({ [field]: items })
          }
        } catch (error) {
          console.warn('首页内容加载失败', path, error)
        }
      }
      const articles = data => Array.isArray(data?.content) ? data.content.map(({ id, title }) => ({ id, title })) : null
      await Promise.all([
        load('/home/banners', {}, 'carouselImages', data => Array.isArray(data)
          ? (data.length ? data.map(({ id, title, image, linkUrl, link_url }) => ({ id, title, url: imageUrl(image), linkUrl: linkUrl || link_url })) : fallbackBanners)
          : null),
        load('/news/policies', { size: 2 }, 'policyItems', articles),
        load('/news/published', { size: 2 }, 'localNewsItems', articles)
      ])
    },

    onCarouselTap(event) {
      const banner = this.data.carouselImages[event.currentTarget.dataset.index]
      if (typeof banner?.linkUrl !== 'string') return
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
        return wx.showToast({ title: item.desc + '暂未开放', icon: 'none' })
      }
      if (!button.appId && !button.path) {
        return wx.showToast({ title: '该服务暂未开通', icon: 'none' })
      }
      this.openDestination(useLinkPath ? { ...button, path: miniProgramLinks.pathFor(button.appId) } : button)
    },

    onArticleTap(event) {
      this.openDestination({ targetType: 'internal', path: 'pages/news/detail/detail?id=' + encodeURIComponent(event.currentTarget.dataset.id) })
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
        await Promise.all([this.refreshButtons(), this.loadHomeContent()])
      } finally {
        this.setData({ refresherTriggered: false })
      }
    }
  }
})
