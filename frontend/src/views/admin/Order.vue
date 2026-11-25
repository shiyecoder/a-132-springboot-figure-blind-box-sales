<template>
  <div class="order-page">
    <div class="search-bar">
      <el-input v-model="queryParams.orderNo" placeholder="订单编号" clearable style="width: 200px" />
      <el-select v-model="queryParams.status" placeholder="订单状态" clearable style="width: 180px">
        <el-option label="全部" value="" />
        <el-option label="待付款" :value="0" />
        <el-option label="已付款" :value="1" />
        <el-option label="已发货" :value="2" />
        <el-option label="已完成" :value="3" />
        <el-option label="已取消" :value="4" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="orderNo" label="订单编号" min-width="180" />
      <el-table-column prop="username" label="用户名" min-width="100" />
      <el-table-column prop="totalAmount" label="总金额" min-width="100">
        <template #default="{ row }">¥{{ row.totalAmount }}</template>
      </el-table-column>
      <el-table-column prop="status" label="订单状态" min-width="100">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="info">待付款</el-tag>
          <el-tag v-else-if="row.status === 1" type="primary">已付款</el-tag>
          <el-tag v-else-if="row.status === 2" style="background: #06b6d4; border-color: #06b6d4; color: #fff">已发货</el-tag>
          <el-tag v-else-if="row.status === 3" type="success">已完成</el-tag>
          <el-tag v-else-if="row.status === 4" type="danger">已取消</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="payMethod" label="支付方式" min-width="100">
        <template #default="{ row }">
          <span v-if="row.payMethod === 'balance'">余额支付</span>
          <span v-else-if="row.payMethod === 'wechat'">微信支付</span>
          <span v-else-if="row.payMethod === 'alipay'">支付宝</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="receiver" label="收货人" min-width="100" />
      <el-table-column prop="phone" label="联系电话" min-width="120" />
      <el-table-column label="创建时间" min-width="170">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">查看详情</el-button>
          <el-button v-if="row.status === 1" type="warning" link @click="openDeliverDialog(row)">发货</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper"
        background @size-change="loadData" @current-change="loadData" />
    </div>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ currentOrder.username }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentOrder.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag v-if="currentOrder.status === 0" type="info">待付款</el-tag>
          <el-tag v-else-if="currentOrder.status === 1" type="primary">已付款</el-tag>
          <el-tag v-else-if="currentOrder.status === 2" style="background: #06b6d4; border-color: #06b6d4; color: #fff">已发货</el-tag>
          <el-tag v-else-if="currentOrder.status === 3" type="success">已完成</el-tag>
          <el-tag v-else-if="currentOrder.status === 4" type="danger">已取消</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">
          {{ currentOrder.payMethod === 'balance' ? '余额支付' : currentOrder.payMethod === 'wechat' ? '微信支付' : currentOrder.payMethod === 'alipay' ? '支付宝' : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ currentOrder.payTime ? formatTime(currentOrder.payTime) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ currentOrder.receiver }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.phone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ currentOrder.address }}</el-descriptions-item>
        <el-descriptions-item v-if="currentOrder.expressCompany" label="快递公司">{{ currentOrder.expressCompany }}</el-descriptions-item>
        <el-descriptions-item v-if="currentOrder.expressNo" label="快递单号">{{ currentOrder.expressNo }}</el-descriptions-item>
        <el-descriptions-item v-if="currentOrder.deliverTime" label="发货时间">{{ formatTime(currentOrder.deliverTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="currentOrder.finishTime" label="完成时间">{{ formatTime(currentOrder.finishTime) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(currentOrder.createTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="currentOrder.remark" label="备注">{{ currentOrder.remark }}</el-descriptions-item>
      </el-descriptions>

      <div style="margin-top: 16px; font-weight: 600; margin-bottom: 8px">订单明细</div>
      <el-table :data="currentOrder.details || []" border>
        <el-table-column label="商品图片" min-width="80">
          <template #default="{ row }">
            <el-image :src="row.productImage" style="width: 50px; height: 50px" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column label="单价" min-width="80">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" min-width="60" />
        <el-table-column label="小计" min-width="80">
          <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 发货弹窗 -->
    <el-dialog v-model="deliverDialogVisible" title="订单发货" width="500px" destroy-on-close>
      <div class="deliver-dialog">
        <div class="dd-order-info">
          <span>订单号：{{ deliverOrderRef?.orderNo }}</span>
          <span>金额：¥{{ deliverOrderRef?.totalAmount }}</span>
        </div>
        <el-form :model="deliverForm" label-width="100px" :rules="deliverRules" ref="deliverFormRef">
          <el-form-item label="快递公司" prop="expressCompany">
            <el-select v-model="deliverForm.expressCompany" placeholder="请选择快递公司" style="width: 100%">
              <el-option label="顺丰速运" value="顺丰速运" />
              <el-option label="中通快递" value="中通快递" />
              <el-option label="圆通速递" value="圆通速递" />
              <el-option label="韵达快递" value="韵达快递" />
              <el-option label="申通快递" value="申通快递" />
              <el-option label="百世快递" value="百世快递" />
              <el-option label="极兔速递" value="极兔速递" />
              <el-option label="京东物流" value="京东物流" />
              <el-option label="邮政EMS" value="邮政EMS" />
            </el-select>
          </el-form-item>
          <el-form-item label="快递单号" prop="expressNo">
            <el-input v-model="deliverForm.expressNo" placeholder="请输入快递单号" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="deliverDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="deliverLoading" @click="confirmDeliver">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getOrderPage, getOrderById, deliverOrder, deleteOrder } from '@/api/order'
import { formatTime } from '@/utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

const queryParams = ref({ pageNum: 1, pageSize: 10, orderNo: '', status: '' })
const tableData = ref([])
const total = ref(0)

const detailVisible = ref(false)
const currentOrder = ref({})

const deliverDialogVisible = ref(false)
const deliverOrderRef = ref(null)
const deliverForm = reactive({ expressCompany: '', expressNo: '' })
const deliverFormRef = ref(null)
const deliverLoading = ref(false)
const deliverRules = {
  expressCompany: [{ required: true, message: '请选择快递公司', trigger: 'change' }],
  expressNo: [{ required: true, message: '请输入快递单号', trigger: 'blur' }]
}

async function loadData() {
  try {
    const params = { ...queryParams.value }
    if (params.status === '' || params.status === null || params.status === undefined) delete params.status
    const res = await getOrderPage(params)
    if (res?.code === 200 && res.data) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) { console.error('加载订单失败', e) }
}

function handleSearch() { queryParams.value.pageNum = 1; loadData() }
function handleReset() { queryParams.value.orderNo = ''; queryParams.value.status = ''; queryParams.value.pageNum = 1; loadData() }

async function handleView(row) {
  try {
    const res = await getOrderById(row.id)
    if (res?.code === 200 && res.data) { currentOrder.value = res.data; detailVisible.value = true }
  } catch (e) { console.error('获取订单详情失败', e) }
}

function openDeliverDialog(row) {
  deliverOrderRef.value = row
  deliverForm.expressCompany = ''
  deliverForm.expressNo = ''
  deliverDialogVisible.value = true
}

async function confirmDeliver() {
  if (!deliverFormRef.value) return
  await deliverFormRef.value.validate()
  deliverLoading.value = true
  try {
    const res = await deliverOrder(deliverOrderRef.value.id, {
      expressCompany: deliverForm.expressCompany,
      expressNo: deliverForm.expressNo
    })
    if (res?.code === 200) {
      ElMessage.success('发货成功')
      deliverDialogVisible.value = false
      loadData()
    } else { ElMessage.error(res?.message || '发货失败') }
  } catch (e) { ElMessage.error('发货失败') }
  finally { deliverLoading.value = false }
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该订单？删除后不可恢复！', '提示', { type: 'warning' }).then(async () => {
    try {
      const res = await deleteOrder(row.id)
      if (res?.code === 200) { ElMessage.success('删除成功'); loadData() }
      else ElMessage.error(res?.message || '删除失败')
    } catch (e) { ElMessage.error('删除失败') }
  }).catch(() => {})
}

onMounted(() => { loadData() })
</script>

<style scoped>
.order-page { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

.deliver-dialog { padding: 8px 0; }
.dd-order-info {
  display: flex; justify-content: space-between; padding: 12px 16px;
  background: #f9fafb; border-radius: 8px; margin-bottom: 16px;
  font-size: 13px; color: #6b7280;
}
</style>
