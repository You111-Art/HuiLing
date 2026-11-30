<template>
  <a-layout class="basic-layout">
    <a-layout-sider
      class="navigation"
      v-model:collapsed="appStore.collapsed"
      collapsible
      breakpoint="lg"
      theme="dark"
      :trigger="null"
      width="220"
    >
      <div class="logo">{{ appStore.collapsed ? 'SC' : '智慧城市后台' }}</div>
      <a-menu
        theme="dark"
        mode="inline"
        :selected-keys="selectedKeys"
        :open-keys="openKeys"
        @update:openKeys="(v: string[]) => (openKeys = v)"
        @click="onMenuClick"
      >
        <template v-for="item in groupedMenu" :key="item.key">
          <a-sub-menu v-if="item.children?.length" :key="item.key">
            <template #title>
              <span>
                <component :is="resolveIcon(item.icon)" />
                <span>{{ item.title }}</span>
              </span>
            </template>
            <a-menu-item v-for="c in item.children" :key="c.key">
              <component :is="resolveIcon(c.icon)" />
              <span>{{ c.title }}</span>
            </a-menu-item>
          </a-sub-menu>
          <a-menu-item v-else :key="item.key">
            <component :is="resolveIcon(item.icon)" />
            <span>{{ item.title }}</span>
          </a-menu-item>
        </template>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header class="header">
        <div class="header-left">
          <a-button type="text" @click="appStore.toggleCollapsed">
            <MenuFoldOutlined v-if="!appStore.collapsed" />
            <MenuUnfoldOutlined v-else />
          </a-button>
          <a-breadcrumb>
            <a-breadcrumb-item v-for="(b, i) in breadcrumbs" :key="i">
              {{ b }}
            </a-breadcrumb-item>
          </a-breadcrumb>
        </div>
        <div class="header-right">
          <a-dropdown>
            <span class="user-info">
              <a-avatar :src="userStore.userInfo?.avatar" style="background: #1677ff">
                {{ avatarText }}
              </a-avatar>
              <span style="margin-left: 8px">
                {{ userStore.userInfo?.nickname || userStore.userInfo?.phone || '管理员' }}
              </span>
            </span>
            <template #overlay>
              <a-menu @click="onUserMenuClick">
                <a-menu-item key="logout">
                  <LogoutOutlined /> 退出登录
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>
      <a-layout-content class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" :key="route.fullPath" />
          </transition>
        </router-view>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { computed, ref, watch, markRaw, onBeforeUnmount, type Component } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import * as Icons from '@ant-design/icons-vue'
import { MenuFoldOutlined, MenuUnfoldOutlined, LogoutOutlined } from '@ant-design/icons-vue'
import { Modal } from 'ant-design-vue'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'
import { useTodoStore } from '@/store/todos'
import { adminMenuRoutes, canOpen } from '@/router'

const appStore = useAppStore()
const userStore = useUserStore()
const todos = useTodoStore()
const router = useRouter()
const route = useRoute()

interface MenuNode {
  key: string
  title: string
  icon?: string
  children?: MenuNode[]
}

const groupedMenu = computed<MenuNode[]>(() => {
  const groups = new Map<string, MenuNode>()
  const standalone: MenuNode[] = []
  for (const r of adminMenuRoutes) {
    if (!canOpen(userStore.userInfo?.role, r.path)) continue
    const meta = (r.meta ?? {}) as { title?: string; icon?: string; group?: string }
    const node: MenuNode = {
      key: r.path,
      title: meta.title || String(r.name),
      icon: meta.icon
    }
    if (meta.group) {
      if (!groups.has(meta.group)) {
        groups.set(meta.group, { key: `group:${meta.group}`, title: meta.group, children: [] })
      }
      groups.get(meta.group)!.children!.push(node)
    } else {
      standalone.push(node)
    }
  }
  return [...standalone, ...groups.values()]
})

const selectedKeys = computed<string[]>(() => [route.path])
const openKeys = ref<string[]>([])
onBeforeUnmount(todos.reset)

watch(
  () => route.path,
  () => {
    const matched = adminMenuRoutes.find(r => r.path === route.path)
    const group = (matched?.meta as { group?: string } | undefined)?.group
    if (group) {
      const k = `group:${group}`
      if (!openKeys.value.includes(k)) openKeys.value.push(k)
    }
  },
  { immediate: true }
)

const breadcrumbs = computed<string[]>(() => {
  const meta = (route.meta ?? {}) as { title?: string; group?: string }
  const list: string[] = []
  if (meta.group) list.push(meta.group)
  if (meta.title) list.push(meta.title)
  return list.length ? list : ['首页']
})

const avatarText = computed(() => {
  const name = userStore.userInfo?.nickname || userStore.userInfo?.realName || 'A'
  return name.slice(0, 1).toUpperCase()
})

function resolveIcon(name?: string): Component | null {
  if (!name) return null
  const icon = (Icons as unknown as Record<string, Component>)[name]
  return icon ? markRaw(icon) : null
}

function onMenuClick(ev: { key: string }) {
  if (ev.key.startsWith('group:')) return
  router.push(ev.key)
}

function onUserMenuClick(ev: { key: string }) {
  if (ev.key === 'logout') {
    Modal.confirm({
      title: '确认退出登录？',
      onOk: async () => {
        await userStore.logout()
        router.push('/login')
      }
    })
  }
}
</script>

<style scoped lang="less">
.basic-layout {
  min-height: 100vh;
}
.navigation {
  position: sticky;
  top: 0;
  align-self: flex-start;
  height: 100vh;
  height: 100dvh;

  :deep(.ant-layout-sider-children) {
    display: flex;
    flex-direction: column;
  }

  .logo {
    flex-shrink: 0;
  }

  :deep(.ant-menu-root) {
    min-height: 0;
    overflow-y: auto;
    overscroll-behavior-y: contain;
  }
}
.logo {
  height: 56px;
  line-height: 56px;
  text-align: center;
  color: #fff;
  font-weight: 600;
  letter-spacing: 2px;
  background: rgba(255, 255, 255, 0.05);
}
.header {
  background: #fff;
  padding: 0 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.user-info {
  display: inline-flex;
  align-items: center;
  cursor: pointer;
  padding: 0 8px;
}
.content {
  padding: 16px;
}
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
