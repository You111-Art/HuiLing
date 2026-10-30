<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-select
          v-model:value="category"
          placeholder="分类"
          style="width: 140px"
          allow-clear
          @change="fetch"
        >
          <a-select-option v-for="(label, k) in InsuranceCategoryMap" :key="k" :value="k">
            {{ label }}
          </a-select-option>
        </a-select>
      </div>
      <a-space>
        <a-button :loading="loading" @click="fetch">
          <template #icon><ReloadOutlined /></template>
          刷新
        </a-button>
        <a-button type="primary" @click="openCreate">
          <template #icon><PlusOutlined /></template>
          新增产品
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
        <template v-if="column.key === 'image'">
          <a-image
            v-if="record.image"
            :src="buildImageUrl(record.image)"
            :width="60"
            :height="40"
            style="object-fit: cover; border-radius: 4px"
          />
          <span v-else class="text-gray">—</span>
        </template>
        <template v-else-if="column.key === 'category'">
          <a-tag color="blue">{{ InsuranceCategoryMap[record.category] || record.category }}</a-tag>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="record.status === 'ACTIVE' ? 'green' : 'default'">
            {{ record.status === 'ACTIVE' ? '上架' : '下架' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
            <a-popconfirm
              title="确认删除该产品？"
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
      :title="editForm.id ? '编辑保险产品' : '新增保险产品'"
      width="720px"
      :confirm-loading="submitting"
      :mask-closable="false"
      @ok="submit"
      @cancel="editVisible = false"
    >
      <a-form ref="formRef" :model="editForm" :rules="rules" layout="vertical">
        <a-row :gutter="16">
          <a-col :span="16">
            <a-form-item label="产品名称" name="name">
              <a-input v-model:value="editForm.name" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="产品代码">
              <a-input v-model:value="editForm.code" placeholder="唯一编码" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="分类" name="category">
              <a-select v-model:value="editForm.category">
                <a-select-option v-for="(label, k) in InsuranceCategoryMap" :key="k" :value="k">
                  {{ label }}
                </a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="承保公司">
              <a-input v-model:value="editForm.insurer" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="简介">
              <a-input v-model:value="editForm.shortDesc" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="封面图">
              <ImageUploader v-model="editForm.image" category="insurance" hint="产品封面&#10;≤5MB" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="保额下限">
              <a-input-number v-model:value="editForm.coverageAmountMin" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="保额上限">
              <a-input-number v-model:value="editForm.coverageAmountMax" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="保费费率 (%)">
              <a-input-number v-model:value="editForm.premiumRate" :min="0" :step="0.1" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="保期 (月)">
              <a-input-number v-model:value="editForm.termMonths" :min="1" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="计量单位">
              <a-input v-model:value="editForm.unit" placeholder="如 亩、头、台" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="排序">
              <a-input-number v-model:value="editForm.sortOrder" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="详细描述">
              <a-textarea v-model:value="editForm.description" :rows="4" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="状态" name="status">
              <a-radio-group v-model:value="editForm.status">
                <a-radio value="ACTIVE">上架</a-radio>
                <a-radio value="INACTIVE">下架</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, computed } from 'vue'
import { ReloadOutlined, PlusOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import type { FormInstance, Rule } from 'ant-design-vue/es/form'
import { insuranceApi, type InsuranceProduct } from '@/api/insurance'
import { InsuranceCategoryMap } from '@/utils/enum'
import { buildImageUrl } from '@/utils/format'
import ImageUploader from '@/components/ImageUploader.vue'

const loading = ref(false)
const list = ref<InsuranceProduct[]>([])
const category = ref<string | undefined>()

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
const editForm = reactive<Partial<InsuranceProduct>>({
  id: undefined,
  name: '',
  code: '',
  shortDesc: '',
  description: '',
  image: '',
  category: 'CROP',
  insurer: '',
  coverageAmountMin: undefined,
  coverageAmountMax: undefined,
  premiumRate: undefined,
  termMonths: 12,
  unit: '',
  sortOrder: 0,
  status: 'ACTIVE'
})

const rules: Record<string, Rule[]> = {
  name: [{ required: true, message: '请输入产品名称' }],
  category: [{ required: true, message: '请选择分类' }],
  status: [{ required: true, message: '请选择状态' }]
}

const columns = computed(() => [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '图片', key: 'image', width: 80 },
  { title: '名称', dataIndex: 'name', key: 'name' },
  { title: '分类', key: 'category', width: 110 },
  { title: '承保公司', dataIndex: 'insurer', key: 'insurer', width: 140 },
  { title: '费率', dataIndex: 'premiumRate', key: 'premiumRate', width: 80 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 160, fixed: 'right' as const }
])

async function fetch() {
  loading.value = true
  try {
    const res = await insuranceApi.products({
      page: pagination.current - 1,
      size: pagination.pageSize,
      category: category.value
    })
    list.value = res.content
    pagination.total = res.totalElements
  } catch (e: unknown) {
    message.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  fetch()
}

function openCreate() {
  Object.assign(editForm, {
    id: undefined,
    name: '',
    code: '',
    shortDesc: '',
    description: '',
    image: '',
    category: 'CROP',
    insurer: '',
    coverageAmountMin: undefined,
    coverageAmountMax: undefined,
    premiumRate: undefined,
    termMonths: 12,
    unit: '',
    sortOrder: 0,
    status: 'ACTIVE'
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: InsuranceProduct) {
  Object.assign(editForm, {
    id: record.id,
    name: record.name,
    code: (record as unknown as { code?: string }).code,
    shortDesc: (record as unknown as { shortDesc?: string }).shortDesc,
    description: record.description,
    image: (record as unknown as { image?: string }).image,
    category: record.category,
    insurer: (record as unknown as { insurer?: string }).insurer,
    coverageAmountMin: (record as unknown as { coverageAmountMin?: number }).coverageAmountMin,
    coverageAmountMax: (record as unknown as { coverageAmountMax?: number }).coverageAmountMax,
    premiumRate: (record as unknown as { premiumRate?: number }).premiumRate,
    termMonths: (record as unknown as { termMonths?: number }).termMonths,
    unit: (record as unknown as { unit?: string }).unit,
    sortOrder: record.sortOrder,
    status: (record as unknown as { status?: string }).status || 'ACTIVE'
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
      await insuranceApi.productUpdate(editForm.id, payload)
      message.success('更新成功')
    } else {
      await insuranceApi.productCreate(payload)
      message.success('创建成功')
    }
    editVisible.value = false
    fetch()
  } catch (e: unknown) {
    message.error((e as Error).message || '保存失败')
  } finally {
    submitting.value = false
  }
}

async function removeItem(record: InsuranceProduct) {
  try {
    await insuranceApi.productRemove(record.id)
    fetch()
    message.success('删除成功')
  } catch (e: unknown) {
    message.error((e as Error).message || '删除失败')
  }
}

onMounted(fetch)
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
