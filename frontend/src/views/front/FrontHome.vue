<template>
  <div class="front-home">
    <!-- ===== HERO ===== -->
    <section class="hero">
      <div class="hero-bg">
        <div class="blob blob-1"></div>
        <div class="blob blob-2"></div>
        <div class="blob blob-3"></div>
        <div class="blob blob-4"></div>
        <div class="sparkle sparkle-1">✦</div>
        <div class="sparkle sparkle-2">✦</div>
        <div class="sparkle sparkle-3">★</div>
        <div class="sparkle sparkle-4">✦</div>
        <div class="sparkle sparkle-5">★</div>
      </div>
      <div class="hero-content">
        <div class="hero-badge">🔥 潮玩集合站</div>
        <h1 class="hero-title">
          <span class="title-line">拆出你的</span>
          <span class="title-highlight">快乐宇宙</span>
        </h1>
        <p class="hero-sub">独特手办 × 惊喜盲盒 × 每一次开箱都是一场冒险</p>
        <div class="hero-actions">
          <button class="btn-hero-primary" @click="router.push('/products')">
            立即探索 →
          </button>
          <button class="btn-hero-secondary" @click="router.push('/blindbox')">
            🎰 抽盲盒
          </button>
        </div>
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-num">1000+</span>
            <span class="stat-label">潮玩手办</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-num">50+</span>
            <span class="stat-label">盲盒系列</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-num">99%</span>
            <span class="stat-label">好评率</span>
          </div>
        </div>
      </div>
    </section>

    <!-- ===== 公告 ===== -->
    <section v-if="noticeList.length" class="notice-section">
      <div class="container">
        <div class="notice-bar">
          <div class="notice-tag">📢 公告</div>
          <el-carousel
            height="36px"
            direction="vertical"
            :autoplay="true"
            :interval="3500"
            indicator-position="none"
            class="notice-carousel"
          >
            <el-carousel-item v-for="item in noticeList" :key="item.id">
              <div class="notice-text">{{ item.title }}</div>
            </el-carousel-item>
          </el-carousel>
        </div>
      </div>
    </section>

    <!-- ===== 热销商品 ===== -->
    <section class="section product-section">
      <div class="container">
        <div class="section-head">
          <div class="section-tag">🔥</div>
          <h2 class="section-title">热销推荐</h2>
          <p class="section-sub">精选人气手办 · 品质之选</p>
        </div>
        <div class="card-grid">
          <div
            v-for="item in productList"
            :key="item.id"
            class="product-card"
            @click="router.push(`/product/${item.id}`)"
          >
            <div class="card-img-box">
              <img :src="item.image" :alt="item.name" />
              <div class="card-hover-mask">
                <span>查看详情 →</span>
              </div>
            </div>
            <div class="card-info">
              <h3 class="card-name">{{ item.name }}</h3>
              <div class="card-bottom">
                <span class="card-price">¥{{ item.price }}</span>
                <span class="card-sales">已售 {{ item.sales || 0 }}</span>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-if="!productLoading && !productList.length" description="暂无商品" />
      </div>
    </section>

    <!-- ===== 盲盒系列 ===== -->
    <section class="section blindbox-section">
      <div class="container">
        <div class="section-head">
          <div class="section-tag">🎁</div>
          <h2 class="section-title">盲盒系列</h2>
          <p class="section-sub">惊喜不断 · 拆出你的专属收藏</p>
        </div>
        <div class="card-grid">
          <div
            v-for="item in blindboxList"
            :key="item.id"
            class="blindbox-card"
            @click="router.push('/blindbox')"
          >
            <div class="card-img-box">
              <img :src="item.cover" :alt="item.name" />
              <div class="bb-badge">盲盒</div>
              <div class="card-hover-mask">
                <span>去抽盲盒 🎲</span>
              </div>
            </div>
            <div class="card-info">
              <h3 class="card-name">{{ item.name }}</h3>
              <div class="card-bottom">
                <span class="card-price">¥{{ item.price }} <small>/次</small></span>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-if="!blindboxLoading && !blindboxList.length" description="暂无盲盒系列" />
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getActiveNotices } from '@/api/notice'
import { getProductPage } from '@/api/product'
import { getActiveBlindBox } from '@/api/blindbox'

const router = useRouter()

const noticeList = ref([])
const productList = ref([])
const blindboxList = ref([])
const productLoading = ref(false)
const blindboxLoading = ref(false)

async function loadNotices() {
  try {
    const res = await getActiveNotices()
    if (res && res.code === 200 && res.data) noticeList.value = res.data || []
  } catch (e) { console.error('公告加载失败', e) }
}

async function loadProducts() {
  productLoading.value = true
  try {
    const res = await getProductPage({ pageNum: 1, pageSize: 8 })
    if (res && res.code === 200 && res.data) productList.value = res.data.list || []
  } catch (e) { console.error('商品加载失败', e) }
  finally { productLoading.value = false }
}

async function loadBlindbox() {
  blindboxLoading.value = true
  try {
    const res = await getActiveBlindBox()
    if (res && res.code === 200 && res.data) blindboxList.value = res.data || []
  } catch (e) { console.error('盲盒加载失败', e) }
  finally { blindboxLoading.value = false }
}

onMounted(() => { loadNotices(); loadProducts(); loadBlindbox() })
</script>

<style scoped>
/* ===== 全局变量 ===== */
.front-home {
  --pink: #f43f5e;
  --pink-light: #fff1f2;
  --blue: #2563eb;
  --blue-light: #dbeafe;
  --green: #10b981;
  --green-light: #d1fae5;
  --yellow: #fde047;
  --yellow-warm: #facc15;
  --cyan: #06b6d4;
  --dark: #111827;
}

/* ===== HERO ===== */
.hero {
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #fef2f2 0%, #fdf2f8 30%, #eff6ff 70%, #ecfdf5 100%);
  padding: 100px 24px 80px;
  text-align: center;
}
.hero-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}
.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.5;
  animation: blobFloat 8s ease-in-out infinite alternate;
}
.blob-1 {
  width: 500px; height: 500px;
  background: #fda4af;
  top: -200px; right: -100px;
  animation-delay: 0s;
}
.blob-2 {
  width: 400px; height: 400px;
  background: #93c5fd;
  bottom: -150px; left: -80px;
  animation-delay: -2s;
}
.blob-3 {
  width: 300px; height: 300px;
  background: #86efac;
  top: 30%; left: 10%;
  animation-delay: -4s;
}
.blob-4 {
  width: 250px; height: 250px;
  background: #fde68a;
  top: 10%; right: 20%;
  animation-delay: -6s;
}
@keyframes blobFloat {
  0% { transform: translate(0, 0) scale(1); }
  100% { transform: translate(30px, -30px) scale(1.1); }
}

/* sparkle 装饰 */
.sparkle {
  position: absolute;
  font-size: 24px;
  color: var(--yellow-warm);
  animation: sparklePulse 2s ease-in-out infinite;
}
.sparkle-1 { top: 15%; left: 12%; animation-delay: 0s; font-size: 28px; }
.sparkle-2 { top: 25%; right: 15%; animation-delay: 0.4s; }
.sparkle-3 { bottom: 20%; left: 25%; animation-delay: 0.8s; font-size: 20px; color: var(--pink); }
.sparkle-4 { bottom: 30%; right: 10%; animation-delay: 1.2s; font-size: 18px; color: var(--cyan); }
.sparkle-5 { top: 40%; left: 50%; animation-delay: 1.6s; font-size: 16px; color: var(--green); }
@keyframes sparklePulse {
  0%, 100% { opacity: 0.4; transform: scale(0.8) rotate(0deg); }
  50% { opacity: 1; transform: scale(1.2) rotate(15deg); }
}

.hero-content {
  position: relative;
  z-index: 2;
  max-width: 720px;
  margin: 0 auto;
}
.hero-badge {
  display: inline-block;
  background: var(--yellow);
  color: var(--dark);
  font-size: 14px;
  font-weight: 800;
  padding: 6px 20px;
  border-radius: 50px;
  margin-bottom: 24px;
  box-shadow: 0 4px 12px rgba(253, 224, 71, 0.4);
}
.hero-title {
  margin: 0 0 20px;
}
.title-line {
  display: block;
  font-size: 48px;
  font-weight: 900;
  color: var(--dark);
  letter-spacing: 2px;
}
.title-highlight {
  display: block;
  font-size: 56px;
  font-weight: 900;
  background: linear-gradient(90deg, var(--pink), var(--blue), var(--green));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  letter-spacing: 4px;
  animation: gradientShift 4s ease infinite;
  background-size: 200% 200%;
}
@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}
.hero-sub {
  font-size: 17px;
  color: #6b7280;
  margin-bottom: 36px;
  line-height: 1.8;
}
.hero-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 48px;
}
.btn-hero-primary {
  height: 52px;
  padding: 0 40px;
  font-size: 17px;
  font-weight: 800;
  border: none;
  border-radius: 50px;
  cursor: pointer;
  background: linear-gradient(135deg, var(--pink), #e11d48);
  color: #fff;
  box-shadow: 0 6px 24px rgba(244, 63, 94, 0.35);
  transition: all 0.25s;
}
.btn-hero-primary:hover {
  transform: translateY(-3px) scale(1.03);
  box-shadow: 0 10px 32px rgba(244, 63, 94, 0.45);
}
.btn-hero-secondary {
  height: 52px;
  padding: 0 32px;
  font-size: 17px;
  font-weight: 800;
  border: 3px solid var(--blue);
  border-radius: 50px;
  cursor: pointer;
  background: #fff;
  color: var(--blue);
  transition: all 0.25s;
}
.btn-hero-secondary:hover {
  background: var(--blue);
  color: #fff;
  transform: translateY(-3px);
}

.hero-stats {
  display: inline-flex;
  align-items: center;
  gap: 28px;
  background: rgba(255,255,255,0.7);
  backdrop-filter: blur(10px);
  padding: 16px 40px;
  border-radius: 50px;
  box-shadow: 0 2px 16px rgba(0,0,0,0.05);
}
.stat-item { text-align: center; }
.stat-num {
  display: block;
  font-size: 24px;
  font-weight: 900;
  color: var(--dark);
}
.stat-label {
  font-size: 12px;
  color: #9ca3af;
  font-weight: 600;
}
.stat-divider {
  width: 1px;
  height: 32px;
  background: #e5e7eb;
}

/* ===== 公告 ===== */
.notice-section {
  background: var(--yellow);
}
.notice-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 10px 0;
}
.notice-tag {
  font-weight: 800;
  font-size: 14px;
  color: var(--dark);
  white-space: nowrap;
  background: #fff;
  padding: 4px 14px;
  border-radius: 50px;
}
.notice-carousel { flex: 1; }
.notice-text {
  line-height: 36px;
  font-size: 14px;
  color: var(--dark);
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ===== 通用板块 ===== */
.section { padding: 64px 0; }
.container {
  max-width: 1300px;
  margin: 0 auto;
  padding: 0 24px;
}
.section-head {
  text-align: center;
  margin-bottom: 40px;
}
.section-tag {
  font-size: 36px;
  margin-bottom: 8px;
}
.section-title {
  font-size: 32px;
  font-weight: 900;
  color: var(--dark);
  margin: 0 0 8px;
}
.section-sub {
  font-size: 15px;
  color: #9ca3af;
  margin: 0;
}

.product-section {
  background: #fff;
}
.blindbox-section {
  background: linear-gradient(180deg, #eff6ff 0%, #f0fdf4 100%);
}

/* ===== 卡片网格 ===== */
.card-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}
@media (max-width: 1024px) { .card-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 768px) { .card-grid { grid-template-columns: repeat(2, 1fr); } }

/* ===== 商品卡片 ===== */
.product-card,
.blindbox-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  border: 2px solid transparent;
}
.product-card:hover {
  transform: translateY(-8px) rotate(-0.5deg);
  box-shadow: 0 16px 40px rgba(244, 63, 94, 0.15);
  border-color: var(--pink);
}
.blindbox-card:hover {
  transform: translateY(-8px) rotate(0.5deg);
  box-shadow: 0 16px 40px rgba(37, 99, 235, 0.15);
  border-color: var(--blue);
}

.card-img-box {
  position: relative;
  width: 100%;
  padding-top: 100%;
  overflow: hidden;
  background: #f9fafb;
}
.card-img-box img {
  position: absolute;
  top: 0; left: 0;
  width: 100%; height: 100%;
  object-fit: cover;
  transition: transform 0.4s;
}
.product-card:hover .card-img-box img,
.blindbox-card:hover .card-img-box img {
  transform: scale(1.1);
}
.card-hover-mask {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.45);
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
  padding: 10px 24px;
  background: var(--pink);
  border-radius: 50px;
}
.blindbox-card .card-hover-mask span {
  background: var(--blue);
}
.product-card:hover .card-hover-mask,
.blindbox-card:hover .card-hover-mask {
  opacity: 1;
}

.bb-badge {
  position: absolute;
  top: 10px; left: 10px;
  background: var(--blue);
  color: #fff;
  font-size: 12px;
  font-weight: 800;
  padding: 4px 12px;
  border-radius: 50px;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
}

.card-info {
  padding: 14px 16px 18px;
}
.card-name {
  font-size: 15px;
  font-weight: 700;
  color: var(--dark);
  margin: 0 0 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.card-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.card-price {
  font-size: 20px;
  font-weight: 900;
  color: var(--pink);
}
.card-price small {
  font-size: 12px;
  font-weight: 600;
}
.card-sales {
  font-size: 12px;
  color: #9ca3af;
  font-weight: 600;
}
</style>
