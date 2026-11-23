<template>
  <div class="page-container">
    <a-row :gutter="[16, 16]">
      <a-col :xs="24" :sm="12" :md="8" :xl="4" v-for="card in cards" :key="card.key">
        <a-card
          :loading="todos.loading && card.count === null"
          hoverable
          @click="$router.push({ path: card.path, query: card.query })"
        >
          <a-statistic :title="card.label" :value="card.count ?? '—'" />
          <div class="card-desc">{{ card.count === null ? '暂未获取数据' : card.description }}</div>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-top: 16px">
      <a-col :xs="24" :md="14">
        <a-card title="反馈状态分布">
          <div v-show="todos.feedbackStatuses !== null" ref="pieRef" style="height: 320px" />
          <div v-if="todos.feedbackStatuses === null" class="chart-placeholder">
            <a-spin v-if="todos.loading" />
            <span v-else>反馈统计暂不可用</span>
          </div>
        </a-card>
      </a-col>
      <a-col :xs="24" :md="10">
        <a-card title="待处理事项">
          <template v-if="todos.failed || todos.partial" #extra>
            <a-button type="link" size="small" :loading="todos.loading" @click="todos.refresh()">刷新</a-button>
          </template>
          <a-list
            :data-source="todoItems"
            :loading="todos.loading && !todoItems.length"
            :locale="{ emptyText: todos.failed || todos.partial ? '待处理事项统计暂不可用' : '暂无待处理' }"
          >
            <template #renderItem="{ item }">
              <a-list-item :key="item.key">
                <a-list-item-meta
                  :title="`${item.count} 条${item.label}`"
                  :description="item.description"
                />
                <template #actions>
                  <router-link :to="{ path: item.path, query: item.query }">处理</router-link>
                </template>
              </a-list-item>
            </template>
            <template v-if="todos.partial && todoItems.length" #footer>
              <span class="card-desc">部分事项暂无法统计</span>
            </template>
          </a-list>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onBeforeUnmount, ref, watchPostEffect } from 'vue'
import { init, use, type EChartsType } from 'echarts/core'
import { PieChart } from 'echarts/charts'
import { LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { useTodoStore } from '@/store/todos'
import { FeedbackStatusMap } from '@/utils/enum'

const todos = useTodoStore()
type TodoKey = typeof todos.items[number]['key']

const cardDescriptions: Partial<Record<TodoKey, string>> = {
  investmentConsultations: '点击查看并回复投资者咨询',
  feedback: '需要尽快处理',
  children: '超期未审核会被重点标记',
  elderly: '按创建时间升序处理',
  venue: '及时响应用户'
}

const todoDescriptions: Partial<Record<TodoKey, string>> = {
  investmentConsultations: '招商服务有咨询等待回复',
  feedback: '前往反馈管理进行处理',
  children: '及时审核以免超期',
  elderly: '确认后通知家属',
  venue: '点击前往处理'
}

const cards = computed(() => todos.items.flatMap(item => {
  const description = cardDescriptions[item.key]
  return description ? [{ ...item, description }] : []
}))
const todoItems = computed(() => todos.pendingItems.map(item => ({
  ...item,
  description: todoDescriptions[item.key]
})))

const pieRef = ref<HTMLDivElement>()
let chart: EChartsType | undefined
let observer: ResizeObserver | undefined
let refreshTimer: ReturnType<typeof setInterval> | undefined

watchPostEffect(() => {
  if (!pieRef.value || todos.feedbackStatuses === null) return
  if (!chart) {
    const element = pieRef.value
    use([PieChart, LegendComponent, TooltipComponent, CanvasRenderer])
    chart = init(element)
    observer = new ResizeObserver(() => chart?.resize())
    observer.observe(element)
  }
  const statuses = todos.feedbackStatuses
  const data = Object.entries(FeedbackStatusMap).map(([status, { label }]) => ({
    name: label,
    value: statuses[status] ?? 0
  }))
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{ type: 'pie', radius: ['40%', '70%'], stillShowZeroSum: false, data }]
  })
})

function refreshWhenVisible() {
  if (!document.hidden) void todos.refresh()
}

onMounted(() => {
  void todos.refresh()
  refreshTimer = setInterval(refreshWhenVisible, 30_000)
  window.addEventListener('focus', refreshWhenVisible)
  document.addEventListener('visibilitychange', refreshWhenVisible)
})

onBeforeUnmount(() => {
  clearInterval(refreshTimer)
  window.removeEventListener('focus', refreshWhenVisible)
  document.removeEventListener('visibilitychange', refreshWhenVisible)
  observer?.disconnect()
  chart?.dispose()
})
</script>

<style scoped lang="less">
.card-desc {
  margin-top: 8px;
  color: #999;
  font-size: 12px;
}
.chart-placeholder {
  height: 320px;
  display: grid;
  place-items: center;
  color: #999;
}
</style>
