import { request } from './request'

export interface LoginUserInfo {
  id: number
  openid?: string
  nickname?: string
  avatar?: string
  phone?: string
  realName?: string
  level?: number
  status?: number
  [key: string]: unknown
}

export interface LoginResponse {
  token: string
  userInfo: LoginUserInfo
  isNewUser?: boolean
}

export interface CaptchaLoginPayload {
  phone: string
  code: string
  captcha: string
  captchaKey?: string
}

export interface PhoneLoginPayload {
  phone: string
  code: string
}

export interface AdminUserInfo {
  id: number
  phone?: string
  nickname?: string
  realName?: string
  avatar?: string
  role?: string
  status?: string
  lastLoginAt?: string
  loginCount?: number
  createdAt?: string
}

export const authApi = {
  captchaLogin(payload: CaptchaLoginPayload) {
    return request<LoginResponse>({
      url: '/auth/captcha/login',
      method: 'POST',
      data: payload
    })
  },
  phoneLogin(payload: PhoneLoginPayload) {
    return request<LoginResponse>({
      url: '/auth/phone/login',
      method: 'POST',
      data: payload
    })
  },
  /**
   * 管理员登录（独立账号体系，图形验证码已在前端校验）
   * 返回 { token, adminInfo }
   */
  adminLogin(payload: { phone: string }) {
    return request<{ token: string; adminInfo: AdminUserInfo }>({
      url: '/admin/account/login',
      method: 'POST',
      data: { phone: payload.phone }
    })
  },
  /**
   * 管理员注册申请（状态 PENDING，等待超级管理员审批）
   */
  adminRegister(payload: { phone: string; nickname: string; realName?: string }) {
    return request<AdminUserInfo>({
      url: '/admin/account/register',
      method: 'POST',
      data: payload
    })
  },
  sendSms(phone: string) {
    return request<void>({
      url: '/auth/sms/send',
      method: 'POST',
      data: { phone }
    })
  },
  me() {
    return request<LoginUserInfo>({ url: '/auth/me', method: 'GET' })
  },
  logout() {
    return request<void>({ url: '/auth/logout', method: 'POST' })
  }
}
