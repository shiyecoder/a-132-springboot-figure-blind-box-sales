<template>
  <div class="orders-page">
    <div class="page-head">
      <h2 class="page-title">📦 我的订单</h2>
    </div>

    <!-- 状态标签页 -->
    <div class="tab-bar">
      <button v-for="tab in tabs" :key="tab.value" class="tab-item"
        :class="{ active: activeStatus === tab.value }" @click="switchTab(tab.value)">
        <span class="tab-emoji">{{ tab.emoji }}</span>
        {{ tab.label }}
      </button>
    </div>

    <!-- 订单列表 -->
    <div v-loading="loading" class="order-list">
      <div v-for="order in orderList" :key="order.id" class="order-card">
        <div class="order-header">
          <div class="order-no">{{ order.orderNo }}</div>
          <div class="order-time">{{ formatTime(order.createTime) }}</div>
          <div class="status-chip" :class="'status-' + order.status">{{ statusText(order.status) }}</div>
        </div>

        <div class="order-items">
          <div v-for="(item, idx) in (order.details || [])" :key="idx" class="order-item">
            <div class="oi-img-frame">
              <el-image :src="item.productImage" style="width: 60px; height: 60px" fit="cover" />
            </div>
            <div class="item-info">
              <div class="item-name">{{ item.productName }}</div>
              <div class="item-price">¥{{ item.price }} × {{ item.quantity }}</div>
            </div>
          </div>
        </div>

        <!-- 物流信息 -->
        <div v-if="order.status >= 2 && order.expressCompany" class="logistics-bar">
          <div class="logistics-icon">🚚</div>
          <div class="logistics-info">
            <div class="logistics-company">{{ order.expressCompany }}</div>
            <div class="logistics-no">快递单号：{{ order.expressNo }}</div>
          </div>
          <div v-if="order.deliverTime" class="logistics-time">{{ formatTime(order.deliverTime) }}</div>
        </div>

        <!-- 支付信息 -->
        <div v-if="order.status >= 1 && order.payMethod" class="pay-info-bar">
          <span class="pay-method-label">支付方式：</span>
          <span class="pay-method-value">{{ payMethodText(order.payMethod) }}</span>
          <span v-if="order.payTime" class="pay-time">{{ formatTime(order.payTime) }}</span>
        </div>

        <div class="order-footer">
          <div class="order-amount">合计：<span class="amount-value">¥{{ order.totalAmount }}</span></div>
          <div class="order-actions">
            <template v-if="order.status === 0">
              <button class="btn-pay" @click="openPayDialog(order)">💳 去支付</button>
              <button class="btn-cancel" @click="handleCancel(order)">取消订单</button>
            </template>
            <template v-if="order.status === 1">
              <button class="btn-cancel" @click="handleCancel(order)">申请退款</button>
            </template>
            <template v-if="order.status === 2">
              <button class="btn-pay" @click="handleFinish(order)">✅ 确认收货</button>
            </template>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && orderList.length === 0" description="暂无订单" />
    </div>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
        :page-sizes="[5, 10, 20]" :total="total" layout="total, prev, pager, next"
        @size-change="loadOrders" @current-change="loadOrders" />
    </div>

    <!-- ===== 支付弹窗 ===== -->
    <el-dialog v-model="payDialogVisible" title="" width="500px" center destroy-on-close :show-close="false">
      <div class="pay-dialog">
        <div class="pay-dialog-header">
          <h3 class="pay-dialog-title">💳 订单支付</h3>
          <div class="pay-dialog-amount">¥{{ payingOrder?.totalAmount }}</div>
          <div class="pay-dialog-orderno">订单号：{{ payingOrder?.orderNo }}</div>
        </div>

        <!-- 支付方式选择 -->
        <div class="pay-methods">
          <div class="pay-method-item" :class="{ active: payMethod === 'balance' }" @click="payMethod = 'balance'">
            <div class="pm-icon">💰</div>
            <div class="pm-info">
              <div class="pm-name">余额支付</div>
              <div class="pm-desc">当前余额：¥{{ balance }}</div>
            </div>
            <div class="pm-check" v-if="payMethod === 'balance'">✓</div>
          </div>
          <div class="pay-method-item" :class="{ active: payMethod === 'wechat' }" @click="payMethod = 'wechat'">
            <div class="pm-icon" style="color: #07c160">💬</div>
            <div class="pm-info">
              <div class="pm-name">微信支付</div>
              <div class="pm-desc">推荐使用</div>
            </div>
            <div class="pm-check" v-if="payMethod === 'wechat'">✓</div>
          </div>
          <div class="pay-method-item" :class="{ active: payMethod === 'alipay' }" @click="payMethod = 'alipay'">
            <div class="pm-icon" style="color: #1677ff">🔵</div>
            <div class="pm-info">
              <div class="pm-name">支付宝支付</div>
              <div class="pm-desc">快捷支付</div>
            </div>
            <div class="pm-check" v-if="payMethod === 'alipay'">✓</div>
          </div>
        </div>

        <!-- 二维码显示（微信/支付宝） -->
        <div v-if="payMethod === 'wechat' || payMethod === 'alipay'" class="qrcode-area">
          <div class="qrcode-box">
            <div class="qrcode-placeholder">
              <div class="qr-grid">
                <div v-for="i in 81" :key="i" class="qr-cell" :class="{ dark: qrPattern[i-1] }"></div>
              </div>
            </div>
            <div class="qrcode-tip">
              {{ payMethod === 'wechat' ? '请使用微信扫一扫' : '请使用支付宝扫一扫' }}
            </div>
          </div>
          <div class="qrcode-note">扫码后将从您的账户余额中扣除对应金额</div>
        </div>

        <!-- 支付密码输入 -->
        <div class="pay-password-area">
          <div class="pay-pwd-label">请输入支付密码</div>
          <div class="pay-pwd-inputs">
            <input v-for="(_, idx) in 6" :key="idx"
              :ref="el => { if(el) pwdInputRefs[idx] = el }"
              v-model="payPasswordArr[idx]"
              type="password"
              maxlength="1"
              class="pwd-box"
              @input="onPwdInput(idx)"
              @keydown.backspace="onPwdBackspace(idx, $event)"
            />
          </div>
          <div v-if="!hasPayPassword" class="pay-pwd-tip">
            您尚未设置支付密码，请先到
            <el-button type="primary" link @click="payDialogVisible = false; $router.push('/my-profile')">个人中心</el-button>
            设置
          </div>
        </div>

        <div class="pay-dialog-actions">
          <el-button round size="large" @click="payDialogVisible = false">取消</el-button>
          <button class="btn-confirm-pay" :disabled="payLoading || payPasswordArr.join('').length < 6"
            @click="confirmPay">
            {{ payLoading ? '支付中...' : '确认支付 ¥' + (payingOrder?.totalAmount || '') }}
          </button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderPage, payOrder, finishOrder, cancelOrder } from '@/api/order'
import { getBalance } from '@/api/user'
import { useUserStore } from '@/store/user'
import { formatTime } from '@/utils/date'

const router = useRouter()
const userStore = useUserStore()

const tabs = [
  { value: '', label: '全部', emoji: '📋' },
  { value: '0', label: '待付款', emoji: '⏳' },
  { value: '1', label: '已付款', emoji: '💰' },
  { value: '2', label: '已发货', emoji: '🚚' },
  { value: '3', label: '已完成', emoji: '✅' },
  { value: '4', label: '已取消', emoji: '❌' },
]

const activeStatus = ref('')
const orderList = ref([])
const total = ref(0)
const loading = ref(false)

const queryParams = reactive({ pageNum: 1, pageSize: 10, userId: null, status: null })

const payDialogVisible = ref(false)
const payingOrder = ref(null)
const payMethod = ref('balance')
const payPasswordArr = ref(['', '', '', '', '', ''])
const pwdInputRefs = ref([])
const payLoading = ref(false)
const balance = ref('0.00')
const hasPayPassword = ref(false)

const qrPattern = ref([])

function generateQrPattern() {
  const arr = []
  for (let i = 0; i < 81; i++) {
    arr.push(Math.random() > 0.45)
  }
  arr[0] = arr[1] = arr[2] = arr[9] = arr[10] = arr[11] = arr[18] = arr[19] = arr[20] = true
  arr[6] = arr[7] = arr[8] = arr[15] = arr[16] = arr[17] = arr[24] = arr[25] = arr[26] = true
  arr[54] = arr[55] = arr[56] = arr[63] = arr[64] = arr[65] = arr[72] = arr[73] = arr[74] = true
  qrPattern.value = arr
}

function statusText(status) {
  const map = { 0: '待付款', 1: '已付款', 2: '已发货', 3: '已完成', 4: '已取消' }
  return map[status] || '未知'
}

function payMethodText(method) {
  const map = { balance: '余额支付', wechat: '微信支付', alipay: '支付宝支付' }
  return map[method] || method || '-'
}

function switchTab(val) {
  activeStatus.value = val
  queryParams.pageNum = 1
  loadOrders()
}

async function loadOrders() {
  if (!userStore.user?.id) { ElMessage.warning('请先登录'); router.push('/login'); return }
  loading.value = true
  queryParams.userId = userStore.user.id
  queryParams.status = activeStatus.value === '' ? null : parseInt(activeStatus.value)
  try {
    const res = await getOrderPage(queryParams)
    if (res?.code === 200 && res.data) {
      orderList.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) { console.error('加载订单失败', e) }
  finally { loading.value = false }
}

async function loadBalance() {
  if (!userStore.user?.id) return
  try {
    const res = await getBalance(userStore.user.id)
    if (res?.code === 200 && res.data) {
      balance.value = res.data.balance ?? '0.00'
      hasPayPassword.value = !!res.data.hasPayPassword
    }
  } catch (e) { console.error(e) }
}

async function openPayDialog(order) {
  payingOrder.value = order
  payMethod.value = 'balance'
  payPasswordArr.value = ['', '', '', '', '', '']
  generateQrPattern()
  await loadBalance()
  payDialogVisible.value = true
  nextTick(() => { if (pwdInputRefs.value[0]) pwdInputRefs.value[0].focus() })
}

function onPwdInput(idx) {
  if (payPasswordArr.value[idx] && idx < 5) {
    nextTick(() => { pwdInputRefs.value[idx + 1]?.focus() })
  }
}

function onPwdBackspace(idx, e) {
  if (!payPasswordArr.value[idx] && idx > 0) {
    e.preventDefault()
    payPasswordArr.value[idx - 1] = ''
    nextTick(() => { pwdInputRefs.value[idx - 1]?.focus() })
  }
}

async function confirmPay() {
  const pwd = payPasswordArr.value.join('')
  if (pwd.length < 6) { ElMessage.warning('请输入完整的支付密码'); return }
  payLoading.value = true
  try {
    const res = await payOrder(payingOrder.value.id, {
      userId: String(userStore.user.id),
      payPassword: pwd,
      payMethod: payMethod.value
    })
    if (res?.code === 200) {
      ElMessage.success('支付成功！')
      payDialogVisible.value = false
      loadOrders()
      loadBalance()
    } else {
      ElMessage.error(res?.message || '支付失败')
      payPasswordArr.value = ['', '', '', '', '', '']
      nextTick(() => { pwdInputRefs.value[0]?.focus() })
    }
  } catch (e) { ElMessage.error('支付失败') }
  finally { payLoading.value = false }
}

function handleCancel(order) {
  const msg = order.status === 1 ? '取消订单将退还至您的账户余额，确定取消吗？' : '确定要取消该订单吗？'
  ElMessageBox.confirm(msg, '提示', { type: 'warning' }).then(async () => {
    try {
      const res = await cancelOrder(order.id)
      if (res?.code === 200) {
        ElMessage.success(order.status === 1 ? '已退款至账户余额' : '订单已取消')
        loadOrders()
        loadBalance()
      } else { ElMessage.error(res?.message || '取消失败') }
    } catch (e) { ElMessage.error('取消失败') }
  }).catch(() => {})
}

function handleFinish(order) {
  ElMessageBox.confirm('确认已收到商品？', '提示', { type: 'info' }).then(async () => {
    try {
      const res = await finishOrder(order.id)
      if (res?.code === 200) { ElMessage.success('已确认收货'); loadOrders() }
      else { ElMessage.error(res?.message || '操作失败') }
    } catch (e) { ElMessage.error('操作失败') }
  }).catch(() => {})
}

onMounted(() => { loadOrders(); loadBalance() })
</script>

<style scoped>
.orders-page { max-width: 920px; margin: 0 auto; padding: 0 16px 32px; }
.page-head { padding: 32px 0 20px; }
.page-title { font-size: 26px; font-weight: 900; color: #111827; margin: 0; }

.tab-bar { display: flex; gap: 8px; margin-bottom: 24px; flex-wrap: wrap; }
.tab-item {
  height: 38px; padding: 0 18px; border: 2px solid #e5e7eb; border-radius: 50px;
  background: #fff; color: #6b7280; font-size: 13px; font-weight: 700;
  cursor: pointer; transition: all 0.2s; display: flex; align-items: center; gap: 4px;
}
.tab-item:hover { border-color: #f43f5e; color: #f43f5e; }
.tab-item.active { background: #f43f5e; border-color: #f43f5e; color: #fff; }
.tab-emoji { font-size: 14px; }

.order-list { display: flex; flex-direction: column; gap: 16px; min-height: 200px; }
.order-card {
  background: #fff; border-radius: 16px; border: 2px solid #f3f4f6;
  overflow: hidden; transition: all 0.25s;
}
.order-card:hover { border-color: #e5e7eb; box-shadow: 0 6px 24px rgba(0,0,0,0.06); }
.order-header {
  display: flex; align-items: center; gap: 14px; padding: 14px 20px;
  background: #fafafa; border-bottom: 1px solid #f3f4f6;
}
.order-no { font-size: 13px; color: #6b7280; flex: 1; font-family: monospace; }
.order-time { font-size: 12px; color: #9ca3af; }
.status-chip { font-size: 12px; font-weight: 800; padding: 4px 12px; border-radius: 50px; }
.status-0 { background: #fef3c7; color: #92400e; }
.status-1 { background: #dbeafe; color: #1e40af; }
.status-2 { background: #d1fae5; color: #065f46; }
.status-3 { background: #ecfdf5; color: #047857; }
.status-4 { background: #f3f4f6; color: #6b7280; }

.order-items { padding: 16px 20px; display: flex; flex-direction: column; gap: 12px; }
.order-item { display: flex; gap: 12px; align-items: center; }
.oi-img-frame { border-radius: 10px; overflow: hidden; flex-shrink: 0; }
.item-info { flex: 1; }
.item-name { font-size: 14px; color: #111827; font-weight: 600; margin-bottom: 4px; }
.item-price { font-size: 13px; color: #6b7280; }

/* 物流信息条 */
.logistics-bar {
  display: flex; align-items: center; gap: 12px; margin: 0 20px;
  padding: 12px 16px; background: #ecfdf5; border-radius: 12px; border: 1px solid #d1fae5;
}
.logistics-icon { font-size: 24px; }
.logistics-info { flex: 1; }
.logistics-company { font-size: 14px; font-weight: 700; color: #065f46; }
.logistics-no { font-size: 12px; color: #6b7280; margin-top: 2px; font-family: monospace; }
.logistics-time { font-size: 12px; color: #9ca3af; }

/* 支付方式信息 */
.pay-info-bar {
  display: flex; align-items: center; gap: 8px; margin: 8px 20px 0;
  padding: 8px 16px; background: #eff6ff; border-radius: 8px; font-size: 13px;
}
.pay-method-label { color: #6b7280; }
.pay-method-value { color: #1e40af; font-weight: 700; }
.pay-time { color: #9ca3af; margin-left: auto; font-size: 12px; }

.order-footer {
  display: flex; justify-content: space-between; align-items: center;
  padding: 14px 20px; border-top: 1px solid #f3f4f6; margin-top: 12px;
}
.order-amount { font-size: 14px; color: #6b7280; }
.amount-value { font-size: 20px; font-weight: 900; color: #f43f5e; }
.order-actions { display: flex; gap: 8px; }
.btn-pay {
  height: 36px; padding: 0 20px; border: none; border-radius: 50px;
  background: linear-gradient(135deg, #f43f5e, #e11d48); color: #fff;
  font-size: 13px; font-weight: 800; cursor: pointer; transition: all 0.2s;
  box-shadow: 0 2px 8px rgba(244,63,94,0.25);
}
.btn-pay:hover { transform: translateY(-2px); box-shadow: 0 4px 16px rgba(244,63,94,0.35); }
.btn-cancel {
  height: 36px; padding: 0 18px; border: 2px solid #e5e7eb; border-radius: 50px;
  background: #fff; color: #6b7280; font-size: 13px; font-weight: 700;
  cursor: pointer; transition: all 0.2s;
}
.btn-cancel:hover { border-color: #d1d5db; color: #374151; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 28px; }

/* ===== 支付弹窗 ===== */
.pay-dialog { padding: 0 8px; }
.pay-dialog-header { text-align: center; margin-bottom: 24px; }
.pay-dialog-title { font-size: 20px; font-weight: 900; color: #111827; margin: 0 0 12px; }
.pay-dialog-amount { font-size: 36px; font-weight: 900; color: #f43f5e; }
.pay-dialog-orderno { font-size: 12px; color: #9ca3af; margin-top: 4px; font-family: monospace; }

.pay-methods { display: flex; flex-direction: column; gap: 10px; margin-bottom: 20px; }
.pay-method-item {
  display: flex; align-items: center; gap: 14px; padding: 14px 18px;
  border: 2px solid #f3f4f6; border-radius: 14px; cursor: pointer; transition: all 0.2s;
}
.pay-method-item:hover { border-color: #e5e7eb; }
.pay-method-item.active { border-color: #f43f5e; background: #fff1f2; }
.pm-icon { font-size: 24px; width: 36px; text-align: center; }
.pm-info { flex: 1; }
.pm-name { font-size: 14px; font-weight: 700; color: #111827; }
.pm-desc { font-size: 12px; color: #9ca3af; }
.pm-check {
  width: 24px; height: 24px; border-radius: 50%; background: #f43f5e; color: #fff;
  display: flex; align-items: center; justify-content: center; font-size: 14px; font-weight: 800;
}

/* 二维码区域 */
.qrcode-area { text-align: center; margin-bottom: 20px; }
.qrcode-box {
  display: inline-block; background: #fff; padding: 16px; border-radius: 12px;
  border: 2px solid #f3f4f6;
}
.qrcode-placeholder { width: 160px; height: 160px; margin: 0 auto; }
.qr-grid {
  display: grid; grid-template-columns: repeat(9, 1fr); width: 160px; height: 160px; gap: 1px;
}
.qr-cell { background: #fff; border-radius: 1px; }
.qr-cell.dark { background: #111827; }
.qrcode-tip { font-size: 13px; color: #6b7280; margin-top: 10px; font-weight: 600; }
.qrcode-note { font-size: 12px; color: #9ca3af; margin-top: 8px; }

/* 支付密码 */
.pay-password-area { margin-bottom: 24px; }
.pay-pwd-label { font-size: 14px; font-weight: 700; color: #111827; margin-bottom: 12px; text-align: center; }
.pay-pwd-inputs { display: flex; justify-content: center; gap: 8px; }
.pwd-box {
  width: 44px; height: 50px; border: 2px solid #e5e7eb; border-radius: 10px;
  text-align: center; font-size: 24px; font-weight: 800; outline: none;
  transition: border-color 0.2s;
}
.pwd-box:focus { border-color: #f43f5e; }
.pay-pwd-tip { font-size: 12px; color: #f43f5e; margin-top: 8px; text-align: center; }

.pay-dialog-actions { display: flex; gap: 12px; justify-content: center; }
.btn-confirm-pay {
  height: 46px; padding: 0 36px; border: none; border-radius: 50px;
  background: linear-gradient(135deg, #f43f5e, #e11d48); color: #fff;
  font-size: 16px; font-weight: 800; cursor: pointer; transition: all 0.2s;
  box-shadow: 0 4px 16px rgba(244,63,94,0.3);
}
.btn-confirm-pay:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 6px 24px rgba(244,63,94,0.4); }
.btn-confirm-pay:disabled { opacity: 0.5; cursor: not-allowed; }
</style>
