<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="filters">
        <a-input-search
          v-model:value="query.keyword"
          placeholder="单号 / 收件人 / 寄件人"
          style="width: 220px"
          @search="fetchList"
        />
        <a-select
          v-model:value="query.companyCode"
          placeholder="快递公司"
          style="width: 140px"
          allow-clear
          @change="fetchList"
        >
          <a-select-option v-for="c in companyCodes" :key="c.code" :value="c.code">
            {{ c.name }}
          </a-select-option>
        </a-select>
        <a-select
          v-model:value="query.status"
          placeholder="包裹状态"
          style="width: 130px"
          allow-clear
          @change="fetchList"
        >
          <a-select-option v-for="(v, k) in PackageStatusMap" :key="k" :value="k">
            {{ v.label }}
          </a-select-option>
        </a-select>
        <a-button @click="resetQuery">重置</a-button>
      </div>
      <a-button :loading="loading" @click="fetchList">
        <template #icon><ReloadOutlined /></template>
        刷新
      </a-button>
    </div>

    <a-table
      :columns="columns"
      :data-source="list"
      :loading="loading"
      :pagination="pagination"
      row-key="id"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'trackingNumber'">
          <a-typography-text copyable style="font-family: monospace; font-size: 12px">
            {{ record.trackingNumber }}
          </a-typography-text>
        </template>
        <template v-else-if="column.key === 'receiver'">
          <div>{{ record.receiverName }}</div>
          <div class="text-gray">{{ record.receiverPhone }}</div>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="PackageStatusMap[record.status]?.color">
            {{ PackageStatusMap[record.status]?.label || record.status }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'currentLocation'">
          <span>{{ record.currentLocation || '—' }}</span>
        </template>
        <template v-else-if="column.key === 'lastUpdate'">
          {{ formatDt(record.lastUpdate) }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openTrack(record)">
              <template #icon><NodeIndexOutlined /></template>
              轨迹
            </a-button>
            <a-button type="link" size="small" @click="openUpdateStatus(record)">
              更新状态
            </a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 轨迹抽屉 -->
    <a-drawer
      v-model:open="trackVisible"
      :title="`快递轨迹 · ${trackTarget?.trackingNumber}`"
      width="520"
      :footer="null"
    >
      <div v-if="trackTarget" style="margin-bottom: 16px">
        <a-button type="primary" @click="openAddTrack">
          <template #icon><PlusOutlined /></template>
          新增轨迹
        </a-button>
      </div>

      <div v-if="trackLoading" style="text-align: center; padding: 40px">
        <a-spin />
      </div>
      <template v-else>
        <a-alert
          v-if="tracks.length === 0"
          type="info"
          message="暂无轨迹记录"
          style="margin-bottom: 16px"
        />
        <a-timeline v-else>
          <a-timeline-item
            v-for="track in tracks"
            :key="track.id"
            :color="trackTimelineColor(track.status)"
          >
            <div class="track-item">
              <div class="track-status">{{ track.status }}</div>
              <div class="track-location">
                <EnvironmentOutlined style="margin-right: 4px; color: #999" />
                {{ track.location || '—' }}
              </div>
              <div class="track-time">{{ formatDt(track.trackTime) }}</div>
              <div v-if="track.operator" class="track-operator">
                操作人：{{ track.operator }}
                <span v-if="track.phone">（{{ track.phone }}）</span>
              </div>
              <div v-if="track.remark" class="track-remark">{{ track.remark }}</div>
              <div style="margin-top: 4px">
                <a-popconfirm
                  title="删除此轨迹？"
                  ok-text="删除"
                  ok-type="danger"
                  @confirm="removeTrack(track)"
                >
                  <a-button type="link" size="small" danger>删除</a-button>
                </a-popconfirm>
              </div>
            </div>
          </a-timeline-item>
        </a-timeline>
      </template>
    </a-drawer>

    <!-- 新增轨迹弹窗 -->
    <a-modal
      v-model:open="addTrackVisible"
      title="新增轨迹记录"
      width="520px"
      :confirm-loading="addTrackSubmitting"
      @ok="submitAddTrack"
      @cancel="addTrackVisible = false"
    >
      <a-form :model="trackForm" layout="vertical">
        <a-form-item label="轨迹时间" required>
          <a-date-picker
            v-model:value="trackForm.trackTime"
            show-time
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </a-form-item>
        <a-form-item label="状态描述" required>
          <a-input v-model:value="trackForm.status" placeholder="如：快件已到达北京分拣中心" />
        </a-form-item>
        <a-form-item label="所在位置">
          <a-input v-model:value="trackForm.location" placeholder="如：北京市朝阳区" />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="操作人">
              <a-input v-model:value="trackForm.operator" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="操作人电话">
              <a-input v-model:value="trackForm.phone" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item label="备注">
          <a-textarea v-model:value="trackForm.remark" :rows="2" />
        </a-form-item>
        <a-form-item>
          <a-checkbox v-model:checked="trackForm.syncPackageStatus">
            同步更新包裹当前状态和位置
          </a-checkbox>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 更新包裹状态弹窗 -->
    <a-modal
      v-model:open="statusVisible"
      title="更新包裹状态"
      :confirm-loading="statusSubmitting"
      @ok="submitUpdateStatus"
      @cancel="statusVisible = false"
    >
      <a-form :model="statusForm" layout="vertical">
        <a-form-item label="包裹单号">
          <a-input :value="statusTarget?.trackingNumber" disabled />
        </a-form-item>
        <a-form-item label="状态" required>
          <a-select v-model:value="statusForm.status">
            <a-select-option v-for="(v, k) in PackageStatusMap" :key="k" :value="k">
              {{ v.label }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="状态描述">
          <a-input v-model:value="statusForm.statusText" placeholder="简短描述" />
        </a-form-item>
        <a-form-item label="当前位置">
          <a-input v-model:value="statusForm.currentLocation" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import {
  NodeIndexOutlined,
  EnvironmentOutlined,
  ReloadOutlined,
  PlusOutlined
} from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { expressApi, PackageStatusMap, type ExpressPackage, type ExpressTrack } from '@/api/express'

function formatDt(val?: string) {
  if (!val) return '—'
  return val.replace('T', ' ').slice(0, 19)
}

function trackTimelineColor(status?: string) {
  if (!status) return 'gray'
  const s = status.toUpperCase()
  if (s.includes('签收') || s.includes('DELIVERED')) return 'green'
  if (s.includes('异常') || s.includes('EXCEPTION')) return 'red'
  if (s.includes('派送') || s.includes('OUT_FOR')) return 'blue'
  return 'blue'
}

const companyCodes = [
  { code: 'SF', name: '顺丰速运' },
  { code: 'ZTO', name: '中通快递' },
  { code: 'YTO', name: '圆通速递' },
  { code: 'STO', name: '申通快递' },
  { code: 'YUNDA', name: '韵达快递' },
  { code: 'JD', name: '京东物流' },
  { code: 'EMS', name: 'EMS邮政' },
  { code: 'BEST', name: '百世快递' },
  { code: 'JTEX', name: '极兔速递' }
]

const loading = ref(false)
const list = ref<ExpressPackage[]>([])

const query = reactive({
  keyword: undefined as string | undefined,
  companyCode: undefined as string | undefined,
  status: undefined as string | undefined
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`
})

// 轨迹抽屉
const trackVisible = ref(false)
const trackLoading = ref(false)
const trackTarget = ref<ExpressPackage | null>(null)
const tracks = ref<ExpressTrack[]>([])

// 新增轨迹
const addTrackVisible = ref(false)
const addTrackSubmitting = ref(false)
const trackForm = reactive({
  trackTime: '',
  status: '',
  location: '',
  operator: '',
  phone: '',
  remark: '',
  syncPackageStatus: true
})

// 更新状态
const statusVisible = ref(false)
const statusSubmitting = ref(false)
const statusTarget = ref<ExpressPackage | null>(null)
const statusForm = reactive({
  status: '',
  statusText: '',
  currentLocation: ''
})

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '快递单号', key: 'trackingNumber', width: 200 },
  { title: '快递公司', dataIndex: 'companyName', key: 'companyName', width: 110 },
  { title: '收件人', key: 'receiver', width: 130 },
  { title: '当前位置', key: 'currentLocation', ellipsis: true },
  { title: '状态', key: 'status', width: 100 },
  { title: '最后更新', key: 'lastUpdate', width: 160 },
  { title: '操作', key: 'action', width: 190, fixed: 'right' as const }
]

async function fetchList() {
  loading.value = true
  try {
    const res = await expressApi.search({
      keyword: query.keyword,
      companyCode: query.companyCode,
      status: query.status,
      page: pagination.current - 1,
      size: pagination.pageSize
    })
    list.value = res.content
    pagination.total = res.totalElements
  } catch (e: unknown) {
    message.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.keyword = undefined
  query.companyCode = undefined
  query.status = undefined
  pagination.current = 1
  fetchList()
}

function onTableChange(p: { current: number; pageSize: number }) {
  pagination.current = p.current
  pagination.pageSize = p.pageSize
  fetchList()
}

async function openTrack(record: ExpressPackage) {
  trackTarget.value = record
  trackVisible.value = true
  trackLoading.value = true
  tracks.value = []
  try {
    tracks.value = await expressApi.trackHistory(record.trackingNumber)
  } catch (e: unknown) {
    message.error((e as Error).message || '获取轨迹失败')
  } finally {
    trackLoading.value = false
  }
}

function openAddTrack() {
  trackForm.trackTime = new Date().toISOString().slice(0, 19)
  trackForm.status = ''
  trackForm.location = ''
  trackForm.operator = ''
  trackForm.phone = ''
  trackForm.remark = ''
  trackForm.syncPackageStatus = true
  addTrackVisible.value = true
}

async function submitAddTrack() {
  if (!trackTarget.value) return
  if (!trackForm.trackTime || !trackForm.status) {
    message.warning('请填写轨迹时间和状态')
    return
  }
  addTrackSubmitting.value = true
  try {
    await expressApi.addTrack({
      packageId: trackTarget.value.id,
      trackingNumber: trackTarget.value.trackingNumber,
      trackTime: trackForm.trackTime,
      status: trackForm.status,
      location: trackForm.location,
      operator: trackForm.operator,
      phone: trackForm.phone,
      remark: trackForm.remark,
      syncPackageStatus: trackForm.syncPackageStatus
    })
    message.success('轨迹已添加')
    addTrackVisible.value = false
    // 刷新轨迹列表
    if (trackTarget.value) {
      tracks.value = await expressApi.trackHistory(trackTarget.value.trackingNumber)
    }
    // 如果同步了状态，刷新包裹列表
    if (trackForm.syncPackageStatus) {
      fetchList()
    }
  } catch (e: unknown) {
    message.error((e as Error).message || '新增失败')
  } finally {
    addTrackSubmitting.value = false
  }
}

async function removeTrack(track: ExpressTrack) {
  try {
    await expressApi.removeTrack(track.id)
    tracks.value = tracks.value.filter(t => t.id !== track.id)
    message.success('删除成功')
  } catch (e: unknown) {
    message.error((e as Error).message || '删除失败')
  }
}

function openUpdateStatus(record: ExpressPackage) {
  statusTarget.value = record
  statusForm.status = record.status
  statusForm.statusText = record.statusText || ''
  statusForm.currentLocation = record.currentLocation || ''
  statusVisible.value = true
}

async function submitUpdateStatus() {
  if (!statusTarget.value) return
  statusSubmitting.value = true
  try {
    await expressApi.updatePackageStatus(statusTarget.value.trackingNumber, {
      status: statusForm.status,
      statusText: statusForm.statusText || undefined,
      currentLocation: statusForm.currentLocation || undefined
    })
    message.success('状态更新成功')
    statusVisible.value = false
    fetchList()
  } catch (e: unknown) {
    message.error((e as Error).message || '操作失败')
  } finally {
    statusSubmitting.value = false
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

.track-item { line-height: 1.6; }
.track-status { font-weight: 500; font-size: 14px; }
.track-location { font-size: 13px; color: #555; margin-top: 2px; }
.track-time { font-size: 12px; color: #999; margin-top: 2px; }
.track-operator { font-size: 12px; color: #666; margin-top: 2px; }
.track-remark { font-size: 12px; color: #888; margin-top: 2px; font-style: italic; }
</style>
