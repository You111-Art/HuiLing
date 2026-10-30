<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="名称 / 关键词"
          style="width: 200px"
          @search="applyFilter"
        />
        <a-select
          v-model:value="query.riskLevel"
          placeholder="风险等级"
          style="width: 120px"
          allow-clear
          @change="applyFilter"
        >
          <a-select-option v-for="(v, k) in RiskLevelMap" :key="k" :value="k">
            {{ v.label }}
          </a-select-option>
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
        <template v-if="column.key === 'riskLevel'">
          <a-tag :color="RiskLevelMap[record.riskLevel]?.color">
            {{ RiskLevelMap[record.riskLevel]?.label || record.riskLevel || '—' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'keywords'">
          <a-tag v-for="kw in (record.keywords || []).slice(0, 4)" :key="kw">{{ kw }}</a-tag>
          <span v-if="(record.keywords || []).length > 4" class="text-gray">
            +{{ record.keywords.length - 4 }}
          </span>
        </template>
        <template v-else-if="column.key === 'isActive'">
          <a-tag :color="record.isActive ? 'green' : 'default'">
            {{ record.isActive ? '启用' : '禁用' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
            <a-popconfirm
              title="确认删除该分类？关联案例需先处理"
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
      width="560px"
      :confirm-loading="submitting"
      @ok="submit"
      @cancel="editVisible = false"
    >
      <a-form ref="formRef" :model="editForm" :rules="rules" layout="vertical">
        <a-form-item label="分类名称" name="name">
          <a-input v-model:value="editForm.name" placeholder="如：电信诈骗" />
        </a-form-item>
        <a-form-item label="描述">
          <a-textarea v-model:value="editForm.description" :rows="2" />
        </a-form-item>
        <a-form-item label="风险等级">
          <a-select v-model:value="editForm.riskLevel">
            <a-select-option v-for="(v, k) in RiskLevelMap" :key="k" :value="k">
              {{ v.label }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="关键词（回车分隔）">
          <a-select
            v-model:value="editForm.keywords"
            mode="tags"
            placeholder="输入关键词回车添加"
            style="width: 100%"
          />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="排序">
              <a-input-number v-model:value="editForm.sortOrder" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="启用">
              <a-switch v-model:checked="editForm.isActive" />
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
import { antiFraudApi, RiskLevelMap, type FraudCategory } from '@/api/antiFraud'

const loading = ref(false)
const allList = ref<FraudCategory[]>([])
const query = reactive({
  keyword: '',
  riskLevel: undefined as string | undefined
})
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
const editForm = reactive<Partial<FraudCategory>>({
  id: undefined,
  name: '',
  description: '',
  riskLevel: 'medium',
  keywords: [],
  sortOrder: 0,
  isActive: true
})

const rules: Record<string, Rule[]> = {
  name: [{ required: true, message: '请输入分类名称' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '分类名称', dataIndex: 'name', key: 'name', width: 140 },
  { title: '风险等级', key: 'riskLevel', width: 100 },
  { title: '案例数', dataIndex: 'caseCount', key: 'caseCount', width: 80 },
  { title: '关键词', key: 'keywords' },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 70 },
  { title: '状态', key: 'isActive', width: 80 },
  { title: '操作', key: 'action', width: 160, fixed: 'right' as const }
]

const filteredList = computed(() => {
  let data = allList.value
  if (query.keyword) {
    const kw = query.keyword.toLowerCase()
    data = data.filter(c =>
      c.name.toLowerCase().includes(kw) ||
      (c.keywords || []).some(k => k.toLowerCase().includes(kw))
    )
  }
  if (query.riskLevel) data = data.filter(c => c.riskLevel === query.riskLevel)
  pagination.total = data.length
  const start = (pagination.current - 1) * pagination.pageSize
  return data.slice(start, start + pagination.pageSize)
})

async function fetchList() {
  loading.value = true
  try {
    allList.value = await antiFraudApi.categoryList()
    pagination.current = 1
  } catch (e: unknown) {
    message.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}

function applyFilter() { pagination.current = 1 }

function resetQuery() {
  query.keyword = ''
  query.riskLevel = undefined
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
    description: '',
    riskLevel: 'medium',
    keywords: [],
    sortOrder: 0,
    isActive: true
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: FraudCategory) {
  Object.assign(editForm, {
    id: record.id,
    name: record.name,
    description: record.description,
    riskLevel: record.riskLevel,
    keywords: record.keywords || [],
    sortOrder: record.sortOrder,
    isActive: record.isActive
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
      await antiFraudApi.categoryUpdate(editForm.id, payload)
      message.success('更新成功')
    } else {
      await antiFraudApi.categoryCreate(payload)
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

async function removeItem(record: FraudCategory) {
  try {
    await antiFraudApi.categoryRemove(record.id)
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
