<template>
  <div class="main-layout">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside width="280px" class="sidebar">
        <div class="logo">
          <h2>产品运营平台</h2>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/">
            <el-icon><Dashboard /></el-icon>
            <span>运营看板</span>
          </el-menu-item>
          <el-menu-item index="/tenants">
            <el-icon><User /></el-icon>
            <span>租户管理</span>
          </el-menu-item>
          <el-menu-item index="/features">
            <el-icon><Setting /></el-icon>
            <span>功能开关</span>
          </el-menu-item>
          <el-menu-item index="/versions">
            <el-icon><Package /></el-icon>
            <span>版本控制</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-container>
        <!-- 顶部导航栏 -->
        <el-header class="header">
          <div class="header-right">
            <el-dropdown>
              <span class="user-info">
                <el-icon><User /></el-icon>
                运营人员
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <!-- 页面内容 -->
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Dashboard, User, Setting, Package } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => {
  const path = route.path
  if (path === '/') return '/'
  return path.split('/')[1] ? `/${path.split('/')[1]}` : '/'
})

const handleMenuSelect = (index: string) => {
  router.push(index)
}

const handleLogout = () => {
  ElMessage.success('已退出登录')
  // 这里可以添加实际的登出逻辑
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
  background-color: #f5f5f5;
}

.el-container {
  height: 100%;
}

.sidebar {
  background-color: #fff;
  border-right: 1px solid #e0e0e0;
  overflow-y: auto;
}

.logo {
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid #e0e0e0;
}

.logo h2 {
  margin: 0;
  font-size: 18px;
  color: #333;
  font-family: 'Playfair Display', serif;
}

.menu {
  border: none;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e0e0e0;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding-right: 20px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #333;
}

.main-content {
  padding: 20px;
  background-color: #f5f5f5;
  overflow-y: auto;
}
</style>
