import { request } from './request'
import type { PageResult } from './feedback'

export interface SupplementBlock {
  type: 'text' | 'image'
  value: string
}

export interface News {
  id: number
  title: string
  summary?: string
  content?: string
  supplement?: SupplementBlock[]
  image?: string
  category?: string
  author?: string
  source?: string
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED'
  important?: boolean
  viewCount?: number
  likeCount?: number
  commentCount?: number
  publishTime?: string
  createdAt?: string
  updatedAt?: string
  [key: string]: unknown
}

export interface NewsPageCategory {
  source: string
  label: string
}

export interface NewsPageSettings {
  automatic: boolean
  categories: NewsPageCategory[]
  bannerImage: string
}

export const newsApi = {
  pageSettings() {
    return request<NewsPageSettings>({ url: '/news/page-settings' })
  },
  savePageSettings(data: NewsPageSettings) {
    return request<void>({ url: '/admin/news/page-settings', method: 'PUT', data })
  },
  // ---------- 公开接口 ----------
  list(params: Record<string, unknown>) {
    return request<PageResult<News>>({ url: '/news', params })
  },
  categories() {
    return request<string[]>({ url: '/news/categories' })
  },
  detail(id: number) {
    return request<News>({ url: `/news/${id}` })
  },

  // ---------- 管理员接口 ----------
  adminList(params?: {
    keyword?: string
    category?: string
    status?: string
    page?: number
    size?: number
  }) {
    return request<PageResult<News>>({ url: '/admin/news', params })
  },

  adminPolicies(params: Record<string, unknown>) {
    return request<PageResult<News>>({ url: '/admin/policies', params })
  },

  create(news: Partial<News>, policy = false) {
    return request<News>({
      url: '/admin/news',
      method: 'POST',
      params: policy ? { policy: true } : undefined,
      data: news
    })
  },

  update(id: number, news: Partial<News>, policy = false) {
    return request<News>({
      url: `/admin/news/${id}`,
      method: 'PUT',
      params: policy ? { policy: true } : undefined,
      data: news
    })
  },

  remove(id: number) {
    return request<void>({
      url: `/admin/news/${id}`,
      method: 'DELETE'
    })
  }
}
