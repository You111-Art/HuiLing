<template>
  <div class="not-found-wrap">
    <a-result status="404" title="404" sub-title="抱歉，您访问的页面不存在。">
      <template #extra>
        <a-space>
          <a-button type="primary" @click="$router.push('/dashboard')">
            <template #icon><HomeOutlined /></template>
            返回首页
          </a-button>
          <a-button @click="$router.back()">
            <template #icon><ArrowLeftOutlined /></template>
            返回上一页
          </a-button>
        </a-space>
      </template>
    </a-result>
  </div>
</template>

<script setup lang="ts">
import { HomeOutlined, ArrowLeftOutlined } from '@ant-design/icons-vue'
</script>

<style scoped>
.not-found-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: #f5f7fa;
}
</style>
