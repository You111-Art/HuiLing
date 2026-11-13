const { compressAvatar } = require('../utils/image')
// userService.js - 用户服务
const http = require('../utils/request.js')
const config = require('../utils/config.js')

class UserService {
  
  /**
   * 更新用户资料
   * @param {object} profileData 用户资料数据
   */
  async updateProfile(profileData) {
    try {
      const updatedUserInfo = await http.put(config.endpoints.updateProfile, profileData)
      
      // 更新本地存储
      wx.setStorageSync('userInfo', updatedUserInfo)
      
      // 更新全局数据
      const app = getApp()
      if (app) {
        app.globalData.userInfo = updatedUserInfo
      }

      return updatedUserInfo
    } catch (error) {
      console.error('更新用户资料失败:', error)
      throw error
    }
  }

  /**
   * 上传头像
   * @param {string} filePath 头像文件路径
   */
  async uploadAvatar(filePath) {
    try {
      // 尝试上传到服务器
      const result = await http.uploadFile(config.endpoints.uploadAvatar, await compressAvatar(filePath), 'file')
      
      // 更新本地用户信息中的头像
      const userInfo = wx.getStorageSync('userInfo') || {}
      userInfo.avatarUrl = result.avatarUrl
      wx.setStorageSync('userInfo', userInfo)
      
      // 更新全局数据
      const app = getApp()
      if (app && app.globalData.userInfo) {
        app.globalData.userInfo.avatarUrl = result.avatarUrl
      }

      return result
    } catch (error) {
      console.error('上传头像失败:', error)
      
      // 如果是404错误（接口不存在），使用临时解决方案
      if (error.code === 404) {
        console.log('使用临时头像存储方案')
        
        // 生成一个临时的头像URL（实际项目中可以上传到其他服务）
        const tempAvatarUrl = filePath
        
        // 更新本地用户信息
        const userInfo = wx.getStorageSync('userInfo') || {}
        userInfo.avatarUrl = tempAvatarUrl
        wx.setStorageSync('userInfo', userInfo)
        
        // 更新全局数据
        const app = getApp()
        if (app && app.globalData.userInfo) {
          app.globalData.userInfo.avatarUrl = tempAvatarUrl
        }
        
        return { avatarUrl: tempAvatarUrl }
      }
      
      throw error
    }
  }

  /**
   * 绑定手机号
   * @param {string} phone 手机号
   * @param {string} code 验证码
   */
  async bindPhone(phone, code) {
    try {
      const result = await http.post('/users/bind-phone', {
        phone,
        code
      })
      
      // 更新本地用户信息
      const userInfo = wx.getStorageSync('userInfo') || {}
      userInfo.phone = phone
      wx.setStorageSync('userInfo', userInfo)
      
      // 更新全局数据
      const app = getApp()
      if (app && app.globalData.userInfo) {
        app.globalData.userInfo.phone = phone
      }

      return result
    } catch (error) {
      console.error('绑定手机号失败:', error)
      throw error
    }
  }

  /**
   * 更换手机号
   * @param {string} newPhone 新手机号
   * @param {string} code 验证码
   */
  async changePhone(newPhone, code) {
    try {
      const result = await http.post('/users/change-phone', {
        newPhone,
        code
      })
      
      // 更新本地用户信息
      const userInfo = wx.getStorageSync('userInfo') || {}
      userInfo.phone = newPhone
      wx.setStorageSync('userInfo', userInfo)
      
      // 更新全局数据
      const app = getApp()
      if (app && app.globalData.userInfo) {
        app.globalData.userInfo.phone = newPhone
      }

      return result
    } catch (error) {
      console.error('更换手机号失败:', error)
      throw error
    }
  }

  /**
   * 获取用户积分信息
   */
  async getUserPoints() {
    try {
      return await http.get('/users/points')
    } catch (error) {
      console.error('获取用户积分失败:', error)
      throw error
    }
  }

  /**
   * 获取用户订单列表
   * @param {number} page 页码
   * @param {number} size 每页数量
   * @param {string} status 订单状态
   */
  async getUserOrders(page = 1, size = 10, status = '') {
    try {
      const params = { page, size }
      if (status) {
        params.status = status
      }
      
      return await http.get('/users/orders', params)
    } catch (error) {
      console.error('获取用户订单失败:', error)
      throw error
    }
  }

  /**
   * 获取用户地址列表
   */
  async getUserAddresses() {
    try {
      return await http.get('/users/addresses')
    } catch (error) {
      console.error('获取用户地址失败:', error)
      throw error
    }
  }

  /**
   * 添加用户地址
   * @param {object} addressData 地址数据
   */
  async addUserAddress(addressData) {
    try {
      return await http.post('/users/addresses', addressData)
    } catch (error) {
      console.error('添加用户地址失败:', error)
      throw error
    }
  }

  /**
   * 更新用户地址
   * @param {number} addressId 地址ID
   * @param {object} addressData 地址数据
   */
  async updateUserAddress(addressId, addressData) {
    try {
      return await http.put(`/users/addresses/${addressId}`, addressData)
    } catch (error) {
      console.error('更新用户地址失败:', error)
      throw error
    }
  }

  /**
   * 删除用户地址
   * @param {number} addressId 地址ID
   */
  async deleteUserAddress(addressId) {
    try {
      return await http.delete(`/users/addresses/${addressId}`)
    } catch (error) {
      console.error('删除用户地址失败:', error)
      throw error
    }
  }

  /**
   * 设置默认地址
   * @param {number} addressId 地址ID
   */
  async setDefaultAddress(addressId) {
    try {
      return await http.post(`/users/addresses/${addressId}/default`)
    } catch (error) {
      console.error('设置默认地址失败:', error)
      throw error
    }
  }

  /**
   * 获取本地用户信息
   */
  getLocalUserInfo() {
    return wx.getStorageSync('userInfo') || null
  }

  /**
   * 更新本地用户信息
   * @param {object} userInfo 用户信息
   */
  updateLocalUserInfo(userInfo) {
    wx.setStorageSync('userInfo', userInfo)
    
    // 更新全局数据
    const app = getApp()
    if (app) {
      app.globalData.userInfo = userInfo
    }
  }
}

// 创建实例
const userService = new UserService()

module.exports = userService
