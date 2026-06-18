<script setup>
/**
 * 数据大屏页面
 * 功能：商丘市9区县地图（可点击查看耕地面积）+ 实时气象 + 数据可视化
 */
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import VChart from 'vue-echarts'
import { use, registerMap } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, BarChart, LineChart, RadarChart, MapChart } from 'echarts/charts'
import {
  TitleComponent, TooltipComponent, LegendComponent, GridComponent,
  GeoComponent, VisualMapComponent
} from 'echarts/components'
import request from '@/api/request'

use([CanvasRenderer, PieChart, BarChart, LineChart, RadarChart, MapChart,
  TitleComponent, TooltipComponent, LegendComponent, GridComponent,
  GeoComponent, VisualMapComponent])

// ==================== 商丘GeoJSON（简化，基于实际地理轮廓） ====================
const shangqiuGeoJSON = {
  type: 'FeatureCollection',
  features: [
    { type: 'Feature', properties: { name: '梁园区', code: '411402', center: [115.65, 34.44] },
      geometry: { type: 'Polygon', coordinates: [[[115.42,34.55],[115.88,34.55],[115.90,34.50],[115.88,34.38],[115.65,34.32],[115.42,34.35],[115.40,34.48],[115.42,34.55]]] } },
    { type: 'Feature', properties: { name: '睢阳区', code: '411403', center: [115.65, 34.38] },
      geometry: { type: 'Polygon', coordinates: [[[115.48,34.45],[115.78,34.45],[115.82,34.38],[115.78,34.30],[115.55,34.27],[115.48,34.30],[115.42,34.38],[115.48,34.45]]] } },
    { type: 'Feature', properties: { name: '民权县', code: '411421', center: [115.13, 34.65] },
      geometry: { type: 'Polygon', coordinates: [[[114.88,34.78],[115.36,34.78],[115.42,34.72],[115.38,34.55],[115.28,34.52],[114.88,34.55],[114.82,34.65],[114.88,34.78]]] } },
    { type: 'Feature', properties: { name: '睢县', code: '411422', center: [115.05, 34.43] },
      geometry: { type: 'Polygon', coordinates: [[[114.88,34.55],[115.28,34.55],[115.30,34.48],[115.28,34.35],[115.08,34.32],[114.88,34.35],[114.85,34.45],[114.88,34.55]]] } },
    { type: 'Feature', properties: { name: '宁陵县', code: '411423', center: [115.31, 34.45] },
      geometry: { type: 'Polygon', coordinates: [[[115.15,34.52],[115.45,34.52],[115.48,34.45],[115.45,34.35],[115.28,34.32],[115.12,34.35],[115.10,34.45],[115.15,34.52]]] } },
    { type: 'Feature', properties: { name: '柘城县', code: '411424', center: [115.31, 34.08] },
      geometry: { type: 'Polygon', coordinates: [[[115.08,34.22],[115.48,34.22],[115.52,34.12],[115.48,33.95],[115.28,33.92],[115.08,33.95],[115.05,34.08],[115.08,34.22]]] } },
    { type: 'Feature', properties: { name: '虞城县', code: '411425', center: [115.87, 34.40] },
      geometry: { type: 'Polygon', coordinates: [[[115.62,34.52],[116.08,34.52],[116.12,34.42],[116.08,34.28],[115.82,34.25],[115.58,34.28],[115.55,34.38],[115.62,34.52]]] } },
    { type: 'Feature', properties: { name: '夏邑县', code: '411426', center: [116.13, 34.22] },
      geometry: { type: 'Polygon', coordinates: [[[115.88,34.38],[116.38,34.38],[116.42,34.28],[116.38,34.08],[116.08,34.05],[115.88,34.08],[115.85,34.22],[115.88,34.38]]] } },
    { type: 'Feature', properties: { name: '永城市', code: '411481', center: [116.38, 33.93] },
      geometry: { type: 'Polygon', coordinates: [[[116.08,34.08],[116.62,34.08],[116.68,33.98],[116.62,33.78],[116.28,33.75],[116.08,33.78],[116.05,33.92],[116.08,34.08]]] } }
  ]
}
registerMap('shangqiu', shangqiuGeoJSON)

// ==================== 刷新定时器 ====================
let refreshTimer = null
let clockTimer = null

// ==================== 数据 ====================
const loading = ref(false)
const currentTime = ref('')
const selectedDistrict = ref(null)

// 农田概况
const farmlandStats = reactive({ totalArea: 0, plotCount: 0, highStandardArea: 0 })
const districtStats = ref([])

// 地图选项
const mapOption = ref({})
const qualityPieOption = ref({})
const soilRadarOption = ref({})
const districtBarOption = ref({})

// 病虫害预警列表
const warningList = ref([])

// 气象信息（实时）
const weatherInfo = reactive({
  temperature: '--', humidity: '--', precipitation: '--',
  windSpeed: '--', windDirection: '--', source: '', updateTime: ''
})

// 实时滚动数据
const scrollMessages = ref([
  { time: '10:25', content: '[监测] 梁园区平原街道地块编号 SQ-001 发现小麦条锈病，建议及时防治' },
  { time: '10:18', content: '[灌溉] 睢阳区古城街道机井 WJ-003 完成灌溉作业，用水量 380m³' },
  { time: '09:55', content: '[气象] 商丘市气象台发布高温橙色预警，预计今日最高气温37℃' },
  { time: '09:30', content: '[计划] 夏邑县启动夏玉米播种计划，预计播种面积12万亩' },
  { time: '08:45', content: '[收获] 柘城县小麦收割进度：已完成85%，亩产约520kg' }
])

// ==================== 方法 ====================

/** 加载所有仪表盘数据 */
const fetchDashboardData = async () => {
  loading.value = true
  try {
    await Promise.allSettled([
      fetchDistrictStats(), fetchFarmlandData(), fetchRealtimeWeather(), fetchWarningData()
    ])
  } finally { loading.value = false }
}

/** 区县耕地统计（用于地图） */
const fetchDistrictStats = async () => {
  try {
    const res = await request.get('/farmland/plot/district-stats')
    districtStats.value = res.data || []
    buildMapOption()
    buildDistrictBarOption()
  } catch (e) { console.error('获取区县统计失败', e) }
}

/** 农田数据 */
const fetchFarmlandData = async () => {
  try {
    const res = await request.get('/farmland/plot/page', { params: { page: 1, size: 1000 } })
    const plots = res.data.content || []
    const totalArea = plots.reduce((s, p) => s + (p.area || 0), 0)
    const highStandardArea = plots.filter(p => p.isHighStandard === 1 || p.isHighStandard === true)
      .reduce((s, p) => s + (p.area || 0), 0)
    farmlandStats.totalArea = totalArea.toFixed(2)
    farmlandStats.plotCount = plots.length
    farmlandStats.highStandardArea = highStandardArea.toFixed(2)

    // 质量等级饼图
    const gradeMap = {}
    plots.forEach(p => {
      const g = p.qualityGrade ? '等级' + p.qualityGrade : '未知'
      gradeMap[g] = (gradeMap[g] || 0) + 1
    })
    qualityPieOption.value = {
      tooltip: { trigger: 'item' },
      legend: { bottom: 5, textStyle: { color: '#aaa', fontSize: 10 } },
      color: ['#52b788','#40916c','#2d6a4f','#95d5b2','#74c69d','#1b4332','#d8f3dc','#a3b18a','#588157','#081c15'],
      series: [{
        type: 'pie', radius: ['45%','70%'], center: ['50%','45%'],
        data: Object.entries(gradeMap).map(([k,v]) => ({ name: k, value: v })),
        label: { color: '#aaa' }
      }]
    }

    // 土壤养分雷达图
    soilRadarOption.value = {
      tooltip: {},
      legend: { bottom: 0, textStyle: { color: '#aaa', fontSize: 10 } },
      radar: {
        center: ['50%','50%'], radius: '60%',
        indicator: [
          { name: '有机质', max: 30 }, { name: '全氮', max: 2 },
          { name: '有效磷', max: 50 }, { name: '速效钾', max: 300 },
          { name: 'pH(x10)', max: 140 }
        ],
        axisName: { color: '#aaa' }
      },
      series: [{
        type: 'radar',
        data: [{ value: [16.2, 1.15, 22.5, 135, 73], name: '商丘均值',
          itemStyle: { color: '#52b788' }, areaStyle: { color: 'rgba(82,183,136,0.2)' } }]
      }]
    }
  } catch (e) { console.error('获取农田数据失败', e) }
}

/** 实时气象（优先Open-Meteo，回退数据库） */
const fetchRealtimeWeather = async () => {
  try {
    const res = await request.get('/weather/data/realtime')
    if (res.data) {
      Object.assign(weatherInfo, res.data)
    }
  } catch (e) {
    // 回退到数据库 summary
    try {
      const today = new Date().toISOString().slice(0, 10)
      const res = await request.get('/weather/data/summary', { params: { startDate: today, endDate: today } })
      const d = (res.data && Array.isArray(res.data) ? res.data[0] : res.data) || {}
      Object.assign(weatherInfo, {
        temperature: d.temperature || d.avgTemperature || '--',
        humidity: d.humidity || d.avgHumidity || '--',
        precipitation: d.precipitation || d.totalPrecipitation || '--',
        windSpeed: d.windSpeed || '--',
        source: '本地数据库'
      })
    } catch (e2) { console.error('获取气象数据失败', e2) }
  }
}

/** 预警数据 */
const fetchWarningData = async () => {
  try {
    const res = await request.get('/weather/warning/active')
    warningList.value = (res.data || []).slice(0, 5)
  } catch (e) { warningList.value = [] }
}

/** 构建商丘区县地图 */
const buildMapOption = () => {
  const mapData = districtStats.value.map(d => ({
    name: d.districtName,
    value: parseFloat(d.totalArea || 0).toFixed(0),
    plotCount: d.plotCount,
    highStandard: parseFloat(d.highStandardArea || 0).toFixed(0),
    avgQuality: d.avgQuality,
    code: d.districtCode
  }))
  const maxArea = Math.max(...mapData.map(d => parseFloat(d.value)), 1)

  mapOption.value = {
    tooltip: {
      trigger: 'item',
      formatter: p => p.name
        ? `<strong>${p.name}</strong><br/>耕地面积: ${p.data?.value ?? p.value} 亩<br/>地块数: ${p.data?.plotCount ?? '--'} 块<br/>高标准农田: ${p.data?.highStandard ?? '--'} 亩`
        : ''
    },
    visualMap: {
      min: 0, max: maxArea, left: -6, bottom: 10,
      text: ['高', '低'], calculable: true, inRange: { color: ['#0d2137', '#1b4332', '#2d6a4f', '#52b788', '#95d5b2'] },
      textStyle: { color: '#aaa' }
    },
    series: [{
      type: 'map', map: 'shangqiu', roam: false,
      label: { show: true, color: '#ccc', fontSize: 11 },
      itemStyle: { borderColor: 'rgba(82,183,136,0.5)', borderWidth: 1.5, areaColor: '#1a3a2a' },
      emphasis: {
        label: { show: true, color: '#fff', fontSize: 14, fontWeight: 'bold' },
        itemStyle: { areaColor: '#52b788', borderColor: '#fff', borderWidth: 2 }
      },
      select: {
        label: { show: true, color: '#fff', fontSize: 13 },
        itemStyle: { areaColor: '#40916c', borderColor: '#52b788', borderWidth: 2 }
      },
      selectedMode: 'single',
      data: mapData
    }]
  }
}

/** 区县耕地面积柱状图 */
const buildDistrictBarOption = () => {
  const names = districtStats.value.map(d => d.districtName)
  const areas = districtStats.value.map(d => parseFloat(d.totalArea || 0).toFixed(0))
  districtBarOption.value = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: names, axisLabel: { color: '#aaa', fontSize: 10, rotate: 30 } },
    yAxis: { type: 'value', name: '亩', axisLabel: { color: '#aaa' } },
    series: [{
      type: 'bar', data: areas,
      itemStyle: { color: '#52b788', borderRadius: [4, 4, 0, 0] },
      emphasis: { itemStyle: { color: '#95d5b2' } }
    }]
  }
}

/** 自动刷新 */
const startAutoRefresh = () => {
  refreshTimer = setInterval(() => { fetchRealtimeWeather(); fetchWarningData() }, 60000)
  clockTimer = setInterval(() => {
    currentTime.value = new Date().toLocaleString('zh-CN', { hour12: false })
  }, 1000)
  currentTime.value = new Date().toLocaleString('zh-CN', { hour12: false })
}

onMounted(() => { fetchDashboardData(); startAutoRefresh() })
onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
  if (clockTimer) clearInterval(clockTimer)
})
</script>

<template>
  <div class="screen-container">
    <!-- 顶部标题栏 -->
    <div class="screen-header">
      <div class="header-left"><span class="header-time">{{ currentTime }}</span></div>
      <div class="header-center"><h1 class="glow-title">商丘市农业农村局智能农田管理平台</h1></div>
      <div class="header-right"><span class="refresh-badge">每60秒刷新气象</span></div>
    </div>

    <!-- 主体 -->
    <div class="screen-body">
      <!-- 左面板 -->
      <div class="panel panel-left">
        <div class="panel-card">
          <h3 class="panel-title">农田概况</h3>
          <div class="stats-grid">
            <div class="stat-item"><span class="stat-num">{{ farmlandStats.totalArea }}</span><span class="stat-label">耕地总面积(亩)</span></div>
            <div class="stat-item"><span class="stat-num">{{ farmlandStats.plotCount }}</span><span class="stat-label">地块总数(块)</span></div>
            <div class="stat-item"><span class="stat-num">{{ farmlandStats.highStandardArea }}</span><span class="stat-label">高标准农田(亩)</span></div>
          </div>
          <v-chart v-if="qualityPieOption.series" :option="qualityPieOption" autoresize style="height:180px" />
        </div>
        <div class="panel-card">
          <h3 class="panel-title">土壤养分概览</h3>
          <v-chart v-if="soilRadarOption.series" :option="soilRadarOption" autoresize style="height:200px" />
        </div>
        <div class="panel-card">
          <h3 class="panel-title">区县耕地面积对比</h3>
          <v-chart v-if="districtBarOption.series" :option="districtBarOption" autoresize style="height:180px" />
        </div>
      </div>

      <!-- 中间面板：地图 -->
      <div class="panel panel-center">
        <div class="panel-card map-card">
          <h3 class="panel-title">商丘市行政区域 — 耕地面积分布（点击区县查看详情）</h3>
          <v-chart v-if="mapOption.series" :option="mapOption" autoresize style="height:100%" />
        </div>
        <div class="panel-card scroll-card">
          <h3 class="panel-title">实时监测动态</h3>
          <div class="scroll-list">
            <div v-for="(msg, i) in scrollMessages" :key="i" class="scroll-item">
              <span class="scroll-time">[{{ msg.time }}]</span>
              <span class="scroll-content">{{ msg.content }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右面板 -->
      <div class="panel panel-right">
        <!-- 实时气象 -->
        <div class="panel-card weather-card">
          <h3 class="panel-title">实时气象信息 <span style="font-size:10px;color:#52b788;margin-left:8px;">{{ weatherInfo.source || '' }}</span></h3>
          <div class="weather-main">
            <div class="weather-big-temp">{{ weatherInfo.temperature }}<span>℃</span></div>
            <div class="weather-update" v-if="weatherInfo.updateTime">更新: {{ weatherInfo.updateTime }}</div>
          </div>
          <div class="weather-detail">
            <div class="weather-info-row">
              <div class="wi-icon">💧</div><div class="wi-label">湿度</div><div class="wi-value">{{ weatherInfo.humidity }}%</div>
            </div>
            <div class="weather-info-row">
              <div class="wi-icon">🌧</div><div class="wi-label">降水量</div><div class="wi-value">{{ weatherInfo.precipitation }}mm</div>
            </div>
            <div class="weather-info-row">
              <div class="wi-icon">💨</div><div class="wi-label">风速</div><div class="wi-value">{{ weatherInfo.windSpeed }} m/s</div>
            </div>
            <div class="weather-info-row">
              <div class="wi-icon">🧭</div><div class="wi-label">风向</div><div class="wi-value">{{ weatherInfo.windDirection || '--' }}</div>
            </div>
          </div>
        </div>

        <!-- 病虫害预警 -->
        <div class="panel-card">
          <h3 class="panel-title">病虫害预警</h3>
          <div class="warning-list">
            <div v-if="warningList.length === 0" style="color:#666;text-align:center;padding:20px;">暂无活跃预警</div>
            <div v-for="w in warningList" :key="w.id" class="warning-item" :class="'level-' + (w.warningLevel || '').toLowerCase()">
              <span class="warn-type">{{ w.warningType }}</span>
              <span class="warn-title">{{ w.title }}</span>
            </div>
          </div>
        </div>

        <!-- 区县统计表 -->
        <div class="panel-card">
          <h3 class="panel-title">区县耕地统计</h3>
          <div class="district-table">
            <div class="dt-header"><span>区县</span><span>面积(亩)</span><span>地块</span></div>
            <div v-for="d in districtStats" :key="d.districtCode" class="dt-row">
              <span class="dt-name">{{ d.districtName }}</span>
              <span class="dt-area">{{ parseFloat(d.totalArea).toFixed(0) }}</span>
              <span class="dt-count">{{ d.plotCount }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部滚动通知 -->
    <div class="screen-footer">
      <div class="footer-scroll">
        <span class="footer-label">通知公告：</span>
        <span class="footer-text">欢迎使用商丘市农业农村局智能农田管理平台 | 全市耕地总面积 {{ farmlandStats.totalArea }} 亩 | 高标准农田 {{ farmlandStats.highStandardArea }} 亩 | 数据实时更新 | 商丘市农业农村局信息中心</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.screen-container { position: fixed; inset: 0; z-index: 100; display: flex; flex-direction: column; background: linear-gradient(135deg, #0a1628 0%, #0d2137 30%, #132a42 60%, #0a1628 100%); color: #e0e0e0; overflow: hidden; }

.screen-header { display: flex; align-items: center; justify-content: space-between; height: 64px; padding: 0 28px; background: linear-gradient(180deg, rgba(45,106,79,0.3) 0%, transparent 100%); border-bottom: 1px solid rgba(45,106,79,0.3); flex-shrink: 0; }
.glow-title { font-size: 24px; font-weight: 700; margin: 0; background: linear-gradient(90deg, #52b788, #d8f3dc, #52b788); background-size: 200% auto; -webkit-background-clip: text; -webkit-text-fill-color: transparent; animation: shimmer 3s linear infinite; letter-spacing: 3px; }
@keyframes shimmer { 0% { background-position: 0% center; } 100% { background-position: 200% center; } }
.header-time { font-size: 14px; color: #7eb99a; font-family: 'Courier New', monospace; }
.refresh-badge { font-size: 11px; color: #52b788; padding: 4px 12px; border: 1px solid rgba(82,183,136,0.3); border-radius: 20px; }

.screen-body { flex: 1; display: flex; gap: 14px; padding: 12px; overflow: hidden; }
.panel { display: flex; flex-direction: column; gap: 10px; overflow-y: auto; }
.panel-left { flex: 0 0 290px; }
.panel-center { flex: 1; min-width: 0; }
.panel-right { flex: 0 0 300px; }

.panel-card { background: rgba(255,255,255,0.03); border: 1px solid rgba(45,106,79,0.2); border-radius: 10px; padding: 14px; backdrop-filter: blur(4px); }
.panel-title { margin: 0 0 10px; font-size: 14px; color: #52b788; font-weight: 600; padding-bottom: 8px; border-bottom: 1px solid rgba(45,106,79,0.2); display: flex; align-items: center; gap: 6px; }
.panel-title::before { content: ''; display: inline-block; width: 4px; height: 14px; background: #52b788; border-radius: 2px; }

.stats-grid { display: grid; grid-template-columns: 1fr; gap: 8px; margin-bottom: 10px; }
.stat-item { display: flex; justify-content: space-between; align-items: center; padding: 8px 12px; background: rgba(45,106,79,0.1); border-radius: 8px; }
.stat-num { font-size: 20px; font-weight: 700; color: #52b788; }
.stat-label { font-size: 11px; color: #7eb99a; }

.map-card { flex: 1; min-height: 0; display: flex; flex-direction: column; }
.map-card > :last-child { flex: 1; }

.scroll-card { overflow: hidden; }
.scroll-list { max-height: 120px; overflow-y: auto; }
.scroll-item { padding: 4px 0; border-bottom: 1px solid rgba(255,255,255,0.04); font-size: 11px; }
.scroll-time { color: #52b788; margin-right: 4px; }
.scroll-content { color: #aaa; }

.weather-card { }
.weather-main { text-align: center; padding: 8px 0; }
.weather-big-temp { font-size: 42px; font-weight: 700; color: #52b788; }
.weather-big-temp span { font-size: 18px; color: #7eb99a; }
.weather-update { font-size: 10px; color: #666; margin-top: 2px; }
.weather-detail { display: flex; flex-direction: column; gap: 8px; }
.weather-info-row { display: flex; align-items: center; gap: 8px; }
.wi-icon { width: 24px; text-align: center; font-size: 16px; }
.wi-label { width: 50px; font-size: 12px; color: #aaa; }
.wi-value { font-size: 16px; font-weight: 700; color: #52b788; }

.warning-list { max-height: 140px; overflow-y: auto; }
.warning-item { padding: 6px 8px; margin-bottom: 4px; border-radius: 6px; display: flex; gap: 6px; font-size: 11px; }
.warning-item.level-red { background: rgba(230,57,70,0.15); border-left: 3px solid #e63946; }
.warning-item.level-orange { background: rgba(244,162,97,0.15); border-left: 3px solid #f4a261; }
.warning-item.level-yellow { background: rgba(233,196,106,0.15); border-left: 3px solid #e9c46a; }
.warn-type { color: #fff; font-weight: 600; white-space: nowrap; }
.warn-title { color: #bbb; }

.district-table { font-size: 11px; }
.dt-header, .dt-row { display: grid; grid-template-columns: 1fr 1fr 0.6fr; gap: 4px; padding: 4px 6px; }
.dt-header { color: #7eb99a; font-weight: 600; border-bottom: 1px solid rgba(45,106,79,0.2); }
.dt-row { border-bottom: 1px solid rgba(255,255,255,0.03); }
.dt-row:hover { background: rgba(45,106,79,0.1); }
.dt-name { color: #ccc; }
.dt-area { color: #52b788; text-align: right; font-weight: 600; }
.dt-count { color: #aaa; text-align: right; }

.screen-footer { height: 32px; border-top: 1px solid rgba(45,106,79,0.2); flex-shrink: 0; display: flex; align-items: center; padding: 0 20px; background: rgba(0,0,0,0.2); overflow: hidden; }
.footer-scroll { display: flex; gap: 6px; white-space: nowrap; animation: scrollLeft 30s linear infinite; }
@keyframes scrollLeft { 0% { transform: translateX(100%); } 100% { transform: translateX(-100%); } }
.footer-label { color: #52b788; font-weight: 600; font-size: 12px; }
.footer-text { color: #7eb99a; font-size: 12px; }

::-webkit-scrollbar { width: 4px; }
::-webkit-scrollbar-thumb { background: rgba(45,106,79,0.3); border-radius: 2px; }
</style>
