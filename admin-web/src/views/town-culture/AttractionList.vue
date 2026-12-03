<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="景点名称"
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
          v-model:value="query.type"
          placeholder="景点类型"
          style="width: 130px"
          allow-clear
          @change="applyFilter"
        >
          <a-select-option v-for="tp in attractionTypes" :key="tp" :value="tp">{{ tp }}</a-select-option>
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
        <template v-else-if="column.key === 'rating'">
          <a-rate :value="record.rating" disabled allow-half style="font-size: 14px" />
          <span style="margin-left: 4px; font-size: 12px">{{ record.rating }}</span>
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
              title="确认删除该景点？"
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
      :title="`景点详情 · ${current?.name}`"
      width="720px"
      :footer="null"
    >
      <TownGallery v-if="current && detailVisible" :image="current.image" :images="current.images" :name="current.name" />
      <a-descriptions v-if="current" :column="2" bordered size="small">
        <a-descriptions-item label="ID">{{ current.id }}</a-descriptions-item>
        <a-descriptions-item label="名称">{{ current.name }}</a-descriptions-item>
        <a-descriptions-item label="所属乡镇">{{ towns.find(t => t.id === current?.townId)?.name || '—' }}</a-descriptions-item>
        <a-descriptions-item label="类型">{{ current.type }}</a-descriptions-item>
        <a-descriptions-item label="简介" :span="2">{{ current.shortDesc }}</a-descriptions-item>
        <a-descriptions-item label="位置">{{ current.location }}</a-descriptions-item>
        <a-descriptions-item label="地图坐标">
          <a v-if="mapLink(current.coordinates)" :href="mapLink(current.coordinates, current.name)" target="_blank" rel="noopener noreferrer">{{ current.coordinates }} · 查看地图</a>
          <span v-else>{{ current.coordinates || '未设置' }}</span>
        </a-descriptions-item>
        <a-descriptions-item label="评分">
          <a-rate :value="current.rating" disabled allow-half style="font-size: 14px" />
          {{ current.rating }}
        </a-descriptions-item>
        <a-descriptions-item label="开放时间">{{ current.openTime }}</a-descriptions-item>
        <a-descriptions-item label="门票">{{ current.ticket }}</a-descriptions-item>
        <a-descriptions-item label="联系电话">{{ current.contactPhone }}</a-descriptions-item>
        <a-descriptions-item label="官网">{{ current.website }}</a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-tag :color="current.status === 'ACTIVE' ? 'green' : 'default'">
            {{ current.statusDesc || current.status }}
          </a-tag>
        </a-descriptions-item>
        <a-descriptions-item label="浏览量">{{ current.viewCount }}</a-descriptions-item>
        <a-descriptions-item v-if="current.description" label="详细描述" :span="2">
          {{ current.description }}
        </a-descriptions-item>
      </a-descriptions>
    </a-modal>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="editVisible"
      :title="editForm.id ? '编辑景点' : '新增景点'"
      width="720px"
      :confirm-loading="submitting"
      :ok-button-props="{ disabled: galleryUploading || coverUploading }"
      :cancel-button-props="{ disabled: galleryUploading || coverUploading }"
      :closable="!galleryUploading && !coverUploading"
      :keyboard="!galleryUploading && !coverUploading"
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
              <ImageUploader v-model="editForm.image" category="towns" hint="景点封面&#10;≤5MB" @uploading="coverUploading = $event" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="类型">
              <a-input v-model:value="editForm.type" placeholder="如：自然风光、文化古迹" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="开放时间">
              <a-input v-model:value="editForm.openTime" placeholder="如：08:00-18:00" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="门票">
              <a-input v-model:value="editForm.ticket" placeholder="如：免费 / 50元" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="位置">
              <a-input v-model:value="editForm.location" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="联系电话">
              <a-input v-model:value="editForm.contactPhone" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="详细描述">
              <a-textarea v-model:value="editForm.description" :rows="4" />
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
            <a-form-item label="详情轮播图" extra="封面为首图，其余图片按添加顺序播放。上传时自动压缩。">
              <a-select mode="tags" v-model:value="editForm.images" placeholder="上传图片或输入图片地址" />
              <ImageUploader category="towns" :max-size="20" hint="添加轮播图（≤20MB）"
                @uploaded="addGalleryPhoto" @uploading="galleryUploading = $event" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="特色标签">
              <a-select mode="tags" v-model:value="editForm.features" placeholder="输入后按回车添加" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="地图坐标" extra="在高德地图中搜索地址或点击选点，将复制的经纬度粘贴到这里。">
              <a-input v-model:value="editForm.coordinates" placeholder="经度,纬度" />
              <a-space>
                <a href="https://lbs.amap.com/tools/picker" target="_blank" rel="noopener noreferrer">地图选点</a>
                <a v-if="mapLink(editForm.coordinates)" :href="mapLink(editForm.coordinates, editForm.name)" target="_blank" rel="noopener noreferrer">核对位置</a>
              </a-space>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="评分">
              <a-input-number v-model:value="editForm.rating" :min="0" :max="5" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="推荐季节">
              <a-input v-model:value="editForm.bestSeason" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="配套设施">
              <a-select mode="tags" v-model:value="editForm.facilities" placeholder="输入后按回车添加" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="网站">
              <a-input v-model:value="editForm.website" />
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
import { townCultureApi, type Attraction, type Town } from '@/api/townCulture'
import { buildImageUrl } from '@/utils/format'
import ImageUploader from '@/components/ImageUploader.vue'
import TownGallery from '@/components/TownGallery.vue'
import { mapLink, normalizeCoordinates } from '@/utils/townMap'

const loading = ref(false)
const allList = ref<Attraction[]>([])
const towns = ref<Town[]>([])
const attractionTypes = ref<string[]>([])

const query = reactive({
  keyword: '',
  townId: undefined as number | undefined,
  type: undefined as string | undefined,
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
const current = ref<Attraction | null>(null)

const editVisible = ref(false)
const galleryUploading = ref(false)
const coverUploading = ref(false)

function addGalleryPhoto(photo: { relativePath: string }) {
  editForm.images = [...(editForm.images || []), photo.relativePath]
}
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editForm = reactive<Partial<Attraction>>({
  id: undefined,
  website: '',
  facilities: [],
  bestSeason: '',
  rating: undefined,
  coordinates: '',
  features: [],
  images: [],
  name: '',
  townId: undefined,
  shortDesc: '',
  description: '',
  image: '',
  type: '',
  openTime: '',
  ticket: '',
  location: '',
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
  { title: '类型', dataIndex: 'type', key: 'type', width: 100 },
  { title: '评分', key: 'rating', width: 160 },
  { title: '浏览量', dataIndex: 'viewCount', key: 'viewCount', width: 90 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
]

const filteredList = computed(() => {
  let data = allList.value
  if (query.keyword) {
    const kw = query.keyword.toLowerCase()
    data = data.filter(a => a.name.toLowerCase().includes(kw))
  }
  if (query.townId) data = data.filter(a => a.townId === query.townId)
  if (query.type) data = data.filter(a => a.type === query.type)
  if (query.status) data = data.filter(a => a.status === query.status)
  pagination.total = data.length
  const start = (pagination.current - 1) * pagination.pageSize
  return data.slice(start, start + pagination.pageSize)
})

async function fetchList() {
  loading.value = true
  try {
    allList.value = await townCultureApi.attractionAll()
    attractionTypes.value = [...new Set(allList.value.map(a => a.type).filter(Boolean))] as string[]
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
  query.type = undefined
  query.status = undefined
  pagination.current = 1
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
}

function openDetail(record: Attraction) {
  current.value = record
  detailVisible.value = true
}

function openCreate() {
  Object.assign(editForm, {
    id: undefined,
    website: '',
    facilities: [],
    bestSeason: '',
    rating: undefined,
    coordinates: '',
    features: [],
    images: [],
    name: '',
    townId: undefined,
    shortDesc: '',
    description: '',
    image: '',
    type: '',
    openTime: '',
    ticket: '',
    location: '',
    contactPhone: '',
    status: 'ACTIVE',
    sortOrder: 0
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: Attraction) {
  Object.assign(editForm, {
    id: record.id,
    website: record.website ?? '',
    facilities: record.facilities ?? [],
    bestSeason: record.bestSeason ?? '',
    rating: record.rating ?? undefined,
    coordinates: record.coordinates ?? '',
    features: record.features ?? [],
    images: [...(record.images || [])],
    name: record.name,
    townId: record.townId,
    shortDesc: record.shortDesc,
    description: record.description,
    image: record.image,
    type: record.type,
    openTime: record.openTime,
    ticket: record.ticket,
    location: record.location,
    contactPhone: record.contactPhone,
    status: record.status,
    sortOrder: record.sortOrder
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

async function submit() {
  const coordinates = normalizeCoordinates(editForm.coordinates)
  if (editForm.coordinates?.trim() && !coordinates) {
    message.warning('请输入有效的经度,纬度，例如 118.32789,32.11234')
    return
  }
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  submitting.value = true
  try {
    const payload = { ...editForm, coordinates }
    delete payload.id
    if (editForm.id) {
      await townCultureApi.attractionUpdate(editForm.id, payload)
      message.success('更新成功')
    } else {
      await townCultureApi.attractionCreate(payload)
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

async function removeItem(record: Attraction) {
  try {
    await townCultureApi.attractionRemove(record.id)
    allList.value = allList.value.filter(a => a.id !== record.id)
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
