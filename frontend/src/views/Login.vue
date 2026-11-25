<template>
  <div class="login-page">
    <div class="login-left">
      <div class="left-bg" :style="{ backgroundImage: 'url(/login-bg.png)' }"></div>
      <div class="left-overlay"></div>
      <div class="left-content">
        <div class="logo-area">
          <span class="logo-icon">🎁</span>
          <span class="logo-text">手办盲盒商城</span>
        </div>
        <h2 class="slogan">拆开未知，遇见惊喜</h2>
        <p class="slogan-sub">每一个盲盒都是一次心动的邂逅</p>
      </div>
    </div>

    <div class="login-right">
      <div class="form-wrap">
        <h3 class="form-title">欢迎回来</h3>
        <p class="form-desc">登录你的账号，继续探索盲盒世界</p>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @submit.prevent
        >
          <div class="field-group">
            <label class="field-label">用户名</label>
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                clearable
              />
            </el-form-item>
          </div>
          <div class="field-group">
            <label class="field-label">密码</label>
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                show-password
                @keyup.enter="handleLogin"
              />
            </el-form-item>
          </div>

          <el-button
            type="primary"
            class="submit-btn"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form>

        <p class="switch-tip">
          还没有账号？<router-link to="/register">去注册</router-link>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/user'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = () => {
  loginFormRef.value?.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login(loginForm)
      const userData = res.data
      userStore.setUser(userData)
      ElMessage.success('登录成功')
      if (userData.roleId === 1) {
        router.push('/admin/home')
      } else {
        router.push('/')
      }
    } catch (err) {
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
}

/* -------- 左侧品牌区 -------- */
.login-left {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.left-bg {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
}

.left-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
}

.left-content {
  position: relative;
  z-index: 1;
  color: #fff;
  text-align: center;
  padding: 40px;
}

.logo-area {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 36px;
}

.logo-icon {
  font-size: 36px;
}

.logo-text {
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 2px;
}

.slogan {
  font-size: 30px;
  font-weight: 700;
  margin: 0 0 12px;
  letter-spacing: 3px;
}

.slogan-sub {
  font-size: 15px;
  opacity: 0.8;
  margin: 0;
  letter-spacing: 1px;
}

/* -------- 右侧表单区 -------- */
.login-right {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
}

.form-wrap {
  width: 340px;
}

.form-title {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 8px;
}

.form-desc {
  font-size: 14px;
  color: #999;
  margin: 0 0 36px;
}

.field-group {
  margin-bottom: 4px;
}

.field-label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 6px;
  padding: 6px 12px;
  box-shadow: 0 0 0 1px #dcdfe6;
  transition: box-shadow 0.2s;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #b0b0b0;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #2563eb;
}

.submit-btn {
  width: 100%;
  height: 42px;
  border-radius: 6px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 4px;
  background: #2563eb;
  border: none;
  margin-top: 8px;
}

.submit-btn:hover,
.submit-btn:focus {
  background: #1d4ed8;
}

.switch-tip {
  text-align: center;
  font-size: 13px;
  color: #999;
  margin-top: 28px;
}

.switch-tip a {
  color: #2563eb;
  text-decoration: none;
  font-weight: 500;
}

.switch-tip a:hover {
  text-decoration: underline;
}

/* -------- 响应式 -------- */
@media (max-width: 860px) {
  .login-left { display: none; }
  .login-right { width: 100%; }
}
</style>
