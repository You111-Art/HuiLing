<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="手机号 / 昵称 / 姓名"
          style="width: 200px"
          @search="fetchList"
        />
        <a-select
          v-model:value="query.status"
          placeholder="状态"
          style="width: 120px"
          allow-clear
          @change="fetchList"
        >
          <a-select-option value="PENDING">待审批</a-select-option>
          <a-select-option value="ACTIVE">已启用</a-select-option>
          <a-select-option value="DISABLED">已禁用</a-select-option>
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
        <template v-if="column.key === 'role'">
          <a-select :value="record.role" :options="roles" style="width: 145px" :disabled="record.id === user.userInfo?.id"
                    @change="changeRole(record.id, String($event))" />
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="statusColor(record.status)">
            {{ statusLabel(record.status) }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'createdAt'">
          {{ formatDt(record.createdAt) }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button
              v-if="record.status === 'PENDING'"
              type="link"
              size="small"
              style="color: #52c41a"
              @click="approve(record)"
            >
              审批通过
            </a-button>
            <a-popconfirm
              v-if="record.status !== 'DISABLED'"
              title="确认禁用该管理员？"
              @confirm="reject(record)"
            >
              <a-button type="link" size="small" danger>
                {{ record.status === 'PENDING' ? '拒绝' : '禁用' }}
              </a-button>
            </a-popconfirm>
            <a-button
              v-if="record.status === 'DISABLED'"
              type="link"
              size="small"
              @click="approve(record)"
            >
              重新启用
            </a-button>
          </a-space>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useTodoStore } from '@/store/todos'
import { ReloadOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { request } from '@/api/request'
import type { PageResult } from '@/api/feedback'

import { useUserStore } from '@/store/user'
const user = useUserStore()
const roles = [
  { value: 'SUPER_ADMIN', label: '超级管理员' }, { value: 'ADMIN', label: '管理员' },
  { value: 'CUSTOMER_SERVICE', label: '客服' }, { value: 'TOWN_CULTURE', label: '产业发展管理' },
  { value: 'GOVERNMENT_SERVICE', label: '政府服务管理' }
]
async function changeRole(id: number, role: string) {
  await request({ url: `/admin/account/${id}/role`, method: 'PUT', params: { role } })
  await fetchList()
  message.success('角色已更新')
}

interface AdminAccount {
  id: number
  phone?: string
  nickname?: string
  realName?: string
  role?: string
  status?: string
  loginCount?: number
  lastLoginAt?: string
  createdAt?: string
  remark?: string
}

function formatDt(val?: string) {
  if (!val) return '—'
  return val.replace('T', ' ').slice(0, 19)
}

function statusColor(s?: string) {
  return { PENDING: 'orange', ACTIVE: 'green', DISABLED: 'default' }[s || ''] || 'default'
}

function statusLabel(s?: string) {
  return { PENDING: '待审批', ACTIVE: '已启用', DISABLED: '已禁用' }[s || ''] || s || '—'
}

const loading = ref(false)
const list = ref<AdminAccount[]>([])
const route = useRoute()
const todos = useTodoStore()
const query = reactive<{ keyword?: string; status?: string }>({
  status: route.query.status === 'PENDING' ? 'PENDING' : undefined
})
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '账号名', dataIndex: 'username', key: 'username' },
  { title: '手机号', dataIndex: 'phone', key: 'phone', width: 130 },
  { title: '昵称', dataIndex: 'nickname', key: 'nickname', width: 120 },
  { title: '真实姓名', dataIndex: 'realName', key: 'realName', width: 110 },
  { title: '角色', key: 'role', width: 170 },
  { title: '状态', key: 'status', width: 90 },
  { title: '登录次数', dataIndex: 'loginCount', key: 'loginCount', width: 90 },
  { title: '注册时间', key: 'createdAt', width: 170 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
]

async function fetchList() {
  loading.value = true
  try {
    const res = await request<PageResult<AdminAccount>>({
      url: '/admin/account/list',
      params: {
        keyword: query.keyword,
        status: query.status,
        page: pagination.current - 1,
        size: pagination.pageSize
      }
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

async function approve(record: AdminAccount) {
  try {
    await request({ url: `/admin/account/${record.id}/approve`, method: 'PUT' })
    void todos.refresh(true)
    message.success('已审批通过')
    fetchList()
  } catch (e: unknown) {
    message.error((e as Error).message || '操作失败')
  }
}

async function reject(record: AdminAccount) {
  try {
    await request({ url: `/admin/account/${record.id}/reject`, method: 'PUT' })
    void todos.refresh(true)
    message.success('已拒绝/禁用')
    fetchList()
  } catch (e: unknown) {
    message.error((e as Error).message || '操作失败')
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
</style>
