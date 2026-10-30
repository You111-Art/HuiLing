import { request } from './request'

// ==================== 类型定义 ====================

export interface FraudCategory {
  id: number
  name: string
  description?: string
  riskLevel?: string
  caseCount?: number
  keywords?: string[]
  sortOrder?: number
  isActive?: boolean
  createdAt?: string
  updatedAt?: string
}

export interface FraudCase {
  id: number
  title: string
  fraudType?: string
  typeClass?: string
  summary?: string
  amount?: string
  location?: string
  caseDate?: string
  riskLevel?: string
  tags?: string[]
  process?: string[]
  prevention?: string[]
  warning?: string
  isActive?: boolean
  createdAt?: string
  updatedAt?: string
}

export interface FraudTip {
  id: number
  title: string
  category?: string
  description?: string
  icon?: string
  riskLevel?: string
  details?: string[]
  examples?: string[]
  sortOrder?: number
  isActive?: boolean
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

// ==================== 风险等级映射 ====================

export const RiskLevelMap: Record<string, { label: string; color: string }> = {
  critical: { label: '极高', color: 'red' },
  high: { label: '高', color: 'orange' },
  medium: { label: '中', color: 'gold' },
  low: { label: '低', color: 'green' }
}

// ==================== API 封装 ====================

export const antiFraudApi = {
  // ---------- 分类 ----------
  categoryList() {
    return request<FraudCategory[]>({ url: '/anti-fraud/categories' })
  },
  categoryDetail(id: number) {
    return request<FraudCategory>({ url: `/anti-fraud/categories/${id}` })
  },

  // ---------- 案例 ----------
  caseList(params?: { fraudType?: string; page?: number; size?: number }) {
    return request<PageResult<FraudCase>>({ url: '/anti-fraud/cases', params })
  },
  caseDetail(id: number) {
    return request<FraudCase>({ url: `/anti-fraud/cases/${id}` })
  },
  caseSearch(params: { keyword: string; page?: number; size?: number }) {
    return request<PageResult<FraudCase>>({ url: '/anti-fraud/search', params })
  },

  // ---------- 技巧 ----------
  tipList() {
    return request<FraudTip[]>({ url: '/anti-fraud/tips' })
  },
  tipDetail(id: number) {
    return request<FraudTip>({ url: `/anti-fraud/tips/${id}` })
  },

  // ==================== 管理员 CRUD ====================

  // ---------- 分类 ----------
  categoryCreate(data: Partial<FraudCategory>) {
    return request<FraudCategory>({ url: '/admin/anti-fraud/categories', method: 'POST', data })
  },
  categoryUpdate(id: number, data: Partial<FraudCategory>) {
    return request<FraudCategory>({ url: `/admin/anti-fraud/categories/${id}`, method: 'PUT', data })
  },
  categoryRemove(id: number) {
    return request<void>({ url: `/admin/anti-fraud/categories/${id}`, method: 'DELETE' })
  },

  // ---------- 案例 ----------
  caseCreate(data: Partial<FraudCase>) {
    return request<FraudCase>({ url: '/admin/anti-fraud/cases', method: 'POST', data })
  },
  caseUpdate(id: number, data: Partial<FraudCase>) {
    return request<FraudCase>({ url: `/admin/anti-fraud/cases/${id}`, method: 'PUT', data })
  },
  caseRemove(id: number) {
    return request<void>({ url: `/admin/anti-fraud/cases/${id}`, method: 'DELETE' })
  },

  // ---------- 技巧 ----------
  tipCreate(data: Partial<FraudTip>) {
    return request<FraudTip>({ url: '/admin/anti-fraud/tips', method: 'POST', data })
  },
  tipUpdate(id: number, data: Partial<FraudTip>) {
    return request<FraudTip>({ url: `/admin/anti-fraud/tips/${id}`, method: 'PUT', data })
  },
  tipRemove(id: number) {
    return request<void>({ url: `/admin/anti-fraud/tips/${id}`, method: 'DELETE' })
  }
}
