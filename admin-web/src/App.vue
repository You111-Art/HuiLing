<template>
  <a-config-provider :locale="zhCN">
    <!-- 全局路由切换进度条 -->
    <div v-if="routeLoading" class="global-loading-bar">
      <div class="loading-bar-inner" />
    </div>
    <router-view />
  </a-config-provider>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import zhCN from 'ant-design-vue/es/locale/zh_CN'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'

dayjs.locale('zh-cn')

const router = useRouter()
const routeLoading = ref(false)

router.beforeEach(() => { routeLoading.value = true })
router.afterEach(() => { routeLoading.value = false })
</script>

<style>
.global-loading-bar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  z-index: 9999;
  background: rgba(22, 119, 255, 0.15);
  overflow: hidden;
}

.loading-bar-inner {
  height: 100%;
  background: #1677ff;
  animation: loading-slide 1.2s ease-in-out infinite;
  transform-origin: left;
}

@keyframes loading-slide {
  0%   { transform: translateX(-100%) scaleX(0.3); }
  50%  { transform: translateX(0%)    scaleX(0.7); }
  100% { transform: translateX(100%)  scaleX(0.3); }
}
</style>
