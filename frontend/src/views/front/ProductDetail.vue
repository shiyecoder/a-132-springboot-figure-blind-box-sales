<template>
  <div v-loading="loading" class="product-detail-page">
    <div v-if="product" class="detail-card">
      <!-- 左侧图片 -->
      <div class="detail-left">
        <div class="img-frame">
          <el-image :src="product.image" fit="cover" class="main-image" />
        </div>
      </div>

      <!-- 右侧信息 -->
      <div class="detail-right">
        <h1 class="product-title">{{ product.name }}</h1>

        <!-- 价格区 -->
        <div class="price-block">
          <div class="price-label">售价</div>
          <span class="current-price">¥{{ product.price }}</span>
          <span v-if="product.originalPrice" class="origin-price">¥{{ product.originalPrice }}</span>
        </div>

        <!-- 信息区 -->
        <div class="info-grid">
          <div class="info-cell">
            <span class="info-label">分类</span>
            <span class="info-value">{{ product.categoryName || '-' }}</span>
          </div>
          <div class="info-cell">
            <span class="info-label">库存</span>
            <span class="info-value" :class="{ 'low-stock': product.stock <= 5 }">
              {{ product.stock }} 件
            </span>
          </div>
          <div class="info-cell">
            <span class="info-label">销量</span>
            <span class="info-value">🔥 {{ product.sales || 0 }} 件</span>
          </div>
        </div>

        <!-- 描述 -->
        <div v-if="product.description" class="description">
          <div class="desc-label">商品描述</div>
          <p class="desc-text">{{ product.description }}</p>
        </div>

        <!-- 数量选择 -->
        <div class="quantity-row">
          <span class="qty-label">数量</span>
          <el-input-number v-model="quantity" :min="1" :max="product.stock || 1" size="large" />
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <button class="btn-cart" @click="handleAddCart">
            🛒 加入购物车
          </button>
          <button class="btn-buy" @click="handleBuyNow">
            ⚡ 立即购买
          </button>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && !product" description="商品不存在" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductById } from '@/api/product'
import { addCart } from '@/api/cart'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const id = route.params.id
const userStore = useUserStore()

const product = ref(null)
const loading = ref(false)
const quantity = ref(1)

async function loadProduct() {
  loading.value = true
  try {
    const res = await getProductById(id)
    if (res && res.code === 200 && res.data) {
      product.value = res.data
    }
  } catch (e) {
    console.error('加载商品详情失败', e)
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

async function handleAddCart() {
  if (!checkLogin()) return
  try {
    const res = await addCart({
      userId: userStore.user.id,
      productId: product.value.id,
      quantity: quantity.value
    })
    if (res && res.code === 200) {
      ElMessage.success('已加入购物车')
    } else {
      ElMessage.error(res?.message || '加入购物车失败')
    }
  } catch (e) {
    ElMessage.error('加入购物车失败')
  }
}

function handleBuyNow() {
  if (!checkLogin()) return
  handleAddCart().then(() => {
    router.push('/cart')
  })
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped>
.product-detail-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 24px;
  min-height: 400px;
}

.detail-card {
  display: flex;
  gap: 48px;
  background: #fff;
  border-radius: 20px;
  padding: 36px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.05);
}

/* 图片 */
.detail-left {
  flex-shrink: 0;
}
.img-frame {
  width: 420px;
  height: 420px;
  border-radius: 16px;
  overflow: hidden;
  background: linear-gradient(135deg, #fef2f2, #eff6ff);
  box-shadow: 0 4px 20px rgba(0,0,0,0.06);
}
.main-image {
  width: 100%;
  height: 100%;
}

/* 右侧 */
.detail-right {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.product-title {
  font-size: 26px;
  font-weight: 900;
  color: #111827;
  margin: 0 0 20px;
  line-height: 1.4;
}

/* 价格 */
.price-block {
  background: linear-gradient(135deg, #fff1f2 0%, #fef2f2 100%);
  border-radius: 14px;
  padding: 18px 24px;
  margin-bottom: 24px;
  display: flex;
  align-items: baseline;
  gap: 14px;
  border: 2px solid #fecdd3;
}
.price-label {
  font-size: 13px;
  font-weight: 700;
  color: #f43f5e;
  background: #f43f5e;
  color: #fff;
  padding: 2px 10px;
  border-radius: 50px;
}
.current-price {
  font-size: 32px;
  font-weight: 900;
  color: #f43f5e;
}
.origin-price {
  font-size: 16px;
  color: #94a3b8;
  text-decoration: line-through;
}

/* 信息网格 */
.info-grid {
  display: flex;
  gap: 24px;
  margin-bottom: 20px;
}
.info-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.info-label {
  font-size: 12px;
  color: #9ca3af;
  font-weight: 600;
}
.info-value {
  font-size: 14px;
  font-weight: 700;
  color: #374151;
}
.low-stock {
  color: #f43f5e;
}

/* 描述 */
.description {
  margin-bottom: 20px;
}
.desc-label {
  font-size: 13px;
  color: #9ca3af;
  font-weight: 600;
  margin-bottom: 6px;
}
.desc-text {
  color: #6b7280;
  font-size: 14px;
  line-height: 1.8;
  margin: 0;
}

/* 数量 */
.quantity-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin: 20px 0;
}
.qty-label {
  font-size: 14px;
  color: #6b7280;
  font-weight: 700;
}

/* 按钮 */
.action-buttons {
  display: flex;
  gap: 16px;
  margin-top: auto;
  padding-top: 24px;
}
.btn-cart,
.btn-buy {
  flex: 1;
  height: 52px;
  font-size: 16px;
  font-weight: 800;
  border: none;
  border-radius: 50px;
  cursor: pointer;
  transition: all 0.25s;
}
.btn-cart {
  background: #fff;
  color: #f43f5e;
  border: 3px solid #f43f5e;
}
.btn-cart:hover {
  background: #fff1f2;
  transform: translateY(-3px);
}
.btn-buy {
  background: linear-gradient(135deg, #f43f5e, #e11d48);
  color: #fff;
  box-shadow: 0 6px 20px rgba(244, 63, 94, 0.35);
}
.btn-buy:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 28px rgba(244, 63, 94, 0.45);
}

@media (max-width: 768px) {
  .detail-card {
    flex-direction: column;
    padding: 20px;
    gap: 24px;
  }
  .img-frame {
    width: 100%;
    height: auto;
    aspect-ratio: 1;
  }
}
</style>
