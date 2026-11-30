import { request } from './request'

export interface LoginUserInfo {
  id: number
  openid?: string
  nickname?: string
  avatar?: string
  phone?: string
  realName?: string
  level?: number
  status?: number | string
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
   * 管理员登录（账号名和密码）
   * 返回 { token, adminInfo }
   */
  adminMe() {
    return request<AdminUserInfo>({ url: '/admin/account/me' })
  },
  adminLogin(payload: { username: string; password: string }) {
    return request<{ token: string; adminInfo: AdminUserInfo }>({
      url: '/admin/account/login',
      method: 'POST',
      data: payload
    })
  },
  /**
   * 管理员注册申请（状态 PENDING，等待超级管理员审批）
   */
  adminRegister(payload: { username: string; password: string; phone: string; nickname: string; realName?: string }) {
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
