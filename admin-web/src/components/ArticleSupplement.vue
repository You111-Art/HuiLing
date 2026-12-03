<template>
  <a-form-item label="副文本">
    <div v-for="row in rows" :key="row.id" class="supplement-row">
      <a-textarea v-if="row.type === 'text'" :value="row.value" :rows="3"
                  aria-label="副文本段落" placeholder="填写补充文字" @update:value="update(row, $event)" />
      <ImageUploader v-else :model-value="row.value" :category="category" alt="副文本图片"
                     @update:model-value="update(row, $event)"
                     @uploading="setUploading(row.id, $event)" />
      <a-button type="link" danger :disabled="uploads.has(row.id)" @click="remove(row.id)">移除</a-button>
    </div>
    <a-space>
      <a-button @click="add('text')">添加文字</a-button>
      <a-button @click="add('image')">添加图片</a-button>
    </a-space>
  </a-form-item>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import ImageUploader from './ImageUploader.vue'
import type { SupplementBlock } from '@/api/news'

const props = defineProps<{ initial?: SupplementBlock[] | null; category: string }>()
const emit = defineEmits<{
  (event: 'change', blocks: SupplementBlock[]): void
  (event: 'uploading', busy: boolean): void
}>()
let nextId = 0
const rows = ref((props.initial || []).map(block => ({ ...block, id: nextId++ })))
const uploads = ref(new Set<number>())

function add(type: SupplementBlock['type']) {
  rows.value.push({ id: nextId++, type, value: '' })
}
function update(row: SupplementBlock, value: string) {
  row.value = value
  publish()
}
function publish() {
  emit('change', rows.value.filter(row => row.value.trim()).map(({ type, value }) => ({ type, value })))
}
function remove(id: number) {
  rows.value = rows.value.filter(row => row.id !== id)
  publish()
}
function setUploading(id: number, busy: boolean) {
  if (busy) uploads.value.add(id)
  else uploads.value.delete(id)
  emit('uploading', uploads.value.size > 0)
}
</script>

<style scoped>
.supplement-row { display: flex; align-items: flex-start; gap: 8px; margin-bottom: 12px; }
</style>
