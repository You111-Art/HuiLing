<template>
  <a-card title="小程序跳转配置" style="margin-top: 16px">
    <a-card v-for="group in groups" :key="group.name" :title="group.name" size="small" class="button-group">
      <template v-if="sections.includes(group.name)" #extra>
        <a-button type="primary" size="small" @click="open(group.name)">{{ group.name === '首页广告位' ? '新增广告' : '新增按钮' }}</a-button>
      </template>
      <a-table :columns="columns" :data-source="group.buttons" :loading="loading" :pagination="false" :row-key="rowKey">
        <template #bodyCell="{column, record}">
          <img v-if="column.key === 'image'" :src="record.image.startsWith('/service-icons/') ? record.image : imageBase + record.image" width="36" height="36" style="object-fit: contain" alt="" />
          <span v-if="column.key === 'destination'">{{ typeNames[record.targetType as TargetType] }} {{ record.appId }} {{ record.path || (record.targetType === 'mini' ? '首页' : '') }}</span>
          <a-space v-if="column.key === 'actions'">
            <span v-if="record.unavailable">暂未开通</span>
            <a-button size="small" @click="open(group.name, record)">修改</a-button>
            <a-popconfirm :title="record.builtinKey ? '删除此内置按钮？共用此按钮的入口也会移除。' : '删除这个自定义按钮？'" @confirm="remove(record)">
              <a-button size="small" danger>删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </a-table>
    </a-card>
    <a-button v-if="failed" @click="load">重新加载</a-button>
    <a-modal v-model:open="visible" :title="draft.id || draft.builtinKey ? '修改按钮' : '新增按钮'" :confirm-loading="saving" @ok="save">
      <a-form layout="vertical">
        <a-form-item label="显示位置" required><a-select v-if="draft.id && !draft.builtinKey" v-model:value="draft.section" :options="sectionOptions" /><span v-else>{{ draft.section }}</span></a-form-item>
        <a-form-item :label="draft.section === '首页广告位' ? '广告名称' : '按钮名称'" required><a-input v-model:value="draft.name" :maxlength="32" /></a-form-item>
        <a-form-item :label="draft.section === '首页广告位' ? '广告图片' : '按钮图片'" required><ImageUploader v-model="draft.image" category="buttons" :hint="draft.section === '首页广告位' ? '建议上传宽幅图片（例如 750 × 200），首页按原比例展示' : '上传按钮图片'" /></a-form-item>
        <a-form-item label="跳转类型" required>
          <a-select v-model:value="draft.targetType" :options="types" @change="resetTarget" />
        </a-form-item>
        <a-form-item v-if="draft.targetType === 'mini' || draft.targetType === 'app'" label="目标 AppID" required>
          <a-input v-model:value="draft.appId" placeholder="微信开放平台分配的 AppID" />
        </a-form-item>
        <a-form-item v-if="draft.targetType === 'web'" label="网页地址" extra="请在微信公众平台配置该网站的业务域名。" required>
          <a-input v-model:value="draft.path" placeholder="https://example.com/service" :maxlength="1024" />
        </a-form-item>
        <a-form-item v-else-if="draft.targetType === 'app'" label="传给 App 的参数" extra="微信允许在支持的来源场景中返回对应 App。普通入口可选「网页」，填写软件的官方服务或下载页。">
          <a-input v-model:value="draft.path" placeholder="可留空，由目标 App 定义" :maxlength="1024" />
        </a-form-item>
        <a-form-item v-else label="页面路径"><a-input v-model:value="draft.path" :maxlength="1024" placeholder="pages/detail/index?id=1，其他小程序可留空打开首页" /></a-form-item>
      </a-form>
    </a-modal>
  </a-card>
</template>
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { isAxiosError } from 'axios'
import { userStorage } from '@/utils/storage'
import { message } from 'ant-design-vue'
import ImageUploader from '@/components/ImageUploader.vue'
import { request } from '@/api/request'

import builtinServices from './builtinServiceButtons.json'

const links = ref<{ appId: string; path: string }[]>([])
const typeNames = { internal: '本小程序', mini: '其他小程序', web: '网页', app: '外部 App' }
type TargetType = keyof typeof typeNames
const types = Object.entries(typeNames).map(([value, label]) => ({ value, label }))
function resetTarget() {
  draft.value.appId = ''
  draft.value.path = ''
}
interface Button { deleted?: number; builtinKey?: string; unavailable?: boolean; targetType: TargetType; id?: number; section: string; name: string; image: string; appId: string; path: string }
const sections = ['首页广告位', '首页快捷服务', '首页便民服务', '政务服务', '交通出行', '民生服务', '文化教育']
const columns = [
  { title: '图片', key: 'image' }, { title: '按钮名称', dataIndex: 'name' },
  { title: '跳转目标', key: 'destination' }, { title: '操作', key: 'actions' }
]
const imageBase = (import.meta.env.VITE_API_BASE || '/api')
const empty = (): Button => ({ targetType: 'internal', section: '首页快捷服务', name: '', image: '', appId: '', path: '' })
const draft = ref<Button>(empty())
const buttons = ref<Button[]>([])
function rowKey(row: Button) {
  return row.builtinKey || String(row.id)
}
const groups = computed(() => {
  const paths = new Map(links.value.map(link => [link.appId, link.path]))
  const overrides = new Map(buttons.value.filter(b => b.builtinKey).map(b => [b.builtinKey, b]))
  const builtin: Button[] = builtinServices.map(service => {
    const builtinKey = service.section + ':' + service.name
    return overrides.get(builtinKey) || {
      ...service, builtinKey, targetType: service.appId ? 'mini' : 'internal',
      path: service.appId ? paths.get(service.appId) || '' : service.path,
      unavailable: ['客运停车', '学区划分'].includes(service.name)
    }
  })
  const all = [...builtin, ...buttons.value.filter(b => !b.builtinKey)]
  return sections.map(name => {
    const items = all.filter(button => !button.deleted && button.section === name)
    if (name === '首页便民服务') {
      // 首页先展示原便民服务入口，再展示首页专属的自定义按钮。
      items.unshift(...all.filter(button => !button.deleted && button.section === '便民服务'))
    }
    if (name === '首页快捷服务') items.unshift(...builtin.filter((b, i) => !b.deleted && builtinServices[i].appId))
    return { name, buttons: items }
  })
})
const sectionOptions = computed(() =>
  Array.from(new Set([...sections, draft.value.section])).map(value => ({ value, label: value }))
)
const visible = ref(false)
const savedDraftKey = 'mini-program-button-draft'
const saving = ref(false)
const loading = ref(false)
const failed = ref(false)
async function load() {
  loading.value = true
  try {
    const [items, destinations] = await Promise.all([
      request<Button[]>({ url: '/home/mini-program-buttons' }),
      request<{ appId: string; path: string }[]>({ url: '/home/mini-program-links' })
    ])
    buttons.value = items
    links.value = destinations
    failed.value = false
  } catch { failed.value = true }
  finally { loading.value = false }
}
function open(section: string, button?: Button) {
  draft.value = button ? { ...button } : { ...empty(), section }
  visible.value = true
}
async function save() {
  if (saving.value) return
  const data = { ...draft.value, name: draft.value.name.trim(), path: draft.value.path.trim(), appId: draft.value.appId.trim() }
  if (!data.name || !data.image) return message.warning('请填写按钮名称并上传图片')
  if ((data.targetType === 'mini' || data.targetType === 'app') && !/^wx[\da-f]{16}$/i.test(data.appId)) return message.warning('请填写有效的微信小程序 AppID')
  if (data.targetType === 'web') {
    try {
      const url = new URL(data.path)
      if (!/^https:\/\//i.test(data.path) || url.username || url.password) throw Error()
    } catch { return message.warning('请填写完整的 HTTPS 网页地址') }
  }
  if (data.targetType === 'internal' || data.targetType === 'mini') {
    data.path = data.path.replace(/^\//, '')
    if ((!data.appId && !data.path) || (data.path && !/^[\w-]+(?:\/[\w.-]+)*(?:\?[^\s]*)?$/.test(data.path))) return message.warning('请填写有效的小程序路径')
  }
  const owner = userStorage.get<{ id: number }>()?.id
  saving.value = true
  try {
    const url = '/admin/mini-program-buttons' + (data.id && !data.builtinKey ? '/' + data.id : '')
    await request({ url, method: data.id && !data.builtinKey ? 'PUT' : 'POST', data })
    visible.value = false
    message.success('按钮已保存')
    await load()
  } catch (error) {
    if (owner && isAxiosError(error) && error.response?.status === 401) {
      sessionStorage.setItem(savedDraftKey, JSON.stringify({ owner, button: draft.value }))
    }
  }
  finally { saving.value = false }
}
async function remove(button: Button) {
  const url = '/admin/mini-program-buttons/' + (button.builtinKey ? 'builtin' : button.id)
  await request({ url, method: 'DELETE', params: button.builtinKey ? { key: button.builtinKey } : undefined })
  message.success('按钮已删除')
  await load()
}
onMounted(() => {
  const saved = sessionStorage.getItem(savedDraftKey)
  if (saved) {
    sessionStorage.removeItem(savedDraftKey)
    try {
      const { owner, button } = JSON.parse(saved)
      if (owner === userStorage.get<{ id: number }>()?.id && sections.includes(button.section)) {
        open(button.section, button)
      }
    } catch { /* 忽略无效草稿 */ }
  }
  load()
})
</script>

<style scoped>
.button-group + .button-group { margin-top: 16px; }
</style>
