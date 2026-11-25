<template>
  <!-- 后台管理首页仪表盘 -->
  <div class="dashboard">
    <!-- 顶部统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon" style="background: rgba(37, 99, 235, 0.1)">
          <el-icon :size="28" color="#2563eb"><User /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.userCount || 0 }}</div>
          <div class="stat-label">用户总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: rgba(16, 185, 129, 0.1)">
          <el-icon :size="28" color="#10b981"><Goods /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.productCount || 0 }}</div>
          <div class="stat-label">商品总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: rgba(6, 182, 212, 0.1)">
          <el-icon :size="28" color="#06b6d4"><List /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.orderCount || 0 }}</div>
          <div class="stat-label">订单总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: rgba(239, 68, 68, 0.1)">
          <el-icon :size="28" color="#ef4444"><Money /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">¥{{ stats.totalSales || '0.00' }}</div>
          <div class="stat-label">销售总额</div>
        </div>
      </div>
    </div>

    <!-- 中间行：三个图表 -->
    <div class="chart-row chart-row-3">
      <div class="chart-card">
        <div class="chart-title">近7天销售额趋势</div>
        <div ref="salesChartRef" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">近7天订单数量</div>
        <div ref="orderChartRef" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">近7天用户注册</div>
        <div ref="userChartRef" class="chart-container"></div>
      </div>
    </div>

    <!-- 底部行：三个图表 -->
    <div class="chart-row chart-row-3">
      <div class="chart-card">
        <div class="chart-title">商品分类销量分布</div>
        <div ref="categoryChartRef" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">热销商品 TOP5</div>
        <div ref="topChartRef" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">订单状态分布</div>
        <div ref="statusChartRef" class="chart-container"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { getStatistics } from '@/api/dashboard'
import * as echarts from 'echarts'

// 全局色板：蓝色系、绿色系、青色系，不含紫色和橙色
const colorPalette = ['#2563eb', '#10b981', '#06b6d4', '#3b82f6', '#14b8a6', '#0ea5e9', '#059669']

// 统计数据
const stats = ref({})

// 图表 DOM 引用
const salesChartRef = ref(null)
const orderChartRef = ref(null)
const userChartRef = ref(null)
const categoryChartRef = ref(null)
const topChartRef = ref(null)
const statusChartRef = ref(null)

// ECharts 实例集合，用于 resize 和销毁
const chartInstances = []

/** 初始化折线图：近7天销售额 */
function initSalesChart(data) {
  const chart = echarts.init(salesChartRef.value)
  chartInstances.push(chart)
  chart.setOption({
    tooltip: { trigger: 'axis', formatter: '{b}<br/>销售额: ¥{c}' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: (data.days || []),
      axisLabel: { fontSize: 11, color: '#6b7280' },
      axisLine: { lineStyle: { color: '#e5e7eb' } }
    },
    yAxis: {
      type: 'value',
      axisLabel: { fontSize: 11, color: '#6b7280' },
      splitLine: { lineStyle: { color: '#f3f4f6' } }
    },
    series: [{
      type: 'line',
      data: data.salesData || [],
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: { color: '#2563eb', width: 2.5 },
      itemStyle: { color: '#2563eb' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(37, 99, 235, 0.25)' },
          { offset: 1, color: 'rgba(37, 99, 235, 0.02)' }
        ])
      }
    }]
  })
}

/** 初始化柱状图：近7天用户注册 */
function initUserChart(data) {
  const chart = echarts.init(userChartRef.value)
  chartInstances.push(chart)
  chart.setOption({
    tooltip: { trigger: 'axis', formatter: '{b}<br/>注册数: {c}' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: data.userDays || data.days || [],
      axisLabel: { fontSize: 11, color: '#6b7280' },
      axisLine: { lineStyle: { color: '#e5e7eb' } }
    },
    yAxis: {
      type: 'value',
      axisLabel: { fontSize: 11, color: '#6b7280' },
      splitLine: { lineStyle: { color: '#f3f4f6' } }
    },
    series: [{
      type: 'bar',
      data: data.userData || [],
      barWidth: '40%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#14b8a6' },
          { offset: 1, color: '#0d9488' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
}

/** 初始化柱状图：近7天订单数量 */
function initOrderChart(data) {
  const chart = echarts.init(orderChartRef.value)
  chartInstances.push(chart)
  chart.setOption({
    tooltip: { trigger: 'axis', formatter: '{b}<br/>订单数: {c}' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: data.days || [],
      axisLabel: { fontSize: 11, color: '#6b7280' },
      axisLine: { lineStyle: { color: '#e5e7eb' } }
    },
    yAxis: {
      type: 'value',
      axisLabel: { fontSize: 11, color: '#6b7280' },
      splitLine: { lineStyle: { color: '#f3f4f6' } }
    },
    series: [{
      type: 'bar',
      data: data.orderData || [],
      barWidth: '40%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#06b6d4' },
          { offset: 1, color: '#0ea5e9' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
}

/** 初始化饼图：商品分类销量 */
function initCategoryChart(data) {
  const chart = echarts.init(categoryChartRef.value)
  chartInstances.push(chart)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    color: colorPalette,
    legend: {
      orient: 'vertical',
      right: 8,
      top: 'center',
      textStyle: { fontSize: 11, color: '#6b7280' },
      itemWidth: 10,
      itemHeight: 10
    },
    series: [{
      type: 'pie',
      radius: ['0%', '65%'],
      center: ['40%', '50%'],
      data: data.categoryData || [],
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 13, fontWeight: 'bold' },
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.15)' }
      }
    }]
  })
}

/** 初始化横向柱状图：热销商品 TOP5 */
function initTopChart(data) {
  const chart = echarts.init(topChartRef.value)
  chartInstances.push(chart)
  const topData = data.topProducts || []
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 90, right: 30, top: 10, bottom: 20 },
    xAxis: {
      type: 'value',
      axisLabel: { fontSize: 11, color: '#6b7280' },
      splitLine: { lineStyle: { color: '#f3f4f6' } }
    },
    yAxis: {
      type: 'category',
      data: topData.map(d => d.name),
      inverse: true,
      axisLabel: {
        fontSize: 11,
        color: '#374151',
        width: 75,
        overflow: 'truncate'
      },
      axisLine: { lineStyle: { color: '#e5e7eb' } }
    },
    series: [{
      type: 'bar',
      data: topData.map(d => d.value),
      barWidth: '50%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#10b981' },
          { offset: 1, color: '#14b8a6' }
        ]),
        borderRadius: [0, 4, 4, 0]
      }
    }]
  })
}

/** 初始化环形图：订单状态分布 */
function initStatusChart(data) {
  const chart = echarts.init(statusChartRef.value)
  chartInstances.push(chart)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    color: ['#2563eb', '#10b981', '#06b6d4', '#3b82f6', '#14b8a6', '#64748b'],
    legend: {
      orient: 'vertical',
      right: 8,
      top: 'center',
      textStyle: { fontSize: 11, color: '#6b7280' },
      itemWidth: 10,
      itemHeight: 10
    },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['40%', '50%'],
      data: data.statusData || [],
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 13, fontWeight: 'bold' },
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.15)' }
      }
    }]
  })
}

/** 加载仪表盘统计数据并渲染图表 */
async function loadData() {
  try {
    const res = await getStatistics()
    const raw = res.data || {}
    stats.value = {
      userCount: raw.userCount || 0,
      productCount: raw.productCount || 0,
      orderCount: raw.orderCount || 0,
      totalSales: raw.totalAmount?.totalAmount || '0.00'
    }
    const recentSales = raw.recentSales || []
    const recentOrders = raw.recentOrders || []
    const userGrowth = raw.userGrowth || []
    const chartData = {
      days: recentSales.map(item => item.date),
      salesData: recentSales.map(item => item.amount),
      orderData: recentOrders.map(item => item.count),
      userDays: userGrowth.map(item => item.date),
      userData: userGrowth.map(item => item.count),
      categoryData: (raw.categorySales || []).map(item => ({ name: item.name, value: item.value })),
      topProducts: (raw.topProducts || []).map(item => ({ name: item.name, value: item.value })),
      statusData: (raw.orderStatus || []).map(item => {
        const statusMap = { 0: '待付款', 1: '已付款', 2: '已发货', 3: '已完成', 4: '已取消' }
        return { name: statusMap[item.name] || '未知', value: item.value }
      })
    }
    await nextTick()
    initSalesChart(chartData)
    initOrderChart(chartData)
    initUserChart(chartData)
    initCategoryChart(chartData)
    initTopChart(chartData)
    initStatusChart(chartData)
  } catch (e) {
    console.error('仪表盘数据加载失败', e)
  }
}

/** 窗口大小变化时自适应图表 */
function handleResize() {
  chartInstances.forEach(chart => chart && chart.resize())
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(chart => chart && chart.dispose())
})
</script>

<style scoped>
/* 仪表盘整体布局：一屏展示 */
.dashboard {
  height: calc(100vh - 60px - 32px);
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow: hidden;
}

/* 统计卡片行 */
.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  flex-shrink: 0;
}
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid #f0f0f0;
}
.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1.2;
}
.stat-label {
  font-size: 13px;
  color: #9ca3af;
}

/* 图表行通用样式 */
.chart-row {
  display: grid;
  gap: 12px;
  flex: 1;
  min-height: 0;
}
.chart-row-2 {
  grid-template-columns: 1fr 1fr;
}
.chart-row-3 {
  grid-template-columns: 1fr 1fr 1fr;
}
.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 12px 14px 8px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid #f0f0f0;
  min-height: 0;
}
.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 6px;
  flex-shrink: 0;
}
.chart-container {
  flex: 1;
  min-height: 0;
  width: 100%;
}
</style>
