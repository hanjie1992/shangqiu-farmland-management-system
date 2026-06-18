<script setup>
/**
 * 生长监测页面
 * 功能：作物生长记录查询、新增编辑删除、生长数据图表
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, TrendCharts } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import request from '@/api/request'

use([CanvasRenderer, LineChart, GridComponent, TooltipComponent, LegendComponent])

// ==================== 搜索 ====================
const searchForm = reactive({ planId: null })

// ==================== 分页 ====================
const page = ref(1); const size = ref(10); const total = ref(0)

// ==================== 表格数据 ====================
const tableData = ref([]); const tableLoading = ref(false)

// ==================== 对话框 ====================
const dialogVisible = ref(false); const dialogTitle = ref('新增生长记录'); const isEdit = ref(false)
const formLoading = ref(false); const formRef = ref(null)

const formData = reactive({
  id: null, planId: null, growthStage: '', recordDate: '', height: null,
  leafAge: null, density: null, ndvi: null, pestSituation: '',
  weatherSummary: '', recorder: ''
})

const formRules = {
  planId: [{ required: true, message: '请选择种植计划', trigger: 'change' }],
  growthStage: [{ required: true, message: '请选择生长阶段', trigger: 'change' }],
  recordDate: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

// ==================== 下拉选项 ====================
const planOptions = ref([])
const growthStageOptions = [
  { label: '播种', value: '播种' }, { label: '出苗', value: '出苗' }, { label: '分蘖', value: '分蘖' },
  { label: '拔节', value: '拔节' }, { label: '抽穗', value: '抽穗' },
  { label: '灌浆', value: '灌浆' }, { label: '成熟', value: '成熟' }
]
const stageTagMap = { '播种': 'info', '出苗': 'success', '分蘖': 'warning', '拔节': '', '抽穗': 'primary', '灌浆': 'warning', '成熟': 'danger' }

// ==================== 图表 ====================
const chartVisible = ref(false)
const chartLoading = ref(false)
const chartOption = ref({})

// ==================== 方法 ====================

const fetchPlanOptions = async () => {
  try {
    const res = await request.get('/crop/plan/page', { params: { page: 1, size: 1000 } })
    planOptions.value = (res.data.content || []).map(p => ({ label: p.plotName + ' - ' + p.varietyName + ' (' + p.year + ')', value: p.id }))
  } catch (e) { console.error('获取计划列表失败', e) }
}

const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.planId) params.planId = searchForm.planId
    const res = await request.get('/crop/growth/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (e) { console.error('获取生长记录失败', e); tableData.value = []; total.value = 0 }
  finally { tableLoading.value = false }
}

const fetchChart = async () => {
  if (!searchForm.planId) { ElMessage.warning('请先选择种植计划'); return }
  chartLoading.value = true
  try {
    const res = await request.get(`/crop/growth/chart/${searchForm.planId}`)
    const data = res.data || []
    const dates = data.map(d => d.recordDate || d.date || '')
    const heights = data.map(d => d.height || 0)
    const ndvis = data.map(d => d.ndvi || 0)
    chartOption.value = {
      tooltip: { trigger: 'axis' },
      legend: { data: ['株高(cm)', 'NDVI'] },
      xAxis: { type: 'category', data: dates, axisLabel: { rotate: 30 } },
      yAxis: [
        { type: 'value', name: '株高(cm)' },
        { type: 'value', name: 'NDVI', max: 1 }
      ],
      series: [
        { name: '株高(cm)', type: 'line', smooth: true, data: heights, itemStyle: { color: '#2d6a4f' }, areaStyle: { color: 'rgba(45,106,79,0.15)' } },
        { name: 'NDVI', type: 'line', smooth: true, yAxisIndex: 1, data: ndvis, itemStyle: { color: '#52b788' }, areaStyle: { color: 'rgba(82,183,136,0.15)' } }
      ],
      grid: { left: '3%', right: '6%', bottom: '15%', containLabel: true }
    }
    chartVisible.value = true
  } catch (e) { console.error('获取图表数据失败', e) }
  finally { chartLoading.value = false }
}

const handleSearch = () => { page.value = 1; fetchData() }
const handleReset = () => { searchForm.planId = null; page.value = 1; fetchData() }
const handleSizeChange = (v) => { size.value = v; page.value = 1; fetchData() }
const handleCurrentChange = (v) => { page.value = v; fetchData() }

const handleAdd = () => { isEdit.value = false; dialogTitle.value = '新增生长记录'; resetForm(); dialogVisible.value = true }

const handleEdit = async (row) => {
  isEdit.value = true; dialogTitle.value = '编辑生长记录'
  try {
    const res = await request.get('/crop/growth/' + row.id)
    const d = res.data
    Object.assign(formData, {
      id: d.id, planId: d.planId || null, growthStage: d.growthStage || '', recordDate: d.recordDate || '',
      height: d.height || null, leafAge: d.leafAge || null, density: d.density || null,
      ndvi: d.ndvi || null, pestSituation: d.pestSituation || '',
      weatherSummary: d.weatherSummary || '', recorder: d.recorder || ''
    })
  } catch (e) { console.error('获取详情失败', e) }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, { id: null, planId: null, growthStage: '', recordDate: '', height: null, leafAge: null, density: null, ndvi: null, pestSituation: '', weatherSummary: '', recorder: '' })
  if (formRef.value) formRef.value.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return; formLoading.value = true
    try {
      if (isEdit.value) { await request.put('/crop/growth/' + formData.id, { ...formData }); ElMessage.success('记录更新成功') }
      else { await request.post('/crop/growth', { ...formData }); ElMessage.success('记录创建成功') }
      dialogVisible.value = false; fetchData()
    } catch (e) { console.error('提交失败', e) }
    finally { formLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该生长记录吗？', '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await request.delete('/crop/growth/' + row.id); ElMessage.success('删除成功'); if (tableData.value.length === 1 && page.value > 1) page.value--; fetchData() }
      catch (e) { console.error('删除失败', e) }
    }).catch(() => {})
}

onMounted(() => { fetchPlanOptions(); fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">生长监测</h2></div>

    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="种植计划">
          <el-select v-model="searchForm.planId" placeholder="请选择种植计划" clearable filterable style="width:280px;">
            <el-option v-for="item in planOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          <el-button type="success" :icon="TrendCharts" @click="fetchChart">生长图表</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-toolbar"><el-button type="primary" :icon="Plus" @click="handleAdd">新增记录</el-button></div>
      <el-table v-loading="tableLoading" :data="tableData" border stripe style="width:100%;" :header-cell-style="{background:'#f5f7fa',color:'#2d3436',fontWeight:600}" empty-text="暂无生长记录">
        <el-table-column label="生长阶段" width="100" align="center">
          <template #default="{row}"><el-tag :type="stageTagMap[row.growthStage]||'info'" size="small">{{ row.growthStage }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="recordDate" label="日期" width="110" align="center" />
        <el-table-column prop="height" label="株高(cm)" width="100" align="center" />
        <el-table-column prop="ndvi" label="NDVI" width="90" align="center" />
        <el-table-column prop="pestSituation" label="病虫害情况" min-width="140" show-overflow-tooltip />
        <el-table-column prop="recorder" label="记录人" width="100" align="center" />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{row}"><el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button><el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper"><el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next, jumper" background @size-change="handleSizeChange" @current-change="handleCurrentChange" /></div>
    </div>

    <!-- 对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="种植计划" prop="planId"><el-select v-model="formData.planId" placeholder="请选择" filterable style="width:100%;"><el-option v-for="p in planOptions" :key="p.value" :label="p.label" :value="p.value" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="生长阶段" prop="growthStage"><el-select v-model="formData.growthStage" placeholder="请选择阶段" style="width:100%;"><el-option v-for="s in growthStageOptions" :key="s.value" :label="s.label" :value="s.value" /></el-select></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="记录日期" prop="recordDate"><el-date-picker v-model="formData.recordDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="株高(cm)" prop="height"><el-input-number v-model="formData.height" :precision="1" :min="0" style="width:100%;" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="叶龄" prop="leafAge"><el-input-number v-model="formData.leafAge" :precision="1" :min="0" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="密度(株/m²)" prop="density"><el-input-number v-model="formData.density" :precision="1" :min="0" style="width:100%;" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="NDVI" prop="ndvi"><el-input-number v-model="formData.ndvi" :precision="3" :min="0" :max="1" :step="0.01" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="记录人" prop="recorder"><el-input v-model="formData.recorder" placeholder="请输入记录人" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="病虫害情况" prop="pestSituation"><el-input v-model="formData.pestSituation" type="textarea" :rows="2" placeholder="请输入病虫害情况" /></el-form-item>
        <el-form-item label="天气摘要" prop="weatherSummary"><el-input v-model="formData.weatherSummary" type="textarea" :rows="2" placeholder="请输入天气摘要" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取 消</el-button><el-button type="primary" :loading="formLoading" @click="handleSubmit">确 定</el-button></template>
    </el-dialog>

    <!-- 图表对话框 -->
    <el-dialog v-model="chartVisible" title="生长指标变化" width="800px" destroy-on-close>
      <div v-loading="chartLoading" style="min-height:300px;">
        <v-chart v-if="chartOption.series" :option="chartOption" style="height:400px;" autoresize />
        <el-empty v-else description="暂无生长数据" />
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.page-header { display: flex; align-items: center; justify-content: space-between; }
.page-title { font-size: 20px; font-weight: 600; color: #2d3436; margin: 0; padding-left: 12px; border-left: 4px solid #2d6a4f; }
.search-card { background: #fff; border-radius: 12px; padding: 20px 24px 4px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.search-card :deep(.el-form-item) { margin-bottom: 16px; }
.table-card { background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.table-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
:deep(.el-button--success) { --el-button-bg-color: #52b788; --el-button-border-color: #52b788; }
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #2d6a4f; }
</style>
