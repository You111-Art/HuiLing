import { request } from './request'
import type { PageResult } from './feedback'

export interface VenueBooking {
  id: number
  bookingNumber: string
  venueName: string
  bookingDate: string
  timeSlot: string
  contactName?: string
  contactPhone?: string
  peopleCount?: number
  status: 'PENDING' | 'CONFIRMED' | 'CANCELLED' | 'COMPLETED'
  createdAt?: string
  [key: string]: unknown
}

export const venueBookingApi = {
  all(params: { page?: number; size?: number; status?: string }) {
    return request<PageResult<VenueBooking>>({
      url: '/venue-booking/admin/bookings',
      params
    })
  },
  detail(bookingNumber: string) {
    return request<VenueBooking>({ url: `/venue-booking/bookings/${bookingNumber}` })
  },
  confirm(bookingNumber: string) {
    return request<VenueBooking>({
      url: `/venue-booking/bookings/${bookingNumber}/confirm`,
      method: 'PUT'
    })
  },
  cancel(bookingNumber: string) {
    return request<VenueBooking>({
      url: `/venue-booking/bookings/${bookingNumber}/cancel`,
      method: 'PUT'
    })
  }
}
