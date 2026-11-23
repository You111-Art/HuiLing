// 启动已有的本地后端构建，不修改数据库，也不重复启动占用同一端口的进程。
const fs = require('node:fs')
const path = require('node:path')
const net = require('node:net')
const { spawn } = require('node:child_process')

const backend = path.resolve(__dirname, '../backend')
const jar = path.join(backend, 'target/smartcity-backend-1.0.0.jar')
const endpoint = 'http://127.0.0.1:8094/api/home/mini-program-buttons'
const logFile = path.join(backend, 'logs/local-start.log')
const errorFile = path.join(backend, 'logs/local-start-error.log')
const pause = ms => new Promise(resolve => setTimeout(resolve, ms))

function portIsOpen() {
  return new Promise(resolve => {
    const socket = net.createConnection({ host: '127.0.0.1', port: 8094 })
    const finish = open => { socket.destroy(); resolve(open) }
    socket.setTimeout(1500)
    socket.once('connect', () => finish(true))
    socket.once('error', () => finish(false))
    socket.once('timeout', () => finish(false))
  })
}

async function ready() {
  try {
    const response = await fetch(endpoint, { signal: AbortSignal.timeout(2000) })
    if (!response.ok) return false
    const body = await response.json()
    return body.success === true && Array.isArray(body.data)
  } catch { return false }
}

async function main() {
  if (await portIsOpen()) {
    if (await ready()) {
      console.log('本地后端已在运行，无需重复启动。')
      return
    }
    throw new Error('8094 端口已被占用，但服务尚未就绪。请检查当前后端日志或端口占用；没有启动第二个进程。')
  }
  if (!fs.existsSync(jar)) {
    throw new Error('尚未找到后端构建。请先在 backend 目录执行 mvn -DskipTests package，再运行此脚本。')
  }
  const java = process.env.JAVA_HOME
    ? path.join(process.env.JAVA_HOME, 'bin', process.platform === 'win32' ? 'java.exe' : 'java')
    : 'java'
  fs.mkdirSync(path.dirname(logFile), { recursive: true })
  const stdout = fs.openSync(logFile, 'a')
  const stderr = fs.openSync(errorFile, 'a')
  let child
  try {
    child = spawn(java, ['-Dfile.encoding=UTF-8', '-jar', jar], {
      cwd: backend,
      detached: true,
      windowsHide: true,
      stdio: ['ignore', stdout, stderr]
    })
    await new Promise((resolve, reject) => {
      child.once('spawn', resolve)
      child.once('error', reject)
    })
    child.unref()
  } finally {
    fs.closeSync(stdout)
    fs.closeSync(stderr)
  }
  console.log('正在启动本地后端（PID ' + child.pid + '），等待接口就绪…')
  for (let attempt = 0; attempt < 30; attempt++) {
    if (await ready()) {
      console.log('本地后端已就绪：http://localhost:8094/api')
      console.log('现在可以在微信开发者工具中重新编译。关闭本启动窗口不会停止后端。')
      return
    }
    if (child.exitCode !== null) break
    await pause(1000)
  }
  throw new Error('后端尚未就绪。请确认 MySQL 已启动，并检查日志：\n' + logFile + '\n' + errorFile)
}

main().catch(error => {
  console.error('启动失败：' + error.message)
  process.exitCode = 1
})
