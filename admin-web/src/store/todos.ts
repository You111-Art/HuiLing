import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { request } from '@/api/request'

const definitions = [
  { key: 'investmentConsultations', label: '待回复投资咨询', path: '/investment', query: { mode: 'consultations', status: 'PENDING' } },
  { key: 'feedback', label: '待处理反馈', path: '/feedback', query: { tab: 'pending' } },
  { key: 'children', label: '待审核儿童援助', path: '/children-assistance', query: { tab: 'pending' } },
  { key: 'elderly', label: '待确认养老预约', path: '/elderly/appointments', query: {} },
  { key: 'venue', label: '待确认场馆预订', path: '/venue-booking', query: { status: 'PENDING' } },
  { key: 'housekeeping', label: '待确认家政预约', path: '/housekeeping/bookings', query: { status: 'PENDING' } },
  { key: 'recruitment', label: '待回复求职申请', path: '/recruitment/applications', query: { status: 'PENDING' } },
  { key: 'insurance', label: '待审核保险理赔', path: '/insurance/claims', query: { pending: 'true' } },
  { key: 'investmentArticles', label: '待审核招商信息', path: '/investment', query: { mode: 'articles', status: 'PENDING' } },
  { key: 'industryDispatch', label: '待调度农机申请', path: '/industry', query: { kind: '农机调度', state: '待调度' } },
  { key: 'adminAccounts', label: '待审批管理员账号', path: '/admin-accounts', query: { status: 'PENDING' } }
] as const

type TodoKey = typeof definitions[number]['key']

interface TodoSummary {
  counts: Partial<Record<TodoKey, number | null>>
  feedbackStatuses: Record<string, number> | null
}

export const useTodoStore = defineStore('todos', () => {
  const summary = ref<TodoSummary | null>(null)
  const loading = ref(false)
  const failed = ref(false)
  let revision = 0

  const items = computed(() => definitions
    .filter(item => item.key !== 'adminAccounts' || summary.value?.counts.adminAccounts !== undefined)
    .map(item => ({ ...item, count: summary.value?.counts[item.key] ?? null })))
  const feedbackStatuses = computed(() => summary.value?.feedbackStatuses ?? null)
  const pendingItems = computed(() => items.value.filter(item => item.count !== null && item.count > 0))
  const partial = computed(() => !!summary.value && items.value.some(item => item.count === null))

  async function refresh(afterChange = false) {
    if (loading.value && !afterChange) return
    const current = ++revision
    loading.value = true
    try {
      const result = await request<TodoSummary>({ url: '/admin/dashboard/todos', silent: true })
      if (current !== revision) return
      summary.value = result
      failed.value = false
    } catch {
      if (current !== revision) return
      summary.value = null
      failed.value = true
    } finally {
      if (current === revision) loading.value = false
    }
  }

  function reset() {
    revision++
    summary.value = null
    loading.value = false
    failed.value = false
  }

  return { items, pendingItems, feedbackStatuses, partial, loading, failed, refresh, reset }
})
