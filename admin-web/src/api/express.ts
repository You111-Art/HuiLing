import { request } from './request'

// ==================== 类型定义 ====================

export interface ExpressPackage {
  id: number
  userId?: number
  trackingNumber: string
  companyCode?: string
  companyName?: string
  senderName?: string
  senderPhone?: string
  senderAddress?: string
  receiverName?: string
  receiverPhone?: string
  receiverAddress?: string
  status: string
  statusText?: string
  currentLocation?: string
  estimatedDelivery?: string
  actualDelivery?: string
  weight?: number
  volume?: number
  freight?: number
  insuranceValue?: number
  signaturePerson?: string
  signatureTime?: string
  remark?: string
  lastUpdate?: string
  createdAt?: string
  updatedAt?: string
}

export interface ExpressTrack {
  id: number
  packageId?: number
  trackingNumber?: string
  trackTime?: string
  location?: string
  status?: string
  operator?: string
  phone?: string
  remark?: string
  createdAt?: string
}

export interface PageResult<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

// ==================== 状态映射 ====================

export const PackageStatusMap: Record<string, { label: string; color: string }> = {
  PENDING: { label: '待揽收', color: 'default' },
  PICKED_UP: { label: '已揽收', color: 'blue' },
  IN_TRANSIT: { label: '运输中', color: 'processing' },
  OUT_FOR_DELIVERY: { label: '派送中', color: 'purple' },
  DELIVERED: { label: '已签收', color: 'green' },
  EXCEPTION: { label: '异常', color: 'red' },
  RETURNED: { label: '已退回', color: 'orange' }
}

// ==================== API 封装 ====================

export const expressApi = {
  /**
   * 搜索包裹（公开接口，管理员可用此接口查全量数据）
   */
  search(params?: {
    keyword?: string
    companyCode?: string
    status?: string
    page?: number
    size?: number
  }) {
    return request<PageResult<ExpressPackage>>({ url: '/express/search', params })
  },

  /**
   * 按单号查询包裹（公开接口）
   */
  trackByNumber(trackingNumber: string) {
    return request<ExpressPackage>({ url: `/express/track/${trackingNumber}` })
  },

  /**
   * 按单号获取轨迹历史（公开接口）
   */
  trackHistory(trackingNumber: string) {
    return request<ExpressTrack[]>({ url: `/express/track/${trackingNumber}/history` })
  },

  // ==================== 管理员接口 ====================

  addTrack(payload: {
    packageId: number
    trackingNumber: string
    trackTime: string
    location?: string
    status: string
    operator?: string
    phone?: string
    remark?: string
    syncPackageStatus?: boolean
  }) {
    return request<ExpressTrack>({
      url: '/admin/express/tracks',
      method: 'POST',
      data: payload
    })
  },

  updateTrack(id: number, payload: Partial<ExpressTrack>) {
    return request<ExpressTrack>({
      url: `/admin/express/tracks/${id}`,
      method: 'PUT',
      data: payload
    })
  },

  removeTrack(id: number) {
    return request<void>({
      url: `/admin/express/tracks/${id}`,
      method: 'DELETE'
    })
  },

  updatePackageStatus(
    trackingNumber: string,
    payload: { status: string; statusText?: string; currentLocation?: string }
  ) {
    return request<ExpressPackage>({
      url: `/admin/express/packages/${trackingNumber}/status`,
      method: 'PUT',
      data: payload
    })
  }
}
