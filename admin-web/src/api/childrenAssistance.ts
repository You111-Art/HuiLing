import { request } from './request'
import type { PageResult } from './feedback'

export interface ChildrenApplication {
  id: number
  applicationNo: string
  childName: string
  guardianName: string
  programType?: string
  status: 'PENDING' | 'REVIEWING' | 'APPROVED' | 'REJECTED'
  applyReason?: string
  remark?: string
  rejectReason?: string
  reviewerName?: string
  createdAt?: string
  reviewedAt?: string
  [key: string]: unknown
}

export const childrenAssistanceApi = {
  all(params: { page?: number; size?: number }) {
    return request<PageResult<ChildrenApplication>>({
      url: '/children-assistance/admin/all',
      params
    })
  },
  byStatus(status: string, params: { page?: number; size?: number }) {
    return request<PageResult<ChildrenApplication>>({
      url: `/children-assistance/admin/status/${status}`,
      params
    })
  },
  search(params: { keyword: string; page?: number; size?: number }) {
    return request<PageResult<ChildrenApplication>>({
      url: '/children-assistance/admin/search',
      params
    })
  },
  pendingReview(params: { page?: number; size?: number }) {
    return request<PageResult<ChildrenApplication>>({
      url: '/children-assistance/admin/pending-review',
      params
    })
  },
  overdue(days = 7) {
    return request<ChildrenApplication[]>({
      url: '/children-assistance/admin/overdue',
      params: { days }
    })
  },
  detail(id: number) {
    return request<ChildrenApplication>({ url: `/children-assistance/${id}` })
  },
  approve(id: number, remark?: string) {
    return request<ChildrenApplication>({
      url: `/children-assistance/admin/${id}/approve`,
      method: 'POST',
      params: { remark }
    })
  },
  reject(id: number, reason: string) {
    return request<ChildrenApplication>({
      url: `/children-assistance/admin/${id}/reject`,
      method: 'POST',
      params: { reason }
    })
  },
  statistics() {
    return request<Record<string, unknown>>({
      url: '/children-assistance/admin/statistics'
    })
  }
}
