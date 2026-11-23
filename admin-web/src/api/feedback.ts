import { request } from './request'

export interface UserFeedback {
  id: number
  userId?: number
  feedbackType: 'SUGGESTION' | 'BUG' | 'COMPLAINT' | 'OTHER'
  status: 'PENDING' | 'PROCESSING' | 'RESOLVED' | 'CLOSED'
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  content: string
  images?: string[] | null
  adminReply?: string
  finalReply?: string
  source?: string
  deviceInfo?: string
  rating?: number
  createdAt?: string
  updatedAt?: string
  [key: string]: unknown
}

export interface PageResult<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
  first: boolean
  last: boolean
}

export const feedbackApi = {
  all(params: { page?: number; size?: number; sortBy?: string; sortDir?: string }) {
    return request<PageResult<UserFeedback>>({ url: '/feedback/admin/all', params })
  },
  pending(params: { page?: number; size?: number }) {
    return request<PageResult<UserFeedback>>({ url: '/feedback/admin/pending', params })
  },
  highPriority() {
    return request<UserFeedback[]>({ url: '/feedback/admin/high-priority' })
  },
  overdue(timeoutHours = 24) {
    return request<UserFeedback[]>({ url: '/feedback/admin/overdue', params: { timeoutHours } })
  },
  search(params: Record<string, unknown>) {
    return request<PageResult<UserFeedback>>({ url: '/feedback/search', params })
  },
  detail(id: number) {
    return request<UserFeedback>({ url: `/feedback/${id}` })
  },
  process(id: number, adminReply: string) {
    return request<UserFeedback>({
      url: `/feedback/${id}/process`,
      method: 'POST',
      params: { adminReply }
    })
  },
  resolve(id: number, finalReply?: string) {
    return request<UserFeedback>({
      url: `/feedback/${id}/resolve`,
      method: 'POST',
      params: { finalReply }
    })
  },
  close(id: number, reason?: string) {
    return request<UserFeedback>({
      url: `/feedback/${id}/close`,
      method: 'POST',
      params: { reason }
    })
  },
  updatePriority(id: number, priority: string) {
    return request<UserFeedback>({
      url: `/feedback/${id}/priority`,
      method: 'PUT',
      params: { priority }
    })
  },
  remove(id: number) {
    return request<void>({ url: `/feedback/${id}`, method: 'DELETE' })
  },
  statistics() {
    return request<Record<string, unknown>>({ url: '/feedback/admin/statistics' })
  }
}
