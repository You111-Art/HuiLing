<template>
  <div class="table-toolbar">
    <!-- 左侧：搜索/筛选区 -->
    <div class="toolbar-filters">
      <slot />
    </div>

    <!-- 右侧：操作按钮区 -->
    <div class="toolbar-actions">
      <!-- 刷新按钮（可选） -->
      <a-button v-if="showRefresh" :loading="refreshLoading" @click="emit('refresh')">
        <template #icon><ReloadOutlined /></template>
        {{ refreshText }}
      </a-button>

      <!-- 新增按钮（可选） -->
      <a-tooltip v-if="addDisabled && addDisabledTip" :title="addDisabledTip">
        <a-button type="primary" disabled>
          <template #icon><PlusOutlined /></template>
          {{ addText }}
        </a-button>
      </a-tooltip>
      <a-button
        v-else-if="showAdd"
        type="primary"
        :loading="addLoading"
        @click="emit('add')"
      >
        <template #icon><PlusOutlined /></template>
        {{ addText }}
      </a-button>

      <!-- 自定义右侧插槽 -->
      <slot name="actions" />
    </div>
  </div>
</template>

<!--
  TableToolbar — 列表页通用工具栏，左侧放筛选条件，右侧放操作按钮。

  用法：
    <TableToolbar
      show-add
      add-disabled
      add-disabled-tip="写入接口待后端补充"
      show-refresh
      @refresh="fetchList"
    >
      <a-input-search v-model:value="query.keyword" @search="fetchList" />
      <a-select v-model:value="query.status" allow-clear @change="fetchList">...</a-select>
    </TableToolbar>
-->

<script setup lang="ts">
import { ReloadOutlined, PlusOutlined } from '@ant-design/icons-vue'

withDefaults(
  defineProps<{
    /** 是否显示新增按钮 */
    showAdd?: boolean
    /** 新增按钮文字 */
    addText?: string
    /** 新增按钮是否禁用 */
    addDisabled?: boolean
    /** 禁用时的 tooltip 提示 */
    addDisabledTip?: string
    /** 新增按钮 loading */
    addLoading?: boolean
    /** 是否显示刷新按钮 */
    showRefresh?: boolean
    /** 刷新按钮文字 */
    refreshText?: string
    /** 刷新按钮 loading */
    refreshLoading?: boolean
  }>(),
  {
    showAdd: false,
    addText: '新增',
    addDisabled: false,
    addDisabledTip: undefined,
    addLoading: false,
    showRefresh: false,
    refreshText: '刷新',
    refreshLoading: false
  }
)

const emit = defineEmits<{
  (e: 'add'): void
  (e: 'refresh'): void
}>()
</script>

<style scoped>
.table-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.toolbar-filters {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  flex: 1;
}

.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}
</style>
