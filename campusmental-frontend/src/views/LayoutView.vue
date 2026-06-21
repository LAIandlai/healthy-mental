<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="brand">校园心理社区</div>
      <el-menu
        mode="horizontal"
        :default-active="activeMenu"
        class="menu"
        @select="handleMenuSelect"
      >
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item v-if="userStore.role !== 'counselor' && userStore.role !== 'admin'" index="/assessment">心理测评</el-menu-item>
        <el-menu-item index="/rank">排行榜</el-menu-item>
        <el-menu-item v-if="userStore.role === 'counselor' || userStore.role === 'admin'" index="/counselor-appointments">预约管理</el-menu-item>
        <el-menu-item v-if="userStore.role === 'counselor' || userStore.role === 'admin'" index="/counselor-slots">时段管理</el-menu-item>
        <el-menu-item v-else index="/counselor">预约咨询</el-menu-item>
        <el-menu-item index="/profile">个人中心</el-menu-item>
      </el-menu>
    </el-header>
    <el-main class="main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeMenu = computed(() => {
  if (route.path.startsWith('/post/')) {
    return '/'
  }
  if (route.path.startsWith('/counselor-appointments')) {
    return '/counselor-appointments'
  }
  return route.path
})

const handleMenuSelect = (index: string) => {
  router.push(index)
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.header {
  display: flex;
  align-items: center;
  gap: 20px;
  background: #ffffff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.brand {
  min-width: 150px;
  font-weight: 700;
  color: #4d77ff;
}

.menu {
  border-bottom: none;
  flex: 1;
}

.main {
  padding: 24px;
}
</style>
