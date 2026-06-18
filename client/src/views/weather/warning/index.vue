<script setup>
/**
 * 灾害预警页面
 * 功能：预警信息查询、活跃预警横幅、新增编辑删除
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Warning } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索 ====================
const searchForm = reactive({ warningType: '', warningLevel: '' })

// ==================== 分页 ====================
const page = ref(1); const size = ref(10); const total = ref(0)
const tableData = ref([]); const tableLoading = ref(false)

// ==================== 活跃预警 ====================
const activeWarnings = ref([])

// ==================== 对话框 ====================
const dialogVisible = ref(false); const dialogTitle = ref('新增预警'); const isEdit = ref(false)
const formLoading = ref(false); const formRef = ref(null)

const formData = reactive({
  id: null, warningType: '', warningLevel: '', title: '', content: '',
  affectedArea: '', warningTime: '', startTime: '', endTime: '', isPushed: false
})

const formRules = {
  title: [{ required: true, message: '请输入预警标题', trigger: 'blur' }],
  warningType: [{ required: true, message: '请选择预警类型', trigger: 'change' }],
  warningLevel: [{ required: true, message: '请选择预警等级', trigger: 'change' }]
}

// ==================== 下拉选项 ====================
const typeOptions = [
  { label: '暴雨', value: '暴雨' }, { label: '干旱', value: '干旱' },
  { label: '冰雹', value: '冰雹' }, { label: '大风', value: '大风' },
  { label: '霜冻', value: '霜冻' }, { label: '高温', value: '高温' },
  { label: '寒潮', value: '寒潮' }, { label: '暴雪', value: '暴雪' }
]
const levelOptions = [
  { label: '红色预警', value: 'RED' }, { label: '橙色预警', value: 'ORANGE' },
  { label: '黄色预警', value: 'YELLOW' }, { label: '蓝色预警', value: 'BLUE' }
]
const levelTagMap = { RED: 'danger', ORANGE: 'warning', YELLOW: 'warning', BLUE: '' }
const levelColorMap = { RED: '#e63946', ORANGE: '#f4a261', YELLOW: '#e9c46a', BLUE: '#457b9d' }
const levelLabelMap = { RED: '红色', ORANGE: '橙色', YELLOW: '黄色', BLUE: '蓝色' }

// ==================== 方法 ====================

const fetchActiveWarnings = async () => {
  try {
    const res = await request.get('/weather/warning/active')
    activeWarnings.value = res.data || []
  } catch (e) { console.error('获取活跃预警失败', e) }
}

const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.warningType) params.warningType = searchForm.warningType
    if (searchForm.warningLevel) params.warningLevel = searchForm.warningLevel
    const res = await request.get('/weather/warning/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (e) { console.error('获取预警列表失败', e); tableData.value = []; total.value = 0 }
  finally { tableLoading.value = false }
}

const handleSearch = () => { page.value = 1; fetchData() }
const handleReset = () => { searchForm.warningType = ''; searchForm.warningLevel = ''; page.value = 1; fetchData() }
const handleSizeChange = (v) => { size.value = v; page.value = 1; fetchData() }
const handleCurrentChange = (v) => { page.value = v; fetchData() }

const handleAdd = () => { isEdit.value = false; dialogTitle.value = '新增预警'; resetForm(); dialogVisible.value = true }

const handleEdit = async (row) => {
  isEdit.value = true; dialogTitle.value = '编辑预警'
  try {
    const res = await request.get('/weather/warning/' + row.id)
    const d = res.data
    Object.assign(formData, {
      id: d.id, warningType: d.warningType || '', warningLevel: d.warningLevel || '',
      title: d.title || '', content: d.content || '', affectedArea: d.affectedArea || '',
      warningTime: d.warningTime || '', startTime: d.startTime || '', endTime: d.endTime || '',
      isPushed: d.isPushed || false
    })
  } catch (e) { console.error('获取预警详情失败', e) }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, { id: null, warningType: '', warningLevel: '', title: '', content: '', affectedArea: '', warningTime: '', startTime: '', endTime: '', isPushed: false })
  if (formRef.value) formRef.value.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return; formLoading.value = true
    try {
      if (isEdit.value) { await request.put('/weather/warning/' + formData.id, { ...formData }); ElMessage.success('预警更新成功') }
      else { await request.post('/weather/warning', { ...formData }); ElMessage.success('预警创建成功') }
      dialogVisible.value = false; fetchData(); fetchActiveWarnings()
    } catch (e) { console.error('提交失败', e) }
    finally { formLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除预警「${row.title}」吗？`, '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await request.delete('/weather/warning/' + row.id); ElMessage.success('删除成功'); if (tableData.value.length === 1 && page.value > 1) page.value--; fetchData(); fetchActiveWarnings() }
      catch (e) { console.error('删除失败', e) }
    }).catch(() => {})
}

onMounted(() => { fetchActiveWarnings(); fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">灾害预警</h2></div>

    <!-- 活跃预警横幅 -->
    <div v-if="activeWarnings.length" class="active-warnings">
      <el-alert
        v-for="warn in activeWarnings" :key="warn.id"
        :title="`[${levelLabelMap[warn.warningLevel] || warn.warningLevel}] ${warn.title}`"
        :type="warn.warningLevel === 'RED' || warn.warningLevel === 'ORANGE' ? 'error' : 'warning'"
        :closable="false" show-icon effect="dark"
        style="margin-bottom: 8px;"
      >
        <template #default>
          <span>{{ warn.content || '' }}</span>
          <span style="margin-left: 16px; opacity: 0.8;">影响区域：{{ warn.affectedArea }} | {{ warn.startTime }} ~ {{ warn.endTime }}</span>
        </template>
      </el-alert>
    </div>

    <!-- 搜索 -->
    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="预警类型">
          <el-select v-model="searchForm.warningType" placeholder="请选择" clearable style="width:140px;"><el-option v-for="t in typeOptions" :key="t.value" :label="t.label" :value="t.value" /></el-select>
        </el-form-item>
        <el-form-item label="预警等级">
          <el-select v-model="searchForm.warningLevel" placeholder="请选择" clearable style="width:140px;"><el-option v-for="l in levelOptions" :key="l.value" :label="l.label" :value="l.value" /></el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button><el-button :icon="Refresh" @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <div class="table-toolbar"><el-button type="primary" :icon="Plus" @click="handleAdd">新增预警</el-button></div>
      <el-table v-loading="tableLoading" :data="tableData" border stripe style="width:100%;" :header-cell-style="{background:'#f5f7fa',color:'#2d3436',fontWeight:600}" empty-text="暂无预警数据">
        <el-table-column label="类型" width="90" align="center">
          <template #default="{row}"><el-tag size="small" :type="row.warningType==='暴雨'?'danger':row.warningType==='干旱'?'warning':'info'">{{ row.warningType }}</el-tag></template>
        </el-table-column>
        <el-table-column label="等级" width="100" align="center">
          <template #default="{row}"><el-tag :type="levelTagMap[row.warningLevel]||'info'" size="small">{{ levelLabelMap[row.warningLevel] || row.warningLevel }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
        <el-table-column prop="affectedArea" label="影响区域" min-width="120" show-overflow-tooltip />
        <el-table-column prop="warningTime" label="预警时间" width="110" align="center" />
        <el-table-column prop="startTime" label="开始时间" width="110" align="center" />
        <el-table-column prop="endTime" label="结束时间" width="110" align="center" />
        <el-table-column label="是否推送" width="90" align="center">
          <template #default="{row}"><el-tag :type="row.isPushed ? 'success' : 'info'" size="small">{{ row.isPushed ? '已推送' : '未推送' }}</el-tag></template>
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
          <el-col :span="12"><el-form-item label="预警类型" prop="warningType"><el-select v-model="formData.warningType" placeholder="请选择" style="width:100%;"><el-option v-for="t in typeOptions" :key="t.value" :label="t.label" :value="t.value" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="预警等级" prop="warningLevel"><el-select v-model="formData.warningLevel" placeholder="请选择" style="width:100%;"><el-option v-for="l in levelOptions" :key="l.value" :label="l.label" :value="l.value" /></el-select></el-form-item></el-col>
        </el-row>
        <el-form-item label="标题" prop="title"><el-input v-model="formData.title" placeholder="请输入预警标题" /></el-form-item>
        <el-form-item label="内容" prop="content"><el-input v-model="formData.content" type="textarea" :rows="3" placeholder="请输入预警内容" /></el-form-item>
        <el-form-item label="影响区域" prop="affectedArea"><el-input v-model="formData.affectedArea" placeholder="请输入影响区域" /></el-form-item>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="预警时间" prop="warningTime"><el-date-picker v-model="formData.warningTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="开始时间" prop="startTime"><el-date-picker v-model="formData.startTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%;" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="结束时间" prop="endTime"><el-date-picker v-model="formData.endTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="是否推送" prop="isPushed"><el-switch v-model="formData.isPushed" active-text="已推送" inactive-text="未推送" /></el-form-item></el-col>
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
.active-warnings { margin-bottom: 4px; }
.search-card { background: #fff; border-radius: 12px; padding: 20px 24px 4px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.search-card :deep(.el-form-item) { margin-bottom: 16px; }
.table-card { background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.table-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #2d6a4f; }
</style>
