<template>
  <div class="page-container-wrap">
    <!-- 页头 -->
    <div v-if="title || $slots.extra" class="page-header">
      <div class="page-title">
        <slot name="title">
          <span v-if="title">{{ title }}</span>
        </slot>
      </div>
      <div v-if="$slots.extra" class="page-extra">
        <slot name="extra" />
      </div>
    </div>

    <!-- 主内容 -->
    <a-spin :spinning="loading" :tip="loadingTip">
      <div class="page-body">
        <slot />
      </div>
    </a-spin>
  </div>
</template>

<!--
  PageContainer — 统一页面容器，提供标题栏、加载态包裹。

  用法：
    <PageContainer title="用户管理" :loading="loading">
      <template #extra>
        <a-button type="primary">新增</a-button>
      </template>
      <!-- 页面内容 -->
    </PageContainer>
-->

<script setup lang="ts">
withDefaults(
  defineProps<{
    /** 页面标题，也可通过 #title 插槽自定义 */
    title?: string
    /** 是否显示全局加载遮罩 */
    loading?: boolean
    /** 加载提示文字 */
    loadingTip?: string
  }>(),
  { title: undefined, loading: false, loadingTip: '加载中...' }
)
</script>

<style scoped>
.page-container-wrap {
  background: #fff;
  border-radius: 8px;
  min-height: 100%;
  overflow: hidden;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px 0;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 0;
}

.page-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  padding-bottom: 14px;
}

.page-extra {
  padding-bottom: 14px;
}

.page-body {
  padding: 16px 20px;
}
</style>
