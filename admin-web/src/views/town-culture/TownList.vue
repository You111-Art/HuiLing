<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="乡镇名称"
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

    <!-- 列表 -->
    <a-table
      :columns="columns"
      :data-source="filteredList"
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
        <template v-else-if="column.key === 'status'">
          <a-tag :color="record.status === 'ACTIVE' ? 'green' : 'default'">
            {{ record.status === 'ACTIVE' ? '启用' : '禁用' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'features'">
          <a-tag v-for="f in (record.features || []).slice(0, 3)" :key="f">{{ f }}</a-tag>
          <span v-if="(record.features || []).length > 3" class="text-gray">
            +{{ record.features.length - 3 }}
          </span>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openDetail(record)">详情</a-button>
            <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
            <a-popconfirm
              title="确认删除该乡镇？关联景点/特产需先处理"
              ok-text="删除"
              ok-type="danger"
              @confirm="removeTown(record)"
            >
              <a-button type="link" size="small" danger>删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 详情弹窗 -->
    <a-modal v-model:open="detailVisible" :title="`乡镇详情 · ${current?.name}`" width="700px" :footer="null">
      <TownGallery v-if="current && detailVisible" :image="current.image" :images="current.images" :name="current.name" />
      <a-descriptions v-if="current" :column="2" bordered size="small">
        <a-descriptions-item label="ID">{{ current.id }}</a-descriptions-item>
        <a-descriptions-item label="名称">{{ current.name }}</a-descriptions-item>
        <a-descriptions-item label="简介" :span="2">{{ current.shortDesc }}</a-descriptions-item>
        <a-descriptions-item label="面积">{{ current.area }} km²</a-descriptions-item>
        <a-descriptions-item label="人口">{{ current.population }} 万人</a-descriptions-item>
        <a-descriptions-item label="主要产业">{{ current.industry }}</a-descriptions-item>
        <a-descriptions-item label="位置">{{ current.location }}</a-descriptions-item>
        <a-descriptions-item label="地图坐标">
          <a v-if="mapLink(current.coordinates)" :href="mapLink(current.coordinates, current.name)" target="_blank" rel="noopener noreferrer">{{ current.coordinates }} · 查看地图</a>
          <span v-else>{{ current.coordinates || '未设置' }}</span>
        </a-descriptions-item>
        <a-descriptions-item label="联系电话">{{ current.contactPhone }}</a-descriptions-item>
        <a-descriptions-item label="联系地址" :span="2">{{ current.contactAddress }}</a-descriptions-item>
        <a-descriptions-item label="特色" :span="2">
          <a-tag v-for="f in (current.features || [])" :key="f">{{ f }}</a-tag>
        </a-descriptions-item>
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
      :title="editForm.id ? '编辑乡镇' : '新增乡镇'"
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
              <a-input v-model:value="editForm.name" placeholder="如：枫桥镇" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="主要产业" name="industry">
              <a-input v-model:value="editForm.industry" placeholder="如：茶叶、水稻" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="简介" name="shortDesc">
              <a-input v-model:value="editForm.shortDesc" placeholder="一句话介绍" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="封面图">
              <ImageUploader v-model="editForm.image" category="towns" hint="乡镇封面&#10;≤5MB" @uploading="coverUploading = $event" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="详情轮播图" extra="封面为首图，其余图片按添加顺序播放。上传时自动压缩。">
              <a-select mode="tags" v-model:value="editForm.images" placeholder="上传图片或输入图片地址" />
              <ImageUploader category="towns" :max-size="20" hint="添加轮播图（≤20MB）"
                @uploaded="addGalleryPhoto" @uploading="galleryUploading = $event" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="面积 (km²)">
              <a-input-number v-model:value="editForm.area" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="人口 (万人)">
              <a-input-number v-model:value="editForm.population" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="排序权重">
              <a-input-number v-model:value="editForm.sortOrder" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="位置">
              <a-input v-model:value="editForm.location" placeholder="如：城东5公里" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="联系电话">
              <a-input v-model:value="editForm.contactPhone" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="联系地址">
              <a-input v-model:value="editForm.contactAddress" />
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
                <a-radio value="ACTIVE">启用</a-radio>
                <a-radio value="INACTIVE">禁用</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="特色标签">
              <a-select mode="tags" v-model:value="editForm.features" placeholder="输入后按回车添加" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="代表景点">
              <a-select mode="tags" v-model:value="editForm.attractions" placeholder="输入后按回车添加" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="地方特产">
              <a-select mode="tags" v-model:value="editForm.specialties" placeholder="输入后按回车添加" />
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
import { townCultureApi, type Town } from '@/api/townCulture'
import { buildImageUrl } from '@/utils/format'
import ImageUploader from '@/components/ImageUploader.vue'
import TownGallery from '@/components/TownGallery.vue'
import { mapLink, normalizeCoordinates } from '@/utils/townMap'

const loading = ref(false)
const allList = ref<Town[]>([])
const query = reactive({ keyword: '', status: undefined as string | undefined })
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const detailVisible = ref(false)
const current = ref<Town | null>(null)

const editVisible = ref(false)
const galleryUploading = ref(false)
const coverUploading = ref(false)

function addGalleryPhoto(photo: { relativePath: string }) {
  editForm.images = [...(editForm.images || []), photo.relativePath]
}
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editForm = reactive<Partial<Town>>({
  id: undefined,
  coordinates: '',
  specialties: [],
  attractions: [],
  features: [],
  images: [],
  name: '',
  shortDesc: '',
  description: '',
  image: '',
  area: undefined,
  population: undefined,
  industry: '',
  location: '',
  contactPhone: '',
  contactAddress: '',
  status: 'ACTIVE',
  sortOrder: 0
})

const rules: Record<string, Rule[]> = {
  name: [{ required: true, message: '请输入名称' }],
  status: [{ required: true, message: '请选择状态' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '图片', key: 'image', width: 80 },
  { title: '名称', dataIndex: 'name', key: 'name' },
  { title: '简介', dataIndex: 'shortDesc', key: 'shortDesc', ellipsis: true },
  { title: '特色', key: 'features', width: 200 },
  { title: '浏览量', dataIndex: 'viewCount', key: 'viewCount', width: 90 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
]

const filteredList = computed(() => {
  let data = allList.value
  if (query.keyword) {
    const kw = query.keyword.toLowerCase()
    data = data.filter(t => t.name.toLowerCase().includes(kw))
  }
  if (query.status) {
    data = data.filter(t => t.status === query.status)
  }
  pagination.total = data.length
  const start = (pagination.current - 1) * pagination.pageSize
  return data.slice(start, start + pagination.pageSize)
})

async function fetchList() {
  loading.value = true
  try {
    allList.value = await townCultureApi.townAll()
    pagination.current = 1
  } catch (e: unknown) {
    message.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.keyword = ''
  query.status = undefined
  fetchList()
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
}

function openDetail(record: Town) {
  current.value = record
  detailVisible.value = true
}

function openCreate() {
  Object.assign(editForm, {
    id: undefined,
    coordinates: '',
    specialties: [],
    attractions: [],
    features: [],
    images: [],
    name: '',
    shortDesc: '',
    description: '',
    image: '',
    area: undefined,
    population: undefined,
    industry: '',
    location: '',
    contactPhone: '',
    contactAddress: '',
    status: 'ACTIVE',
    sortOrder: 0
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: Town) {
  Object.assign(editForm, {
    id: record.id,
    coordinates: record.coordinates ?? '',
    specialties: record.specialties ?? [],
    attractions: record.attractions ?? [],
    features: record.features ?? [],
    images: [...(record.images || [])],
    name: record.name,
    shortDesc: record.shortDesc,
    description: record.description,
    image: record.image,
    area: record.area,
    population: record.population,
    industry: record.industry,
    location: record.location,
    contactPhone: record.contactPhone,
    contactAddress: record.contactAddress,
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
      await townCultureApi.townUpdate(editForm.id, payload)
      message.success('更新成功')
    } else {
      await townCultureApi.townCreate(payload)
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

async function removeTown(record: Town) {
  try {
    await townCultureApi.townRemove(record.id)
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
.text-gray { color: #999; font-size: 12px; }
</style>
