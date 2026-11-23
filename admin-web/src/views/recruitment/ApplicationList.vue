<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-number
          v-model:value="query.jobId"
          placeholder="职位 ID"
          style="width: 120px"
          :min="1"
          @pressEnter="fetchList"
        />
        <a-select
          v-model:value="query.status"
          placeholder="状态"
          style="width: 140px"
          allow-clear
          @change="fetchList"
        >
          <a-select-option v-for="(v, k) in ApplicationStatusMap" :key="k" :value="k">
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
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'status'">
          <a-tag :color="ApplicationStatusMap[record.status]?.color">
            {{ ApplicationStatusMap[record.status]?.label || record.status }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'createdAt'">
          {{ formatDateTime(record.createdAt) }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openDetail(record)">详情</a-button>
            <a-button type="link" size="small" @click="openStatusChange(record)">
              更新状态
            </a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 详情抽屉 -->
    <a-drawer
      v-model:open="detailVisible"
      :title="`申请详情 · ${current?.applicationNo}`"
      width="520"
      :footer="null"
    >
      <template v-if="current">
        <a-descriptions :column="2" bordered size="small">
          <a-descriptions-item label="申请编号" :span="2">
            <span style="font-family: monospace">{{ current.applicationNo }}</span>
          </a-descriptions-item>
          <a-descriptions-item label="职位" :span="2">
            <div>{{ current.jobTitle }}</div>
            <div class="text-gray">{{ current.company }}</div>
          </a-descriptions-item>
          <a-descriptions-item label="申请人">{{ current.applicantName }}</a-descriptions-item>
          <a-descriptions-item label="手机号">{{ current.applicantPhone }}</a-descriptions-item>
          <a-descriptions-item label="邮箱" :span="2">
            {{ current.applicantEmail || '—' }}
          </a-descriptions-item>
          <a-descriptions-item label="状态">
            <a-tag :color="ApplicationStatusMap[current.status]?.color">
              {{ ApplicationStatusMap[current.status]?.label || current.status }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="提交时间">
            {{ formatDateTime(current.createdAt) }}
          </a-descriptions-item>
          <a-descriptions-item v-if="current.feedback" label="HR 反馈" :span="2">
            {{ current.feedback }}
          </a-descriptions-item>
          <a-descriptions-item v-if="current.interviewTime" label="面试时间">
            {{ formatDateTime(current.interviewTime) }}
          </a-descriptions-item>
          <a-descriptions-item v-if="current.interviewLocation" label="面试地点">
            {{ current.interviewLocation }}
          </a-descriptions-item>
        </a-descriptions>

        <div v-if="current.introduction" style="margin-top: 16px">
          <div class="section-title">自我介绍</div>
          <a-typography-paragraph>{{ current.introduction }}</a-typography-paragraph>
        </div>

        <div v-if="current.resumeFilePath" style="margin-top: 16px">
          <a-button type="primary" :href="buildImageUrl(current.resumeFilePath)" target="_blank">
            <template #icon><DownloadOutlined /></template>
            下载简历
          </a-button>
        </div>
      </template>
    </a-drawer>

    <!-- 状态变更弹窗 -->
    <a-modal
      v-model:open="statusVisible"
      title="更新申请状态"
      :confirm-loading="submitting"
      @ok="submitStatus"
      @cancel="statusVisible = false"
    >
      <a-form :model="statusForm" layout="vertical">
        <a-form-item label="状态" required>
          <a-select v-model:value="statusForm.status">
            <a-select-option v-for="(v, k) in ApplicationStatusMap" :key="k" :value="k">
              {{ v.label }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="HR 反馈备注">
          <a-textarea v-model:value="statusForm.feedback" :rows="3" />
        </a-form-item>
        <template v-if="statusForm.status === 'INTERVIEW'">
          <a-form-item label="面试时间">
            <a-date-picker
              v-model:value="statusForm.interviewTime"
              show-time
              value-format="YYYY-MM-DDTHH:mm:ss"
              style="width: 100%"
            />
          </a-form-item>
          <a-form-item label="面试地点">
            <a-input v-model:value="statusForm.interviewLocation" />
          </a-form-item>
        </template>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useTodoStore } from '@/store/todos'
import { ReloadOutlined, DownloadOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { recruitmentApi, type JobApplication } from '@/api/recruitment'
import { formatDateTime, buildImageUrl } from '@/utils/format'

const ApplicationStatusMap: Record<string, { label: string; color: string }> = {
  PENDING: { label: '待回复', color: 'blue' },
  VIEWED: { label: '已查看', color: 'processing' },
  INTERVIEW: { label: '面试邀请', color: 'purple' },
  ACCEPTED: { label: '已录用', color: 'green' },
  REJECTED: { label: '未通过', color: 'red' },
  WITHDRAWN: { label: '已撤回', color: 'default' }
}

const loading = ref(false)
const list = ref<JobApplication[]>([])

const route = useRoute()
const todos = useTodoStore()
const query = reactive<{ jobId?: number; status?: string }>({
  jobId: undefined as number | undefined,
  status: route.query.status === 'PENDING' ? 'PENDING' : undefined
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const detailVisible = ref(false)
const current = ref<JobApplication | null>(null)

const statusVisible = ref(false)
const submitting = ref(false)
const statusForm = reactive<{
  id?: number
  status: string
  feedback: string
  interviewTime: string
  interviewLocation: string
}>({
  id: undefined,
  status: 'PENDING',
  feedback: '',
  interviewTime: '',
  interviewLocation: ''
})

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '申请编号', dataIndex: 'applicationNo', key: 'applicationNo', width: 180 },
  { title: '职位', dataIndex: 'jobTitle', key: 'jobTitle', ellipsis: true },
  { title: '公司', dataIndex: 'company', key: 'company', width: 140 },
  { title: '申请人', dataIndex: 'applicantName', key: 'applicantName', width: 100 },
  { title: '手机号', dataIndex: 'applicantPhone', key: 'applicantPhone', width: 130 },
  { title: '状态', key: 'status', width: 110 },
  { title: '提交时间', key: 'createdAt', width: 170 },
  { title: '操作', key: 'action', width: 160, fixed: 'right' as const }
]

async function fetchList() {
  loading.value = true
  try {
    const res = await recruitmentApi.adminApplications({
      jobId: query.jobId,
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

function resetQuery() {
  query.jobId = undefined
  query.status = undefined
  pagination.current = 1
  fetchList()
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  fetchList()
}

function openDetail(record: JobApplication) {
  current.value = record
  detailVisible.value = true
}

function openStatusChange(record: JobApplication) {
  statusForm.id = record.id
  statusForm.status = record.status
  statusForm.feedback = (record as unknown as { feedback?: string }).feedback || ''
  statusForm.interviewTime = (record as unknown as { interviewTime?: string }).interviewTime || ''
  statusForm.interviewLocation = (record as unknown as { interviewLocation?: string }).interviewLocation || ''
  statusVisible.value = true
}

async function submitStatus() {
  if (!statusForm.id) return
  submitting.value = true
  try {
    await recruitmentApi.updateApplicationStatus(statusForm.id, {
      status: statusForm.status,
      feedback: statusForm.feedback || undefined,
      interviewTime: statusForm.interviewTime || undefined,
      interviewLocation: statusForm.interviewLocation || undefined
    })
    void todos.refresh(true)
    message.success('状态更新成功')
    statusVisible.value = false
    fetchList()
  } catch (e: unknown) {
    message.error((e as Error).message || '操作失败')
  } finally {
    submitting.value = false
  }
}

onMounted(fetchList)
</script>

<style scoped>
.page-container { padding: 16px; }
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 8px;
}
.filters { display: flex; gap: 8px; flex-wrap: wrap; }
.text-gray { color: #999; font-size: 12px; }
.section-title { font-weight: 600; margin-bottom: 8px; color: #333; }
</style>
