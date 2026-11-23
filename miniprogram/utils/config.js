// config.js - API配置文件
// 开发版与 admin-web/.env.development 使用同一个本机后端。
// 手机不能访问电脑的 localhost；电脑局域网 IP 变化时只需更新 deviceBaseURL。
const development = {
  simulatorBaseURL: 'http://localhost:8094/api',
  deviceBaseURL: 'http://192.168.1.3:8094/api'
}
const productionBaseURL = 'https://zhad.fbtohome.cn/api'

function currentEnvironment() {
  // 体验版、正式版以及无法识别的环境都不使用局域网地址。
  try {
    if (wx.getAccountInfoSync().miniProgram.envVersion === 'develop') {
      const device = wx.getDeviceInfo ? wx.getDeviceInfo() : wx.getSystemInfoSync()
      return {
        baseURL: device.platform === 'devtools' ? development.simulatorBaseURL : development.deviceBaseURL,
        // 真机调试的逻辑层可能在电脑运行，但 image 组件始终由手机加载。
        imageBaseURL: development.deviceBaseURL,
        debug: true
      }
    }
  } catch (error) {
    console.warn('无法识别运行环境，使用正式接口地址', error)
  }
  return { baseURL: productionBaseURL, imageBaseURL: productionBaseURL, debug: false }
}

module.exports = {
  ...currentEnvironment(),
  timeout: 10000,
  
  // API端点
  endpoints: {
    // 认证相关
    wechatLogin: '/auth/wechat/login',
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
    
    // 更换手机号的短信验证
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
