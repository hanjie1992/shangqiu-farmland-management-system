<script setup>
/**
 * 土壤信息管理页面
 * 功能：土壤采样记录查询、新增、编辑、删除、养分趋势图表
 */
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, TrendCharts } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components'
import request from '@/api/request'

use([CanvasRenderer, LineChart, GridComponent, TooltipComponent, LegendComponent, TitleComponent])

// ==================== 搜索条件 ====================
const searchForm = reactive({
  plotId: null,
  dateRange: []
})

// ==================== 分页参数 ====================
const page = ref(1)
const size = ref(10)
const total = ref(0)

// ==================== 表格数据 ====================
const tableData = ref([])
const tableLoading = ref(false)

// ==================== 对话框状态 ====================
const dialogVisible = ref(false)
const dialogTitle = ref('新增土壤记录')
const isEdit = ref(false)
const formLoading = ref(false)
const formRef = ref(null)

// ==================== 表单数据 ====================
const formData = reactive({
  id: null,
  plotId: null,
  sampleCode: '',
  plotName: '',
  sampleDate: '',
  depth: null,
  organicMatter: null,
  totalN: null,
  availableP: null,
  availableK: null,
  ph: null,
  sampler: ''
})

// ==================== 表单校验规则 ====================
const formRules = {
  plotId: [{ required: true, message: '请选择地块', trigger: 'change' }],
  sampleCode: [{ required: true, message: '请输入采样编号', trigger: 'blur' }],
  sampleDate: [{ required: true, message: '请选择采样日期', trigger: 'change' }]
}

// ==================== 地块下拉选项 ====================
const plotOptions = ref([])

// ==================== 趋势图数据 ====================
const trendVisible = ref(false)
const trendIndicator = ref('organic_matter')
const trendLoading = ref(false)
const trendOption = ref({})

const indicatorOptions = [
  { label: '有机质', value: 'organic_matter' },
  { label: '全氮', value: 'total_n' },
  { label: '有效磷', value: 'available_p' },
  { label: '速效钾', value: 'available_k' },
  { label: 'pH', value: 'ph' }
]

const trendChartData = ref({ dates: [], values: [], indicatorName: '' })

// ==================== 方法 ====================

/** 获取地块列表用于下拉 */
const fetchPlotOptions = async () => {
  try {
    const res = await request.get('/farmland/plot/page', { params: { page: 1, size: 1000 } })
    plotOptions.value = (res.data.content || []).map(p => ({ label: p.name, value: p.id }))
  } catch (error) { console.error('获取地块列表失败', error) }
}

/** 获取土壤记录列表 */
const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.plotId) params.plotId = searchForm.plotId
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    const res = await request.get('/farmland/soil/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (error) { console.error('获取土壤记录失败', error); tableData.value = []; total.value = 0 }
  finally { tableLoading.value = false }
}

/** 获取趋势数据 */
const fetchTrend = async () => {
  if (!searchForm.plotId) { ElMessage.warning('请先选择地块'); return }
  trendLoading.value = true
  try {
    const res = await request.get(`/farmland/soil/trend/${searchForm.plotId}`, {
      params: { indicator: trendIndicator.value }
    })
    const data = res.data || []
    const indicatorItem = indicatorOptions.find(i => i.value === trendIndicator.value)
    trendChartData.value = {
      dates: data.map(d => d.sampleDate || d.date || ''),
      values: data.map(d => d.value || 0),
      indicatorName: indicatorItem?.label || '指标值'
    }
    trendOption.value = {
      title: { text: `${trendChartData.value.indicatorName} 趋势图`, left: 'center', textStyle: { color: '#2d3436' } },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: trendChartData.value.dates, axisLabel: { rotate: 30 } },
      yAxis: { type: 'value', name: trendChartData.value.indicatorName },
      series: [{ data: trendChartData.value.values, type: 'line', smooth: true, areaStyle: { color: 'rgba(45, 106, 79, 0.2)' }, itemStyle: { color: '#2d6a4f' } }],
      grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true }
    }
    trendVisible.value = true
  } catch (error) { console.error('获取趋势数据失败', error) }
  finally { trendLoading.value = false }
}

/** 切换指标自动刷新 */
watch(trendIndicator, () => {
  if (trendVisible.value) fetchTrend()
})

const handleSearch = () => { page.value = 1; fetchData() }
const handleReset = () => {
  searchForm.plotId = null; searchForm.dateRange = []
  page.value = 1; fetchData()
}
const handleSizeChange = (val) => { size.value = val; page.value = 1; fetchData() }
const handleCurrentChange = (val) => { page.value = val; fetchData() }

const handleAdd = () => {
  isEdit.value = false; dialogTitle.value = '新增土壤记录'
  resetForm(); dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true; dialogTitle.value = '编辑土壤记录'
  try {
    const res = await request.get('/farmland/soil/' + row.id)
    const data = res.data
    Object.assign(formData, {
      id: data.id, plotId: data.plotId || null, sampleCode: data.sampleCode || '',
      plotName: data.plotName || '', sampleDate: data.sampleDate || '',
      depth: data.depth || null, organicMatter: data.organicMatter || null,
      totalN: data.totalN || null, availableP: data.availableP || null,
      availableK: data.availableK || null, ph: data.ph || null, sampler: data.sampler || ''
    })
  } catch (error) { console.error('获取土壤记录详情失败', error) }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, {
    id: null, plotId: null, sampleCode: '', plotName: '',
    sampleDate: '', depth: null, organicMatter: null, totalN: null,
    availableP: null, availableK: null, ph: null, sampler: ''
  })
  if (formRef.value) formRef.value.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    formLoading.value = true
    try {
      const submitData = { ...formData }
      if (isEdit.value) {
        await request.put('/farmland/soil/' + formData.id, submitData)
        ElMessage.success('土壤记录更新成功')
      } else {
        await request.post('/farmland/soil', submitData)
        ElMessage.success('土壤记录创建成功')
      }
      dialogVisible.value = false; fetchData()
    } catch (error) { console.error('提交失败', error) }
    finally { formLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除采样编号为「${row.sampleCode}」的记录吗？`, '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try {
        await request.delete('/farmland/soil/' + row.id)
        ElMessage.success('删除成功')
        if (tableData.value.length === 1 && page.value > 1) page.value--
        fetchData()
      } catch (error) { console.error('删除失败', error) }
    }).catch(() => {})
}

onMounted(() => { fetchPlotOptions(); fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">土壤信息</h2>
    </div>

    <!-- 搜索卡片 -->
    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="地块">
          <el-select v-model="searchForm.plotId" placeholder="请选择地块" clearable filterable style="width: 200px;">
            <el-option v-for="item in plotOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="采样日期">
          <el-date-picker v-model="searchForm.dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 260px;" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          <el-button type="success" :icon="TrendCharts" @click="fetchTrend" :loading="trendLoading">养分趋势</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格卡片 -->
    <div class="table-card">
      <div class="table-toolbar">
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增记录</el-button>
      </div>
      <el-table v-loading="tableLoading" :data="tableData" border stripe style="width: 100%;" :header-cell-style="{ background: '#f5f7fa', color: '#2d3436', fontWeight: 600 }" empty-text="暂无土壤记录">
        <el-table-column prop="sampleCode" label="采样编号" min-width="130" />
        <el-table-column prop="plotName" label="地块名称" min-width="130" show-overflow-tooltip />
        <el-table-column prop="sampleDate" label="采样日期" width="110" align="center" />
        <el-table-column prop="depth" label="深度(cm)" width="90" align="center" />
        <el-table-column prop="organicMatter" label="有机质(g/kg)" width="110" align="center" />
        <el-table-column prop="totalN" label="全氮(g/kg)" width="100" align="center" />
        <el-table-column prop="availableP" label="有效磷(mg/kg)" width="120" align="center" />
        <el-table-column prop="availableK" label="速效钾(mg/kg)" width="120" align="center" />
        <el-table-column prop="ph" label="pH" width="80" align="center" />
        <el-table-column prop="sampler" label="采样人" width="100" align="center" />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10,20,50,100]" layout="total, sizes, prev, pager, next, jumper" background @size-change="handleSizeChange" @current-change="handleCurrentChange" />
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="110px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="地块" prop="plotId">
              <el-select v-model="formData.plotId" placeholder="请选择地块" filterable style="width: 100%;">
                <el-option v-for="item in plotOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="采样编号" prop="sampleCode">
              <el-input v-model="formData.sampleCode" placeholder="请输入采样编号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="采样日期" prop="sampleDate">
              <el-date-picker v-model="formData.sampleDate" type="date" placeholder="请选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="采样深度(cm)" prop="depth">
              <el-input-number v-model="formData.depth" :precision="1" :min="0" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="有机质(g/kg)" prop="organicMatter">
              <el-input-number v-model="formData.organicMatter" :precision="2" :min="0" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="全氮(g/kg)" prop="totalN">
              <el-input-number v-model="formData.totalN" :precision="2" :min="0" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="有效磷(mg/kg)" prop="availableP">
              <el-input-number v-model="formData.availableP" :precision="2" :min="0" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="速效钾(mg/kg)" prop="availableK">
              <el-input-number v-model="formData.availableK" :precision="2" :min="0" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="pH" prop="ph">
              <el-input-number v-model="formData.ph" :precision="1" :min="0" :max="14" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="采样人" prop="sampler">
              <el-input v-model="formData.sampler" placeholder="请输入采样人" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="formLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 趋势图对话框 -->
    <el-dialog v-model="trendVisible" title="养分趋势分析" width="800px" :close-on-click-modal="false" destroy-on-close>
      <div class="trend-selector">
        <span>选择指标：</span>
        <el-select v-model="trendIndicator" placeholder="选择指标" style="width: 200px;">
          <el-option v-for="item in indicatorOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </div>
      <div v-loading="trendLoading" style="min-height: 300px;">
        <v-chart v-if="trendOption.series" :option="trendOption" style="height: 400px;" autoresize />
        <el-empty v-else description="暂无趋势数据，请先选择地块查询" />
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
.trend-selector { display: flex; align-items: center; gap: 8px; margin-bottom: 20px; }
:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
:deep(.el-button--success) { --el-button-bg-color: #52b788; --el-button-border-color: #52b788; }
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #2d6a4f; }
</style>
