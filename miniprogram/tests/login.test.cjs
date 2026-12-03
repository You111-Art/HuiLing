const { test } = require('node:test')
const assert = require('node:assert/strict')
const vm = require('node:vm')
const fs = require('node:fs')
const path = require('node:path')

function component(auth = {}, http = {}, file = 'components/phone-login/phone-login.js') {
  let definition
  const toasts = [], calls = []
  const app = { globalData: {} }
  const read = file => fs.readFileSync(path.join(__dirname, '..', file), 'utf8')
  const userInfo = { module: { exports: {} }, require: () => ({ baseURL: 'http://test/api' }) }
  vm.runInNewContext(read('utils/user-info.js'), userInfo)
  const context = {
    require(name) {
      if (name.includes('authService')) return auth
      if (name.endsWith('/service-login')) return require('../utils/service-login')
      if (name.endsWith('/user-info')) return userInfo.module.exports
      if (name.includes('config')) return { baseURL: 'http://test/api' }
      if (name.endsWith('/image')) return { imageUrl: path => 'http://test/api' + path }
      return http
    },
    getApp: () => app,
    Component: (value) => { definition = value },
    wx: {
      showToast: (v) => toasts.push(v.title), showLoading() {}, hideLoading() {},
      getStorageSync() {}, setStorageSync() {},
      login: ({ success }) => { calls.push('wx.login'); success({ code: 'login-code' }) }
    },
    console: { error() {}, warn() {} }, Date, setInterval: () => 1, clearInterval() {}
  }
  vm.runInNewContext(read(file), context)
  const events = []
  const instance = { ...definition.methods, data: { ...definition.data },
    triggerEvent(name, detail) { events.push({ name, detail }) },
    setData(v) { Object.assign(this.data, v) } }
  instance.data.agreedToTerms = true
  return { instance, toasts, calls, events }
}

test('微信手机号令牌与 wx.login code 分别提交，成功后清除一次性令牌', async () => {
  let payload
  const { instance, calls, events } = component({
    wechatLogin: async (...args) => { payload = args; return { token: 'token', userInfo: { phone: '13800138000' } } }
  })
  await instance.onGetPhoneNumber({ detail: { code: 'phone-code', errMsg: 'getPhoneNumber:ok' } })
  assert.deepEqual(calls, ['wx.login'])
  assert.equal(payload[0], 'login-code')
  assert.equal(payload[2], 'phone-code')
  assert.equal(events[0].name, 'success')
  assert.equal(events[0].detail.phone, '13800138000')
  assert.equal(instance.data.phoneCode, '')
})

test('授权拒绝和协议未同意均不发起登录', async () => {
  const { instance, calls, toasts, events } = component()
  await instance.onGetPhoneNumber({ detail: { errMsg: 'getPhoneNumber:fail user deny' } })
  instance.data.agreedToTerms = false
  await instance.onGetPhoneNumber({ detail: { code: 'phone-code', errMsg: 'getPhoneNumber:ok' } })
  assert.equal(calls.length, 0)
  assert.equal(events.length, 0)
  assert.deepEqual(toasts, ['请授权微信手机号后重试'])
})

test('没有手机号授权令牌时不能走微信登录', async () => {
  const { instance, calls, events } = component()
  await instance.loginWithWechatPhone()
  assert.equal(calls.length, 0)
  assert.equal(events.length, 0)
})

test('授权接口失败不降级成访客登录，也不显示已验证', async () => {
  const { instance, events } = component({ wechatLogin: async () => { throw new Error('授权失效') } })
  await instance.onGetPhoneNumber({ detail: { code: 'expired', errMsg: 'getPhoneNumber:ok' } })
  assert.equal(events.length, 0)
  assert.equal(instance.data.hasPhone, false)
  assert.equal(instance.data.logging, false)
})

test('登录弹窗仅提供微信手机号快捷登录', () => {
  const template = fs.readFileSync(path.join(__dirname, '../components/phone-login/phone-login.wxml'), 'utf8')
  const loginButtons = template.match(/<button\b[^>]*\bclass="login-btn"[^>]*>/g) || []
  assert.equal(loginButtons.length, 1)
  assert.match(loginButtons[0], /bindgetphonenumber="onGetPhoneNumber"/)
  assert.doesNotMatch(template, /短信|验证码|setLoginMode/)
})

test('从我的页打开登录表单，成功后更新资料并关闭弹窗', () => {
  const { instance } = component({}, {}, 'pages/profile/profile.js')
  instance.showLoginModal()
  assert.equal(instance.data.showLogin, true)
  instance.onLoginSuccess({ detail: { nickName: '居民' } })
  assert.equal(instance.data.hasUserInfo, true)
  assert.equal(instance.data.showLogin, false)
  assert.equal(instance.data.userInfo.nickName, '居民')
})

test('未登录时可刷新我的页横幅，旧请求不会覆盖清空后的默认图', async () => {
  const pending = []
  const { instance } = component({}, { get(path) {
    assert.equal(path, '/profile/page-settings')
    return new Promise(resolve => pending.push(resolve))
  } }, 'pages/profile/profile.js')
  const first = instance.onShow()
  pending.shift()({ bannerImage: '/images/profile/new.webp' })
  await first
  assert.equal(instance.data.bannerImage, 'http://test/api/images/profile/new.webp')

  const stale = instance.onShow()
  const reset = instance.onShow()
  pending.pop()({ bannerImage: '' })
  await reset
  pending.pop()({ bannerImage: '/images/profile/old.jpg' })
  await stale
  assert.equal(instance.data.bannerImage, '/images/home/lake.jpg')
})
