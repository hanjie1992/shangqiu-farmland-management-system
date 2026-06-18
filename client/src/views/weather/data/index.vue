<script setup>
/**
 * 气象数据页面
 * 功能：气象数据查询、今日天气卡片、天气详情表格
 */
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Sunny, Cloudy, Drizzling, WindPower } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索 ====================
const searchForm = reactive({ dateRange: [] })

// ==================== 分页 ====================
const page = ref(1); const size = ref(10); const total = ref(0)
const tableData = ref([]); const tableLoading = ref(false)

// ==================== 今日天气 ====================
const todayWeather = reactive({
  temperature: 0, humidity: 0, precipitation: 0, windSpeed: '', windDirection: '', sunshineHours: 0,
  maxTemperature: 0, minTemperature: 0, recordDate: ''
})

// ==================== 方法 ====================

const fetchTodayWeather = async () => {
  try {
    const today = new Date().toISOString().slice(0, 10)
    const res = await request.get('/weather/data/summary', { params: { startDate: today, endDate: today } })
    if (res.data && Array.isArray(res.data) && res.data.length > 0) {
      Object.assign(todayWeather, res.data[0])
    } else if (res.data && !Array.isArray(res.data)) {
      Object.assign(todayWeather, res.data)
    }
  } catch (e) { console.error('获取今日天气失败', e) }
}

const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]; params.endDate = searchForm.dateRange[1]
    }
    const res = await request.get('/weather/data/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0

    // 尝试设置今日天气
    if (tableData.value.length > 0 && !todayWeather.recordDate) {
      Object.assign(todayWeather, tableData.value[0])
    }
  } catch (e) { console.error('获取气象数据失败', e); tableData.value = []; total.value = 0 }
  finally { tableLoading.value = false }
}

const handleSearch = () => { page.value = 1; fetchData() }
const handleReset = () => { searchForm.dateRange = []; page.value = 1; fetchData() }
const handleSizeChange = (v) => { size.value = v; page.value = 1; fetchData() }
const handleCurrentChange = (v) => { page.value = v; fetchData() }

onMounted(() => { fetchTodayWeather(); fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">气象数据</h2></div>

    <!-- 今日天气卡片 -->
    <div class="weather-cards">
      <div class="weather-main-card">
        <div class="weather-date">{{ todayWeather.recordDate || '今日天气' }}</div>
        <div class="weather-temp">{{ todayWeather.temperature }}<span>℃</span></div>
        <div class="weather-range">最高 {{ todayWeather.maxTemperature }}℃ / 最低 {{ todayWeather.minTemperature }}℃</div>
      </div>
      <div class="weather-detail-cards">
        <div class="detail-card"><el-icon :size="24"><Drizzling /></el-icon><div class="detail-label">湿度</div><div class="detail-value">{{ todayWeather.humidity }}%</div></div>
        <div class="detail-card"><el-icon :size="24"><Cloudy /></el-icon><div class="detail-label">降水量</div><div class="detail-value">{{ todayWeather.precipitation }}mm</div></div>
        <div class="detail-card"><el-icon :size="24"><WindPower /></el-icon><div class="detail-label">风速/风向</div><div class="detail-value">{{ todayWeather.windSpeed }} {{ todayWeather.windDirection }}</div></div>
        <div class="detail-card"><el-icon :size="24"><Sunny /></el-icon><div class="detail-label">日照</div><div class="detail-value">{{ todayWeather.sunshineHours }}h</div></div>
      </div>
    </div>

    <!-- 搜索 -->
    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="日期范围">
          <el-date-picker v-model="searchForm.dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" style="width:260px;" />
        </el-form-item>
        <el-form-item><el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button><el-button :icon="Refresh" @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <el-table v-loading="tableLoading" :data="tableData" border stripe style="width:100%;" :header-cell-style="{background:'#f5f7fa',color:'#2d3436',fontWeight:600}" empty-text="暂无气象数据">
        <el-table-column prop="recordDate" label="日期" width="110" align="center" />
        <el-table-column prop="temperature" label="温度(℃)" width="100" align="center" />
        <el-table-column prop="maxTemperature" label="最高(℃)" width="90" align="center" />
        <el-table-column prop="minTemperature" label="最低(℃)" width="90" align="center" />
        <el-table-column prop="humidity" label="湿度(%)" width="90" align="center" />
        <el-table-column prop="precipitation" label="降水量(mm)" width="110" align="center" />
        <el-table-column prop="windSpeed" label="风速(m/s)" width="100" align="center" />
        <el-table-column prop="windDirection" label="风向" width="90" align="center" />
        <el-table-column prop="sunshineHours" label="日照(h)" width="90" align="center" />
      </el-table>
      <div class="pagination-wrapper"><el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next, jumper" background @size-change="handleSizeChange" @current-change="handleCurrentChange" /></div>
    </div>
  </div>
</template>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.page-header { display: flex; align-items: center; justify-content: space-between; }
.page-title { font-size: 20px; font-weight: 600; color: #2d3436; margin: 0; padding-left: 12px; border-left: 4px solid #2d6a4f; }

/* 天气卡片 */
.weather-cards { display: flex; gap: 16px; }
.weather-main-card {
  flex: 0 0 240px; background: linear-gradient(135deg, #2d6a4f, #52b788);
  border-radius: 16px; padding: 28px 24px; color: #fff; text-align: center;
  box-shadow: 0 4px 20px rgba(45,106,79,0.3);
}
.weather-date { font-size: 14px; opacity: 0.85; margin-bottom: 4px; }
.weather-temp { font-size: 48px; font-weight: 700; line-height: 1.1; }
.weather-temp span { font-size: 20px; font-weight: 400; }
.weather-range { font-size: 13px; opacity: 0.8; margin-top: 8px; }

.weather-detail-cards { flex: 1; display: grid; grid-template-columns: repeat(auto-fill, minmax(140px, 1fr)); gap: 12px; }
.detail-card {
  background: #fff; border-radius: 12px; padding: 16px; text-align: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); display: flex; flex-direction: column; align-items: center; gap: 6px;
}
.detail-card .el-icon { color: #2d6a4f; }
.detail-label { font-size: 12px; color: #b2bec3; }
.detail-value { font-size: 20px; font-weight: 700; color: #2d3436; }

.search-card { background: #fff; border-radius: 12px; padding: 20px 24px 4px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.search-card :deep(.el-form-item) { margin-bottom: 16px; }
.table-card { background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #2d6a4f; }
</style>
