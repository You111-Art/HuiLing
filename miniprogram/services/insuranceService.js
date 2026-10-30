// insuranceService.js - 保险服务API接口
const http = require('../utils/http')
const config = require('../utils/config')

class InsuranceService {
  
  /**
   * 获取保险产品列表
   * @param {Object} params - 查询参数
   * @param {string} params.category - 产品类别 (CROP, LIVESTOCK, EQUIPMENT, COMPREHENSIVE)
   * @param {number} params.page - 页码，默认0
   * @param {number} params.size - 每页大小，默认10
   * @returns {Promise<Object>} 产品列表响应
   */
  async getProducts(params = {}) {
    try {
      // 手动构建查询参数，避免使用URLSearchParams
      const queryParts = []
      queryParts.push(`page=${params.page || 0}`)
      queryParts.push(`size=${params.size || 10}`)
      queryParts.push(`sortBy=${params.sortBy || 'sortOrder'}`)
      queryParts.push(`sortDir=${params.sortDir || 'asc'}`)
      
      if (params.category) {
        queryParts.push(`category=${params.category}`)
      }
      
      const queryString = queryParts.join('&')
      const response = await http.get(`${config.baseURL}/insurance/products?${queryString}`)
      return response
    } catch (error) {
      console.error('获取保险产品列表失败:', error)
      throw error
    }
  }

  /**
   * 获取保险产品详情
   * @param {number} productId - 产品ID
   * @returns {Promise<Object>} 产品详情响应
   */
  async getProduct(productId) {
    try {
      const response = await http.get(`${config.baseURL}/insurance/products/${productId}`)
      return response
    } catch (error) {
      console.error('获取保险产品详情失败:', error)
      throw error
    }
  }

  /**
   * 创建保单
   * @param {Object} policyData - 保单数据
   * @param {number} policyData.productId - 产品ID
   * @param {number} policyData.userId - 用户ID
   * @param {string} policyData.insuredName - 投保人姓名
   * @param {string} policyData.phone - 联系电话
   * @param {string} policyData.address - 地址
   * @param {string} policyData.farmType - 农场类型
   * @param {number} policyData.areaSize - 投保面积
   * @param {number} policyData.livestockCount - 牲畜数量
   * @param {Array<string>} policyData.insuredItems - 投保项目
   * @param {number} policyData.sumAssured - 保险金额
   * @param {string} policyData.startDate - 开始日期 (YYYY-MM-DD)
   * @param {string} policyData.endDate - 结束日期 (YYYY-MM-DD)
   * @returns {Promise<Object>} 创建保单响应
   */
  async createPolicy(policyData) {
    try {
      const response = await http.post(`${config.baseURL}/insurance/policies`, policyData)
      return response
    } catch (error) {
      console.error('创建保单失败:', error)
      throw error
    }
  }

  /**
   * 获取用户保单列表
   * @param {Object} params - 查询参数
   * @param {number} params.userId - 用户ID
   * @param {number} params.page - 页码，默认0
   * @param {number} params.size - 每页大小，默认10
   * @returns {Promise<Object>} 保单列表响应
   */
  async getUserPolicies(params) {
    try {
      // 手动构建查询参数，避免使用URLSearchParams
      const queryParts = []
      queryParts.push(`userId=${params.userId}`)
      queryParts.push(`page=${params.page || 0}`)
      queryParts.push(`size=${params.size || 10}`)
      queryParts.push(`sortBy=${params.sortBy || 'createdAt'}`)
      queryParts.push(`sortDir=${params.sortDir || 'desc'}`)
      
      const queryString = queryParts.join('&')
      const response = await http.get(`${config.baseURL}/insurance/policies?${queryString}`)
      return response
    } catch (error) {
      console.error('获取用户保单列表失败:', error)
      throw error
    }
  }

  /**
   * 获取保单详情
   * @param {number} policyId - 保单ID
   * @returns {Promise<Object>} 保单详情响应
   */
  async getPolicyDetail(policyId) {
    try {
      const response = await http.get(`${config.baseURL}/insurance/policies/${policyId}`)
      return response
    } catch (error) {
      console.error('获取保单详情失败:', error)
      throw error
    }
  }

  /**
   * 续保
   * @param {number} policyId - 保单ID
   * @returns {Promise<Object>} 续保响应
   */
  async renewPolicy(policyId) {
    try {
      const response = await http.post(`${config.baseURL}/insurance/policies/${policyId}/renew`)
      return response
    } catch (error) {
      console.error('续保失败:', error)
      throw error
    }
  }

  /**
   * 提交理赔申请
   * @param {Object} claimData - 理赔数据
   * @param {number} claimData.policyId - 保单ID
   * @param {string} claimData.claimType - 理赔类型
   * @param {string} claimData.incidentDate - 事故发生日期 (YYYY-MM-DD)
   * @param {string} claimData.incidentLocation - 事故发生地点
   * @param {string} claimData.lossDescription - 损失描述
   * @param {number} claimData.lossAmountEstimated - 预估损失金额
   * @param {Array<Object>} claimData.materials - 理赔材料
   * @returns {Promise<Object>} 提交理赔响应
   */
  async submitClaim(claimData) {
    try {
      const response = await http.post(`${config.baseURL}/insurance/claims`, claimData)
      return response
    } catch (error) {
      console.error('提交理赔申请失败:', error)
      throw error
    }
  }

  /**
   * 获取用户理赔记录
   * @param {Object} params - 查询参数
   * @param {number} params.userId - 用户ID
   * @param {number} params.page - 页码，默认0
   * @param {number} params.size - 每页大小，默认10
   * @returns {Promise<Object>} 理赔记录响应
   */
  async getUserClaims(params) {
    try {
      // 手动构建查询参数，避免使用URLSearchParams
      const queryParts = []
      queryParts.push(`userId=${params.userId}`)
      queryParts.push(`page=${params.page || 0}`)
      queryParts.push(`size=${params.size || 10}`)
      queryParts.push(`sortBy=${params.sortBy || 'createdAt'}`)
      queryParts.push(`sortDir=${params.sortDir || 'desc'}`)
      
      const queryString = queryParts.join('&')
      const response = await http.get(`${config.baseURL}/insurance/claims?${queryString}`)
      return response
    } catch (error) {
      console.error('获取用户理赔记录失败:', error)
      throw error
    }
  }

  /**
   * 计算保费（前端预估）
   * @param {Object} product - 产品信息
   * @param {Object} params - 计算参数
   * @param {number} params.sumAssured - 保险金额
   * @param {number} params.areaSize - 投保面积
   * @param {number} params.livestockCount - 牲畜数量
   * @returns {number} 预估保费
   */
  calculatePremium(product, params) {
    if (!product || !product.premiumRate) {
      return 0
    }

    const rate = product.premiumRate
    const method = product.premiumCalcMethod || 'PERCENTAGE'

    switch (method) {
      case 'FIXED':
        return rate
      case 'PER_AREA':
        return (params.areaSize || 0) * rate
      case 'PER_HEAD':
        return (params.livestockCount || 0) * rate
      case 'PERCENTAGE':
      default:
        return (params.sumAssured || 0) * rate / 100
    }
  }

  /**
   * 格式化保单状态
   * @param {string} status - 保单状态
   * @returns {Object} 格式化后的状态信息
   */
  formatPolicyStatus(status) {
    const statusMap = {
      'PENDING_PAYMENT': { text: '待付款', color: '#FF9800' },
      'ACTIVE': { text: '保障中', color: '#4CAF50' },
      'EXPIRED': { text: '已到期', color: '#F44336' },
      'CANCELLED': { text: '已取消', color: '#9E9E9E' }
    }
    return statusMap[status] || { text: '未知', color: '#9E9E9E' }
  }

  /**
   * 格式化理赔状态
   * @param {string} status - 理赔状态
   * @returns {Object} 格式化后的状态信息
   */
  formatClaimStatus(status) {
    const statusMap = {
      'SUBMITTED': { text: '已提交', color: '#2196F3' },
      'UNDER_REVIEW': { text: '审核中', color: '#FF9800' },
      'APPROVED': { text: '已批准', color: '#4CAF50' },
      'REJECTED': { text: '已拒绝', color: '#F44336' },
      'PAID': { text: '已赔付', color: '#4CAF50' },
      'CLOSED': { text: '已关闭', color: '#9E9E9E' }
    }
    return statusMap[status] || { text: '未知', color: '#9E9E9E' }
  }

  /**
   * 验证保单数据
   * @param {Object} policyData - 保单数据
   * @returns {Object} 验证结果
   */
  validatePolicyData(policyData) {
    const errors = []

    if (!policyData.productId) {
      errors.push('请选择保险产品')
    }
    if (!policyData.insuredName || policyData.insuredName.trim() === '') {
      errors.push('请输入投保人姓名')
    }
    if (!policyData.phone || !/^1[3-9]\d{9}$/.test(policyData.phone)) {
      errors.push('请输入正确的手机号码')
    }
    if (!policyData.address || policyData.address.trim() === '') {
      errors.push('请输入投保地址')
    }
    if (!policyData.sumAssured || policyData.sumAssured <= 0) {
      errors.push('请输入正确的保险金额')
    }
    if (!policyData.startDate) {
      errors.push('请选择保险开始日期')
    }
    if (!policyData.endDate) {
      errors.push('请选择保险结束日期')
    }
    if (policyData.startDate && policyData.endDate && policyData.startDate >= policyData.endDate) {
      errors.push('保险结束日期必须晚于开始日期')
    }

    return {
      isValid: errors.length === 0,
      errors
    }
  }

  /**
   * 验证理赔数据
   * @param {Object} claimData - 理赔数据
   * @returns {Object} 验证结果
   */
  validateClaimData(claimData) {
    const errors = []

    if (!claimData.policyId) {
      errors.push('保单ID不能为空')
    }
    if (!claimData.claimType) {
      errors.push('请选择理赔类型')
    }
    if (!claimData.incidentDate) {
      errors.push('请选择事故发生日期')
    }
    if (!claimData.incidentLocation || claimData.incidentLocation.trim() === '') {
      errors.push('请输入事故发生地点')
    }
    if (!claimData.lossDescription || claimData.lossDescription.trim() === '') {
      errors.push('请描述损失情况')
    }
    if (!claimData.lossAmountEstimated || claimData.lossAmountEstimated <= 0) {
      errors.push('请输入预估损失金额')
    }

    return {
      isValid: errors.length === 0,
      errors
    }
  }
}

module.exports = new InsuranceService()
