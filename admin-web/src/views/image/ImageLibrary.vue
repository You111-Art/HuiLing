<template>
  <div class="page-container">
    <!-- 顶部说明 -->
    <a-alert
      v-if="showTip"
      type="info"
      show-icon
      style="margin-bottom: 16px"
      message="默认展示 backend/images 目录下的预置图片；新上传的图片会追加到列表顶部。后端提供 GET /admin/images/list 后可展示全量已上传文件。"
      :closable="true"
      @close="showTip = false"
    />

    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="filters">
        <a-radio-group v-model:value="activeCategory" button-style="solid">
          <a-radio-button value="all">全部（{{ allImages.length }}）</a-radio-button>
          <a-radio-button v-for="cat in categories" :key="cat.key" :value="cat.key">
            {{ cat.label }}（{{ cat.count }}）
          </a-radio-button>
        </a-radio-group>
      </div>
      <div style="display: flex; gap: 8px">
        <a-radio-group v-model:value="viewMode" button-style="solid">
          <a-radio-button value="grid">
            <AppstoreOutlined />
          </a-radio-button>
          <a-radio-button value="table">
            <UnorderedListOutlined />
          </a-radio-button>
        </a-radio-group>

        <!-- 上传图片 -->
        <a-upload
          :show-upload-list="false"
          :before-upload="beforeUpload"
          :custom-request="customUpload"
          accept="image/jpeg,image/png,image/webp,image/jpg"
        >
          <a-button type="primary" :loading="uploading">
            <template #icon><UploadOutlined /></template>
            上传图片
          </a-button>
        </a-upload>

        <!-- 上传分类选择 -->
        <a-select
          v-model:value="uploadCategory"
          style="width: 130px"
          :options="uploadCategoryOptions"
        />
      </div>
    </div>

    <!-- 网格视图 -->
    <template v-if="viewMode === 'grid'">
      <div class="image-grid">
        <div
          v-for="img in filteredImages"
          :key="`${img.category}/${img.filename}`"
          class="image-card"
        >
          <div class="image-wrap" @click="openPreview(img)">
            <img :src="img.url" :alt="img.filename" loading="lazy" @error="onImgError" />
            <div class="image-overlay">
              <EyeOutlined style="font-size: 20px; color: #fff" />
            </div>
          </div>
          <div class="image-info">
            <div class="image-name" :title="img.filename">{{ img.filename }}</div>
            <div class="image-category">
              <a-tag :color="categoryColor(img.category)">{{ img.category }}</a-tag>
              <a-tag v-if="img.uploaded" color="gold" style="margin-left: 4px">新上传</a-tag>
            </div>
          </div>
          <div class="image-actions">
            <a-button type="link" size="small" @click="copyUrl(img)">
              <template #icon><CopyOutlined /></template>
              复制 URL
            </a-button>
            <a-popconfirm
              v-if="img.uploaded"
              title="确认删除这张图片？"
              ok-text="删除"
              ok-type="danger"
              @confirm="deleteImage(img)"
            >
              <a-button type="link" size="small" danger>
                <template #icon><DeleteOutlined /></template>
                删除
              </a-button>
            </a-popconfirm>
          </div>
        </div>
      </div>
      <div v-if="filteredImages.length === 0" class="empty-tip">
        <a-empty description="暂无图片" />
      </div>
    </template>

    <!-- 表格视图 -->
    <template v-else>
      <a-table
        :columns="tableColumns"
        :data-source="filteredImages"
        :pagination="{ pageSize: 10, showTotal: (t: number) => `共 ${t} 张` }"
        row-key="url"
        size="middle"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'preview'">
            <a-image
              :src="record.url"
              :width="80"
              :height="50"
              style="object-fit: cover; border-radius: 4px; cursor: pointer"
              @error="onImgError"
            />
          </template>
          <template v-else-if="column.key === 'filename'">
            <span style="font-family: monospace">{{ record.filename }}</span>
            <a-tag v-if="record.uploaded" color="gold" style="margin-left: 6px">新上传</a-tag>
          </template>
          <template v-else-if="column.key === 'category'">
            <a-tag :color="categoryColor(record.category)">{{ record.category }}</a-tag>
          </template>
          <template v-else-if="column.key === 'url'">
            <a-typography-text
              :copyable="{ text: record.url }"
              style="font-size: 12px; color: #666; max-width: 300px"
              ellipsis
            >
              {{ record.url }}
            </a-typography-text>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="copyUrl(record)">复制 URL</a-button>
              <a-popconfirm
                v-if="record.uploaded"
                title="确认删除这张图片？"
                ok-text="删除"
                ok-type="danger"
                @confirm="deleteImage(record)"
              >
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </template>

    <!-- 预览弹窗 -->
    <a-modal
      v-model:open="previewVisible"
      :title="previewImage?.filename"
      width="700px"
      :footer="null"
    >
      <template v-if="previewImage">
        <div style="text-align: center; margin-bottom: 16px">
          <img
            :src="previewImage.url"
            :alt="previewImage.filename"
            style="max-width: 100%; max-height: 500px; object-fit: contain; border-radius: 8px"
          />
        </div>
        <a-descriptions :column="2" size="small" bordered>
          <a-descriptions-item label="文件名">
            <span style="font-family: monospace">{{ previewImage.filename }}</span>
          </a-descriptions-item>
          <a-descriptions-item label="分类">
            <a-tag :color="categoryColor(previewImage.category)">{{ previewImage.category }}</a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="相对路径" :span="2">
            <a-typography-text
              v-if="previewImage.relativePath"
              :copyable="{ text: previewImage.relativePath }"
              style="font-size: 12px"
            >
              {{ previewImage.relativePath }}
            </a-typography-text>
            <span v-else class="text-gray">—（预置图片）</span>
          </a-descriptions-item>
          <a-descriptions-item label="访问 URL" :span="2">
            <a-typography-text :copyable="{ text: previewImage.url }" style="font-size: 12px">
              {{ previewImage.url }}
            </a-typography-text>
          </a-descriptions-item>
        </a-descriptions>
        <div style="margin-top: 16px; text-align: right">
          <a-space>
            <a-popconfirm
              v-if="previewImage.uploaded"
              title="确认删除这张图片？"
              ok-text="删除"
              ok-type="danger"
              @confirm="deleteAndClose(previewImage)"
            >
              <a-button danger>
                <template #icon><DeleteOutlined /></template>
                删除
              </a-button>
            </a-popconfirm>
            <a-button type="primary" @click="copyUrl(previewImage)">
              <template #icon><CopyOutlined /></template>
              复制 URL
            </a-button>
          </a-space>
        </div>
      </template>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import {
  AppstoreOutlined,
  UnorderedListOutlined,
  UploadOutlined,
  EyeOutlined,
  CopyOutlined,
  DeleteOutlined
} from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { buildStaticImageList, imageApi, type ImageItem } from '@/api/image'

const VITE_API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8086/api'

// 扩展 ImageItem，增加上传标识和相对路径
interface ImageItemEx extends ImageItem {
  /** 是否为后台上传（可删除） */
  uploaded?: boolean
  /** 后端返回的相对路径（uploaded=true 时可用） */
  relativePath?: string
}

const allImages = ref<ImageItemEx[]>([])
const activeCategory = ref<string>('all')
const viewMode = ref<'grid' | 'table'>('grid')
const showTip = ref(true)
const uploading = ref(false)
const uploadCategory = ref<string>('uploads')

const previewVisible = ref(false)
const previewImage = ref<ImageItemEx | null>(null)

const uploadCategoryOptions = [
  { value: 'uploads', label: '通用' },
  { value: 'banners', label: '轮播图' },
  { value: 'towns', label: '乡镇图片' },
  { value: 'news', label: '新闻封面' },
  { value: 'companies', label: '公司图片' }
]

// 分类统计
const categories = computed(() => {
  const map = new Map<string, number>()
  allImages.value.forEach(img => {
    map.set(img.category, (map.get(img.category) || 0) + 1)
  })
  const labelMap: Record<string, string> = {
    banners: '轮播图',
    towns: '乡镇图片',
    uploads: '通用',
    news: '新闻',
    companies: '公司'
  }
  return [...map.entries()].map(([key, count]) => ({
    key,
    label: labelMap[key] || key,
    count
  }))
})

const filteredImages = computed(() => {
  if (activeCategory.value === 'all') return allImages.value
  return allImages.value.filter(img => img.category === activeCategory.value)
})

const tableColumns = [
  { title: '预览', key: 'preview', width: 100 },
  { title: '文件名', key: 'filename', dataIndex: 'filename', width: 220 },
  { title: '分类', key: 'category', width: 110 },
  { title: '访问 URL', key: 'url' },
  { title: '操作', key: 'action', width: 170, fixed: 'right' as const }
]

function categoryColor(category: string) {
  const map: Record<string, string> = {
    banners: 'blue',
    towns: 'green',
    uploads: 'default',
    news: 'purple',
    companies: 'orange'
  }
  return map[category] || 'default'
}

function openPreview(img: ImageItemEx) {
  previewImage.value = img
  previewVisible.value = true
}

async function copyUrl(img: ImageItemEx) {
  try {
    await navigator.clipboard.writeText(img.url)
    message.success('URL 已复制到剪贴板')
  } catch {
    const el = document.createElement('textarea')
    el.value = img.url
    document.body.appendChild(el)
    el.select()
    document.execCommand('copy')
    document.body.removeChild(el)
    message.success('URL 已复制到剪贴板')
  }
}

function onImgError(e: Event) {
  const img = e.target as HTMLImageElement
  img.style.opacity = '0.3'
  img.alt = '图片加载失败'
}

// ---------- 上传 ----------

function beforeUpload(file: File) {
  const allowed = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp']
  if (!allowed.includes(file.type)) {
    message.error('仅支持 jpg / png / webp 格式')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    message.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

async function customUpload({ file }: { file: File }) {
  uploading.value = true
  try {
    const result = await imageApi.upload(file as File, uploadCategory.value)
    // 新上传的图片追加到列表顶部
    const filename = result.relativePath.split('/').pop() || (file as File).name
    const newItem: ImageItemEx = {
      category: uploadCategory.value,
      filename,
      url: result.url,
      ext: filename.split('.').pop()?.toLowerCase() || '',
      uploaded: true,
      relativePath: result.relativePath
    }
    allImages.value.unshift(newItem)
    message.success('上传成功')
  } catch (e: unknown) {
    message.error((e as Error).message || '上传失败')
  } finally {
    uploading.value = false
  }
}

// ---------- 删除 ----------

async function deleteImage(img: ImageItemEx) {
  if (!img.relativePath) {
    message.warning('预置图片不支持删除')
    return
  }
  try {
    await imageApi.delete(img.relativePath)
    allImages.value = allImages.value.filter(i => i.url !== img.url)
    message.success('删除成功')
  } catch (e: unknown) {
    message.error((e as Error).message || '删除失败')
  }
}

async function deleteAndClose(img: ImageItemEx) {
  await deleteImage(img)
  previewVisible.value = false
}

onMounted(() => {
  allImages.value = buildStaticImageList(VITE_API_BASE)
})
</script>

<style scoped>
.page-container { padding: 16px; }

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}

.filters { display: flex; gap: 8px; flex-wrap: wrap; }

.image-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 16px;
}

.image-card {
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
  transition: box-shadow 0.2s;
}

.image-card:hover { box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12); }

.image-wrap {
  position: relative;
  width: 100%;
  padding-top: 62%;
  overflow: hidden;
  cursor: pointer;
  background: #f5f5f5;
}

.image-wrap img {
  position: absolute;
  top: 0; left: 0;
  width: 100%; height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.image-card:hover .image-wrap img { transform: scale(1.05); }

.image-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
}

.image-card:hover .image-overlay { opacity: 1; }

.image-info { padding: 8px 10px 4px; }
.image-name {
  font-size: 13px;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 4px;
}
.image-category { margin-bottom: 4px; }

.image-actions {
  padding: 0 6px 6px;
  display: flex;
  justify-content: flex-end;
  gap: 4px;
}

.empty-tip { padding: 60px 0; text-align: center; }
.text-gray { color: #999; font-size: 12px; }
</style>
