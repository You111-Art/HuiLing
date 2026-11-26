<template>
  <div class="page-container">
    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="标题关键字"
          style="width: 200px"
          @search="fetch"
        />
        <a-select
          v-model:value="query.status"
          placeholder="状态"
          style="width: 120px"
          allow-clear
          @change="fetch"
        >
          <a-select-option v-for="(v, k) in NewsStatusMap" :key="k" :value="k">
            {{ v.label }}
          </a-select-option>
        </a-select>
        <a-select
          v-model:value="query.category"
          placeholder="分类"
          style="width: 140px"
          allow-clear
          @change="fetch"
        >
          <a-select-option v-for="c in (policyMode ? policyCategories : categories)" :key="c" :value="c">{{ c }}</a-select-option>
        </a-select>
        <a-button @click="resetQuery">重置</a-button>
      </div>
      <a-space>
        <a-button :loading="loading" @click="fetch">
          <template #icon><ReloadOutlined /></template>
          刷新
        </a-button>
        <a-button type="primary" @click="openCreate">
          <template #icon><PlusOutlined /></template>
          新增{{ policyMode ? '政策' : '' }}
        </a-button>
      </a-space>
    </div>

    <!-- 列表 -->
    <a-table
      :columns="columns"
      :data-source="list"
      :loading="loading"
      :pagination="pagination"
      row-key="id"
      :scroll="{ x: 1100 }"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'cover'">
          <a-image
            v-if="record.image"
            :src="buildImageUrl(record.image)"
            :width="80"
            :height="50"
            style="object-fit: cover; border-radius: 4px"
          />
          <span v-else class="text-gray">—</span>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="NewsStatusMap[record.status]?.color">
            {{ record.status === 'PUBLISHED' && record.publishTime && dayjs(record.publishTime).isAfter(dayjs())
                ? '定时发布' : NewsStatusMap[record.status]?.label }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'important'">
          <a-tag v-if="record.important" color="red">重要</a-tag>
          <span v-else class="text-gray">—</span>
        </template>
        <template v-else-if="column.key === 'publishTime'">
          {{ formatDateTime(record.publishTime) }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
            <a-button type="link" size="small" @click="toggleImportant(record)">
              {{ record.important ? '取消重要' : '标为重要' }}
            </a-button>
            <a-dropdown>
              <a-button type="link" size="small">状态<DownOutlined /></a-button>
              <template #overlay>
                <a-menu @click="(info: any) => changeStatus(record, String(info.key))">
                  <a-menu-item key="DRAFT">草稿</a-menu-item>
                  <a-menu-item key="PUBLISHED">发布</a-menu-item>
                  <a-menu-item key="ARCHIVED">归档</a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
            <a-popconfirm
              :title="'确认删除该' + itemName + '？删除后无法恢复。'"
              ok-text="删除"
              ok-type="danger"
              @confirm="removeNews(record)"
            >
              <a-button type="link" size="small" danger>删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 新增/编辑 弹窗 -->
    <a-modal
      v-model:open="editVisible"
      :title="(editForm.id ? '编辑' : '新增') + itemName"
      width="800px"
      :confirm-loading="submitting"
      :mask-closable="false"
      @ok="submit"
      @cancel="editVisible = false"
    >
      <a-form ref="formRef" :model="editForm" :rules="rules" layout="vertical">
        <a-row :gutter="16">
          <a-col :span="24">
            <a-form-item label="标题" name="title">
              <a-input v-model:value="editForm.title" :placeholder="'请输入' + itemName + '标题'" />
            </a-form-item>
          </a-col>

          <a-col :span="8">
            <a-form-item label="分类" name="category">
              <a-select v-if="policyMode" v-model:value="editForm.category" placeholder="请选择政策分类">
                <a-select-option v-for="c in policyCategories" :key="c" :value="c">{{ c }}</a-select-option>
              </a-select>
              <a-input v-else v-model:value="editForm.category" placeholder="如：政策 / 新闻 / 活动" />
            </a-form-item>
          </a-col>

          <a-col :span="8">
            <a-form-item label="作者" name="author">
              <a-input v-model:value="editForm.author" placeholder="作者署名" />
            </a-form-item>
          </a-col>

          <a-col :span="8">
            <a-form-item label="来源" name="source">
              <a-input v-model:value="editForm.source" placeholder="来源" />
            </a-form-item>
          </a-col>

          <a-col :span="24">
            <a-form-item label="摘要" name="summary">
              <a-textarea v-model:value="editForm.summary" :rows="2" placeholder="一段简短摘要（可选）" />
            </a-form-item>
          </a-col>

          <a-col :span="12">
            <a-form-item label="封面图">
              <ImageUploader v-model="editForm.image" category="news" hint="上传封面&#10;≤5MB" />
            </a-form-item>
          </a-col>

          <a-col :span="12">
            <a-form-item label="状态" name="status">
              <a-radio-group v-model:value="editForm.status">
                <a-radio value="DRAFT">草稿</a-radio>
                <a-radio value="PUBLISHED">发布</a-radio>
                <a-radio value="ARCHIVED">归档</a-radio>
              </a-radio-group>
            </a-form-item>
            <a-form-item label="发布时间" name="publishTime"
              help="选择“发布”后，到设定时间会在小程序展示。">
              <a-date-picker v-model:value="editForm.publishTime" placeholder="选择发布时间" show-time
                value-format="YYYY-MM-DDTHH:mm:ss" format="YYYY-MM-DD HH:mm:ss" :allow-clear="false" />
            </a-form-item>
            <a-form-item label="是否重要">
              <a-switch v-model:checked="editForm.important" />
              <span style="margin-left: 8px; color: #999; font-size: 12px">
                标为重要的新闻在小程序中置顶
              </span>
            </a-form-item>
          </a-col>

          <a-col :span="24">
            <a-form-item label="正文内容" name="content">
              <a-textarea
                v-model:value="editForm.content"
                :rows="10"
                placeholder="支持纯文本或 HTML 富文本"
              />
              <div style="color: #999; font-size: 12px; margin-top: 4px">
                建议使用 HTML 格式：&lt;p&gt;段落&lt;/p&gt; &lt;img src="..." /&gt;
              </div>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, computed } from 'vue'
import { PlusOutlined, ReloadOutlined, DownOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import type { FormInstance, Rule } from 'ant-design-vue/es/form'
import { newsApi, type News } from '@/api/news'
import { NewsStatusMap } from '@/utils/enum'
import { formatDateTime, buildImageUrl } from '@/utils/format'
import dayjs from 'dayjs'
import ImageUploader from '@/components/ImageUploader.vue'

const props = defineProps<{ policyMode?: boolean }>()
const policyCategories = ['惠民政策', '惠企政策', '政策公告']
const itemName = computed(() => props.policyMode ? '政策' : '新闻')
const loading = ref(false)
const list = ref<News[]>([])
const categories = ref<string[]>([])
const submitting = ref(false)
const editVisible = ref(false)
const formRef = ref<FormInstance>()

const query = reactive<{
  keyword?: string
  status?: string
  category?: string
}>({})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

const editForm = reactive<Partial<News>>({
  id: undefined,
  title: '',
  summary: '',
  content: '',
  image: '',
  category: '',
  author: '',
  source: '',
  status: 'DRAFT',
  important: false
})

const rules: Record<string, Rule[]> = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请输入分类', trigger: 'blur' }],
  content: [{ required: true, message: '请输入正文内容', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态' }]
}

const columns = computed(() => [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '封面', key: 'cover', width: 100 },
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '分类', dataIndex: 'category', key: 'category', width: 100 },
  { title: '作者', dataIndex: 'author', key: 'author', width: 100 },
  { title: '状态', key: 'status', width: 90 },
  { title: '重要', key: 'important', width: 80 },
  { title: '阅读', dataIndex: 'viewCount', key: 'viewCount', width: 80 },
  { title: '发布时间', key: 'publishTime', width: 160 },
  { title: '操作', key: 'action', width: 280, fixed: 'right' as const }
])

async function fetch() {
  loading.value = true
  try {
    const loadList = props.policyMode ? newsApi.adminPolicies : newsApi.adminList
    const res = await loadList({
      keyword: query.keyword,
      category: query.category,
      status: query.status,
      page: pagination.current - 1,
      size: pagination.pageSize
    })
    list.value = props.policyMode
      ? res.content.map(item => item.category === '政策速递' ? { ...item, category: '政策公告' } : item)
      : res.content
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
  query.category = undefined
  pagination.current = 1
  fetch()
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  fetch()
}

// ---------- CRUD ----------

function openCreate() {
  Object.assign(editForm, {
    id: undefined,
    title: '',
    summary: '',
    content: '',
    image: '',
    category: props.policyMode ? '惠民政策' : '',
    publishTime: undefined,
    author: '',
    source: '',
    status: 'DRAFT',
    important: false
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: News) {
  Object.assign(editForm, {
    id: record.id,
    title: record.title,
    summary: record.summary,
    content: record.content,
    image: record.image,
    category: props.policyMode && !policyCategories.includes(record.category || '') ? undefined : record.category,
    publishTime: record.publishTime ? dayjs(record.publishTime).format('YYYY-MM-DDTHH:mm:ss') : undefined,
    author: record.author,
    source: record.source,
    status: record.status,
    important: record.important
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
    const payload: Partial<News> = {
      title: editForm.title,
      summary: editForm.summary,
      content: editForm.content,
      image: editForm.image,
      category: editForm.category,
      author: editForm.author,
      source: editForm.source,
      status: editForm.status,
      publishTime: editForm.publishTime,
      important: editForm.important
    }
    if (editForm.id) {
      await newsApi.update(editForm.id, payload)
      message.success('更新成功')
    } else {
      await newsApi.create(payload)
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

async function toggleImportant(record: News) {
  try {
    const updated = await newsApi.update(record.id, { important: !record.important })
    record.important = updated.important
    message.success(record.important ? '已标为重要' : '已取消重要')
  } catch (e: unknown) {
    message.error((e as Error).message || '操作失败')
  }
}

async function changeStatus(record: News, status: string) {
  try {
    await newsApi.update(record.id, { status: status as News['status'] })
    await fetch()
    message.success('状态已更新')
  } catch (e: unknown) {
    message.error((e as Error).message || '操作失败')
  }
}

async function removeNews(record: News) {
  try {
    await newsApi.remove(record.id)
    list.value = list.value.filter(n => n.id !== record.id)
    message.success('删除成功')
  } catch (e: unknown) {
    message.error((e as Error).message || '删除失败')
  }
}

onMounted(async () => {
  try {
    if (!props.policyMode) categories.value = await newsApi.categories()
  } catch {
    /* ignore */
  }
  fetch()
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
