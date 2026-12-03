import { request } from './request'

export interface UserInfo {
  id: number
  openid?: string
  nickname?: string
  avatar?: string
  gender?: number
  phone?: string
  email?: string
  realName?: string
  address?: string
  city?: string
  province?: string
  status?: number
  points?: number
  level?: number
  lastLoginAt?: string
  loginCount?: number
  createdAt?: string
  updatedAt?: string
}

export interface PageResult<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

export const userApi = {
  pageSettings() {
    return request<{ bannerImage: string }>({ url: '/profile/page-settings' })
  },
  savePageSettings(bannerImage: string) {
    return request<void>({ url: '/admin/profile/page-settings', method: 'PUT', data: { bannerImage } })
  },

  /** 当前登录用户资料 */
  profile() {
    return request<UserInfo>({ url: '/user/profile' })
  },

  /** 管理员：用户分页列表 */
  list(params?: {
    keyword?: string
    status?: number
    page?: number
    size?: number
    sortBy?: string
    sortDir?: string
  }) {
    return request<PageResult<UserInfo>>({ url: '/admin/users', params })
  },

  /** 管理员：切换用户状态 */
  updateStatus(id: number, status: 0 | 1) {
    return request<UserInfo>({
      url: `/admin/users/${id}/status`,
      method: 'PUT',
      params: { status }
    })
  }
}
