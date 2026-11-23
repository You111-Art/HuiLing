<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-radio-group v-model:value="quickTab" button-style="solid" @change="onTabChange">
          <a-radio-button value="all">全部</a-radio-button>
          <a-radio-button value="pending">待处理</a-radio-button>
          <a-radio-button value="high">高优先级</a-radio-button>
          <a-radio-button value="overdue">超期未处理</a-radio-button>
        </a-radio-group>
        <a-select
          v-model:value="query.feedbackType"
          placeholder="类型"
          style="width: 120px"
          allow-clear
          @change="fetch"
        >
          <a-select-option v-for="(v, k) in FeedbackTypeMap" :key="k" :value="k">
            {{ v }}
          </a-select-option>
        </a-select>
        <a-select
          v-model:value="query.status"
          placeholder="状态"
          style="width: 120px"
          allow-clear
          @change="fetch"
        >
          <a-select-option v-for="(v, k) in FeedbackStatusMap" :key="k" :value="k">
            {{ v.label }}
          </a-select-option>
        </a-select>
        <a-select
          v-model:value="query.priority"
          placeholder="优先级"
          style="width: 120px"
          allow-clear
          @change="fetch"
        >
          <a-select-option v-for="(v, k) in FeedbackPriorityMap" :key="k" :value="k">
            {{ v.label }}
          </a-select-option>
        </a-select>
        <a-input-search
          v-model:value="query.keyword"
          placeholder="关键字"
          style="width: 200px"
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
        <template v-if="column.key === 'type'">
          {{ FeedbackTypeMap[record.feedbackType] || record.feedbackType }}
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="FeedbackStatusMap[record.status]?.color">
            {{ FeedbackStatusMap[record.status]?.label }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'priority'">
          <a-tag :color="FeedbackPriorityMap[record.priority]?.color">
            {{ FeedbackPriorityMap[record.priority]?.label }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'createdAt'">
          {{ formatDateTime(record.createdAt) }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a @click="openDetail(record)">详情</a>
            <a v-if="record.status === 'PENDING'" @click="openProcess(record)">处理</a>
            <a v-if="record.status === 'PROCESSING'" @click="openResolve(record)">解决</a>
            <a-popconfirm title="确认关闭该反馈？" @confirm="onClose(record)">
              <a v-if="record.status !== 'CLOSED'">关闭</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <a-drawer
      v-model:open="detail.visible"
      :title="`反馈详情 #${detail.data?.id || ''}`"
      width="520"
    >
      <template v-if="detail.data">
        <a-descriptions :column="1" bordered size="small">
          <a-descriptions-item label="反馈类型">
            {{ FeedbackTypeMap[detail.data.feedbackType] }}
          </a-descriptions-item>
          <a-descriptions-item label="状态">
            <a-tag :color="FeedbackStatusMap[detail.data.status]?.color">
              {{ FeedbackStatusMap[detail.data.status]?.label }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="优先级">
            <a-select
              :value="detail.data.priority"
              style="width: 140px"
              @change="(v: string | number) => onChangePriority(detail.data!.id, String(v))"
            >
              <a-select-option v-for="(v, k) in FeedbackPriorityMap" :key="k" :value="k">
                {{ v.label }}
              </a-select-option>
            </a-select>
          </a-descriptions-item>
          <a-descriptions-item label="用户 ID">{{ detail.data.userId || '-' }}</a-descriptions-item>
          <a-descriptions-item label="内容">{{ detail.data.content }}</a-descriptions-item>
          <a-descriptions-item label="相关截图">
            <a-image-preview-group v-if="detail.data.images?.length">
              <a-space wrap>
                <a-image
                  v-for="(url, index) in detail.data.images"
                  :key="url"
                  :src="buildImageUrl(url)"
                  :alt="`反馈截图 ${index + 1}`"
                  :width="100"
                />
              </a-space>
            </a-image-preview-group>
            <span v-else>无</span>
          </a-descriptions-item>
          <a-descriptions-item label="管理员回复">
            {{ detail.data.adminReply || '-' }}
          </a-descriptions-item>
          <a-descriptions-item label="最终回复">
            {{ detail.data.finalReply || '-' }}
          </a-descriptions-item>
          <a-descriptions-item label="设备信息">
            {{ detail.data.deviceInfo || '-' }}
          </a-descriptions-item>
          <a-descriptions-item label="来源">{{ detail.data.source || '-' }}</a-descriptions-item>
          <a-descriptions-item label="创建时间">
            {{ formatDateTime(detail.data.createdAt) }}
          </a-descriptions-item>
        </a-descriptions>
      </template>
    </a-drawer>

    <a-modal
      v-model:open="processModal.visible"
      title="处理反馈"
      :confirm-loading="processModal.loading"
      @ok="submitProcess"
    >
      <a-form layout="vertical">
        <a-form-item label="回复内容" required>
          <a-textarea v-model:value="processModal.reply" :rows="4" />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal
      v-model:open="resolveModal.visible"
      title="解决反馈"
      :confirm-loading="resolveModal.loading"
      @ok="submitResolve"
    >
      <a-form layout="vertical">
        <a-form-item label="最终回复（可选）">
          <a-textarea v-model:value="resolveModal.reply" :rows="4" />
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
import { feedbackApi, type UserFeedback } from '@/api/feedback'
import { FeedbackTypeMap, FeedbackStatusMap, FeedbackPriorityMap } from '@/utils/enum'
import { buildImageUrl, formatDateTime } from '@/utils/format'

const loading = ref(false)
const list = ref<UserFeedback[]>([])
const route = useRoute()
const todos = useTodoStore()
const quickTab = ref<'all' | 'pending' | 'high' | 'overdue'>(route.query.tab === 'pending' ? 'pending' : 'all')

const query = reactive<{
  feedbackType?: string
  status?: string
  priority?: string
  keyword?: string
}>({})

const pagination = reactive({
  current: 1,
  pageSize: 20,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const columns = computed(() => [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '类型', key: 'type', width: 100 },
  { title: '内容', dataIndex: 'content', key: 'content', ellipsis: true },
  { title: '状态', key: 'status', width: 100 },
  { title: '优先级', key: 'priority', width: 100 },
  { title: '提交时间', key: 'createdAt', width: 170 },
  { title: '操作', key: 'action', width: 220, fixed: 'right' }
])

async function fetch() {
  loading.value = true
  try {
    if (quickTab.value === 'high') {
      const data = await feedbackApi.highPriority()
      list.value = data
      pagination.total = data.length
      return
    }
    if (quickTab.value === 'overdue') {
      const data = await feedbackApi.overdue()
      list.value = data
      pagination.total = data.length
      return
    }

    const params = {
      page: pagination.current - 1,
      size: pagination.pageSize
    }
    let res
    if (quickTab.value === 'pending') {
      res = await feedbackApi.pending(params)
    } else if (query.feedbackType || query.status || query.priority || query.keyword) {
      res = await feedbackApi.search({ ...params, ...query })
    } else {
      res = await feedbackApi.all(params)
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

const detail = reactive<{ visible: boolean; data: UserFeedback | null }>({
  visible: false,
  data: null
})

async function openDetail(row: UserFeedback) {
  detail.data = await feedbackApi.detail(row.id)
  detail.visible = true
}

const processModal = reactive({ visible: false, loading: false, id: 0, reply: '' })

function openProcess(row: UserFeedback) {
  processModal.id = row.id
  processModal.reply = ''
  processModal.visible = true
}

async function submitProcess() {
  if (!processModal.reply.trim()) {
    message.warning('请填写回复内容')
    return
  }
  processModal.loading = true
  try {
    await feedbackApi.process(processModal.id, processModal.reply)
    void todos.refresh(true)
    message.success('已处理')
    processModal.visible = false
    fetch()
  } finally {
    processModal.loading = false
  }
}

const resolveModal = reactive({ visible: false, loading: false, id: 0, reply: '' })

function openResolve(row: UserFeedback) {
  resolveModal.id = row.id
  resolveModal.reply = ''
  resolveModal.visible = true
}

async function submitResolve() {
  resolveModal.loading = true
  try {
    await feedbackApi.resolve(resolveModal.id, resolveModal.reply)
    void todos.refresh(true)
    message.success('已解决')
    resolveModal.visible = false
    fetch()
  } finally {
    resolveModal.loading = false
  }
}

async function onClose(row: UserFeedback) {
  await feedbackApi.close(row.id)
  void todos.refresh(true)
  message.success('已关闭')
  fetch()
}

async function onChangePriority(id: number, priority: string) {
  await feedbackApi.updatePriority(id, priority)
  message.success('优先级已更新')
  if (detail.data) detail.data.priority = priority as UserFeedback['priority']
  fetch()
}

onMounted(fetch)
</script>
