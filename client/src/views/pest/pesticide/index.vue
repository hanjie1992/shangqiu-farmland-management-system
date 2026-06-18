<script setup>
/**
 * 农药台账管理页面
 * 功能：农药使用记录的CRUD
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索 ====================
const searchForm = reactive({ plotId: null, dateRange: [] })

// ==================== 分页 ====================
const page = ref(1); const size = ref(10); const total = ref(0)
const tableData = ref([]); const tableLoading = ref(false)

// ==================== 对话框 ====================
const dialogVisible = ref(false); const dialogTitle = ref('新增农药记录'); const isEdit = ref(false)
const formLoading = ref(false); const formRef = ref(null)

const formData = reactive({
  id: null, plotId: null, pesticideName: '', type: '', dosage: null, unit: '公斤',
  applicationDate: '', target: '', safetyInterval: null, operator: '', remark: ''
})

const formRules = {
  plotId: [{ required: true, message: '请选择地块', trigger: 'change' }],
  pesticideName: [{ required: true, message: '请输入农药名称', trigger: 'blur' }],
  applicationDate: [{ required: true, message: '请选择施用日期', trigger: 'change' }]
}

// ==================== 下拉选项 ====================
const plotOptions = ref([])
const typeOptions = [
  { label: '杀虫剂', value: '杀虫剂' }, { label: '杀菌剂', value: '杀菌剂' },
  { label: '除草剂', value: '除草剂' }, { label: '杀螨剂', value: '杀螨剂' },
  { label: '植物生长调节剂', value: '植物生长调节剂' }
]
const unitOptions = [
  { label: '公斤', value: '公斤' }, { label: '升', value: '升' },
  { label: '克', value: '克' }, { label: '毫升', value: '毫升' }
]

// ==================== 方法 ====================

const fetchPlotOptions = async () => {
  try {
    const res = await request.get('/farmland/plot/page', { params: { page: 1, size: 1000 } })
    plotOptions.value = (res.data.content || []).map(p => ({ label: p.name, value: p.id }))
  } catch (e) { console.error('获取地块列表失败', e) }
}

const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.plotId) params.plotId = searchForm.plotId
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]; params.endDate = searchForm.dateRange[1]
    }
    const res = await request.get('/pest/pesticide/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (e) { console.error('获取农药记录失败', e); tableData.value = []; total.value = 0 }
  finally { tableLoading.value = false }
}

const handleSearch = () => { page.value = 1; fetchData() }
const handleReset = () => { searchForm.plotId = null; searchForm.dateRange = []; page.value = 1; fetchData() }
const handleSizeChange = (v) => { size.value = v; page.value = 1; fetchData() }
const handleCurrentChange = (v) => { page.value = v; fetchData() }

const handleAdd = () => { isEdit.value = false; dialogTitle.value = '新增农药记录'; resetForm(); dialogVisible.value = true }

const handleEdit = async (row) => {
  isEdit.value = true; dialogTitle.value = '编辑农药记录'
  try {
    const res = await request.get('/pest/pesticide/' + row.id)
    const d = res.data
    Object.assign(formData, {
      id: d.id, plotId: d.plotId || null, pesticideName: d.pesticideName || '',
      type: d.type || '', dosage: d.dosage || null, unit: d.unit || '公斤',
      applicationDate: d.applicationDate || '', target: d.target || '',
      safetyInterval: d.safetyInterval || null, operator: d.operator || '', remark: d.remark || ''
    })
  } catch (e) { console.error('获取详情失败', e) }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, { id: null, plotId: null, pesticideName: '', type: '', dosage: null, unit: '公斤', applicationDate: '', target: '', safetyInterval: null, operator: '', remark: '' })
  if (formRef.value) formRef.value.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return; formLoading.value = true
    try {
      if (isEdit.value) { await request.put('/pest/pesticide/' + formData.id, { ...formData }); ElMessage.success('记录更新成功') }
      else { await request.post('/pest/pesticide', { ...formData }); ElMessage.success('记录创建成功') }
      dialogVisible.value = false; fetchData()
    } catch (e) { console.error('提交失败', e) }
    finally { formLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除农药「${row.pesticideName}」的记录吗？`, '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await request.delete('/pest/pesticide/' + row.id); ElMessage.success('删除成功'); if (tableData.value.length === 1 && page.value > 1) page.value--; fetchData() }
      catch (e) { console.error('删除失败', e) }
    }).catch(() => {})
}

onMounted(() => { fetchPlotOptions(); fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">农药台账</h2></div>

    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="地块">
          <el-select v-model="searchForm.plotId" placeholder="请选择地块" clearable filterable style="width:200px;"><el-option v-for="p in plotOptions" :key="p.value" :label="p.label" :value="p.value" /></el-select>
        </el-form-item>
        <el-form-item label="施用日期">
          <el-date-picker v-model="searchForm.dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" style="width:240px;" />
        </el-form-item>
        <el-form-item><el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button><el-button :icon="Refresh" @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-toolbar"><el-button type="primary" :icon="Plus" @click="handleAdd">新增记录</el-button></div>
      <el-table v-loading="tableLoading" :data="tableData" border stripe style="width:100%;" :header-cell-style="{background:'#f5f7fa',color:'#2d3436',fontWeight:600}" empty-text="暂无农药记录">
        <el-table-column prop="plotName" label="地块" min-width="120" show-overflow-tooltip />
        <el-table-column prop="pesticideName" label="农药名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="110" align="center">
          <template #default="{row}"><el-tag size="small" :type="row.type==='杀虫剂'?'danger':row.type==='杀菌剂'?'warning':row.type==='除草剂'?'success':'info'">{{ row.type || '-' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="用量" width="100" align="center">
          <template #default="{row}">{{ row.dosage }} {{ row.unit }}</template>
        </el-table-column>
        <el-table-column prop="applicationDate" label="施用日期" width="110" align="center" />
        <el-table-column prop="target" label="防治对象" min-width="110" show-overflow-tooltip />
        <el-table-column prop="safetyInterval" label="安全间隔(天)" width="120" align="center" />
        <el-table-column prop="operator" label="操作人" width="100" align="center" />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{row}"><el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button><el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper"><el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next, jumper" background @size-change="handleSizeChange" @current-change="handleCurrentChange" /></div>
    </div>

    <!-- 对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="110px">
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="地块" prop="plotId"><el-select v-model="formData.plotId" placeholder="请选择地块" filterable style="width:100%;"><el-option v-for="p in plotOptions" :key="p.value" :label="p.label" :value="p.value" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="农药名称" prop="pesticideName"><el-input v-model="formData.pesticideName" placeholder="请输入农药名称" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="类型" prop="type"><el-select v-model="formData.type" placeholder="请选择类型" style="width:100%;"><el-option v-for="t in typeOptions" :key="t.value" :label="t.label" :value="t.value" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="用量" prop="dosage"><el-input v-model="formData.dosage" placeholder="请输入用量" style="width:70%;" /><el-select v-model="formData.unit" style="width:30%;"><el-option v-for="u in unitOptions" :key="u.value" :label="u.label" :value="u.value" /></el-select></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="施用日期" prop="applicationDate"><el-date-picker v-model="formData.applicationDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="操作人" prop="operator"><el-input v-model="formData.operator" placeholder="请输入操作人" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="防治对象" prop="target"><el-input v-model="formData.target" placeholder="请输入防治对象" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="安全间隔(天)" prop="safetyInterval"><el-input-number v-model="formData.safetyInterval" :min="0" style="width:100%;" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="备注" prop="remark"><el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" /></el-form-item>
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
