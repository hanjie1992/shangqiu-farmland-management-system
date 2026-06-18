<script setup>
/**
 * 水源管理页面
 * 功能：水源信息CRUD
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索 ====================
const searchForm = reactive({ sourceType: '' })

// ==================== 分页 ====================
const page = ref(1); const size = ref(10); const total = ref(0)
const tableData = ref([]); const tableLoading = ref(false)

// ==================== 对话框 ====================
const dialogVisible = ref(false); const dialogTitle = ref('新增水源'); const isEdit = ref(false)
const formLoading = ref(false); const formRef = ref(null)

const formData = reactive({
  id: null, code: '', name: '', sourceType: '', totalCapacity: null,
  currentCapacity: null, status: 1, location: '', manager: '', remark: ''
})

const formRules = {
  code: [{ required: true, message: '请输入编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  sourceType: [{ required: true, message: '请选择水源类型', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// ==================== 下拉选项 ====================
const sourceTypeOptions = [
  { label: '机井', value: '机井' }, { label: '河流', value: '河流' },
  { label: '水库', value: '水库' }, { label: '引黄', value: '引黄' },
  { label: '坑塘', value: '坑塘' }
]
const statusOptions = [
  { label: '使用中', value: 1 }, { label: '停用', value: 0 }, { label: '维护中', value: 2 }
]
const statusTagMap = { 0: 'danger', 1: 'success', 2: 'warning' }
const statusLabelMap = { 0: '停用', 1: '使用中', 2: '维护中' }

// ==================== 方法 ====================

const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.sourceType) params.sourceType = searchForm.sourceType
    const res = await request.get('/irrigation/source/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (e) { console.error('获取水源列表失败', e); tableData.value = []; total.value = 0 }
  finally { tableLoading.value = false }
}

const handleSearch = () => { page.value = 1; fetchData() }
const handleReset = () => { searchForm.sourceType = ''; page.value = 1; fetchData() }
const handleSizeChange = (v) => { size.value = v; page.value = 1; fetchData() }
const handleCurrentChange = (v) => { page.value = v; fetchData() }

const handleAdd = () => { isEdit.value = false; dialogTitle.value = '新增水源'; resetForm(); dialogVisible.value = true }

const handleEdit = async (row) => {
  isEdit.value = true; dialogTitle.value = '编辑水源'
  try {
    const res = await request.get('/irrigation/source/' + row.id)
    const d = res.data
    Object.assign(formData, {
      id: d.id, code: d.code || '', name: d.name || '', sourceType: d.sourceType || '',
      totalCapacity: d.totalCapacity || null, currentCapacity: d.currentCapacity || null,
      status: d.status !== undefined ? d.status : 1, location: d.location || '',
      manager: d.manager || '', remark: d.remark || ''
    })
  } catch (e) { console.error('获取水源详情失败', e) }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, { id: null, code: '', name: '', sourceType: '', totalCapacity: null, currentCapacity: null, status: 1, location: '', manager: '', remark: '' })
  if (formRef.value) formRef.value.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return; formLoading.value = true
    try {
      if (isEdit.value) { await request.put('/irrigation/source/' + formData.id, { ...formData }); ElMessage.success('水源更新成功') }
      else { await request.post('/irrigation/source', { ...formData }); ElMessage.success('水源创建成功') }
      dialogVisible.value = false; fetchData()
    } catch (e) { console.error('提交失败', e) }
    finally { formLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除水源「${row.name}」吗？`, '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await request.delete('/irrigation/source/' + row.id); ElMessage.success('删除成功'); if (tableData.value.length === 1 && page.value > 1) page.value--; fetchData() }
      catch (e) { console.error('删除失败', e) }
    }).catch(() => {})
}

onMounted(() => { fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">水源管理</h2></div>

    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="水源类型">
          <el-select v-model="searchForm.sourceType" placeholder="请选择水源类型" clearable style="width:180px;">
            <el-option v-for="t in sourceTypeOptions" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button><el-button :icon="Refresh" @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-toolbar"><el-button type="primary" :icon="Plus" @click="handleAdd">新增水源</el-button></div>
      <el-table v-loading="tableLoading" :data="tableData" border stripe style="width:100%;" :header-cell-style="{background:'#f5f7fa',color:'#2d3436',fontWeight:600}" empty-text="暂无水源数据">
        <el-table-column prop="code" label="编号" min-width="120" />
        <el-table-column prop="name" label="名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="sourceType" label="类型" width="100" align="center">
          <template #default="{row}"><el-tag size="small">{{ row.sourceType }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="totalCapacity" label="总容量(m³)" width="120" align="center" />
        <el-table-column prop="currentCapacity" label="当前容量(m³)" width="120" align="center" />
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="110px">
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="编号" prop="code"><el-input v-model="formData.code" placeholder="请输入编号" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="名称" prop="name"><el-input v-model="formData.name" placeholder="请输入名称" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="类型" prop="sourceType"><el-select v-model="formData.sourceType" placeholder="请选择类型" style="width:100%;"><el-option v-for="t in sourceTypeOptions" :key="t.value" :label="t.label" :value="t.value" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态" prop="status"><el-select v-model="formData.status" placeholder="请选择状态" style="width:100%;"><el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" /></el-select></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="总容量(m³)" prop="totalCapacity"><el-input-number v-model="formData.totalCapacity" :precision="1" :min="0" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="当前容量(m³)" prop="currentCapacity"><el-input-number v-model="formData.currentCapacity" :precision="1" :min="0" style="width:100%;" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="位置" prop="location"><el-input v-model="formData.location" placeholder="请输入位置信息" /></el-form-item>
        <el-form-item label="负责人" prop="manager"><el-input v-model="formData.manager" placeholder="请输入负责人" /></el-form-item>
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
