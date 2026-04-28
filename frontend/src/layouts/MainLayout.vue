<template>
  <el-container class="h-full">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="bg-gray-800 transition-all duration-300">
      <div class="h-16 flex items-center justify-center border-b border-gray-700">
        <h1 v-if="!isCollapse" class="text-white text-lg font-bold">FormFlow</h1>
        <span v-else class="text-white text-xl font-bold">F</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#1f2937"
        text-color="#9ca3af"
        active-text-color="#409eff"
        class="border-none"
      >
        <template v-for="item in menuItems" :key="item.path">
          <el-menu-item v-if="!item.hidden" :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="bg-white border-b border-gray-200 flex items-center justify-between px-4">
        <div class="flex items-center">
          <el-icon
            class="text-gray-600 cursor-pointer mr-4 text-xl"
            @click="isCollapse = !isCollapse"
          >
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="flex items-center gap-4">
          <el-dropdown @command="handleCommand">
            <div class="flex items-center cursor-pointer hover:bg-gray-100 px-3 py-1 rounded">
              <el-avatar :size="32" class="bg-primary">
                {{ userStore.userInfo?.realName?.charAt(0) || userStore.userInfo?.username?.charAt(0)?.toUpperCase() }}
              </el-avatar>
              <span class="ml-2 text-gray-700">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
              <el-icon class="ml-1"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="bg-gray-100 p-6 overflow-auto">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import type { RouteLocationNormalized } from 'vue-router'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

const menuItems = computed(() => {
  const routes = route.matched[0]?.children || []
  return routes
    .filter(r => !r.meta?.hidden)
    .map(r => ({
      path: r.path.startsWith('/') ? r.path : `/${r.path}`,
      title: r.meta?.title || '',
      icon: r.meta?.icon || 'Document',
      hidden: r.meta?.hidden || false,
      roles: r.meta?.roles || []
    }))
    .filter(item => {
      if (item.roles.length === 0) return true
      return item.roles.some(role => userStore.roles.includes(role))
    })
})

const breadcrumbs = computed(() => {
  const crumbs: { path: string; title: string }[] = [{ path: '/dashboard', title: '首页' }]
  
  route.matched.forEach((r: RouteLocationNormalized) => {
    if (r.meta?.title && r.path !== '/') {
      crumbs.push({
        path: r.path,
        title: r.meta.title as string
      })
    }
  })
  
  return crumbs
})

const handleCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
  } else if (command === 'profile') {
    // TODO: 个人中心页面
  }
}
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
