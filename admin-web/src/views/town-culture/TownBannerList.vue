<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="标题关键字"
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
          <a-select-option value="SCHEDULED">待发布</a-select-option>
          <a-select-option value="EXPIRED">已过期</a-select-option>
        </a-select>
        <a-button @click="resetQuery">重置</a-button>
      </div>
      <a-space>
        <a-button @click="openSettings">页面文案</a-button>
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
        <template v-if="column.key === 'image'">
          <a-image
            v-if="record.image"
            :src="buildImageUrl(record.image)"
            :width="100"
            :height="56"
            style="object-fit: cover; border-radius: 4px"
          />
          <span v-else class="text-gray">—</span>
        </template>
        <template v-else-if="column.key === 'title'">
          <div>{{ record.title }}</div>
          <div v-if="record.subtitle" class="text-gray">{{ record.subtitle }}</div>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="statusColor(record.status)">
            {{ record.statusDesc || record.status }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'timeRange'">
          <div v-if="record.startTime || record.endTime" style="font-size: 12px">
            <div v-if="record.startTime">开始：{{ record.startTime }}</div>
            <div v-if="record.endTime">结束：{{ record.endTime }}</div>
          </div>
          <span v-else class="text-gray">不限</span>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openDetail(record)">详情</a-button>
            <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
            <a-popconfirm
              title="确认删除该轮播图？"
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
      :title="`轮播图详情 · ${current?.title || 'ID ' + current?.id}`"
      width="680px"
      :footer="null"
    >
      <div v-if="current">
        <div v-if="current.image" style="text-align: center; margin-bottom: 16px">
          <a-image
            :src="buildImageUrl(current.image)"
            style="max-width: 100%; max-height: 300px; object-fit: contain; border-radius: 8px"
          />
        </div>
        <a-descriptions :column="2" bordered size="small">
          <a-descriptions-item label="ID">{{ current.id }}</a-descriptions-item>
          <a-descriptions-item label="排序权重">{{ current.sortOrder }}</a-descriptions-item>
          <a-descriptions-item label="标题">{{ current.title }}</a-descriptions-item>
          <a-descriptions-item label="副标题">{{ current.subtitle }}</a-descriptions-item>
          <a-descriptions-item label="开始时间">{{ current.startTime || '不限' }}</a-descriptions-item>
          <a-descriptions-item label="结束时间">{{ current.endTime || '不限' }}</a-descriptions-item>
          <a-descriptions-item label="点击次数">{{ current.clickCount }}</a-descriptions-item>
          <a-descriptions-item label="状态">
            <a-tag :color="statusColor(current.status)">
              {{ current.statusDesc || current.status }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item v-if="current.description" label="描述" :span="2">
            {{ current.description }}
          </a-descriptions-item>
        </a-descriptions>
      </div>
    </a-modal>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="editVisible"
      :title="editForm.id ? '编辑轮播图' : '新增轮播图'"
      width="640px"
      :confirm-loading="submitting"
      :mask-closable="false"
      @ok="submit"
      @cancel="editVisible = false"
    >
      <a-form ref="formRef" :model="editForm" :rules="rules" layout="vertical">
        <a-form-item label="标题" name="title">
          <a-input v-model:value="editForm.title" />
        </a-form-item>
        <a-form-item label="副标题">
          <a-input v-model:value="editForm.subtitle" />
        </a-form-item>
        <a-form-item label="图片" name="image">
          <ImageUploader v-model="editForm.image" category="banners" hint="文化轮播图&#10;≤5MB&#10;建议 750×300" />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="开始时间">
              <a-date-picker
                v-model:value="editForm.startTime"
                show-time
                value-format="YYYY-MM-DDTHH:mm:ss"
                style="width: 100%"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="结束时间">
              <a-date-picker
                v-model:value="editForm.endTime"
                show-time
                value-format="YYYY-MM-DDTHH:mm:ss"
                style="width: 100%"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="排序权重">
              <a-input-number v-model:value="editForm.sortOrder" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="状态" name="status">
              <a-select v-model:value="editForm.status">
                <a-select-option value="ACTIVE">启用</a-select-option>
                <a-select-option value="INACTIVE">禁用</a-select-option>
                <a-select-option value="SCHEDULED">待发布</a-select-option>
                <a-select-option value="EXPIRED">已过期</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="描述">
              <a-textarea v-model:value="editForm.description" :rows="2" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="跳转类型">
              <a-select v-model:value="editForm.linkType">
                <a-select-option value="NONE">无跳转</a-select-option>
                <a-select-option value="TOWN">乡镇</a-select-option>
                <a-select-option value="ATTRACTION">景点</a-select-option>
                <a-select-option value="SPECIALTY">特产</a-select-option>
                <a-select-option value="EXTERNAL">外部链接</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="目标条目ID">
              <a-input-number v-model:value="editForm.targetId" :min="1" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="外部链接">
              <a-input v-model:value="editForm.externalUrl" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="背景色">
              <a-input v-model:value="editForm.backgroundColor" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="文字颜色">
              <a-input v-model:value="editForm.textColor" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="文字位置">
              <a-select v-model:value="editForm.position">
                <a-select-option value="CENTER">居中</a-select-option>
                <a-select-option value="LEFT">居左</a-select-option>
                <a-select-option value="RIGHT">居右</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>
    <a-modal v-model:open="settingsVisible" title="乡镇风采页面文案" :confirm-loading="savingSettings" @ok="saveSettings">
      <a-form layout="vertical">
        <a-form-item v-for="field in settingsFields" :key="field.key" :label="field.label">
          <a-input v-model:value="settings[field.key]" :maxlength="200" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue'
import { PlusOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import type { FormInstance, Rule } from 'ant-design-vue/es/form'
import { townCultureApi, type TownCultureBanner } from '@/api/townCulture'
import { buildImageUrl } from '@/utils/format'
import ImageUploader from '@/components/ImageUploader.vue'

const settingsVisible = ref(false)
const savingSettings = ref(false)
const settings = ref<Record<string, string>>({})
const settingsFields = [
  { key: 'pageTitle', label: '页面标题' },
  { key: 'searchHint', label: '搜索框提示' },
  { key: 'townTab', label: '乡镇标签' },
  { key: 'townTitle', label: '乡镇栏目标题' },
  { key: 'townIntro', label: '乡镇栏目简介' },
  { key: 'attractionTab', label: '景点标签' },
  { key: 'attractionTitle', label: '景点栏目标题' },
  { key: 'attractionIntro', label: '景点栏目简介' },
  { key: 'specialtyTab', label: '特产标签' },
  { key: 'specialtyTitle', label: '特产栏目标题' },
  { key: 'specialtyIntro', label: '特产栏目简介' },
]
async function openSettings() {
  try {
    settings.value = await townCultureApi.pageSettings()
    settingsVisible.value = true
  } catch { message.error('页面文案加载失败') }
}
async function saveSettings() {
  savingSettings.value = true
  try {
    await townCultureApi.saveSettings(settings.value)
    settingsVisible.value = false
    message.success('页面文案已保存')
  } catch { message.error('保存失败') }
  finally { savingSettings.value = false }
  
}

function statusColor(status?: string) {
  const map: Record<string, string> = {
    ACTIVE: 'green',
    INACTIVE: 'default',
    SCHEDULED: 'blue',
    EXPIRED: 'orange'
  }
  return map[status || ''] || 'default'
}

const loading = ref(false)
const allList = ref<TownCultureBanner[]>([])

const query = reactive({
  keyword: '',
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
const current = ref<TownCultureBanner | null>(null)

const editVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editForm = reactive<Partial<TownCultureBanner>>({
  id: undefined,
  position: 'CENTER',
  textColor: '',
  backgroundColor: '',
  externalUrl: '',
  targetId: undefined,
  linkType: 'NONE',
  title: '',
  subtitle: '',
  image: '',
  description: '',
  startTime: '',
  endTime: '',
  sortOrder: 0,
  status: 'ACTIVE'
})

const rules: Record<string, Rule[]> = {
  title: [{ required: true, message: '请输入标题' }],
  image: [{ required: true, message: '请上传图片' }],
  status: [{ required: true, message: '请选择状态' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '图片', key: 'image', width: 120 },
  { title: '标题', key: 'title' },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 70 },
  { title: '展示时间', key: 'timeRange', width: 160 },
  { title: '点击数', dataIndex: 'clickCount', key: 'clickCount', width: 80 },
  { title: '状态', key: 'status', width: 90 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
]

const filteredList = computed(() => {
  let data = allList.value
  if (query.keyword) {
    const kw = query.keyword.toLowerCase()
    data = data.filter(b => (b.title || '').toLowerCase().includes(kw))
  }
  if (query.status) {
    data = data.filter(b => b.status === query.status)
  }
  pagination.total = data.length
  const start = (pagination.current - 1) * pagination.pageSize
  return data.slice(start, start + pagination.pageSize)
})

async function fetchList() {
  loading.value = true
  try {
    allList.value = await townCultureApi.bannerList()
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
  query.status = undefined
  pagination.current = 1
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
}

function openDetail(record: TownCultureBanner) {
  current.value = record
  detailVisible.value = true
}

function openCreate() {
  Object.assign(editForm, {
    id: undefined,
    position: 'CENTER',
    textColor: '',
    backgroundColor: '',
    externalUrl: '',
    targetId: undefined,
    linkType: 'NONE',
    title: '',
    subtitle: '',
    image: '',
    description: '',
    startTime: '',
    endTime: '',
    sortOrder: 0,
    status: 'ACTIVE'
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: TownCultureBanner) {
  Object.assign(editForm, {
    id: record.id,
    position: record.position ?? 'CENTER',
    textColor: record.textColor ?? '',
    backgroundColor: record.backgroundColor ?? '',
    externalUrl: record.externalUrl ?? '',
    targetId: record.targetId ?? undefined,
    linkType: record.linkType ?? 'NONE',
    title: record.title,
    subtitle: record.subtitle,
    image: record.image,
    description: record.description,
    startTime: record.startTime,
    endTime: record.endTime,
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
      await townCultureApi.bannerUpdate(editForm.id, payload)
      message.success('更新成功')
    } else {
      await townCultureApi.bannerCreate(payload)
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

async function removeItem(record: TownCultureBanner) {
  try {
    await townCultureApi.bannerRemove(record.id)
    allList.value = allList.value.filter(b => b.id !== record.id)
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
