<template>
  <div class="help-page">
    <header class="page-heading">
      <div><h2>帮助中心</h2><p>维护小程序帮助说明，让用户快速找到操作指引。</p></div>
      <a-button v-if="!editing" type="primary" size="large" @click="openEditor()">新增帮助</a-button>
      <a-tag v-else :color="dirty ? 'orange' : 'green'">{{ dirty ? '有未保存的修改' : '内容已同步' }}</a-tag>
    </header>
    <a-alert v-if="failed" type="error" show-icon message="帮助内容加载失败" description="请重新加载后再编辑，避免覆盖已有内容。" class="notice"><template #action><a-button @click="load">重新加载</a-button></template></a-alert>
    <a-alert v-if="saveError" type="error" show-icon message="保存失败，编辑内容已保留" :description="saveError" class="notice" />
    <a-spin :spinning="loading">
      <a-card v-if="!editing" title="全部帮助信息">
        <a-table :data-source="items" :columns="columns" row-key="id" :pagination="{ pageSize: 10, showTotal: (total: number) => `共 ${total} 条帮助` }" :scroll="{ x: 600 }">
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'content'"><div class="summary">{{ record.content }}</div></template>
            <template v-if="column.key === 'action'"><a-button type="link" @click="openEditor(record)">编辑</a-button></template>
          </template>
          <template #emptyText><a-empty description="暂无帮助信息，点击右上角新增帮助" /></template>
        </a-table>
      </a-card>
      <div v-else class="workspace">
        <a-card :title="editingId ? '编辑帮助内容' : '新增帮助'" class="editor">
          <a-form layout="vertical" :model="form">
            <a-form-item label="页面标题" required>
              <a-input v-model:value="form.title" placeholder="例如：帮助中心" :maxlength="100" show-count :disabled="saving || failed" />
            </a-form-item>
            <a-form-item label="帮助正文" required extra="建议按问题分段，使用换行区分操作步骤。">
              <a-textarea v-model:value="form.content" placeholder="例如：如何查看招商政策？&#10;1. 打开首页，进入招商服务。&#10;2. 点击政策分类，查看相关政策。" :auto-size="{ minRows: 10, maxRows: 22 }" :maxlength="20000" show-count :disabled="saving || failed" />
            </a-form-item>
          </a-form>
          <div class="save-bar">
            <a-button :disabled="saving" @click="cancelEdit">返回列表</a-button>
            <a-button type="primary" size="large" :loading="saving" :disabled="loading || failed" @click="save">保存</a-button>
          </div>
        </a-card>
        <a-card title="小程序内容预览" class="preview-card">
          <div class="preview"><h3>{{ form.title.trim() || '帮助中心' }}</h3><div v-if="form.content.trim()" class="preview-content">{{ form.content }}</div><a-empty v-else description="填写正文后在此预览" :image="simpleImage" /></div>
          <p class="preview-note">展示入口：我的 → 帮助中心</p>
        </a-card>
      </div>
    </a-spin>
  </div>
</template>
<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { Empty, Modal, message } from 'ant-design-vue'
import { request } from '@/api/request'
const simpleImage = Empty.PRESENTED_IMAGE_SIMPLE
const form = reactive({ title: '帮助中心', content: '' })
const baseline = ref(JSON.stringify(form))
const dirty = computed(() => JSON.stringify(form) !== baseline.value)
const loading = ref(false)
const saving = ref(false)
const failed = ref(false)
const saveError = ref('')
interface HelpArticle { id: number; title: string; content: string }
const items = ref<HelpArticle[]>([])
const editing = ref(false)
const editingId = ref<number | null>(null)
const columns = [
  { title: '帮助标题', dataIndex: 'title', key: 'title', width: '30%' },
  { title: '内容摘要', key: 'content' },
  { title: '操作', key: 'action', width: 100 }
]
function openEditor(article?: HelpArticle) {
  editingId.value = article?.id ?? null
  form.title = article?.title || ''
  form.content = article?.content || ''
  baseline.value = JSON.stringify(form)
  saveError.value = ''
  editing.value = true
}
function cancelEdit() {
  const close = () => { editing.value = false; saveError.value = '' }
  if (dirty.value) Modal.confirm({ title: '放弃未保存的修改？', content: '返回列表后，本次修改不会保存。', onOk: close })
  else close()
}
async function load() {
  loading.value = true
  failed.value = false
  try {
    items.value = await request<HelpArticle[]>({ url: '/home/help-center/articles' })
  } catch { failed.value = true } finally { loading.value = false }
}
async function save() {
  if (saving.value || loading.value || failed.value) return
  if (!form.title.trim() || !form.content.trim()) { message.warning('请填写标题和帮助内容'); return }
  saving.value = true
  saveError.value = ''
  const payload = { title: form.title.trim(), content: form.content.trim() }
  try {
    await request({ url: editingId.value ? `/admin/help-center/articles/${editingId.value}` : '/admin/help-center/articles', method: editingId.value ? 'PUT' : 'POST', data: payload })
    Object.assign(form, payload)
    baseline.value = JSON.stringify(payload)
    editing.value = false
    await load()
    message.success('已保存，小程序帮助内容已更新')
  } catch (error) {
    saveError.value = error instanceof Error ? error.message : '请检查网络连接后重试'
  } finally { saving.value = false }
}
onMounted(load)
</script>
<style scoped>
.summary { white-space: pre-line; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; overflow-wrap: anywhere; }
.help-page { max-width: 1440px; margin: 0 auto; }
.page-heading { display: flex; align-items: center; justify-content: space-between; gap: 16px; margin: 4px 0 24px; }
h2 { margin: 0 0 8px; font-size: 24px; font-weight: 600; color: #172b4d; }
.page-heading p { margin: 0; color: #718096; }
.notice { margin-bottom: 16px; }
.workspace { display: grid; grid-template-columns: minmax(0, 1.65fr) minmax(300px, 1fr); gap: 24px; align-items: start; }
.editor, .preview-card { border-radius: 12px; }
.save-bar { display: flex; align-items: center; justify-content: space-between; gap: 16px; border-top: 1px solid #edf0f5; padding-top: 24px; margin-top: 32px; }
.save-bar span, .preview-note { color: #8792a2; font-size: 13px; }
.preview { background: #f7f9fc; border: 1px solid #edf0f5; border-radius: 12px; padding: 24px; min-height: 260px; max-height: 580px; overflow: auto; }
.preview h3 { font-size: 20px; margin: 0 0 20px; overflow-wrap: anywhere; }
.preview-content { white-space: pre-wrap; overflow-wrap: anywhere; line-height: 1.9; color: #475569; }
.preview-note { text-align: center; margin: 20px 0 0; }
@media (max-width: 1000px) { .workspace { grid-template-columns: 1fr; } }
@media (max-width: 600px) { .page-heading { align-items: flex-start; } .save-bar { flex-direction: column; align-items: stretch; } }
</style>
