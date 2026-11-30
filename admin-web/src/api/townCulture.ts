import { request } from './request'

// ==================== 类型定义 ====================

export interface Town {
  id: number
  name: string
  shortDesc?: string
  description?: string
  image?: string
  images?: string[]
  area?: number
  population?: number
  industry?: string
  features?: string[]
  attractions?: string[]
  specialties?: string[]
  location?: string
  coordinates?: string
  contactPhone?: string
  contactAddress?: string
  status: string
  statusDesc?: string
  sortOrder?: number
  viewCount?: number
  createdAt?: string
  updatedAt?: string
}

export interface Attraction {
  id: number
  townId?: number
  townName?: string
  name: string
  shortDesc?: string
  description?: string
  image?: string
  images?: string[]
  location?: string
  coordinates?: string
  type?: string
  rating?: number
  openTime?: string
  ticket?: string
  features?: string[]
  bestSeason?: string
  facilities?: string[]
  contactPhone?: string
  website?: string
  status: string
  statusDesc?: string
  sortOrder?: number
  viewCount?: number
  createdAt?: string
  updatedAt?: string
}

export interface Specialty {
  id: number
  townId?: number
  townName?: string
  name: string
  shortDesc?: string
  description?: string
  image?: string
  images?: string[]
  origin?: string
  category?: string
  price?: string
  features?: string[]
  season?: string
  certification?: string[]
  nutritionalValue?: string
  storageMethod?: string
  productionProcess?: string
  contactPhone?: string
  purchaseChannels?: string[]
  status: string
  statusDesc?: string
  sortOrder?: number
  viewCount?: number
  salesCount?: number
  createdAt?: string
  updatedAt?: string
}

export interface TownCultureBanner {
  id: number
  title?: string
  subtitle?: string
  image?: string
  linkType?: string
  linkTypeDesc?: string
  targetId?: number
  externalUrl?: string
  description?: string
  backgroundColor?: string
  textColor?: string
  position?: string
  positionDesc?: string
  status: string
  statusDesc?: string
  sortOrder?: number
  startTime?: string
  endTime?: string
  clickCount?: number
  createdBy?: string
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

// ==================== API 封装 ====================

export const townCultureApi = {
  pageSettings() {
    return request<Record<string, string>>({ url: '/town-culture/page-settings' })
  },
  saveSettings(data: Record<string, string>) {
    return request({ url: '/admin/town-culture/page-settings', method: 'PUT', data })
  },
  // ---------- 乡镇 ----------
  townList(params?: { page?: number; size?: number }) {
    return request<PageResult<Town>>({ url: '/town-culture/towns/page', params })
  },
  townAll() {
    return request<Town[]>({ url: '/admin/town-culture/towns/all' })
  },
  townDetail(id: number) {
    return request<Town>({ url: `/town-culture/towns/${id}` })
  },

  // ---------- 景点 ----------
  attractionList(params?: { page?: number; size?: number }) {
    return request<PageResult<Attraction>>({ url: '/town-culture/attractions/page', params })
  },
  attractionAll() {
    return request<Attraction[]>({ url: '/admin/town-culture/attractions/all' })
  },
  attractionDetail(id: number) {
    return request<Attraction>({ url: `/town-culture/attractions/${id}` })
  },
  attractionsByTown(townId: number) {
    return request<Attraction[]>({ url: `/town-culture/attractions/town/${townId}` })
  },
  attractionsByType(type: string) {
    return request<Attraction[]>({ url: `/town-culture/attractions/type/${type}` })
  },

  // ---------- 特产 ----------
  specialtyList(params?: { page?: number; size?: number }) {
    return request<PageResult<Specialty>>({ url: '/town-culture/specialties/page', params })
  },
  specialtyAll() {
    return request<Specialty[]>({ url: '/admin/town-culture/specialties/all' })
  },
  specialtyDetail(id: number) {
    return request<Specialty>({ url: `/town-culture/specialties/${id}` })
  },
  specialtiesByTown(townId: number) {
    return request<Specialty[]>({ url: `/town-culture/specialties/town/${townId}` })
  },
  specialtiesByCategory(category: string) {
    return request<Specialty[]>({ url: `/town-culture/specialties/category/${category}` })
  },

  // ---------- 文化轮播图 ----------
  bannerList() {
    return request<TownCultureBanner[]>({ url: '/admin/town-culture/banners/all' })
  },
  bannerActive() {
    return request<TownCultureBanner[]>({ url: '/town-culture/banners/active' })
  },
  bannerDetail(id: number) {
    return request<TownCultureBanner>({ url: `/town-culture/banners/${id}` })
  },

  // ==================== 管理员 CRUD ====================

  // ---------- 乡镇 ----------
  townCreate(data: Partial<Town>) {
    return request<Town>({ url: '/admin/town-culture/towns', method: 'POST', data })
  },
  townUpdate(id: number, data: Partial<Town>) {
    return request<Town>({ url: `/admin/town-culture/towns/${id}`, method: 'PUT', data })
  },
  townRemove(id: number) {
    return request<void>({ url: `/admin/town-culture/towns/${id}`, method: 'DELETE' })
  },

  // ---------- 景点 ----------
  attractionCreate(data: Partial<Attraction>) {
    return request<Attraction>({ url: '/admin/town-culture/attractions', method: 'POST', data })
  },
  attractionUpdate(id: number, data: Partial<Attraction>) {
    return request<Attraction>({ url: `/admin/town-culture/attractions/${id}`, method: 'PUT', data })
  },
  attractionRemove(id: number) {
    return request<void>({ url: `/admin/town-culture/attractions/${id}`, method: 'DELETE' })
  },

  // ---------- 特产 ----------
  specialtyCreate(data: Partial<Specialty>) {
    return request<Specialty>({ url: '/admin/town-culture/specialties', method: 'POST', data })
  },
  specialtyUpdate(id: number, data: Partial<Specialty>) {
    return request<Specialty>({ url: `/admin/town-culture/specialties/${id}`, method: 'PUT', data })
  },
  specialtyRemove(id: number) {
    return request<void>({ url: `/admin/town-culture/specialties/${id}`, method: 'DELETE' })
  },

  // ---------- 文化轮播图 ----------
  bannerCreate(data: Partial<TownCultureBanner>) {
    return request<TownCultureBanner>({ url: '/admin/town-culture/banners', method: 'POST', data })
  },
  bannerUpdate(id: number, data: Partial<TownCultureBanner>) {
    return request<TownCultureBanner>({ url: `/admin/town-culture/banners/${id}`, method: 'PUT', data })
  },
  bannerRemove(id: number) {
    return request<void>({ url: `/admin/town-culture/banners/${id}`, method: 'DELETE' })
  }
}
