<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-select
          v-model:value="query.status"
          placeholder="预约状态"
          style="width: 130px"
          allow-clear
          @change="fetchList"
        >
          <a-select-option v-for="(v, k) in BookingStatusMap" :key="k" :value="k">
            {{ v.label }}
          </a-select-option>
        </a-select>
        <a-button @click="resetQuery">重置</a-button>
      </div>
      <a-button :loading="loading" @click="fetchList">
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
      :scroll="{ x: 1100 }"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'bookingNo'">
          <span style="font-family: monospace; font-size: 12px">{{ record.bookingNo }}</span>
        </template>
        <template v-else-if="column.key === 'serviceDate'">
          {{ record.serviceDate }} {{ record.serviceTime }}
        </template>
        <template v-else-if="column.key === 'totalFee'">
          <span style="color: #f5222d; font-weight: 500">
            ¥{{ record.totalFee ?? record.estimatedPrice ?? '—' }}
          </span>
        </template>
        <template v-else-if="column.key === 'staffName'">
          <span v-if="record.staffName" style="color: #1677ff">{{ record.staffName }}</span>
          <span v-else class="text-gray">待分配</span>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="BookingStatusMap[record.status]?.color">
            {{ BookingStatusMap[record.status]?.label || record.status }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'paymentStatus'">
          <a-tag :color="PaymentStatusMap[record.paymentStatus]?.color">
            {{ PaymentStatusMap[record.paymentStatus]?.label || record.paymentStatus }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'urgent'">
          <a-tag v-if="record.urgent" color="red">加急</a-tag>
          <span v-else class="text-gray">—</span>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openDetail(record)">详情</a-button>
            <!-- 待确认状态：可确认（分配服务人员） -->
            <a-button
              v-if="record.status === 'PENDING'"
              type="link"
              size="small"
              style="color: #52c41a"
              @click="openConfirm(record)"
            >
              确认
            </a-button>
            <!-- 可取消 -->
            <a-popconfirm
              v-if="record.status === 'PENDING' || record.status === 'CONFIRMED'"
              title="确认取消此预约？"
              @confirm="cancelBooking(record)"
            >
              <a-button type="link" size="small" danger>取消</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 详情抽屉 -->
    <a-drawer
      v-model:open="detailVisible"
      :title="`预约详情 · ${current?.bookingNo}`"
      width="520"
      :footer="null"
    >
      <template v-if="current">
        <a-descriptions :column="2" bordered size="small">
          <a-descriptions-item label="预约编号" :span="2">
            <span style="font-family: monospace">{{ current.bookingNo }}</span>
          </a-descriptions-item>
          <a-descriptions-item label="服务类型">{{ current.serviceType }}</a-descriptions-item>
          <a-descriptions-item label="服务时长">{{ current.duration }} 小时</a-descriptions-item>
          <a-descriptions-item label="服务日期">{{ current.serviceDate }}</a-descriptions-item>
          <a-descriptions-item label="服务时间">{{ current.serviceTime }}</a-descriptions-item>
          <a-descriptions-item label="联系人">{{ current.contactName }}</a-descriptions-item>
          <a-descriptions-item label="联系电话">{{ current.contactPhone }}</a-descriptions-item>
          <a-descriptions-item label="服务地址" :span="2">{{ current.serviceAddress }}</a-descriptions-item>
          <a-descriptions-item label="预估费用">¥{{ current.estimatedPrice }}</a-descriptions-item>
          <a-descriptions-item label="实际费用">
            {{ current.totalFee ? `¥${current.totalFee}` : '—' }}
          </a-descriptions-item>
          <a-descriptions-item label="服务人员">
            <span v-if="current.staffName" style="color: #1677ff">
              {{ current.staffName }}（{{ current.staffPhone }}）
            </span>
            <span v-else class="text-gray">待分配</span>
          </a-descriptions-item>
          <a-descriptions-item label="预约状态">
            <a-tag :color="BookingStatusMap[current.status]?.color">
              {{ BookingStatusMap[current.status]?.label || current.status }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="支付状态">
            <a-tag :color="PaymentStatusMap[current.paymentStatus || '']?.color">
              {{ PaymentStatusMap[current.paymentStatus || '']?.label || current.paymentStatus }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item v-if="current.confirmTime" label="确认时间">
            {{ formatDt(current.confirmTime) }}
          </a-descriptions-item>
          <a-descriptions-item v-if="current.cancelReason" label="取消原因" :span="2">
            {{ current.cancelReason }}
          </a-descriptions-item>
          <a-descriptions-item label="创建时间">{{ formatDt(current.createdAt) }}</a-descriptions-item>
          <a-descriptions-item v-if="current.specialRequirements" label="特殊要求" :span="2">
            {{ current.specialRequirements }}
          </a-descriptions-item>
        </a-descriptions>

        <!-- 详情内也可确认 -->
        <div v-if="current.status === 'PENDING'" style="margin-top: 16px; text-align: right">
          <a-button type="primary" @click="openConfirmFromDetail">
            确认预约并分配服务人员
          </a-button>
        </div>
      </template>
    </a-drawer>

    <!-- 确认预约 + 分配服务人员弹窗 -->
    <a-modal
      v-model:open="confirmVisible"
      title="确认预约 · 分配服务人员"
      width="560px"
      :confirm-loading="confirming"
      ok-text="确认并分配"
      @ok="submitConfirm"
      @cancel="confirmVisible = false"
    >
      <a-alert
        type="info"
        show-icon
        style="margin-bottom: 16px"
        :message="`预约：${confirmTarget?.serviceType} · ${confirmTarget?.serviceDate} ${confirmTarget?.serviceTime} · ${confirmTarget?.contactName}`"
      />

      <a-form layout="vertical">
        <a-form-item label="选择服务人员（可选，不选则仅确认状态）">
          <a-select
            v-model:value="selectedStaffId"
            placeholder="请选择服务人员"
            allow-clear
            show-search
            :filter-option="filterStaff"
            style="width: 100%"
          >
            <a-select-option
              v-for="s in staffOptions"
              :key="s.id"
              :value="s.id"
              :label="s.name"
            >
              <div style="display: flex; justify-content: space-between; align-items: center">
                <span>{{ s.name }}</span>
                <span style="color: #999; font-size: 12px">
                  {{ s.gender === 'MALE' ? '男' : '女' }} · {{ s.experienceYears }}年 · ⭐{{ s.rating }}
                </span>
              </div>
            </a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useTodoStore } from '@/store/todos'
import { ReloadOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { housekeepingApi, type HousekeepingBooking, type HousekeepingStaff } from '@/api/housekeeping'

function formatDt(val?: string) {
  if (!val) return '—'
  return val.replace('T', ' ').slice(0, 19)
}

const BookingStatusMap: Record<string, { label: string; color: string }> = {
  PENDING: { label: '待确认', color: 'blue' },
  CONFIRMED: { label: '已确认', color: 'processing' },
  IN_SERVICE: { label: '服务中', color: 'purple' },
  COMPLETED: { label: '已完成', color: 'green' },
  CANCELLED: { label: '已取消', color: 'default' }
}

const PaymentStatusMap: Record<string, { label: string; color: string }> = {
  UNPAID: { label: '未支付', color: 'orange' },
  PAID: { label: '已支付', color: 'green' },
  REFUNDED: { label: '已退款', color: 'default' }
}

const loading = ref(false)
const list = ref<HousekeepingBooking[]>([])
const route = useRoute()
const todos = useTodoStore()
const query = reactive<{ status?: string }>({ status: route.query.status === 'PENDING' ? 'PENDING' : undefined })
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const detailVisible = ref(false)
const current = ref<HousekeepingBooking | null>(null)

// 确认弹窗
const confirmVisible = ref(false)
const confirming = ref(false)
const confirmTarget = ref<HousekeepingBooking | null>(null)
const selectedStaffId = ref<number | undefined>(undefined)
const staffOptions = ref<HousekeepingStaff[]>([])

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '预约编号', key: 'bookingNo', width: 180 },
  { title: '服务类型', dataIndex: 'serviceType', key: 'serviceType', width: 110 },
  { title: '服务时间', key: 'serviceDate', width: 160 },
  { title: '联系人', dataIndex: 'contactName', key: 'contactName', width: 90 },
  { title: '费用', key: 'totalFee', width: 90 },
  { title: '加急', key: 'urgent', width: 70 },
  { title: '服务人员', key: 'staffName', width: 110 },
  { title: '预约状态', key: 'status', width: 100 },
  { title: '支付状态', key: 'paymentStatus', width: 100 },
  { title: '操作', key: 'action', width: 180, fixed: 'right' as const }
]

async function fetchList() {
  loading.value = true
  try {
    const res = await housekeepingApi.adminBookingList({
      status: query.status,
      page: pagination.current - 1,
      size: pagination.pageSize
    })
    list.value = res.content
    pagination.total = res.totalElements
  } catch (e: unknown) {
    message.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function loadStaffOptions() {
  try {
    const res = await housekeepingApi.staffList({ page: 0, size: 100 })
    staffOptions.value = res.content.filter(s => s.status === 'ACTIVE')
  } catch {
    staffOptions.value = []
  }
}

function filterStaff(input: string, option: { label?: string }) {
  return (option?.label || '').toLowerCase().includes(input.toLowerCase())
}

function resetQuery() {
  query.status = undefined
  pagination.current = 1
  fetchList()
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  fetchList()
}

function openDetail(record: HousekeepingBooking) {
  current.value = record
  detailVisible.value = true
}

// 打开确认弹窗（从列表）
function openConfirm(record: HousekeepingBooking) {
  confirmTarget.value = record
  selectedStaffId.value = record.staffId ?? undefined
  confirmVisible.value = true
}

// 打开确认弹窗（从详情抽屉）
function openConfirmFromDetail() {
  if (!current.value) return
  confirmTarget.value = current.value
  selectedStaffId.value = current.value.staffId ?? undefined
  detailVisible.value = false
  confirmVisible.value = true
}

async function submitConfirm() {
  if (!confirmTarget.value) return
  confirming.value = true
  try {
    await housekeepingApi.adminBookingConfirm(
      confirmTarget.value.id,
      selectedStaffId.value as number
    )
    const staffName = selectedStaffId.value
      ? staffOptions.value.find(s => s.id === selectedStaffId.value)?.name
      : undefined
    void todos.refresh(true)
    message.success(staffName ? `已确认，服务人员：${staffName}` : '已确认')
    confirmVisible.value = false
    fetchList()
  } catch (e: unknown) {
    message.error((e as Error).message || '确认失败')
  } finally {
    confirming.value = false
  }
}

async function cancelBooking(record: HousekeepingBooking) {
  try {
    await housekeepingApi.adminBookingCancel(record.id)
    void todos.refresh(true)
    message.success('取消成功')
    fetchList()
  } catch (e: unknown) {
    message.error((e as Error).message || '取消失败')
  }
}

onMounted(() => {
  fetchList()
  loadStaffOptions()
})
</script>

<style scoped>
.page-container { padding: 16px; }
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.filters { display: flex; gap: 8px; flex-wrap: wrap; }
.text-gray { color: #999; font-size: 12px; }
</style>
