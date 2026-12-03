// venueBookingService.js - 三馆预约服务
const config = require('../utils/config.js')
const http = require('../utils/http.js')

/**
 * 三馆预约服务
 */
const venueBookingService = {
  
  /**
   * 创建预约
   * @param {Object} bookingData - 预约数据
   * @param {string} bookingData.venueName - 场馆名称
   * @param {string} bookingData.bookingDate - 预约日期 (YYYY-MM-DD)
   * @param {string} bookingData.timeSlot - 时间段
   * @param {string} bookingData.phone - 联系电话
   * @param {number} bookingData.peopleCount - 预约人数
   * @param {string} bookingData.purpose - 预约目的
   * @returns {Promise<Object>} 预约结果
   */
  async createBooking(bookingData) {
    try {
      console.log('创建场馆预约:', bookingData)
      const response = await http.post('/venue-booking/bookings', bookingData)
      return response
    } catch (error) {
      console.error('创建预约失败:', error)
      throw error
    }
  },

  /**
   * 根据预约编号获取预约详情
   * @param {string} bookingNumber - 预约编号
   * @returns {Promise<Object>} 预约详情
   */
  async getBookingByNumber(bookingNumber) {
    try {
      const response = await http.get(`/venue-booking/bookings/${bookingNumber}`)
      return response
    } catch (error) {
      console.error('获取预约详情失败:', error)
      throw error
    }
  },

  /**
   * 根据手机号获取预约记录
   */
  async getBookingsByPhone(params) {
    try {
      const queryParts = []
      queryParts.push(`phone=${params.phone}`)
      queryParts.push(`page=${params.page || 0}`)
      queryParts.push(`size=${params.size || 10}`)
      const queryString = queryParts.join('&')
      const response = await http.get(`/venue-booking/bookings?${queryString}`)
      
      return response
    } catch (error) {
      console.error('获取预约记录失败:', error)
      throw error
    }
  },

  /**
   * 获取当前登录用户的预约记录（通过 JWT token 识别用户）
   */
  async getMyBookings(params = {}) {
    try {
      const queryParts = []
      queryParts.push(`page=${params.page || 0}`)
      queryParts.push(`size=${params.size || 20}`)
      const queryString = queryParts.join('&')
      const response = await http.get(`/venue-booking/my-bookings?${queryString}`)
      return response
    } catch (error) {
      console.error('获取我的预约记录失败:', error)
      throw error
    }
  },

  /**
   * 获取指定场馆和日期的预约情况
   * @param {string} venueName - 场馆名称
   * @param {string} bookingDate - 预约日期 (YYYY-MM-DD)
   * @returns {Promise<Object>} 预约情况
   */
  async getBookingsByVenueAndDate(venueName, bookingDate) {
    try {
      const queryString = `venueName=${encodeURIComponent(venueName)}&bookingDate=${bookingDate}`
      const response = await http.get(`/venue-booking/bookings/venue?${queryString}`)
      return response
    } catch (error) {
      console.error('获取场馆预约情况失败:', error)
      throw error
    }
  },

  /**
   * 检查时间段是否可预约
   * @param {string} venueName - 场馆名称
   * @param {string} bookingDate - 预约日期 (YYYY-MM-DD)
   * @param {string} timeSlot - 时间段
   * @returns {Promise<boolean>} 是否可预约
   */
  async checkTimeSlotAvailability(venueName, bookingDate, timeSlot) {
    try {
      const queryString = `venueName=${encodeURIComponent(venueName)}&bookingDate=${bookingDate}&timeSlot=${encodeURIComponent(timeSlot)}`
      const response = await http.get(`/venue-booking/bookings/availability?${queryString}`)
      return response
    } catch (error) {
      console.error('检查时间段可用性失败:', error)
      throw error
    }
  },

  /**
   * 取消预约
   * @param {string} bookingNumber - 预约编号
   * @returns {Promise<Object>} 取消结果
   */
  async cancelBooking(bookingNumber) {
    try {
      const response = await http.put(`/venue-booking/bookings/${bookingNumber}/cancel`)
      return response
    } catch (error) {
      console.error('取消预约失败:', error)
      throw error
    }
  }
}

module.exports = venueBookingService
