<template>
  <a-card title="首页服务与跳转配置" style="margin-top: 16px">
    <a-alert type="info" show-icon style="margin-bottom: 16px">
      <template #message>
        首页展示顺序为{{ homeSectionSummary }}。点击优先级数字可调整区域内的顺序，数字越小越靠前，同值沿用原有顺序。
        <router-link to="/home-banners">管理轮播图</router-link>
      </template>
    </a-alert>
    <a-card v-for="group in groups" :key="group.name" :title="groupTitle(group.name)" size="small" class="button-group">
      <template #extra>
        <a-space>
          <a-button v-if="group.name === '其他功能'" size="small" :disabled="loading || otherSectionHidden === null"
            :loading="savingVisibility" @click="toggleOtherSection">
            {{ otherSectionHidden ? '恢复首页展示' : '隐藏首页其他服务' }}
          </a-button>
          <a-button v-if="group.name !== '智慧政务'" type="primary" size="small" @click="open(group.name)">{{ group.name === coreSection ? '新增模块' : group.name === adSection ? '新增广告' : '新增按钮' }}</a-button>
        </a-space>
      </template>
      <a-table :columns="columns" :data-source="group.buttons" :loading="loading" :pagination="false" :row-key="rowKey">
        <template #bodyCell="{column, record}">
          <a-button v-if="column.key === 'priority'" type="link" size="small" :aria-label="'调整' + record.name + '的优先级'" @click="openPriority(record)">
            {{ priorityOf(record) }}
          </a-button>
          <img v-if="column.key === 'image' && (group.name === '智慧政务' ? record.backgroundImage : record.image)" :src="buildImageUrl(group.name === '智慧政务' ? record.backgroundImage : record.image)" width="48" height="36" class="button-image" alt="" />
          <a-space v-if="column.key === 'destination'" direction="vertical" :size="0">
            <span v-if="record.targetName">{{ record.targetName }}</span>
            <a-tag v-if="record.targetName && !record.appId" color="orange">待配置 AppID</a-tag>
            <span v-else-if="isShortLink(record.path)">{{ typeNames[record.targetType as TargetType] }} 小程序链接</span>
            <span v-else>{{ typeNames[record.targetType as TargetType] }} {{ record.appId }} {{ record.path || (record.targetType === 'mini' ? '首页' : '') }}</span>
            <a-tag v-if="isIncompleteShortLink(record)" color="red">链接不完整，请重新复制</a-tag>
          </a-space>
          <a-space v-if="column.key === 'actions'">
            <span v-if="record.unavailable">暂未开通</span>
            <a-button size="small" @click="open(group.name, record)">修改</a-button>
            <a-popconfirm v-if="record.builtinKey !== featuredAdKey" :title="record.builtinKey ? '删除此内置按钮？共用此按钮的入口也会移除。' : '删除这个自定义按钮？'" @confirm="remove(record)">
              <a-button size="small" danger>删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </a-table>
    </a-card>
    <a-button v-if="failed" @click="load">重新加载</a-button>
    <a-modal :open="!!priorityButton" :title="'调整「' + (priorityButton?.name || '') + '」优先级'" :confirm-loading="saving" @cancel="priorityButton = null" @ok="savePriority">
      <a-form-item label="优先级" extra="同一区域内，数字越小越靠前。">
        <a-input-number v-model:value="priorityValue" :precision="0" :min="-2147483648" :max="2147483647" />
      </a-form-item>
    </a-modal>
    <a-modal v-model:open="visible" :title="draft.id || draft.builtinKey ? '修改入口' : '新增入口'" :confirm-loading="saving" @ok="save">
      <a-form layout="vertical">
        <a-form-item label="显示位置" required>
          <a-select v-if="draft.id && !draft.builtinKey" v-model:value="draft.section" :options="sectionOptions" />
          <span v-else>{{ groupTitle(draft.section) }}</span>
        </a-form-item>
        <a-form-item :label="draft.section === adSection ? '广告名称' : '按钮名称'" required>
          <a-input v-model:value="draft.name" :maxlength="32" :disabled="draft.fixed" />
        </a-form-item>
        <a-form-item label="优先级" extra="同一区域内，数字越小越靠前。">
          <a-input-number v-model:value="draft.priority" :precision="0" :min="-2147483648" :max="2147483647" />
        </a-form-item>
        <a-form-item v-if="draft.section !== adSection" label="功能简介">
          <a-input v-model:value="draft.description" :maxlength="80" placeholder="选填，显示在首页按钮名称下方" />
        </a-form-item>
        <a-form-item :label="draft.section === adSection ? '广告图片' : '按钮图片（选填）'" :required="draft.section === adSection"
          :extra="draft.section === coreSection ? '建议使用 128 × 128 像素的正方形图标，透明底 PNG 效果更好。' : undefined">
          <ImageUploader v-model="draft.image" category="buttons" :hint="draft.section === adSection ? '建议上传宽幅图片（例如 750 × 200），首页按原比例展示' : '上传按钮图片'" />
        </a-form-item>
        <a-form-item v-if="draft.section === coreSection || draft.section === '智慧政务'" label="按钮背景图"
          :extra="draft.section === '智慧政务' ? '建议上传宽幅横图，左侧留出标题空间。' : '建议使用 600 × 420 像素的横图（宽 × 高）。背景会居中裁剪，左侧请为图标和文字留出空间。'">
          <ImageUploader v-model="draft.backgroundImage" category="buttons" hint="选填，上传后铺满按钮背景" />
        </a-form-item>
        <a-form-item label="跳转类型" required>
          <a-select v-model:value="draft.targetType" :options="types" @change="resetTarget" />
        </a-form-item>
        <a-form-item v-if="draft.targetType === 'mini' || draft.targetType === 'app'" :label="draft.targetName ? draft.targetName + ' AppID' : '目标 AppID'"
          :required="draft.targetType === 'app'"
          :extra="draft.targetType === 'mini' ? '填写小程序链接时可以不填 AppID。' : ''">
          <a-input v-model:value="draft.appId" placeholder="微信开放平台分配的 AppID" />
        </a-form-item>
        <a-form-item v-if="draft.targetType === 'web'" label="网页地址" extra="请在微信公众平台配置该网站的业务域名。" required>
          <a-input v-model:value="draft.path" placeholder="https://example.com/service" :maxlength="1024" />
        </a-form-item>
        <a-form-item v-else-if="draft.targetType === 'app'" label="传给 App 的参数" extra="可从目标 App 进入小程序后点击返回。网页服务请选择「网页」。">
          <a-input v-model:value="draft.path" placeholder="可留空，由目标 App 定义" :maxlength="1024" />
        </a-form-item>
        <a-form-item v-else-if="draft.targetType === 'mini'" label="页面路径 / 小程序链接"
          extra="填写页面路径（例如 pages/index/index）；或打开目标小程序，点右上角「…」→「复制链接」，粘贴完整的 #小程序:// 链接。留空则打开目标小程序首页。">
          <a-input v-model:value="draft.path" :maxlength="1024"
            placeholder="pages/index/index 或 #小程序://小程序名称/页面/短码" />
        </a-form-item>
        <a-form-item v-else-if="draft.targetType === 'internal'" label="页面路径">
          <a-input v-model:value="draft.path" :maxlength="1024"
            placeholder="pages/detail/index?id=1" />
        </a-form-item>
      </a-form>
    </a-modal>
  </a-card>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { isAxiosError } from 'axios'
import { message } from 'ant-design-vue'
import { request } from '@/api/request'
import ImageUploader from '@/components/ImageUploader.vue'
import { buildImageUrl } from '@/utils/format'
import { coreSection, homeSectionTitles, managementGroups, resolveSectionOrder, type HomeSection } from '@/utils/home-sections'
import { buttonSaveRequest } from '@/utils/service-button'
import { userStorage } from '@/utils/storage'
import builtinServices from './builtinServiceButtons.json'

const adSection = '首页广告位'
const featuredAdKey = '首页广告位:垠上鲜'
const coreNames = ['社会治理', '惠民服务', '数字劳务', '政府通讯录', '产业发展', '招商服务']
const quickNames = ['甘快办', '菜鸟速递', '公交查询', '找充电桩', '出行导航', '客运中心', '交管12123']
const homeSectionOrder = ref<HomeSection[]>(resolveSectionOrder())
const homeSectionSummary = computed(() => homeSectionOrder.value.map(section => homeSectionTitles[section]).join('、'))
const sections = computed(() => homeSectionOrder.value.flatMap(section => managementGroups[section]))
function groupTitle(section: string) {
  if (section === coreSection) return homeSectionTitles.modules
  if (section === '快捷服务') return homeSectionTitles.quick
  if (section === '智慧政务') return homeSectionTitles.policy
  return section
}
const sectionOptions = computed(() => sections.value.filter(value => value !== '智慧政务').map(value => ({ value, label: groupTitle(value) })))
const aliases: Record<string, string> = { 实时公交: '公交查询', 客运停车: '客运中心', 智慧政策: '政策速递' }
const typeNames = { internal: '本小程序', mini: '其他小程序', web: '网页', app: '外部 App', unavailable: '暂未开放' }
type TargetType = keyof typeof typeNames
const types = Object.entries(typeNames).map(([value, label]) => ({ value, label }))
const appIdPattern = /^wx[\da-f]{16}$/i

interface Button {
  priority?: number
  deleted?: number
  builtinKey?: string
  fixed?: boolean
  backgroundImage?: string
  description?: string
  targetName?: string
  unavailable?: boolean
  targetType: TargetType
  id?: number
  section: string
  name: string
  image: string
  appId: string
  path: string
}
interface HomeButtonConfig { buttons: Button[]; otherSectionHidden: boolean; sectionOrder?: HomeSection[]; buttonPriorities?: Record<string, number> }

const columns = [
  { title: '图片', key: 'image' }, { title: '入口名称', dataIndex: 'name' },
  { title: '优先级', key: 'priority', width: 90 },
  { title: '跳转目标', key: 'destination' }, { title: '操作', key: 'actions' }
]
const empty = (section = '其他功能'): Button => ({
  targetType: section === adSection ? 'mini' : 'internal', section, name: '', image: '', appId: '', path: '', priority: 100
})
const draft = ref<Button>(empty())
let originalPriority: number | undefined
const buttons = ref<Button[]>([])
const priorities = ref<Record<string, number>>({})
const priorityButton = ref<Button | null>(null)
const priorityValue = ref<number | null>(100)
const links = ref<{ appId: string; path: string }[]>([])
const visible = ref(false)
const savedDraftKey = 'mini-program-button-draft'
const saving = ref(false)
const loading = ref(false)
const failed = ref(false)
const otherSectionHidden = ref<boolean | null>(null)
const savingVisibility = ref(false)
let visibilityVersion = 0

function rowKey(row: Button) {
  return row.builtinKey || 'custom-' + row.id
}
function priorityOf(row: Button) {
  return priorities.value[rowKey(row)] ?? 100
}
function openPriority(button: Button) {
  priorityValue.value = priorityOf(button)
  priorityButton.value = button
}
async function savePriority() {
  const button = priorityButton.value
  if (!button || saving.value) return
  if (!Number.isInteger(priorityValue.value)) return message.warning('请填写整数优先级')
  saving.value = true
  try {
    await request({ url: '/admin/mini-program-buttons/priority', method: 'PUT', data: {
      ...(button.builtinKey ? { builtinKey: button.builtinKey } : { buttonId: button.id }), priority: priorityValue.value
    } })
    priorityButton.value = null
    message.success('优先级已保存')
    await load()
  } catch { /* 请求层已提示错误 */ }
  finally { saving.value = false }
}
// 微信「复制链接」得到的小程序链接，例如 #小程序://腾讯地图/找充电桩/b6FqXv830qJDpsr。
function isShortLink(value?: string) {
  return typeof value === 'string' && /^#(?:小程序|小游戏):\/\//.test(value.trim())
}
// 微信小程序链接的短码只是链接最后一段，单独填写无法打开指定页面。
function isIncompleteShortLink(button: Button) {
  return button.targetType === 'mini' && typeof button.path === 'string' && /^[\w-]{8,32}$/.test(button.path)
}
function serviceSection(name: string, section: string) {
  if (section === '功能模块') return coreSection
  if (section === adSection) return adSection
  if (section === '今日安定') return '今日安定'
  if (['政策速递', '智慧政策'].includes(section) || ['政策速递', '政府通讯录'].includes(name)) return '政策速递'
  if (['快捷服务', '首页快捷服务', '便民导航'].includes(section) || quickNames.includes(name)) return '快捷服务'
  return '其他功能'
}

const groups = computed(() => {
  const paths = new Map(links.value.map(link => [link.appId, link.path]))
  const overrides = new Map(buttons.value.filter(button => button.builtinKey).map(button => [button.builtinKey, button]))
  const seen = new Set<string>()
  const all: Button[] = []
  for (const service of builtinServices) {
    const builtinKey = service.section + ':' + service.name
    const name = aliases[service.name] || service.name
    const core = coreNames.includes(name)
    const fixed = core || ['甘快办', '菜鸟速递'].includes(name)
    const saved = overrides.get(builtinKey)
    if (seen.has(name) || saved?.deleted) continue
    seen.add(name)
    const targetType = service.appId || service.targetName ? 'mini' : 'internal'
    all.push({
      ...service, targetType, path: service.appId ? paths.get(service.appId) || '' : service.path,
      ...saved,
      targetName: saved ? undefined : service.targetName,
      backgroundImage: saved?.backgroundImage,
      description: saved?.description ?? service.description,
      image: saved?.image ?? service.image, builtinKey, fixed,
      name: fixed || aliases[service.name] ? name : saved?.name || name,
      section: builtinKey === '政务服务:智慧政策' ? '智慧政务' : core ? coreSection : serviceSection(name, service.section === '便民服务' && name === '法律咨询' ? '' : service.section),
      unavailable: !saved && ['客运中心', '学区划分'].includes(name)
    })
  }
  const featured = overrides.get(featuredAdKey)
  if (featured && !featured.deleted) all.push({ ...featured, fixed: true, section: adSection })
  for (const button of buttons.value) {
    if (button.builtinKey || button.deleted) continue
    const name = button.section === '功能模块' ? button.name : aliases[button.name] || button.name
    const section = serviceSection(name, button.section)
    const entry = { ...button, section, ...(section === adSection ? {} : { name }) }
    const index = section === '快捷服务' ? all.findIndex(item => item.section === section && item.name === name) : -1
    if (index < 0) all.push(entry)
    else all[index] = entry
  }

  return sections.value.map(name => {
    const items = all.filter(button => button.section === name)
    const order = name === coreSection ? coreNames : name === '快捷服务' ? quickNames : name === '政策速递' ? ['政策速递'] : null
    if (order) {
      const rank = (label: string) => order.includes(label) ? order.indexOf(label) : order.length
      items.sort((a, b) => rank(a.name) - rank(b.name))
    }
    return { name, buttons: items.sort((a, b) => priorityOf(a) - priorityOf(b)) }
  })
})

async function load() {
  loading.value = true
  const version = visibilityVersion
  try {
    const [config, destinations] = await Promise.all([
      request<HomeButtonConfig | Button[]>({ url: '/home/mini-program-buttons', params: { includeVisibility: true } }),
      request<{ appId: string; path: string }[]>({ url: '/home/mini-program-links' })
    ])
    const result = Array.isArray(config) ? config : config?.buttons
    if (!Array.isArray(result) || !Array.isArray(destinations) ||
      (!Array.isArray(config) && typeof config.otherSectionHidden !== 'boolean')) throw new Error('首页配置返回格式异常')
    homeSectionOrder.value = resolveSectionOrder(Array.isArray(config) ? undefined : config.sectionOrder)
    buttons.value = result
    priorities.value = Array.isArray(config) ? {} : config.buttonPriorities || {}
    links.value = destinations
    if (version === visibilityVersion) otherSectionHidden.value = Array.isArray(config) ? null : config.otherSectionHidden
    failed.value = false
  } catch {
    failed.value = true
  } finally {
    loading.value = false
  }
}

async function toggleOtherSection() {
  if (loading.value || savingVisibility.value || otherSectionHidden.value === null) return
  savingVisibility.value = true
  try {
    otherSectionHidden.value = await request<boolean>({
      url: '/admin/mini-program-sections/other-visibility', method: 'PUT',
      data: { otherSectionHidden: !otherSectionHidden.value }
    })
    visibilityVersion++
    message.success(otherSectionHidden.value ? '首页其他服务已隐藏' : '首页其他服务已恢复显示')
  } catch { /* 请求层已提示错误 */ }
  finally { savingVisibility.value = false }
}

function open(section: string, button?: Button) {
  originalPriority = button && (button.builtinKey || button.id) ? priorityOf(button) : undefined
  draft.value = button ? { ...button, priority: button.priority ?? originalPriority ?? 100, section: section === '功能模块' ? coreSection : section } : empty(section)
  visible.value = true
}
function resetTarget() {
  draft.value.targetName = undefined
  draft.value.appId = ''
  draft.value.path = ''
}
async function save() {
  if (saving.value) return
  if (!Number.isInteger(draft.value.priority)) return message.warning('请填写整数优先级')
  const saveRequest = buttonSaveRequest({
    ...draft.value,
    priority: draft.value.priority === originalPriority ? undefined : draft.value.priority
  })
  const data = saveRequest.data
  const shortLink = isShortLink(data.path)
  const pagePathPattern = /^[\w-]+(?:\/[\w.-]+)*(?:\?[^\s]*)?$/
  if (!data.name) return message.warning('请填写入口名称')
  if (data.section === adSection && !data.image) return message.warning('请上传广告图片')
  if (shortLink && data.targetType !== 'mini') return message.warning('小程序链接请把跳转类型改为「其他小程序」')
  if ((data.targetType === 'mini' || data.targetType === 'app') && !shortLink && !appIdPattern.test(data.appId)) {
    return message.warning('请填写有效的微信小程序 AppID，或粘贴完整的小程序链接')
  }
  if (data.targetType === 'web') {
    try {
      const url = new URL(data.path)
      if (!/^https:\/\//i.test(data.path) || url.username || url.password) throw Error()
    } catch { return message.warning('请填写完整的 HTTPS 网页地址') }
  }
  if (data.targetType === 'internal' || data.targetType === 'mini') {
    if (!shortLink) {
      data.path = data.path.replace(/^\/+/, '')
      if (data.targetType === 'internal' && !data.path) return message.warning('请填写有效的小程序路径')
      if (data.targetType === 'mini' && !data.appId && !data.path) return message.warning('请填写微信小程序 AppID')
      if (data.path && !pagePathPattern.test(data.path)) {
        if (data.targetType === 'mini' && /^[\w-]{8,32}$/.test(data.path)) {
          return message.warning('这是小程序链接的短码，请在目标小程序右上角「…」→「复制链接」后粘贴完整的 #小程序:// 链接')
        }
        return message.warning('请填写有效的小程序路径或完整的小程序链接')
      }
    }
  }
  const owner = userStorage.get<{ id: number }>()?.id
  saving.value = true
  try {
    await request(saveRequest)
    visible.value = false
    message.success('入口已保存')
    await load()
  } catch (error) {
    if (owner && isAxiosError(error) && error.response?.status === 401) {
      sessionStorage.setItem(savedDraftKey, JSON.stringify({ owner, button: draft.value }))
    }
  } finally { saving.value = false }
}
async function remove(button: Button) {
  const url = '/admin/mini-program-buttons/' + (button.builtinKey ? 'builtin' : button.id)
  await request({ url, method: 'DELETE', params: button.builtinKey ? { key: button.builtinKey } : undefined })
  message.success('入口已删除')
  await load()
}
onMounted(async () => {
  await load()
  const saved = sessionStorage.getItem(savedDraftKey)
  if (saved) {
    sessionStorage.removeItem(savedDraftKey)
    try {
      const { owner, button } = JSON.parse(saved)
      if (owner === userStorage.get<{ id: number }>()?.id && (sections.value.includes(button.section) || button.section === '功能模块')) {
        open(button.section, button)
      }
    } catch { /* 忽略无效草稿 */ }
  }
})
</script>

<style scoped>
.button-group + .button-group { margin-top: 16px; }
.button-image { object-fit: contain; }
</style>
