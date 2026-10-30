// elderlyService.js - 养老服务API
const http = require('../utils/http')
const config = require('../utils/config')

class ElderlyService {
  
  /**
   * 获取养老机构列表
   */
  async getInstitutions(params = {}) {
    try {
      console.log('获取养老机构列表', params)
      const response = await http.get(config.endpoints.elderlyInstitutions, params)
      
      if (response.success && response.data) {
        // 如果是分页数据，返回content数组
        return response.data.content || response.data
      }
      return []
    } catch (error) {
      console.error('获取养老机构列表失败:', error)
      throw error
    }
  }
  
  /**
   * 获取有可用床位的机构
   */
  async getAvailableInstitutions(params = {}) {
    try {
      console.log('获取可用养老机构', params)
      const response = await http.get(config.endpoints.availableInstitutions, params)
      
      if (response.success && response.data) {
        return response.data.content || response.data
      }
      return []
    } catch (error) {
      console.error('获取可用机构失败:', error)
      throw error
    }
  }
  
  /**
   * 获取机构详情
   */
  async getInstitutionDetail(id) {
    try {
      console.log('获取机构详情', id)
      const response = await http.get(`${config.endpoints.elderlyInstitutionDetail}/${id}`)
      
      if (response.success && response.data) {
        return response.data
      }
      return null
    } catch (error) {
      console.error('获取机构详情失败:', error)
      throw error
    }
  }
  
  /**
   * 创建预约
   */
  async createAppointment(appointmentData) {
    try {
      console.log('创建养老服务预约', appointmentData)
      const response = await http.post(config.endpoints.elderlyAppointments, appointmentData)
      
      if (response.success && response.data) {
        return response.data
      }
      throw new Error(response.message || '预约失败')
    } catch (error) {
      console.error('创建预约失败:', error)
      throw error
    }
  }
  
  /**
   * 获取用户预约记录
   */
  async getUserAppointments(params = {}) {
    try {
      console.log('获取用户预约记录', params)
      const response = await http.get(config.endpoints.elderlyAppointments, params)
      
      if (response.success && response.data) {
        return response.data.content || response.data
      }
      return []
    } catch (error) {
      console.error('获取预约记录失败:', error)
      throw error
    }
  }
  
  /**
   * 获取预约详情
   */
  async getAppointmentDetail(id) {
    try {
      console.log('获取预约详情', id)
      const response = await http.get(`${config.endpoints.elderlyAppointmentDetail}/${id}`)
      
      if (response.success && response.data) {
        return response.data
      }
      return null
    } catch (error) {
      console.error('获取预约详情失败:', error)
      throw error
    }
  }
  
  /**
   * 取消预约
   */
  async cancelAppointment(id, reason = '') {
    try {
      console.log('取消预约', id, reason)
      
      // 使用查询参数而不是请求体
      const response = await http.put(`${config.endpoints.cancelElderlyAppointment}/${id}/cancel?reason=${encodeURIComponent(reason)}`)
      
      if (response.success && response.data) {
        return response.data
      }
      throw new Error(response.message || '取消失败')
    } catch (error) {
      console.error('取消预约失败:', error)
      throw error
    }
  }
  
  /**
   * 评价预约
   */
  async rateAppointment(id, rating, feedback = '') {
    try {
      console.log('评价预约', id, rating, feedback)
      
      // 使用查询参数
      const params = new URLSearchParams({
        rating: rating.toString(),
        feedback: feedback || ''
      })
      const response = await http.put(`${config.endpoints.rateElderlyAppointment}/${id}/rate?${params.toString()}`)
      
      if (response.success && response.data) {
        return response.data
      }
      throw new Error(response.message || '评价失败')
    } catch (error) {
      console.error('评价预约失败:', error)
      throw error
    }
  }
  
  /**
   * 根据服务类型筛选机构
   */
  async getInstitutionsByServices(services = {}, params = {}) {
    try {
      console.log('根据服务筛选机构', services, params)
      const queryParams = {
        ...params,
        ...services
      }
      const response = await http.get(`${config.endpoints.elderlyInstitutions}/by-services`, queryParams)
      
      if (response.success && response.data) {
        return response.data.content || response.data
      }
      return []
    } catch (error) {
      console.error('筛选机构失败:', error)
      throw error
    }
  }
}

module.exports = new ElderlyService()
