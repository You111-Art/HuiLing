<template>
  <div class="page-container">
    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="昵称 / 手机号 / 真实姓名"
          style="width: 220px"
          @search="fetchList"
        />
        <a-select
          v-model:value="query.status"
          placeholder="状态"
          style="width: 110px"
          allow-clear
          @change="fetchList"
        >
          <a-select-option :value="1">正常</a-select-option>
          <a-select-option :value="0">禁用</a-select-option>
        </a-select>
        <a-button @click="resetQuery">重置</a-button>
      </div>
      <a-space>
        <a-button @click="settingsOpen = true">我的页设置</a-button>
        <a-button :loading="loading" @click="fetchList">
          <template #icon><ReloadOutlined /></template>
          刷新
        </a-button>
      </a-space>
    </div>

    <!-- 用户列表 -->
    <a-table
      :columns="columns"
      :data-source="list"
      :loading="loading"
      :pagination="pagination"
      row-key="id"
      :scroll="{ x: 1000 }"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <!-- 头像 + 昵称 -->
        <template v-if="column.key === 'user'">
          <div style="display: flex; align-items: center; gap: 8px">
            <a-avatar :src="buildImageUrl(record.avatar)" :size="32">
              {{ (record.nickname || record.phone || 'U').slice(0, 1).toUpperCase() }}
            </a-avatar>
            <div>
              <div style="font-weight: 500; line-height: 1.4">
                {{ record.nickname || '—' }}
              </div>
              <div style="font-size: 12px; color: #999">
                {{ record.realName || '' }}
              </div>
            </div>
          </div>
        </template>

        <!-- 手机号 -->
        <template v-else-if="column.key === 'phone'">
          {{ record.phone || '—' }}
        </template>

        <!-- 等级 -->
        <template v-else-if="column.key === 'level'">
          <a-tag :color="levelColor(record.level)">Lv.{{ record.level ?? 1 }}</a-tag>
        </template>

        <!-- 状态 -->
        <template v-else-if="column.key === 'status'">
          <a-tag :color="record.status === 1 ? 'green' : 'red'">
            {{ record.status === 1 ? '正常' : '禁用' }}
          </a-tag>
        </template>

        <!-- 注册时间 -->
        <template v-else-if="column.key === 'createdAt'">
          {{ formatDateTime(record.createdAt) }}
        </template>

        <!-- 最后登录 -->
        <template v-else-if="column.key === 'lastLoginAt'">
          {{ formatDateTime(record.lastLoginAt) }}
        </template>

        <!-- 操作 -->
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openDetail(record)">详情</a-button>
            <a-popconfirm
              :title="record.status === 1 ? '确认禁用该用户？' : '确认启用该用户？'"
              @confirm="toggleStatus(record)"
            >
              <a-button
                type="link"
                size="small"
                :danger="record.status === 1"
              >
                {{ record.status === 1 ? '禁用' : '启用' }}
              </a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <ProfilePageSettings v-if="settingsOpen" @close="settingsOpen = false" />
    <!-- 详情弹窗 -->
    <a-modal
      v-model:open="detailVisible"
      :title="`用户详情 · ${current?.nickname || current?.phone || 'ID ' + current?.id}`"
      width="600px"
      :footer="null"
    >
      <template v-if="current">
        <div style="text-align: center; margin-bottom: 20px">
          <a-avatar :src="buildImageUrl(current.avatar)" :size="64">
            {{ (current.nickname || current.phone || 'U').slice(0, 1).toUpperCase() }}
          </a-avatar>
          <div style="margin-top: 8px; font-size: 16px; font-weight: 600">
            {{ current.nickname || '未设置昵称' }}
          </div>
          <div style="color: #999; font-size: 13px">
            {{ current.realName ? `真实姓名：${current.realName}` : '' }}
          </div>
        </div>

        <a-descriptions :column="2" bordered size="small">
          <a-descriptions-item label="ID">{{ current.id }}</a-descriptions-item>
          <a-descriptions-item label="手机号">{{ current.phone || '—' }}</a-descriptions-item>
          <a-descriptions-item label="邮箱">{{ current.email || '—' }}</a-descriptions-item>
          <a-descriptions-item label="性别">
            {{ current.gender === 1 ? '男' : current.gender === 2 ? '女' : '未知' }}
          </a-descriptions-item>
          <a-descriptions-item label="等级">
            <a-tag :color="levelColor(current.level)">Lv.{{ current.level ?? 1 }}</a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="积分">{{ current.points ?? 0 }}</a-descriptions-item>
          <a-descriptions-item label="登录次数">{{ current.loginCount ?? 0 }}</a-descriptions-item>
          <a-descriptions-item label="状态">
            <a-tag :color="current.status === 1 ? 'green' : 'red'">
              {{ current.status === 1 ? '正常' : '禁用' }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="城市">
            {{ [current.province, current.city].filter(Boolean).join(' ') || '—' }}
          </a-descriptions-item>
          <a-descriptions-item label="注册时间">{{ formatDateTime(current.createdAt) }}</a-descriptions-item>
          <a-descriptions-item label="最后登录">{{ formatDateTime(current.lastLoginAt) }}</a-descriptions-item>
          <a-descriptions-item label="更新时间">{{ formatDateTime(current.updatedAt) }}</a-descriptions-item>
          <a-descriptions-item v-if="current.address" label="地址" :span="2">
            {{ current.address }}
          </a-descriptions-item>
        </a-descriptions>

        <div style="margin-top: 16px; text-align: right">
          <a-popconfirm
            :title="current.status === 1 ? '确认禁用该用户？' : '确认启用该用户？'"
            @confirm="toggleStatus(current!)"
          >
            <a-button :type="current.status === 1 ? 'default' : 'primary'" :danger="current.status === 1">
              {{ current.status === 1 ? '禁用用户' : '启用用户' }}
            </a-button>
          </a-popconfirm>
        </div>
      </template>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { ReloadOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { userApi, type UserInfo } from '@/api/user'
import ProfilePageSettings from './ProfilePageSettings.vue'
import { formatDateTime, buildImageUrl } from '@/utils/format'

const loading = ref(false)
const list = ref<UserInfo[]>([])

const query = reactive({
  keyword: undefined as string | undefined,
  status: undefined as number | undefined
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const detailVisible = ref(false)
const settingsOpen = ref(false)
const current = ref<UserInfo | null>(null)

const columns = [
  { title: '用户', key: 'user', width: 180 },
  { title: '手机号', key: 'phone', width: 130 },
  { title: '等级', key: 'level', width: 80 },
  { title: '积分', dataIndex: 'points', key: 'points', width: 80 },
  { title: '登录次数', dataIndex: 'loginCount', key: 'loginCount', width: 90 },
  { title: '状态', key: 'status', width: 80 },
  { title: '注册时间', key: 'createdAt', width: 160 },
  { title: '最后登录', key: 'lastLoginAt', width: 160 },
  { title: '操作', key: 'action', width: 120, fixed: 'right' as const }
]

function levelColor(level?: number) {
  if (!level || level <= 1) return 'default'
  if (level <= 3) return 'blue'
  if (level <= 6) return 'purple'
  if (level <= 8) return 'orange'
  return 'red' // level >= 9 是管理员
}

async function fetchList() {
  loading.value = true
  try {
    const res = await userApi.list({
      keyword: query.keyword,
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
  query.keyword = undefined
  query.status = undefined
  pagination.current = 1
  fetchList()
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  fetchList()
}

function openDetail(record: UserInfo) {
  current.value = record
  detailVisible.value = true
}

async function toggleStatus(record: UserInfo) {
  const newStatus = record.status === 1 ? 0 : 1
  try {
    const updated = await userApi.updateStatus(record.id, newStatus as 0 | 1)
    message.success(newStatus === 1 ? '已启用' : '已禁用')
    // 同步更新列表和详情
    record.status = updated.status
    if (current.value?.id === record.id) {
      current.value = { ...current.value, status: updated.status }
    }
  } catch (e: unknown) {
    message.error((e as Error).message || '操作失败')
  }
}

onMounted(fetchList)
</script>

<style scoped>
.page-container { padding: 16px; }
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.filters { display: flex; gap: 8px; flex-wrap: wrap; }
</style>
