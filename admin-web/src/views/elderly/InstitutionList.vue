<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="机构名称"
          style="width: 200px"
          @search="fetch"
        />
        <a-input
          v-model:value="query.type"
          placeholder="类型"
          style="width: 140px"
          @pressEnter="fetch"
          allow-clear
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
    />
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, computed } from 'vue'
import { ReloadOutlined } from '@ant-design/icons-vue'
import { elderlyApi, type ElderlyInstitution } from '@/api/elderly'

const loading = ref(false)
const list = ref<ElderlyInstitution[]>([])
const query = reactive<{ keyword?: string; type?: string }>({})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const columns = computed(() => [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '名称', dataIndex: 'name', key: 'name' },
  { title: '类型', dataIndex: 'type', key: 'type', width: 120 },
  { title: '地址', dataIndex: 'address', key: 'address', ellipsis: true },
  { title: '电话', dataIndex: 'phone', key: 'phone', width: 130 },
  { title: '床位', dataIndex: 'totalBeds', key: 'totalBeds', width: 80 },
  { title: '可用床位', dataIndex: 'availableBeds', key: 'availableBeds', width: 100 }
])

async function fetch() {
  loading.value = true
  try {
    const res = await elderlyApi.institutions({
      page: pagination.current - 1,
      size: pagination.pageSize,
      keyword: query.keyword,
      type: query.type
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

onMounted(fetch)
</script>
