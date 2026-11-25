<template>
  <!-- 个人信息页面 -->
  <div class="profile-page">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 基本信息 -->
      <el-tab-pane label="基本信息" name="info">
        <el-form :model="infoForm" :rules="infoRules" ref="infoFormRef" label-width="80px" style="max-width: 480px">
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSaveInfo">保存</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <!-- 修改密码 -->
      <el-tab-pane label="修改密码" name="password">
        <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="100px" style="max-width: 480px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码（至少6位）" />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSavePassword">修改密码</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <!-- 头像设置 -->
      <el-tab-pane label="头像设置" name="avatar">
        <div class="avatar-section">
          <el-avatar :size="120" :src="userStore.user.avatar || ''" class="avatar-preview">
            <el-icon :size="40"><UserFilled /></el-icon>
          </el-avatar>
          <el-upload
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            accept="image/*"
            style="margin-top: 16px"
          >
            <el-button type="primary">上传头像</el-button>
          </el-upload>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { updateUser, updatePassword, getUserById } from '@/api/user'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

// 当前激活的标签页
const activeTab = ref('info')

// 基本信息表单
const infoFormRef = ref(null)
const infoForm = ref({ nickname: '', phone: '', email: '' })
const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

// 密码表单
const pwdFormRef = ref(null)
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

/** 确认密码校验 */
const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

/** 加载用户信息 */
async function loadUserInfo() {
  try {
    const userId = userStore.user.id
    if (!userId) return
    const res = await getUserById(userId)
    if (res && res.code === 200) {
      const data = res.data || {}
      infoForm.value.nickname = data.nickname || ''
      infoForm.value.phone = data.phone || ''
      infoForm.value.email = data.email || ''
    }
  } catch (e) {
    console.error('加载用户信息失败', e)
  }
}

/** 保存基本信息 */
async function handleSaveInfo() {
  if (!infoFormRef.value) return
  await infoFormRef.value.validate()
  try {
    const res = await updateUser({
      id: userStore.user.id,
      nickname: infoForm.value.nickname,
      phone: infoForm.value.phone,
      email: infoForm.value.email
    })
    if (res && res.code === 200) {
      ElMessage.success('保存成功')
      userStore.updateUser({
        nickname: infoForm.value.nickname,
        phone: infoForm.value.phone,
        email: infoForm.value.email
      })
    } else {
      ElMessage.error(res?.message || '保存失败')
    }
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

/** 修改密码 */
async function handleSavePassword() {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate()
  try {
    const res = await updatePassword({
      id: userStore.user.id,
      oldPassword: pwdForm.value.oldPassword,
      newPassword: pwdForm.value.newPassword
    })
    if (res && res.code === 200) {
      ElMessage.success('密码修改成功')
      pwdForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
    } else {
      ElMessage.error(res?.message || '密码修改失败')
    }
  } catch (e) {
    ElMessage.error('密码修改失败')
  }
}

/** 头像上传成功回调 */
async function handleAvatarSuccess(res) {
  if (res && res.code === 200) {
    const avatarUrl = res.data
    try {
      const updateRes = await updateUser({
        id: userStore.user.id,
        avatar: avatarUrl
      })
      if (updateRes && updateRes.code === 200) {
        userStore.updateAvatar(avatarUrl)
        ElMessage.success('头像更新成功')
      } else {
        ElMessage.error('头像保存失败')
      }
    } catch (e) {
      ElMessage.error('头像保存失败')
    }
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-page {
  max-width: 700px;
}
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 0;
}
.avatar-preview {
  background-color: #dbeafe;
  color: #2563eb;
}
</style>
