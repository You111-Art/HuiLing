<template>
  <div class="inventory">
    <a-space wrap>
      <a-button type="primary" @click="edit()">新增农机</a-button>
      <a-select v-model:value="availability" allow-clear placeholder="全部使用状态" style="width:150px" :options="statuses"/>
      <a-input v-model:value="query" allow-clear placeholder="搜索农机、单位、地区或事项"/>
      <a-button @click="load">刷新</a-button>
    </a-space>
    <a-table row-key="id" :columns="columns" :data-source="filtered" :loading="loading" :scroll="{x:900}">
      <template #bodyCell="{column,record}">
        <a-tag v-if="column.dataIndex === 'availability'" :color="record.availability === '占用中' ? 'orange' : 'green'">{{record.availability}}</a-tag>
        <a-space v-if="column.key === 'actions'">
          <a-button size="small" :disabled="deletingId === record.id" @click="edit(record)">编辑</a-button>
          <a-popconfirm :title="'确认从农机台账删除「' + record.name + '」？'" ok-text="删除" cancel-text="取消"
                        ok-type="danger" @confirm="remove(record)">
            <a-button size="small" danger :disabled="deletingId !== null && deletingId !== record.id"
                      :loading="deletingId === record.id">删除</a-button>
          </a-popconfirm>
        </a-space>
      </template>
    </a-table>
    <a-modal v-model:open="open" :title="form.id ? '编辑农机' : '新增农机'" :confirm-loading="saving" @ok="save">
      <a-form layout="vertical">
        <a-form-item label="所属单位" required><a-input v-model:value="form.organization" :maxlength="120"/></a-form-item>
        <a-form-item label="农机名称" required><a-input v-model:value="form.name" :maxlength="120"/></a-form-item>
        <a-form-item label="使用地区范围" required><a-input v-model:value="form.serviceArea" :maxlength="250"/></a-form-item>
        <a-form-item label="主要使用事项" required><a-textarea v-model:value="form.mainTasks" :rows="3" :maxlength="2000"/></a-form-item>
        <a-form-item label="使用状态" required><a-radio-group v-model:value="form.availability" :options="statuses"/></a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { message } from 'ant-design-vue'
import { request } from '@/api/request'

const endpoint = '/admin/industry/machines'
const statuses = ['空闲', '占用中'].map(value => ({label:value, value}))
const blank = () => ({id:0, name:'', organization:'', serviceArea:'', mainTasks:'', availability:'空闲', version:0})
type Machine = ReturnType<typeof blank>
const columns = [
  {title:'农机名称',dataIndex:'name'}, {title:'所属单位',dataIndex:'organization'},
  {title:'使用地区范围',dataIndex:'serviceArea'}, {title:'主要使用事项',dataIndex:'mainTasks',ellipsis:true},
  {title:'使用状态',dataIndex:'availability'}, {title:'操作',key:'actions',width:132,fixed:'right' as const}
]
const rows = ref<Machine[]>([]), form = ref(blank())
const query = ref(''), availability = ref<string>()
const loading = ref(false), saving = ref(false), open = ref(false)
const deletingId = ref<number | null>(null)
const filtered = computed(() => rows.value.filter(m =>
  (!availability.value || m.availability === availability.value) &&
  [m.name,m.organization,m.serviceArea,m.mainTasks].some(value => value.includes(query.value.trim()))
))

let revision = 0
async function load() {
  const current = ++revision
  loading.value = true
  try {
    const result = await request<Machine[]>({url:endpoint})
    if (current === revision) rows.value = result
  } finally {
    if (current === revision) loading.value = false
  }
}
function edit(machine?: Machine) {
  form.value = machine ? {...machine} : blank()
  open.value = true
}
async function save() {
  if (saving.value) return
  const {id, ...data} = form.value
  if (![data.name,data.organization,data.serviceArea,data.mainTasks].every(value => value.trim())) {
    return message.warning('请填写所属单位、农机名称、使用地区范围和主要使用事项')
  }
  saving.value = true
  try {
    await request({url:id ? endpoint + '/' + id : endpoint, method:id ? 'PUT' : 'POST', data})
    open.value = false
    message.success('农机已保存')
    await load()
  } finally {
    saving.value = false
  }
}
async function remove(machine: Machine) {
  if (deletingId.value !== null) return
  deletingId.value = machine.id
  try {
    await request({ url: endpoint + '/' + machine.id, method: 'DELETE', params: { version: machine.version } })
    rows.value = rows.value.filter(row => row.id !== machine.id)
    message.success('农机已删除')
  } catch {
    // 请求层会显示失败原因，重新读取可能已被其他管理员修改的记录。
  } finally {
    deletingId.value = null
    await load()
  }
}
onMounted(load)
</script>

<style scoped>
.inventory { margin-top:16px }
.inventory .ant-table-wrapper { margin-top:16px }
</style>
