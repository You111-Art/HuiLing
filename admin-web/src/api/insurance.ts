import { request } from './request'
import type { PageResult } from './feedback'

export interface InsuranceProduct {
  id: number
  name: string
  category: 'CROP' | 'LIVESTOCK' | 'EQUIPMENT' | 'COMPREHENSIVE'
  description?: string
  image?: string | null
  coverageAmount?: number
  premium?: number
  sortOrder?: number
  [key: string]: unknown
}

export interface InsurancePolicy {
  id: number
  policyNumber: string
  userId: number
  productId: number
  productName?: string
  startDate?: string
  endDate?: string
  status?: string
  premium?: number
  createdAt?: string
  [key: string]: unknown
}

export interface InsuranceClaim {
  id: number
  policyId: number
  userId: number
  claimNumber: string
  status: string
  lossAmountEstimated?: number
  payoutAmount?: number
  lossDescription?: string
  auditNotes?: string
  createdAt?: string
  [key: string]: unknown
}

export const insuranceApi = {
  products(params: { category?: string; page?: number; size?: number }) {
    return request<PageResult<InsuranceProduct>>({ url: '/insurance/products', params })
  },
  productDetail(id: number) {
    return request<InsuranceProduct>({ url: `/insurance/products/${id}` })
  },
  policies(params: { userId: number; page?: number; size?: number }) {
    return request<PageResult<InsurancePolicy>>({ url: '/insurance/policies', params })
  },
  policyDetail(id: number) {
    return request<Record<string, unknown>>({ url: `/insurance/policies/${id}` })
  },
  adminClaims(params: { userId?: number; pending?: boolean; page?: number; size?: number }) {
    return request<PageResult<InsuranceClaim>>({ url: '/admin/insurance/claims', params })
  },
  updateClaimStatus(
    id: number,
    payload: { status: string; payoutAmount?: number; auditNotes?: string }
  ) {
    return request<void>({
      url: `/admin/insurance/claims/${id}/status`,
      method: 'PUT',
      data: payload
    })
  },

  // ==================== 管理员产品 CRUD ====================
  productCreate(data: Partial<InsuranceProduct>) {
    return request<InsuranceProduct>({
      url: '/admin/insurance/products',
      method: 'POST',
      data
    })
  },
  productUpdate(id: number, data: Partial<InsuranceProduct>) {
    return request<InsuranceProduct>({
      url: `/admin/insurance/products/${id}`,
      method: 'PUT',
      data
    })
  },
  productRemove(id: number) {
    return request<void>({
      url: `/admin/insurance/products/${id}`,
      method: 'DELETE'
    })
  }
}
