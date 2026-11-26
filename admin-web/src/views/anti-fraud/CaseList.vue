<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="标题 / 摘要"
          style="width: 200px"
          @search="onKeywordSearch"
        />
        <a-select
          v-model:value="query.fraudType"
          placeholder="诈骗类型"
          style="width: 150px"
          allow-clear
          @change="fetchList"
        >
          <a-select-option v-for="t in fraudTypes" :key="t" :value="t">{{ t }}</a-select-option>
        </a-select>
        <a-select
          v-model:value="query.riskLevel"
          placeholder="风险等级"
          style="width: 120px"
          allow-clear
          @change="applyLocalFilter"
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
      :data-source="displayList"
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
        <template v-else-if="column.key === 'tags'">
          <a-tag v-for="tag in (record.tags || []).slice(0, 3)" :key="tag" color="blue">
            {{ tag }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'isActive'">
          <a-tag :color="record.isActive ? 'green' : 'default'">
            {{ record.isActive ? '启用' : '禁用' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openDetail(record)">详情</a-button>
            <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
            <a-popconfirm
              title="确认删除该案例？"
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

    <!-- 详情抽屉 -->
    <a-drawer
      v-model:open="detailVisible"
      :title="`案例详情 · #${current?.id}`"
      width="560"
      :footer="null"
    >
      <template v-if="current">
        <div style="margin-bottom: 16px">
          <div style="font-size: 16px; font-weight: 600">{{ current.title }}</div>
          <div style="margin-top: 6px">
            <a-tag :color="RiskLevelMap[current.riskLevel || '']?.color">
              风险：{{ RiskLevelMap[current.riskLevel || '']?.label || current.riskLevel || '—' }}
            </a-tag>
            <a-tag color="purple">{{ current.fraudType }}</a-tag>
          </div>
        </div>

        <a-descriptions :column="2" bordered size="small" style="margin-bottom: 16px">
          <a-descriptions-item label="案例日期">{{ current.caseDate || '—' }}</a-descriptions-item>
          <a-descriptions-item label="发生地点">{{ current.location || '—' }}</a-descriptions-item>
          <a-descriptions-item label="涉案金额">{{ current.amount || '—' }}</a-descriptions-item>
          <a-descriptions-item label="状态">
            <a-tag :color="current.isActive ? 'green' : 'default'">
              {{ current.isActive ? '启用' : '禁用' }}
            </a-tag>
          </a-descriptions-item>
        </a-descriptions>

        <div v-if="current.summary" style="margin-bottom: 16px">
          <div class="section-title">案例摘要</div>
          <a-typography-paragraph>{{ current.summary }}</a-typography-paragraph>
        </div>

        <div v-if="(current.process || []).length" style="margin-bottom: 16px">
          <div class="section-title">诈骗过程</div>
          <a-timeline>
            <a-timeline-item v-for="(step, i) in current.process" :key="i" color="red">
              {{ step }}
            </a-timeline-item>
          </a-timeline>
        </div>

        <div v-if="(current.prevention || []).length" style="margin-bottom: 16px">
          <div class="section-title">防范措施</div>
          <ul class="measure-list">
            <li v-for="(m, i) in current.prevention" :key="i">{{ m }}</li>
          </ul>
        </div>

        <div v-if="current.warning">
          <a-alert type="warning" show-icon :message="current.warning" />
        </div>
      </template>
    </a-drawer>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="editVisible"
      :title="editForm.id ? '编辑案例' : '新增案例'"
      width="760px"
      :confirm-loading="submitting"
      :mask-closable="false"
      @ok="submit"
      @cancel="editVisible = false"
    >
      <a-form ref="formRef" :model="editForm" :rules="rules" layout="vertical">
        <a-form-item label="标题" name="title">
          <a-input v-model:value="editForm.title" />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="8">
            <a-form-item label="诈骗类型">
              <a-input v-model:value="editForm.fraudType" placeholder="如：电信诈骗" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="风险等级">
              <a-select v-model:value="editForm.riskLevel">
                <a-select-option v-for="(v, k) in RiskLevelMap" :key="k" :value="k">
                  {{ v.label }}
                </a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="案例日期">
              <a-date-picker
                v-model:value="editForm.caseDate"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="发生地点">
              <a-input v-model:value="editForm.location" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="涉案金额">
              <a-input v-model:value="editForm.amount" placeholder="如：5000元" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="摘要">
              <a-textarea v-model:value="editForm.summary" :rows="2" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="标签">
              <a-select v-model:value="editForm.tags" mode="tags" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="诈骗过程（每步一行）">
              <a-textarea
                :value="(editForm.process || []).join('\n')"
                :rows="4"
                placeholder="每行一个步骤"
                @input="(e: Event) => editForm.process = (e.target as HTMLTextAreaElement).value.split('\n').filter(Boolean)"
              />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="防范措施（每行一条）">
              <a-textarea
                :value="(editForm.prevention || []).join('\n')"
                :rows="4"
                placeholder="每行一条措施"
                @input="(e: Event) => editForm.prevention = (e.target as HTMLTextAreaElement).value.split('\n').filter(Boolean)"
              />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="特别警示">
              <a-textarea v-model:value="editForm.warning" :rows="2" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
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
import { antiFraudApi, RiskLevelMap, type FraudCase } from '@/api/antiFraud'

const loading = ref(false)
const list = ref<FraudCase[]>([])
const searchList = ref<FraudCase[]>([])
const isSearchMode = ref(false)
const fraudTypes = ref<string[]>([])

const query = reactive({
  keyword: '',
  fraudType: undefined as string | undefined,
  riskLevel: undefined as string | undefined 
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const detailVisible = ref(false)
const current = ref<FraudCase | null>(null)

const editVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editForm = reactive<Partial<FraudCase>>({
  id: undefined,
  title: '',
  fraudType: '',
  summary: '',
  amount: '',
  location: '',
  caseDate: '',
  riskLevel: 'medium',
  tags: [],
  process: [],
  prevention: [],
  warning: '',
  isActive: true
})

const rules: Record<string, Rule[]> = {
  title: [{ required: true, message: '请输入标题' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '诈骗类型', dataIndex: 'fraudType', key: 'fraudType', width: 120 },
  { title: '风险等级', key: 'riskLevel', width: 100 },
  { title: '涉案金额', dataIndex: 'amount', key: 'amount', width: 110 },
  { title: '标签', key: 'tags', width: 180 },
  { title: '状态', key: 'isActive', width: 80 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
]

const displayList = computed(() => {
  let data = isSearchMode.value ? searchList.value : list.value
  if (query.riskLevel) {
    data = data.filter(c => c.riskLevel === query.riskLevel)
  }
  return data
})

async function fetchList() {
  isSearchMode.value = false
  loading.value = true
  try {
    const res = await antiFraudApi.caseList({
      fraudType: query.fraudType,
      page: pagination.current - 1,
      size: pagination.pageSize
    })
    list.value = res.content
    pagination.total = res.totalElements

    if (fraudTypes.value.length === 0) {
      fraudTypes.value = [...new Set(res.content.map(c => c.fraudType).filter(Boolean))] as string[]
    }
  } catch (e: unknown) {
    message.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function onKeywordSearch() {
  if (!query.keyword.trim()) {
    isSearchMode.value = false
    fetchList()
    return
  }
  isSearchMode.value = true
  loading.value = true
  try {
    const res = await antiFraudApi.caseSearch({ keyword: query.keyword, page: 0, size: 100 })
    searchList.value = res.content
    pagination.total = res.totalElements
    pagination.current = 1
  } catch (e: unknown) {
    message.error((e as Error).message || '搜索失败')
  } finally {
    loading.value = false
  }
}

function applyLocalFilter() { pagination.current = 1 }

function resetQuery() {
  query.keyword = ''
  query.fraudType = undefined
  query.riskLevel = undefined
  isSearchMode.value = false
  pagination.current = 1
  fetchList()
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  if (!isSearchMode.value) fetchList()
}

function openDetail(record: FraudCase) {
  current.value = record
  detailVisible.value = true
}

function openCreate() {
  Object.assign(editForm, {
    id: undefined,
    title: '',
    fraudType: '',
    summary: '',
    amount: '',
    location: '',
    caseDate: '',
    riskLevel: 'medium',
    tags: [],
    process: [],
    prevention: [],
    warning: '',
    isActive: true
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: FraudCase) {
  Object.assign(editForm, {
    id: record.id,
    title: record.title,
    fraudType: record.fraudType,
    summary: record.summary,
    amount: record.amount,
    location: record.location,
    caseDate: record.caseDate,
    riskLevel: record.riskLevel,
    tags: record.tags || [],
    process: record.process || [],
    prevention: record.prevention || [],
    warning: record.warning,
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
      await antiFraudApi.caseUpdate(editForm.id, payload)
      message.success('更新成功')
    } else {
      await antiFraudApi.caseCreate(payload)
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

async function removeItem(record: FraudCase) {
  try {
    await antiFraudApi.caseRemove(record.id)
    list.value = list.value.filter(c => c.id !== record.id)
    searchList.value = searchList.value.filter(c => c.id !== record.id)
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
.section-title { font-weight: 600; margin-bottom: 8px; color: #333; }
.measure-list { padding-left: 20px; margin: 0; }
.measure-list li { margin-bottom: 4px; line-height: 1.6; }
</style>
