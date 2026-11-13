// config.js - API配置文件
const config = {
  // 开发环境配置（本机微信开发者工具）
  development: {
    baseURL: 'http://localhost:8094/api',
    timeout: 10000,
    debug: true
  },

  // 真机开发调试：手机与电脑需处于同一局域网；电脑 IP 变化时更新此地址。
  deviceDevelopment: {
    baseURL: 'http://192.168.1.3:8094/api',
    timeout: 10000,
    debug: true
  },

  // 生产环境配置
  production: {
    baseURL: 'https://zhad.fbtohome.cn/api',
    timeout: 10000,
    debug: false
  }
}

// 获取当前环境配置
const getCurrentConfig = () => {
  // 可以根据实际需要判断环境
  const isDev = wx.getAccountInfoSync().miniProgram.envVersion === 'develop'
  if (!isDev) return config.production
  return wx.getSystemInfoSync().platform === 'devtools'
    ? config.development
    : config.deviceDevelopment
}

module.exports = {
  ...getCurrentConfig(),
  
  // API端点
  endpoints: {
    // 认证相关
    wechatLogin: '/auth/wechat/login',
    phoneLogin: '/auth/phone/login',
    captchaLogin: '/auth/captcha/login',
    getUserInfo: '/auth/me',
    refreshToken: '/auth/refresh',
    logout: '/auth/logout',

    // 用户相关
    updateProfile: '/user/profile',
    uploadAvatar: '/user/avatar',

    // 首页相关
    homeBanners: '/home/banners',

    // 保险服务相关
    insuranceProducts: '/insurance/products',
    insuranceProductDetail: '/insurance/products',
    createPolicy: '/insurance/policies',
    userPolicies: '/insurance/policies',
    policyDetail: '/insurance/policies',
    renewPolicy: '/insurance/policies',
    submitClaim: '/insurance/claims',
    userClaims: '/insurance/claims',

    // 养老服务相关
    elderlyInstitutions: '/elderly/institutions',
    elderlyInstitutionDetail: '/elderly/institutions',
    elderlyAppointments: '/elderly/appointments',
    elderlyAppointmentDetail: '/elderly/appointments',
    cancelElderlyAppointment: '/elderly/appointments',
    rateElderlyAppointment: '/elderly/appointments',
    availableInstitutions: '/elderly/institutions/available',
    
    // 短信服务（保留但不再使用）
    sendSms: '/auth/sms/send',
    verifySms: '/auth/sms/verify'
  },
  
  // 错误码映射
  errorCodes: {
    401: '登录已过期，请重新登录',
    403: '权限不足',
    404: '请求的资源不存在',
    500: '服务器内部错误',
    1001: '参数错误',
    1002: '用户不存在',
    1003: '验证码错误',
    1004: '手机号已存在'
  }
}
