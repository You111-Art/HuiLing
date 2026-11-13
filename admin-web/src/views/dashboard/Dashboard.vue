<template>
  <div class="page-container">
    <a-row :gutter="[16, 16]">
      <a-col :xs="24" :sm="12" :md="8" :xl="4" v-for="card in cards" :key="card.key">
        <a-card :loading="loading" hoverable @click="card.to && $router.push(card.to)">
          <a-statistic :title="card.title" :value="card.value as any" />
          <div class="card-desc">{{ card.desc }}</div>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-top: 16px">
      <a-col :xs="24" :md="14">
        <a-card title="反馈状态分布">
          <div ref="pieRef" style="height: 320px" />
        </a-card>
      </a-col>
      <a-col :xs="24" :md="10">
        <a-card title="待处理事项">
          <a-list
            :data-source="todoItems"
            :loading="loading"
            :locale="{ emptyText: '暂无待处理' }"
          >
            <template #renderItem="{ item }">
              <a-list-item>
                <a-list-item-meta :title="item.title" :description="item.desc" />
                <template #actions>
                  <a @click="$router.push(item.to)">处理</a>
                </template>
              </a-list-item>
            </template>
          </a-list>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onBeforeUnmount, ref, nextTick } from 'vue'
import * as echarts from 'echarts'
import { request } from '@/api/request'
import { feedbackApi } from '@/api/feedback'
import { childrenAssistanceApi } from '@/api/childrenAssistance'
import { elderlyApi } from '@/api/elderly'
import { venueBookingApi } from '@/api/venueBooking'

const loading = ref(false)
const pieRef = ref<HTMLDivElement>()
let chartInstance: echarts.ECharts | null = null

const feedbackStats = ref<Record<string, number>>({})
const childrenStats = ref<Record<string, number>>({})
const pendingElderlyTotal = ref(0)
const pendingVenueTotal = ref(0)
const pendingInvestmentTotal = ref<number | null>(null)
let refreshTimer: ReturnType<typeof setInterval> | undefined
const investmentTo = '/investment?mode=consultations&status=PENDING' 

const cards = computed(() => [
  {
    key: 'investment-pending',
    title: '待回复投资咨询',
    value: pendingInvestmentTotal.value ?? '—',
    desc: pendingInvestmentTotal.value === null ? '暂未获取数据，请刷新重试' : '点击查看并回复投资者咨询',
    to: investmentTo
  },
  {
    key: 'feedback-pending',
    title: '待处理反馈',
    value: feedbackStats.value.pendingCount ?? 0,
    desc: '需要尽快处理',
    to: '/feedback'
  },
  {
    key: 'children-pending',
    title: '待审核儿童援助',
    value: childrenStats.value.pendingCount ?? 0,
    desc: '超期未审核会被重点标记',
    to: '/children-assistance'
  },
  {
    key: 'elderly-pending',
    title: '待确认养老预约',
    value: pendingElderlyTotal.value,
    desc: '按创建时间升序处理',
    to: '/elderly/appointments'
  },
  {
    key: 'venue-pending',
    title: '待确认场馆预订',
    value: pendingVenueTotal.value,
    desc: '及时响应用户',
    to: '/venue-booking'
  }
])

const todoItems = computed(() => {
  const list: { title: string; desc: string; to: string }[] = []
  if ((feedbackStats.value.pendingCount ?? 0) > 0) {
    list.push({
      title: `${feedbackStats.value.pendingCount} 条待处理反馈`,
      desc: '前往反馈管理进行处理',
      to: '/feedback'
    })
  }
  if ((childrenStats.value.pendingCount ?? 0) > 0) {
    list.push({
      title: `${childrenStats.value.pendingCount} 条待审核儿童援助`,
      desc: '及时审核以免超期',
      to: '/children-assistance'
    })
  }
  if (pendingElderlyTotal.value > 0) {
    list.push({
      title: `${pendingElderlyTotal.value} 条待确认养老预约`,
      desc: '确认后通知家属',
      to: '/elderly/appointments'
    })
  }
  if (pendingVenueTotal.value > 0) {
    list.push({
      title: `${pendingVenueTotal.value} 条待确认场馆预订`,
      desc: '点击前往处理',
      to: '/venue-booking'
    })
  }
  if ((pendingInvestmentTotal.value ?? 0) > 0) {
    list.unshift({ title: `${pendingInvestmentTotal.value} 条待回复投资咨询`, desc: '招商服务有咨询等待回复', to: investmentTo })
  }
  return list
})

async function loadAll() {
  if (loading.value) return
  loading.value = true
  try {
    const results = await Promise.allSettled([
      feedbackApi.statistics(),
      childrenAssistanceApi.statistics(),
      elderlyApi.pending({ page: 0, size: 1 }),
      venueBookingApi.all({ page: 0, size: 1, status: 'PENDING' }),
      request<{ status: string }[]>({ url: '/admin/investment/consultations' })
    ])

    pendingInvestmentTotal.value = results[4].status === 'fulfilled'
      ? results[4].value.filter(row => row.status === 'PENDING').length
      : null
    if (results[0].status === 'fulfilled') {
      feedbackStats.value = results[0].value as Record<string, number>
    }
    if (results[1].status === 'fulfilled') {
      childrenStats.value = results[1].value as Record<string, number>
    }
    if (results[2].status === 'fulfilled') {
      const v = results[2].value as { totalElements?: number }
      pendingElderlyTotal.value = v.totalElements ?? 0
    }
    if (results[3].status === 'fulfilled') {
      const v = results[3].value as { totalElements?: number }
      pendingVenueTotal.value = v.totalElements ?? 0
    }
  } finally {
    loading.value = false
    await nextTick()
    renderPie()
  }
}

function renderPie() {
  if (!pieRef.value) return
  chartInstance?.dispose()
  chartInstance = echarts.init(pieRef.value)
  const s = feedbackStats.value
  chartInstance.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { name: '待处理', value: s.pendingCount ?? 0 },
          { name: '处理中', value: s.processingCount ?? 0 },
          { name: '已解决', value: s.resolvedCount ?? 0 },
          { name: '已关闭', value: s.closedCount ?? 0 }
        ]
      }
    ]
  })
}

onMounted(() => {
  loadAll()
  refreshTimer = setInterval(() => { if (!document.hidden) loadAll() }, 30000)
  window.addEventListener('focus', loadAll)
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  clearInterval(refreshTimer)
  window.removeEventListener('focus', loadAll)
  chartInstance?.dispose()
  window.removeEventListener('resize', onResize)
})

function onResize() {
  chartInstance?.resize()
}
</script>

<style scoped lang="less">
.card-desc {
  margin-top: 8px;
  color: #999;
  font-size: 12px;
}
</style>
