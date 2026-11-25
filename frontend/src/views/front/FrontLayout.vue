<template>
  <div class="front-layout">
    <header class="front-header">
      <div class="header-inner">
        <div class="header-logo" @click="router.push('/')">
          <span class="logo-emoji">🎁</span>
          <span class="logo-text">盲盒潮玩</span>
        </div>

        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          :ellipsis="false"
          class="nav-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/products">商品</el-menu-item>
          <el-menu-item index="/blindbox">盲盒</el-menu-item>
          <el-menu-item index="/cart">购物车</el-menu-item>
          <el-menu-item index="/my-orders">我的订单</el-menu-item>
          <el-menu-item index="/my-address">地址管理</el-menu-item>
        </el-menu>

        <div class="header-right">
          <template v-if="userStore.user.id">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-chip">
                <el-avatar :size="30" :src="userStore.user.avatar || ''" class="user-avatar">
                  <el-icon :size="14"><UserFilled /></el-icon>
                </el-avatar>
                <span class="user-nickname">{{ userStore.user.nickname || '潮玩er' }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile"><el-icon><User /></el-icon>个人中心</el-dropdown-item>
                  <el-dropdown-item command="address"><el-icon><Location /></el-icon>收货地址</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.user.roleId === 1" command="admin" divided><el-icon><Setting /></el-icon>后台管理</el-dropdown-item>
                  <el-dropdown-item command="logout" :divided="userStore.user.roleId !== 1"><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button class="btn-login" round @click="router.push('/login')">登录</el-button>
            <el-button class="btn-register" round @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="front-main">
      <router-view />
    </main>

    <footer class="front-footer">
      <div class="footer-wave"></div>
      <div class="footer-inner">
        <div class="footer-links">
          <a href="javascript:void(0)">关于我们</a>
          <span class="dot">·</span>
          <a href="javascript:void(0)">帮助中心</a>
          <span class="dot">·</span>
          <a href="javascript:void(0)">联系客服</a>
        </div>
        <p class="footer-copyright">© 2026 盲盒潮玩商城 · 拆开快乐</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => {
  const path = route.path
  if (path === '/') return '/'
  if (path.startsWith('/product')) return '/products'
  if (path.startsWith('/blindbox')) return '/blindbox'
  if (path.startsWith('/cart')) return '/cart'
  if (path.startsWith('/my-address')) return '/my-address'
  if (path.startsWith('/my-')) return '/my-orders'
  return path
})

function handleMenuSelect(index) {
  if (index && index !== route.path) {
    router.push(index)
  }
}

function handleCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/my-profile')
      break
    case 'address':
      router.push('/my-address')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      ElMessageBox.confirm('确定退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userStore.clearUser()
        router.push('/login')
        ElMessage.success('已退出登录')
      }).catch(() => {})
      break
  }
}
</script>

<style scoped>
.front-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: #fefefe;
}

/* ========== HEADER ========== */
.front-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  height: 68px;
  background: #fff;
  border-bottom: 3px solid #fde047;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.05);
}
.header-inner {
  max-width: 1300px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 28px;
}

.header-logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  margin-right: 36px;
  flex-shrink: 0;
}
.logo-emoji {
  font-size: 28px;
  animation: wiggle 2s ease-in-out infinite;
}
@keyframes wiggle {
  0%, 100% { transform: rotate(0deg); }
  25% { transform: rotate(-8deg); }
  75% { transform: rotate(8deg); }
}
.logo-text {
  font-size: 20px;
  font-weight: 900;
  background: linear-gradient(90deg, #f43f5e, #2563eb);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  letter-spacing: 2px;
}

/* Nav menu */
.nav-menu {
  flex: 1;
  border-bottom: none !important;
  background: transparent;
}
.nav-menu :deep(.el-menu-item) {
  font-size: 15px;
  font-weight: 700;
  height: 68px;
  line-height: 68px;
  padding: 0 22px;
  color: #374151;
  border-bottom: 3px solid transparent !important;
  transition: all 0.2s;
}
.nav-menu :deep(.el-menu-item:hover) {
  color: #f43f5e;
  background: transparent !important;
}
.nav-menu :deep(.el-menu-item.is-active) {
  color: #f43f5e !important;
  border-bottom-color: #f43f5e !important;
  background: transparent !important;
}

/* Right area */
.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
  margin-left: 24px;
}
.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 5px 14px 5px 5px;
  background: #fef2f2;
  border-radius: 50px;
  transition: background 0.2s;
}
.user-chip:hover {
  background: #fecdd3;
}
.user-avatar {
  background: #fda4af;
  color: #fff;
}
.user-nickname {
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.btn-login {
  background: #f43f5e;
  color: #fff;
  border: none;
  font-weight: 700;
}
.btn-login:hover {
  background: #e11d48;
}
.btn-register {
  border: 2px solid #f43f5e;
  color: #f43f5e;
  font-weight: 700;
  background: transparent;
}
.btn-register:hover {
  background: #fff1f2;
}

/* ========== MAIN ========== */
.front-main {
  flex: 1;
  margin-top: 68px;
  min-height: calc(100vh - 68px - 140px);
}

/* ========== FOOTER ========== */
.front-footer {
  position: relative;
  background: #111827;
  color: #9ca3af;
  padding: 40px 24px 28px;
}
.footer-wave {
  position: absolute;
  top: -20px;
  left: 0;
  right: 0;
  height: 20px;
  background: #111827;
  border-radius: 50% 50% 0 0 / 100% 100% 0 0;
}
.footer-inner {
  max-width: 1300px;
  margin: 0 auto;
  text-align: center;
}
.footer-links {
  margin-bottom: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
}
.footer-links a {
  color: #d1d5db;
  text-decoration: none;
  font-size: 13px;
  transition: color 0.2s;
}
.footer-links a:hover {
  color: #fde047;
}
.dot {
  color: #4b5563;
}
.footer-copyright {
  font-size: 12px;
  color: #6b7280;
  margin: 0;
}
</style>
