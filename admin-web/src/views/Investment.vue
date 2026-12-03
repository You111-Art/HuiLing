<template>
  <a-card title="招商服务监管">
    <a-space wrap>
      <a-radio-group v-model:value="mode" :options="['信息发布', '投资者咨询']" option-type="button" @change="changeMode" />
      <a-input v-model:value="keyword" placeholder="搜索标题、内容" allow-clear />
      <a-select v-model:value="status" style="width:140px" :options="statusOptions" />
      <a-button @click="load">刷新</a-button>
      <a-button :loading="loadingBanner" @click="editBanner">横幅背景图</a-button>
      <a-button v-if="mode === '信息发布'" type="primary" @click="edit()">新建信息</a-button>
    </a-space>
    <a-table style="margin-top:20px" row-key="id" :data-source="filtered" :columns="columns" :loading="loading" :scroll="{x:1000}">
      <template #bodyCell="{column,record}">
        <template v-if="column.key === 'status'">{{ labels[record.status] }}</template>
        <a-space v-if="column.key === 'actions'">
          <a-button @click="edit(record)">{{ mode === '信息发布' ? '查看 / 编辑' : '查看 / 回复' }}</a-button>
          <template v-if="mode === '信息发布'">
            <a-button v-if="record.status === 'PENDING'" @click="review(record, 'PUBLISHED')">审核通过</a-button>
            <a-button v-if="record.status === 'PENDING'" danger @click="review(record, 'REJECTED')">驳回</a-button>
            <a-button v-if="record.status === 'PUBLISHED'" danger @click="review(record, 'OFFLINE')">下架</a-button>
          </template>
        </a-space>
      </template>
    </a-table>
    <a-modal v-model:open="bannerOpen" title="招商服务横幅背景图" ok-text="保存"
             :confirm-loading="savingBanner" :ok-button-props="{ disabled: uploadingBanner }"
             :closable="!uploadingBanner && !savingBanner" :mask-closable="false"
             :keyboard="!uploadingBanner && !savingBanner" :cancel-button-props="{ disabled: uploadingBanner || savingBanner }"
             @ok="saveBanner">
      <a-form layout="vertical">
        <a-form-item label="背景图" extra="建议使用宽高比约 4:1 的横图。清空并保存可恢复深蓝色背景。">
          <ImageUploader v-if="bannerOpen" v-model="banner" category="investment" alt="招商服务横幅背景图"
                         show-dimensions @uploading="uploadingBanner = $event" />
        </a-form-item>
      </a-form>
    </a-modal>
    <a-modal v-model:open="open" :title="mode === '投资者咨询' ? '咨询回复' : draft.id ? '信息编辑' : '新建信息（保存后待审核）'" :confirm-loading="saving" :ok-button-props="{ disabled: uploadingSupplement }" @ok="save" width="720px">
      <a-form layout="vertical">
        <template v-if="mode === '信息发布'">
          <a-form-item label="分类" required><a-select v-model:value="draft.category" :options="categories.map(value => ({value}))" /></a-form-item>
          <a-form-item label="标题" required><a-input v-model:value="draft.title" :maxlength="200" /></a-form-item>
          <a-form-item label="信息来源 / 承办部门" required><a-input v-model:value="draft.source" :maxlength="200" /></a-form-item>
          <a-form-item label="发布日期"><a-date-picker v-model:value="draft.publishDate" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择原文发布日期" style="width:100%" /></a-form-item>
          <a-form-item label="正文" required><a-textarea v-model:value="draft.content" :rows="10" :maxlength="20000" placeholder="可分段填写事项介绍、申请材料、办理流程、人才待遇等内容" /></a-form-item>
          <ArticleSupplement v-if="open" category="investment" :initial="draft.supplement"
                             @change="draft.supplement = $event" @uploading="uploadingSupplement = $event" />
          <a-form-item label="原文链接"><a-input v-model:value="draft.originalUrl" :maxlength="2000" placeholder="https://，填写原文或官方服务入口" allow-clear /></a-form-item>
          <p v-if="draft.reason">审核意见 {{draft.reason}}</p>
        </template>
        <template v-else><p style="white-space:pre-wrap">{{draft.content}}</p><a-form-item label="回复内容" required><a-textarea v-model:value="draft.reply" :rows="8" :maxlength="4000" /></a-form-item></template>
      </a-form>
    </a-modal>
    <a-modal v-model:open="reviewOpen" title="审核 / 下架意见" :confirm-loading="saving" @ok="submitReview"><a-textarea v-model:value="reason" placeholder="请填写审核或下架原因" :maxlength="1000" :rows="4" /></a-modal>
  </a-card>
</template>
<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useTodoStore } from '@/store/todos'
import { message } from 'ant-design-vue'
import { request } from '@/api/request'
import ArticleSupplement from '@/components/ArticleSupplement.vue'
import ImageUploader from '@/components/ImageUploader.vue'
import type { SupplementBlock } from '@/api/news'
import { splitArticleContent, articleRequest } from '@/utils/investment-content'

interface Row {
  id?: number
  category: string
  title: string
  content: string
  supplement?: SupplementBlock[]
  source: string
  status: string
  reason: string
  reply: string
  version: number
  publishDate: string | null
  originalUrl: string
}
const categories = ['招商政策', '涉企事项', '营商环境', '人才招商']
const labels: Record<string, string> = { PENDING: '待处理', PUBLISHED: '已发布', REJECTED: '已驳回', OFFLINE: '已下架', REPLIED: '已回复' }
const route = useRoute()
const todos = useTodoStore()
const mode = ref(route.query.mode === 'consultations' ? '投资者咨询' : '信息发布')
const keyword = ref('')
const status = ref(route.query.status === 'PENDING' ? 'PENDING' : '')
const rows = ref<Row[]>([])
const loading = ref(false)
const saving = ref(false)
const uploadingSupplement = ref(false)
const bannerOpen = ref(false)
const banner = ref('')
const loadingBanner = ref(false)
const uploadingBanner = ref(false)
const savingBanner = ref(false)

async function editBanner() {
  if (loadingBanner.value) return
  loadingBanner.value = true
  try {
    const settings = await request<{ bannerImage: string }>({ url: '/home/investment/page-settings' })
    banner.value = settings.bannerImage
    bannerOpen.value = true
  } finally { loadingBanner.value = false }
}

async function saveBanner() {
  if (uploadingBanner.value || savingBanner.value) return
  savingBanner.value = true
  try {
    await request({ url: '/admin/investment/page-settings', method: 'PUT', data: { bannerImage: banner.value } })
    bannerOpen.value = false
    message.success('横幅背景图已保存')
  } finally { savingBanner.value = false }
}
const open = ref(false)
const reviewOpen = ref(false)
const reason = ref('')
const targetStatus = ref('')
const blank = (): Row => ({ category: categories[0], title: '', content: '', source: '', status: 'PENDING', reason: '', reply: '', version: 0, publishDate: null, originalUrl: '' })
const draft = ref<Row>(blank())
const statusOptions = computed(() => [
  { value: '', label: '全部状态' },
  ...Object.entries(labels).filter(([key]) => mode.value === '信息发布' ? key !== 'REPLIED' : ['PENDING', 'REPLIED'].includes(key)).map(([value, label]) => ({ value, label }))
])
const filtered = computed(() => rows.value.filter(row =>
  (!status.value || row.status === status.value) && [row.title, row.content, row.reply].some(value => (value || '').includes(keyword.value))
))
const columns = computed(() => [
  ...(mode.value === '信息发布'
    ? [{ title: '分类', dataIndex: 'category' }, { title: '标题', dataIndex: 'title' }]
    : [{ title: '咨询人ID', dataIndex: 'user_id' }, { title: '咨询内容', dataIndex: 'content', ellipsis: true }, { title: '回复', dataIndex: 'reply', ellipsis: true }]),
  { title: '状态', key: 'status' }, { title: '创建时间', dataIndex: 'created' }, { title: '操作', key: 'actions' }
])
const endpoint = () => '/admin/investment/' + (mode.value === '信息发布' ? 'articles' : 'consultations')
let generation = 0
async function load() {
  const current = ++generation
  loading.value = true
  try {
    const result = await request<Row[]>({ url: endpoint() })
    if (current === generation) rows.value = result
  } finally {
    if (current === generation) loading.value = false
  }
}
function changeMode() {
  status.value = ''
  rows.value = []
  load()
}
function edit(row?: Row) {
  uploadingSupplement.value = false
  draft.value = row ? { ...row } : blank()
  if (row && mode.value === '信息发布') Object.assign(draft.value, splitArticleContent(row))
  open.value = true
}
async function save() {
  if (saving.value || uploadingSupplement.value) return
  const article = mode.value === '信息发布'
  const valid = article ? [draft.value.title, draft.value.source, draft.value.content].every(value => value.trim()) : draft.value.reply?.trim()
  if (!valid) return message.warning('请填写必填内容')
  if (article) {
    draft.value.originalUrl = draft.value.originalUrl.trim()
    if (draft.value.originalUrl) {
      try {
        const url = new URL(draft.value.originalUrl)
        if (!['http:', 'https:'].includes(url.protocol)) throw new Error('Invalid protocol')
      } catch {
        return message.warning('请输入有效的 http:// 或 https:// 原文链接')
      }
    }
  }
  saving.value = true
  try {
    const id = draft.value.id
    const url = article ? endpoint() + (id ? '/' + id + '?version=' + draft.value.version : '') : endpoint() + '/' + id + '/reply'
    const data = article
      ? articleRequest(draft.value)
      : { reply: draft.value.reply.trim(), version: draft.value.version }
    await request({ url, method: article && id ? 'PUT' : 'POST', data })
    void todos.refresh(true)
    open.value = false
    message.success('已保存')
    await load()
  } finally { saving.value = false }
}
function review(row: Row, next: string) {
  draft.value = { ...row }
  targetStatus.value = next
  reason.value = ''
  reviewOpen.value = true
}
async function submitReview() {
  if (saving.value) return
  if (!reason.value.trim()) return message.warning('请填写意见')
  saving.value = true
  try {
    await request({ url: '/admin/investment/articles/' + draft.value.id + '/review', method: 'POST', data: { status: targetStatus.value, reason: reason.value, version: draft.value.version } })
    void todos.refresh(true)
    reviewOpen.value = false
    message.success('处理完成')
    await load()
  } finally { saving.value = false }
}
onMounted(load)
</script>
