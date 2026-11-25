<template>
  <!-- 后台管理主布局 -->
  <el-container class="admin-layout">
    <!-- 左侧侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="admin-aside">
      <!-- Logo 区域 -->
      <div class="logo-area">
        <el-icon :size="24" color="#3b82f6"><Box /></el-icon>
        <span v-show="!isCollapse" class="logo-text">盲盒管理系统</span>
      </div>
      <!-- 动态导航菜单 -->
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        unique-opened
        background-color="#1f2937"
        text-color="#9ca3af"
        active-text-color="#60a5fa"
        class="sidebar-menu"
        @select="handleMenuSelect"
      >
        <template v-for="menu in menuTree" :key="menu.id">
          <!-- 有子菜单：使用 el-sub-menu -->
          <el-sub-menu v-if="menu.children && menu.children.length" :index="'sub-' + menu.id">
            <template #title>
              <el-icon><component :is="menu.icon" /></el-icon>
              <span>{{ menu.name }}</span>
            </template>
            <el-menu-item
              v-for="child in menu.children"
              :key="child.id"
              :index="child.path"
            >
              <el-icon><component :is="child.icon" /></el-icon>
              <span>{{ child.name }}</span>
            </el-menu-item>
          </el-sub-menu>
          <!-- 无子菜单：直接使用 el-menu-item -->
          <el-menu-item v-else :index="menu.path">
            <el-icon><component :is="menu.icon" /></el-icon>
            <span>{{ menu.name }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <!-- 右侧主区域 -->
    <el-container class="main-container">
      <!-- 顶部 Header -->
      <el-header class="admin-header">
        <div class="header-left">
          <!-- 折叠/展开按钮 -->
          <el-icon class="collapse-btn" :size="20" @click="toggleCollapse">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <!-- 面包屑导航 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title && route.meta.title !== '首页'">
              {{ route.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <!-- 用户头像和下拉菜单 -->
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="34" :src="userStore.user.avatar || ''" class="user-avatar">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userStore.user.nickname || '管理员' }}</span>
              <el-icon :size="14"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区域 -->
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getMenuByRoleId } from '@/api/menu'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 侧边栏折叠状态
const isCollapse = ref(false)
// 菜单树（后端已返回树形结构）
const menuTree = ref([])

const activeMenu = computed(() => route.path)

/** 切换侧边栏折叠 */
function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

/** 过滤隐藏菜单（递归处理子菜单） */
function filterHidden(menus) {
  return menus.filter(m => m.hidden !== 1).map(m => ({
    ...m,
    children: m.children ? filterHidden(m.children) : []
  }))
}

/** 加载当前角色对应的菜单（后端已返回树形结构） */
async function loadMenus() {
  try {
    const roleId = userStore.user.roleId
    if (!roleId) return
    const res = await getMenuByRoleId(roleId)
    menuTree.value = filterHidden(res.data || [])
  } catch (e) {
    console.error('菜单加载失败', e)
  }
}

/** 菜单点击导航 */
function handleMenuSelect(index) {
  if (index && index !== route.path) {
    router.push(index)
  }
}

/** 下拉菜单命令处理 */
function handleCommand(command) {
  if (command === 'profile') {
    router.push('/admin/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.clearUser()
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}

onMounted(() => {
  loadMenus()
})
</script>

<style scoped>
/* 整体布局：占满全屏 */
.admin-layout {
  height: 100vh;
  overflow: hidden;
}

/* 侧边栏 */
.admin-aside {
  background-color: #1f2937;
  transition: width 0.3s;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* Logo 区域 */
.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-bottom: 1px solid #374151;
  flex-shrink: 0;
}
.logo-text {
  color: #f9fafb;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 1px;
  white-space: nowrap;
}

/* 菜单样式 */
.sidebar-menu {
  border-right: none;
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}
.sidebar-menu::-webkit-scrollbar {
  width: 0;
}

/* 菜单激活项左侧高亮条 */
.sidebar-menu :deep(.el-menu-item.is-active) {
  background-color: rgba(59, 130, 246, 0.15) !important;
  border-right: 3px solid #3b82f6;
}

/* 右侧主容器 */
.main-container {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 顶部 Header */
.admin-header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  border-bottom: 1px solid #e5e7eb;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  flex-shrink: 0;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.collapse-btn {
  cursor: pointer;
  color: #4b5563;
  transition: color 0.2s;
}
.collapse-btn:hover {
  color: #2563eb;
}

/* 用户信息 */
.header-right {
  display: flex;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background-color 0.2s;
}
.user-info:hover {
  background-color: #f3f4f6;
}
.user-avatar {
  background-color: #dbeafe;
  color: #2563eb;
}
.user-name {
  font-size: 14px;
  color: #374151;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 主内容 */
.admin-main {
  background-color: #f3f4f6;
  overflow-y: auto;
  padding: 16px;
}
</style>
