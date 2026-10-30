<template>
  <a-tag :color="resolved.color">{{ resolved.label }}</a-tag>
</template>

<!--
  StatusTag — 统一渲染业务枚举状态标签。

  用法：
    <StatusTag type="feedbackStatus" :value="record.status" />
    <StatusTag type="venueBooking" :value="record.status" />

  支持的 type：
    newsStatus | childrenApplication | elderlyAppointment | insuranceCategory
    recruitmentJob | venueBooking | feedbackStatus | feedbackPriority | feedbackType
    housekeepingBooking | expressPackage | riskLevel
-->

<script setup lang="ts">
import { computed } from 'vue'
import {
  NewsStatusMap,
  ChildrenApplicationStatusMap,
  ElderlyAppointmentStatusMap,
  InsuranceCategoryMap,
  RecruitmentJobStatusMap,
  VenueBookingStatusMap,
  FeedbackTypeMap,
  FeedbackStatusMap,
  FeedbackPriorityMap
} from '@/utils/enum'

// 补充其他模块的枚举（在 enum.ts 中尚未定义的）
const HousekeepingBookingStatusMap: Record<string, { label: string; color: string }> = {
  PENDING: { label: '待确认', color: 'blue' },
  CONFIRMED: { label: '已确认', color: 'processing' },
  IN_SERVICE: { label: '服务中', color: 'purple' },
  COMPLETED: { label: '已完成', color: 'green' },
  CANCELLED: { label: '已取消', color: 'default' }
}

const ExpressPackageStatusMap: Record<string, { label: string; color: string }> = {
  PENDING: { label: '待揽收', color: 'default' },
  PICKED_UP: { label: '已揽收', color: 'blue' },
  IN_TRANSIT: { label: '运输中', color: 'processing' },
  OUT_FOR_DELIVERY: { label: '派送中', color: 'purple' },
  DELIVERED: { label: '已签收', color: 'green' },
  EXCEPTION: { label: '异常', color: 'red' },
  RETURNED: { label: '已退回', color: 'orange' }
}

const RiskLevelMap: Record<string, { label: string; color: string }> = {
  critical: { label: '极高', color: 'red' },
  high: { label: '高', color: 'orange' },
  medium: { label: '中', color: 'gold' },
  low: { label: '低', color: 'green' }
}

// 将 InsuranceCategoryMap（string 值）转为统一格式
const InsuranceCategoryTagMap: Record<string, { label: string; color: string }> = Object.fromEntries(
  Object.entries(InsuranceCategoryMap).map(([k, v]) => [k, { label: v, color: 'blue' }])
)

// 将 FeedbackTypeMap（string 值）转为统一格式
const FeedbackTypeTagMap: Record<string, { label: string; color: string }> = {
  SUGGESTION: { label: '建议', color: 'blue' },
  BUG: { label: '问题反馈', color: 'red' },
  COMPLAINT: { label: '投诉', color: 'orange' },
  OTHER: { label: '其他', color: 'default' }
}

type StatusType =
  | 'newsStatus'
  | 'childrenApplication'
  | 'elderlyAppointment'
  | 'insuranceCategory'
  | 'recruitmentJob'
  | 'venueBooking'
  | 'feedbackStatus'
  | 'feedbackPriority'
  | 'feedbackType'
  | 'housekeepingBooking'
  | 'expressPackage'
  | 'riskLevel'

const MAP: Record<StatusType, Record<string, { label: string; color: string }>> = {
  newsStatus: NewsStatusMap,
  childrenApplication: ChildrenApplicationStatusMap,
  elderlyAppointment: ElderlyAppointmentStatusMap,
  insuranceCategory: InsuranceCategoryTagMap,
  recruitmentJob: RecruitmentJobStatusMap,
  venueBooking: VenueBookingStatusMap,
  feedbackStatus: FeedbackStatusMap,
  feedbackPriority: FeedbackPriorityMap,
  feedbackType: FeedbackTypeTagMap,
  housekeepingBooking: HousekeepingBookingStatusMap,
  expressPackage: ExpressPackageStatusMap,
  riskLevel: RiskLevelMap
}

const props = withDefaults(
  defineProps<{
    type: StatusType
    value?: string | null
    /** 找不到映射时的兜底文本，默认显示原始 value */
    fallback?: string
  }>(),
  { value: undefined, fallback: undefined }
)

const resolved = computed<{ label: string; color: string }>(() => {
  const map = MAP[props.type]
  if (!map || !props.value) {
    return { label: props.fallback ?? props.value ?? '—', color: 'default' }
  }
  return map[props.value] ?? { label: props.fallback ?? props.value, color: 'default' }
})
</script>
