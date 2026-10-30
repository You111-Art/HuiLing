<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="分类名称"
          style="width: 200px"
          @search="applyFilter"
        />
        <a-select
          v-model:value="query.status"
          placeholder="状态"
          style="width: 120px"
          allow-clear
          @change="applyFilter"
        >
          <a-select-option value="ACTIVE">启用</a-select-option>
          <a-select-option value="INACTIVE">禁用</a-select-option>
        </a-select>
        <a-button @click="resetQuery">重置</a-button>
      </div>
      <a-space>
        <a-button :loading="loading" @click="fetchList">
          <template #icon><ReloadOutlined /></template>
          刷新
        </a-button>
        <a-button type="primary" @click="openCreate">
          <template #icon><PlusOutlined /></template>
          新增
        </a-button>
      </a-space>
    </div>

    <a-table
      :columns="columns"
      :data-source="filteredList"
      :loading="loading"
      :pagination="pagination"
      row-key="id"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'icon'">
          <span v-if="record.icon" style="font-size: 22px">{{ record.icon }}</span>
          <span v-else class="text-gray">—</span>
        </template>
        <template v-else-if="column.key === 'basePrice'">
          <span v-if="record.basePrice">
            ¥{{ record.basePrice }}/{{ unitLabel(record.unit) }}
          </span>
          <span v-else class="text-gray">—</span>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="record.status === 'ACTIVE' ? 'green' : 'default'">
            {{ record.status === 'ACTIVE' ? '启用' : '禁用' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
            <a-popconfirm
              title="确认删除该分类？"
              ok-text="删除"
              ok-type="danger"
              @confirm="removeItem(record)"
            >
              <a-button type="link" size="small" danger>删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="editVisible"
      :title="editForm.id ? '编辑分类' : '新增分类'"
      width="520px"
      :confirm-loading="submitting"
      @ok="submit"
      @cancel="editVisible = false"
    >
      <a-form ref="formRef" :model="editForm" :rules="rules" layout="vertical">
        <a-form-item label="分类名称" name="name">
          <a-input v-model:value="editForm.name" placeholder="如：保洁、月嫂" />
        </a-form-item>
        <a-form-item label="图标（emoji 或图片 URL）">
          <a-input v-model:value="editForm.icon" placeholder="🧹 或 https://..." />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="基础价格">
              <a-input-number v-model:value="editForm.basePrice" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="计量单位">
              <a-select v-model:value="editForm.unit">
                <a-select-option value="hour">小时</a-select-option>
                <a-select-option value="day">天</a-select-option>
                <a-select-option value="month">月</a-select-option>
                <a-select-option value="time">次</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item label="描述">
          <a-textarea v-model:value="editForm.description" :rows="3" />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="排序">
              <a-input-number v-model:value="editForm.sortOrder" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="状态" name="status">
              <a-radio-group v-model:value="editForm.status">
                <a-radio value="ACTIVE">启用</a-radio>
                <a-radio value="INACTIVE">禁用</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue'
import { PlusOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import type { FormInstance, Rule } from 'ant-design-vue/es/form'
import { housekeepingApi, type HousekeepingCategory } from '@/api/housekeeping'

const loading = ref(false)
const allList = ref<HousekeepingCategory[]>([])
const query = reactive({ keyword: '', status: undefined as string | undefined })
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const editVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editForm = reactive<Partial<HousekeepingCategory>>({
  id: undefined,
  name: '',
  icon: '',
  description: '',
  basePrice: undefined,
  unit: 'hour',
  sortOrder: 0,
  status: 'ACTIVE'
})

const rules: Record<string, Rule[]> = {
  name: [{ required: true, message: '请输入分类名称' }],
  status: [{ required: true, message: '请选择状态' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '图标', key: 'icon', width: 70 },
  { title: '分类名称', dataIndex: 'name', key: 'name' },
  { title: '基础价格', key: 'basePrice', width: 140 },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 80 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 160, fixed: 'right' as const }
]

const filteredList = computed(() => {
  let data = allList.value
  if (query.keyword) {
    const kw = query.keyword.toLowerCase()
    data = data.filter(c => c.name.toLowerCase().includes(kw))
  }
  if (query.status) data = data.filter(c => c.status === query.status)
  pagination.total = data.length
  const start = (pagination.current - 1) * pagination.pageSize
  return data.slice(start, start + pagination.pageSize)
})

async function fetchList() {
  loading.value = true
  try {
    allList.value = await housekeepingApi.adminCategoryList()
    pagination.current = 1
  } catch (e: unknown) {
    message.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}

function applyFilter() { pagination.current = 1 }

// 单位显示标签
function unitLabel(unit?: string): string {
  const map: Record<string, string> = { hour: '小时', day: '天', month: '月', time: '次' }
  return (unit && map[unit]) || unit || '小时'
}

function resetQuery() {
  query.keyword = ''
  query.status = undefined
  pagination.current = 1
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
}

function openCreate() {
  Object.assign(editForm, {
    id: undefined,
    name: '',
    icon: '',
    description: '',
    basePrice: undefined,
    unit: 'hour',
    sortOrder: 0,
    status: 'ACTIVE'
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: HousekeepingCategory) {
  Object.assign(editForm, {
    id: record.id,
    name: record.name,
    icon: record.icon,
    description: record.description,
    basePrice: record.basePrice,
    unit: record.unit,
    sortOrder: record.sortOrder,
    status: record.status
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

async function submit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  submitting.value = true
  try {
    const payload = { ...editForm }
    delete payload.id
    if (editForm.id) {
      await housekeepingApi.categoryUpdate(editForm.id, payload)
      message.success('更新成功')
    } else {
      await housekeepingApi.categoryCreate(payload)
      message.success('创建成功')
    }
    editVisible.value = false
    fetchList()
  } catch (e: unknown) {
    message.error((e as Error).message || '保存失败')
  } finally {
    submitting.value = false
  }
}

async function removeItem(record: HousekeepingCategory) {
  try {
    await housekeepingApi.categoryRemove(record.id)
    allList.value = allList.value.filter(c => c.id !== record.id)
    message.success('删除成功')
  } catch (e: unknown) {
    message.error((e as Error).message || '删除失败')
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
</style>
