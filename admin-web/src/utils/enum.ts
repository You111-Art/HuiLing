// 业务枚举及中文映射。对应 requirements.md 中的各实体枚举。

export const NewsStatusMap: Record<string, { label: string; color: string }> = {
  DRAFT: { label: '草稿', color: 'default' },
  PUBLISHED: { label: '已发布', color: 'green' },
  ARCHIVED: { label: '已归档', color: 'orange' }
}

export const ChildrenApplicationStatusMap: Record<string, { label: string; color: string }> = {
  PENDING: { label: '待审核', color: 'blue' },
  REVIEWING: { label: '审核中', color: 'processing' },
  APPROVED: { label: '已批准', color: 'green' },
  REJECTED: { label: '已拒绝', color: 'red' }
}

export const ElderlyAppointmentStatusMap: Record<string, { label: string; color: string }> = {
  PENDING: { label: '待确认', color: 'blue' },
  CONFIRMED: { label: '已确认', color: 'processing' },
  COMPLETED: { label: '已完成', color: 'green' },
  CANCELLED: { label: '已取消', color: 'default' }
}

export const InsuranceCategoryMap: Record<string, string> = {
  CROP: '农作物',
  LIVESTOCK: '牲畜',
  EQUIPMENT: '设备',
  COMPREHENSIVE: '综合'
}

export const RecruitmentJobStatusMap: Record<string, { label: string; color: string }> = {
  ACTIVE: { label: '招聘中', color: 'green' },
  PAUSED: { label: '已暂停', color: 'orange' },
  CLOSED: { label: '已关闭', color: 'default' },
  EXPIRED: { label: '已过期', color: 'red' }
}

export const VenueBookingStatusMap: Record<string, { label: string; color: string }> = {
  PENDING: { label: '待确认', color: 'blue' },
  CONFIRMED: { label: '已确认', color: 'green' },
  CANCELLED: { label: '已取消', color: 'default' },
  COMPLETED: { label: '已完成', color: 'processing' }
}

export const FeedbackTypeMap: Record<string, string> = {
  SUGGESTION: '建议',
  BUG: '问题反馈',
  COMPLAINT: '投诉',
  OTHER: '其他'
}

export const FeedbackStatusMap: Record<string, { label: string; color: string }> = {
  PENDING: { label: '待处理', color: 'blue' },
  PROCESSING: { label: '处理中', color: 'processing' },
  RESOLVED: { label: '已解决', color: 'green' },
  CLOSED: { label: '已关闭', color: 'default' }
}

export const FeedbackPriorityMap: Record<string, { label: string; color: string }> = {
  LOW: { label: '低', color: 'default' },
  MEDIUM: { label: '中', color: 'blue' },
  HIGH: { label: '高', color: 'orange' },
  URGENT: { label: '紧急', color: 'red' }
}
