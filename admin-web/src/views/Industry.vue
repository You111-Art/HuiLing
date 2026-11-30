<template>
  <a-card title="产业发展">
    <template #extra><a-button v-if="kind !== '农机调度'" type="primary" @click="edit()">新增{{kind}}</a-button></template>
    <a-space wrap><a-radio-group v-model:value="kind" option-type="button" :options="kinds" @change="state = undefined" />
      <a-radio-group v-if="kind === '农机调度'" v-model:value="machineTab" :options="['农机台账','作业申请']" option-type="button"/>
      <a-select v-if="!showInventory && kind === '农机调度'" v-model:value="state" placeholder="全部调度状态" allow-clear style="width: 150px">
        <a-select-option v-for="option in ['待调度', '已派单', '已完成']" :key="option" :value="option">{{ option }}</a-select-option>
      </a-select>
      <a-input v-if="!showInventory" v-model:value="query" allow-clear placeholder="搜索标题、内容或地点" /><a-button v-if="!showInventory" @click="load">刷新</a-button></a-space>
    <MachineInventory v-if="showInventory"/>
    <a-table v-else style="margin-top:16px" row-key="id" :data-source="filtered" :columns="columns" :loading="loading" :scroll="{x:900}">
      <template #bodyCell="{column,record}">
        <template v-if="column.key === 'status'">{{ record.kind === '农机调度' ? record.state : '已发布' }}</template>
        <a-space v-if="column.key === 'actions'">
          <a-button size="small" @click="edit(record)">{{kind === '农机调度' ? '查看调度' : '编辑'}}</a-button>
          <a-popconfirm v-if="kind !== '农机调度'" title="确认删除这条信息？" @confirm="remove(record.id)"><a-button size="small" danger>删除</a-button></a-popconfirm>
        </a-space>
      </template>
    </a-table>
    <a-modal v-model:open="open" :title="form.kind" :confirm-loading="saving" :ok-button-props="{disabled: uploading || machine && form.state === '已完成'}" @ok="save">
      <a-form layout="vertical">
        <a-form-item label="标题" required><a-input v-model:value="form.title" :disabled="machine" :maxlength="120"/></a-form-item>
        <a-form-item label="列表简介"><a-textarea v-model:value="form.customSummary" :disabled="machine" :maxlength="160" :rows="2" placeholder="留空时自动截取正文前 80 字"/></a-form-item>
        <a-form-item label="详细内容" required><a-textarea v-model:value="form.details" :disabled="machine" :rows="5" :maxlength="4000"/></a-form-item>
        <a-form-item v-if="open && form.kind === '企业品牌'" label="品牌图片">
          <ImageUploader v-model="form.imageUrl" category="companies" alt="品牌图片" @uploading="uploading = $event" />
        </a-form-item>
        <a-form-item label="地点"><a-input v-model:value="form.location" :disabled="machine" :maxlength="120"/></a-form-item>
        <a-form-item label="联系电话"><a-input v-model:value="form.phone" :disabled="machine" :maxlength="25"/></a-form-item>
        <template v-if="machine"><p>作业日期　{{form.workDate}}　｜　{{form.state}}</p>
          <a-form-item :label="form.state === '待调度' ? '派单安排（机手、机型及到场时间）' : '调度记录'" required>
            <a-textarea v-model:value="form.dispatchNote" :disabled="form.state === '已完成'" :maxlength="250"/>
          </a-form-item>
          <p v-if="form.state !== '已完成'">确认后将{{form.state === '待调度' ? '派单' : '标记为已完成'}}，申请人可在小程序查看。</p>
        </template>
      </a-form>
    </a-modal>
  </a-card>
</template>
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import MachineInventory from './MachineInventory.vue'
import ImageUploader from '@/components/ImageUploader.vue'
import { useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { request } from '@/api/request'
import { useTodoStore } from '@/store/todos'

const kinds = ['供应','求购','农技指导','农机调度','企业品牌']
const route = useRoute()
const todos = useTodoStore()
const kind = ref(route.query.kind === '农机调度' ? '农机调度' : '供应')
const machineTab = ref(route.query.state === '待调度' ? '作业申请' : '农机台账')
const showInventory = computed(() => kind.value === '农机调度' && machineTab.value === '农机台账')
const query = ref('')
const state = ref<string | undefined>(kind.value === '农机调度' && route.query.state === '待调度' ? '待调度' : undefined)
const blank = () => ({ id: 0, kind: kind.value, title: '', summary: '', customSummary: '', imageUrl: '', details: '', location: '', phone: '', state: '', workDate: null as string | null, dispatchNote: '' })
type Entry = ReturnType<typeof blank>
const form = ref(blank()), rows = ref<Entry[]>([])
const machine = computed(() => form.value.kind === '农机调度')
const filtered = computed(() => rows.value.filter(r =>
  r.kind === kind.value && (!state.value || r.state === state.value) &&
  [r.title, r.summary || '', r.details, r.location].some(v => v.includes(query.value.trim()))
))
const columns = [{title:'标题',dataIndex:'title'}, {title:'简介',dataIndex:'summary',ellipsis:true}, {title:'地点',dataIndex:'location'}, {title:'联系电话',dataIndex:'phone'}, {title:'状态',key:'status'}, {title:'操作',key:'actions'}]
const loading = ref(false), open = ref(false), saving = ref(false)
const uploading = ref(false)
const endpoint = '/admin/industry'
let revision = 0
async function load() {
  const version = ++revision
  loading.value = true
  try {
    const result = await request<Entry[]>({url:endpoint})
    if (version === revision) rows.value = result
  } finally { if (version === revision) loading.value = false }
}
function edit(row?: Entry) {
  uploading.value = false
  form.value = row ? {...row} : blank()
  open.value = true
}
async function save() {
  if (saving.value || uploading.value) return
  const f = form.value
  if (!f.title.trim() || !f.details.trim()) return message.warning('请填写标题和内容')
  if (machine.value && !f.dispatchNote.trim()) return message.warning('请填写调度记录')
  saving.value = true
  try {
    if (machine.value) {
      await request({url:endpoint + '/' + f.id + '/dispatch',method:'PUT',data:{state:f.state === '待调度' ? '已派单' : '已完成',note:f.dispatchNote}})
      void todos.refresh(true)
    } else {
      const {kind,title,details,location,phone} = f
      await request({url:f.id ? endpoint + '/' + f.id : endpoint,method:f.id ? 'PUT' : 'POST',data:{kind,title,summary:f.customSummary,details,location,phone,imageUrl:f.imageUrl}})
    }
    message.success('已保存')
    open.value = false
    await load()
  } finally { saving.value = false }
}
async function remove(id:number) {
  await request({url:endpoint + '/' + id,method:'DELETE'})
  await load()
}
onMounted(load)
</script>
