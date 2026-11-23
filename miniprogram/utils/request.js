// request.js - HTTP请求工具
const config = require('./config.js')

class HttpRequest {
  constructor() {
    this.baseURL = config.baseURL
    this.timeout = config.timeout
    this.debug = config.debug
  }

  // 请求拦截器
  interceptRequest(options) {
    // 添加基础URL
    if (!options.url.startsWith('http')) {
      options.url = this.baseURL + options.url
    }

    // 添加认证头
    const token = wx.getStorageSync('token')
    if (token) {
      options.header = {
        ...options.header,
        'Authorization': `Bearer ${token}`
      }
    }

    // 添加用户ID头部（临时使用固定值）
    const userId = wx.getStorageSync('userId') || '123'
    options.header = {
      ...options.header,
      'User-Id': userId
    }

    // 添加默认头部
    options.header = {
      'Content-Type': 'application/json',
      ...options.header
    }

    // 设置超时时间
    options.timeout = this.timeout

    if (this.debug) {
      console.log('请求:', options.method, options.url)
    }

    return options
  }

  // 响应拦截器
  interceptResponse(response, resolve, reject) {
    if (this.debug) {
      console.log('响应状态:', response.statusCode)
    }

    const { statusCode, data } = response

    // HTTP状态码检查
    if (statusCode >= 200 && statusCode < 300) {
      // 业务状态码检查 - 兼容多种返回格式
      // 1. {code: 200, message: "成功", data: {...}}
      // 2. {message: "登录成功", data: {...}}
      // 3. {message: "退出登录成功", data: null}
      // 4. {success: true, message: "获取用户信息成功", data: {...}}
      // 5. 儿童帮扶API格式：{success: true, message: "申请提交成功", data: {...}}
      if (data.code === 200 || 
          (data.code === undefined && data.message === "登录成功") ||
          (data.code === undefined && data.message === "退出登录成功") ||
          (data.code === undefined && data.success === true) ||
          (data.success === true)) {
        resolve(data.data || data)
      } else {
        // 处理业务错误
        this.handleBusinessError(data, reject)
      }
    } else {
      // 处理HTTP错误
      this.handleHttpError(statusCode, reject)
    }
  }

  // 处理业务错误
  handleBusinessError(data, reject) {
    const errorMsg = data.error || data.message || config.errorCodes[data.code] || '请求失败'
    
    // 特殊错误处理
    if (data.code === 401) {
      // Token过期，清除本地存储并跳转登录
      this.clearAuthData()
      
      // 显示提示并跳转到登录页面
      wx.showModal({
        title: '登录已过期',
        content: '您的登录已过期，请重新登录',
        showCancel: false,
        success: () => {
          wx.navigateTo({
            url: '/pages/index/index?redirect=true'
          })
        }
      })
    } else {
      // 非登录过期错误才显示Toast
      wx.showToast({
        title: errorMsg,
        icon: 'none'
      })
    }

    reject({
      code: data.code,
      message: errorMsg,
      data: data.data
    })
  }

  // 处理HTTP错误
  handleHttpError(statusCode, reject) {
    const errorMsg = config.errorCodes[statusCode] || `网络错误 (${statusCode})`
    
    wx.showToast({
      title: errorMsg,
      icon: 'none'
    })

    reject({
      code: statusCode,
      message: errorMsg
    })
  }

  // 清除认证数据
  clearAuthData() {
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
    
    const app = getApp()
    if (app) {
      app.globalData.userInfo = null
    }
  }

  // 通用请求方法
  request(options) {
    return new Promise((resolve, reject) => {
      // 请求拦截
      const requestOptions = this.interceptRequest(options)

      wx.request({
        ...requestOptions,
        success: (response) => {
          this.interceptResponse(response, resolve, reject)
        },
        fail: (error) => {
          console.error('请求失败:', error)
          wx.showToast({
            title: '网络请求失败',
            icon: 'none'
          })
          require('./network-diagnostic')(error)
          reject(error)
        }
      })
    })
  }

  // GET请求
  get(url, params = {}) {
    const queryString = Object.keys(params)
      .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
      .join('&')
    
    const fullUrl = queryString ? `${url}?${queryString}` : url

    return this.request({
      url: fullUrl,
      method: 'GET'
    })
  }

  // POST请求
  post(url, data = {}) {
    return this.request({
      url,
      method: 'POST',
      data
    })
  }

  // PUT请求
  put(url, data = {}) {
    return this.request({
      url,
      method: 'PUT',
      data
    })
  }

  // DELETE请求
  delete(url) {
    return this.request({
      url,
      method: 'DELETE'
    })
  }

  // 文件上传
  uploadFile(url, filePath, name = 'file', formData = {}) {
    return new Promise((resolve, reject) => {
      const token = wx.getStorageSync('token')
      const header = {}
      
      if (token) {
        header['Authorization'] = `Bearer ${token}`
      }

      wx.uploadFile({
        url: this.baseURL + url,
        filePath,
        name,
        formData,
        header,
        success: (response) => {
          try {
            if (response.statusCode >= 400) {
              let errorData = {}
              try {
                errorData = JSON.parse(response.data) || {}
              } catch (_) {
                // 代理服务器可能返回 HTML，此时使用 HTTP 状态对应的提示。
              }
              const endpointMissing = response.statusCode === 404 || response.statusCode === 405
              reject({ 
                code: response.statusCode, 
                message: endpointMissing
                  ? '上传接口尚未就绪，请更新并重启后端服务'
                  : errorData.error || errorData.message || `上传失败 (${response.statusCode})`,
                statusCode: response.statusCode
              })
              return
            }
            
            const data = JSON.parse(response.data)
            if (data.code === 200 || data.success === true) {
              resolve(data.data || data)
            } else {
              this.handleBusinessError(data, reject)
            }
          } catch (e) {
            console.error('解析上传响应失败:', e)
            reject({ 
              code: -1, 
              message: '响应数据解析失败',
              originalError: e
            })
          }
        },
        fail: (error) => {
          console.error('文件上传失败:', error)
          reject({
            code: -1,
            message: error.errMsg || '文件上传失败',
            originalError: error
          })
        }
      })
    })
  }
}

// 创建实例
const http = new HttpRequest()

module.exports = http
