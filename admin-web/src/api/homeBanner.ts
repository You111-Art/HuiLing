import { request } from './request'

export interface HomeBanner {
  id: number
  title?: string
  /** 后端实际字段名是 image */
  image?: string
  linkUrl?: string
  sortOrder?: number
  /** 后端使用枚举 ACTIVE / INACTIVE */
  status?: 'ACTIVE' | 'INACTIVE'
  createdAt?: string
  updatedAt?: string
}

export const homeBannerApi = {
  /** 公开接口：小程序首页使用 */
  list() {
    return request<HomeBanner[]>({ url: '/home/banners' })
  },

  /** 管理员：全量列表（含禁用） */
  adminList() {
    return request<HomeBanner[]>({ url: '/admin/home/banners' })
  },

  create(banner: Partial<HomeBanner>) {
    return request<HomeBanner>({
      url: '/admin/home/banners',
      method: 'POST',
      data: banner
    })
  },

  update(id: number, banner: Partial<HomeBanner>) {
    return request<HomeBanner>({
      url: `/admin/home/banners/${id}`,
      method: 'PUT',
      data: banner
    })
  },

  remove(id: number) {
    return request<void>({
      url: `/admin/home/banners/${id}`,
      method: 'DELETE'
    })
  }
}
