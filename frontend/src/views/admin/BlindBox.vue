<template>
  <!-- 盲盒系列管理页面 -->
  <div class="blindbox-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="queryParams.name" placeholder="系列名称" clearable style="width: 200px" />
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>

    <!-- 盲盒列表表格 -->
    <el-table :data="tableData" border stripe>
      <el-table-column prop="id" label="ID" min-width="60" />
      <el-table-column label="封面图" min-width="80">
        <template #default="{ row }">
          <el-image :src="row.cover" style="width: 60px; height: 60px" fit="cover" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="系列名称" min-width="150" />
      <el-table-column label="抽取价格" min-width="100">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column label="状态" min-width="80">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success">上架</el-tag>
          <el-tag v-else type="info">下架</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="170">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="warning" link @click="handleConfigProducts(row)">配置商品</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="formVisible" :title="isEdit ? '编辑盲盒系列' : '新增盲盒系列'" width="550px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="90px">
        <el-form-item label="系列名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入系列名称" />
        </el-form-item>
        <el-form-item label="抽取价格" prop="price">
          <el-input-number v-model="formData.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="封面图" prop="cover">
          <el-upload
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleCoverSuccess"
          >
            <el-image v-if="formData.cover" :src="formData.cover" style="width: 100px; height: 100px" fit="cover" />
            <el-button v-else type="primary" size="small">上传封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 配置商品弹窗 -->
    <el-dialog v-model="productVisible" title="配置盲盒商品" width="700px">
      <!-- 添加商品区域 -->
      <div class="product-add-bar">
        <el-select v-model="selectedProductId" placeholder="选择商品" filterable style="width: 200px">
          <el-option
            v-for="p in allProducts"
            :key="p.id"
            :label="p.name"
            :value="p.id"
          />
        </el-select>
        <el-input-number v-model="selectedProbability" :min="0" :max="100" :precision="1" placeholder="概率%" style="width: 140px" />
        <el-button type="primary" @click="handleAddProduct">添加</el-button>
      </div>
      <!-- 已配置商品列表 -->
      <el-table :data="boxProducts" border style="margin-top: 12px">
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column label="商品图片" min-width="80">
          <template #default="{ row }">
            <el-image :src="row.productImage" style="width: 50px; height: 50px" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column label="概率%" min-width="100">
          <template #default="{ row }">{{ row.probability }}%</template>
        </el-table-column>
        <el-table-column label="操作" min-width="80">
          <template #default="{ row, $index }">
            <el-button type="danger" link @click="handleRemoveProduct($index)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="productVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveProducts">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getBlindBoxPage, getBlindBoxById, addBlindBox, updateBlindBox, deleteBlindBox, saveBlindBoxProducts } from '@/api/blindbox'
import { getProductPage } from '@/api/product'
import { formatTime } from '@/utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

// 查询参数
const queryParams = ref({ pageNum: 1, pageSize: 10, name: '' })
const tableData = ref([])
const total = ref(0)

// 表单弹窗
const formVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = ref({ name: '', price: 0, cover: '', description: '', status: 1 })
const formRules = {
  name: [{ required: true, message: '请输入系列名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入抽取价格', trigger: 'blur' }]
}

// 配置商品弹窗
const productVisible = ref(false)
const currentBoxId = ref(null)
const boxProducts = ref([])
const allProducts = ref([])
const selectedProductId = ref(null)
const selectedProbability = ref(0)

/** 加载盲盒列表 */
async function loadData() {
  try {
    const res = await getBlindBoxPage(queryParams.value)
    if (res && res.code === 200 && res.data) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载盲盒列表失败', e)
  }
}

/** 搜索 */
function handleSearch() {
  queryParams.value.pageNum = 1
  loadData()
}

/** 重置 */
function handleReset() {
  queryParams.value.name = ''
  queryParams.value.pageNum = 1
  loadData()
}

/** 封面上传成功 */
function handleCoverSuccess(res) {
  if (res && res.code === 200) {
    formData.value.cover = res.data
  }
}

/** 打开新增弹窗 */
function handleAdd() {
  isEdit.value = false
  formData.value = { name: '', price: 0, cover: '', description: '', status: 1 }
  formVisible.value = true
}

/** 打开编辑弹窗 */
function handleEdit(row) {
  isEdit.value = true
  formData.value = { ...row }
  formVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  try {
    const api = isEdit.value ? updateBlindBox : addBlindBox
    const res = await api(formData.value)
    if (res && res.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      formVisible.value = false
      loadData()
    } else {
      ElMessage.error(res?.message || '操作失败')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

/** 删除盲盒 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该盲盒系列？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteBlindBox(row.id)
      if (res && res.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      } else {
        ElMessage.error(res?.message || '删除失败')
      }
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/** 加载全部商品列表（用于下拉选择） */
async function loadAllProducts() {
  try {
    const res = await getProductPage({ pageNum: 1, pageSize: 1000 })
    if (res && res.code === 200 && res.data) {
      allProducts.value = res.data.list || []
    }
  } catch (e) {
    console.error('加载商品列表失败', e)
  }
}

/** 打开配置商品弹窗 */
async function handleConfigProducts(row) {
  currentBoxId.value = row.id
  await loadAllProducts()
  try {
    const res = await getBlindBoxById(row.id)
    if (res && res.code === 200 && res.data) {
      boxProducts.value = res.data.boxProducts || res.data.products || []
    }
  } catch (e) {
    boxProducts.value = []
  }
  selectedProductId.value = null
  selectedProbability.value = 0
  productVisible.value = true
}

/** 添加商品到列表 */
function handleAddProduct() {
  if (!selectedProductId.value) {
    ElMessage.warning('请选择商品')
    return
  }
  if (selectedProbability.value <= 0) {
    ElMessage.warning('请输入概率')
    return
  }
  const exists = boxProducts.value.find(p => p.productId === selectedProductId.value)
  if (exists) {
    ElMessage.warning('该商品已存在')
    return
  }
  const product = allProducts.value.find(p => p.id === selectedProductId.value)
  if (product) {
    boxProducts.value.push({
      productId: product.id,
      productName: product.name,
      productImage: product.image,
      probability: selectedProbability.value
    })
    selectedProductId.value = null
    selectedProbability.value = 0
  }
}

/** 移除商品 */
function handleRemoveProduct(index) {
  boxProducts.value.splice(index, 1)
}

/** 保存商品配置 */
async function handleSaveProducts() {
  try {
    const res = await saveBlindBoxProducts({
      seriesId: currentBoxId.value,
      products: boxProducts.value
    })
    if (res && res.code === 200) {
      ElMessage.success('配置保存成功')
      productVisible.value = false
    } else {
      ElMessage.error(res?.message || '保存失败')
    }
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.blindbox-page {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.product-add-bar {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>
