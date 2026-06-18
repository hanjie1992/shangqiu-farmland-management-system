<script setup>
/**
 * 种植计划管理页面
 * 功能：种植计划CRUD、按状态统计面积
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索条件 ====================
const searchForm = reactive({ plotId: null, year: '', status: '' })

// ==================== 分页 ====================
const page = ref(1); const size = ref(10); const total = ref(0)

// ==================== 表格数据 ====================
const tableData = ref([]); const tableLoading = ref(false)

// ==================== 面积统计 ====================
const areaStats = reactive({ totalPlanned: 0, totalActual: 0, plannedCount: 0, inProgressCount: 0, harvestedCount: 0 })

// ==================== 对话框 ====================
const dialogVisible = ref(false); const dialogTitle = ref('新增种植计划'); const isEdit = ref(false)
const formLoading = ref(false); const formRef = ref(null)

const formData = reactive({
  id: null, plotId: null, varietyId: null, year: '', season: '',
  plannedArea: null, actualArea: null, sowingDate: '', harvestDate: '',
  yield: null, status: 'PLANNED'
})

const formRules = {
  plotId: [{ required: true, message: '请选择地块', trigger: 'change' }],
  year: [{ required: true, message: '请选择年份', trigger: 'change' }],
  plannedArea: [{ required: true, message: '请输入计划面积', trigger: 'blur' }]
}

// ==================== 下拉选项 ====================
const plotOptions = ref([])
const varietyOptions = ref([])
const yearOptions = (() => { const y = new Date().getFullYear(); return Array.from({ length: 5 }, (_, i) => y - 2 + i) })()
const seasonOptions = [{ label: '春季', value: '春季' }, { label: '夏季', value: '夏季' }, { label: '秋季', value: '秋季' }, { label: '冬季', value: '冬季' }]
const statusOptions = [
  { label: '已规划', value: 'PLANNED' }, { label: '进行中', value: 'IN_PROGRESS' },
  { label: '已收获', value: 'HARVESTED' }, { label: '已取消', value: 'CANCELLED' }
]
const statusTagMap = { PLANNED: 'info', IN_PROGRESS: 'warning', HARVESTED: 'success', CANCELLED: 'danger' }
const statusLabelMap = { PLANNED: '已规划', IN_PROGRESS: '进行中', HARVESTED: '已收获', CANCELLED: '已取消' }

// ==================== 方法 ====================

const fetchPlotOptions = async () => {
  try {
    const res = await request.get('/farmland/plot/page', { params: { page: 1, size: 1000 } })
    plotOptions.value = (res.data.content || []).map(p => ({ label: p.name, value: p.id }))
  } catch (e) { console.error('获取地块列表失败', e) }
}

const fetchVarietyOptions = async () => {
  try {
    const res = await request.get('/crop/variety/page', { params: { page: 1, size: 1000 } })
    varietyOptions.value = (res.data.content || []).map(v => ({ label: v.name, value: v.id }))
  } catch (e) { console.error('获取品种列表失败', e) }
}

const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.plotId) params.plotId = searchForm.plotId
    if (searchForm.year) params.year = searchForm.year
    if (searchForm.status) params.status = searchForm.status
    const res = await request.get('/crop/plan/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (e) { console.error('获取种植计划失败', e); tableData.value = []; total.value = 0 }
  finally { tableLoading.value = false }
}

const fetchStats = async () => {
  try {
    const year = searchForm.year || new Date().getFullYear()
    const res = await request.get('/crop/plan/stats', { params: { year } })
    if (res.data) Object.assign(areaStats, res.data)
    // 也从当前数据显示面积统计
    const plans = tableData.value
    areaStats.totalPlanned = plans.reduce((s, p) => s + (p.plannedArea || 0), 0).toFixed(2)
    areaStats.totalActual = plans.reduce((s, p) => s + (p.actualArea || 0), 0).toFixed(2)
  } catch (e) { console.error('获取统计失败', e) }
}

const handleSearch = () => { page.value = 1; fetchData().then(fetchStats) }
const handleReset = () => { searchForm.plotId = null; searchForm.year = ''; searchForm.status = ''; page.value = 1; fetchData() }
const handleSizeChange = (v) => { size.value = v; page.value = 1; fetchData() }
const handleCurrentChange = (v) => { page.value = v; fetchData() }

const handleAdd = () => { isEdit.value = false; dialogTitle.value = '新增种植计划'; resetForm(); dialogVisible.value = true }

const handleEdit = async (row) => {
  isEdit.value = true; dialogTitle.value = '编辑种植计划'
  try {
    const res = await request.get('/crop/plan/' + row.id)
    const d = res.data
    Object.assign(formData, {
      id: d.id, plotId: d.plotId || null, varietyId: d.varietyId || null,
      year: d.year || '', season: d.season || '', plannedArea: d.plannedArea || null,
      actualArea: d.actualArea || null, sowingDate: d.sowingDate || '',
      harvestDate: d.harvestDate || '', yield: d.yield || null, status: d.status || 'PLANNED'
    })
  } catch (e) { console.error('获取计划详情失败', e) }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, { id: null, plotId: null, varietyId: null, year: '', season: '', plannedArea: null, actualArea: null, sowingDate: '', harvestDate: '', yield: null, status: 'PLANNED' })
  if (formRef.value) formRef.value.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    formLoading.value = true
    try {
      if (isEdit.value) { await request.put('/crop/plan/' + formData.id, { ...formData }); ElMessage.success('计划更新成功') }
      else { await request.post('/crop/plan', { ...formData }); ElMessage.success('计划创建成功') }
      dialogVisible.value = false; fetchData().then(fetchStats)
    } catch (e) { console.error('提交失败', e) }
    finally { formLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该种植计划吗？', '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await request.delete('/crop/plan/' + row.id); ElMessage.success('删除成功'); if (tableData.value.length === 1 && page.value > 1) page.value--; fetchData() }
      catch (e) { console.error('删除失败', e) }
    }).catch(() => {})
}

onMounted(() => { fetchPlotOptions(); fetchVarietyOptions(); fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">种植计划</h2></div>

    <!-- 面积统计 -->
    <div class="stats-row">
      <div class="stat-card"><div class="stat-label">计划总面积</div><div class="stat-value">{{ areaStats.totalPlanned }} <small>亩</small></div></div>
      <div class="stat-card"><div class="stat-label">实际总面积</div><div class="stat-value">{{ areaStats.totalActual }} <small>亩</small></div></div>
    </div>

    <!-- 搜索 -->
    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="地块">
          <el-select v-model="searchForm.plotId" placeholder="请选择地块" clearable filterable style="width:200px;">
            <el-option v-for="item in plotOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="年份">
          <el-select v-model="searchForm.year" placeholder="请选择年份" clearable style="width:130px;">
            <el-option v-for="y in yearOptions" :key="y" :label="String(y)" :value="String(y)" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width:130px;">
            <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button><el-button :icon="Refresh" @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <div class="table-toolbar"><el-button type="primary" :icon="Plus" @click="handleAdd">新增计划</el-button></div>
      <el-table v-loading="tableLoading" :data="tableData" border stripe style="width:100%;" :header-cell-style="{background:'#f5f7fa',color:'#2d3436',fontWeight:600}" empty-text="暂无种植计划">
        <el-table-column prop="plotName" label="地块名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="varietyName" label="品种" min-width="110" />
        <el-table-column prop="year" label="年份" width="80" align="center" />
        <el-table-column prop="season" label="季节" width="80" align="center" />
        <el-table-column prop="plannedArea" label="计划面积(亩)" width="110" align="center" />
        <el-table-column prop="actualArea" label="实际面积(亩)" width="110" align="center" />
        <el-table-column prop="sowingDate" label="播种日期" width="110" align="center" />
        <el-table-column prop="harvestDate" label="预计收获" width="110" align="center" />
        <el-table-column prop="yield" label="产量(kg/亩)" width="110" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{row}"><el-tag :type="statusTagMap[row.status]||'info'" size="small">{{ statusLabelMap[row.status] || row.status }}</el-tag></template>
        </el-table-column>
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
          <el-col :span="12">
            <el-form-item label="地块" prop="plotId"><el-select v-model="formData.plotId" placeholder="请选择地块" filterable style="width:100%;"><el-option v-for="p in plotOptions" :key="p.value" :label="p.label" :value="p.value" /></el-select></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品种" prop="varietyId"><el-select v-model="formData.varietyId" placeholder="请选择品种" filterable style="width:100%;"><el-option v-for="v in varietyOptions" :key="v.value" :label="v.label" :value="v.value" /></el-select></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="年份" prop="year"><el-select v-model="formData.year" placeholder="请选择年份" style="width:100%;"><el-option v-for="y in yearOptions" :key="y" :label="String(y)" :value="String(y)" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="季节" prop="season"><el-select v-model="formData.season" placeholder="请选择季节" style="width:100%;"><el-option v-for="s in seasonOptions" :key="s.value" :label="s.label" :value="s.value" /></el-select></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="计划面积(亩)" prop="plannedArea"><el-input-number v-model="formData.plannedArea" :precision="2" :min="0" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="实际面积(亩)" prop="actualArea"><el-input-number v-model="formData.actualArea" :precision="2" :min="0" style="width:100%;" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="播种日期" prop="sowingDate"><el-date-picker v-model="formData.sowingDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="预计收获" prop="harvestDate"><el-date-picker v-model="formData.harvestDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width:100%;" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="产量(kg/亩)" prop="yield"><el-input-number v-model="formData.yield" :precision="1" :min="0" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态" prop="status">
            <el-select v-model="formData.status" style="width:100%;"><el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" /></el-select>
          </el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取 消</el-button><el-button type="primary" :loading="formLoading" @click="handleSubmit">确 定</el-button></template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.page-header { display: flex; align-items: center; justify-content: space-between; }
.page-title { font-size: 20px; font-weight: 600; color: #2d3436; margin: 0; padding-left: 12px; border-left: 4px solid #2d6a4f; }
.stats-row { display: flex; gap: 16px; }
.stat-card { flex: 1; background: linear-gradient(135deg,#2d6a4f,#40916c); border-radius: 12px; padding: 16px 24px; color: #fff; box-shadow: 0 4px 16px rgba(45,106,79,0.2); }
.stat-label { font-size: 14px; opacity: 0.9; margin-bottom: 4px; }
.stat-value { font-size: 26px; font-weight: 700; }
.stat-value small { font-size: 13px; font-weight: 400; opacity: 0.8; }
.search-card { background: #fff; border-radius: 12px; padding: 20px 24px 4px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.search-card :deep(.el-form-item) { margin-bottom: 16px; }
.table-card { background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.table-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #2d6a4f; }
</style>
