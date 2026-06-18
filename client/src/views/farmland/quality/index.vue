<script setup>
/**
 * 质量等级页面（只读）
 * 功能：耕地质量等级分布统计仪表盘
 */
import { ref, reactive, onMounted } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import request from '@/api/request'

use([CanvasRenderer, PieChart, TitleComponent, TooltipComponent, LegendComponent])

// ==================== 统计数据 ====================
const statsLoading = ref(false)
const stats = reactive({
  highArea: 0,    // 一等~三等地
  midArea: 0,     // 四~六等地
  lowArea: 0,     // 七~十等地
  totalArea: 0,
  plotCount: 0
})

// ==================== 饼图配置 ====================
const pieOption = ref({})

// ==================== 表格数据 ====================
const tableData = ref([])
const tableLoading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)

// ==================== 方法 ====================

/** 加载数据 */
const fetchData = async () => {
  statsLoading.value = true
  tableLoading.value = true
  try {
    // 获取所有地块数据用于统计
    const res = await request.get('/farmland/plot/page', {
      params: { page: 1, size: 1000 }
    })
    const allPlots = res.data.content || []

    // 计算各等级面积
    let highArea = 0, midArea = 0, lowArea = 0
    allPlots.forEach(p => {
      const grade = p.qualityGrade || 10
      if (grade <= 3) highArea += p.area || 0
      else if (grade <= 6) midArea += p.area || 0
      else lowArea += p.area || 0
    })

    stats.highArea = highArea.toFixed(2)
    stats.midArea = midArea.toFixed(2)
    stats.lowArea = lowArea.toFixed(2)
    stats.totalArea = (highArea + midArea + lowArea).toFixed(2)
    stats.plotCount = allPlots.length

    // 饼图数据（按等级分组统计）
    const gradeMap = {}
    allPlots.forEach(p => {
      const g = p.qualityGrade || 0
      if (!gradeMap[g]) gradeMap[g] = { count: 0, area: 0 }
      gradeMap[g].count++
      gradeMap[g].area += p.area || 0
    })
    const pieData = Object.keys(gradeMap).sort((a, b) => Number(a) - Number(b)).map(k => ({
      name: `${k}等地`,
      value: gradeMap[k].area,
      count: gradeMap[k].count
    }))

    const colors = ['#52b788', '#40916c', '#2d6a4f', '#95d5b2', '#b7e4c7', '#74c69d', '#1b4332', '#d8f3dc', '#a3b18a', '#588157']
    pieOption.value = {
      title: { text: '耕地质量等级面积分布', left: 'center', textStyle: { color: '#2d3436', fontSize: 16 } },
      tooltip: { trigger: 'item', formatter: '{b}: {c} 亩 ({d}%)' },
      legend: { bottom: 10, type: 'scroll' },
      color: colors,
      series: [{
        type: 'pie', radius: ['40%', '70%'], center: ['50%', '50%'],
        data: pieData,
        label: { formatter: '{b}\n{c}亩' },
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.3)' } }
      }]
    }

    // 分页表格数据
    const paginated = await request.get('/farmland/plot/page', {
      params: { page: page.value, size: size.value }
    })
    tableData.value = paginated.data.content || []
    total.value = paginated.data.totalElements || 0
  } catch (error) { console.error('获取质量等级数据失败', error) }
  finally { statsLoading.value = false; tableLoading.value = false }
}

/** 获取等级标签颜色 */
const getGradeTagType = (grade) => {
  if (!grade) return 'info'
  if (grade <= 3) return 'success'
  if (grade <= 6) return 'warning'
  return 'danger'
}

const handleSizeChange = (val) => { size.value = val; page.value = 1; fetchData() }
const handleCurrentChange = (val) => { page.value = val; fetchData() }

onMounted(() => { fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">质量等级</h2>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card high">
        <div class="stat-icon"><el-icon :size="28"><StarFilled /></el-icon></div>
        <div class="stat-info">
          <div class="stat-label">一~三等地（优等）</div>
          <div class="stat-value">{{ stats.highArea }} <span class="stat-unit">亩</span></div>
        </div>
      </div>
      <div class="stat-card mid">
        <div class="stat-icon"><el-icon :size="28"><DataAnalysis /></el-icon></div>
        <div class="stat-info">
          <div class="stat-label">四~六等地（中等）</div>
          <div class="stat-value">{{ stats.midArea }} <span class="stat-unit">亩</span></div>
        </div>
      </div>
      <div class="stat-card low">
        <div class="stat-icon"><el-icon :size="28"><WarningFilled /></el-icon></div>
        <div class="stat-info">
          <div class="stat-label">七~十等地（差等）</div>
          <div class="stat-value">{{ stats.lowArea }} <span class="stat-unit">亩</span></div>
        </div>
      </div>
    </div>

    <!-- 饼图和详情 -->
    <div class="content-row">
      <!-- 饼图 -->
      <div class="chart-card">
        <v-chart v-if="pieOption.series" :option="pieOption" style="height: 450px;" autoresize />
        <el-empty v-else description="暂无质量等级数据" />
      </div>

      <!-- 地块详情表格 -->
      <div class="table-card-fixed">
        <div class="table-header">
          <h3>地块质量详情</h3>
          <span class="table-summary">共 {{ stats.plotCount }} 块地块，总面积 {{ stats.totalArea }} 亩</span>
        </div>
        <el-table v-loading="tableLoading" :data="tableData" border stripe style="width: 100%;" :header-cell-style="{ background: '#f5f7fa', color: '#2d3436', fontWeight: 600 }" empty-text="暂无数据" max-height="380">
          <el-table-column prop="name" label="地块名称" min-width="130" show-overflow-tooltip />
          <el-table-column prop="area" label="面积(亩)" width="100" align="center" />
          <el-table-column label="质量等级" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getGradeTagType(row.qualityGrade)" size="small">{{ row.qualityGrade }}等地</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="soilType" label="土壤类型" width="100" align="center" />
          <el-table-column prop="landType" label="地类" width="90" align="center" />
          <el-table-column prop="address" label="地址" min-width="150" show-overflow-tooltip />
        </el-table>
        <div class="pagination-wrapper" style="margin-top: 12px;">
          <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10,20,50]" layout="total, prev, pager, next" background small @size-change="handleSizeChange" @current-change="handleCurrentChange" />
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.page-header { display: flex; align-items: center; justify-content: space-between; }
.page-title { font-size: 20px; font-weight: 600; color: #2d3436; margin: 0; padding-left: 12px; border-left: 4px solid #2d6a4f; }

/* 统计卡片 */
.stats-row { display: flex; gap: 16px; }
.stat-card { flex: 1; display: flex; align-items: center; gap: 16px; border-radius: 12px; padding: 20px 24px; color: #fff; box-shadow: 0 4px 16px rgba(0,0,0,0.1); }
.stat-card.high { background: linear-gradient(135deg, #52b788, #40916c); }
.stat-card.mid { background: linear-gradient(135deg, #e9c46a, #f4a261); }
.stat-card.low { background: linear-gradient(135deg, #e76f51, #e63946); }
.stat-icon { opacity: 0.85; }
.stat-label { font-size: 13px; opacity: 0.9; margin-bottom: 4px; }
.stat-value { font-size: 26px; font-weight: 700; }
.stat-unit { font-size: 13px; font-weight: 400; opacity: 0.8; }

/* 内容区域 */
.content-row { display: flex; gap: 16px; }
.chart-card { flex: 1; background: #fff; border-radius: 12px; padding: 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.table-card-fixed { flex: 1; min-width: 0; background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.table-header h3 { margin: 0; font-size: 16px; font-weight: 600; color: #2d3436; }
.table-summary { font-size: 13px; color: #636e72; }
.pagination-wrapper { display: flex; justify-content: flex-end; }

:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #2d6a4f; }
</style>
