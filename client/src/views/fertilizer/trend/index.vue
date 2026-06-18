<script setup>
/**
 * 趋势分析页面
 * 功能：年度登记趋势、省份排名、即将到期产品列表
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { LineChart, BarChart } from 'echarts/charts'
import {
  TitleComponent, TooltipComponent, LegendComponent, GridComponent, DataZoomComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import request from '@/api/request'

// 注册 ECharts 组件
use([
  LineChart, BarChart,
  TitleComponent, TooltipComponent, LegendComponent, GridComponent, DataZoomComponent,
  CanvasRenderer
])

// ==================== 响应式数据 ====================
const loading = ref(true)

// 统计数据
const stats = reactive({
  annualRegistrations: 0,
  validProducts: 0,
  expiringSoon: 0,
  provinceCount: 0
})

// 年度登记趋势
const trendData = ref([])
const trendType = ref('total') // total / by-type
const trendOption = ref({})

// 省份排名
const provinceRanking = ref([])
const provinceOption = ref({})

// 即将到期产品
const expiringProducts = ref([])
const expiringLoading = ref(false)

// ==================== 数据加载 ====================
/** 加载统计数据 */
const fetchStats = async () => {
  try {
    const res = await request.get('/fertilizer/trend/validity')
    const data = res.data || {}
    Object.assign(stats, {
      annualRegistrations: data.annualRegistrations || data.thisYearCount || 0,
      validProducts: data.validProducts || data.validCount || 0,
      expiringSoon: data.expiringSoon || data.expiringCount || 0,
      provinceCount: data.provinceCount || data.provinces || 0
    })
  } catch (error) {
    ElMessage.error('获取统计数据失败')
  }
}

/** 加载年度趋势 */
const fetchTrend = async () => {
  try {
    const res = await request.get('/fertilizer/trend/annual', {
      params: {
        startYear: new Date().getFullYear() - 15,
        endYear: new Date().getFullYear()
      }
    })
    trendData.value = res.data || []
    buildTrendChart(trendData.value)
  } catch (error) {
    ElMessage.error('获取年度趋势数据失败')
  }
}

/** 加载省份排名 */
const fetchProvinceRanking = async () => {
  try {
    const res = await request.get('/fertilizer/trend/province-ranking')
    provinceRanking.value = res.data || []
    buildProvinceChart(provinceRanking.value)
  } catch (error) {
    ElMessage.error('获取省份排名数据失败')
  }
}

/** 加载即将到期产品 */
const fetchExpiringProducts = async () => {
  expiringLoading.value = true
  try {
    const res = await request.get('/fertilizer/trend/validity')
    expiringProducts.value = res.data?.expiringProducts || res.data?.expiringList || []
  } catch (error) {
    ElMessage.error('获取到期产品列表失败')
  } finally {
    expiringLoading.value = false
  }
}

// ==================== 图表构建 ====================
/** 构建年度登记趋势折线图 */
const buildTrendChart = (data) => {
  // 处理数据格式
  // data可能是: [{year, total, 粉剂, 颗粒, ...}] 或 [{year, count}]
  let years = []
  let totals = []
  const typeSeries = {}

  if (data.length > 0) {
    years = data.map(d => d.year || d.x || '')
    totals = data.map(d => d.total || d.count || d.value || 0)

    // 检测是否有分类数据
    const sample = data[0]
    const typeFields = Object.keys(sample).filter(k =>
      !['year', 'total', 'count', 'value', 'x'].includes(k) && typeof sample[k] === 'number'
    )
    typeFields.forEach(field => {
      typeSeries[field] = data.map(d => d[field] || 0)
    })
  }

  const series = []
  if (trendType.value === 'total') {
    series.push({
      name: '登记总数',
      type: 'line',
      data: totals,
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: {
        width: 3,
        color: '#2d6a4f'
      },
      itemStyle: {
        color: '#2d6a4f'
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(45,106,79,0.3)' },
            { offset: 1, color: 'rgba(45,106,79,0.02)' }
          ]
        }
      }
    })
  } else {
    const colors = ['#2d6a4f', '#52b788', '#d4a373', '#457b9d', '#e9c46a', '#e76f51']
    Object.entries(typeSeries).forEach(([name, values], idx) => {
      series.push({
        name: name,
        type: 'line',
        data: values,
        smooth: true,
        lineStyle: { width: 2, color: colors[idx % colors.length] },
        itemStyle: { color: colors[idx % colors.length] }
      })
    })
  }

  trendOption.value = {
    tooltip: { trigger: 'axis' },
    legend: {
      data: series.map(s => s.name),
      bottom: 0,
      textStyle: { color: '#636e72', fontSize: 12 }
    },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: years,
      axisLabel: { color: '#636e72', fontSize: 12 },
      boundaryGap: false
    },
    yAxis: {
      type: 'value',
      name: '登记数量',
      nameTextStyle: { color: '#636e72' }
    },
    series: series
  }
}

/** 构建省份排名横向柱状图 */
const buildProvinceChart = (data) => {
  // 只取 TOP 10
  const top10 = data.slice(0, 10)
  const provinces = top10.map(d => d.province || d.name || d.label || '')
  const values = top10.map(d => d.count || d.value || 0)

  provinceOption.value = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '8%',
      bottom: '3%',
      top: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      name: '产品数量',
      nameTextStyle: { color: '#636e72' }
    },
    yAxis: {
      type: 'category',
      data: provinces.reverse(),
      axisLabel: { color: '#636e72', fontSize: 13 },
      inverse: true
    },
    series: [
      {
        name: '产品数量',
        type: 'bar',
        data: values.reverse(),
        barWidth: '55%',
        label: {
          show: true,
          position: 'right',
          color: '#2d6a4f',
          fontSize: 12,
          fontWeight: 'bold'
        },
        itemStyle: {
          borderRadius: [0, 6, 6, 0],
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 1, y2: 0,
            colorStops: [
              { offset: 0, color: '#2d6a4f' },
              { offset: 1, color: '#52b788' }
            ]
          }
        }
      }
    ]
  }
}

// ==================== 类型切换 ====================
const handleTrendTypeChange = () => {
  buildTrendChart(trendData.value)
}

// ==================== 辅助函数 ====================
/** 距离到期天数 */
const getDaysRemaining = (expireDate) => {
  if (!expireDate) return 999
  const now = new Date()
  const expire = new Date(expireDate)
  const diff = Math.ceil((expire - now) / (1000 * 60 * 60 * 24))
  return diff
}

/** 到期状态标签 */
const getExpireTagType = (days) => {
  if (days < 0) return 'danger'
  if (days < 30) return 'warning'
  return 'info'
}

/** 到期状态文字 */
const getExpireLabel = (days) => {
  if (days < 0) return '已过期'
  if (days === 0) return '今日到期'
  if (days < 30) return `${days}天后到期`
  return `${days}天后到期`
}

// ==================== 生命周期 ====================
onMounted(async () => {
  loading.value = true
  await Promise.all([
    fetchStats(),
    fetchTrend(),
    fetchProvinceRanking(),
    fetchExpiringProducts()
  ]).catch(() => {
    ElMessage.error('部分数据加载失败')
  })
  loading.value = false
})
</script>

<template>
  <div class="page-container" v-loading="loading">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2 class="page-title">趋势分析</h2>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(45,106,79,0.1); color: #2d6a4f">
            <el-icon :size="28"><DocumentAdd /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ stats.annualRegistrations }}</div>
            <div class="stat-label">本年登记数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(64,145,108,0.1); color: #40916c">
            <el-icon :size="28"><Select /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ stats.validProducts }}</div>
            <div class="stat-label">有效期内产品数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(233,196,106,0.15); color: #e9c46a">
            <el-icon :size="28"><Clock /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ stats.expiringSoon }}</div>
            <div class="stat-label">即将到期数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(69,123,157,0.1); color: #457b9d">
            <el-icon :size="28"><LocationFilled /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ stats.provinceCount }}</div>
            <div class="stat-label">覆盖省份数</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- Row 1: 年度登记趋势折线图 -->
    <div class="search-card chart-card">
      <div class="chart-header">
        <h3 class="chart-title">年度登记趋势</h3>
        <el-radio-group v-model="trendType" size="small" @change="handleTrendTypeChange">
          <el-radio-button value="total">总量</el-radio-button>
          <el-radio-button value="by-type">按产品类型</el-radio-button>
        </el-radio-group>
      </div>
      <v-chart
        v-if="trendData.length > 0"
        :option="trendOption"
        style="height: 360px"
        autoresize
      />
      <el-empty v-else description="暂无趋势数据" :image-size="80" />
    </div>

    <!-- Row 2: 省份排名横向柱状图 -->
    <div class="search-card chart-card">
      <div class="chart-header">
        <h3 class="chart-title">省份排名 TOP 10</h3>
        <el-tag type="success" effect="plain" size="small">
          共 {{ provinceRanking.length }} 个省份
        </el-tag>
      </div>
      <v-chart
        v-if="provinceRanking.length > 0"
        :option="provinceOption"
        style="height: 380px"
        autoresize
      />
      <el-empty v-else description="暂无省份排名数据" :image-size="80" />
    </div>

    <!-- Row 3: 即将到期产品列表 -->
    <div class="table-card">
      <div class="chart-header">
        <h3 class="chart-title">即将到期产品列表</h3>
        <el-tag type="warning" effect="plain" size="small">
          3个月内到期
        </el-tag>
      </div>
      <el-table
        v-loading="expiringLoading"
        :data="expiringProducts"
        border
        stripe
        style="width: 100%"
        :default-sort="{ prop: 'validDate', order: 'ascending' }"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column prop="companyName" label="企业名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="productName" label="产品名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="productForm" label="产品形态" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ row.productForm || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="registrationNo" label="登记证号" width="160" show-overflow-tooltip />
        <el-table-column prop="validDate" label="有效期" width="120" align="center" sortable />
        <el-table-column label="到期状态" width="140" align="center">
          <template #default="{ row }">
            <el-tag
              :type="getExpireTagType(getDaysRemaining(row.validDate))"
              effect="plain"
              size="small"
            >
              {{ getExpireLabel(getDaysRemaining(row.validDate)) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="province" label="省份" width="80" align="center" />
        <template #empty>
          <el-empty description="暂无即将到期的产品" :image-size="80" />
        </template>
      </el-table>
      <!-- 无分页（一次性展示即可） -->
      <div v-if="expiringProducts.length > 0" class="expiring-summary">
        共 <strong style="color: var(--danger-color)">{{ expiringProducts.length }}</strong> 个产品即将在3个月内到期，请及时关注续证事宜。
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
// 统计行间距
.stat-row {
  margin-bottom: 16px;
}

// 图表卡片
.chart-card {
  min-height: 360px;
  margin-bottom: 16px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

// 到期摘要
.expiring-summary {
  text-align: right;
  margin-top: 12px;
  font-size: 13px;
  color: var(--text-secondary);
}
</style>
