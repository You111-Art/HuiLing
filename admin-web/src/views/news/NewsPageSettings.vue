<template>
  <a-modal open title="管理新闻分类与横幅" width="680px" ok-text="保存" :confirm-loading="saving"
           :ok-button-props="{ disabled: !ready || uploading }" :mask-closable="false"
           @ok="save" @cancel="close">
    <a-spin :spinning="loading">
      <a-form v-if="ready" layout="vertical">
        <a-form-item label="新闻分类" extra="保存后，小程序资讯页会按这里的顺序显示分类。">
          <div class="category-row heading"><span>文章分类</span><span>显示名称</span><span>操作</span></div>
          <div v-for="(row, index) in rows" :key="row.key" class="category-row">
            <a-auto-complete v-model:value="row.source" :options="options" :filter-option="matchSource"
                             placeholder="选择或输入文章分类" />
            <a-input v-model:value="row.label" :maxlength="50" placeholder="默认同文章分类" />
            <a-space :size="4">
              <a-button size="small" :disabled="index === 0" @click="move(index, -1)">上移</a-button>
              <a-button size="small" :disabled="index === rows.length - 1" @click="move(index, 1)">下移</a-button>
              <a-button size="small" danger @click="rows.splice(index, 1)">移除</a-button>
            </a-space>
          </div>
          <a-button type="dashed" block @click="rows.push({ key: nextKey++, source: '', label: '' })">添加分类</a-button>
        </a-form-item>
        <a-form-item label="顶部横幅" extra="建议宽 750 × 高 500 px，上传前自动压缩。清空并保存可恢复默认图。">
          <ImageUploader v-model="banner" category="news" alt="资讯页顶部横幅" show-dimensions @uploading="uploading = $event" />
        </a-form-item>
      </a-form>
      <a-button v-else-if="!loading" @click="load">重新加载设置</a-button>
      <div v-else>正在读取设置…</div>
    </a-spin>
  </a-modal>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { message } from 'ant-design-vue'
import ImageUploader from '@/components/ImageUploader.vue'
import { newsApi, type NewsPageCategory } from '@/api/news'

const props = defineProps<{ sources: string[] }>()
const emit = defineEmits<{ (event: 'close'): void; (event: 'saved'): void }>()
const loading = ref(true)
const ready = ref(false)
const saving = ref(false)
const uploading = ref(false)
const banner = ref('')
const rows = ref<(NewsPageCategory & { key: number })[]>([])
let nextKey = 0
const options = computed(() => props.sources.filter(s => s !== '全部' && s !== '政策公告').map(value => ({ value })))
function matchSource(input: string, option: { value: string }) {
  return option.value.includes(input)
}
function move(index: number, step: number) {
  const [row] = rows.value.splice(index, 1)
  rows.value.splice(index + step, 0, row)
}
function close() {
  if (!saving.value && !uploading.value) emit('close')
}
async function load() {
  loading.value = true
  try {
    const settings = await newsApi.pageSettings()
    banner.value = settings.bannerImage
    rows.value = (settings.automatic ? [] : settings.categories).map(row => ({ ...row, key: nextKey++ }))
    ready.value = true
  } catch {
    // 请求组件已显示失败原因，保留重试入口。
  } finally {
    loading.value = false
  }
}
async function save() {
  if (!ready.value || uploading.value || saving.value) return
  saving.value = true
  try {
    await newsApi.savePageSettings({
      automatic: false,
      categories: rows.value.map(({ source, label }) => ({ source, label })),
      bannerImage: banner.value
    })
    message.success('资讯页设置已保存')
    emit('saved')
    emit('close')
  } catch {
    // 保留尚未保存的编辑内容。
  } finally {
    saving.value = false
  }
}
onMounted(load)
</script>

<style scoped>
.category-row { display: grid; grid-template-columns: minmax(0, 1.15fr) minmax(0, 1fr) auto; align-items: center; gap: 8px; margin-bottom: 8px; }
.heading { color: #59636e; }
.heading span:last-child { min-width: 128px; }
</style>
