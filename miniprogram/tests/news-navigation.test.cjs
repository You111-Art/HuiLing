const test = require('node:test')
const assert = require('node:assert/strict')

test('资讯页只显示新闻资讯手动配置的分类，设置请求失败时保留上次结果', async t => {
  const toasts = []
  const routes = []
  const responses = new Map()
  const ok = data => ({ statusCode: 200, data: { success: true, data } })
  global.wx = {
    getAccountInfoSync: () => ({ miniProgram: { envVersion: 'release' } }),
    getStorageSync() {},
    showToast: ({ title }) => toasts.push(title),
    request({ url, success }) {
      const route = new URL(url).pathname
      if (route === '/api/news') assert.equal(new URL(url).searchParams.get('pinnedFirst'), 'true')
      routes.push(route)
      success(responses.get(route))
    }
  }
  let definition
  global.getCurrentPages = () => []
  global.Component = component => { definition = component }
  t.after(() => { delete global.wx; delete global.Component; delete global.getCurrentPages })
  require('../pages/news/news')
  const page = {
    ...definition.methods,
    data: { ...definition.data },
    setData(patch) { Object.assign(this.data, patch) }
  }

  for (const statusCode of [500, 404]) {
    responses.set('/api/news/page-settings', { statusCode })
    await page.onShow()
    assert.deepEqual(page.data.categories.map(item => item.label), ['全部'])
  }
  assert.ok(!routes.includes('/api/news/categories'))
  assert.deepEqual(toasts, [])

  const categories = [{ source: '社区', label: '社区动态' }]
  responses.set('/api/news/page-settings', ok({ automatic: true, categories }))
  await page.onShow()
  assert.deepEqual(page.data.categories.map(item => item.label), ['全部'])
  responses.set('/api/news/page-settings', ok({ automatic: false, categories, bannerImage: '/images/news/header.webp' }))
  await page.onShow()
  assert.equal(page.data.bannerImage, 'https://zhad.fbtohome.cn/api/images/news/header.webp')
  assert.deepEqual(page.data.categories.map(item => item.label), ['全部', '社区动态'])
  responses.set('/api/news/page-settings', { statusCode: 500 })
  await page.onShow()
  assert.deepEqual(page.data.categories.map(item => item.label), ['全部', '社区动态'])
  responses.set('/api/news/page-settings', ok({ categories: [], bannerImage: '' }))
  await page.onShow()
  assert.equal(page.data.bannerImage, '/images/home/news-banner.jpg')

  responses.set('/api/news', ok({ content: [
    { id: 1, image: '/images/news-covers/article.jpg' }, { id: 2 }
  ] }))
  await page.loadNews(true)
  assert.deepEqual(page.data.newsList.map(item => item.image), [
    'https://zhad.fbtohome.cn/api/images/news-covers/article.jpg', ''
  ])

  responses.set('/api/news', { statusCode: 500 })
  await page.loadNews(true)
  assert.deepEqual(toasts, ['服务器内部错误'])
})
