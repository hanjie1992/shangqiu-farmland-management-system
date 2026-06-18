<script setup>
/**
 * 病虫害知识库页面
 * 功能：病虫害知识卡片展示、详情查看、新增编辑删除
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, View } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索 ====================
const searchForm = reactive({ keyword: '', category: '' })

// ==================== 分页 ====================
const page = ref(1); const size = ref(12); const total = ref(0)

// ==================== 数据 ====================
const tableData = ref([]); const loading = ref(false)

// ==================== 对话框 ====================
const dialogVisible = ref(false); const dialogTitle = ref('新增病虫害知识'); const isEdit = ref(false)
const formLoading = ref(false); const formRef = ref(null)

const formData = reactive({
  id: null, name: '', scientificName: '', category: '', targetCrops: '',
  severity: 'MEDIUM', symptoms: '', occurrence: '', prevention: '', pesticides: ''
})

const formRules = {
  name: [{ required: true, message: '请输入病虫害名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择类别', trigger: 'change' }],
  severity: [{ required: true, message: '请选择严重程度', trigger: 'change' }]
}

// ==================== 详情对话框 ====================
const detailVisible = ref(false)
const detailData = ref(null)

// ==================== 下拉选项 ====================
const categoryOptions = [
  { label: '病害', value: '病害' }, { label: '虫害', value: '虫害' }, { label: '草害', value: '草害' }
]
const severityOptions = [
  { label: '高', value: 'HIGH' }, { label: '中', value: 'MEDIUM' }, { label: '低', value: 'LOW' }
]
const severityTagMap = { HIGH: 'danger', MEDIUM: 'warning', LOW: 'success' }
const severityLabelMap = { HIGH: '高', MEDIUM: '中', LOW: '低' }

// ==================== 方法 ====================

const fetchData = async () => {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.category) params.category = searchForm.category
    const res = await request.get('/pest/knowledge/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (e) { console.error('获取知识列表失败', e); tableData.value = []; total.value = 0 }
  finally { loading.value = false }
}

const handleSearch = () => { page.value = 1; fetchData() }
const handleReset = () => { searchForm.keyword = ''; searchForm.category = ''; page.value = 1; fetchData() }
const handleSizeChange = (v) => { size.value = v; page.value = 1; fetchData() }
const handleCurrentChange = (v) => { page.value = v; fetchData() }

/** 查看详情 */
const handleView = async (row) => {
  try {
    const res = await request.get('/pest/knowledge/' + row.id)
    detailData.value = res.data
    detailVisible.value = true
  } catch (e) { console.error('获取详情失败', e) }
}

const handleAdd = () => { isEdit.value = false; dialogTitle.value = '新增病虫害知识'; resetForm(); dialogVisible.value = true }

const handleEdit = async (row) => {
  isEdit.value = true; dialogTitle.value = '编辑病虫害知识'
  try {
    const res = await request.get('/pest/knowledge/' + row.id)
    const d = res.data
    Object.assign(formData, {
      id: d.id, name: d.name || '', scientificName: d.scientificName || '',
      category: d.category || '', targetCrops: d.targetCrops || '',
      severity: d.severity || 'MEDIUM', symptoms: d.symptoms || '',
      occurrence: d.occurrence || '', prevention: d.prevention || '', pesticides: d.pesticides || ''
    })
  } catch (e) { console.error('获取详情失败', e) }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, { id: null, name: '', scientificName: '', category: '', targetCrops: '', severity: 'MEDIUM', symptoms: '', occurrence: '', prevention: '', pesticides: '' })
  if (formRef.value) formRef.value.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return; formLoading.value = true
    try {
      if (isEdit.value) { await request.put('/pest/knowledge/' + formData.id, { ...formData }); ElMessage.success('更新成功') }
      else { await request.post('/pest/knowledge', { ...formData }); ElMessage.success('创建成功') }
      dialogVisible.value = false; fetchData()
    } catch (e) { console.error('提交失败', e) }
    finally { formLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除「${row.name}」吗？`, '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await request.delete('/pest/knowledge/' + row.id); ElMessage.success('删除成功'); if (tableData.value.length === 1 && page.value > 1) page.value--; fetchData() }
      catch (e) { console.error('删除失败', e) }
    }).catch(() => {})
}

onMounted(() => { fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">病虫害知识库</h2></div>

    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="病虫害名称" clearable :prefix-icon="Search" style="width:200px;" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="类别">
          <el-select v-model="searchForm.category" placeholder="请选择类别" clearable style="width:140px;">
            <el-option v-for="c in categoryOptions" :key="c.value" :label="c.label" :value="c.value" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button><el-button :icon="Refresh" @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-toolbar"><el-button type="primary" :icon="Plus" @click="handleAdd">新增知识</el-button></div>
      <div v-loading="loading" class="card-grid">
        <el-empty v-if="!tableData.length && !loading" description="暂无病虫害知识数据" />
        <div v-for="item in tableData" :key="item.id" class="pest-card" @click="handleView(item)">
          <div class="card-badge" :class="'severity-' + item.severity?.toLowerCase()">{{ severityLabelMap[item.severity] || item.severity }}</div>
          <div class="card-icon"><el-icon :size="28"><Virus /></el-icon></div>
          <h4 class="card-title">{{ item.name }}</h4>
          <p class="card-sci">{{ item.scientificName || '--' }}</p>
          <div class="card-tags">
            <el-tag size="small" :type="item.category === '病害' ? 'danger' : item.category === '虫害' ? 'warning' : 'info'">{{ item.category }}</el-tag>
            <el-tag size="small" type="info">{{ item.targetCrops || '多种作物' }}</el-tag>
          </div>
          <div class="card-actions" @click.stop>
            <el-button type="primary" link :icon="View" @click="handleView(item)">详情</el-button>
            <el-button type="primary" link :icon="Edit" @click="handleEdit(item)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(item)">删除</el-button>
          </div>
        </div>
      </div>
      <div class="pagination-wrapper" style="margin-top:16px;"><el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[12,24,48]" layout="total, prev, pager, next" background @size-change="handleSizeChange" @current-change="handleCurrentChange" /></div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="名称" prop="name"><el-input v-model="formData.name" placeholder="请输入病虫害名称" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="学名" prop="scientificName"><el-input v-model="formData.scientificName" placeholder="请输入学名" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="类别" prop="category"><el-select v-model="formData.category" placeholder="请选择类别" style="width:100%;"><el-option v-for="c in categoryOptions" :key="c.value" :label="c.label" :value="c.value" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="严重程度" prop="severity"><el-select v-model="formData.severity" placeholder="请选择严重程度" style="width:100%;"><el-option v-for="s in severityOptions" :key="s.value" :label="s.label" :value="s.value" /></el-select></el-form-item></el-col>
        </el-row>
        <el-form-item label="侵害作物" prop="targetCrops"><el-input v-model="formData.targetCrops" placeholder="请输入侵害作物（如小麦、玉米）" /></el-form-item>
        <el-form-item label="症状" prop="symptoms"><el-input v-model="formData.symptoms" type="textarea" :rows="3" placeholder="请输入症状描述" /></el-form-item>
        <el-form-item label="发生规律" prop="occurrence"><el-input v-model="formData.occurrence" type="textarea" :rows="3" placeholder="请输入发生规律" /></el-form-item>
        <el-form-item label="防治方法" prop="prevention"><el-input v-model="formData.prevention" type="textarea" :rows="3" placeholder="请输入防治方法" /></el-form-item>
        <el-form-item label="推荐农药" prop="pesticides"><el-input v-model="formData.pesticides" type="textarea" :rows="2" placeholder="请输入推荐农药" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取 消</el-button><el-button type="primary" :loading="formLoading" @click="handleSubmit">确 定</el-button></template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="病虫害详情" width="700px" destroy-on-close>
      <div v-if="detailData" class="detail-content">
        <div class="detail-header">
          <h3>{{ detailData.name }}</h3>
          <el-tag :type="severityTagMap[detailData.severity]||'info'" size="large">{{ severityLabelMap[detailData.severity] || detailData.severity }}</el-tag>
        </div>
        <p class="detail-sci"><em>{{ detailData.scientificName }}</em></p>
        <div class="detail-meta"><el-tag size="small">{{ detailData.category }}</el-tag><el-tag size="small" type="info">侵害作物：{{ detailData.targetCrops || '--' }}</el-tag></div>
        <el-divider />
        <div class="detail-section"><h4>症状</h4><p>{{ detailData.symptoms || '暂无数据' }}</p></div>
        <div class="detail-section"><h4>发生规律</h4><p>{{ detailData.occurrence || '暂无数据' }}</p></div>
        <div class="detail-section"><h4>防治方法</h4><p>{{ detailData.prevention || '暂无数据' }}</p></div>
        <div class="detail-section"><h4>推荐农药</h4><p>{{ detailData.pesticides || '暂无数据' }}</p></div>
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

/* 卡片网格 */
.card-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(270px, 1fr)); gap: 16px; }
.pest-card {
  position: relative; border: 1px solid #e8ecf1; border-radius: 12px; padding: 24px 20px 16px;
  background: #fafbfc; cursor: pointer; transition: all 0.3s; text-align: center;
}
.pest-card:hover { border-color: #2d6a4f; box-shadow: 0 4px 16px rgba(45,106,79,0.12); transform: translateY(-2px); }
.card-badge { position: absolute; top: 10px; right: 12px; padding: 2px 10px; border-radius: 20px; font-size: 12px; font-weight: 600; color: #fff; }
.severity-high { background: #e63946; }
.severity-medium { background: #f4a261; }
.severity-low { background: #52b788; }
.card-icon { color: #2d6a4f; margin-bottom: 8px; }
.card-title { margin: 0 0 4px; font-size: 16px; color: #2d3436; font-weight: 600; }
.card-sci { margin: 0 0 10px; font-size: 12px; color: #b2bec3; font-style: italic; }
.card-tags { display: flex; justify-content: center; gap: 6px; margin-bottom: 12px; }
.card-actions { display: flex; justify-content: center; gap: 8px; padding-top: 10px; border-top: 1px solid #eceff4; }

/* 详情 */
.detail-content { padding: 8px 0; }
.detail-header { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.detail-header h3 { margin: 0; font-size: 20px; color: #2d3436; }
.detail-sci { color: #636e72; margin: 4px 0; }
.detail-meta { display: flex; gap: 8px; margin-bottom: 8px; }
.detail-section { margin-bottom: 16px; }
.detail-section h4 { margin: 0 0 6px; font-size: 15px; color: #2d6a4f; }
.detail-section p { margin: 0; line-height: 1.7; color: #636e72; }

:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #2d6a4f; }
</style>
