const { test } = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

const imageBase = 'http://192.168.1.3:8094/api'
const placeholder = '/images/image-placeholder.png'
function harness() {
  const downloads = []
  const context = {
    module: { exports: {} },
    require: () => ({ baseURL: 'http://localhost:8094/api', imageBaseURL: imageBase, timeout: 10000 }),
    wx: { downloadFile: options => downloads.push(options) },
    console: { warn() {} }
  }
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '../utils/image.js'), 'utf8'), context)
  const page = { data: { carouselImages: [{ url: imageBase + '/images/a.jpg' }], customButtons: {
    '首页广告位': [{ imageUrl: imageBase + '/images/ad.webp' }]
  } }, setData(changes) {
    for (const [path, value] of Object.entries(changes)) {
      const keys = path.replace(/\[(\d+)\]/g, '.$1').split('.')
      const last = keys.pop()
      const parent = keys.reduce((obj, key) => obj[key], this.data)
      parent[last] = value
    }
  } }
  return { ...context.module.exports, downloads, page }
}
function carouselEvent(src) {
  return { currentTarget: { dataset: { list: 'carouselImages', index: 0, src } }, detail: { errMsg: 'load failed' } }
}
function adEvent(src) {
  return { currentTarget: { dataset: { path: 'customButtons.首页广告位[0].imageUrl', src } }, detail: {} }
}

test('所有后端图片路径使用手机可访问的地址，不重复拼接 api/images', () => {
  const { imageUrl } = harness()
  for (const input of ['a.jpg', '/images/a.jpg', 'images/a.jpg', '/api/images/a.jpg', 'api/images/a.jpg']) {
    assert.equal(imageUrl(input), imageBase + '/images/a.jpg')
  }
  for (const host of ['http://localhost:8094', 'http://127.0.0.1:8086', 'http://192.168.0.7:8094', 'https://zhad.fbtohome.cn']) {
    assert.equal(imageUrl(host + '/api/images/a.jpg?v=2'), imageBase + '/images/a.jpg?v=2')
  }
})

test('内置图标、外部图片及手机临时图片保持正确来源', () => {
  const { imageUrl } = harness()
  assert.equal(imageUrl('/service-icons/passenger-transport.png'), '/images/passenger-transport.png')
  for (const input of ['https://cdn.example.com/images/a.jpg', 'wxfile://tmp/a.jpg', 'http://tmp/a.jpg', 'data:image/png;base64,abc']) {
    assert.equal(imageUrl(input), input)
  }
  assert.equal(imageUrl(null), placeholder)
  assert.equal(imageUrl({}), placeholder)
})

test('轮播图加载失败后下载为临时文件；相同图片的并发失败只下载一次', async () => {
  const { onImageError, page, downloads } = harness()
  const first = onImageError.call(page, carouselEvent())
  const second = onImageError.call(page, carouselEvent())
  assert.equal(downloads.length, 1)
  assert.equal(downloads[0].url, imageBase + '/images/a.jpg')
  downloads[0].success({ statusCode: 200, tempFilePath: 'wxfile://tmp/a.jpg' })
  await Promise.all([first, second])
  assert.equal(page.data.carouselImages[0].url, 'wxfile://tmp/a.jpg')
})

test('广告图片支持下载重试并复用当前会话缓存', async () => {
  const { onImageError, page, downloads } = harness()
  let task = onImageError.call(page, adEvent())
  downloads[0].success({ statusCode: 200, tempFilePath: 'wxfile://tmp/ad.webp' })
  await task
  assert.equal(page.data.customButtons['首页广告位'][0].imageUrl, 'wxfile://tmp/ad.webp')
  page.data.customButtons['首页广告位'][0].imageUrl = imageBase + '/images/ad.webp'
  await onImageError.call(page, adEvent())
  assert.equal(downloads.length, 1)
  assert.equal(page.data.customButtons['首页广告位'][0].imageUrl, 'wxfile://tmp/ad.webp')
})

test('下载失败后显示占位图且不循环重试，下拉刷新后允许再次下载', async () => {
  const { onImageError, page, downloads } = harness()
  let task = onImageError.call(page, carouselEvent())
  downloads[0].fail({ errMsg: 'downloadFile:fail timeout' })
  await task
  assert.equal(page.data.carouselImages[0].url, placeholder)
  await onImageError.call(page, carouselEvent())
  assert.equal(downloads.length, 1)
  page.data.carouselImages[0].url = imageBase + '/images/a.jpg'
  task = onImageError.call(page, carouselEvent())
  assert.equal(downloads.length, 2)
  downloads[1].success({ statusCode: 200, tempFilePath: 'wxfile://tmp/retry.jpg' })
  await task
  assert.equal(page.data.carouselImages[0].url, 'wxfile://tmp/retry.jpg')
})

test('HTTP 404 或缺少文件路径不能当成下载成功', async () => {
  for (const response of [{ statusCode: 404, tempFilePath: 'wxfile://tmp/error.html' }, { statusCode: 200 }]) {
    const { onImageError, page, downloads } = harness()
    const task = onImageError.call(page, carouselEvent())
    downloads[0].success(response)
    await task
    assert.equal(page.data.carouselImages[0].url, placeholder)
  }
})

test('首页图片下载失败使用对应的随包原图，备用图异常可终止重试', async () => {
  for (const [eventFor, fallback, read] of [
    [carouselEvent, '/images/home/city.jpg', page => page.data.carouselImages[0].url],
    [adEvent, '/images/home/yinshangxian-banner.jpg', page => page.data.customButtons['首页广告位'][0].imageUrl]
  ]) {
    const { onImageError, page, downloads } = harness()
    const event = eventFor()
    event.currentTarget.dataset.fallback = fallback
    const task = onImageError.call(page, event)
    downloads[0].fail({ errMsg: 'timeout' })
    await task
    assert.equal(read(page), fallback)
    assert.ok(fs.existsSync(path.join(__dirname, '..', fallback)))
    await onImageError.call(page, event)
    assert.equal(read(page), placeholder)
    assert.equal(downloads.length, 1)
  }
})

test('刷新后的新图片不会被旧下载或旧失败事件覆盖', async () => {
  const { onImageError, page, downloads } = harness()
  const old = page.data.carouselImages[0].url
  const task = onImageError.call(page, carouselEvent(old))
  page.data.carouselImages[0].url = imageBase + '/images/new.jpg'
  downloads[0].success({ statusCode: 200, tempFilePath: 'wxfile://tmp/old.jpg' })
  await task
  await onImageError.call(page, carouselEvent(old))
  assert.equal(page.data.carouselImages[0].url, imageBase + '/images/new.jpg')
  assert.equal(downloads.length, 1)
})

test('临时文件解码失败时清除缓存，不无限重试', async () => {
  const { onImageError, page, downloads } = harness()
  let task = onImageError.call(page, carouselEvent())
  downloads[0].success({ statusCode: 200, tempFilePath: 'http://tmp/a.jpg' })
  await task
  await onImageError.call(page, carouselEvent())
  assert.equal(downloads.length, 1)
  assert.equal(page.data.carouselImages[0].url, placeholder)
  page.data.carouselImages[0].url = imageBase + '/images/a.jpg'
  task = onImageError.call(page, carouselEvent())
  assert.equal(downloads.length, 2)
  downloads[1].success({ statusCode: 200, tempFilePath: 'wxfile://tmp/new.jpg' })
  await task
})
