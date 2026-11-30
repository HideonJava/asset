<template>
  <div class="layout" :class="{ collapsed: appStore.collapsed }">
    <aside class="layout-sidebar">
      <div class="logo">
        <el-icon :size="22"><Box /></el-icon>
        <span v-show="!appStore.collapsed" class="logo-text">固定资产</span>
      </div>
      <el-scrollbar class="menu-scroll">
        <el-menu
          :default-active="activeMenu"
          :collapse="appStore.collapsed"
          background-color="#0f172a"
          text-color="#94a3b8"
          active-text-color="#ffffff"
          router
        >
          <template v-for="item in userStore.menus" :key="item.id">
            <el-sub-menu v-if="item.children?.length" :index="resolvePath(item.path)">
              <template #title>
                <el-icon v-if="item.icon">
                  <component :is="item.icon" />
                </el-icon>
                <span>{{ item.name || item.menuName }}</span>
              </template>
              <el-menu-item
                v-for="child in item.children"
                :key="child.id"
                :index="resolvePath(child.path)"
              >
                <el-icon v-if="child.icon">
                  <component :is="child.icon" />
                </el-icon>
                <span>{{ child.name || child.menuName }}</span>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else :index="resolvePath(item.path)">
              <el-icon v-if="item.icon">
                <component :is="item.icon" />
              </el-icon>
              <span>{{ item.name || item.menuName }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </aside>

    <div class="layout-main">
      <header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="appStore.toggleSidebar">
            <Fold v-if="!appStore.collapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">
              {{ route.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <span class="user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
          <el-dropdown @command="handleCommand">
            <el-avatar :size="32" class="avatar">
              {{ (userStore.userInfo?.realName || 'U').charAt(0) }}
            </el-avatar>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <main class="layout-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Box, Fold, Expand } from '@element-plus/icons-vue'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

function resolvePath(path?: string): string {
  if (!path) return '/'
  return path.startsWith('/') ? path : `/${path}`
}

async function handleCommand(cmd: string): Promise<void> {
  if (cmd === 'logout') {
    await userStore.logout()
    router.replace('/login')
  }
}
</script>

<style scoped lang="scss">
.layout {
  display: flex;
  width: 100%;
  height: 100%;
}

.layout-sidebar {
  width: $sidebar-width;
  background: $sidebar-bg;
  color: $sidebar-text;
  transition: width 0.2s ease;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;

  .logo {
    height: $header-height;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    color: #fff;
    font-weight: 600;
    font-size: 16px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  }

  .logo-text {
    white-space: nowrap;
  }

  .menu-scroll {
    flex: 1;
  }

  :deep(.el-menu) {
    border-right: none;
  }

  :deep(.el-menu-item.is-active) {
    background: $sidebar-active !important;
  }
}

.collapsed .layout-sidebar {
  width: $sidebar-collapsed-width;
}

.layout-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  background: $content-bg;
}

.layout-header {
  height: $header-height;
  background: #fff;
  border-bottom: 1px solid $border-color;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: $text-secondary;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  color: $text-secondary;
  font-size: 13px;
}

.avatar {
  background: $primary;
  cursor: pointer;
  color: #fff;
  font-size: 14px;
}

.layout-content {
  flex: 1;
  overflow: auto;
  padding: 16px 20px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
