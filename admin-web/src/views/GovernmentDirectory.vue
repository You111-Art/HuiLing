<template>
  <a-card title="政府通讯录">
    <template #extra><a-button type="primary" @click="edit()">新增联系人</a-button></template>
    <a-space wrap style="margin-bottom: 16px">
      <a-input v-model:value="query" allow-clear placeholder="搜索名称、业务或电话号码" />
      <a-radio-group v-model:value="category" :options="['全部', '部门', '窗口']" option-type="button" />
      <a-button @click="load">刷新</a-button>
    </a-space>
    <a-table row-key="id" :columns="columns" :data-source="filtered" :loading="loading" :scroll="{ x: 1000 }">
      <template #bodyCell="{ column, record }">
        <a v-if="column.key === 'source'" :href="record.url" target="_blank" rel="noopener noreferrer">{{ record.source }}</a>
        <a-space v-if="column.key === 'actions'">
          <a-button size="small" @click="edit(record)">编辑</a-button>
          <a-popconfirm :title="'删除“' + record.name + '”？'" @confirm="remove(record.id)">
            <a-button size="small" danger>删除</a-button>
          </a-popconfirm>
        </a-space>
      </template>
    </a-table>
    <a-modal v-model:open="open" :title="editingId ? '编辑联系人' : '新增联系人'" :confirm-loading="saving" @ok="save">
      <a-form layout="vertical">
        <a-form-item label="分类"><a-radio-group v-model:value="draft.category" :options="['部门', '窗口']" /></a-form-item>
        <a-form-item v-for="field in fields" :key="field.key" :label="field.title" required>
          <a-input v-model:value="draft[field.key]" :maxlength="field.max" />
        </a-form-item>
      </a-form>
    </a-modal>
  </a-card>
</template>
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { message } from 'ant-design-vue'
import { request } from '@/api/request'

const fields = [
  { key: 'name', title: '名称', max: 120 }, { key: 'service', title: '业务', max: 200 },
  { key: 'phone', title: '电话', max: 16 }, { key: 'source', title: '信息来源', max: 200 },
  { key: 'url', title: '来源链接', max: 1000 }
] as const
const blank = () => ({ category: '部门', name: '', service: '', phone: '', source: '', url: '' })
type Contact = ReturnType<typeof blank> & { id: number; updated: string }
const columns = [
  { title: '分类', dataIndex: 'category' },
  ...fields.filter(f => f.key !== 'url').map(f => ({ title: f.title, key: f.key, dataIndex: f.key })),
  { title: '更新时间', dataIndex: 'updated' }, { title: '操作', key: 'actions' }
]
const rows = ref<Contact[]>([])
const query = ref(''), category = ref('全部')
const loading = ref(false), open = ref(false), saving = ref(false)
const editingId = ref<number>(), draft = ref(blank())
const normalize = (s: string) => s.replace(/[\s()（）-]/g, '')
const filtered = computed(() => rows.value.filter(row =>
  (category.value === '全部' || row.category === category.value) &&
  [row.name, row.service, row.phone].some(s => normalize(s).includes(normalize(query.value)))
))
const endpoint = '/admin/government-directory'
let version = 0
async function load() {
  const current = ++version
  loading.value = true
  try {
    const result = await request<Contact[]>({ url: '/home/government-directory' })
    if (current === version) rows.value = result
  } finally { if (current === version) loading.value = false }
}
function edit(row?: Contact) {
  editingId.value = row?.id
  draft.value = blank()
  if (row) {
    draft.value.category = row.category
    for (const { key } of fields) draft.value[key] = row[key]
  }
  open.value = true
}
async function save() {
  if (saving.value) return
  for (const { key } of fields) draft.value[key] = draft.value[key].trim()
  if (fields.some(f => !draft.value[f.key])) return message.warning('请填写所有必填项')
  if (!/^(?:\d{3,4}-?\d{7,8}|\d{5,11})$/.test(draft.value.phone)) return message.warning('请输入有效电话号码')
  if (!/^https?:\/\/\S+$/.test(draft.value.url)) return message.warning('请输入完整的来源链接')
  saving.value = true
  try {
    const id = editingId.value
    await request({ url: id ? endpoint + '/' + id : endpoint, method: id ? 'PUT' : 'POST', data: draft.value })
    open.value = false
    message.success('已保存')
    await load()
  } finally { saving.value = false }
}
async function remove(id: number) {
  await request({ url: endpoint + '/' + id, method: 'DELETE' })
  message.success('已删除')
  await load()
}
onMounted(load)
</script>
