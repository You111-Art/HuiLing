const config = require('./config')
let lastShown = 0

module.exports = function reportNetworkFailure(error) {
  const detail = error.errMsg || error.message || '未知连接错误'
  console.error('接口连接失败', config.baseURL, detail)
  if (!config.debug) return
  if (Date.now() - lastShown < 30000) return
  lastShown = Date.now()
  wx.showModal({
    title: '开发接口连接失败',
    content: `接口：${config.baseURL}\n错误：${detail}\n请确认手机与电脑在同一局域网，并允许电脑 8094 端口入站。`,
    showCancel: false
  })
}
