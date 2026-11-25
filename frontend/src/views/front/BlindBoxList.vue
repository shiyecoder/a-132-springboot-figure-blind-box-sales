<template>
  <div class="blindbox-page">
    <!-- 页面头部 -->
    <div class="page-hero">
      <div class="hero-inner">
        <div class="hero-deco">
          <span class="float-emoji e1">🎁</span>
          <span class="float-emoji e2">🎲</span>
          <span class="float-emoji e3">✨</span>
          <span class="float-emoji e4">🎯</span>
        </div>
        <h2 class="hero-title">🎰 盲盒抽取</h2>
        <p class="hero-desc">惊喜不期而遇，每一次抽取都是全新体验</p>
      </div>
    </div>

    <!-- 盲盒网格 -->
    <div class="container">
      <div v-loading="loading" class="box-grid">
        <div v-for="item in boxList" :key="item.id" class="box-card">
          <div class="card-cover">
            <el-image :src="item.cover" fit="cover" class="cover-img" />
            <div class="card-hover-mask">
              <span>🎲 去抽盲盒</span>
            </div>
          </div>
          <div class="card-body">
            <h3 class="series-name">{{ item.name }}</h3>
            <div class="series-price">¥{{ item.price }} <small>/ 次</small></div>
            <p class="series-desc">{{ item.description || '神秘盲盒，等你来抽' }}</p>
            <div class="card-action-row">
              <button class="styles-btn" @click="openStyles(item)">
                👀 查看款式
              </button>
              <button class="draw-btn" @click="handleDraw(item)">
                ✨ 抽取盲盒
              </button>
            </div>
          </div>
        </div>
        <el-empty v-if="!loading && boxList.length === 0" description="暂无活动盲盒" class="empty-state" />
      </div>
    </div>

    <!-- 支付确认弹窗 -->
    <el-dialog v-model="payVisible" title="确认支付" width="420px" center destroy-on-close class="pay-dialog">
      <div v-if="currentBox" class="pay-content">
        <div class="pay-info-card">
          <div class="pay-info-row">
            <span class="pay-label">盲盒系列</span>
            <span class="pay-value">{{ currentBox.name }}</span>
          </div>
          <div class="pay-info-row">
            <span class="pay-label">抽取费用</span>
            <span class="pay-value pay-amount">¥{{ currentBox.price }}</span>
          </div>
          <div class="pay-info-row">
            <span class="pay-label">账户余额</span>
            <span class="pay-value" :class="{ 'balance-low': Number(userBalance) < Number(currentBox.price) }">
              ¥{{ userBalance }}
            </span>
          </div>
        </div>
        <div v-if="!hasPayPassword" class="pay-warn">
          ⚠️ 您尚未设置支付密码，请先到个人中心设置
        </div>
        <div v-else-if="Number(userBalance) < Number(currentBox.price)" class="pay-warn">
          ⚠️ 余额不足，请先到个人中心充值
        </div>
        <div v-else>
          <!-- 收货地址选择 -->
          <div class="pay-address-section">
            <div class="pay-pw-label">选择收货地址</div>
            <div v-if="addressList.length === 0" class="pay-warn" style="margin-bottom: 12px;">
              ⚠️ 您还没有收货地址，
              <a class="go-address-link" @click="goAddress">去添加地址 →</a>
            </div>
            <el-select v-else v-model="selectedAddressId" placeholder="请选择收货地址" style="width: 100%;">
              <el-option v-for="a in addressList" :key="a.id" :value="a.id"
                :label="`${a.receiver} ${a.phone} - ${a.province}${a.city}${a.district}${a.detail}`">
                <span>{{ a.receiver }} {{ a.phone }}</span>
                <span v-if="a.isDefault === 1" style="color:#f56c6c; margin-left:6px;">[默认]</span>
                <span style="color:#999; margin-left:8px;">{{ a.province }}{{ a.city }}{{ a.district }}{{ a.detail }}</span>
              </el-option>
            </el-select>
          </div>
          <div class="pay-password-section">
            <div class="pay-pw-label">请输入6位支付密码</div>
            <div class="pay-pw-inputs">
              <input v-for="idx in 6" :key="idx"
                :ref="el => { if (el) payPwRefs[idx - 1] = el }"
                type="password" maxlength="1"
                class="pw-input"
                v-model="payPwArr[idx - 1]"
                @input="onPayPwInput(idx - 1)"
                @keydown.backspace="onPayPwBackspace(idx - 1, $event)" />
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="pay-actions">
          <el-button round @click="payVisible = false">取消</el-button>
          <button class="pay-confirm-btn" :disabled="payPwArr.join('').length < 6 || drawLoading || !selectedAddressId" @click="confirmDraw">
            {{ drawLoading ? '抽取中...' : '✨ 确认支付并抽取' }}
          </button>
        </div>
      </template>
    </el-dialog>

    <!-- 抽取结果弹窗 -->
    <el-dialog v-model="resultVisible" title="" width="440px" center destroy-on-close
      class="result-dialog" :show-close="false">
      <div v-if="drawResult" class="result-content">
        <div class="confetti-bg">
          <span v-for="i in 12" :key="i" class="confetti-piece" :style="confettiStyle(i)"></span>
        </div>
        <div class="result-badge">🎉 太棒了!</div>
        <div class="result-img-frame" @click="goProductDetail(drawResult.id)" title="点击查看详情">
          <el-image :src="drawResult.image" fit="cover" class="result-image" />
          <div class="result-img-tip">🔍 点击查看详情</div>
        </div>
        <h3 class="result-name">{{ drawResult.name }}</h3>
        <div class="result-price">价值 ¥{{ drawResult.price }}</div>
        <div v-if="drawResult.description" class="result-desc">{{ drawResult.description }}</div>
        <a class="result-styles-link" @click="openStylesFromResult">查看本系列全部款式 →</a>
      </div>
      <template #footer>
        <div class="result-actions">
          <el-button round size="large" @click="resultVisible = false">返回</el-button>
          <button class="btn-again" @click="handleDrawAgain">🎲 再抽一次</button>
        </div>
      </template>
    </el-dialog>

    <!-- 款式预览弹窗 -->
    <el-dialog v-model="stylesVisible" :title="stylesSeries ? stylesSeries.name + ' - 款式预览' : '款式预览'"
      width="760px" center destroy-on-close class="styles-dialog">
      <div v-loading="stylesLoading" class="styles-wrap">
        <div v-if="stylesList.length === 0 && !stylesLoading" class="styles-empty">暂无款式</div>
        <div class="styles-grid">
          <div v-for="sty in stylesList" :key="sty.id" class="style-item" @click="goProductDetail(sty.id)">
            <div class="style-cover">
              <el-image :src="sty.image" fit="cover" class="style-img" />
              <span v-if="sty.probability != null" class="style-prob" :class="probTagClass(sty.probability)">
                {{ probLabel(sty.probability) }}
              </span>
            </div>
            <div class="style-info">
              <div class="style-name">{{ sty.name }}</div>
              <div class="style-meta">
                <span class="style-price">¥{{ sty.price }}</span>
                <span v-if="sty.probability != null" class="style-rate">中奖率 {{ Number(sty.probability).toFixed(2) }}%</span>
              </div>
              <div v-if="sty.description" class="style-desc">{{ sty.description }}</div>
            </div>
          </div>
        </div>
        <p class="styles-tip">点击任一款式可查看商品详情</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getActiveBlindBox, drawBlindBox, getBlindBoxById } from '@/api/blindbox'
import { getBalance } from '@/api/user'
import { getAddressList } from '@/api/address'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const boxList = ref([])
const loading = ref(false)
const resultVisible = ref(false)
const drawResult = ref(null)
const currentBox = ref(null)

const payVisible = ref(false)
const drawLoading = ref(false)
const userBalance = ref('0.00')
const hasPayPassword = ref(false)
const payPwArr = ref(['', '', '', '', '', ''])
const payPwRefs = ref([])

// 收货地址
const addressList = ref([])
const selectedAddressId = ref(null)

// 款式预览弹窗
const stylesVisible = ref(false)
const stylesLoading = ref(false)
const stylesSeries = ref(null)
const stylesList = ref([])

async function openStyles(box) {
  stylesSeries.value = box
  stylesList.value = []
  stylesVisible.value = true
  stylesLoading.value = true
  try {
    const res = await getBlindBoxById(box.id)
    if (res && res.code === 200 && res.data) {
      const products = res.data.products || []
      const boxProducts = res.data.boxProducts || []
      const probMap = {}
      boxProducts.forEach(bp => { probMap[bp.productId] = bp.probability })
      stylesList.value = products.map(p => ({
        ...p,
        probability: probMap[p.id] != null ? probMap[p.id] : null
      }))
    }
  } catch (e) {
    console.error('加载款式失败', e)
  } finally {
    stylesLoading.value = false
  }
}

function openStylesFromResult() {
  if (currentBox.value) {
    resultVisible.value = false
    openStyles(currentBox.value)
  }
}

function goProductDetail(productId) {
  if (!productId) return
  router.push(`/product/${productId}`)
}

function goAddress() {
  payVisible.value = false
  router.push('/my-address')
}

function probLabel(p) {
  const v = Number(p)
  if (v <= 8) return '隐藏款'
  if (v <= 15) return '稀有'
  return '常规'
}
function probTagClass(p) {
  const v = Number(p)
  if (v <= 8) return 'tag-secret'
  if (v <= 15) return 'tag-rare'
  return 'tag-common'
}

async function loadBoxList() {
  loading.value = true
  try {
    const res = await getActiveBlindBox()
    if (res && res.code === 200 && res.data) {
      boxList.value = res.data || []
    }
  } catch (e) {
    console.error('加载盲盒列表失败', e)
  } finally {
    loading.value = false
  }
}

function checkLogin() {
  if (!userStore.user || !userStore.user.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return false
  }
  return true
}

async function handleDraw(box) {
  if (!checkLogin()) return
  currentBox.value = box
  payPwArr.value = ['', '', '', '', '', '']
  drawLoading.value = false
  try {
    const res = await getBalance(userStore.user.id)
    if (res && res.code === 200 && res.data) {
      userBalance.value = res.data.balance ?? '0.00'
      hasPayPassword.value = !!res.data.hasPayPassword
    }
  } catch (e) {
    userBalance.value = '0.00'
    hasPayPassword.value = false
  }
  // 加载收货地址列表
  try {
    const addrRes = await getAddressList(userStore.user.id)
    if (addrRes && addrRes.code === 200) {
      addressList.value = addrRes.data || []
      const def = addressList.value.find(a => a.isDefault === 1)
      selectedAddressId.value = def ? def.id : (addressList.value[0] ? addressList.value[0].id : null)
    } else {
      addressList.value = []
      selectedAddressId.value = null
    }
  } catch (e) {
    addressList.value = []
    selectedAddressId.value = null
  }
  payVisible.value = true
  nextTick(() => {
    if (payPwRefs.value[0]) payPwRefs.value[0].focus()
  })
}

function onPayPwInput(idx) {
  if (payPwArr.value[idx] && idx < 5) {
    nextTick(() => payPwRefs.value[idx + 1]?.focus())
  }
}
function onPayPwBackspace(idx, e) {
  if (!payPwArr.value[idx] && idx > 0) {
    e.preventDefault()
    payPwArr.value[idx - 1] = ''
    nextTick(() => payPwRefs.value[idx - 1]?.focus())
  }
}

async function confirmDraw() {
  const pw = payPwArr.value.join('')
  if (pw.length < 6) {
    ElMessage.warning('请输入完整的6位支付密码')
    return
  }
  if (!selectedAddressId.value) {
    ElMessage.warning('请先选择收货地址')
    return
  }
  drawLoading.value = true
  try {
    const res = await drawBlindBox(currentBox.value.id, {
      userId: userStore.user.id,
      payPassword: pw,
      addressId: selectedAddressId.value
    })
    if (res && res.code === 200 && res.data) {
      drawResult.value = res.data
      payVisible.value = false
      resultVisible.value = true
      const balRes = await getBalance(userStore.user.id)
      if (balRes && balRes.code === 200 && balRes.data) {
        userStore.updateBalance(balRes.data.balance)
      }
    } else {
      ElMessage.error(res?.message || '抽取失败')
    }
  } catch (e) {
    ElMessage.error('抽取失败，请稍后再试')
  } finally {
    drawLoading.value = false
  }
}

function handleDrawAgain() {
  resultVisible.value = false
  if (currentBox.value) {
    handleDraw(currentBox.value)
  }
}

function confettiStyle(i) {
  const colors = ['#f43f5e', '#2563eb', '#10b981', '#fde047', '#06b6d4', '#f43f5e']
  return {
    background: colors[i % colors.length],
    left: `${(i * 8.3) % 100}%`,
    animationDelay: `${i * 0.15}s`,
    width: `${6 + (i % 4) * 3}px`,
    height: `${6 + (i % 4) * 3}px`,
  }
}

onMounted(() => {
  loadBoxList()
})
</script>

<style scoped>
/* ===== 页面头部 ===== */
.page-hero {
  background: linear-gradient(135deg, #dbeafe 0%, #ecfdf5 40%, #fef9c3 100%);
  padding: 56px 24px 48px;
  text-align: center;
  position: relative;
  overflow: hidden;
}
.hero-inner {
  position: relative;
  z-index: 2;
}
.hero-deco {
  position: absolute;
  inset: 0;
  pointer-events: none;
}
.float-emoji {
  position: absolute;
  font-size: 32px;
  animation: floatUp 4s ease-in-out infinite;
}
.e1 { top: 10%; left: 10%; animation-delay: 0s; }
.e2 { top: 20%; right: 12%; animation-delay: 1s; }
.e3 { bottom: 15%; left: 20%; animation-delay: 2s; font-size: 24px; }
.e4 { bottom: 10%; right: 25%; animation-delay: 0.5s; font-size: 28px; }
@keyframes floatUp {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(10deg); }
}

.hero-title {
  font-size: 32px;
  font-weight: 900;
  color: #111827;
  margin: 0 0 10px;
}
.hero-desc {
  color: #6b7280;
  font-size: 16px;
  margin: 0;
}

/* ===== 内容区 ===== */
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 24px;
}

.box-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  min-height: 200px;
}
@media (max-width: 768px) {
  .box-grid { grid-template-columns: 1fr; gap: 16px; }
}

/* ===== 盲盒卡片 ===== */
.box-card {
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  border: 2px solid transparent;
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}
.box-card:hover {
  transform: translateY(-8px) rotate(0.5deg);
  box-shadow: 0 16px 40px rgba(37, 99, 235, 0.15);
  border-color: #2563eb;
}

.card-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: #f9fafb;
}
.cover-img {
  width: 100%;
  height: 100%;
}
.box-card:hover .cover-img :deep(img) {
  transform: scale(1.08);
  transition: transform 0.4s;
}
.card-hover-mask {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}
.card-hover-mask span {
  color: #fff;
  font-size: 16px;
  font-weight: 800;
  padding: 10px 28px;
  background: #2563eb;
  border-radius: 50px;
}
.box-card:hover .card-hover-mask {
  opacity: 1;
}

.card-body {
  padding: 20px 24px 24px;
  text-align: center;
}
.series-name {
  font-size: 18px;
  font-weight: 800;
  color: #111827;
  margin: 0 0 8px;
}
.series-price {
  font-size: 22px;
  font-weight: 900;
  color: #2563eb;
  margin-bottom: 8px;
}
.series-price small {
  font-size: 13px;
  font-weight: 600;
}
.series-desc {
  font-size: 13px;
  color: #9ca3af;
  margin: 0 0 18px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.draw-btn {
  width: 100%;
  height: 46px;
  border: none;
  border-radius: 50px;
  background: linear-gradient(135deg, #2563eb, #1d4ed8);
  color: #fff;
  font-size: 16px;
  font-weight: 800;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 4px 16px rgba(37, 99, 235, 0.3);
}
.draw-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(37, 99, 235, 0.4);
}

/* 卡片操作行 */
.card-action-row {
  display: flex;
  gap: 10px;
}
.card-action-row .draw-btn {
  flex: 1;
  font-size: 14px;
  height: 42px;
}
.styles-btn {
  flex: 0 0 110px;
  height: 42px;
  border: 2px solid #e5e7eb;
  border-radius: 50px;
  background: #fff;
  color: #374151;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}
.styles-btn:hover {
  border-color: #2563eb;
  color: #2563eb;
  background: #eff6ff;
}

/* 抽中商品图框点击态 */
.result-img-frame {
  cursor: pointer;
  position: relative;
}
.result-img-tip {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.55);
  color: #fff;
  font-size: 12px;
  padding: 6px 0;
  text-align: center;
  opacity: 0;
  transition: opacity 0.25s;
}
.result-img-frame:hover .result-img-tip { opacity: 1; }
.result-desc {
  font-size: 13px;
  color: #6b7280;
  text-align: center;
  margin: 10px 16px 4px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.result-styles-link {
  display: inline-block;
  margin-top: 10px;
  font-size: 13px;
  color: #2563eb;
  cursor: pointer;
  font-weight: 600;
}
.result-styles-link:hover { text-decoration: underline; }

/* ===== 款式预览弹窗 ===== */
.styles-wrap { min-height: 200px; }
.styles-empty {
  text-align: center;
  color: #9ca3af;
  padding: 60px 0;
}
.styles-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}
@media (max-width: 768px) {
  .styles-grid { grid-template-columns: repeat(2, 1fr); }
}
.style-item {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.25s;
}
.style-item:hover {
  transform: translateY(-4px);
  border-color: #2563eb;
  box-shadow: 0 10px 24px rgba(37, 99, 235, 0.15);
}
.style-cover {
  position: relative;
  aspect-ratio: 1 / 1;
  background: #f9fafb;
  overflow: hidden;
}
.style-img { width: 100%; height: 100%; }
.style-prob {
  position: absolute;
  top: 8px;
  right: 8px;
  font-size: 11px;
  font-weight: 700;
  padding: 3px 8px;
  border-radius: 50px;
  color: #fff;
}
.tag-common { background: #10b981; }
.tag-rare { background: #06b6d4; }
.tag-secret { background: linear-gradient(135deg, #f43f5e, #2563eb); }

.style-info { padding: 10px 12px 14px; }
.style-name {
  font-size: 13px;
  font-weight: 700;
  color: #111827;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.style-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}
.style-price {
  color: #f43f5e;
  font-size: 14px;
  font-weight: 800;
}
.style-rate {
  font-size: 11px;
  color: #6b7280;
}
.style-desc {
  font-size: 12px;
  color: #9ca3af;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.styles-tip {
  text-align: center;
  margin-top: 18px;
  font-size: 12px;
  color: #9ca3af;
}

.empty-state {
  grid-column: 1 / -1;
}

/* ===== 抽取结果弹窗 ===== */
.result-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 0 8px;
  position: relative;
  overflow: hidden;
}
.confetti-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}
.confetti-piece {
  position: absolute;
  top: -10px;
  border-radius: 50%;
  animation: confettiFall 2s ease-in forwards;
}
@keyframes confettiFall {
  0% { transform: translateY(0) rotate(0deg); opacity: 1; }
  100% { transform: translateY(300px) rotate(720deg); opacity: 0; }
}

.result-badge {
  font-size: 28px;
  font-weight: 900;
  background: linear-gradient(90deg, #f43f5e, #2563eb);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: 24px;
  animation: bounceIn 0.6s ease-out;
}
.result-img-frame {
  width: 200px;
  height: 200px;
  border-radius: 20px;
  overflow: hidden;
  margin-bottom: 20px;
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
  background: #f9fafb;
}
.result-image {
  width: 100%;
  height: 100%;
}
.result-name {
  font-size: 20px;
  font-weight: 800;
  color: #111827;
  margin: 0 0 8px;
}
.result-price {
  font-size: 18px;
  color: #f43f5e;
  font-weight: 800;
}

@keyframes bounceIn {
  0% { transform: scale(0.3); opacity: 0; }
  50% { transform: scale(1.1); }
  70% { transform: scale(0.95); }
  100% { transform: scale(1); opacity: 1; }
}

.result-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}
.btn-again {
  height: 40px;
  padding: 0 32px;
  border: none;
  border-radius: 50px;
  background: linear-gradient(135deg, #f43f5e, #e11d48);
  color: #fff;
  font-size: 15px;
  font-weight: 800;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(244, 63, 94, 0.3);
}
.btn-again:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(244, 63, 94, 0.4);
}

/* ===== 支付确认弹窗 ===== */
.pay-content {
  padding: 8px 0;
}
.pay-info-card {
  background: #f8fafc;
  border-radius: 14px;
  padding: 20px;
  margin-bottom: 20px;
}
.pay-info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
}
.pay-info-row + .pay-info-row {
  border-top: 1px dashed #e5e7eb;
}
.pay-label {
  color: #6b7280;
  font-size: 14px;
}
.pay-value {
  font-weight: 700;
  color: #111827;
  font-size: 15px;
}
.pay-amount {
  color: #f43f5e;
  font-size: 20px;
  font-weight: 900;
}
.balance-low {
  color: #f43f5e;
}
.pay-warn {
  background: #fef3c7;
  color: #92400e;
  padding: 12px 16px;
  border-radius: 10px;
  font-size: 14px;
  text-align: center;
}
.pay-password-section {
  text-align: center;
}
.pay-pw-label {
  font-size: 14px;
  color: #374151;
  margin-bottom: 14px;
  font-weight: 600;
}
.pay-pw-inputs {
  display: flex;
  gap: 10px;
  justify-content: center;
}
.pw-input {
  width: 44px;
  height: 48px;
  border: 2px solid #d1d5db;
  border-radius: 10px;
  text-align: center;
  font-size: 22px;
  font-weight: 700;
  outline: none;
  transition: border-color 0.2s;
}
.pw-input:focus {
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}
.pay-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}
.pay-confirm-btn {
  height: 40px;
  padding: 0 28px;
  border: none;
  border-radius: 50px;
  background: linear-gradient(135deg, #2563eb, #1d4ed8);
  color: #fff;
  font-size: 15px;
  font-weight: 800;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
}
.pay-confirm-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(37, 99, 235, 0.4);
}
.pay-confirm-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
