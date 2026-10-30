<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="职位名称"
          style="width: 200px"
          @search="fetch"
        />
        <a-select
          v-model:value="query.status"
          placeholder="状态"
          style="width: 120px"
          allow-clear
          @change="fetch"
        >
          <a-select-option v-for="(v, k) in RecruitmentJobStatusMap" :key="k" :value="k">
            {{ v.label }}
          </a-select-option>
        </a-select>
      </div>
      <a-button type="primary" @click="createModal.visible = true">
        <template #icon><PlusOutlined /></template>
        新增职位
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
          <a-tag :color="RecruitmentJobStatusMap[record.status]?.color">
            {{ RecruitmentJobStatusMap[record.status]?.label }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'salary'">
          {{ record.salaryMin || '-' }} ~ {{ record.salaryMax || '-' }}
        </template>
        <template v-else-if="column.key === 'publishTime'">
          {{ formatDateTime(record.publishTime) }}
        </template>
      </template>
    </a-table>

    <a-modal
      v-model:open="createModal.visible"
      title="新增职位"
      :confirm-loading="createModal.loading"
      @ok="submitCreate"
    >
      <a-form layout="vertical" :model="createModal.form">
        <a-form-item label="职位名称" required>
          <a-input v-model:value="createModal.form.title" />
        </a-form-item>
        <a-form-item label="分类">
          <a-input v-model:value="createModal.form.category" />
        </a-form-item>
        <a-form-item label="地点">
          <a-input v-model:value="createModal.form.location" />
        </a-form-item>
        <a-form-item label="月薪范围">
          <a-input-group compact>
            <a-input-number
              v-model:value="createModal.form.salaryMin"
              placeholder="最低"
              style="width: 50%"
            />
            <a-input-number
              v-model:value="createModal.form.salaryMax"
              placeholder="最高"
              style="width: 50%"
            />
          </a-input-group>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, computed } from 'vue'
import { message } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import { recruitmentApi, type RecruitmentJob } from '@/api/recruitment'
import { RecruitmentJobStatusMap } from '@/utils/enum'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const list = ref<RecruitmentJob[]>([])
const query = reactive<{ keyword?: string; status?: string }>({})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const columns = computed(() => [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '标题', dataIndex: 'title', key: 'title' },
  { title: '分类', dataIndex: 'category', key: 'category', width: 120 },
  { title: '地点', dataIndex: 'location', key: 'location', width: 140 },
  { title: '薪资', key: 'salary', width: 140 },
  { title: '状态', key: 'status', width: 100 },
  { title: '发布时间', key: 'publishTime', width: 170 }
])

async function fetch() {
  loading.value = true
  try {
    const res = await recruitmentApi.jobs({
      page: pagination.current - 1,
      size: pagination.pageSize,
      ...query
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

const createModal = reactive({
  visible: false,
  loading: false,
  form: {} as Partial<RecruitmentJob>
})

async function submitCreate() {
  if (!createModal.form.title) {
    message.warning('请输入职位名称')
    return
  }
  createModal.loading = true
  try {
    await recruitmentApi.createJob(createModal.form)
    message.success('已创建')
    createModal.visible = false
    createModal.form = {}
    fetch()
  } finally {
    createModal.loading = false
  }
}

onMounted(fetch)
</script>
