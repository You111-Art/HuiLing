const test = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

const baseURL = 'https://feedback.example/api'
const imagePath = (n) => `/images/feedback/2026-11/${String(n).padStart(32, '0')}.png`
const tick = () => new Promise(resolve => setImmediate(resolve))

function page(images = []) {
  let definition
  let chooseOptions
  const uploads = [], posts = [], modals = [], previews = [], storage = new Map()
  storage.set('token', 'user-token')
  const wx = {
    getStorageSync: key => storage.get(key),
    setStorageSync: (key, value) => storage.set(key, value),
    getSystemInfoSync: () => ({ version: '8.0', platform: 'devtools', system: 'Windows 11', model: 'PC' }),
    uploadFile: options => uploads.push(options),
    request: options => posts.push(options),
    chooseImage: options => { chooseOptions = options },
    previewImage: options => previews.push(options),
    showToast() {}, showModal: options => modals.push(options), navigateBack() {},
    showLoading() {}, hideLoading() {}
  }
  const silentConsole = { log() {}, error() {} }
  const requestContext = {
    module: { exports: {} }, wx, console: silentConsole,
    require: name => name === './service-login' ? { currentPage: () => undefined } :
      { baseURL, timeout: 10000, debug: false, errorCodes: {} }
  }
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '../utils/request.js'), 'utf8'), requestContext)
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '../pages/profile/feedback/feedback.js'), 'utf8'), {
    Page: value => { definition = value }, require: () => requestContext.module.exports,
    wx, console: silentConsole, setTimeout, Date
  })
  const instance = {
    ...definition, data: { ...definition.data, content: '截图反馈', images: [...images] },
    setData(values) { Object.assign(this.data, values) }
  }
  instance.onLoad()
  const succeedUpload = (index, n = index + 1) => uploads[index].success({
    statusCode: 200, data: JSON.stringify({ success: true, data: { relativePath: imagePath(n) } })
  })
  const succeedPost = () => posts.at(-1).success({ statusCode: 200, data: { success: true, data: { id: 7 } } })
  return { instance, uploads, posts, modals, previews, storage, succeedUpload, succeedPost,
    get chooseOptions() { return chooseOptions } }
}

test('所有截图上传完成后才提交，携带登录令牌，提交和本地记录只保存可访问地址', async () => {
  const p = page(['wxfile://one', 'http://tmp/two', 'wxfile://three'])
  p.instance.previewImage({ currentTarget: { dataset: { url: 'wxfile://one' } } })
  assert.equal(p.previews[0].current, 'wxfile://one')
  const pending = p.instance.submitFeedback()
  for (let i = 0; i < 3; i++) {
    assert.equal(p.posts.length, 0)
    assert.equal(p.uploads[i].url, baseURL + '/feedback/images')
    assert.equal(p.uploads[i].header.Authorization, 'Bearer user-token')
    assert.equal(p.uploads[i].name, 'file')
    assert.equal(p.uploads[i].header['Content-Type'], undefined)
    p.succeedUpload(i)
    await tick()
  }
  assert.deepEqual(Array.from(p.posts[0].data.images), [1, 2, 3].map(n => baseURL + imagePath(n)))
  p.succeedPost()
  await pending
  assert.deepEqual(Array.from(p.storage.get('user_feedbacks')[0].images), [1, 2, 3].map(n => baseURL + imagePath(n)))
  assert.equal(p.storage.get('user_feedbacks')[0].backendSynced, true)
})

test('部分上传失败不提交或伪报成功，保留内容，重试复用已上传截图', async () => {
  const p = page(['wxfile://one', 'wxfile://two'])
  const first = p.instance.submitFeedback()
  p.succeedUpload(0)
  await tick()
  p.uploads[1].fail({ errMsg: 'uploadFile:fail timeout' })
  await first
  assert.equal(p.posts.length, 0)
  assert.equal(p.storage.has('user_feedbacks'), false)
  assert.equal(p.instance.data.content, '截图反馈')
  assert.equal(p.instance.data.canSubmit, true)
  assert.equal(p.instance.data.uploadingImages, false)
  assert.equal(p.modals[0].title, '截图上传失败')
  const retry = p.instance.submitFeedback()
  assert.equal(p.uploads.length, 3)
  assert.equal(p.uploads[2].filePath, 'wxfile://two')
  p.succeedUpload(2, 2)
  await tick()
  p.succeedPost()
  await retry
})

for (const response of [
  { statusCode: 401, data: '{}' },
  { statusCode: 200, data: 'invalid json' },
  { statusCode: 200, data: JSON.stringify({ success: false, error: '存储失败' }) },
  { statusCode: 200, data: JSON.stringify({ success: true, data: {} }) },
  { statusCode: 200, data: JSON.stringify({ success: true, data: { relativePath: 'http://tmp/test.png' } }) }
]) {
  test(`上传异常不能进入反馈提交：${JSON.stringify(response)}`, async () => {
    const p = page(['wxfile://one'])
    const pending = p.instance.submitFeedback()
    p.uploads[0].success(response)
    await pending
    assert.equal(p.posts.length, 0)
    assert.equal(p.instance.data.submitting, false)
    assert.equal(p.instance.data.canSubmit, true)
  })
}

test('上传中重复点击、选图、删除均不会改变待提交截图', async () => {
  const p = page(['wxfile://one'])
  const pending = p.instance.submitFeedback()
  await p.instance.submitFeedback()
  p.instance.chooseImage()
  p.instance.deleteImage({ currentTarget: { dataset: { index: 0 } } })
  assert.equal(p.chooseOptions, undefined)
  assert.equal(p.uploads.length, 1)
  assert.equal(p.instance.data.images.length, 1)
  p.succeedUpload(0)
  await tick()
  p.succeedPost()
  await pending
})

test('上传接口未部署时提示更新后端，服务器返回的错误原因会保留', async () => {
  for (const [statusCode, data, expected] of [
    [405, '<html>Method Not Allowed</html>', '请更新并重启后端服务'],
    [500, JSON.stringify({ error: '截图存储服务不可用' }), '截图存储服务不可用']
  ]) {
    const p = page(['wxfile://one'])
    const pending = p.instance.submitFeedback()
    p.uploads[0].success({ statusCode, data })
    await pending
    assert.ok(p.modals[0].content.includes(expected))
    assert.equal(p.posts.length, 0)
  }
})

test('提交失败后重试不重复上传，提交前删除的截图不会提交', async () => {
  const p = page(['wxfile://one', 'wxfile://two'])
  p.instance.deleteImage({ currentTarget: { dataset: { index: 1 } } })
  const first = p.instance.submitFeedback()
  p.succeedUpload(0)
  await tick()
  p.posts[0].success({ statusCode: 500, data: {} })
  await first
  const retry = p.instance.submitFeedback()
  await tick()
  assert.equal(p.uploads.length, 1)
  assert.deepEqual(Array.from(p.posts[1].data.images), [baseURL + imagePath(1)])
  p.succeedPost()
  await retry
})

test('无截图反馈正常提交且不调用上传', async () => {
  const p = page()
  const pending = p.instance.submitFeedback()
  await tick()
  assert.equal(p.uploads.length, 0)
  assert.equal(p.posts[0].data.images, null)
  p.succeedPost()
  await pending
})

test('选图期间不能提交，超大图片不会加入，最多保留三张', async () => {
  const p = page(['wxfile://one', 'wxfile://two'])
  p.instance.chooseImage()
  assert.equal(p.chooseOptions.count, 1)
  await p.instance.submitFeedback()
  assert.equal(p.posts.length, 0)
  p.chooseOptions.success({
    tempFilePaths: ['wxfile://big', 'wxfile://three', 'wxfile://four'],
    tempFiles: [{ path: 'wxfile://big', size: 6 * 1024 * 1024 }]
  })
  p.chooseOptions.complete()
  assert.deepEqual(Array.from(p.instance.data.images), ['wxfile://one', 'wxfile://two', 'wxfile://three'])
  assert.equal(p.instance.data.canSubmit, true)
})
