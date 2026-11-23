const { test } = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

function diagnostic(baseURL, debug = true) {
  const modals = []
  const context = {
    module: { exports: {} }, require: () => ({ baseURL, debug }),
    console: { error() {} }, wx: { showModal: modal => modals.push(modal) }
  }
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '../utils/network-diagnostic.js'), 'utf8'), context)
  return { report: context.module.exports, modals }
}

test('电脑端连接失败提示启动本地后端，不要求手机连接同一网络', () => {
  for (const host of ['localhost', '127.0.0.1', '[::1]']) {
    const { report, modals } = diagnostic('http://' + host + ':8094/api')
    report({ errMsg: 'request:fail' })
    assert.equal(modals[0].title, '本地后端未连接')
    assert.match(modals[0].content, /启动本地后端.cmd/)
    assert.doesNotMatch(modals[0].content, /手机与电脑在同一局域网/)
  }
})

test('手机端提示检查后端与局域网，连续失败只弹出一次', () => {
  const { report, modals } = diagnostic('http://192.168.1.3:8094/api')
  report({ errMsg: 'request:fail net::ERR_ADDRESS_UNREACHABLE' })
  report({ errMsg: 'request:fail' })
  assert.equal(modals.length, 1)
  assert.match(modals[0].content, /本地后端已启动/)
  assert.match(modals[0].content, /手机与电脑在同一局域网/)
})

test('正式环境不显示开发诊断弹窗', () => {
  const { report, modals } = diagnostic('https://zhad.fbtohome.cn/api', false)
  report()
  assert.equal(modals.length, 0)
})
