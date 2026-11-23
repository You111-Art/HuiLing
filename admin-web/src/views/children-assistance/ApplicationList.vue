<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-radio-group v-model:value="quickTab" button-style="solid" @change="onTabChange">
          <a-radio-button value="all">全部</a-radio-button>
          <a-radio-button value="pending">待审核</a-radio-button>
          <a-radio-button value="overdue">超期未审核</a-radio-button>
        </a-radio-group>
        <a-select
          v-model:value="query.status"
          style="width: 140px"
          placeholder="状态"
          allow-clear
          @change="fetch"
        >
          <a-select-option v-for="(v, k) in ChildrenApplicationStatusMap" :key="k" :value="k">
            {{ v.label }}
          </a-select-option>
        </a-select>
        <a-input-search
          v-model:value="query.keyword"
          placeholder="儿童/监护人/编号"
          style="width: 220px"
          @search="fetch"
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
      :pagination="pagination"
      row-key="id"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'status'">
          <a-tag :color="ChildrenApplicationStatusMap[record.status]?.color">
            {{ ChildrenApplicationStatusMap[record.status]?.label }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'createdAt'">
          {{ formatDateTime(record.createdAt) }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a @click="openDetail(record)">详情</a>
            <a
              v-if="['PENDING', 'REVIEWING'].includes(record.status)"
              style="color: #1677ff"
              @click="openApprove(record)"
            >
              批准
            </a>
            <a
              v-if="['PENDING', 'REVIEWING'].includes(record.status)"
              style="color: #ff4d4f"
              @click="openReject(record)"
            >
              拒绝
            </a>
          </a-space>
        </template>
      </template>
    </a-table>

    <a-drawer v-model:open="detail.visible" title="申请详情" width="520">
      <template v-if="detail.data">
        <a-descriptions :column="1" bordered size="small">
          <a-descriptions-item label="申请编号">
            {{ detail.data.applicationNo }}
          </a-descriptions-item>
          <a-descriptions-item label="儿童姓名">{{ detail.data.childName }}</a-descriptions-item>
          <a-descriptions-item label="监护人">{{ detail.data.guardianName }}</a-descriptions-item>
          <a-descriptions-item label="援助类型">{{ detail.data.programType }}</a-descriptions-item>
          <a-descriptions-item label="状态">
            <a-tag :color="ChildrenApplicationStatusMap[detail.data.status]?.color">
              {{ ChildrenApplicationStatusMap[detail.data.status]?.label }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="申请理由">
            {{ detail.data.applyReason || '-' }}
          </a-descriptions-item>
          <a-descriptions-item label="备注">{{ detail.data.remark || '-' }}</a-descriptions-item>
          <a-descriptions-item label="拒绝原因">
            {{ detail.data.rejectReason || '-' }}
          </a-descriptions-item>
          <a-descriptions-item label="审核人">
            {{ detail.data.reviewerName || '-' }}
          </a-descriptions-item>
          <a-descriptions-item label="提交时间">
            {{ formatDateTime(detail.data.createdAt) }}
          </a-descriptions-item>
        </a-descriptions>
      </template>
    </a-drawer>

    <a-modal
      v-model:open="approveModal.visible"
      title="批准申请"
      :confirm-loading="approveModal.loading"
      @ok="submitApprove"
    >
      <a-form layout="vertical">
        <a-form-item label="备注（可选）">
          <a-textarea v-model:value="approveModal.remark" :rows="3" />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal
      v-model:open="rejectModal.visible"
      title="拒绝申请"
      :confirm-loading="rejectModal.loading"
      @ok="submitReject"
    >
      <a-form layout="vertical">
        <a-form-item label="拒绝原因" required>
          <a-textarea v-model:value="rejectModal.reason" :rows="3" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useTodoStore } from '@/store/todos'
import { message } from 'ant-design-vue'
import { ReloadOutlined } from '@ant-design/icons-vue'
import { childrenAssistanceApi, type ChildrenApplication } from '@/api/childrenAssistance'
import { ChildrenApplicationStatusMap } from '@/utils/enum'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const list = ref<ChildrenApplication[]>([])
const route = useRoute()
const todos = useTodoStore()
const quickTab = ref<'all' | 'pending' | 'overdue'>(route.query.tab === 'pending' ? 'pending' : 'all')

const query = reactive<{ status?: string; keyword?: string }>({})

const pagination = reactive({
  current: 1,
  pageSize: 20,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const columns = computed(() => [
  { title: '编号', dataIndex: 'applicationNo', key: 'applicationNo', width: 180 },
  { title: '儿童', dataIndex: 'childName', key: 'childName', width: 100 },
  { title: '监护人', dataIndex: 'guardianName', key: 'guardianName', width: 100 },
  { title: '类型', dataIndex: 'programType', key: 'programType', width: 110 },
  { title: '状态', key: 'status', width: 100 },
  { title: '提交时间', key: 'createdAt', width: 170 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' }
])

async function fetch() {
  loading.value = true
  try {
    if (quickTab.value === 'overdue') {
      const data = await childrenAssistanceApi.overdue()
      list.value = data
      pagination.total = data.length
      return
    }
    const params = { page: pagination.current - 1, size: pagination.pageSize }
    let res
    if (quickTab.value === 'pending') {
      res = await childrenAssistanceApi.pendingReview(params)
    } else if (query.keyword) {
      res = await childrenAssistanceApi.search({ ...params, keyword: query.keyword })
    } else if (query.status) {
      res = await childrenAssistanceApi.byStatus(query.status, params)
    } else {
      res = await childrenAssistanceApi.all(params)
    }
    list.value = res.content
    pagination.total = res.totalElements
  } finally {
    loading.value = false
  }
}

function onTabChange() {
  pagination.current = 1
  fetch()
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  fetch()
}

const detail = reactive<{ visible: boolean; data: ChildrenApplication | null }>({
  visible: false,
  data: null
})

async function openDetail(row: ChildrenApplication) {
  detail.data = await childrenAssistanceApi.detail(row.id)
  detail.visible = true
}

const approveModal = reactive({ visible: false, loading: false, id: 0, remark: '' })

function openApprove(row: ChildrenApplication) {
  approveModal.id = row.id
  approveModal.remark = ''
  approveModal.visible = true
}

async function submitApprove() {
  approveModal.loading = true
  try {
    await childrenAssistanceApi.approve(approveModal.id, approveModal.remark)
    void todos.refresh(true)
    message.success('已批准')
    approveModal.visible = false
    fetch()
  } finally {
    approveModal.loading = false
  }
}

const rejectModal = reactive({ visible: false, loading: false, id: 0, reason: '' })

function openReject(row: ChildrenApplication) {
  rejectModal.id = row.id
  rejectModal.reason = ''
  rejectModal.visible = true
}

async function submitReject() {
  if (!rejectModal.reason.trim()) {
    message.warning('请填写拒绝原因')
    return
  }
  rejectModal.loading = true
  try {
    await childrenAssistanceApi.reject(rejectModal.id, rejectModal.reason)
    void todos.refresh(true)
    message.success('已拒绝')
    rejectModal.visible = false
    fetch()
  } finally {
    rejectModal.loading = false
  }
}

onMounted(fetch)
</script>
