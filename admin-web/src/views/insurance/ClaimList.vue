<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-radio-group v-model:value="scope" button-style="solid" @change="search">
          <a-radio-button value="all">全部</a-radio-button>
          <a-radio-button value="pending">待审核</a-radio-button>
        </a-radio-group>
        <a-input-number
          v-model:value="userId"
          placeholder="按用户 ID 筛选"
          style="width: 160px"
          :min="1"
        />
        <a-button type="primary" @click="search">查询</a-button>
      </div>
    </div>

    <a-table
      :columns="columns"
      :data-source="list"
      :loading="loading"
      :pagination="pagination"
      row-key="id"
      :scroll="{ x: 980 }"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'status'">{{ statusLabels[record.status] }}</template>
        <template v-if="column.key === 'action'">
          <a @click="openReview(record)">审核</a>
        </template>
      </template>
    </a-table>

    <a-modal
      v-model:open="reviewModal.visible"
      title="审核理赔"
      :confirm-loading="reviewModal.loading"
      @ok="submit"
    >
      <a-form layout="vertical">
        <a-form-item label="理赔说明">{{ reviewModal.lossDescription || '—' }}</a-form-item>
        <a-form-item label="新状态">
          <a-select v-model:value="reviewModal.status">
            <a-select-option value="APPROVED">通过</a-select-option>
            <a-select-option value="REJECTED">拒绝</a-select-option>
            <a-select-option value="UNDER_REVIEW">审核中</a-select-option>
            <a-select-option value="PAID">已赔付</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="核准金额">
          <a-input-number v-model:value="reviewModal.payoutAmount" :min="0" style="width: 100%" />
        </a-form-item>
        <a-form-item label="审核备注">
          <a-textarea v-model:value="reviewModal.auditNotes" :rows="3" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { insuranceApi, type InsuranceClaim } from '@/api/insurance'
import { useTodoStore } from '@/store/todos'

const route = useRoute()
const todos = useTodoStore()
const loading = ref(false)
const list = ref<InsuranceClaim[]>([])
const userId = ref<number | undefined>()
const scope = ref(route.query.pending === 'true' ? 'pending' : 'all')
const statusLabels: Record<string, string> = {
  SUBMITTED: '待审核', UNDER_REVIEW: '审核中', APPROVED: '已通过', REJECTED: '已拒绝',
  PAID: '已赔付', CLOSED: '已关闭'
}

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const columns = [
  { title: '理赔号', dataIndex: 'claimNumber', key: 'claimNumber' },
  { title: '保单 ID', dataIndex: 'policyId', key: 'policyId', width: 100 },
  { title: '用户 ID', dataIndex: 'userId', key: 'userId', width: 100 },
  { title: '预计损失', dataIndex: 'lossAmountEstimated', key: 'lossAmountEstimated', width: 120 },
  { title: '核准金额', dataIndex: 'payoutAmount', key: 'payoutAmount', width: 120 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 110 },
  { title: '操作', key: 'action', width: 100, fixed: 'right' }
]

let revision = 0
async function fetch() {
  const current = ++revision
  loading.value = true
  try {
    const res = await insuranceApi.adminClaims({
      userId: userId.value || undefined,
      pending: scope.value === 'pending',
      page: pagination.current - 1,
      size: pagination.pageSize
    })
    if (current !== revision) return
    list.value = res.content
    pagination.total = res.totalElements
  } catch {
    if (current !== revision) return
    list.value = []
    pagination.total = 0
  } finally {
    if (current === revision) loading.value = false
  }
}

function search() {
  pagination.current = 1
  fetch()
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  fetch()
}

const reviewModal = reactive({
  visible: false,
  loading: false,
  id: 0,
  status: 'APPROVED',
  payoutAmount: undefined as number | undefined,
  auditNotes: '',
  lossDescription: ''
})

function openReview(row: InsuranceClaim) {
  reviewModal.id = row.id
  reviewModal.status = 'APPROVED'
  reviewModal.payoutAmount = row.payoutAmount
  reviewModal.auditNotes = row.auditNotes || ''
  reviewModal.lossDescription = row.lossDescription || ''
  reviewModal.visible = true
}

async function submit() {
  reviewModal.loading = true
  try {
    await insuranceApi.updateClaimStatus(reviewModal.id, {
      status: reviewModal.status,
      payoutAmount: reviewModal.payoutAmount,
      auditNotes: reviewModal.auditNotes
    })
    void todos.refresh(true)
    message.success('已更新')
    reviewModal.visible = false
    fetch()
  } finally {
    reviewModal.loading = false
  }
}

onMounted(fetch)
</script>
