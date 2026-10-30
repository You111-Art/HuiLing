import { request } from './request'
import type { PageResult } from './feedback'

export interface ElderlyInstitution {
  id: number
  name?: string
  type?: string
  address?: string
  phone?: string
  status?: string
  totalBeds?: number
  availableBeds?: number
  medicalServices?: boolean
  rehabilitationServices?: boolean
  mealServices?: boolean
  entertainmentServices?: boolean
  [key: string]: unknown
}

export interface ElderlyAppointment {
  id: number
  userId: number
  appointmentNo?: string
  institutionId?: number
  institutionName?: string
  serviceType?: string
  appointmentDate?: string
  appointmentTime?: string
  status: 'PENDING' | 'CONFIRMED' | 'COMPLETED' | 'CANCELLED'
  // 申请人信息（后端字段名）
  applicantName?: string
  applicantPhone?: string
  applicantAddress?: string
  // 老人信息
  elderName?: string
  elderAge?: number
  elderGender?: string
  elderHealthStatus?: string
  // 其他
  remark?: string
  cancelReason?: string
  feedback?: string
  staffName?: string
  confirmTime?: string
  completeTime?: string
  cancelTime?: string
  createdAt?: string
  [key: string]: unknown
}

export const elderlyApi = {
  institutions(params: Record<string, unknown>) {
    return request<PageResult<ElderlyInstitution>>({
      url: '/elderly/institutions',
      params
    })
  },
  institutionDetail(id: number) {
    return request<ElderlyInstitution>({ url: `/elderly/institutions/${id}` })
  },
  userAppointments(params: Record<string, unknown>) {
    return request<PageResult<ElderlyAppointment>>({
      url: '/elderly/appointments',
      params
    })
  },
  appointmentsByDateRange(params: { startDate: string; endDate: string; page?: number; size?: number }) {
    return request<PageResult<ElderlyAppointment>>({
      url: '/elderly/appointments/by-date-range',
      params
    })
  },
  todayAppointments() {
    return request<ElderlyAppointment[]>({ url: '/elderly/appointments/today' })
  },
  pending(params: { page?: number; size?: number }) {
    return request<PageResult<ElderlyAppointment>>({
      url: '/admin/elderly/appointments/pending',
      params
    })
  },
  confirm(id: number) {
    return request<ElderlyAppointment>({
      url: `/admin/elderly/appointments/${id}/confirm`,
      method: 'PUT'
    })
  },
  complete(id: number, feedback?: string) {
    return request<ElderlyAppointment>({
      url: `/admin/elderly/appointments/${id}/complete`,
      method: 'PUT',
      params: { feedback }
    })
  },
  cancel(id: number, reason: string) {
    return request<ElderlyAppointment>({
      url: `/admin/elderly/appointments/${id}/cancel`,
      method: 'PUT',
      params: { reason }
    })
  }
}
