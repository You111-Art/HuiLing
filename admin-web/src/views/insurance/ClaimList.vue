<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-number
          v-model:value="userId"
          placeholder="用户 ID"
          style="width: 160px"
          :min="1"
        />
        <a-button type="primary" @click="fetch">查询</a-button>
      </div>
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
        <a-form-item label="新状态">
          <a-select v-model:value="reviewModal.status">
            <a-select-option value="APPROVED">通过</a-select-option>
            <a-select-option value="REJECTED">拒绝</a-select-option>
            <a-select-option value="PROCESSING">处理中</a-select-option>
            <a-select-option value="PAID">已赔付</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="核准金额">
          <a-input-number v-model:value="reviewModal.approvedAmount" :min="0" style="width: 100%" />
        </a-form-item>
        <a-form-item label="审核备注">
          <a-textarea v-model:value="reviewModal.reviewComment" :rows="3" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed } from 'vue'
import { message } from 'ant-design-vue'
import { insuranceApi, type InsuranceClaim } from '@/api/insurance'

const loading = ref(false)
const list = ref<InsuranceClaim[]>([])
const userId = ref<number | undefined>()

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const columns = computed(() => [
  { title: '理赔号', dataIndex: 'claimNumber', key: 'claimNumber' },
  { title: '保单 ID', dataIndex: 'policyId', key: 'policyId', width: 100 },
  { title: '申请金额', dataIndex: 'claimAmount', key: 'claimAmount', width: 120 },
  { title: '核准金额', dataIndex: 'approvedAmount', key: 'approvedAmount', width: 120 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 110 },
  { title: '操作', key: 'action', width: 100, fixed: 'right' }
])

async function fetch() {
  if (!userId.value) {
    message.warning('请输入用户 ID')
    return
  }
  loading.value = true
  try {
    const res = await insuranceApi.claims({
      userId: userId.value,
      page: pagination.current - 1,
      size: pagination.pageSize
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

const reviewModal = reactive({
  visible: false,
  loading: false,
  id: 0,
  status: 'APPROVED',
  approvedAmount: undefined as number | undefined,
  reviewComment: ''
})

function openReview(row: InsuranceClaim) {
  reviewModal.id = row.id
  reviewModal.status = 'APPROVED'
  reviewModal.approvedAmount = row.approvedAmount
  reviewModal.reviewComment = row.reviewComment || ''
  reviewModal.visible = true
}

async function submit() {
  reviewModal.loading = true
  try {
    await insuranceApi.updateClaimStatus(reviewModal.id, {
      status: reviewModal.status,
      approvedAmount: reviewModal.approvedAmount,
      reviewComment: reviewModal.reviewComment
    })
    message.success('已更新')
    reviewModal.visible = false
    fetch()
  } finally {
    reviewModal.loading = false
  }
}
</script>
