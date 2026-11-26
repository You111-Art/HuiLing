const { test } = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

const source = file => fs.readFileSync(path.join(__dirname, '..', file), 'utf8')
const quiet = { log() {}, warn() {}, error() {} }
function config(version, platform, legacy = false) {
  const context = { module: { exports: {} }, console: quiet, wx: {
    getAccountInfoSync: () => ({ miniProgram: { envVersion: version } }),
    getSystemInfoSync: () => ({ platform }),
    ...(legacy ? {} : { getDeviceInfo: () => ({ platform }) })
  } }
  vm.runInNewContext(source('utils/config.js'), context)
  return context.module.exports
}

test('开发者工具与手机开发版连接本机；体验版和正式版始终连接线上', () => {
  assert.equal(config('develop', 'devtools').baseURL, 'http://localhost:8094/api')
  assert.equal(config('develop', 'devtools').imageBaseURL, 'http://localhost:8094/api')
  for (const platform of ['android', 'ios']) {
    assert.equal(config('develop', platform).baseURL, 'http://192.168.1.3:8094/api')
    assert.equal(config('develop', platform).imageBaseURL, 'http://192.168.1.3:8094/api')
    assert.equal(config('develop', platform, true).baseURL, 'http://192.168.1.3:8094/api')
  }
  for (const version of ['trial', 'release', undefined]) {
    for (const platform of ['devtools', 'android', 'ios']) {
      assert.equal(config(version, platform).baseURL, 'https://zhad.fbtohome.cn/api')
      assert.equal(config(version, platform).imageBaseURL, 'https://zhad.fbtohome.cn/api')
      assert.equal(config(version, platform).debug, false)
    }
  }
})

function buttons() {
  const requests = [], navigations = [], toasts = []
  const config = { baseURL: 'http://localhost:8094/api', imageBaseURL: 'http://192.168.1.3:8094/api' }
  const images = { module: { exports: {} }, require: () => config }
  vm.runInNewContext(source('utils/image.js'), images)
  const context = { module: { exports: {} }, console: quiet,
    require: name => name === './config' ? config : name === './image' ? images.module.exports : () => {},
    wx: {
      request: options => requests.push(options),
      getEnterOptionsSync: () => ({}),
      navigateToMiniProgram: options => navigations.push(options),
      navigateTo: options => navigations.push(options),
      switchTab: options => navigations.push(options),
      showToast: options => toasts.push(options.title)
    }
  }
  vm.runInNewContext(source('utils/mini-program-links.js'), context)
  return { api: context.module.exports, images: images.module.exports, requests, navigations, toasts }
}

function home({ api, images, toasts, http = {} }) {
  let definition
  vm.runInNewContext(source('pages/index/index.js'), {
    Component: value => { definition = value },
    require: name => name.includes('mini-program-links') ? api : name.endsWith('/image') ? images : http,
    wx: { showToast: options => toasts.push(options.title) }, console: quiet
  })
  return { ...definition.methods, data: structuredClone(definition.data),
    setData(state, callback) {
      Object.assign(this.data, state)
      for (const [keys, observer] of Object.entries(definition.observers)) {
        const fields = keys.split(', ')
        if (fields.some(key => key in state)) observer.apply(this, fields.map(key => this.data[key]))
      }
      if (callback) callback()
    }
  }
}

test('首页使用随包轮播图启动，后台更换素材后优先展示新图', async () => {
  const fixture = buttons()
  const banners = [
    { id: 1, title: '乡村', image: '/images/banners/crop.jpg' },
    { id: 2, title: '新图', image: 'https://cdn.example.com/images/banners/crop.jpg' }
  ]
  const http = { get: async path => ({ success: true, data: path === '/home/banners' ? banners : {} }) }
  const page = home({ ...fixture, http })
  for (const banner of page.data.carouselImages) {
    assert.ok(fs.existsSync(path.join(__dirname, '..', banner.url)))
  }
  await page.loadHomeContent()
  assert.equal(page.data.carouselImages[0].url, fixture.images.imageUrl(banners[0].image))
  assert.equal(page.data.carouselImages[0].fallbackSrc, '/images/home/crop.jpg')
  assert.equal(page.data.carouselImages[1].url, banners[1].image)
  assert.equal(page.data.carouselImages[1].fallbackSrc, '')
})

test('管理端广告与客运覆盖配置进入首页，点击客运使用已配置的目标小程序', async () => {
  const fixture = buttons()
  const { api, requests, navigations } = fixture
  const page = home(fixture)
  const promise = api.loadButtons(page)
  requests[0].success({ statusCode: 200, data: { success: true, data: [
    { id: 20, section: '首页广告位', name: '垠上鲜', image: '/images/buttons/banner.webp', appId: 'wx05672d98a7059c3a', targetType: 'mini', path: '' },
    { id: 21, builtinKey: '交通出行:客运停车', section: '便民导航', name: '客运中心', image: '/service-icons/passenger-transport.png', appId: 'wx336dcaf6a1ecf632', targetType: 'mini', path: '' }
  ] } })
  assert.equal(await promise, true)
  assert.equal(page.data.ads[0].imageUrl, 'http://192.168.1.3:8094/api/images/buttons/banner.webp')
  const passenger = page.data.groups.quick.find(item => item.name === '客运中心')
  page.onEntryTap({ currentTarget: { dataset: { item: passenger } } })
  assert.equal(navigations[0].appId, 'wx336dcaf6a1ecf632')
  page.onCustomButtonTap({ currentTarget: { dataset: { button: page.data.ads[0] } } })
  assert.equal(navigations[1].appId, 'wx05672d98a7059c3a')
  assert.ok(page.data.groups.policy.some(item => item.name === '政策速递'))
  assert.ok(page.data.groups.policy.some(item => item.name === '政府通讯录'))
  assert.ok(page.data.groups.core.some(item => item.name === '招商服务'))
})

test('接口 404 显示加载失败；重试恢复；过期请求不能覆盖最新结果', async () => {
  const fixture = buttons()
  const { api, requests } = fixture
  const page = home(fixture)
  const first = api.loadButtons(page)
  requests[0].success({ statusCode: 404, data: {} })
  assert.equal(await first, false)
  assert.equal(page.data.buttonLoadFailed, true)
  const stale = api.loadButtons(page)
  const latest = api.loadButtons(page)
  requests[2].success({ statusCode: 200, data: { success: true, data: [] } })
  assert.equal(await latest, true)
  requests[1].fail({ errMsg: 'request:fail timeout' })
  assert.equal(await stale, false)
  assert.equal(page.data.buttonLoadFailed, false)
})

test('首页读取后端区块顺序，兼容缺少顺序的旧响应和无效顺序', async () => {
  const fixture = buttons()
  const { api, requests } = fixture
  const page = home(fixture)
  const defaults = ['modules', 'ads', 'quick', 'life', 'policy', 'news']
  const actualOrder = () => Array.from(page.data.contentSections)
  const load = async config => {
    const pending = api.loadButtons(page)
    requests.at(-1).success({ statusCode: 200, data: { success: true, data: config } })
    assert.equal(await pending, true)
  }

  assert.deepEqual(actualOrder(), defaults)
  const returnedOrder = ['search', 'carousel', 'modules', 'ads', 'quick', 'life', 'news', 'policy']
  await load({ buttons: [], otherSectionHidden: false, sectionOrder: returnedOrder })
  assert.deepEqual(actualOrder(), returnedOrder.slice(2))
  await load({ buttons: [], otherSectionHidden: false, sectionOrder: ['search', 'carousel', 'ads'] })
  assert.deepEqual(actualOrder(), defaults)
  await load({ buttons: [], otherSectionHidden: false })
  assert.deepEqual(actualOrder(), defaults)
  await load([])
  assert.deepEqual(actualOrder(), defaults)
})

test('快捷服务与便民导航分成两个区块，广告位排在便民导航之前', () => {
  const wxml = source('pages/index/index.wxml')
  const position = key => wxml.indexOf("sectionKey === '" + key + "'")
  assert.ok(position('modules') >= 0 && position('ads') >= 0 && position('quick') >= 0)
  assert.ok(position('modules') < position('ads'))
  assert.ok(position('ads') < position('quick'))
  assert.ok(position('quick') < position('life'))

  const modulesBlock = wxml.slice(position('modules'), position('ads'))
  assert.doesNotMatch(modulesBlock, /便民导航/)
  assert.match(modulesBlock, /panel-title">快捷服务/)
  assert.match(modulesBlock, /groups\.core/)

  const quickBlock = wxml.slice(position('quick'), position('life'))
  assert.match(quickBlock, /panel-title">便民导航/)
  assert.match(quickBlock, /groups\.quick/)
  assert.match(quickBlock, /groups\.extra/)
})

test('原有其他功能开关仅控制便民导航区块内的其他服务，重试后保留原入口', async () => {
  const fixture = buttons()
  const { api, requests } = fixture
  const page = home(fixture)

  const buttonsConfig = [
    { id: 22, section: '其他功能', name: '自定义服务', image: '/images/buttons/extra.webp', targetType: 'internal', path: 'pages/index/index' }
  ]
  const load = async hidden => {
    const promise = api.loadButtons(page)
    const request = requests.at(-1)
    assert.equal(new URL(request.url).searchParams.get('includeVisibility'), 'true')
    request.success({ statusCode: 200, data: { success: true, data: { buttons: buttonsConfig, otherSectionHidden: hidden } } })
    assert.equal(await promise, true)
  }

  await load(true)
  assert.equal(page.data.otherSectionHidden, true)
  assert.ok(page.data.groups.quick.some(item => item.name === '甘快办'))
  assert.match(source('pages/index/index.wxml'), /wx:if="{{!otherSectionHidden && groups.extra.length}}"/)

  const failure = api.loadButtons(page)
  requests.at(-1).fail({ errMsg: 'request:fail timeout' })
  assert.equal(await failure, false)
  assert.equal(page.data.otherSectionHidden, true)

  await load(false)
  assert.equal(page.data.otherSectionHidden, false)
  assert.ok(page.data.groups.extra.some(item => item.name === '自定义服务'))
  assert.ok(page.data.groups.extra.some(item => item.name === '法律咨询'))
})

test('内置入口按配置显示，核心模块和便民导航支持删除与新增', async () => {
  const fixture = buttons()
  const { api, requests, navigations, toasts } = fixture
  const page = home(fixture)
  const core = () => page.data.groups.core
  const tap = item => page.onEntryTap({ currentTarget: { dataset: { item } } })
  assert.deepEqual(Array.from(core(), item => item.name), ['社会治理', '惠民服务', '数字劳务', '智慧政务', '产业发展', '招商服务'])
  assert.deepEqual(Array.from(page.data.groups.quick.slice(0, 2), item => item.name), ['甘快办', '菜鸟速递'])
  for (const entry of core().slice(0, 3)) tap(entry)
  assert.deepEqual(toasts, ['民生诉求暂未开放', '飞鸟e家暂未开放', '安定零工宝暂未开放'])
  assert.equal(navigations.length, 0)
  const pending = api.loadButtons(page)
  requests[0].success({ statusCode: 200, data: { success: true, data: { otherSectionHidden: false, buttons: [
    { id: 9, builtinKey: '功能模块:社会治理', section: '功能模块', name: '社会治理', image: '/service-icons/legal.png', appId: 'wx1234567890abcdef', targetType: 'mini', path: 'pages/report/index?id=1' },
    { id: 10, builtinKey: '民生服务:产业发展', section: '产业发展', name: '产业发展', image: '/service-icons/township.png', appId: 'wx1234567890abcdef', targetType: 'mini', path: '' },
    { builtinKey: '民生服务:菜鸟速递', deleted: 1 },
    { builtinKey: '政务服务:甘快办', deleted: 1 },
    { builtinKey: '功能模块:惠民服务', deleted: 1 },
    { id: 42, section: '功能模块', name: '社区报名', description: '社区活动预约', image: '/service-icons/legal.png', appId: '', targetType: 'internal', path: 'pages/index/index' },
    { id: 11, section: '首页广告位', name: '原有网页入口', image: '/images/buttons/web.webp', appId: '', targetType: 'web', path: 'https://example.com' }
  ] } } })
  assert.equal(await pending, true)
  page.onSearchInput({ detail: { value: '民生诉求' } })
  assert.equal(page.data.searchResults[0].name, '社会治理')
  tap(page.data.searchResults[0])
  assert.equal(navigations[0].appId, 'wx1234567890abcdef')
  assert.equal(navigations[0].path, 'pages/report/index?id=1')
  const pages = JSON.parse(source('app.json')).pages
  for (const [index, name] of ['smart-government', 'industry', 'investment'].entries()) {
    tap(core()[index + 2])
    assert.equal(navigations[index + 1].url, '/pages/services/' + name + '/' + name)
    assert.ok(pages.includes(navigations[index + 1].url.slice(1)))
  }
  assert.deepEqual(Array.from(core(), item => item.name), ['社会治理', '数字劳务', '智慧政务', '产业发展', '招商服务', '社区报名'])
  assert.ok(!page.data.groups.quick.some(item => ['甘快办', '菜鸟速递'].includes(item.name)))
  page.onSearchInput({ currentTarget: {}, detail: { value: '社区活动预约' } })
  tap(page.data.searchResults[0])
  assert.equal(navigations.at(-1).url, '/pages/index/index')
  assert.ok(page.data.groups.extra.some(item => item.name === '原有网页入口'))
  assert.equal(page.data.ads.length, 0)
})

test('本小程序路径兼容带斜杠的配置，并正确跳转 tabBar', () => {
  const { api, navigations } = buttons()
  api.openButton({ currentTarget: { dataset: { button: { targetType: 'internal', appId: '', path: '/pages/index/index' } } } })
  assert.equal(navigations[0].url, '/pages/index/index')
})

test('其他小程序的完整链接按 shortLink 打开，配置里的 AppID 不会覆盖目标页面', async () => {
  const fixture = buttons()
  const { api, requests, navigations } = fixture
  const page = home(fixture)
  const pending = api.loadButtons(page)
  requests[0].success({ statusCode: 200, data: { success: true, data: { otherSectionHidden: false, buttons: [
    { id: 31, builtinKey: '交通出行:找充电桩', section: '快捷服务', name: '找充电桩', image: '/service-icons/navigation.png', appId: '', targetType: 'mini', path: '#小程序://腾讯地图/找充电桩/b6FqXv830qJDpsr' }
  ] } } })
  assert.equal(await pending, true)
  const entry = page.data.groups.quick.find(item => item.name === '找充电桩')
  page.onEntryTap({ currentTarget: { dataset: { item: entry } } })
  assert.equal(navigations.length, 1)
  assert.equal(navigations[0].shortLink, '#小程序://腾讯地图/找充电桩/b6FqXv830qJDpsr')
  assert.equal(navigations[0].appId, undefined)
  assert.equal(navigations[0].path, undefined)
})

test('只填了链接短码时提示配置不完整，不再静默打开目标小程序首页', () => {
  const { api, navigations, toasts } = buttons()
  api.openButton({ currentTarget: { dataset: { button: { targetType: 'mini', appId: 'wx7643d5f831302ab0', path: 'b6FqXv830qJDpsr' } } } })
  assert.equal(navigations.length, 0)
  assert.deepEqual(toasts, ['跳转链接配置不完整，请联系管理员'])
})

function page(file, http) {
  let definition
  vm.runInNewContext(source(file), {
    Page: value => { definition = value }, require: () => http,
    wx: { stopPullDownRefresh() {} }, console: quiet
  })
  return { ...definition, data: structuredClone(definition.data), setData(state) { Object.assign(this.data, state) } }
}
const tick = () => new Promise(resolve => setImmediate(resolve))

test('政策公告筛选请求独立分类并统一展示历史速递标签', async () => {
  const policy = page('pages/services/smart-policy/smart-policy.js', {
    get: async (url, params) => {
      assert.equal(url, '/news/policies')
      assert.equal(params.category, '政策公告')
      return { content: [{ id: 1, category: '政策速递' }], last: true }
    }
  })
  policy.onLoad()
  assert.ok(policy.data.categories.some(category => category.name === '政策公告'))
  policy.onCategoryTap({ currentTarget: { dataset: { category: '政策公告' } } })
  await tick()
  assert.equal(policy.data.policies[0].category, '政策公告')
})

test('政策页面重新显示时读取管理端更新后的政策列表', async () => {
  let title = '旧政策'
  const policy = page('pages/services/smart-policy/smart-policy.js', {
    get: async () => ({ content: [{ id: 1, title }], last: true })
  })
  policy.onLoad()
  policy.onShow()
  await tick()
  title = '更新后的政策'
  policy.onShow()
  await tick()
  assert.equal(policy.data.policies.length, 1)
  assert.equal(policy.data.policies[0].title, title)
})

test('帮助中心列表和详情重新显示时读取最新内容，列表保留搜索条件', async () => {
  let content = '旧指引'
  const http = { get: async () => [{ id: 1, title: '办理帮助', content }] }
  const list = page('pages/profile/help-center/help-center.js', http)
  const detail = page('pages/profile/help-center/detail.js', http)
  detail.onLoad({ id: '1' })
  list.data.keyword = '办理'
  list.onShow()
  detail.onShow()
  await tick()
  content = '后台修改后的指引'
  list.onShow()
  detail.onShow()
  await tick()
  assert.equal(list.data.filteredItems[0].content, content)
  assert.equal(list.data.keyword, '办理')
  assert.equal(detail.data.item.content, content)
})

test('帮助中心并发刷新只接受最新结果，异常响应不能伪装成空内容', async () => {
  const pending = []
  const list = page('pages/profile/help-center/help-center.js', { get: () => new Promise(resolve => pending.push(resolve)) })
  const first = list.loadContent()
  const second = list.loadContent()
  pending[1]([{ id: 2, title: '新帮助', content: '新内容' }])
  await second
  pending[0]([{ id: 1, title: '旧帮助', content: '旧内容' }])
  await first
  assert.equal(list.data.items[0].id, 2)
  const invalid = list.loadContent()
  pending[2]({ message: '异常内容' })
  await invalid
  assert.equal(list.data.failed, true)
  assert.equal(list.data.items.length, 0)
})
