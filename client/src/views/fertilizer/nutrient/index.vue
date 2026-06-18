<script setup>
/**
 * 养分分析页面（只读分析页）
 * 功能：养分分布统计、复混肥料分组、有机肥料交叉分组、聚类分析
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart, BarChart, RadarChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import request from '@/api/request'

// 注册 ECharts 组件
use([
  PieChart, BarChart, RadarChart,
  TitleComponent, TooltipComponent, LegendComponent, GridComponent,
  CanvasRenderer
])

// ==================== 响应式数据 ====================
const loading = ref(true)

// 统计数据
const statistics = reactive({
  totalProducts: 0,
  compoundFertilizerCount: 0,
  organicFertilizerCount: 0,
  avgInorganicNutrient: 0
})

// 产品形态分布数据 (饼图)
const pieData = ref([])
const pieOption = ref({})

// 复混肥料10分组柱状图数据
const compoundBarData = ref([])
const compoundBarOption = ref({})

// 有机肥料交叉分组热力图数据
const organicHeatmapData = ref([])
const organicHeatmapOption = ref({})

// 聚类雷达图数据
const clusterRadarData = ref([])
const clusterRadarOption = ref({})

// 聚类分析表格数据
const clusterTableData = ref([])
const clusterTableLoading = ref(false)

// ==================== 数据加载 ====================
/** 获取养分统计数据 */
const fetchStatistics = async () => {
  try {
    const res = await request.get('/fertilizer/nutrient/statistics')
    const data = res.data
    Object.assign(statistics, {
      totalProducts: data.totalProducts || 0,
      compoundFertilizerCount: data.compoundFertilizerCount || 0,
      organicFertilizerCount: data.organicFertilizerCount || 0,
      avgInorganicNutrient: data.avgInorganicNutrient || 0
    })
  } catch (error) {
    ElMessage.error('获取统计概览失败')
  }
}

/** 获取产品形态分布 */
const fetchDistribution = async () => {
  try {
    const res = await request.get('/fertilizer/nutrient/distribution')
    pieData.value = res.data || []
    buildPieChart(pieData.value)
  } catch (error) {
    ElMessage.error('获取形态分布数据失败')
  }
}

/** 获取复混肥料分组数据 */
const fetchCompoundGroups = async () => {
  try {
    const res = await request.get('/fertilizer/nutrient/compound-groups')
    compoundBarData.value = res.data || []
    buildCompoundBarChart(compoundBarData.value)
  } catch (error) {
    ElMessage.error('获取复混肥料分组数据失败')
  }
}

/** 获取有机肥料交叉分组数据 */
const fetchOrganicGroups = async () => {
  try {
    const res = await request.get('/fertilizer/nutrient/organic-groups')
    organicHeatmapData.value = res.data || []
    buildHeatmapGrid(organicHeatmapData.value)
  } catch (error) {
    ElMessage.error('获取有机肥料分组数据失败')
  }
}

/** 获取聚类分析数据 */
const fetchClusters = async () => {
  clusterTableLoading.value = true
  try {
    const res = await request.get('/fertilizer/nutrient/clusters')
    const data = res.data || []
    clusterTableData.value = data
    buildRadarChart(data)
  } catch (error) {
    ElMessage.error('获取聚类数据失败')
  } finally {
    clusterTableLoading.value = false
  }
}

// ==================== 图表构建 ====================
/** 构建产品形态分布饼图 */
const buildPieChart = (data) => {
  const greenPalette = ['#40916c', '#52b788', '#95d5b2', '#b7e4c7', '#d8f3dc', '#74c69d']
  pieOption.value = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: 0,
      textStyle: { color: '#636e72', fontSize: 12 }
    },
    color: greenPalette,
    series: [
      {
        name: '产品形态分布',
        type: 'pie',
        radius: ['45%', '72%'],
        center: ['50%', '48%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 6,
          borderColor: '#fff',
          borderWidth: 3
        },
        label: {
          show: true,
          formatter: '{b}\n{d}%',
          fontSize: 11
        },
        emphasis: {
          label: { fontSize: 16, fontWeight: 'bold' },
          scaleSize: 10
        },
        data: data.map((item, idx) => ({
          value: item.value || item.count,
          name: item.name || item.label
        }))
      }
    ]
  }
}

/** 构建复混肥料10分组柱状图 */
const buildCompoundBarChart = (data) => {
  const categories = data.map(d => d.groupName || d.label || d.group || '')
  const values = data.map(d => d.count || d.value || 0)
  compoundBarOption.value = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: categories,
      axisLabel: {
        rotate: 30,
        fontSize: 11,
        color: '#636e72'
      },
      axisTick: { alignWithLabel: true }
    },
    yAxis: {
      type: 'value',
      name: '产品数量',
      nameTextStyle: { color: '#636e72', fontSize: 12 }
    },
    series: [
      {
        name: '产品数量',
        type: 'bar',
        barWidth: '55%',
        data: values,
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#52b788' },
              { offset: 1, color: '#2d6a4f' }
            ]
          }
        },
        label: {
          show: true,
          position: 'top',
          color: '#2d6a4f',
          fontSize: 11,
          fontWeight: 'bold'
        }
      }
    ]
  }
}

/** 构建有机肥料交叉分组热力图网格（用表格+颜色深浅模拟） */
const buildHeatmapGrid = (data) => {
  // 用heatmap-like的grid模拟；配合下方template渲染表格
  organicHeatmapOption.value = {}
}

/** 构建聚类雷达图 */
const buildRadarChart = (data) => {
  if (!data || data.length === 0) return
  const indicator = [
    { name: '平均N%', max: computeMax(data, 'avgN') },
    { name: '平均P%', max: computeMax(data, 'avgP') },
    { name: '平均K%', max: computeMax(data, 'avgK') },
    { name: '数量规模', max: computeMax(data, 'count') }
  ]
  const greenShades = ['rgba(45,106,79,0.5)', 'rgba(64,145,108,0.5)', 'rgba(82,183,136,0.5)', 'rgba(116,198,157,0.5)']
  const seriesData = data.map((item, idx) => ({
    name: item.clusterLabel || `聚类${idx + 1}`,
    value: [item.avgN || 0, item.avgP || 0, item.avgK || 0, item.count || 0],
    areaStyle: { color: greenShades[idx % greenShades.length] },
    lineStyle: { color: greenShades[idx % greenShades.length].replace('0.5', '1') },
    itemStyle: { color: greenShades[idx % greenShades.length].replace('0.5', '1') }
  }))
  clusterRadarOption.value = {
    tooltip: { trigger: 'item' },
    legend: {
      bottom: 0,
      textStyle: { color: '#636e72', fontSize: 11 }
    },
    radar: {
      indicator: indicator,
      shape: 'polygon',
      center: ['50%', '50%'],
      radius: '68%'
    },
    series: [
      {
        type: 'radar',
        data: seriesData
      }
    ]
  }
}

/** 辅助：计算雷达图最大值 */
const computeMax = (data, key) => {
  const vals = data.map(d => d[key] || 0)
  const max = Math.max(...vals, 1)
  return Math.ceil(max * 1.2)
}

// ==================== 生命周期 ====================
onMounted(async () => {
  loading.value = true
  // 并行加载所有数据
  await Promise.all([
    fetchStatistics(),
    fetchDistribution(),
    fetchCompoundGroups(),
    fetchOrganicGroups(),
    fetchClusters()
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
      <h2 class="page-title">养分分析</h2>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(45,106,79,0.1); color: #2d6a4f">
            <el-icon :size="28"><Box /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ statistics.totalProducts }}</div>
            <div class="stat-label">总产品数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(64,145,108,0.1); color: #40916c">
            <el-icon :size="28"><List /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ statistics.compoundFertilizerCount }}</div>
            <div class="stat-label">复混肥料数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(82,183,136,0.1); color: #52b788">
            <el-icon :size="28"><Collection /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ statistics.organicFertilizerCount }}</div>
            <div class="stat-label">有机肥料数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(212,163,115,0.1); color: #d4a373">
            <el-icon :size="28"><TrendCharts /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ statistics.avgInorganicNutrient?.toFixed(1) }}%</div>
            <div class="stat-label">平均总无机养分%</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- Row 1: 饼图 + 柱状图 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="10">
        <div class="search-card chart-card">
          <h3 class="chart-title">产品形态分布</h3>
          <v-chart
            v-if="pieData.length > 0"
            :option="pieOption"
            style="height: 340px"
            autoresize
          />
          <el-empty v-else description="暂无数据" :image-size="80" />
        </div>
      </el-col>
      <el-col :span="14">
        <div class="search-card chart-card">
          <h3 class="chart-title">复混肥料10分组柱状图</h3>
          <v-chart
            v-if="compoundBarData.length > 0"
            :option="compoundBarOption"
            style="height: 340px"
            autoresize
          />
          <el-empty v-else description="暂无数据" :image-size="80" />
        </div>
      </el-col>
    </el-row>

    <!-- Row 2: 热力图网格 + 雷达图 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="search-card chart-card">
          <h3 class="chart-title">有机肥料交叉分组热力图</h3>
          <div class="heatmap-container" v-if="organicHeatmapData.length > 0">
            <table class="heatmap-table">
              <thead>
                <tr>
                  <th>分组</th>
                  <th>产品数</th>
                  <th>平均有机质%</th>
                  <th>平均总氮%</th>
                  <th>热力值</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="(item, index) in organicHeatmapData"
                  :key="index"
                  :style="{
                    background: `rgba(64, 145, 108, ${0.08 + (item.heatValue || item.count || 1) / 50 * 0.7})`
                  }"
                >
                  <td>{{ item.groupName || item.label || `分组${index + 1}` }}</td>
                  <td class="text-center">{{ item.count || 0 }}</td>
                  <td class="text-center">{{ item.avgOrganicMatter?.toFixed(1) || '-' }}%</td>
                  <td class="text-center">{{ item.avgNitrogen?.toFixed(1) || '-' }}%</td>
                  <td class="text-center">
                    <div
                      class="heat-cell"
                      :style="{
                        width: `${Math.min((item.heatValue || item.count || 1) / 60 * 100, 100)}%`,
                        background: `rgba(45, 106, 79, ${0.3 + (item.heatValue || item.count || 1) / 60 * 0.7})`
                      }"
                    >
                      {{ item.heatValue || item.count || 0 }}
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-empty v-else description="暂无有机肥料数据" :image-size="80" />
        </div>
      </el-col>
      <el-col :span="12">
        <div class="search-card chart-card">
          <h3 class="chart-title">聚类特征雷达图</h3>
          <v-chart
            v-if="clusterRadarData.length > 0"
            :option="clusterRadarOption"
            style="height: 340px"
            autoresize
          />
          <el-empty v-else description="暂无聚类数据" :image-size="80" />
        </div>
      </el-col>
    </el-row>

    <!-- Row 3: 聚类分析表格 -->
    <div class="table-card chart-card">
      <h3 class="chart-title">聚类分析明细</h3>
      <el-table
        v-loading="clusterTableLoading"
        :data="clusterTableData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column prop="clusterLabel" label="聚类标签" min-width="150" align="center">
          <template #default="{ row }">
            <el-tag type="primary" effect="plain">{{ row.clusterLabel || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="count" label="数量" width="120" align="center">
          <template #default="{ row }">
            <span class="count-num">{{ row.count || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="平均N%" width="130" align="center">
          <template #default="{ row }">
            <div class="mini-bar-cell">
              <span>{{ row.avgN?.toFixed(2) || '-' }}</span>
              <div class="mini-bar">
                <div class="mini-bar-fill n-fill" :style="{ width: Math.min((row.avgN || 0) / 30 * 100, 100) + '%' }" />
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="平均P%" width="130" align="center">
          <template #default="{ row }">
            <div class="mini-bar-cell">
              <span>{{ row.avgP?.toFixed(2) || '-' }}</span>
              <div class="mini-bar">
                <div class="mini-bar-fill p-fill" :style="{ width: Math.min((row.avgP || 0) / 30 * 100, 100) + '%' }" />
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="平均K%" width="130" align="center">
          <template #default="{ row }">
            <div class="mini-bar-cell">
              <span>{{ row.avgK?.toFixed(2) || '-' }}</span>
              <div class="mini-bar">
                <div class="mini-bar-fill k-fill" :style="{ width: Math.min((row.avgK || 0) / 30 * 100, 100) + '%' }" />
              </div>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无聚类数据" :image-size="80" />
        </template>
      </el-table>
    </div>
  </div>
</template>

<style scoped lang="scss">
// 统计行间距
.stat-row {
  margin-bottom: 16px;
}

// 图表行间距
.chart-row {
  margin-bottom: 16px;
}

// 图表卡片标题
.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.chart-card {
  min-height: 360px;
}

// 热力图表格
.heatmap-container {
  overflow-x: auto;
}

.heatmap-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;

  th, td {
    padding: 10px 14px;
    border: 1px solid var(--border-color);
    text-align: left;
  }

  th {
    background: #f8faf8;
    color: var(--text-primary);
    font-weight: 600;
  }

  .text-center {
    text-align: center;
  }

  .heat-cell {
    display: inline-block;
    min-width: 50px;
    padding: 4px 10px;
    border-radius: 4px;
    color: #fff;
    text-align: center;
    font-weight: 500;
    transition: width 0.3s;
  }
}

// 聚类表格中数值显示
.count-num {
  font-size: 16px;
  font-weight: 700;
  color: var(--primary-color);
}

// 小条形图
.mini-bar-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;

  span {
    font-size: 13px;
    font-weight: 500;
  }

  .mini-bar {
    width: 70px;
    height: 5px;
    background: #f0f0f0;
    border-radius: 3px;
    overflow: hidden;

    .mini-bar-fill {
      height: 100%;
      border-radius: 3px;

      &.n-fill { background: linear-gradient(90deg, #40916c, #52b788); }
      &.p-fill { background: linear-gradient(90deg, #e9c46a, #f4a261); }
      &.k-fill { background: linear-gradient(90deg, #457b9d, #6baed6); }
    }
  }
}
</style>
