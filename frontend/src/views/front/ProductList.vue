<template>
  <div class="product-list-page">
    <!-- 顶部搜索区 -->
    <div class="search-hero">
      <div class="search-inner">
        <h2 class="search-title">🛒 发现好物</h2>
        <div class="search-bar">
          <el-input v-model="queryParams.name" placeholder="搜索你想要的手办..." clearable size="large"
            class="search-input" @keyup.enter="handleSearch">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="queryParams.categoryId" placeholder="全部分类" clearable size="large" class="search-select">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
          <button class="btn-search" @click="handleSearch">搜索</button>
        </div>
      </div>
    </div>

    <!-- 商品网格 -->
    <div class="container">
      <div v-loading="loading" class="product-grid">
        <div v-for="item in productList" :key="item.id" class="product-card" @click="goDetail(item.id)">
          <div class="card-img-box">
            <el-image :src="item.image" fit="cover" class="product-img" />
            <div class="card-hover-mask">
              <span>查看详情 →</span>
            </div>
          </div>
          <div class="card-body">
            <div class="product-name">{{ item.name }}</div>
            <div class="price-row">
              <span class="price">¥{{ item.price }}</span>
              <span v-if="item.originalPrice" class="original-price">¥{{ item.originalPrice }}</span>
            </div>
            <div class="sales-info">🔥 已售 {{ item.sales || 0 }} 件</div>
          </div>
        </div>
        <el-empty v-if="!loading && productList.length === 0" description="暂无商品" class="empty-state" />
      </div>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
          :page-sizes="[8, 12, 20]" :total="total" layout="total, sizes, prev, pager, next"
          @size-change="loadData" @current-change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getProductPage } from '@/api/product'
import { getCategoryList } from '@/api/category'

const router = useRouter()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 12,
  name: '',
  categoryId: null
})
const productList = ref([])
const total = ref(0)
const loading = ref(false)
const categoryList = ref([])

async function loadData() {
  loading.value = true
  try {
    const res = await getProductPage(queryParams)
    if (res && res.code === 200 && res.data) {
      productList.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载商品列表失败', e)
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    const res = await getCategoryList()
    if (res && res.code === 200 && res.data) {
      categoryList.value = res.data || []
    }
  } catch (e) {
    console.error('加载分类列表失败', e)
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

function goDetail(id) {
  router.push(`/product/${id}`)
}

onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<style scoped>
/* ===== 搜索区 ===== */
.search-hero {
  background: linear-gradient(135deg, #fef2f2 0%, #eff6ff 50%, #ecfdf5 100%);
  padding: 48px 24px 40px;
}
.search-inner {
  max-width: 720px;
  margin: 0 auto;
  text-align: center;
}
.search-title {
  font-size: 28px;
  font-weight: 900;
  color: #111827;
  margin: 0 0 20px;
}
.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
}
.search-input {
  flex: 1;
}
.search-input :deep(.el-input__wrapper) {
  border-radius: 50px;
  padding-left: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.search-select {
  width: 160px;
}
.search-select :deep(.el-input__wrapper) {
  border-radius: 50px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.btn-search {
  height: 40px;
  padding: 0 28px;
  border: none;
  border-radius: 50px;
  background: linear-gradient(135deg, #f43f5e, #e11d48);
  color: #fff;
  font-size: 15px;
  font-weight: 800;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(244, 63, 94, 0.3);
  white-space: nowrap;
}
.btn-search:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(244, 63, 94, 0.4);
}

/* ===== 内容区 ===== */
.container {
  max-width: 1300px;
  margin: 0 auto;
  padding: 32px 24px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  min-height: 200px;
}
@media (max-width: 1024px) { .product-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 768px) { .product-grid { grid-template-columns: repeat(2, 1fr); gap: 12px; } }

/* ===== 卡片 ===== */
.product-card {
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
  border-color: #f43f5e;
}

.card-img-box {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  overflow: hidden;
  background: #f9fafb;
}
.product-img {
  width: 100%;
  height: 100%;
}
.product-card:hover .product-img :deep(img) {
  transform: scale(1.1);
  transition: transform 0.4s;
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
  font-size: 15px;
  font-weight: 800;
  padding: 10px 24px;
  background: #f43f5e;
  border-radius: 50px;
}
.product-card:hover .card-hover-mask {
  opacity: 1;
}

.card-body {
  padding: 14px 16px 18px;
}
.product-name {
  font-size: 15px;
  font-weight: 700;
  color: #111827;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 8px;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 6px;
}
.price {
  font-size: 20px;
  font-weight: 900;
  color: #f43f5e;
}
.original-price {
  font-size: 13px;
  color: #94a3b8;
  text-decoration: line-through;
}
.sales-info {
  font-size: 12px;
  color: #9ca3af;
  font-weight: 600;
}

.empty-state {
  grid-column: 1 / -1;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
