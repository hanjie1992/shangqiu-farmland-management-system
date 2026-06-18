<script setup>
/**
 * 系统首页 / 仪表盘
 * 功能：欢迎横幅、统计卡片、图表展示、快捷操作、最近操作日志
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import {
  Crop, Box, Calendar, Warning, Plus, Search, ChatDotRound,
  ArrowRight, TrendCharts, User, DataBoard
} from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import * as echarts from 'echarts/core'
import { BarChart, PieChart, LineChart } from 'echarts/charts'
import {
  TitleComponent, TooltipComponent, LegendComponent,
  GridComponent, GraphicComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import request from '@/api/request'

// 注册 ECharts 组件
echarts.use([
  BarChart, PieChart, LineChart,
  TitleComponent, TooltipComponent, LegendComponent,
  GridComponent, GraphicComponent,
  CanvasRenderer
])

const router = useRouter()
const userStore = useUserStore()

// ==================== 欢迎信息 ====================
/** 获取当前日期 */
const currentDate = computed(() => {
  const now = new Date()
  const year = now.getFullYear()
  const month = now.getMonth() + 1
  const day = now.getDate()
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  const weekday = weekdays[now.getDay()]
  return `${year}年${month}月${day}日 星期${weekday}`
})

/** 时段问候语 */
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

// ==================== 统计数据 ====================
const loading = ref(false)

const stats = reactive({
  plotCount: 0,
  fertilizerCount: 0,
  planCount: 0,
  pestCount: 0
})

// ==================== 地块分布柱状图 ====================
const barChartOption = ref({})
const pieChartOption = ref({})
const lineChartOption = ref({})

// ==================== 最近操作日志 ====================
const recentLogs = ref([])
const logLoading = ref(false)

// ==================== 方法 ====================

/** 获取统计数据 */
const fetchStats = async () => {
  loading.value = true
  try {
    // 并行请求各模块统计数据
    const [plotRes, fertilizerRes, planRes, pestRes] = await Promise.allSettled([
      request.get('/farmland/plot/page', { params: { page: 1, size: 1 } }),
      request.get('/fertilizer/product/page', { params: { page: 1, size: 1 } }),
      request.get('/crop/plan/page', { params: { page: 1, size: 1 } }),
      request.get('/pest/monitor/page', { params: { page: 1, size: 1 } })
    ])

    stats.plotCount = plotRes.status === 'fulfilled' ? (plotRes.value.data?.totalElements || 0) : 0
    stats.fertilizerCount = fertilizerRes.status === 'fulfilled' ? (fertilizerRes.value.data?.totalElements || 0) : 0
    stats.planCount = planRes.status === 'fulfilled' ? (planRes.value.data?.totalElements || 0) : 0
    stats.pestCount = pestRes.status === 'fulfilled' ? (pestRes.value.data?.totalElements || 0) : 0
  } catch (error) {
    console.error('获取统计数据失败', error)
  } finally {
    loading.value = false
  }
}

/** 获取地块分布数据并配置柱状图 */
const fetchPlotDistribution = async () => {
  try {
    const res = await request.get('/farmland/plot/page', { params: { page: 1, size: 100 } })
    const plots = res.data?.content || []

    // 按区域统计地块数量
    const districtMap = {}
    plots.forEach(p => {
      const district = p.district || p.region || '未分类'
      districtMap[district] = (districtMap[district] || 0) + 1
    })

    const districts = Object.keys(districtMap)
    const counts = Object.values(districtMap)

    // 如果没有数据则使用模拟数据
    const xData = districts.length > 0 ? districts : ['梁园区', '睢阳区', '夏邑县', '虞城县', '柘城县', '宁陵县', '睢县', '民权县', '永城市']
    const yData = counts.length > 0 ? counts : [45, 38, 52, 41, 35, 29, 33, 48, 56]

    barChartOption.value = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      grid: {
        left: '3%',
        right: '8%',
        bottom: '3%',
        top: '12%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: xData,
        axisLabel: {
          rotate: 30,
          fontSize: 12
        },
        axisLine: {
          lineStyle: { color: '#dcdfe6' }
        },
        axisTick: { show: false }
      },
      yAxis: {
        type: 'value',
        name: '地块数量',
        nameTextStyle: { fontSize: 12, color: '#909399' },
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: {
          lineStyle: { color: '#f2f3f5', type: 'dashed' }
        }
      },
      series: [{
        name: '地块数量',
        type: 'bar',
        data: yData,
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#40916c' },
            { offset: 1, color: '#95d5b2' }
          ])
        },
        emphasis: {
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#2d6a4f' },
              { offset: 1, color: '#52b788' }
            ])
          }
        },
        barWidth: '50%'
      }]
    }
  } catch (error) {
    console.error('获取地块分布数据失败', error)
    // 使用模拟数据
    barChartOption.value = getMockBarOption()
  }
}

/** 获取作物类型分布饼图 */
const fetchCropDistribution = async () => {
  try {
    const res = await request.get('/crop/plan/page', { params: { page: 1, size: 100 } })
    const plans = res.data?.content || []

    const cropMap = {}
    plans.forEach(p => {
      const crop = p.cropName || p.cropType || '其他'
      cropMap[crop] = (cropMap[crop] || 0) + 1
    })

    const pieData = Object.entries(cropMap).map(([name, value]) => ({ name, value }))

    // 无数据时用模拟数据
    const finalData = pieData.length > 0
      ? pieData
      : [
          { name: '小麦', value: 35 },
          { name: '玉米', value: 28 },
          { name: '大豆', value: 15 },
          { name: '花生', value: 12 },
          { name: '蔬菜', value: 10 }
        ]

    pieChartOption.value = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: '5%',
        top: 'center',
        textStyle: { fontSize: 13, color: '#606266' }
      },
      color: ['#40916c', '#52b788', '#74c69d', '#95d5b2', '#b7e4c7', '#d8f3dc'],
      series: [{
        name: '作物类型',
        type: 'pie',
        radius: ['50%', '75%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 3
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          },
          scaleSize: 10
        },
        data: finalData
      }]
    }
  } catch (error) {
    console.error('获取作物分布数据失败', error)
    pieChartOption.value = getMockPieOption()
  }
}

/** 获取天气趋势折线图（模拟数据） */
const fetchWeatherTrend = () => {
  const days = ['6/8', '6/9', '6/10', '6/11', '6/12', '6/13', '6/14', '6/15', '6/16', '6/17', '6/18', '6/19', '6/20', '6/21']
  lineChartOption.value = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['最高温度', '最低温度', '降雨量'],
      bottom: 0,
      textStyle: { fontSize: 12, color: '#606266' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '14%',
      top: '8%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: days,
      axisLine: { lineStyle: { color: '#dcdfe6' } },
      axisTick: { show: false }
    },
    yAxis: [
      {
        type: 'value',
        name: '温度(°C)',
        min: 0,
        max: 40,
        interval: 10,
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { lineStyle: { color: '#f2f3f5', type: 'dashed' } }
      },
      {
        type: 'value',
        name: '降雨量(mm)',
        min: 0,
        max: 60,
        interval: 20,
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '最高温度',
        type: 'line',
        data: [30, 32, 34, 31, 33, 35, 36, 34, 32, 33, 31, 35, 33, 34],
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { color: '#e74c3c', width: 2.5 },
        itemStyle: { color: '#e74c3c' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(231, 76, 60, 0.25)' },
            { offset: 1, color: 'rgba(231, 76, 60, 0.02)' }
          ])
        }
      },
      {
        name: '最低温度',
        type: 'line',
        data: [20, 22, 24, 21, 23, 25, 26, 24, 22, 23, 21, 25, 23, 24],
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { color: '#3498db', width: 2.5 },
        itemStyle: { color: '#3498db' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(52, 152, 219, 0.25)' },
            { offset: 1, color: 'rgba(52, 152, 219, 0.02)' }
          ])
        }
      },
      {
        name: '降雨量',
        type: 'line',
        yAxisIndex: 1,
        data: [0, 5, 12, 0, 0, 3, 18, 0, 0, 8, 0, 0, 25, 0],
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { color: '#52b788', width: 2.5 },
        itemStyle: { color: '#52b788' }
      }
    ]
  }
}

/** 获取最近操作日志 */
const fetchRecentLogs = async () => {
  logLoading.value = true
  try {
    const res = await request.get('/system/log/page', { params: { page: 1, size: 10 } })
    recentLogs.value = res.data?.content || []
  } catch (error) {
    console.error('获取操作日志失败', error)
    recentLogs.value = []
  } finally {
    logLoading.value = false
  }
}

/** 模拟数据（备用） */
const getMockBarOption = () => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: '3%', right: '8%', bottom: '3%', top: '12%', containLabel: true },
  xAxis: {
    type: 'category',
    data: ['梁园区', '睢阳区', '夏邑县', '虞城县', '柘城县', '宁陵县', '睢县', '民权县', '永城市'],
    axisLabel: { rotate: 30, fontSize: 12 },
    axisLine: { lineStyle: { color: '#dcdfe6' } },
    axisTick: { show: false }
  },
  yAxis: {
    type: 'value',
    name: '地块数量',
    axisLine: { show: false },
    axisTick: { show: false },
    splitLine: { lineStyle: { color: '#f2f3f5', type: 'dashed' } }
  },
  series: [{
    name: '地块数量',
    type: 'bar',
    data: [45, 38, 52, 41, 35, 29, 33, 48, 56],
    itemStyle: {
      borderRadius: [6, 6, 0, 0],
      color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: '#40916c' },
        { offset: 1, color: '#95d5b2' }
      ])
    },
    barWidth: '50%'
  }]
})

const getMockPieOption = () => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { orient: 'vertical', right: '5%', top: 'center', textStyle: { fontSize: 13 } },
  color: ['#40916c', '#52b788', '#74c69d', '#95d5b2', '#b7e4c7'],
  series: [{
    name: '作物类型',
    type: 'pie',
    radius: ['50%', '75%'],
    center: ['40%', '50%'],
    itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 3 },
    label: { show: false },
    emphasis: { label: { show: true }, scaleSize: 10 },
    data: [
      { name: '小麦', value: 35 },
      { name: '玉米', value: 28 },
      { name: '大豆', value: 15 },
      { name: '花生', value: 12 },
      { name: '蔬菜', value: 10 }
    ]
  }]
})

/** 快捷操作 */
const quickActions = [
  { label: '新增地块', icon: Plus, color: '#40916c', bg: 'rgba(64, 145, 108, 0.1)', path: '/farmland/plot' },
  { label: '查询肥料', icon: Search, color: '#e67e22', bg: 'rgba(230, 126, 34, 0.1)', path: '/fertilizer/product' },
  { label: 'AI农技问答', icon: ChatDotRound, color: '#3498db', bg: 'rgba(52, 152, 219, 0.1)', path: '/ai/chat' }
]

const handleQuickAction = (path) => {
  router.push(path)
}

// ==================== 生命周期 ====================
onMounted(() => {
  fetchStats()
  fetchPlotDistribution()
  fetchCropDistribution()
  fetchWeatherTrend()
  fetchRecentLogs()
})
</script>

<template>
  <div class="dashboard-container">
    <!-- ==================== 欢迎横幅 ==================== -->
    <div class="welcome-banner">
      <div class="banner-content">
        <div class="banner-text">
          <h2 class="greeting">{{ greeting }}，{{ userStore.realName || userStore.username || '管理员' }}！</h2>
          <p class="date-text">{{ currentDate }}</p>
          <p class="subtitle-text">欢迎使用商丘市农业农村局智能农田管理系统，祝您工作愉快。</p>
        </div>
        <div class="banner-decoration">
          <el-icon :size="80"><DataBoard /></el-icon>
        </div>
      </div>
      <div class="banner-bg-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
      </div>
    </div>

    <!-- ==================== 统计卡片 ==================== -->
    <div class="stats-row" v-loading="loading">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #40916c, #52b788);">
          <el-icon :size="28"><Crop /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.plotCount }}</span>
          <span class="stat-label">地块总数</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #e67e22, #f39c12);">
          <el-icon :size="28"><Box /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.fertilizerCount }}</span>
          <span class="stat-label">肥料产品数</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #3498db, #5dade2);">
          <el-icon :size="28"><Calendar /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.planCount }}</span>
          <span class="stat-label">种植计划数</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #e74c3c, #ec7063);">
          <el-icon :size="28"><Warning /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pestCount }}</span>
          <span class="stat-label">病虫害记录数</span>
        </div>
      </div>
    </div>

    <!-- ==================== 图表第一行 ==================== -->
    <div class="chart-row">
      <!-- 地块分布柱状图 -->
      <div class="chart-card chart-card-wide">
        <div class="chart-header">
          <h3 class="chart-title">
            <el-icon :size="18"><TrendCharts /></el-icon>
            地块分布统计
          </h3>
        </div>
        <div class="chart-body">
          <v-chart :option="barChartOption" autoresize style="height: 340px;" />
        </div>
      </div>

      <!-- 作物类型分布饼图 -->
      <div class="chart-card chart-card-narrow">
        <div class="chart-header">
          <h3 class="chart-title">
            <el-icon :size="18"><Crop /></el-icon>
            作物类型分布
          </h3>
        </div>
        <div class="chart-body">
          <v-chart :option="pieChartOption" autoresize style="height: 340px;" />
        </div>
      </div>
    </div>

    <!-- ==================== 图表第二行 ==================== -->
    <div class="chart-row">
      <!-- 天气趋势折线图 -->
      <div class="chart-card chart-card-wide">
        <div class="chart-header">
          <h3 class="chart-title">
            <el-icon :size="18"><TrendCharts /></el-icon>
            本月天气趋势（商丘市）
          </h3>
        </div>
        <div class="chart-body">
          <v-chart :option="lineChartOption" autoresize style="height: 340px;" />
        </div>
      </div>

      <!-- 最近操作日志 -->
      <div class="chart-card chart-card-narrow" v-loading="logLoading">
        <div class="chart-header">
          <h3 class="chart-title">
            <el-icon :size="18"><User /></el-icon>
            最近操作日志
          </h3>
          <el-button type="primary" link size="small" @click="router.push('/system/log')">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div class="log-list">
          <div
            v-for="log in recentLogs"
            :key="log.id"
            class="log-item"
          >
            <div class="log-avatar">
              <el-avatar :size="32" icon="UserFilled" style="background: #d5f5e3;" />
            </div>
            <div class="log-content">
              <div class="log-title">
                <span class="log-operator">{{ log.operator }}</span>
                <el-tag size="small" type="info">{{ log.module }}</el-tag>
              </div>
              <div class="log-meta">
                <span>{{ log.operation }}</span>
                <span class="log-dot">&#183;</span>
                <span>{{ log.createTime }}</span>
              </div>
            </div>
          </div>
          <el-empty v-if="recentLogs.length === 0" description="暂无操作日志" :image-size="80" />
        </div>
      </div>
    </div>

    <!-- ==================== 快捷操作 ==================== -->
    <div class="quick-actions-row">
      <div
        v-for="action in quickActions"
        :key="action.label"
        class="quick-action-card"
        :style="{ '--action-color': action.color, '--action-bg': action.bg }"
        @click="handleQuickAction(action.path)"
      >
        <div class="action-icon">
          <el-icon :size="24" :color="action.color"><component :is="action.icon" /></el-icon>
        </div>
        <span class="action-label">{{ action.label }}</span>
        <el-icon :size="16" class="action-arrow"><ArrowRight /></el-icon>
      </div>
    </div>
  </div>
</template>

<style scoped>
.dashboard-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding-bottom: 24px;
}

/* ==================== 欢迎横幅 ==================== */
.welcome-banner {
  position: relative;
  background: linear-gradient(135deg, #1b4332 0%, #2d6a4f 50%, #40916c 100%);
  border-radius: 16px;
  padding: 32px 40px;
  overflow: hidden;
  color: #ffffff;
}

.banner-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 1;
}

.banner-text {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.greeting {
  font-size: 26px;
  font-weight: 700;
  margin: 0;
  color: #ffffff;
}

.date-text {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0;
}

.subtitle-text {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.65);
  margin: 0;
  margin-top: 4px;
}

.banner-decoration {
  opacity: 0.3;
}

.banner-bg-shapes .shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
}

.shape-1 {
  width: 200px;
  height: 200px;
  top: -60px;
  right: 60px;
}

.shape-2 {
  width: 120px;
  height: 120px;
  bottom: -30px;
  right: 200px;
}

.shape-3 {
  width: 80px;
  height: 80px;
  top: 20px;
  left: 40%;
}

/* ==================== 统计卡片行 ==================== */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  background: #ffffff;
  border-radius: 14px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 18px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: default;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #2d3436;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

/* ==================== 图表行 ==================== */
.chart-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16px;
}

.chart-card {
  background: #ffffff;
  border-radius: 14px;
  padding: 20px 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f2f5;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #2d3436;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.chart-body {
  width: 100%;
}

/* ==================== 操作日志列表 ==================== */
.log-list {
  max-height: 340px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.log-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
}

.log-item:last-child {
  border-bottom: none;
}

.log-avatar {
  flex-shrink: 0;
}

.log-content {
  flex: 1;
  min-width: 0;
}

.log-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.log-operator {
  font-size: 14px;
  font-weight: 500;
  color: #2d3436;
}

.log-meta {
  font-size: 12px;
  color: #909399;
}

.log-dot {
  margin: 0 6px;
}

/* ==================== 快捷操作 ==================== */
.quick-actions-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.quick-action-card {
  background: #ffffff;
  border-radius: 14px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid transparent;
}

.quick-action-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  border-color: var(--action-color, #2d6a4f);
}

.action-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: var(--action-bg, rgba(45, 106, 79, 0.1));
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.action-label {
  flex: 1;
  font-size: 15px;
  font-weight: 500;
  color: #2d3436;
}

.action-arrow {
  color: #c0c4cc;
  transition: transform 0.3s;
}

.quick-action-card:hover .action-arrow {
  transform: translateX(4px);
  color: var(--action-color, #2d6a4f);
}

/* ==================== 响应式 ==================== */
@media (max-width: 1200px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }

  .chart-row {
    grid-template-columns: 1fr;
  }

  .quick-actions-row {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: 1fr;
  }

  .quick-actions-row {
    grid-template-columns: 1fr;
  }

  .welcome-banner {
    padding: 24px 20px;
  }

  .greeting {
    font-size: 20px;
  }
}
</style>
