<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="姓名 / 手机号"
          style="width: 180px"
          @search="fetchList"
        />
        <a-select
          v-model:value="query.companyId"
          placeholder="所属公司"
          style="width: 160px"
          allow-clear
          show-search
          :filter-option="filterCompany"
          @change="fetchList"
        >
          <a-select-option v-for="c in companies" :key="c.id" :value="c.id">
            {{ c.name }}
          </a-select-option>
        </a-select>
        <a-select
          v-model:value="query.gender"
          placeholder="性别"
          style="width: 100px"
          allow-clear
          @change="fetchList"
        >
          <a-select-option value="MALE">男</a-select-option>
          <a-select-option value="FEMALE">女</a-select-option>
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
      :data-source="list"
      :loading="loading"
      :pagination="pagination"
      row-key="id"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'avatar'">
          <a-avatar :src="buildImageUrl(record.avatar)" :size="36">
            {{ record.name?.slice(0, 1) }}
          </a-avatar>
        </template>
        <template v-else-if="column.key === 'gender'">
          {{ record.gender === 'MALE' ? '男' : record.gender === 'FEMALE' ? '女' : '—' }}
        </template>
        <template v-else-if="column.key === 'rating'">
          <a-rate :value="record.rating" disabled allow-half style="font-size: 13px" />
          <span style="margin-left: 4px; font-size: 12px">{{ record.rating }}</span>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="staffStatusColor(record.status)">
            {{ staffStatusLabel(record.status) }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openDetail(record)">详情</a-button>
            <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
            <a-popconfirm
              title="确认删除该人员？"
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
    <a-drawer v-model:open="detailVisible" :title="`人员详情 · ${current?.name}`" width="480" :footer="null">
      <template v-if="current">
        <div style="text-align: center; margin-bottom: 20px">
          <a-avatar :src="buildImageUrl(current.avatar)" :size="72">
            {{ current.name?.slice(0, 1) }}
          </a-avatar>
          <div style="margin-top: 8px; font-size: 16px; font-weight: 600">{{ current.name }}</div>
          <div style="color: #666; font-size: 13px">
            {{ current.gender === 'MALE' ? '男' : '女' }} · {{ current.age }}岁 · 从业{{ current.experienceYears }}年
          </div>
          <a-rate :value="current.rating" disabled allow-half style="font-size: 14px; margin-top: 4px" />
        </div>
        <a-descriptions :column="2" bordered size="small">
          <a-descriptions-item label="ID">{{ current.id }}</a-descriptions-item>
          <a-descriptions-item label="手机号">{{ current.phone }}</a-descriptions-item>
          <a-descriptions-item label="时薪">¥{{ current.hourlyRate }}/小时</a-descriptions-item>
          <a-descriptions-item label="服务次数">{{ current.serviceCount }}</a-descriptions-item>
          <a-descriptions-item label="背景核查">
            <a-tag :color="current.backgroundCheck ? 'green' : 'default'">
              {{ current.backgroundCheck ? '已核查' : '未核查' }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="状态">
            <a-tag :color="staffStatusColor(current.status)">
              {{ staffStatusLabel(current.status) }}
            </a-tag>
          </a-descriptions-item>
        </a-descriptions>
        <div v-if="current.introduction" style="margin-top: 16px">
          <div style="font-weight: 500; margin-bottom: 6px">个人简介</div>
          <a-typography-paragraph>{{ current.introduction }}</a-typography-paragraph>
        </div>
      </template>
    </a-drawer>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="editVisible"
      :title="editForm.id ? '编辑人员' : '新增人员'"
      width="680px"
      :confirm-loading="submitting"
      :mask-closable="false"
      @ok="submit"
      @cancel="editVisible = false"
    >
      <a-form ref="formRef" :model="editForm" :rules="rules" layout="vertical">
        <a-row :gutter="16">
          <a-col :span="16">
            <a-form-item label="姓名" name="name">
              <a-input v-model:value="editForm.name" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="头像">
              <ImageUploader
                v-model="editForm.avatar"
                category="staff"
                hint="头像&#10;≤2MB"
                :max-size="2"
              />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="所属公司" name="companyId">
              <a-select v-model:value="editForm.companyId" show-search :filter-option="filterCompany">
                <a-select-option v-for="c in companies" :key="c.id" :value="c.id">
                  {{ c.name }}
                </a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="性别" name="gender">
              <a-radio-group v-model:value="editForm.gender">
                <a-radio value="MALE">男</a-radio>
                <a-radio value="FEMALE">女</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="手机号" name="phone">
              <a-input v-model:value="editForm.phone" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="年龄">
              <a-input-number v-model:value="editForm.age" :min="18" :max="80" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="从业年限">
              <a-input-number v-model:value="editForm.experienceYears" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="时薪">
              <a-input-number v-model:value="editForm.hourlyRate" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="个人简介">
              <a-textarea v-model:value="editForm.introduction" :rows="3" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="背景核查">
              <a-switch v-model:checked="editForm.backgroundCheck" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="状态" name="status">
              <a-select v-model:value="editForm.status">
                <a-select-option value="ACTIVE">在职</a-select-option>
                <a-select-option value="INACTIVE">离职</a-select-option>
                <a-select-option value="BUSY">忙碌</a-select-option>
                <a-select-option value="ON_LEAVE">休假</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { PlusOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import type { FormInstance, Rule } from 'ant-design-vue/es/form'
import { housekeepingApi, type HousekeepingStaff, type HousekeepingCompany } from '@/api/housekeeping'
import { buildImageUrl } from '@/utils/format'
import ImageUploader from '@/components/ImageUploader.vue'

function staffStatusColor(status: string) {
  return { ACTIVE: 'green', INACTIVE: 'default', BUSY: 'processing', ON_LEAVE: 'orange' }[status] || 'default'
}
function staffStatusLabel(status: string) {
  return { ACTIVE: '在职', INACTIVE: '离职', BUSY: '忙碌', ON_LEAVE: '休假' }[status] || status
}

const loading = ref(false)
const list = ref<HousekeepingStaff[]>([])
const companies = ref<HousekeepingCompany[]>([])

const query = reactive({
  keyword: undefined as string | undefined,
  companyId: undefined as number | undefined,
  gender: undefined as string | undefined
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const detailVisible = ref(false)
const current = ref<HousekeepingStaff | null>(null)

const editVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editForm = reactive<Partial<HousekeepingStaff>>({
  id: undefined,
  name: '',
  avatar: '',
  phone: '',
  gender: 'FEMALE',
  age: 35,
  experienceYears: 0,
  hourlyRate: 50,
  introduction: '',
  companyId: undefined,
  backgroundCheck: false,
  status: 'ACTIVE'
})

const rules: Record<string, Rule[]> = {
  name: [{ required: true, message: '请输入姓名' }],
  phone: [{ required: true, message: '请输入手机号' }],
  companyId: [{ required: true, message: '请选择所属公司' }],
  gender: [{ required: true, message: '请选择性别' }],
  status: [{ required: true, message: '请选择状态' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '头像', key: 'avatar', width: 70 },
  { title: '姓名', dataIndex: 'name', key: 'name', width: 100 },
  { title: '性别', key: 'gender', width: 70 },
  { title: '年龄', dataIndex: 'age', key: 'age', width: 70 },
  { title: '从业年限', dataIndex: 'experienceYears', key: 'experienceYears', width: 90 },
  { title: '评分', key: 'rating', width: 160 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
]

function filterCompany(input: string, option: { label?: string; value?: unknown }) {
  return (option?.label as string || '').toLowerCase().includes(input.toLowerCase())
}

async function fetchList() {
  loading.value = true
  try {
    const res = await housekeepingApi.staffList({
      keyword: query.keyword,
      companyId: query.companyId,
      gender: query.gender,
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

async function fetchCompanies() {
  try {
    const res = await housekeepingApi.adminCompanyList({ page: 0, size: 100 })
    companies.value = res.content
  } catch {
    /* ignore */
  }
}

function resetQuery() {
  query.keyword = undefined
  query.companyId = undefined
  query.gender = undefined
  pagination.current = 1
  fetchList()
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  fetchList()
}

function openDetail(record: HousekeepingStaff) {
  current.value = record
  detailVisible.value = true
}

function openCreate() {
  Object.assign(editForm, {
    id: undefined,
    name: '',
    avatar: '',
    phone: '',
    gender: 'FEMALE',
    age: 35,
    experienceYears: 0,
    hourlyRate: 50,
    introduction: '',
    companyId: undefined,
    backgroundCheck: false,
    status: 'ACTIVE'
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: HousekeepingStaff) {
  Object.assign(editForm, {
    id: record.id,
    name: record.name,
    avatar: record.avatar,
    phone: record.phone,
    gender: record.gender,
    age: record.age,
    experienceYears: record.experienceYears,
    hourlyRate: record.hourlyRate,
    introduction: record.introduction,
    companyId: record.companyId,
    backgroundCheck: record.backgroundCheck,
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
      await housekeepingApi.staffUpdate(editForm.id, payload)
      message.success('更新成功')
    } else {
      await housekeepingApi.staffCreate(payload)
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

async function removeItem(record: HousekeepingStaff) {
  try {
    await housekeepingApi.staffRemove(record.id)
    fetchList()
    message.success('删除成功')
  } catch (e: unknown) {
    message.error((e as Error).message || '删除失败')
  }
}

onMounted(() => {
  fetchList()
  fetchCompanies()
})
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
