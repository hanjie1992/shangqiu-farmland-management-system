<script setup>
/**
 * 机井管理页面
 * 功能：机井信息CRUD
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索 ====================
const searchForm = reactive({ waterSourceId: null })

// ==================== 分页 ====================
const page = ref(1); const size = ref(10); const total = ref(0)
const tableData = ref([]); const tableLoading = ref(false)

// ==================== 对话框 ====================
const dialogVisible = ref(false); const dialogTitle = ref('新增机井'); const isEdit = ref(false)
const formLoading = ref(false); const formRef = ref(null)

const formData = reactive({
  id: null, waterSourceId: null, code: '', depth: null, waterOutput: null,
  pumpPower: null, irrigableArea: null, buildYear: null, status: 1,
  maintenanceDate: '', remark: ''
})

const formRules = {
  waterSourceId: [{ required: true, message: '请选择水源', trigger: 'change' }],
  code: [{ required: true, message: '请输入编号', trigger: 'blur' }]
}

// ==================== 下拉选项 ====================
const sourceOptions = ref([])
const statusOptions = [
  { label: '使用中', value: 1 }, { label: '停用', value: 0 }, { label: '维护中', value: 2 }
]
const statusTagMap = { 0: 'danger', 1: 'success', 2: 'warning' }
const statusLabelMap = { 0: '停用', 1: '使用中', 2: '维护中' }

// ==================== 方法 ====================

const fetchSourceOptions = async () => {
  try {
    const res = await request.get('/irrigation/source/page', { params: { page: 1, size: 1000 } })
    sourceOptions.value = (res.data.content || []).map(s => ({ label: s.name, value: s.id }))
  } catch (e) { console.error('获取水源列表失败', e) }
}

const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.waterSourceId) params.waterSourceId = searchForm.waterSourceId
    const res = await request.get('/irrigation/well/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (e) { console.error('获取机井列表失败', e); tableData.value = []; total.value = 0 }
  finally { tableLoading.value = false }
}

const handleSearch = () => { page.value = 1; fetchData() }
const handleReset = () => { searchForm.waterSourceId = null; page.value = 1; fetchData() }
const handleSizeChange = (v) => { size.value = v; page.value = 1; fetchData() }
const handleCurrentChange = (v) => { page.value = v; fetchData() }

const handleAdd = () => { isEdit.value = false; dialogTitle.value = '新增机井'; resetForm(); dialogVisible.value = true }

const handleEdit = async (row) => {
  isEdit.value = true; dialogTitle.value = '编辑机井'
  try {
    const res = await request.get('/irrigation/well/' + row.id)
    const d = res.data
    Object.assign(formData, {
      id: d.id, waterSourceId: d.waterSourceId || null, code: d.code || '',
      depth: d.depth || null, waterOutput: d.waterOutput || null,
      pumpPower: d.pumpPower || null, irrigableArea: d.irrigableArea || null,
      buildYear: d.buildYear || null, status: d.status !== undefined ? d.status : 1,
      maintenanceDate: d.maintenanceDate || '', remark: d.remark || ''
    })
  } catch (e) { console.error('获取机井详情失败', e) }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, { id: null, waterSourceId: null, code: '', depth: null, waterOutput: null, pumpPower: null, irrigableArea: null, buildYear: null, status: 1, maintenanceDate: '', remark: '' })
  if (formRef.value) formRef.value.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return; formLoading.value = true
    try {
      if (isEdit.value) { await request.put('/irrigation/well/' + formData.id, { ...formData }); ElMessage.success('机井更新成功') }
      else { await request.post('/irrigation/well', { ...formData }); ElMessage.success('机井创建成功') }
      dialogVisible.value = false; fetchData()
    } catch (e) { console.error('提交失败', e) }
    finally { formLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除机井「${row.code}」吗？`, '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await request.delete('/irrigation/well/' + row.id); ElMessage.success('删除成功'); if (tableData.value.length === 1 && page.value > 1) page.value--; fetchData() }
      catch (e) { console.error('删除失败', e) }
    }).catch(() => {})
}

onMounted(() => { fetchSourceOptions(); fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">机井管理</h2></div>

    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="所属水源">
          <el-select v-model="searchForm.waterSourceId" placeholder="请选择水源" clearable filterable style="width:200px;"><el-option v-for="s in sourceOptions" :key="s.value" :label="s.label" :value="s.value" /></el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button><el-button :icon="Refresh" @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-toolbar"><el-button type="primary" :icon="Plus" @click="handleAdd">新增机井</el-button></div>
      <el-table v-loading="tableLoading" :data="tableData" border stripe style="width:100%;" :header-cell-style="{background:'#f5f7fa',color:'#2d3436',fontWeight:600}" empty-text="暂无机井数据">
        <el-table-column prop="code" label="编号" min-width="120" />
        <el-table-column prop="depth" label="井深(m)" width="100" align="center" />
        <el-table-column prop="waterOutput" label="出水量(m³/h)" width="110" align="center" />
        <el-table-column prop="pumpPower" label="水泵功率(kW)" width="120" align="center" />
        <el-table-column prop="irrigableArea" label="可灌溉面积(亩)" width="130" align="center" />
        <el-table-column prop="buildYear" label="建设年份" width="90" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{row}"><el-tag :type="statusTagMap[row.status]||'info'" size="small">{{ statusLabelMap[row.status] || row.status }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="maintenanceDate" label="维护日期" width="110" align="center" />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{row}"><el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button><el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper"><el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next, jumper" background @size-change="handleSizeChange" @current-change="handleCurrentChange" /></div>
    </div>

    <!-- 对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="所属水源" prop="waterSourceId"><el-select v-model="formData.waterSourceId" placeholder="请选择" filterable style="width:100%;"><el-option v-for="s in sourceOptions" :key="s.value" :label="s.label" :value="s.value" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="编号" prop="code"><el-input v-model="formData.code" placeholder="请输入编号" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="井深(m)" prop="depth"><el-input-number v-model="formData.depth" :precision="1" :min="0" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="出水量(m³/h)" prop="waterOutput"><el-input-number v-model="formData.waterOutput" :precision="1" :min="0" style="width:100%;" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="水泵功率(kW)" prop="pumpPower"><el-input-number v-model="formData.pumpPower" :precision="1" :min="0" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="可灌溉面积(亩)" prop="irrigableArea"><el-input-number v-model="formData.irrigableArea" :precision="1" :min="0" style="width:100%;" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="建设年份" prop="buildYear"><el-input-number v-model="formData.buildYear" :min="1950" :max="2100" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态" prop="status"><el-select v-model="formData.status" style="width:100%;"><el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" /></el-select></el-form-item></el-col>
        </el-row>
        <el-form-item label="维护日期" prop="maintenanceDate"><el-date-picker v-model="formData.maintenanceDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width:100%;" /></el-form-item>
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
