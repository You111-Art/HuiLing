const { test } = require('node:test')
const assert = require('node:assert/strict')
const vm = require('node:vm')
const fs = require('node:fs')
const path = require('node:path')

function page(auth = {}) {
  let definition
  const toasts = [], calls = []
  const app = { globalData: {} }
  const context = {
    require: (name) => name.includes('authService') ? auth : name.includes('config') ? { baseURL: 'http://test/api' } : {},
    getApp: () => app,
    Component: (value) => { definition = value },
    wx: {
      showToast: (v) => toasts.push(v.title), showLoading() {}, hideLoading() {},
      getStorageSync() {}, setStorageSync() {},
      login: ({ success }) => { calls.push('wx.login'); success({ code: 'login-code' }) }
    },
    console: { error() {}, warn() {} }, Date, setInterval: () => 1, clearInterval() {}
  }
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '../pages/profile/profile.js'), 'utf8'), context)
  const instance = { ...definition.methods, data: { ...definition.data }, setData(v) { Object.assign(this.data, v) } }
  instance.data.agreedToTerms = true
  return { instance, toasts, calls }
}

test('微信手机号令牌与 wx.login code 分别提交，成功后清除一次性令牌', async () => {
  let payload
  const { instance, calls } = page({
    wechatLogin: async (...args) => { payload = args; return { token: 'token', userInfo: { phone: '13800138000' } } }
  })
  await instance.onGetPhoneNumber({ detail: { code: 'phone-code', errMsg: 'getPhoneNumber:ok' } })
  assert.deepEqual(calls, ['wx.login'])
  assert.equal(payload[0], 'login-code')
  assert.equal(payload[2], 'phone-code')
  assert.equal(instance.data.hasUserInfo, true)
  assert.equal(instance.data.phoneCode, '')
})

test('授权拒绝和协议未同意均不发起登录', async () => {
  const { instance, calls, toasts } = page()
  await instance.onGetPhoneNumber({ detail: { errMsg: 'getPhoneNumber:fail user deny' } })
  instance.data.agreedToTerms = false
  await instance.onGetPhoneNumber({ detail: { code: 'phone-code', errMsg: 'getPhoneNumber:ok' } })
  assert.equal(calls.length, 0)
  assert.equal(instance.data.hasUserInfo, false)
  assert.deepEqual(toasts, ['请授权微信手机号后重试'])
})

test('没有手机号授权令牌时不能走微信登录', async () => {
  const { instance, calls } = page()
  await instance.loginWithWechatPhone()
  assert.equal(calls.length, 0)
  assert.equal(instance.data.hasUserInfo, false)
})

test('授权接口失败不降级成访客登录，也不显示已验证', async () => {
  const { instance } = page({ wechatLogin: async () => { throw new Error('授权失效') } })
  await instance.onGetPhoneNumber({ detail: { code: 'expired', errMsg: 'getPhoneNumber:ok' } })
  assert.equal(instance.data.hasUserInfo, false)
  assert.equal(instance.data.hasPhone, false)
  assert.equal(instance.data.logging, false)
})

test('登录弹窗仅提供微信手机号快捷登录', () => {
  const template = fs.readFileSync(path.join(__dirname, '../pages/profile/profile.wxml'), 'utf8')
  const loginButtons = template.match(/<button\b[^>]*\bclass="login-btn"[^>]*>/g) || []
  assert.equal(loginButtons.length, 1)
  assert.match(loginButtons[0], /bindgetphonenumber="onGetPhoneNumber"/)
  assert.doesNotMatch(template, /短信|验证码|setLoginMode/)
})
