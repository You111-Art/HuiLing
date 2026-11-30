<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="特产名称"
          style="width: 200px"
          @search="applyFilter"
        />
        <a-select
          v-model:value="query.townId"
          placeholder="所属乡镇"
          style="width: 150px"
          allow-clear
          @change="applyFilter"
        >
          <a-select-option v-for="t in towns" :key="t.id" :value="t.id">{{ t.name }}</a-select-option>
        </a-select>
        <a-select
          v-model:value="query.category"
          placeholder="分类"
          style="width: 130px"
          allow-clear
          @change="applyFilter"
        >
          <a-select-option v-for="c in categories" :key="c" :value="c">{{ c }}</a-select-option>
        </a-select>
        <a-select
          v-model:value="query.status"
          placeholder="状态"
          style="width: 110px"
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
        <template v-if="column.key === 'townName'">{{ towns.find(t => t.id === record.townId)?.name || '—' }}</template>
        <template v-else-if="column.key === 'image'">
          <a-image
            v-if="record.image"
            :src="buildImageUrl(record.image)"
            :width="60"
            :height="40"
            style="object-fit: cover; border-radius: 4px"
          />
          <span v-else class="text-gray">—</span>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="record.status === 'ACTIVE' ? 'green' : 'default'">
            {{ record.status === 'ACTIVE' ? '启用' : '禁用' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openDetail(record)">详情</a-button>
            <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
            <a-popconfirm
              title="确认删除该特产？"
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
    <a-modal
      v-model:open="detailVisible"
      :title="`特产详情 · ${current?.name}`"
      width="720px"
      :footer="null"
    >
      <a-descriptions v-if="current" :column="2" bordered size="small">
        <a-descriptions-item label="ID">{{ current.id }}</a-descriptions-item>
        <a-descriptions-item label="名称">{{ current.name }}</a-descriptions-item>
        <a-descriptions-item label="所属乡镇">{{ towns.find(t => t.id === current?.townId)?.name || '—' }}</a-descriptions-item>
        <a-descriptions-item label="分类">{{ current.category }}</a-descriptions-item>
        <a-descriptions-item label="简介" :span="2">{{ current.shortDesc }}</a-descriptions-item>
        <a-descriptions-item label="产地">{{ current.origin }}</a-descriptions-item>
        <a-descriptions-item label="价格">{{ current.price }}</a-descriptions-item>
        <a-descriptions-item label="季节">{{ current.season }}</a-descriptions-item>
        <a-descriptions-item label="联系电话">{{ current.contactPhone }}</a-descriptions-item>
        <a-descriptions-item label="浏览量">{{ current.viewCount }}</a-descriptions-item>
        <a-descriptions-item label="销量">{{ current.salesCount }}</a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-tag :color="current.status === 'ACTIVE' ? 'green' : 'default'">
            {{ current.statusDesc || current.status }}
          </a-tag>
        </a-descriptions-item>
        <a-descriptions-item v-if="current.description" label="详细描述" :span="2">
          {{ current.description }}
        </a-descriptions-item>
      </a-descriptions>
    </a-modal>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="editVisible"
      :title="editForm.id ? '编辑特产' : '新增特产'"
      width="720px"
      :confirm-loading="submitting"
      :mask-closable="false"
      @ok="submit"
      @cancel="editVisible = false"
    >
      <a-form ref="formRef" :model="editForm" :rules="rules" layout="vertical">
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="名称" name="name">
              <a-input v-model:value="editForm.name" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="所属乡镇" name="townId">
              <a-select v-model:value="editForm.townId" placeholder="选择乡镇" show-search>
                <a-select-option v-for="t in towns" :key="t.id" :value="t.id">
                  {{ t.name }}
                </a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="简介">
              <a-input v-model:value="editForm.shortDesc" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="封面图">
              <ImageUploader v-model="editForm.image" category="towns" hint="特产封面&#10;≤5MB" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="分类">
              <a-input v-model:value="editForm.category" placeholder="如：茶叶、水果" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="产地">
              <a-input v-model:value="editForm.origin" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="价格">
              <a-input v-model:value="editForm.price" placeholder="如：¥58/500g" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="季节">
              <a-input v-model:value="editForm.season" placeholder="如：春夏" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="联系电话">
              <a-input v-model:value="editForm.contactPhone" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="详细描述">
              <a-textarea v-model:value="editForm.description" :rows="3" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="营养价值">
              <a-textarea v-model:value="editForm.nutritionalValue" :rows="2" />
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
          <a-col :span="12">
            <a-form-item label="排序权重">
              <a-input-number v-model:value="editForm.sortOrder" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="相册图片地址">
              <a-select mode="tags" v-model:value="editForm.images" placeholder="输入后按回车添加" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="特色标签">
              <a-select mode="tags" v-model:value="editForm.features" placeholder="输入后按回车添加" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="认证">
              <a-select mode="tags" v-model:value="editForm.certification" placeholder="输入后按回车添加" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="保存方式">
              <a-input v-model:value="editForm.storageMethod" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="制作工艺">
              <a-input v-model:value="editForm.productionProcess" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="购买渠道">
              <a-select mode="tags" v-model:value="editForm.purchaseChannels" placeholder="输入后按回车添加" />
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
import { townCultureApi, type Specialty, type Town } from '@/api/townCulture'
import { buildImageUrl } from '@/utils/format'
import ImageUploader from '@/components/ImageUploader.vue'

const loading = ref(false)
const allList = ref<Specialty[]>([])
const towns = ref<Town[]>([])
const categories = ref<string[]>([])

const query = reactive({
  keyword: '',
  townId: undefined as number | undefined,
  category: undefined as string | undefined,
  status: undefined as string | undefined
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const detailVisible = ref(false)
const current = ref<Specialty | null>(null)

const editVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editForm = reactive<Partial<Specialty>>({
  id: undefined,
  purchaseChannels: [],
  productionProcess: '',
  storageMethod: '',
  certification: [],
  features: [],
  images: [],
  name: '',
  townId: undefined,
  shortDesc: '',
  description: '',
  image: '',
  category: '',
  origin: '',
  price: '',
  season: '',
  nutritionalValue: '',
  contactPhone: '',
  status: 'ACTIVE',
  sortOrder: 0
})

const rules: Record<string, Rule[]> = {
  name: [{ required: true, message: '请输入名称' }],
  townId: [{ required: true, message: '请选择所属乡镇' }],
  status: [{ required: true, message: '请选择状态' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '图片', key: 'image', width: 80 },
  { title: '名称', dataIndex: 'name', key: 'name' },
  { title: '所属乡镇', dataIndex: 'townName', key: 'townName', width: 110 },
  { title: '分类', dataIndex: 'category', key: 'category', width: 100 },
  { title: '价格', dataIndex: 'price', key: 'price', width: 110 },
  { title: '销量', dataIndex: 'salesCount', key: 'salesCount', width: 80 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
]

const filteredList = computed(() => {
  let data = allList.value
  if (query.keyword) {
    const kw = query.keyword.toLowerCase()
    data = data.filter(s => s.name.toLowerCase().includes(kw))
  }
  if (query.townId) data = data.filter(s => s.townId === query.townId)
  if (query.category) data = data.filter(s => s.category === query.category)
  if (query.status) data = data.filter(s => s.status === query.status)
  pagination.total = data.length
  const start = (pagination.current - 1) * pagination.pageSize
  return data.slice(start, start + pagination.pageSize)
})

async function fetchList() {
  loading.value = true
  try {
    allList.value = await townCultureApi.specialtyAll()
    categories.value = [...new Set(allList.value.map(s => s.category).filter(Boolean))] as string[]
    pagination.current = 1
  } catch (e: unknown) {
    message.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function fetchTowns() {
  try {
    towns.value = await townCultureApi.townAll()
  } catch {
    /* ignore */
  }
}

function applyFilter() { pagination.current = 1 }

function resetQuery() {
  query.keyword = ''
  query.townId = undefined
  query.category = undefined
  query.status = undefined
  pagination.current = 1
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
}

function openDetail(record: Specialty) {
  current.value = record
  detailVisible.value = true
}

function openCreate() {
  Object.assign(editForm, {
    id: undefined,
    purchaseChannels: [],
    productionProcess: '',
    storageMethod: '',
    certification: [],
    features: [],
    images: [],
    name: '',
    townId: undefined,
    shortDesc: '',
    description: '',
    image: '',
    category: '',
    origin: '',
    price: '',
    season: '',
    nutritionalValue: '',
    contactPhone: '',
    status: 'ACTIVE',
    sortOrder: 0
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: Specialty) {
  Object.assign(editForm, {
    id: record.id,
    purchaseChannels: record.purchaseChannels ?? [],
    productionProcess: record.productionProcess ?? '',
    storageMethod: record.storageMethod ?? '',
    certification: record.certification ?? [],
    features: record.features ?? [],
    images: record.images ?? [],
    name: record.name,
    townId: record.townId,
    shortDesc: record.shortDesc,
    description: record.description,
    image: record.image,
    category: record.category,
    origin: record.origin,
    price: record.price,
    season: record.season,
    nutritionalValue: record.nutritionalValue,
    contactPhone: record.contactPhone,
    status: record.status,
    sortOrder: record.sortOrder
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
      await townCultureApi.specialtyUpdate(editForm.id, payload)
      message.success('更新成功')
    } else {
      await townCultureApi.specialtyCreate(payload)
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

async function removeItem(record: Specialty) {
  try {
    await townCultureApi.specialtyRemove(record.id)
    allList.value = allList.value.filter(s => s.id !== record.id)
    message.success('删除成功')
  } catch (e: unknown) {
    message.error((e as Error).message || '删除失败')
  }
}

onMounted(() => {
  fetchList()
  fetchTowns()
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
.text-gray { color: #999; font-size: 12px; }
</style>
