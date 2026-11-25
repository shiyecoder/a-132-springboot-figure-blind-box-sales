<template>
  <div class="profile-page">
    <div class="page-head">
      <h2 class="page-title">👤 个人中心</h2>
    </div>

    <div class="profile-card">
      <!-- 顶部装饰 + 余额 -->
      <div class="card-banner">
        <div class="banner-blob b1"></div>
        <div class="banner-blob b2"></div>
        <div class="banner-avatar">
          <el-avatar :size="80" :src="userStore.user.avatar || ''" class="avatar-ring">
            <span class="avatar-placeholder">{{ (userStore.user.nickname || '用户').charAt(0) }}</span>
          </el-avatar>
          <div class="banner-name">{{ userStore.user.nickname || '用户' }}</div>
        </div>
        <!-- 余额卡片 -->
        <div class="balance-card">
          <div class="bc-label">💰 账户余额</div>
          <div class="bc-amount">¥{{ balanceInfo.balance ?? '0.00' }}</div>
          <button class="bc-btn" @click="openRechargeDialog">充值</button>
        </div>
      </div>

      <!-- 标签页 -->
      <div class="tab-row">
        <button class="tab-btn" :class="{ active: activeTab === 'info' }" @click="activeTab = 'info'">✏️ 基本信息</button>
        <button class="tab-btn" :class="{ active: activeTab === 'password' }" @click="activeTab = 'password'">🔑 修改密码</button>
        <button class="tab-btn" :class="{ active: activeTab === 'payPassword' }" @click="activeTab = 'payPassword'">🔐 支付密码</button>
        <button class="tab-btn" :class="{ active: activeTab === 'avatar' }" @click="activeTab = 'avatar'">🖼️ 头像设置</button>
      </div>

      <!-- 基本信息 -->
      <div v-if="activeTab === 'info'" class="tab-content">
        <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="80px" class="profile-form">
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="infoForm.phone" placeholder="请输入手机号" maxlength="11" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item>
            <button type="button" class="btn-save" @click="handleSaveInfo">💾 保存</button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 修改密码 -->
      <div v-if="activeTab === 'password'" class="tab-content">
        <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" class="profile-form">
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
            <button type="button" class="btn-save" @click="handleSavePassword">🔑 修改密码</button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 支付密码 -->
      <div v-if="activeTab === 'payPassword'" class="tab-content">
        <div class="pay-pwd-section">
          <div class="pp-status">
            <span v-if="balanceInfo.hasPayPassword" class="pp-set">✅ 已设置支付密码</span>
            <span v-else class="pp-unset">⚠️ 尚未设置支付密码</span>
          </div>
          <p class="pp-desc">支付密码为6位数字，用于订单支付时验证身份</p>
          <el-form label-width="120px" class="profile-form">
            <el-form-item label="新支付密码">
              <div class="pay-pwd-inputs">
                <input v-for="(_, idx) in 6" :key="idx"
                  :ref="el => { if(el) payPwdRefs[idx] = el }"
                  v-model="newPayPassword[idx]"
                  type="password"
                  maxlength="1"
                  class="pwd-box"
                  @input="onPayPwdInput(idx)"
                  @keydown.backspace="onPayPwdBackspace(idx, $event)"
                />
              </div>
            </el-form-item>
            <el-form-item>
              <button type="button" class="btn-save" @click="handleSetPayPassword">
                {{ balanceInfo.hasPayPassword ? '🔐 修改支付密码' : '🔐 设置支付密码' }}
              </button>
            </el-form-item>
          </el-form>
        </div>
      </div>

      <!-- 头像设置 -->
      <div v-if="activeTab === 'avatar'" class="tab-content avatar-tab">
        <el-avatar :size="120" :src="userStore.user.avatar || ''" class="avatar-preview-lg">
          <span class="avatar-placeholder-lg">{{ (userStore.user.nickname || '用户').charAt(0) }}</span>
        </el-avatar>
        <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleAvatarSuccess"
          accept="image/*" style="margin-top: 20px">
          <button type="button" class="btn-upload">📷 上传头像</button>
        </el-upload>
        <p class="avatar-tip">支持 jpg、png 格式，建议尺寸 200×200</p>
      </div>
    </div>

    <!-- 充值弹窗 -->
    <el-dialog v-model="showRechargeDialog" title="💰 账户充值" width="420px" center destroy-on-close>
      <div class="recharge-dialog">
        <div class="recharge-current">当前余额：<span>¥{{ balanceInfo.balance ?? '0.00' }}</span></div>
        <div v-if="!balanceInfo.hasPayPassword" class="recharge-warn">
          ⚠️ 您尚未设置支付密码，请先到「支付密码」标签页设置后再充值
        </div>
        <template v-else>
          <div class="recharge-presets">
            <button v-for="amt in [50, 100, 200, 500, 1000]" :key="amt" class="preset-btn"
              :class="{ active: rechargeAmount === amt }" @click="rechargeAmount = amt">
              ¥{{ amt }}
            </button>
          </div>
          <div class="recharge-custom">
            <el-input v-model.number="rechargeAmount" placeholder="自定义金额" type="number" size="large">
              <template #prepend>¥</template>
            </el-input>
          </div>
          <div class="recharge-pw-section">
            <div class="recharge-pw-label">请输入支付密码</div>
            <div class="recharge-pw-inputs">
              <input v-for="idx in 6" :key="idx"
                :ref="el => { if (el) rechargePwRefs[idx - 1] = el }"
                type="password" maxlength="1"
                class="pwd-box"
                v-model="rechargePwArr[idx - 1]"
                @input="onRechargePwInput(idx - 1)"
                @keydown.backspace="onRechargePwBackspace(idx - 1, $event)" />
            </div>
          </div>
        </template>
      </div>
      <template #footer>
        <el-button round @click="showRechargeDialog = false">取消</el-button>
        <button class="btn-recharge-confirm"
          :disabled="!balanceInfo.hasPayPassword || !rechargeAmount || rechargeAmount <= 0 || rechargePwArr.join('').length < 6 || rechargeLoading"
          @click="handleRecharge">
          {{ rechargeLoading ? '充值中...' : '确认充值 ¥' + (rechargeAmount || 0) }}
        </button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { updateUser, updatePassword, getUserById, rechargeBalance, setPayPassword, getBalance } from '@/api/user'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('info')
const balanceInfo = ref({ balance: '0.00', hasPayPassword: false })

const infoFormRef = ref(null)
const infoForm = ref({ nickname: '', phone: '', email: '' })
const infoRules = { nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }] }

const pwdFormRef = ref(null)
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.value.newPassword) callback(new Error('两次输入的密码不一致'))
  else callback()
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请再次输入新密码', trigger: 'blur' }, { validator: validateConfirm, trigger: 'blur' }]
}

const newPayPassword = ref(['', '', '', '', '', ''])
const payPwdRefs = ref([])

const showRechargeDialog = ref(false)
const rechargeAmount = ref(100)
const rechargeLoading = ref(false)
const rechargePwArr = ref(['', '', '', '', '', ''])
const rechargePwRefs = ref([])

function openRechargeDialog() {
  rechargePwArr.value = ['', '', '', '', '', '']
  rechargeAmount.value = 100
  showRechargeDialog.value = true
}

function onRechargePwInput(idx) {
  if (rechargePwArr.value[idx] && idx < 5) nextTick(() => rechargePwRefs.value[idx + 1]?.focus())
}
function onRechargePwBackspace(idx, e) {
  if (!rechargePwArr.value[idx] && idx > 0) { e.preventDefault(); rechargePwArr.value[idx - 1] = ''; nextTick(() => rechargePwRefs.value[idx - 1]?.focus()) }
}

function onPayPwdInput(idx) {
  if (newPayPassword.value[idx] && idx < 5) nextTick(() => { payPwdRefs.value[idx + 1]?.focus() })
}
function onPayPwdBackspace(idx, e) {
  if (!newPayPassword.value[idx] && idx > 0) { e.preventDefault(); newPayPassword.value[idx-1] = ''; nextTick(() => { payPwdRefs.value[idx-1]?.focus() }) }
}

async function loadBalanceInfo() {
  if (!userStore.user?.id) return
  try {
    const res = await getBalance(userStore.user.id)
    if (res?.code === 200 && res.data) {
      balanceInfo.value = res.data
      userStore.updateBalance(res.data.balance)
    }
  } catch (e) { console.error(e) }
}

async function loadUserInfo() {
  if (!userStore.user?.id) { ElMessage.warning('请先登录'); router.push('/login'); return }
  try {
    const res = await getUserById(userStore.user.id)
    if (res?.code === 200) {
      const d = res.data || {}
      infoForm.value.nickname = d.nickname || ''
      infoForm.value.phone = d.phone || ''
      infoForm.value.email = d.email || ''
    }
  } catch (e) { console.error('加载用户信息失败', e) }
}

async function handleSaveInfo() {
  if (!infoFormRef.value) return
  await infoFormRef.value.validate()
  try {
    const res = await updateUser({ id: userStore.user.id, nickname: infoForm.value.nickname, phone: infoForm.value.phone, email: infoForm.value.email })
    if (res?.code === 200) { ElMessage.success('保存成功'); userStore.updateUser({ nickname: infoForm.value.nickname, phone: infoForm.value.phone, email: infoForm.value.email }) }
    else ElMessage.error(res?.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
}

async function handleSavePassword() {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate()
  try {
    const res = await updatePassword({ id: userStore.user.id, oldPassword: pwdForm.value.oldPassword, newPassword: pwdForm.value.newPassword })
    if (res?.code === 200) { ElMessage.success('密码修改成功'); pwdForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' } }
    else ElMessage.error(res?.message || '密码修改失败')
  } catch (e) { ElMessage.error('密码修改失败') }
}

async function handleSetPayPassword() {
  const pwd = newPayPassword.value.join('')
  if (pwd.length < 6) { ElMessage.warning('请输入完整的6位支付密码'); return }
  try {
    const res = await setPayPassword({ id: String(userStore.user.id), payPassword: pwd })
    if (res?.code === 200) { ElMessage.success('支付密码设置成功'); newPayPassword.value = ['', '', '', '', '', '']; loadBalanceInfo() }
    else ElMessage.error(res?.message || '设置失败')
  } catch (e) { ElMessage.error('设置失败') }
}

async function handleRecharge() {
  if (!rechargeAmount.value || rechargeAmount.value <= 0) { ElMessage.warning('请输入充值金额'); return }
  const pw = rechargePwArr.value.join('')
  if (pw.length < 6) { ElMessage.warning('请输入完整的6位支付密码'); return }
  rechargeLoading.value = true
  try {
    const res = await rechargeBalance({ id: String(userStore.user.id), amount: String(rechargeAmount.value), payPassword: pw })
    if (res?.code === 200) {
      ElMessage.success('充值成功！')
      showRechargeDialog.value = false
      await loadBalanceInfo()
      userStore.updateBalance(balanceInfo.value.balance)
    } else ElMessage.error(res?.message || '充值失败')
  } catch (e) { ElMessage.error('充值失败') }
  finally { rechargeLoading.value = false }
}

async function handleAvatarSuccess(res) {
  if (res?.code === 200) {
    try {
      const updateRes = await updateUser({ id: userStore.user.id, avatar: res.data })
      if (updateRes?.code === 200) { userStore.updateAvatar(res.data); ElMessage.success('头像更新成功') }
      else ElMessage.error('头像保存失败')
    } catch (e) { ElMessage.error('头像保存失败') }
  }
}

onMounted(() => { loadUserInfo(); loadBalanceInfo() })
</script>

<style scoped>
.profile-page { max-width: 700px; margin: 0 auto; padding: 0 16px 32px; }
.page-head { padding: 32px 0 20px; }
.page-title { font-size: 26px; font-weight: 900; color: #111827; margin: 0; }
.profile-card { background: #fff; border-radius: 20px; overflow: hidden; box-shadow: 0 4px 24px rgba(0,0,0,0.05); }

.card-banner {
  position: relative; min-height: 160px; padding: 24px;
  background: linear-gradient(135deg, #fef2f2 0%, #dbeafe 50%, #ecfdf5 100%);
  display: flex; align-items: center; justify-content: space-between; overflow: hidden;
}
.banner-blob { position: absolute; border-radius: 50%; filter: blur(40px); opacity: 0.5; }
.b1 { width: 200px; height: 200px; background: #fda4af; top: -60px; left: -40px; }
.b2 { width: 160px; height: 160px; background: #93c5fd; bottom: -40px; right: -20px; }
.banner-avatar { position: relative; z-index: 2; text-align: center; }
.avatar-ring {
  border: 4px solid #fff; box-shadow: 0 4px 16px rgba(0,0,0,0.1);
  background: #fda4af; color: #fff; font-size: 28px; font-weight: 800;
}
.banner-name { margin-top: 8px; font-size: 16px; font-weight: 800; color: #111827; }

/* 余额卡片 */
.balance-card {
  position: relative; z-index: 2; background: rgba(255,255,255,0.85); backdrop-filter: blur(10px);
  border-radius: 16px; padding: 18px 24px; text-align: center; min-width: 200px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.bc-label { font-size: 13px; color: #6b7280; font-weight: 600; margin-bottom: 4px; }
.bc-amount { font-size: 28px; font-weight: 900; color: #f43f5e; margin-bottom: 10px; }
.bc-btn {
  height: 32px; padding: 0 20px; border: none; border-radius: 50px;
  background: linear-gradient(135deg, #f43f5e, #e11d48); color: #fff;
  font-size: 13px; font-weight: 800; cursor: pointer; transition: all 0.2s;
  box-shadow: 0 2px 8px rgba(244,63,94,0.3);
}
.bc-btn:hover { transform: translateY(-1px); box-shadow: 0 4px 12px rgba(244,63,94,0.4); }

.tab-row { display: flex; gap: 0; border-bottom: 2px solid #f3f4f6; }
.tab-btn {
  flex: 1; height: 48px; border: none; background: transparent;
  font-size: 13px; font-weight: 700; color: #6b7280; cursor: pointer;
  transition: all 0.2s; border-bottom: 3px solid transparent;
}
.tab-btn:hover { color: #f43f5e; }
.tab-btn.active { color: #f43f5e; border-bottom-color: #f43f5e; }

.tab-content { padding: 28px 32px; }
.profile-form { max-width: 420px; }

.btn-save, .btn-upload {
  height: 42px; padding: 0 28px; border: none; border-radius: 50px;
  background: linear-gradient(135deg, #f43f5e, #e11d48); color: #fff;
  font-size: 14px; font-weight: 800; cursor: pointer; transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(244,63,94,0.3);
}
.btn-save:hover, .btn-upload:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(244,63,94,0.4); }

/* 支付密码 */
.pay-pwd-section { max-width: 420px; }
.pp-status { margin-bottom: 8px; }
.pp-set { color: #10b981; font-weight: 700; }
.pp-unset { color: #f43f5e; font-weight: 700; }
.pp-desc { font-size: 13px; color: #9ca3af; margin-bottom: 20px; }
.pay-pwd-inputs { display: flex; gap: 8px; }
.pwd-box {
  width: 44px; height: 50px; border: 2px solid #e5e7eb; border-radius: 10px;
  text-align: center; font-size: 24px; font-weight: 800; outline: none; transition: border-color 0.2s;
}
.pwd-box:focus { border-color: #f43f5e; }

/* 头像 */
.avatar-tab { display: flex; flex-direction: column; align-items: center; padding: 40px 32px; }
.avatar-preview-lg {
  background: linear-gradient(135deg, #fda4af, #93c5fd); color: #fff;
  font-size: 36px; font-weight: 800; border: 4px solid #fff; box-shadow: 0 6px 20px rgba(0,0,0,0.1);
}
.avatar-placeholder, .avatar-placeholder-lg { font-weight: 800; }
.avatar-tip { font-size: 13px; color: #9ca3af; margin-top: 12px; }

/* 充值弹窗 */
.recharge-dialog { padding: 8px 0; }
.recharge-current { font-size: 14px; color: #6b7280; margin-bottom: 16px; text-align: center; }
.recharge-current span { font-weight: 800; color: #f43f5e; font-size: 18px; }
.recharge-presets { display: flex; gap: 10px; flex-wrap: wrap; justify-content: center; margin-bottom: 16px; }
.preset-btn {
  height: 40px; min-width: 72px; padding: 0 16px; border: 2px solid #e5e7eb; border-radius: 50px;
  background: #fff; color: #374151; font-size: 14px; font-weight: 700;
  cursor: pointer; transition: all 0.2s;
}
.preset-btn:hover { border-color: #f43f5e; color: #f43f5e; }
.preset-btn.active { border-color: #f43f5e; background: #fff1f2; color: #f43f5e; }
.recharge-custom { max-width: 240px; margin: 0 auto; }
.btn-recharge-confirm {
  height: 40px; padding: 0 28px; border: none; border-radius: 50px;
  background: linear-gradient(135deg, #f43f5e, #e11d48); color: #fff;
  font-size: 14px; font-weight: 800; cursor: pointer; transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(244,63,94,0.3); margin-left: 12px;
}
.btn-recharge-confirm:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 6px 16px rgba(244,63,94,0.4); }
.btn-recharge-confirm:disabled { opacity: 0.5; cursor: not-allowed; }
.recharge-warn {
  background: #fef3c7; color: #92400e; padding: 14px 16px; border-radius: 10px;
  font-size: 14px; text-align: center; margin-top: 8px;
}
.recharge-pw-section { margin-top: 20px; text-align: center; }
.recharge-pw-label { font-size: 14px; color: #374151; font-weight: 600; margin-bottom: 12px; }
.recharge-pw-inputs { display: flex; gap: 8px; justify-content: center; }
</style>
