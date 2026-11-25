<template>
  <div class="cart-page">
    <div class="page-head">
      <h2 class="page-title">🛒 我的购物车</h2>
    </div>

    <!-- 下单步骤条 -->
    <div v-if="checkoutStep > 0" class="steps-bar">
      <div class="step" :class="{ active: checkoutStep >= 1, done: checkoutStep > 1 }">
        <div class="step-num">{{ checkoutStep > 1 ? '✓' : '1' }}</div>
        <div class="step-label">确认商品</div>
      </div>
      <div class="step-line" :class="{ active: checkoutStep > 1 }"></div>
      <div class="step" :class="{ active: checkoutStep >= 2, done: checkoutStep > 2 }">
        <div class="step-num">{{ checkoutStep > 2 ? '✓' : '2' }}</div>
        <div class="step-label">选择地址</div>
      </div>
      <div class="step-line" :class="{ active: checkoutStep > 2 }"></div>
      <div class="step" :class="{ active: checkoutStep >= 3 }">
        <div class="step-num">3</div>
        <div class="step-label">提交订单</div>
      </div>
    </div>

    <!-- Step 0: 购物车列表 -->
    <div v-if="checkoutStep === 0">
      <div v-if="!loading && cartList.length === 0" class="empty-wrap">
        <el-empty description="购物车还是空的，去挑选商品吧">
          <button class="btn-go-shop" @click="$router.push('/products')">🛍️ 去逛逛</button>
        </el-empty>
      </div>

      <div v-if="cartList.length > 0" class="cart-content">
        <el-table :data="cartList" v-loading="loading" style="width: 100%"
          @selection-change="handleSelectionChange" class="cart-table">
          <el-table-column type="selection" width="55" />
          <el-table-column label="商品" width="100">
            <template #default="{ row }">
              <div class="cart-img-frame">
                <el-image :src="row.productImage" style="width: 56px; height: 56px" fit="cover" />
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="productName" label="商品名称" min-width="180" show-overflow-tooltip />
          <el-table-column label="单价" width="120">
            <template #default="{ row }">
              <span class="table-price">¥{{ row.price }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="160">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" :max="row.stock || 999" size="small"
                @change="handleQuantityChange(row)" />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template #default="{ row }">
              <span class="table-price-total">¥{{ (row.price * row.quantity).toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ row }">
              <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="checkout-bar">
          <div class="bar-left">
            <el-checkbox v-model="isAllSelected" @change="handleSelectAll">全选</el-checkbox>
          </div>
          <div class="bar-right">
            <span class="summary-text">已选 <b>{{ selectedItems.length }}</b> 件商品，合计：</span>
            <span class="total-price">¥{{ totalPrice }}</span>
            <button class="btn-checkout" :disabled="selectedItems.length === 0" @click="startCheckout">
              去结算 →
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Step 1: 确认商品 -->
    <div v-if="checkoutStep === 1" class="step-content">
      <h3 class="step-title">📦 确认商品信息</h3>
      <div class="confirm-list">
        <div v-for="item in selectedItems" :key="item.id" class="confirm-item">
          <div class="ci-img"><el-image :src="item.productImage" style="width: 64px; height: 64px; border-radius: 10px" fit="cover" /></div>
          <div class="ci-info">
            <div class="ci-name">{{ item.productName }}</div>
            <div class="ci-detail">¥{{ item.price }} × {{ item.quantity }}</div>
          </div>
          <div class="ci-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
        </div>
      </div>
      <div class="confirm-total">
        <span>商品合计：</span>
        <span class="total-amount">¥{{ totalPrice }}</span>
      </div>
      <div class="step-actions">
        <el-button round size="large" @click="checkoutStep = 0">返回购物车</el-button>
        <button class="btn-next-step" @click="goStep2">下一步：选择地址 →</button>
      </div>
    </div>

    <!-- Step 2: 选择地址 -->
    <div v-if="checkoutStep === 2" class="step-content">
      <h3 class="step-title">📍 选择收货地址</h3>
      <div class="address-grid">
        <div v-for="addr in addressList" :key="addr.id" class="address-card-select"
          :class="{ active: selectedAddressId === addr.id }" @click="selectedAddressId = addr.id">
          <div class="acs-check" v-if="selectedAddressId === addr.id">✓</div>
          <div class="acs-top">
            <span class="acs-name">{{ addr.receiver }}</span>
            <span class="acs-phone">{{ addr.phone }}</span>
            <span v-if="addr.isDefault" class="acs-default">默认</span>
          </div>
          <div class="acs-addr">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}</div>
        </div>
      </div>
      <el-empty v-if="addressList.length === 0" description="暂无收货地址">
        <el-button type="primary" link @click="$router.push('/my-address')">去添加</el-button>
      </el-empty>

      <div class="remark-area">
        <div class="remark-label">📝 订单备注（选填）</div>
        <el-input v-model="remark" type="textarea" :rows="2" placeholder="如有特殊要求请在此备注" />
      </div>

      <div class="step-actions">
        <el-button round size="large" @click="checkoutStep = 1">上一步</el-button>
        <button class="btn-next-step" @click="goStep3">下一步：确认提交 →</button>
      </div>
    </div>

    <!-- Step 3: 确认提交 -->
    <div v-if="checkoutStep === 3" class="step-content">
      <h3 class="step-title">✅ 确认订单信息</h3>

      <div class="summary-card">
        <div class="sc-section">
          <div class="sc-label">收货信息</div>
          <div class="sc-value">
            {{ selectedAddress?.receiver }} {{ selectedAddress?.phone }}<br/>
            {{ selectedAddress?.province }}{{ selectedAddress?.city }}{{ selectedAddress?.district }}{{ selectedAddress?.detail }}
          </div>
        </div>
        <div class="sc-section">
          <div class="sc-label">商品信息</div>
          <div class="sc-products">
            <div v-for="item in selectedItems" :key="item.id" class="sc-product-row">
              <span>{{ item.productName }}</span>
              <span>× {{ item.quantity }}</span>
              <span class="sc-amount">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
            </div>
          </div>
        </div>
        <div v-if="remark" class="sc-section">
          <div class="sc-label">备注</div>
          <div class="sc-value">{{ remark }}</div>
        </div>
        <div class="sc-total">
          <span>应付金额：</span>
          <span class="sc-total-amount">¥{{ totalPrice }}</span>
        </div>
      </div>

      <div class="step-actions">
        <el-button round size="large" @click="checkoutStep = 2">上一步</el-button>
        <button class="btn-submit-order" :disabled="submitLoading" @click="handleSubmitOrder">
          {{ submitLoading ? '提交中...' : '✨ 提交订单' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCartList, updateCart, deleteCart } from '@/api/cart'
import { getAddressList } from '@/api/address'
import { createOrder } from '@/api/order'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const cartList = ref([])
const loading = ref(false)
const selectedItems = ref([])
const isAllSelected = ref(false)

const checkoutStep = ref(0)
const addressList = ref([])
const selectedAddressId = ref(null)
const remark = ref('')
const submitLoading = ref(false)

const totalPrice = computed(() => {
  return selectedItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0).toFixed(2)
})

const selectedAddress = computed(() => addressList.value.find(a => a.id === selectedAddressId.value))

function checkLogin() {
  if (!userStore.user?.id) { ElMessage.warning('请先登录'); router.push('/login'); return false }
  return true
}

async function loadCart() {
  if (!checkLogin()) return
  loading.value = true
  try {
    const res = await getCartList(userStore.user.id)
    if (res?.code === 200 && res.data) cartList.value = res.data || []
  } catch (e) { console.error('加载购物车失败', e) }
  finally { loading.value = false }
}

function handleSelectionChange(val) {
  selectedItems.value = val
  isAllSelected.value = val.length === cartList.value.length && cartList.value.length > 0
}
function handleSelectAll(val) { isAllSelected.value = val }

async function handleQuantityChange(row) {
  try { await updateCart({ id: row.id, quantity: row.quantity }) }
  catch (e) { ElMessage.error('更新数量失败') }
}

function handleDelete(row) {
  ElMessageBox.confirm('确定要删除该商品吗？', '提示', { type: 'warning' }).then(async () => {
    try { await deleteCart(row.id); ElMessage.success('已删除'); loadCart() }
    catch (e) { ElMessage.error('删除失败') }
  }).catch(() => {})
}

function startCheckout() {
  if (selectedItems.value.length === 0) { ElMessage.warning('请选择要结算的商品'); return }
  checkoutStep.value = 1
}

async function goStep2() {
  await loadAddresses()
  checkoutStep.value = 2
}

function goStep3() {
  if (!selectedAddressId.value) { ElMessage.warning('请选择收货地址'); return }
  checkoutStep.value = 3
}

async function loadAddresses() {
  try {
    const res = await getAddressList(userStore.user.id)
    if (res?.code === 200 && res.data) {
      addressList.value = res.data || []
      const def = addressList.value.find(a => a.isDefault)
      if (def) selectedAddressId.value = def.id
    }
  } catch (e) { console.error('加载地址失败', e) }
}

async function handleSubmitOrder() {
  if (!selectedAddressId.value) { ElMessage.warning('请选择收货地址'); return }
  submitLoading.value = true
  try {
    const orderData = {
      userId: userStore.user.id,
      addressId: selectedAddressId.value,
      remark: remark.value,
      items: selectedItems.value.map(item => ({
        productId: item.productId, quantity: item.quantity, price: item.price
      })),
      totalAmount: parseFloat(totalPrice.value)
    }
    const res = await createOrder(orderData)
    if (res?.code === 200) {
      ElMessage.success('下单成功！请前往订单页面支付')
      for (const item of selectedItems.value) { await deleteCart(item.id) }
      selectedItems.value = []
      checkoutStep.value = 0
      loadCart()
      router.push('/my-orders')
    } else { ElMessage.error(res?.message || '下单失败') }
  } catch (e) { ElMessage.error('下单失败，请稍后再试') }
  finally { submitLoading.value = false }
}

onMounted(() => { loadCart() })
</script>

<style scoped>
.cart-page { max-width: 1100px; margin: 0 auto; padding: 0 16px 120px; }
.page-head { padding: 32px 0 24px; }
.page-title { font-size: 26px; font-weight: 900; color: #111827; margin: 0; }

/* ===== 步骤条 ===== */
.steps-bar {
  display: flex; align-items: center; justify-content: center; gap: 0;
  margin-bottom: 32px; padding: 20px 0;
}
.step { display: flex; flex-direction: column; align-items: center; gap: 6px; }
.step-num {
  width: 40px; height: 40px; border-radius: 50%; display: flex; align-items: center; justify-content: center;
  font-size: 16px; font-weight: 800; border: 3px solid #e5e7eb; color: #9ca3af; background: #fff;
  transition: all 0.3s;
}
.step.active .step-num { border-color: #f43f5e; color: #fff; background: #f43f5e; }
.step.done .step-num { border-color: #10b981; color: #fff; background: #10b981; }
.step-label { font-size: 13px; font-weight: 700; color: #9ca3af; }
.step.active .step-label { color: #f43f5e; }
.step.done .step-label { color: #10b981; }
.step-line { width: 80px; height: 3px; background: #e5e7eb; transition: all 0.3s; margin: 0 8px; margin-bottom: 22px; }
.step-line.active { background: #10b981; }

/* ===== 购物车列表 ===== */
.empty-wrap { padding: 60px 0; text-align: center; }
.btn-go-shop {
  height: 44px; padding: 0 32px; border: none; border-radius: 50px;
  background: linear-gradient(135deg, #f43f5e, #e11d48); color: #fff;
  font-size: 15px; font-weight: 800; cursor: pointer;
  box-shadow: 0 4px 12px rgba(244,63,94,0.3); transition: all 0.2s; margin-top: 8px;
}
.btn-go-shop:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(244,63,94,0.4); }

.cart-table { border-radius: 16px; overflow: hidden; box-shadow: 0 2px 12px rgba(0,0,0,0.04); }
.cart-img-frame { border-radius: 10px; overflow: hidden; }
.table-price { color: #6b7280; font-weight: 600; }
.table-price-total { color: #f43f5e; font-weight: 800; font-size: 15px; }

.checkout-bar {
  position: fixed; bottom: 0; left: 0; right: 0; background: #fff;
  border-top: 3px solid #fde047; padding: 14px 28px;
  display: flex; justify-content: space-between; align-items: center;
  z-index: 100; box-shadow: 0 -4px 20px rgba(0,0,0,0.06);
}
.bar-right { display: flex; align-items: center; gap: 14px; }
.summary-text { font-size: 14px; color: #6b7280; }
.summary-text b { color: #f43f5e; font-weight: 800; }
.total-price { font-size: 24px; font-weight: 900; color: #f43f5e; }
.btn-checkout {
  height: 46px; padding: 0 36px; border: none; border-radius: 50px;
  background: linear-gradient(135deg, #f43f5e, #e11d48); color: #fff;
  font-size: 16px; font-weight: 800; cursor: pointer; transition: all 0.2s;
  box-shadow: 0 4px 16px rgba(244,63,94,0.3); margin-left: 8px;
}
.btn-checkout:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 6px 24px rgba(244,63,94,0.4); }
.btn-checkout:disabled { opacity: 0.5; cursor: not-allowed; }

/* ===== Step Content ===== */
.step-content {
  background: #fff; border-radius: 20px; padding: 32px; box-shadow: 0 4px 24px rgba(0,0,0,0.05);
}
.step-title { font-size: 20px; font-weight: 900; color: #111827; margin: 0 0 20px; }

/* Step 1: Confirm items */
.confirm-list { display: flex; flex-direction: column; gap: 12px; margin-bottom: 20px; }
.confirm-item {
  display: flex; align-items: center; gap: 14px; padding: 14px; background: #f9fafb;
  border-radius: 12px;
}
.ci-info { flex: 1; }
.ci-name { font-size: 15px; font-weight: 700; color: #111827; margin-bottom: 4px; }
.ci-detail { font-size: 13px; color: #6b7280; }
.ci-subtotal { font-size: 16px; font-weight: 800; color: #f43f5e; }
.confirm-total {
  display: flex; justify-content: flex-end; align-items: center; gap: 8px;
  padding: 16px 0; border-top: 2px solid #f3f4f6; font-size: 15px; color: #6b7280;
}
.total-amount { font-size: 24px; font-weight: 900; color: #f43f5e; }

/* Step 2: Address selection */
.address-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; margin-bottom: 20px; }
@media (max-width: 640px) { .address-grid { grid-template-columns: 1fr; } }
.address-card-select {
  padding: 16px 18px; border: 2px solid #f3f4f6; border-radius: 14px; cursor: pointer;
  transition: all 0.2s; position: relative;
}
.address-card-select:hover { border-color: #e5e7eb; }
.address-card-select.active { border-color: #f43f5e; background: #fff1f2; }
.acs-check {
  position: absolute; top: 10px; right: 10px; width: 24px; height: 24px; border-radius: 50%;
  background: #f43f5e; color: #fff; display: flex; align-items: center; justify-content: center;
  font-size: 14px; font-weight: 800;
}
.acs-top { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.acs-name { font-size: 15px; font-weight: 800; color: #111827; }
.acs-phone { font-size: 13px; color: #6b7280; }
.acs-default { font-size: 11px; font-weight: 800; color: #2563eb; background: #dbeafe; padding: 2px 8px; border-radius: 50px; }
.acs-addr { font-size: 13px; color: #6b7280; line-height: 1.5; }

.remark-area { margin-top: 20px; }
.remark-label { font-size: 14px; font-weight: 700; color: #111827; margin-bottom: 8px; }

/* Step 3: Summary */
.summary-card {
  border: 2px solid #f3f4f6; border-radius: 16px; padding: 20px; margin-bottom: 20px;
}
.sc-section { padding: 14px 0; border-bottom: 1px solid #f3f4f6; }
.sc-section:last-of-type { border-bottom: none; }
.sc-label { font-size: 13px; font-weight: 700; color: #9ca3af; margin-bottom: 8px; }
.sc-value { font-size: 14px; color: #374151; line-height: 1.6; }
.sc-products { display: flex; flex-direction: column; gap: 6px; }
.sc-product-row { display: flex; gap: 12px; font-size: 14px; color: #374151; }
.sc-product-row span:first-child { flex: 1; }
.sc-amount { color: #f43f5e; font-weight: 700; }
.sc-total {
  display: flex; justify-content: flex-end; align-items: center; gap: 8px;
  padding: 16px 0 0; font-size: 15px; color: #6b7280;
}
.sc-total-amount { font-size: 28px; font-weight: 900; color: #f43f5e; }

/* Step actions */
.step-actions { display: flex; gap: 12px; justify-content: center; margin-top: 24px; }
.btn-next-step, .btn-submit-order {
  height: 46px; padding: 0 36px; border: none; border-radius: 50px;
  background: linear-gradient(135deg, #f43f5e, #e11d48); color: #fff;
  font-size: 16px; font-weight: 800; cursor: pointer; transition: all 0.2s;
  box-shadow: 0 4px 16px rgba(244,63,94,0.3);
}
.btn-next-step:hover, .btn-submit-order:hover:not(:disabled) {
  transform: translateY(-2px); box-shadow: 0 6px 24px rgba(244,63,94,0.4);
}
.btn-submit-order:disabled { opacity: 0.5; cursor: not-allowed; }
</style>
