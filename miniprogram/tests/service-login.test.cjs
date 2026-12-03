const { test } = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

function flow(service) {
  const pages = [], requests = []
  const storage = new Map()
  const app = { globalData: {} }
  const wx = {
    getStorageSync: key => storage.get(key),
    removeStorageSync: key => storage.delete(key),
    request: options => requests.push(options),
    showToast() {}
  }
  const modules = {}
  function load(file) {
    let definition
    const context = {
      wx, Page(value) { definition = value }, module: { exports: {} },
      require: name => modules[name] || {}, getApp: () => app, getCurrentPages: () => pages
    }
    vm.runInNewContext(fs.readFileSync(path.join(__dirname, '..', file), 'utf8'), context)
    return definition || context.module.exports
  }
  modules['./config.js'] = { baseURL: '', errorCodes: {} }
  modules['./consultation-time'] = load('pages/services/investment/consultation-time.js')
  modules['./service-login'] = load('utils/service-login.js')
  modules['../../../utils/request'] = load('utils/request.js')
  modules['../../../utils/service-login'] = modules['./service-login']
  const source = load('pages/services/' + service + '.js')
  source.setData = state => Object.assign(source.data, state)
  pages.push(source)
  return { source, pages, requests, storage }
}

test('产业发展从原标签打开登录，取消保留筛选，登录成功继续申请作业', () => {
  const { source, pages, requests, storage } = flow('industry/industry')
  source.setData({ tab: 2, keyword: '收割机' })
  source.toggleForm()
  assert.equal(source.data.showLogin, true)
  source.hideLoginModal()
  assert.equal(source.data.showLogin, false)
  assert.equal(source.data.writing, false)
  source.toggleForm()
  storage.set('token', 'valid')
  source.onLoginSuccess()
  assert.equal(source.data.showLogin, false)
  assert.equal(pages.length, 1)
  assert.equal(pages[0], source)
  assert.equal(source.data.writing, true)
  assert.equal(source.data.keyword, '收割机')
  assert.equal(source.data.tab, 2)
  assert.equal(requests.length, 0)
})

test('招商服务进入在线咨询先登录，返回后读取记录，授权过期保留待提交的草稿', async () => {
  const { source, pages, requests, storage } = flow('investment/investment')
  const tap = { currentTarget: { dataset: { category: '在线咨询' } } }
  source.select(tap)
  assert.equal(requests.length, 0)
  assert.equal(source.data.category, '招商政策')
  storage.set('token', 'valid')
  source.onLoginSuccess()
  assert.equal(pages[0], source)
  assert.equal(source.data.category, '在线咨询')
  assert.equal(requests[0].url, '/investment/consultations')
  requests.shift().success({ statusCode: 200, data: { success: true, data: [] } })
  source.setData({ content: '请问如何办理？' })
  const pending = source.submit()
  requests.shift().success({ statusCode: 401, data: {} })
  await pending
  assert.equal(storage.has('token'), false)
  assert.equal(source.data.showLogin, true)
  source.hideLoginModal()
  assert.equal(pages.length, 1)
  assert.equal(source.data.content, '请问如何办理？')
  assert.equal(requests.length, 0)
})

test('取消咨询详情登录后可原地重试，登录后读取同一记录', async () => {
  const { source, pages, requests, storage } = flow('investment/consultation-detail')
  source.onLoad({ id: '9' })
  source.onShow()
  source.hideLoginModal()
  assert.equal(pages.length, 1)
  assert.equal(source.data.needsLogin, true)
  await source.load()
  assert.equal(source.data.showLogin, true)
  storage.set('token', 'valid')
  const pending = source.onLoginSuccess()
  requests.shift().success({ statusCode: 200, data: { success: true, data: [{ id: 9, content: '咨询详情' }] } })
  await pending
  assert.equal(source.data.record.id, 9)
  assert.equal(source.data.needsLogin, false)
})
