import { request } from './request'
import type { PageResult } from './feedback'

export interface RecruitmentJob {
  id: number
  title: string
  category?: string
  jobType?: string
  location?: string
  salaryMin?: number
  salaryMax?: number
  urgent?: boolean
  verified?: boolean
  status: 'ACTIVE' | 'PAUSED' | 'CLOSED' | 'EXPIRED'
  publishTime?: string
  applyCount?: number
  viewCount?: number
  [key: string]: unknown
}

export interface JobApplication {
  id: number
  jobId: number
  jobTitle?: string
  applicantName: string
  applicantPhone: string
  applicantEmail?: string
  status: string
  resumeUrl?: string
  resumeFilePath?: string | null
  feedback?: string | null
  interviewTime?: string | null
  interviewLocation?: string | null
  introduction?: string
  createdAt?: string
  [key: string]: unknown
}

export const recruitmentApi = {
  jobs(params: Record<string, unknown>) {
    return request<PageResult<RecruitmentJob>>({ url: '/recruitment/jobs', params })
  },
  jobDetail(id: number) {
    return request<RecruitmentJob>({ url: `/recruitment/jobs/${id}` })
  },
  createJob(payload: Partial<RecruitmentJob>) {
    return request<RecruitmentJob>({
      url: '/recruitment/jobs',
      method: 'POST',
      data: payload
    })
  },
  applications(params: { page?: number; size?: number }) {
    return request<PageResult<JobApplication>>({
      url: '/recruitment/applications/my',
      params
    })
  },

  // ==================== 管理员接口 ====================

  /** 管理员：全量求职申请列表 */
  adminApplications(params?: { jobId?: number; status?: string; page?: number; size?: number }) {
    return request<PageResult<JobApplication>>({
      url: '/admin/recruitment/applications',
      params
    })
  },

  /** 管理员：更新求职申请状态 */
  updateApplicationStatus(
    id: number,
    payload: { status: string; feedback?: string; interviewLocation?: string; interviewTime?: string }
  ) {
    return request<JobApplication>({
      url: `/admin/recruitment/applications/${id}/status`,
      method: 'PUT',
      data: payload
    })
  }
}
