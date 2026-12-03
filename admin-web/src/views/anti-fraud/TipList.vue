<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="标题 / 描述"
          style="width: 200px"
          @search="applyFilter"
        />
        <a-select
          v-model:value="query.category"
          placeholder="分类"
          style="width: 140px"
          allow-clear
          @change="applyFilter"
        >
          <a-select-option v-for="c in categories" :key="c" :value="c">{{ c }}</a-select-option>
        </a-select>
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
        <template v-if="column.key === 'title'">
          <span style="font-size: 16px; margin-right: 6px">{{ record.icon }}</span>
          {{ record.title }}
        </template>
        <template v-else-if="column.key === 'riskLevel'">
          <a-tag :color="RiskLevelMap[record.riskLevel]?.color">
            {{ RiskLevelMap[record.riskLevel]?.label || record.riskLevel || '—' }}
          </a-tag>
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
              title="确认删除该技巧？"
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
      :title="editForm.id ? '编辑技巧' : '新增技巧'"
      width="640px"
      :confirm-loading="submitting"
      :mask-closable="false"
      @ok="submit"
      @cancel="editVisible = false"
    >
      <a-form ref="formRef" :model="editForm" :rules="rules" layout="vertical">
        <a-row :gutter="16">
          <a-col :span="16">
            <a-form-item label="标题" name="title">
              <a-input v-model:value="editForm.title" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="图标 (emoji)">
              <a-input v-model:value="editForm.icon" placeholder="如 🔒" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="分类">
              <a-input v-model:value="editForm.category" placeholder="如：个人信息保护" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="风险等级">
              <a-select v-model:value="editForm.riskLevel">
                <a-select-option v-for="(v, k) in RiskLevelMap" :key="k" :value="k">
                  {{ v.label }}
                </a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="描述">
              <a-textarea v-model:value="editForm.description" :rows="2" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="详细说明（每行一条）">
              <a-textarea
                :value="(editForm.details || []).join('\n')"
                :rows="4"
                @input="(e: Event) => editForm.details = (e.target as HTMLTextAreaElement).value.split('\n').filter(Boolean)"
              />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="常见案例（每行一个）">
              <a-textarea
                :value="(editForm.examples || []).join('\n')"
                :rows="3"
                @input="(e: Event) => editForm.examples = (e.target as HTMLTextAreaElement).value.split('\n').filter(Boolean)"
              />
            </a-form-item>
          </a-col>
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
import { antiFraudApi, RiskLevelMap, type FraudTip } from '@/api/antiFraud'

const loading = ref(false)
const allList = ref<FraudTip[]>([])
const categories = ref<string[]>([])

const query = reactive({
  keyword: '',
  category: undefined as string | undefined,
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
const editForm = reactive<Partial<FraudTip>>({
  id: undefined,
  title: '',
  category: '',
  description: '',
  icon: '💡',
  riskLevel: 'medium',
  details: [],
  examples: [],
  sortOrder: 0,
  isActive: true
})

const rules: Record<string, Rule[]> = {
  title: [{ required: true, message: '请输入标题' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '标题', key: 'title' },
  { title: '分类', dataIndex: 'category', key: 'category', width: 110 },
  { title: '风险等级', key: 'riskLevel', width: 100 },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 70 },
  { title: '状态', key: 'isActive', width: 80 },
  { title: '操作', key: 'action', width: 160, fixed: 'right' as const }
]

const filteredList = computed(() => {
  let data = allList.value  
  if (query.keyword) {
    const kw = query.keyword.toLowerCase()
    data = data.filter(t =>
      t.title.toLowerCase().includes(kw) ||
      (t.description || '').toLowerCase().includes(kw)
    )
  }
  if (query.category) data = data.filter(t => t.category === query.category)
  if (query.riskLevel) data = data.filter(t => t.riskLevel === query.riskLevel)
  pagination.total = data.length
  const start = (pagination.current - 1) * pagination.pageSize
  return data.slice(start, start + pagination.pageSize)
})

async function fetchList() {
  loading.value = true
  try {
    allList.value = await antiFraudApi.tipList()
    categories.value = [...new Set(allList.value.map(t => t.category).filter(Boolean))] as string[]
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
  query.category = undefined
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
    title: '',
    category: '',
    description: '',
    icon: '💡',
    riskLevel: 'medium',
    details: [],
    examples: [],
    sortOrder: 0,
    isActive: true
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: FraudTip) {
  Object.assign(editForm, {
    id: record.id,
    title: record.title,
    category: record.category,
    description: record.description,
    icon: record.icon,
    riskLevel: record.riskLevel,
    details: record.details || [],
    examples: record.examples || [],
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
      await antiFraudApi.tipUpdate(editForm.id, payload)
      message.success('更新成功')
    } else {
      await antiFraudApi.tipCreate(payload)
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

async function removeItem(record: FraudTip) {
  try {
    await antiFraudApi.tipRemove(record.id)
    allList.value = allList.value.filter(t => t.id !== record.id)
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
</style>
