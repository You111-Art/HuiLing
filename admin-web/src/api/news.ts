import { request } from './request'
import type { PageResult } from './feedback'

export interface News {
  id: number
  title: string
  summary?: string
  content?: string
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

export const newsApi = {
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

  create(news: Partial<News>) {
    return request<News>({
      url: '/admin/news',
      method: 'POST',
      data: news
    })
  },

  update(id: number, news: Partial<News>) {
    return request<News>({
      url: `/admin/news/${id}`,
      method: 'PUT',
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
