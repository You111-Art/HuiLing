const config = require('./config')
let lastShown = 0

module.exports = function reportNetworkFailure(error = {}) {
  const detail = error.errMsg || error.message || '未知连接错误'
  console.error('接口连接失败', config.baseURL, detail)
  if (!config.debug) return
  if (Date.now() - lastShown < 30000) return
  lastShown = Date.now()
  const isComputer = /^https?:\/\/(?:localhost|127\.0\.0\.1|\[::1\])(?::\d+)?(?:\/|$)/i.test(config.baseURL)
  const suggestion = isComputer
    ? '请先在项目根目录双击“启动本地后端.cmd”，等待提示后端已就绪，再重新编译小程序。打开开发者工具不会自动启动后端。'
    : '请确认本地后端已启动，手机与电脑在同一局域网，并允许电脑 8094 端口入站。'
  wx.showModal({
    title: isComputer ? '本地后端未连接' : '开发接口连接失败',
    content: `接口：${config.baseURL}\n错误：${detail}\n${suggestion}`,
    showCancel: false
  })
}
