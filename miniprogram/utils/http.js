// http.js - HTTP请求工具
const config = require('./config')

class HttpUtil {
  
  /**
   * 通用请求方法
   */
  request(options) {
    return new Promise((resolve, reject) => {
      // 获取token
      const token = wx.getStorageSync('token')
      
      // 设置请求头
      const header = {
        'Content-Type': 'application/json',
        ...options.header
      }
      
      // 如果有token，添加到请求头
      if (token) {
        header['Authorization'] = `Bearer ${token}`
      }
      
      // 构建完整URL
      const url = options.url.startsWith('http') ? options.url : `${config.baseURL}${options.url}`
      
      console.log(`HTTP ${options.method || 'GET'} ${url}`, options.data)
      
      wx.request({
        url: url,
        method: options.method || 'GET',
        data: options.data,
        header: header,
        timeout: config.timeout || 10000,
        success: (res) => {
          console.log(`HTTP Response ${res.statusCode}:`, res.data)
          
          if (res.statusCode >= 200 && res.statusCode < 300) {
            // 成功响应
            resolve(res.data)
          } else if (res.statusCode === 401) {
            // 未授权，清除token并跳转登录
            wx.removeStorageSync('token')
            wx.removeStorageSync('userInfo')
            wx.showToast({
              title: '登录已过期，请重新登录',
              icon: 'none'
            })
            setTimeout(() => {
              wx.navigateTo({
                url: '/pages/profile/profile'
              })
            }, 1500)
            reject(new Error('登录已过期'))
          } else {
            // 其他错误
            const errorMsg = res.data?.message || config.errorCodes[res.statusCode] || `请求失败 (${res.statusCode})`
            reject(new Error(errorMsg))
          }
        },
        fail: (err) => {
          console.error('HTTP Request Failed:', err)
          let errorMsg = '网络请求失败'
          
          if (err.errMsg) {
            if (err.errMsg.includes('timeout')) {
              errorMsg = '请求超时，请检查网络连接'
            } else if (err.errMsg.includes('fail')) {
              errorMsg = '网络连接失败，请检查网络设置'
            }
          }
          
          reject(new Error(errorMsg))
        }
      })
    })
  }
  
  /**
   * GET请求
   */
  get(url, params = {}) {
    // 构建查询字符串
    const queryString = Object.keys(params)
      .filter(key => params[key] !== undefined && params[key] !== null)
      .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
      .join('&')
    
    const fullUrl = queryString ? `${url}?${queryString}` : url
    
    return this.request({
      url: fullUrl,
      method: 'GET'
    })
  }
  
  /**
   * POST请求
   */
  post(url, data = {}) {
    return this.request({
      url: url,
      method: 'POST',
      data: data
    })
  }
  
  /**
   * PUT请求
   */
  put(url, data = {}) {
    return this.request({
      url: url,
      method: 'PUT',
      data: data
    })
  }
  
  /**
   * DELETE请求
   */
  delete(url) {
    return this.request({
      url: url,
      method: 'DELETE'
    })
  }
  
  /**
   * 文件上传
   */
  upload(url, filePath, formData = {}) {
    return new Promise((resolve, reject) => {
      const token = wx.getStorageSync('token')
      const header = {}
      
      if (token) {
        header['Authorization'] = `Bearer ${token}`
      }
      
      const fullUrl = url.startsWith('http') ? url : `${config.baseURL}${url}`
      
      console.log(`HTTP UPLOAD ${fullUrl}`, { filePath, formData })
      
      wx.uploadFile({
        url: fullUrl,
        filePath: filePath,
        name: 'file',
        formData: formData,
        header: header,
        success: (res) => {
          console.log('Upload Response:', res)
          
          if (res.statusCode >= 200 && res.statusCode < 300) {
            try {
              const data = JSON.parse(res.data)
              resolve(data)
            } catch (e) {
              resolve(res.data)
            }
          } else {
            reject(new Error(`上传失败 (${res.statusCode})`))
          }
        },
        fail: (err) => {
          console.error('Upload Failed:', err)
          reject(new Error('文件上传失败'))
        }
      })
    })
  }
}

module.exports = new HttpUtil()
