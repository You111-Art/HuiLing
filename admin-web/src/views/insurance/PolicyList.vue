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
    />
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed } from 'vue'
import { message } from 'ant-design-vue'
import { insuranceApi, type InsurancePolicy } from '@/api/insurance'

const loading = ref(false)
const list = ref<InsurancePolicy[]>([])
const userId = ref<number | undefined>()

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const columns = computed(() => [
  { title: '保单号', dataIndex: 'policyNumber', key: 'policyNumber' },
  { title: '产品', dataIndex: 'productName', key: 'productName' },
  { title: '保费', dataIndex: 'premium', key: 'premium', width: 120 },
  { title: '开始', dataIndex: 'startDate', key: 'startDate', width: 120 },
  { title: '结束', dataIndex: 'endDate', key: 'endDate', width: 120 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 120 }
])

async function fetch() {
  if (!userId.value) {
    message.warning('请输入用户 ID')
    return
  }
  loading.value = true
  try {
    const res = await insuranceApi.policies({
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
</script>
