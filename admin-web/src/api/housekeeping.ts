import { request } from './request'

// ==================== 类型定义 ====================

export interface HousekeepingCompany {
  id: number
  name: string
  logo?: string
  contactPerson?: string
  phone?: string
  workTime?: string
  address?: string
  rating?: number
  orderCount?: number
  description?: string
  licenseNumber?: string
  establishedDate?: string
  staffCount?: number
  latitude?: number
  longitude?: number
  status: string
  verified?: boolean
  hourlyRate?: number
  serviceAreas?: string
  businessHours?: string
  minServiceHours?: number
  advanceBookingDays?: number
  createdAt?: string
  updatedAt?: string
}

export interface HousekeepingCategory {
  id: number
  name: string
  icon?: string
  description?: string
  basePrice?: number
  unit?: string
  sortOrder?: number
  status: string
  createdAt?: string
  updatedAt?: string
}

export interface HousekeepingStaff {
  id: number
  companyId?: number
  name: string
  avatar?: string
  phone?: string
  gender?: string
  age?: number
  experienceYears?: number
  specialties?: string
  certifications?: string
  rating?: number
  serviceCount?: number
  introduction?: string
  idCard?: string
  healthCertificate?: string
  backgroundCheck?: boolean
  status: string
  hourlyRate?: number
  availableHours?: string
  createdAt?: string
  updatedAt?: string
}

export interface HousekeepingBooking {
  id: number
  bookingNo?: string
  userId?: number
  companyId?: number
  serviceType?: string
  serviceDate?: string
  serviceTime?: string
  duration?: number
  contactName?: string
  contactPhone?: string
  serviceAddress?: string
  specialRequirements?: string
  estimatedPrice?: number
  actualPrice?: number
  totalFee?: number
  hourlyRate?: number
  urgent?: boolean
  urgentFee?: number
  status: string
  confirmTime?: string
  startTime?: string
  endTime?: string
  cancelTime?: string
  cancelReason?: string
  staffId?: number
  staffName?: string
  staffPhone?: string
  rating?: number
  feedback?: string
  paymentStatus?: string
  paymentTime?: string
  createdAt?: string
  updatedAt?: string
  // 关联对象（后端 lazy 加载，可能为 null）
  user?: { id: number; nickname?: string; phone?: string; realName?: string }
  company?: { id: number; name?: string }
  staff?: { id: number; name?: string }
}

export interface PageResult<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

// ==================== API 封装 ====================

export const housekeepingApi = {
  // ---------- 公司 ----------
  companyList(params?: { keyword?: string; status?: string; page?: number; size?: number }) {
    return request<PageResult<HousekeepingCompany>>({ url: '/housekeeping/companies', params })
  },
  companyDetail(id: number) {
    return request<HousekeepingCompany>({ url: `/housekeeping/companies/${id}` })
  },
  companyVerified(params?: { page?: number; size?: number }) {
    return request<PageResult<HousekeepingCompany>>({ url: '/housekeeping/companies/verified', params })
  },

  // ---------- 分类 ----------
  categoryList() {
    return request<HousekeepingCategory[]>({ url: '/housekeeping/categories' })
  },
  /** 管理员：全量分类列表（含禁用） */
  adminCategoryList() {
    return request<HousekeepingCategory[]>({ url: '/admin/housekeeping/categories' })
  },
  categoryDetail(id: number) {
    return request<HousekeepingCategory>({ url: `/housekeeping/categories/${id}` })
  },

  // ---------- 人员 ----------
  staffList(params?: {
    companyId?: number
    keyword?: string
    gender?: string
    minRating?: number
    page?: number
    size?: number
  }) {
    return request<PageResult<HousekeepingStaff>>({ url: '/housekeeping/staff', params })
  },
  staffDetail(id: number) {
    return request<HousekeepingStaff>({ url: `/housekeeping/staff/${id}` })
  },

  // ---------- 预约（用户视角，管理员以当前登录用户身份查询） ----------
  // 注意：后端 /housekeeping/bookings 需要 JWT 中的 userId，管理员只能查到自己的预约
  // 真正的全量预约列表需后端补充 /admin/housekeeping/bookings
  bookingList(params?: { status?: string; page?: number; size?: number }) {
    return request<PageResult<HousekeepingBooking>>({ url: '/housekeeping/bookings', params })
  },
  bookingDetail(id: number) {
    return request<HousekeepingBooking>({ url: `/housekeeping/bookings/${id}` })
  },
  bookingCancel(id: number, reason?: string) {
    return request<HousekeepingBooking>({
      url: `/housekeeping/bookings/${id}/cancel`,
      method: 'PUT',
      params: { reason }
    })
  },

  // ==================== 管理员 CRUD ====================

  // ---------- 公司 ----------
  adminCompanyList(params?: { keyword?: string; status?: string; page?: number; size?: number }) {
    return request<PageResult<HousekeepingCompany>>({ url: '/admin/housekeeping/companies', params })
  },
  companyCreate(data: Partial<HousekeepingCompany>) {
    return request<HousekeepingCompany>({ url: '/admin/housekeeping/companies', method: 'POST', data })
  },
  companyUpdate(id: number, data: Partial<HousekeepingCompany>) {
    return request<HousekeepingCompany>({ url: `/admin/housekeeping/companies/${id}`, method: 'PUT', data })
  },
  companyRemove(id: number) {
    return request<void>({ url: `/admin/housekeeping/companies/${id}`, method: 'DELETE' })
  },

  // ---------- 分类 ----------
  categoryCreate(data: Partial<HousekeepingCategory>) {
    return request<HousekeepingCategory>({ url: '/admin/housekeeping/categories', method: 'POST', data })
  },
  categoryUpdate(id: number, data: Partial<HousekeepingCategory>) {
    return request<HousekeepingCategory>({ url: `/admin/housekeeping/categories/${id}`, method: 'PUT', data })
  },
  categoryRemove(id: number) {
    return request<void>({ url: `/admin/housekeeping/categories/${id}`, method: 'DELETE' })
  },

  // ---------- 人员 ----------
  staffCreate(data: Partial<HousekeepingStaff>) {
    return request<HousekeepingStaff>({ url: '/admin/housekeeping/staff', method: 'POST', data })
  },
  staffUpdate(id: number, data: Partial<HousekeepingStaff>) {
    return request<HousekeepingStaff>({ url: `/admin/housekeeping/staff/${id}`, method: 'PUT', data })
  },
  staffRemove(id: number) {
    return request<void>({ url: `/admin/housekeeping/staff/${id}`, method: 'DELETE' })
  },

  // ---------- 全量预约（管理员视角） ----------
  adminBookingList(params?: { status?: string; page?: number; size?: number }) {
    return request<PageResult<HousekeepingBooking>>({ url: '/admin/housekeeping/bookings', params })
  },

  /** 管理员取消预约（跳过用户权限校验） */
  adminBookingCancel(id: number, reason = '管理员取消') {
    return request<HousekeepingBooking>({
      url: `/admin/housekeeping/bookings/${id}/cancel`,
      method: 'PUT',
      params: { reason }
    })
  },

  /** 管理员确认预约并分配服务人员 */
  adminBookingConfirm(id: number, staffId: number) {
    return request<HousekeepingBooking>({
      url: `/admin/housekeeping/bookings/${id}/confirm`,
      method: 'PUT',
      params: { staffId }
    })
  }
}
