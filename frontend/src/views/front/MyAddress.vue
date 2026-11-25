<template>
  <div class="address-page">
    <div class="page-head">
      <h2 class="page-title">📍 收货地址管理</h2>
      <button class="btn-add" @click="handleAdd">+ 新增地址</button>
    </div>

    <div v-loading="loading" class="address-list">
      <div v-for="addr in addressList" :key="addr.id" class="address-card"
        :class="{ 'is-default': addr.isDefault }">
        <div class="card-left">
          <div class="addr-top">
            <span class="receiver">{{ addr.receiver }}</span>
            <span class="phone">{{ addr.phone }}</span>
            <span v-if="addr.isDefault" class="default-badge">默认</span>
          </div>
          <div class="addr-detail">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}</div>
        </div>
        <div class="card-actions">
          <button class="act-btn act-edit" @click="handleEdit(addr)">编辑</button>
          <button v-if="!addr.isDefault" class="act-btn act-default" @click="handleSetDefault(addr)">设为默认</button>
          <button class="act-btn act-delete" @click="handleDelete(addr)">删除</button>
        </div>
      </div>

      <el-empty v-if="!loading && addressList.length === 0" description="暂无收货地址" />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑地址' : '新增地址'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="收货人" prop="receiver">
          <el-input v-model="form.receiver" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="省份" prop="province">
          <el-input v-model="form.province" placeholder="请输入省份" />
        </el-form-item>
        <el-form-item label="城市" prop="city">
          <el-input v-model="form.city" placeholder="请输入城市" />
        </el-form-item>
        <el-form-item label="区/县" prop="district">
          <el-input v-model="form.district" placeholder="请输入区/县" />
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input v-model="form.detail" type="textarea" :rows="2" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-checkbox v-model="form.isDefault" :true-value="1" :false-value="0">设为默认地址</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button round @click="dialogVisible = false">取消</el-button>
        <button class="btn-dialog-submit" :disabled="submitLoading" @click="handleSubmit">
          {{ submitLoading ? '提交中...' : '✅ 确定' }}
        </button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAddressList, addAddress, updateAddress, deleteAddress } from '@/api/address'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const addressList = ref([])
const loading = ref(false)

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

const form = ref({
  receiver: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: 0
})

const rules = reactive({
  receiver: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  district: [{ required: true, message: '请输入区/县', trigger: 'blur' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
})

function checkLogin() {
  if (!userStore.user || !userStore.user.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return false
  }
  return true
}

async function loadAddresses() {
  if (!checkLogin()) return
  loading.value = true
  try {
    const res = await getAddressList(userStore.user.id)
    if (res && res.code === 200 && res.data) {
      addressList.value = res.data || []
    }
  } catch (e) {
    console.error('加载地址失败', e)
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  form.value = { receiver: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 }
  dialogVisible.value = true
}

function handleEdit(addr) {
  isEdit.value = true
  form.value = { ...addr }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const data = { ...form.value, userId: userStore.user.id }
    if (isEdit.value) {
      const res = await updateAddress(data)
      if (res && res.code === 200) {
        ElMessage.success('修改成功')
      } else {
        ElMessage.error(res?.message || '修改失败')
      }
    } else {
      const res = await addAddress(data)
      if (res && res.code === 200) {
        ElMessage.success('新增成功')
      } else {
        ElMessage.error(res?.message || '新增失败')
      }
    }
    dialogVisible.value = false
    loadAddresses()
  } catch (e) {
    ElMessage.error(isEdit.value ? '修改失败' : '新增失败')
  } finally {
    submitLoading.value = false
  }
}

async function handleSetDefault(addr) {
  try {
    const res = await updateAddress({ ...addr, isDefault: 1, userId: userStore.user.id })
    if (res && res.code === 200) {
      ElMessage.success('已设为默认地址')
      loadAddresses()
    } else {
      ElMessage.error(res?.message || '设置失败')
    }
  } catch (e) {
    ElMessage.error('设置失败')
  }
}

function handleDelete(addr) {
  ElMessageBox.confirm('确定要删除该地址吗？', '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteAddress(addr.id)
      ElMessage.success('已删除')
      loadAddresses()
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadAddresses()
})
</script>

<style scoped>
.address-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 16px 32px;
}

.page-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32px 0 24px;
}
.page-title {
  font-size: 26px;
  font-weight: 900;
  color: #111827;
  margin: 0;
}
.btn-add {
  height: 40px;
  padding: 0 24px;
  border: none;
  border-radius: 50px;
  background: linear-gradient(135deg, #2563eb, #1d4ed8);
  color: #fff;
  font-size: 14px;
  font-weight: 800;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
}
.btn-add:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(37, 99, 235, 0.4);
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 200px;
}

.address-card {
  background: #fff;
  border-radius: 16px;
  border: 2px solid #f3f4f6;
  padding: 20px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: all 0.25s;
}
.address-card:hover {
  border-color: #e5e7eb;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.05);
}
.address-card.is-default {
  border-color: #2563eb;
  background: linear-gradient(135deg, #eff6ff, #fff);
}

.card-left { flex: 1; }
.addr-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}
.receiver {
  font-size: 16px;
  font-weight: 800;
  color: #111827;
}
.phone {
  font-size: 14px;
  color: #6b7280;
}
.default-badge {
  font-size: 11px;
  font-weight: 800;
  color: #2563eb;
  background: #dbeafe;
  padding: 2px 10px;
  border-radius: 50px;
}
.addr-detail {
  font-size: 14px;
  color: #6b7280;
  line-height: 1.5;
}

.card-actions {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
  margin-left: 16px;
}
.act-btn {
  height: 32px;
  padding: 0 14px;
  border: none;
  border-radius: 50px;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}
.act-edit {
  background: #dbeafe;
  color: #2563eb;
}
.act-edit:hover { background: #bfdbfe; }
.act-default {
  background: #d1fae5;
  color: #047857;
}
.act-default:hover { background: #a7f3d0; }
.act-delete {
  background: #fef2f2;
  color: #dc2626;
}
.act-delete:hover { background: #fecaca; }

.btn-dialog-submit {
  height: 38px;
  padding: 0 28px;
  border: none;
  border-radius: 50px;
  background: linear-gradient(135deg, #f43f5e, #e11d48);
  color: #fff;
  font-size: 14px;
  font-weight: 800;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(244, 63, 94, 0.3);
  margin-left: 12px;
}
.btn-dialog-submit:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(244, 63, 94, 0.4);
}
.btn-dialog-submit:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
