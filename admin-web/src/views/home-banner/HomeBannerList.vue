<template>
  <div class="page-container">
    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="page-title">首页轮播图</div>
      <a-space>
        <a-button :loading="loading" @click="fetchList">
          <template #icon><ReloadOutlined /></template>
          刷新
        </a-button>
        <a-button type="primary" @click="openCreate">
          <template #icon><PlusOutlined /></template>
          新增
        </a-button>
      </a-space>
    </div>

    <!-- 列表 -->
    <a-table
      :columns="columns"
      :data-source="list"
      :loading="loading"
      :pagination="false"
      row-key="id"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'image'">
          <a-image
            v-if="record.image"
            :src="buildImageUrl(record.image)"
            :width="140"
            :height="56"
            style="object-fit: cover; border-radius: 4px"
          />
          <span v-else class="text-gray">—</span>
        </template>
        <template v-else-if="column.key === 'linkUrl'">
          <span v-if="record.linkUrl" style="font-family: monospace; font-size: 12px">
            {{ record.linkUrl }}
          </span>
          <span v-else class="text-gray">—</span>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="record.status === 'ACTIVE' ? 'green' : 'default'">
            {{ record.status === 'ACTIVE' ? '启用' : '禁用' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
            <a-button
              type="link"
              size="small"
              @click="toggleStatus(record)"
            >
              {{ record.status === 'ACTIVE' ? '禁用' : '启用' }}
            </a-button>
            <a-popconfirm
              title="确认删除该轮播图？"
              ok-text="删除"
              ok-type="danger"
              @confirm="removeBanner(record)"
            >
              <a-button type="link" size="small" danger>删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 编辑/新增 弹窗 -->
    <a-modal
      v-model:open="editVisible"
      :title="editForm.id ? '编辑轮播图' : '新增轮播图'"
      width="560px"
      :confirm-loading="submitting"
      @ok="submit"
      @cancel="editVisible = false"
    >
      <a-form
        ref="formRef"
        :model="editForm"
        :rules="rules"
        layout="vertical"
      >
        <a-form-item label="标题" name="title">
          <a-input v-model:value="editForm.title" placeholder="请输入标题" />
        </a-form-item>

        <a-form-item label="图片" name="image">
          <ImageUploader
            v-model="editForm.image"
            category="banners"
            hint="上传轮播图&#10;jpg/png/webp ≤5MB&#10;建议尺寸 750×300"
          />
        </a-form-item>

        <a-form-item label="跳转链接" name="linkUrl">
          <a-input
            v-model:value="editForm.linkUrl"
            placeholder="如 /pages/news/detail?id=1 或完整 URL"
          />
        </a-form-item>

        <a-form-item label="排序权重" name="sortOrder">
          <a-input-number
            v-model:value="editForm.sortOrder"
            :min="0"
            :max="9999"
            style="width: 160px"
          />
          <span style="margin-left: 8px; color: #999; font-size: 12px">越大越靠前</span>
        </a-form-item>

        <a-form-item label="状态" name="status">
          <a-radio-group v-model:value="editForm.status">
            <a-radio value="ACTIVE">启用</a-radio>
            <a-radio value="INACTIVE">禁用</a-radio>
          </a-radio-group>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, reactive, computed } from 'vue'
import { PlusOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import type { FormInstance, Rule } from 'ant-design-vue/es/form'
import { homeBannerApi, type HomeBanner } from '@/api/homeBanner'
import { buildImageUrl } from '@/utils/format'
import ImageUploader from '@/components/ImageUploader.vue'

const loading = ref(false)
const list = ref<HomeBanner[]>([])
const submitting = ref(false)
const editVisible = ref(false)
const formRef = ref<FormInstance>()

const editForm = reactive<Partial<HomeBanner>>({
  id: undefined,
  title: '',
  image: '',
  linkUrl: '',
  sortOrder: 0,
  status: 'ACTIVE'
})

const rules: Record<string, Rule[]> = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  image: [{ required: true, message: '请上传图片', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态' }]
}

const columns = computed(() => [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '标题', dataIndex: 'title', key: 'title' },
  { title: '图片', key: 'image', width: 160 },
  { title: '跳转链接', key: 'linkUrl', ellipsis: true },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 80 },
  { title: '状态', key: 'status', width: 90 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
])

async function fetchList() {
  loading.value = true
  try {
    list.value = await homeBannerApi.adminList()
  } catch (e: unknown) {
    message.error((e as Error).message || '加载失败')
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(editForm, {
    id: undefined,
    title: '',
    image: '',
    linkUrl: '',
    sortOrder: 0,
    status: 'ACTIVE'
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(record: HomeBanner) {
  Object.assign(editForm, {
    id: record.id,
    title: record.title,
    image: record.image,
    linkUrl: record.linkUrl,
    sortOrder: record.sortOrder,
    status: record.status
  })
  editVisible.value = true
  formRef.value?.clearValidate()
}

async function submit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  submitting.value = true
  try {
    const payload: Partial<HomeBanner> = {
      title: editForm.title,
      image: editForm.image,
      linkUrl: editForm.linkUrl,
      sortOrder: editForm.sortOrder,
      status: editForm.status
    }
    if (editForm.id) {
      await homeBannerApi.update(editForm.id, payload)
      message.success('更新成功')
    } else {
      await homeBannerApi.create(payload)
      message.success('创建成功')
    }
    editVisible.value = false
    fetchList()
  } catch (e: unknown) {
    message.error((e as Error).message || '保存失败')
  } finally {
    submitting.value = false
  }
}

async function toggleStatus(record: HomeBanner) {
  const newStatus = record.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
  try {
    await homeBannerApi.update(record.id, { status: newStatus })
    record.status = newStatus
    message.success(newStatus === 'ACTIVE' ? '已启用' : '已禁用')
  } catch (e: unknown) {
    message.error((e as Error).message || '操作失败')
  }
}

async function removeBanner(record: HomeBanner) {
  try {
    await homeBannerApi.remove(record.id)
    list.value = list.value.filter(b => b.id !== record.id)
    message.success('删除成功')
  } catch (e: unknown) {
    message.error((e as Error).message || '删除失败')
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
}
.page-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}
.text-gray { color: #999; font-size: 12px; }
</style>
