<template>
  <div class="register-page">
    <div class="register-left">
      <div class="left-bg" :style="{ backgroundImage: 'url(/login-bg.png)' }"></div>
      <div class="left-overlay"></div>
      <div class="left-content">
        <div class="logo-area">
          <span class="logo-icon">🎁</span>
          <span class="logo-text">手办盲盒商城</span>
        </div>
        <h2 class="slogan">开启你的盲盒之旅</h2>
        <p class="slogan-sub">注册成为会员，解锁更多隐藏款</p>
      </div>
    </div>

    <div class="register-right">
      <div class="form-wrap">
        <h3 class="form-title">创建账号</h3>
        <p class="form-desc">填写以下信息完成注册</p>

        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          class="register-form"
          @submit.prevent
        >
          <div class="field-row">
            <div class="field-group field-half">
              <label class="field-label">用户名</label>
              <el-form-item prop="username">
                <el-input v-model="registerForm.username" placeholder="登录用户名" clearable />
              </el-form-item>
            </div>
            <div class="field-group field-half">
              <label class="field-label">昵称</label>
              <el-form-item prop="nickname">
                <el-input v-model="registerForm.nickname" placeholder="你的昵称" clearable />
              </el-form-item>
            </div>
          </div>

          <div class="field-group">
            <label class="field-label">密码</label>
            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="至少6位密码"
                show-password
              />
            </el-form-item>
          </div>

          <div class="field-group">
            <label class="field-label">确认密码</label>
            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="再次输入密码"
                show-password
              />
            </el-form-item>
          </div>

          <div class="field-group">
            <label class="field-label">手机号 <span class="optional">（选填）</span></label>
            <el-form-item prop="phone">
              <el-input v-model="registerForm.phone" placeholder="11位手机号" clearable />
            </el-form-item>
          </div>

          <el-button
            type="primary"
            class="submit-btn"
            :loading="loading"
            @click="handleRegister"
          >
            {{ loading ? '注册中...' : '立即注册' }}
          </el-button>
        </el-form>

        <p class="switch-tip">
          已有账号？<router-link to="/login">返回登录</router-link>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/user'

const router = useRouter()
const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  phone: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validatePhone = (rule, value, callback) => {
  if (value && !/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ validator: validatePhone, trigger: 'blur' }]
}

const handleRegister = () => {
  registerFormRef.value?.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const { confirmPassword, ...submitData } = registerForm
      const res = await register(submitData)
      if (res.data?.code === 200 || res.code === 200) {
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } else {
        ElMessage.error(res.data?.msg || res.msg || '注册失败')
      }
    } catch (err) {
      ElMessage.error(err.response?.data?.msg || '注册失败，请检查网络')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
}

/* -------- 左侧品牌区 -------- */
.register-left {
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
.register-right {
  width: 520px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 40px 0;
  overflow-y: auto;
}

.form-wrap {
  width: 380px;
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
  margin: 0 0 32px;
}

.field-row {
  display: flex;
  gap: 16px;
}

.field-half {
  flex: 1;
  min-width: 0;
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

.optional {
  font-weight: 400;
  color: #bbb;
}

.register-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.register-form :deep(.el-input__wrapper) {
  border-radius: 6px;
  padding: 6px 12px;
  box-shadow: 0 0 0 1px #dcdfe6;
  transition: box-shadow 0.2s;
}

.register-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #b0b0b0;
}

.register-form :deep(.el-input__wrapper.is-focus) {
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
  margin-top: 4px;
}

.submit-btn:hover,
.submit-btn:focus {
  background: #1d4ed8;
}

.switch-tip {
  text-align: center;
  font-size: 13px;
  color: #999;
  margin-top: 24px;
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
  .register-left { display: none; }
  .register-right { width: 100%; }
}
</style>
