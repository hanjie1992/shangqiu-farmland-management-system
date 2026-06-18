<script setup>
/**
 * 病虫害监测记录页面
 * 功能：监测记录查询、新增、编辑、删除、地图数据展示
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索 ====================
const searchForm = reactive({ plotId: null, pestId: null, severity: '', dateRange: [] })

// ==================== 分页 ====================
const page = ref(1); const size = ref(10); const total = ref(0)
const tableData = ref([]); const tableLoading = ref(false)

// ==================== 对话框 ====================
const dialogVisible = ref(false); const dialogTitle = ref('新增监测记录'); const isEdit = ref(false)
const formLoading = ref(false); const formRef = ref(null)

const formData = reactive({
  id: null, plotId: null, pestId: null, severity: 'MEDIUM', affectedArea: null,
  reportDate: '', reporter: '', isConfirmed: false, description: ''
})

const formRules = {
  plotId: [{ required: true, message: '请选择地块', trigger: 'change' }],
  pestId: [{ required: true, message: '请选择病虫害', trigger: 'change' }],
  severity: [{ required: true, message: '请选择严重程度', trigger: 'change' }],
  reportDate: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

// ==================== 下拉选项 ====================
const plotOptions = ref([])
const pestOptions = ref([])
const severityOptions = [
  { label: '轻度', value: 'LOW' }, { label: '中度', value: 'MEDIUM' }, { label: '重度', value: 'HIGH' }
]
const severityTagMap = { HIGH: 'danger', MEDIUM: 'warning', LOW: 'success' }
const severityLabelMap = { HIGH: '重度', MEDIUM: '中度', LOW: '轻度' }

// ==================== 方法 ====================

const fetchPlotOptions = async () => {
  try {
    const res = await request.get('/farmland/plot/page', { params: { page: 1, size: 1000 } })
    plotOptions.value = (res.data.content || []).map(p => ({ label: p.name, value: p.id }))
  } catch (e) { console.error('获取地块列表失败', e) }
}

const fetchPestOptions = async () => {
  try {
    const res = await request.get('/pest/knowledge/page', { params: { page: 1, size: 1000 } })
    pestOptions.value = (res.data.content || []).map(p => ({ label: p.name, value: p.id }))
  } catch (e) { console.error('获取病虫害列表失败', e) }
}

const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.plotId) params.plotId = searchForm.plotId
    if (searchForm.pestId) params.pestId = searchForm.pestId
    if (searchForm.severity) params.severity = searchForm.severity
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]; params.endDate = searchForm.dateRange[1]
    }
    const res = await request.get('/pest/monitor/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (e) { console.error('获取监测记录失败', e); tableData.value = []; total.value = 0 }
  finally { tableLoading.value = false }
}

const handleSearch = () => { page.value = 1; fetchData() }
const handleReset = () => { Object.assign(searchForm, { plotId: null, pestId: null, severity: '', dateRange: [] }); page.value = 1; fetchData() }
const handleSizeChange = (v) => { size.value = v; page.value = 1; fetchData() }
const handleCurrentChange = (v) => { page.value = v; fetchData() }

const handleAdd = () => { isEdit.value = false; dialogTitle.value = '新增监测记录'; resetForm(); dialogVisible.value = true }

const handleEdit = async (row) => {
  isEdit.value = true; dialogTitle.value = '编辑监测记录'
  try {
    const res = await request.get('/pest/monitor/' + row.id)
    const d = res.data
    Object.assign(formData, {
      id: d.id, plotId: d.plotId || null, pestId: d.pestId || null,
      severity: d.severity || 'MEDIUM', affectedArea: d.affectedArea || null,
      reportDate: d.reportDate || '', reporter: d.reporter || '',
      isConfirmed: d.isConfirmed || false, description: d.description || ''
    })
  } catch (e) { console.error('获取详情失败', e) }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, { id: null, plotId: null, pestId: null, severity: 'MEDIUM', affectedArea: null, reportDate: '', reporter: '', isConfirmed: false, description: '' })
  if (formRef.value) formRef.value.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return; formLoading.value = true
    try {
      if (isEdit.value) { await request.put('/pest/monitor/' + formData.id, { ...formData }); ElMessage.success('记录更新成功') }
      else { await request.post('/pest/monitor', { ...formData }); ElMessage.success('记录创建成功') }
      dialogVisible.value = false; fetchData()
    } catch (e) { console.error('提交失败', e) }
    finally { formLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该监测记录吗？', '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await request.delete('/pest/monitor/' + row.id); ElMessage.success('删除成功'); if (tableData.value.length === 1 && page.value > 1) page.value--; fetchData() }
      catch (e) { console.error('删除失败', e) }
    }).catch(() => {})
}

onMounted(() => { fetchPlotOptions(); fetchPestOptions(); fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">监测记录</h2></div>

    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="地块">
          <el-select v-model="searchForm.plotId" placeholder="请选择地块" clearable filterable style="width:180px;"><el-option v-for="p in plotOptions" :key="p.value" :label="p.label" :value="p.value" /></el-select>
        </el-form-item>
        <el-form-item label="病虫害">
          <el-select v-model="searchForm.pestId" placeholder="请选择病虫害" clearable filterable style="width:180px;"><el-option v-for="p in pestOptions" :key="p.value" :label="p.label" :value="p.value" /></el-select>
        </el-form-item>
        <el-form-item label="严重程度">
          <el-select v-model="searchForm.severity" placeholder="请选择" clearable style="width:130px;"><el-option v-for="s in severityOptions" :key="s.value" :label="s.label" :value="s.value" /></el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="searchForm.dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" style="width:240px;" />
        </el-form-item>
        <el-form-item><el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button><el-button :icon="Refresh" @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-toolbar"><el-button type="primary" :icon="Plus" @click="handleAdd">新增记录</el-button></div>
      <el-table v-loading="tableLoading" :data="tableData" border stripe style="width:100%;" :header-cell-style="{background:'#f5f7fa',color:'#2d3436',fontWeight:600}" empty-text="暂无监测记录">
        <el-table-column prop="plotName" label="地块" min-width="120" show-overflow-tooltip />
        <el-table-column prop="pestName" label="病虫害名称" min-width="120" show-overflow-tooltip />
        <el-table-column label="严重程度" width="100" align="center">
          <template #default="{row}"><el-tag :type="severityTagMap[row.severity]||'info'" size="small">{{ severityLabelMap[row.severity] || row.severity }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="affectedArea" label="影响面积(亩)" width="120" align="center" />
        <el-table-column prop="reportDate" label="上报日期" width="110" align="center" />
        <el-table-column prop="reporter" label="上报人" width="100" align="center" />
        <el-table-column label="是否确认" width="90" align="center">
          <template #default="{row}"><el-tag :type="row.isConfirmed ? 'success' : 'info'" size="small">{{ row.isConfirmed ? '已确认' : '待确认' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{row}"><el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button><el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper"><el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next, jumper" background @size-change="handleSizeChange" @current-change="handleCurrentChange" /></div>
    </div>

    <!-- 对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="地块" prop="plotId"><el-select v-model="formData.plotId" placeholder="请选择地块" filterable style="width:100%;"><el-option v-for="p in plotOptions" :key="p.value" :label="p.label" :value="p.value" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="病虫害" prop="pestId"><el-select v-model="formData.pestId" placeholder="请选择病虫害" filterable style="width:100%;"><el-option v-for="p in pestOptions" :key="p.value" :label="p.label" :value="p.value" /></el-select></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="严重程度" prop="severity">
              <el-radio-group v-model="formData.severity">
                <el-radio-button value="LOW" style="--el-radio-button-checked-bg-color:#52b788;--el-radio-button-checked-border-color:#52b788;">轻度</el-radio-button>
                <el-radio-button value="MEDIUM" style="--el-radio-button-checked-bg-color:#f4a261;--el-radio-button-checked-border-color:#f4a261;">中度</el-radio-button>
                <el-radio-button value="HIGH" style="--el-radio-button-checked-bg-color:#e63946;--el-radio-button-checked-border-color:#e63946;">重度</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12"><el-form-item label="影响面积(亩)" prop="affectedArea"><el-input-number v-model="formData.affectedArea" :precision="2" :min="0" style="width:100%;" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="上报日期" prop="reportDate"><el-date-picker v-model="formData.reportDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="上报人" prop="reporter"><el-input v-model="formData.reporter" placeholder="请输入上报人" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="是否确认" prop="isConfirmed"><el-switch v-model="formData.isConfirmed" active-text="已确认" inactive-text="待确认" /></el-form-item>
        <el-form-item label="描述" prop="description"><el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入详情描述" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取 消</el-button><el-button type="primary" :loading="formLoading" @click="handleSubmit">确 定</el-button></template>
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
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #2d6a4f; }
</style>
