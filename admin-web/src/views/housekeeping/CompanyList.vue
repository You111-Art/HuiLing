<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="公司名称 / 联系人"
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
          <a-select-option value="ACTIVE">正常</a-select-option>
          <a-select-option value="INACTIVE">禁用</a-select-option>
          <a-select-option value="SUSPENDED">暂停</a-select-option>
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
        <template v-if="column.key === 'logo'">
          <a-avatar
            v-if="record.logo"
            :src="buildImageUrl(record.logo)"
            :size="40"
            shape="square"
          />
          <a-avatar v-else :size="40" shape="square">{{ record.name?.slice(0, 1) }}</a-avatar>
        </template>
        <template v-else-if="column.key === 'rating'">
          <a-rate :value="record.rating" disabled allow-half style="font-size: 13px" />
          <span style="margin-left: 4px; font-size: 12px">{{ record.rating }}</span>
        </template>
        <template v-else-if="column.key === 'verified'">
          <a-tag v-if="record.verified" color="blue">已认证</a-tag>
          <span v-else class="text-gray">—</span>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="statusColor(record.status)">{{ statusLabel(record.status) }}</a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openDetail(record)">详情</a-button>
            <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
            <a-popconfirm
              title="确认删除该公司？关联人员和预约需先处理"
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

    <!-- 详情弹窗 -->
    <a-modal v-model:open="detailVisible" :title="`公司详情 · ${current?.name}`" width="700px" :footer="null">
      <a-descriptions v-if="current" :column="2" bordered size="small">
        <a-descriptions-item label="ID">{{ current.id }}</a-descriptions-item>
        <a-descriptions-item label="公司名称">{{ current.name }}</a-descriptions-item>
        <a-descriptions-item label="联系人">{{ current.contactPerson }}</a-descriptions-item>
        <a-descriptions-item label="联系电话">{{ current.phone }}</a-descriptions-item>
        <a-descriptions-item label="地址" :span="2">{{ current.address }}</a-descriptions-item>
        <a-descriptions-item label="营业时间">{{ current.workTime || current.businessHours }}</a-descriptions-item>
        <a-descriptions-item label="时薪">¥{{ current.hourlyRate }}/小时</a-descriptions-item>
        <a-descriptions-item label="评分">
          <a-rate :value="current.rating" disabled allow-half style="font-size: 13px" />
          {{ current.rating }}
        </a-descriptions-item>
        <a-descriptions-item label="订单数">{{ current.orderCount }}</a-descriptions-item>
        <a-descriptions-item label="员工数">{{ current.staffCount }}</a-descriptions-item>
        <a-descriptions-item label="认证">
          <a-tag v-if="current.verified" color="blue">已认证</a-tag>
          <span v-else>未认证</span>
        </a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-tag :color="statusColor(current.status)">{{ statusLabel(current.status) }}</a-tag>
        </a-descriptions-item>
        <a-descriptions-item v-if="current.description" label="简介" :span="2">
          {{ current.description }}
        </a-descriptions-item>
      </a-descriptions>
    </a-modal>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="editVisible"
      :title="editForm.id ? '编辑公司' : '新增公司'"
      width="720px"
      :confirm-loading="submitting"
      :mask-closable="false"
      @ok="submit"
      @cancel="editVisible = false"
    >
      <a-form ref="formRef" :model="editForm" :rules="rules" layout="vertical">
        <a-row :gutter="16">
          <a-col :span="16">
            <a-form-item label="公司名称" name="name">
              <a-input v-model:value="editForm.name" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="Logo">
              <ImageUploader v-model="editForm.logo" category="companies" hint="Logo&#10;≤2MB" :max-size="2" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="联系人" name="contactPerson">
              <a-input v-model:value="editForm.contactPerson" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="联系电话" name="phone">
              <a-input v-model:value="editForm.phone" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="时薪 (元/小时)">
              <a-input-number v-model:value="editForm.hourlyRate" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="地址" name="address">
              <a-input v-model:value="editForm.address" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="简介">
              <a-textarea v-model:value="editForm.description" :rows="3" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="是否认证">
              <a-switch v-model:checked="editForm.verified" />
            </a-form-item>
          </a-col>
          <a-col :span="16">
            <a-form-item label="状态" name="status">
              <a-radio-group v-model:value="editForm.status">
                <a-radio value="ACTIVE">正常</a-radio>
                <a-radio value="INACTIVE">禁用</a-radio>
                <a-radio value="SUSPENDED">暂停</a-radio>
              </a-radio-group>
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
import { housekeepingApi, type HousekeepingCompany } from '@/api/housekeeping'
import { buildImageUrl } from '@/utils/format'
import ImageUploader from '@/components/ImageUploader.vue'

function statusColor(status: string) {
  return { ACTIVE: 'green', INACTIVE: 'default', SUSPENDED: 'orange' }[status] || 'default'
}
function statusLabel(status: string) {
  return { ACTIVE: '正常', INACTIVE: '禁用', SUSPENDED: '暂停' }[status] || status
}

const loading = ref(false)
const list = ref<HousekeepingCompany[]>([])
const query = reactive({ keyword: undefined as string | undefined, status: undefined as string | undefined })
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const detailVisible = ref(false)
const current = ref<HousekeepingCompany | null>(null)

const editVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editForm = reactive<Partial<HousekeepingCompany>>({
  id: undefined,
  name: '',
  logo: '',
  contactPerson: '',
  phone: '',
  address: '',
  description: '',
  hourlyRate: 50,
  verified: false,
  status: 'ACTIVE'
})

const rules: Record<string, Rule[]> = {
  name: [{ required: true, message: '请输入公司名称' }],
  contactPerson: [{ required: true, message: '请输入联系人' }],
  phone: [{ required: true, message: '请输入联系电话' }],
  address: [{ required: true, message: '请输入地址' }],
  status: [{ required: true, message: '请选择状态' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: 'Logo', key: 'logo', width: 70 },
  { title: '公司名称', dataIndex: 'name', key: 'name' },
  { title: '联系人', dataIndex: 'contactPerson', key: 'contactPerson', width: 100 },
  { title: '电话', dataIndex: 'phone', key: 'phone', width: 130 },
  { title: '评分', key: 'rating', width: 160 },
  { title: '订单数', dataIndex: 'orderCount', key: 'orderCount', width: 80 },
  { title: '认证', key: 'verified', width: 80 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
]

async function fetchList() {
  loading.value = true
  try {
    const res = await housekeepingApi.adminCompanyList({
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

function openDetail(record: HousekeepingCompany) {
  current.value = record
  detailVisible.value = true
}

function openCreate() {
  Object.assign(editForm, {
    id: undefined,
    name: '',
    logo: '',
    contactPerson: '',
    phone: '',
    address: '',
    description: '',
    hourlyRate: 50,
    verified: false,
    status: 'ACTIVE'
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: HousekeepingCompany) {
  Object.assign(editForm, {
    id: record.id,
    name: record.name,
    logo: record.logo,
    contactPerson: record.contactPerson,
    phone: record.phone,
    address: record.address,
    description: record.description,
    hourlyRate: record.hourlyRate,
    verified: record.verified,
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
      await housekeepingApi.companyUpdate(editForm.id, payload)
      message.success('更新成功')
    } else {
      await housekeepingApi.companyCreate(payload)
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

async function removeItem(record: HousekeepingCompany) {
  try {
    await housekeepingApi.companyRemove(record.id)
    fetchList()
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
