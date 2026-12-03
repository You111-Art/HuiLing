<template>
  <a-modal open title="我的页设置" ok-text="保存" :confirm-loading="saving"
           :ok-button-props="{ disabled: !ready || uploading }" :mask-closable="false"
           @ok="save" @cancel="close">
    <a-form v-if="ready" layout="vertical">
      <a-form-item label="顶部横幅" extra="建议宽 750 × 高 500 px，上传前自动压缩。清空并保存可恢复默认图。">
        <ImageUploader v-model="banner" category="profile" alt="我的页顶部横幅" show-dimensions @uploading="uploading = $event" />
      </a-form-item>
    </a-form>
    <a-spin v-else-if="loading" />
    <a-button v-else @click="load">重新加载设置</a-button>
  </a-modal>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { message } from 'ant-design-vue'
import ImageUploader from '@/components/ImageUploader.vue'
import { userApi } from '@/api/user'

const emit = defineEmits<{ (event: 'close'): void }>()
const banner = ref('')
const ready = ref(false)
const loading = ref(true)
const uploading = ref(false)
const saving = ref(false)

async function load() {
  loading.value = true
  try {
    banner.value = (await userApi.pageSettings()).bannerImage
    ready.value = true
  } catch {
    // 请求组件显示错误，保留重试入口。
  } finally {
    loading.value = false
  }
}

function close() {
  if (!uploading.value && !saving.value) emit('close')
}

async function save() {
  if (!ready.value || uploading.value || saving.value) return
  saving.value = true
  try {
    await userApi.savePageSettings(banner.value)
    message.success('我的页设置已保存')
    emit('close')
  } catch {
    // 保存失败时保留已上传的图片，以便重试。
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
