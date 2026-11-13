const { compressAvatar } = require('../utils/image')
// authService.js - 认证服务
const http = require('../utils/request.js')
const config = require('../utils/config.js')

class AuthService {
  
  /**
   * 微信小程序登录
   * @param {string} code 微信授权码（wx.login）
   * @param {object} userInfo 用户信息（头像、昵称等）
   * @param {string} phoneCode 微信手机号动态令牌（open-type="getPhoneNumber" 返回的 code，可选）
   */
  async wechatLogin(code, userInfo = null, phoneCode = null) {
    try {
      const response = await http.post(config.endpoints.wechatLogin, {
        code,
        userInfo,
        phoneCode
      })

      // 保存token和用户信息
      if (response.token) {
        wx.setStorageSync('token', response.token)
      }
      
      if (response.userInfo) {
        wx.setStorageSync('userInfo', response.userInfo)
        
        // 更新全局数据
        const app = getApp()
        if (app) {
          app.globalData.userInfo = response.userInfo
        }
      }

      return response
    } catch (error) {
      console.error('微信登录失败:', error)
      throw error
    }
  }

  /**
   * 图形验证码登录
   * @param {string} phone 手机号
   * @param {string} captcha 图形验证码
   */
  async captchaLogin(phone, captcha) {
    try {
      const response = await http.post(config.endpoints.captchaLogin, {
        phone,
        captcha
      })

      // 保存token和用户信息
      // 兼容两种返回格式
      const token = response.token || (response.data && response.data.token)
      const userInfo = response.userInfo || (response.data && response.data.userInfo)
      
      if (token) {
        wx.setStorageSync('token', token)
      }
      
      if (userInfo) {
        wx.setStorageSync('userInfo', userInfo)
        
        // 更新全局数据
        const app = getApp()
        if (app) {
          app.globalData.userInfo = userInfo
        }
      }

      return response
    } catch (error) {
      console.error('图形验证码登录失败:', error)
      throw error
    }
  }

  /**
   * 手机号登录
   * @param {string} phone 手机号
   * @param {string} code 验证码
   */
  async phoneLogin(phone, code) {
    try {
      const response = await http.post(config.endpoints.phoneLogin, {
        phone,
        code
      })

      // 保存token和用户信息
      // 兼容两种返回格式
      const token = response.token || (response.data && response.data.token)
      const userInfo = response.userInfo || (response.data && response.data.userInfo)
      
      if (token) {
        wx.setStorageSync('token', token)
      }
      
      if (userInfo) {
        wx.setStorageSync('userInfo', userInfo)
        
        // 更新全局数据
        const app = getApp()
        if (app) {
          app.globalData.userInfo = userInfo
        }
      }

      return response
    } catch (error) {
      console.error('手机号登录失败:', error)
      throw error
    }
  }

  /**
   * 上传用户头像
   * @param {string} filePath 本地头像文件路径
   * @returns {Promise<{relativePath: string, url: string}>}
   */
  async uploadAvatar(filePath) {
    filePath = await compressAvatar(filePath)
    return new Promise((resolve, reject) => {
      const token = wx.getStorageSync('token')
      const userId = wx.getStorageSync('userId') || '123'

      wx.uploadFile({
        url: config.baseURL + config.endpoints.uploadAvatar,
        filePath,
        name: 'file',
        header: {
          ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
          'User-Id': userId
        },
        success: (response) => {
          try {
            const data = JSON.parse(response.data)
            const ok = data.code === 200 || data.success === true
            if (response.statusCode >= 200 && response.statusCode < 300 && ok) {
              resolve(data.data || data)
            } else {
              reject(new Error(data.error || data.message || '头像上传失败'))
            }
          } catch (e) {
            reject(new Error('头像上传响应解析失败'))
          }
        },
        fail: (error) => {
          console.error('头像上传请求失败:', error)
          reject(error)
        }
      })
    })
  }

  /**
   * 发送短信验证码
   * @param {string} phone 手机号
   */
  async sendSmsCode(phone) {
    try {
      return await http.post(config.endpoints.sendSms, { phone })
    } catch (error) {
      console.error('发送验证码失败:', error)
      throw error
    }
  }

  /**
   * 获取当前用户信息
   */
  async getCurrentUser() {
    try {
      const userInfo = await http.get(config.endpoints.getUserInfo)
      
      // 更新本地存储
      wx.setStorageSync('userInfo', userInfo)
      
      // 更新全局数据
      const app = getApp()
      if (app) {
        app.globalData.userInfo = userInfo
      }

      return userInfo
    } catch (error) {
      console.error('获取用户信息失败:', error)
      throw error
    }
  }

  /**
   * 刷新Token
   */
  async refreshToken() {
    try {
      const newToken = await http.post(config.endpoints.refreshToken)
      
      if (newToken) {
        wx.setStorageSync('token', newToken)
      }

      return newToken
    } catch (error) {
      console.error('刷新Token失败:', error)
      throw error
    }
  }

  /**
   * 退出登录
   */
  async logout() {
    try {
      // 调用后端退出接口
      // 由于后端返回格式可能是 {message: "退出登录成功", data: null}
      // 而不是标准的 {code: 200, message: "成功", data: null}
      // 所以这里不需要处理返回值，只需确保请求发送成功
      await http.post(config.endpoints.logout).catch(error => {
        // 如果是因为返回格式不一致导致的错误，但实际上退出成功了
        // 这里不抛出异常，让程序继续执行清除本地认证数据的逻辑
        if (error && error.message === "退出登录成功") {
          console.log('退出登录成功')
        } else {
          console.error('退出登录接口调用失败:', error)
        }
      })
    } finally {
      // 清除本地存储
      this.clearLocalAuth()
    }
  }

  /**
   * 清除本地认证数据
   */
  clearLocalAuth() {
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
    
    // 清除全局数据
    const app = getApp()
    if (app) {
      app.globalData.userInfo = null
    }
  }

  /**
   * 检查登录状态
   */
  isLoggedIn() {
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    return !!(token && userInfo)
  }

  /**
   * 获取本地用户信息
   */
  getLocalUserInfo() {
    return wx.getStorageSync('userInfo') || null
  }

  /**
   * 获取本地Token
   */
  getLocalToken() {
    return wx.getStorageSync('token') || null
  }

  /**
   * 自动登录检查
   * 在应用启动时调用，检查本地是否有有效的登录信息
   */
  async checkAutoLogin() {
    const token = this.getLocalToken()
    const userInfo = this.getLocalUserInfo()

    if (!token || !userInfo) {
      return false
    }

    try {
      // 验证token是否有效，同时获取最新用户信息
      await this.getCurrentUser()
      return true
    } catch (error) {
      // token无效，清除本地数据
      this.clearLocalAuth()
      return false
    }
  }
}

// 创建实例
const authService = new AuthService()

module.exports = authService