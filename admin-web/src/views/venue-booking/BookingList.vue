<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-select
          v-model:value="status"
          placeholder="状态"
          style="width: 140px"
          allow-clear
          @change="fetch"
        >
          <a-select-option v-for="(v, k) in VenueBookingStatusMap" :key="k" :value="k">
            {{ v.label }}
          </a-select-option>
        </a-select>
      </div>
      <a-button @click="fetch">
        <template #icon><ReloadOutlined /></template>
        刷新
      </a-button>
    </div>

    <a-table
      :columns="columns"
      :data-source="list"
      :loading="loading"
      :pagination="pagination"
      row-key="id"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'status'">
          <a-tag :color="VenueBookingStatusMap[record.status]?.color">
            {{ VenueBookingStatusMap[record.status]?.label }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'createdAt'">
          {{ formatDateTime(record.createdAt) }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a
              v-if="record.status === 'PENDING'"
              style="color: #1677ff"
              @click="onConfirm(record)"
            >
              确认
            </a>
            <a-popconfirm title="确认取消该预订？" @confirm="onCancel(record)">
              <a
                v-if="['PENDING', 'CONFIRMED'].includes(record.status)"
                style="color: #ff4d4f"
              >
                取消
              </a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useTodoStore } from '@/store/todos'
import { message } from 'ant-design-vue'
import { ReloadOutlined } from '@ant-design/icons-vue'
import { venueBookingApi, type VenueBooking } from '@/api/venueBooking'
import { VenueBookingStatusMap } from '@/utils/enum'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const list = ref<VenueBooking[]>([])
const route = useRoute()
const todos = useTodoStore()
const status = ref<string | undefined>(route.query.status === 'PENDING' ? 'PENDING' : undefined)

const pagination = reactive({
  current: 1,
  pageSize: 20,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const columns = computed(() => [
  { title: '编号', dataIndex: 'bookingNumber', key: 'bookingNumber', width: 200 },
  { title: '场馆', dataIndex: 'venueName', key: 'venueName' },
  { title: '日期', dataIndex: 'bookingDate', key: 'bookingDate', width: 120 },
  { title: '时段', dataIndex: 'timeSlot', key: 'timeSlot', width: 140 },
  { title: '电话', dataIndex: 'phone', key: 'phone', width: 130 },
  { title: '人数', dataIndex: 'peopleCount', key: 'peopleCount', width: 70 },
  { title: '状态', key: 'status', width: 110 },
  { title: '创建时间', key: 'createdAt', width: 170 },
  { title: '操作', key: 'action', width: 160, fixed: 'right' as const }
])

async function fetch() {
  loading.value = true
  try {
    const res = await venueBookingApi.all({
      page: pagination.current - 1,
      size: pagination.pageSize,
      status: status.value
    })
    list.value = res.content
    pagination.total = res.totalElements
  } finally {
    loading.value = false
  }
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  fetch()
}

async function onConfirm(row: VenueBooking) {
  await venueBookingApi.confirm(row.bookingNumber)
  void todos.refresh(true)
  message.success('已确认')
  fetch()
}

async function onCancel(row: VenueBooking) {
  await venueBookingApi.cancel(row.bookingNumber)
  void todos.refresh(true)
  message.success('已取消')
  fetch()
}

onMounted(fetch)
</script>
