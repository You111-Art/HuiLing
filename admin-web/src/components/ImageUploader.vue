<template>
  <div class="image-uploader">
    <!-- 已有图片预览 -->
    <div v-if="modelValue && !uploading" class="preview-wrap">
      <img :src="previewSrc" :alt="alt" class="preview-img" @error="onImgError" />
      <div class="preview-actions">
        <a-space>
          <a-button size="small" type="text" @click="handlePreview">
            <template #icon><EyeOutlined /></template>
          </a-button>
          <a-button size="small" type="text" danger @click="handleRemove">
            <template #icon><DeleteOutlined /></template>
          </a-button>
        </a-space>
      </div>
    </div>

    <!-- 上传区域 -->
    <a-upload
      v-else
      :disabled="uploading"
      :show-upload-list="false"
      :before-upload="beforeUpload"
      :custom-request="customRequest"
      accept="image/jpeg,image/png,image/webp,image/jpg"
    >
      <div class="upload-trigger" :class="{ uploading }">
        <a-spin v-if="uploading" />
        <template v-else>
          <PlusOutlined style="font-size: 20px; color: #999" />
          <div class="upload-hint">{{ hint }}</div>
        </template>
      </div>
    </a-upload>
    <div v-if="showDimensions && dimensions && (uploading || modelValue)" class="dimension-hint">
      {{ dimensions }}
    </div>

    <!-- 图片预览弹窗 -->
    <a-modal
      v-model:open="previewVisible"
      :footer="null"
      :title="alt || '图片预览'"
      width="600px"
    >
      <img :src="previewSrc" style="width: 100%; border-radius: 4px" />
    </a-modal>
  </div>
</template>

<!--
  ImageUploader — 图片上传组件，直接上传到后端 /admin/upload/image。

  用法：
    <ImageUploader v-model="form.imageUrl" category="banners" />
    <ImageUploader v-model="form.logo" category="companies" :max-size="2" hint="上传 Logo（≤2MB）" />

  modelValue 始终是后端返回的相对路径（如 banners/2024-01/abc.jpg），
  展示时通过 buildImageUrl 拼接完整 URL。
-->

<script setup lang="ts">
import { computed, ref } from 'vue'
import { EyeOutlined, DeleteOutlined, PlusOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { buildImageUrl } from '@/utils/format'
import { imageApi } from '@/api/image'

const props = withDefaults(
  defineProps<{
    /** 当前图片相对路径或完整 URL */
    modelValue?: string | null
    /** 后端存储分类目录（banners/towns/news/companies/uploads 等） */
    category?: string
    /** 最大文件大小，单位 MB，默认 5 */
    maxSize?: number
    /** 上传区域提示文字 */
    hint?: string
    showDimensions?: boolean
    /** 图片 alt 文字 */
    alt?: string
  }>(),
  {
    modelValue: null,
    category: 'uploads',
    maxSize: 5,
    hint: '点击上传图片\njpg/png/webp ≤5MB',
    alt: '图片'
  }
)

const emit = defineEmits<{
  (e: 'update:modelValue', val: string): void
  /** 上传成功后触发，传递完整上传结果（含 url、relativePath、size） */
  (e: 'uploaded', result: { relativePath: string; url: string; size: number }): void
  (e: 'uploading', value: boolean): void
  (e: 'remove'): void
}>()

const uploading = ref(false)
const previewVisible = ref(false)
const dimensions = ref('')

const previewSrc = computed(() => buildImageUrl(props.modelValue))

function beforeUpload(file: File): boolean {
  const allowed = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp']
  if (!allowed.includes(file.type)) {
    message.error('仅支持 jpg / png / webp 格式')
    return false
  }
  const maxBytes = props.maxSize * 1024 * 1024
  if (file.size > maxBytes) {
    message.error(`图片大小不能超过 ${props.maxSize}MB`)
    return false
  }
  return true
}

async function customRequest({ file }: { file: File }) {
  dimensions.value = ''
  uploading.value = true
  emit('uploading', true)
  try {
    const result = await imageApi.upload(file, props.category, ({ originalWidth, originalHeight, width, height }) => {
      if (props.showDimensions) {
        dimensions.value = `原图 ${originalWidth} × ${originalHeight} px，上传尺寸 ${width} × ${height} px（宽 × 高）`
      }
    })
    emit('update:modelValue', result.relativePath)
    emit('uploaded', {
      relativePath: result.relativePath,
      url: result.url,
      size: result.size
    })
    message.success('上传成功')
  } catch (e: unknown) {
    message.error((e as Error).message || '上传失败')
  } finally {
    uploading.value = false
    emit('uploading', false)
  }
}

function handlePreview() {
  previewVisible.value = true
}

function handleRemove() {
  dimensions.value = ''
  emit('update:modelValue', '')
  emit('remove')
}

function onImgError(e: Event) {
  const img = e.target as HTMLImageElement
  img.style.opacity = '0.3'
}
</script>

<style scoped>
.image-uploader {
  display: inline-block;
}

.dimension-hint {
  margin-top: 6px;
  color: #595959;
  font-size: 12px;
}

.preview-wrap {
  position: relative;
  width: 104px;
  height: 104px;
  border: 1px solid #d9d9d9;
  border-radius: 8px;
  overflow: hidden;
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-actions {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
}

.preview-wrap:hover .preview-actions {
  opacity: 1;
}

.upload-trigger {
  width: 104px;
  height: 104px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.2s;
  background: #fafafa;
  gap: 6px;
}

.upload-trigger:hover {
  border-color: #1677ff;
}

.upload-trigger.uploading {
  cursor: not-allowed;
}

.upload-hint {
  font-size: 11px;
  color: #999;
  text-align: center;
  white-space: pre-line;
  line-height: 1.4;
  padding: 0 6px;
}
</style>
