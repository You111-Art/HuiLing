<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-radio-group v-model:value="quickTab" button-style="solid" @change="onTabChange">
          <a-radio-button value="all">全部</a-radio-button>
          <a-radio-button value="pending">待确认</a-radio-button>
          <a-radio-button value="today">今日预约</a-radio-button>
        </a-radio-group>

        <a-select
          v-if="quickTab === 'all'"
          v-model:value="query.status"
          placeholder="状态"
          style="width: 140px"
          allow-clear
          @change="fetch"
        >
          <a-select-option v-for="(v, k) in ElderlyAppointmentStatusMap" :key="k" :value="k">
            {{ v.label }}
          </a-select-option>
        </a-select>

        <a-range-picker
          v-if="quickTab === 'all'"
          v-model:value="dateRange"
          value-format="YYYY-MM-DD"
          @change="onDateRangeChange"
        />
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
      :pagination="quickTab === 'today' ? false : pagination"
      row-key="id"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'applicant'">
          <div>{{ record.applicantName || '—' }}</div>
          <div style="font-size: 12px; color: #999">{{ record.applicantPhone || '—' }}</div>
        </template>
        <template v-else-if="column.key === 'elder'">
          <div>{{ record.elderName || '—' }}</div>
          <div style="font-size: 12px; color: #999">
            {{ record.elderAge ? record.elderAge + '岁' : '—' }}
            <span v-if="record.elderGender" style="margin-left: 4px">
              {{ record.elderGender === 'MALE' ? '男' : '女' }}
            </span>
          </div>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="ElderlyAppointmentStatusMap[record.status]?.color">
            {{ ElderlyAppointmentStatusMap[record.status]?.label || record.status }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'appointmentDate'">
          {{ record.appointmentDate }} {{ record.appointmentTime }}
        </template>
        <template v-else-if="column.key === 'createdAt'">
          {{ formatDateTime(record.createdAt) }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button size="small" @click="openDetail(record)">详情</a-button>
            <a-button
              size="small"
              type="primary"
              :disabled="record.status !== 'PENDING'"
              @click="confirmAppointment(record)"
            >
              确认
            </a-button>
            <a-button
              size="small"
              :disabled="record.status !== 'CONFIRMED'"
              @click="openComplete(record)"
            >
              完成
            </a-button>
            <a-button
              size="small"
              danger
              :disabled="!['PENDING', 'CONFIRMED'].includes(record.status)"
              @click="openCancel(record)"
            >
              取消
            </a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 详情弹窗（含确认操作） -->
    <a-modal
      v-model:open="detailModal.visible"
      :title="`预约详情 · #${detailModal.data?.id}`"
      width="680px"
      :footer="null"
    >
      <template v-if="detailModal.data">
        <a-descriptions :column="2" bordered size="small">
          <a-descriptions-item label="预约编号" :span="2">
            <span style="font-family: monospace">{{ detailModal.data.appointmentNo || '—' }}</span>
          </a-descriptions-item>
          <a-descriptions-item label="机构名称" :span="2">
            {{ detailModal.data.institutionName }}
          </a-descriptions-item>
          <a-descriptions-item label="服务类型">{{ detailModal.data.serviceType }}</a-descriptions-item>
          <a-descriptions-item label="预约时间">
            {{ detailModal.data.appointmentDate }} {{ detailModal.data.appointmentTime }}
          </a-descriptions-item>

          <!-- 申请人信息 -->
          <a-descriptions-item label="申请人姓名">{{ detailModal.data.applicantName || '—' }}</a-descriptions-item>
          <a-descriptions-item label="申请人电话">{{ detailModal.data.applicantPhone || '—' }}</a-descriptions-item>
          <a-descriptions-item label="申请人地址" :span="2">{{ detailModal.data.applicantAddress || '—' }}</a-descriptions-item>

          <!-- 老人信息 -->
          <a-descriptions-item label="老人姓名">{{ detailModal.data.elderName || '—' }}</a-descriptions-item>
          <a-descriptions-item label="老人年龄">
            {{ detailModal.data.elderAge ? detailModal.data.elderAge + ' 岁' : '—' }}
          </a-descriptions-item>
          <a-descriptions-item label="老人性别">
            {{ detailModal.data.elderGender === 'MALE' ? '男' : detailModal.data.elderGender === 'FEMALE' ? '女' : '—' }}
          </a-descriptions-item>
          <a-descriptions-item label="健康状况">{{ detailModal.data.elderHealthStatus || '—' }}</a-descriptions-item>

          <!-- 状态信息 -->
          <a-descriptions-item label="当前状态">
            <a-tag :color="ElderlyAppointmentStatusMap[detailModal.data.status]?.color">
              {{ ElderlyAppointmentStatusMap[detailModal.data.status]?.label || detailModal.data.status }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="提交时间">{{ formatDateTime(detailModal.data.createdAt) }}</a-descriptions-item>

          <a-descriptions-item v-if="detailModal.data.staffName" label="服务人员">
            {{ detailModal.data.staffName }}
          </a-descriptions-item>
          <a-descriptions-item v-if="detailModal.data.confirmTime" label="确认时间">
            {{ formatDateTime(detailModal.data.confirmTime) }}
          </a-descriptions-item>
          <a-descriptions-item v-if="detailModal.data.cancelReason" label="取消原因" :span="2">
            {{ detailModal.data.cancelReason }}
          </a-descriptions-item>
          <a-descriptions-item v-if="detailModal.data.feedback" label="服务反馈" :span="2">
            {{ detailModal.data.feedback }}
          </a-descriptions-item>
          <a-descriptions-item v-if="detailModal.data.remark" label="备注" :span="2">
            {{ detailModal.data.remark }}
          </a-descriptions-item>
        </a-descriptions>

        <!-- 操作按钮区 -->
        <div style="margin-top: 20px; display: flex; justify-content: flex-end; gap: 8px">
          <a-button
            v-if="detailModal.data.status === 'PENDING'"
            type="primary"
            :loading="detailModal.confirming"
            @click="confirmFromDetail"
          >
            ✓ 确认预约
          </a-button>
          <a-button
            v-if="detailModal.data.status === 'CONFIRMED'"
            @click="openCompleteFromDetail"
          >
            完成预约
          </a-button>
          <a-button
            v-if="['PENDING', 'CONFIRMED'].includes(detailModal.data.status)"
            danger
            @click="openCancelFromDetail"
          >
            取消预约
          </a-button>
          <a-button @click="detailModal.visible = false">关闭</a-button>
        </div>
      </template>
    </a-modal>

    <!-- 完成预约弹窗 -->
    <a-modal
      v-model:open="completeModal.visible"
      title="完成预约"
      @ok="submitComplete"
      :confirm-loading="completeModal.loading"
    >
      <a-form layout="vertical">
        <a-form-item label="服务反馈（可选）">
          <a-textarea v-model:value="completeModal.feedback" :rows="4" />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 取消预约弹窗 -->
    <a-modal
      v-model:open="cancelModal.visible"
      title="取消预约"
      :confirm-loading="cancelModal.loading"
      @ok="submitCancel"
    >
      <a-form layout="vertical">
        <a-form-item label="取消原因" required>
          <a-textarea v-model:value="cancelModal.reason" :rows="3" placeholder="请填写取消原因" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, computed } from 'vue'
import { useTodoStore } from '@/store/todos'
import { message } from 'ant-design-vue'
import { ReloadOutlined } from '@ant-design/icons-vue'
import { elderlyApi, type ElderlyAppointment } from '@/api/elderly'
import { ElderlyAppointmentStatusMap } from '@/utils/enum'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const list = ref<ElderlyAppointment[]>([])
const quickTab = ref<'all' | 'pending' | 'today'>('pending')
const todos = useTodoStore()
const dateRange = ref<string[]>([])

const query = reactive<{ status?: string; startDate?: string; endDate?: string }>({
  status: undefined,
  startDate: undefined,
  endDate: undefined
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const columns = computed(() => [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '机构', dataIndex: 'institutionName', key: 'institutionName' },
  { title: '服务类型', dataIndex: 'serviceType', key: 'serviceType', width: 110 },
  { title: '预约人 / 电话', key: 'applicant', width: 150 },
  { title: '老人 / 年龄', key: 'elder', width: 120 },
  { title: '预约时间', key: 'appointmentDate', width: 170 },
  { title: '状态', key: 'status', width: 100 },
  { title: '提交时间', key: 'createdAt', width: 170 },
  { title: '操作', key: 'action', width: 260, fixed: 'right' as const }
])

async function fetch() {
  loading.value = true
  try {
    if (quickTab.value === 'today') {
      const data = await elderlyApi.todayAppointments()
      list.value = data
      pagination.total = data.length
      return
    }
    const params: Record<string, unknown> = {
      page: pagination.current - 1,
      size: pagination.pageSize
    }
    let res
    if (quickTab.value === 'pending') {
      res = await elderlyApi.pending({ page: params.page as number, size: params.pageSize as number })
    } else if (query.startDate && query.endDate) {
      res = await elderlyApi.appointmentsByDateRange({
        startDate: query.startDate,
        endDate: query.endDate,
        page: params.page as number,
        size: params.pageSize as number
      })
    } else {
      res = await elderlyApi.userAppointments({ ...params, status: query.status })
    }
    list.value = res.content
    pagination.total = res.totalElements
  } finally {
    loading.value = false
  }
}

function onTabChange() {
  pagination.current = 1
  if (quickTab.value !== 'all') {
    query.status = undefined
    dateRange.value = []
    query.startDate = undefined
    query.endDate = undefined
  }
  fetch()
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  fetch()
}

function onDateRangeChange(_: unknown, strings: string[]) {
  query.startDate = strings[0] || undefined
  query.endDate = strings[1] || undefined
  pagination.current = 1
  fetch()
}

// ==================== 详情弹窗 ====================

const detailModal = reactive<{
  visible: boolean
  data: ElderlyAppointment | null
  confirming: boolean
}>({
  visible: false,
  data: null,
  confirming: false
})

function openDetail(row: ElderlyAppointment) {
  detailModal.data = row
  detailModal.visible = true
}

async function confirmFromDetail() {
  if (!detailModal.data) return
  detailModal.confirming = true
  try {
    await elderlyApi.confirm(detailModal.data.id)
    void todos.refresh(true)
    message.success('预约已确认')
    detailModal.data.status = 'CONFIRMED'
    fetch()
  } catch (e: unknown) {
    message.error((e as Error).message || '操作失败')
  } finally {
    detailModal.confirming = false
  }
}

function openCompleteFromDetail() {
  if (!detailModal.data) return
  completeModal.id = detailModal.data.id
  completeModal.feedback = ''
  completeModal.visible = true
  detailModal.visible = false
}

function openCancelFromDetail() {
  if (!detailModal.data) return
  cancelModal.id = detailModal.data.id
  cancelModal.reason = ''
  cancelModal.visible = true
  detailModal.visible = false
}

// ==================== 列表直接操作 ====================

async function confirmAppointment(row: ElderlyAppointment) {
  try {
    await elderlyApi.confirm(row.id)
    void todos.refresh(true)
    message.success('已确认')
    fetch()
  } catch (e: unknown) {
    message.error((e as Error).message || '操作失败')
  }
}

const completeModal = reactive({
  visible: false,
  loading: false,
  id: 0,
  feedback: ''
})

function openComplete(row: ElderlyAppointment) {
  completeModal.id = row.id
  completeModal.feedback = ''
  completeModal.visible = true
}

async function submitComplete() {
  completeModal.loading = true
  try {
    await elderlyApi.complete(completeModal.id, completeModal.feedback)
    void todos.refresh(true)
    message.success('已完成')
    completeModal.visible = false
    fetch()
  } finally {
    completeModal.loading = false
  }
}

const cancelModal = reactive({
  visible: false,
  loading: false,
  id: 0,
  reason: ''
})

function openCancel(row: ElderlyAppointment) {
  cancelModal.id = row.id
  cancelModal.reason = ''
  cancelModal.visible = true
}

async function submitCancel() {
  if (!cancelModal.reason.trim()) {
    message.warning('请填写取消原因')
    return
  }
  cancelModal.loading = true
  try {
    await elderlyApi.cancel(cancelModal.id, cancelModal.reason)
    void todos.refresh(true)
    message.success('已取消')
    cancelModal.visible = false
    fetch()
  } finally {
    cancelModal.loading = false
  }
}

onMounted(fetch)
</script>
