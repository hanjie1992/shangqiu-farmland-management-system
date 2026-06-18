<script setup>
/**
 * 品种管理页面
 * 功能：作物品种的卡片/表格双视图、新增编辑删除
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, List, Grid } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 视图模式 ====================
const viewMode = ref('card') // 'card' | 'table'

// ==================== 搜索条件 ====================
const searchForm = reactive({ keyword: '', category: '' })

// ==================== 分页参数 ====================
const page = ref(1)
const size = ref(12)
const total = ref(0)

// ==================== 数据 ====================
const tableData = ref([])
const loading = ref(false)
const statsData = ref(null)

// ==================== 对话框 ====================
const dialogVisible = ref(false)
const dialogTitle = ref('新增品种')
const isEdit = ref(false)
const formLoading = ref(false)
const formRef = ref(null)

const formData = reactive({
  id: null, name: '', category: '', growthPeriod: null,
  yieldPotential: null, suitableRegion: '', mainFeatures: ''
})

const formRules = {
  name: [{ required: true, message: '请输入品种名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择类别', trigger: 'change' }]
}

const categoryOptions = [
  { label: '小麦', value: '小麦' },
  { label: '玉米', value: '玉米' },
  { label: '大豆', value: '大豆' },
  { label: '花生', value: '花生' },
  { label: '棉花', value: '棉花' }
]

const categoryColorMap = { '小麦': 'warning', '玉米': '', '大豆': 'success', '花生': '', '棉花': 'primary' }

// ==================== 方法 ====================

const fetchData = async () => {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.category) params.category = searchForm.category
    const res = await request.get('/crop/variety/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (error) { console.error('获取品种列表失败', error); tableData.value = []; total.value = 0 }
  finally { loading.value = false }
}

const fetchStats = async () => {
  try {
    const res = await request.get('/crop/variety/stats')
    statsData.value = res.data
  } catch (error) { console.error('获取品种统计失败', error) }
}

const handleSearch = () => { page.value = 1; fetchData() }
const handleReset = () => { searchForm.keyword = ''; searchForm.category = ''; page.value = 1; fetchData() }
const handleSizeChange = (val) => { size.value = val; page.value = 1; fetchData() }
const handleCurrentChange = (val) => { page.value = val; fetchData() }

const handleAdd = () => { isEdit.value = false; dialogTitle.value = '新增品种'; resetForm(); dialogVisible.value = true }

const handleEdit = async (row) => {
  isEdit.value = true; dialogTitle.value = '编辑品种'
  try {
    const res = await request.get('/crop/variety/' + row.id)
    const data = res.data
    Object.assign(formData, {
      id: data.id, name: data.name || '', category: data.category || '',
      growthPeriod: data.growthPeriod || null, yieldPotential: data.yieldPotential || null,
      suitableRegion: data.suitableRegion || '', mainFeatures: data.mainFeatures || ''
    })
  } catch (error) { console.error('获取品种详情失败', error) }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, { id: null, name: '', category: '', growthPeriod: null, yieldPotential: null, suitableRegion: '', mainFeatures: '' })
  if (formRef.value) formRef.value.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    formLoading.value = true
    try {
      if (isEdit.value) { await request.put('/crop/variety/' + formData.id, { ...formData }); ElMessage.success('品种更新成功') }
      else { await request.post('/crop/variety', { ...formData }); ElMessage.success('品种创建成功') }
      dialogVisible.value = false; fetchData(); fetchStats()
    } catch (error) { console.error('提交失败', error) }
    finally { formLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除品种「${row.name}」吗？`, '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try {
        await request.delete('/crop/variety/' + row.id)
        ElMessage.success('删除成功')
        if (tableData.value.length === 1 && page.value > 1) page.value--
        fetchData(); fetchStats()
      } catch (error) { console.error('删除失败', error) }
    }).catch(() => {})
}

onMounted(() => { fetchData(); fetchStats() })
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">品种管理</h2>
      <el-radio-group v-model="viewMode" size="small">
        <el-radio-button value="card"><el-icon><Grid /></el-icon> 卡片</el-radio-button>
        <el-radio-button value="table"><el-icon><List /></el-icon> 表格</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 统计概览 -->
    <div class="stats-mini" v-if="statsData">
      <div class="stat-item">品种总数：<strong>{{ statsData.totalCount || tableData.length }}</strong></div>
      <div class="stat-item">涉及类别：<strong>{{ statsData.categoryCount || '-' }}</strong></div>
    </div>

    <!-- 搜索 -->
    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="品种名称/区域" clearable :prefix-icon="Search" style="width: 200px;" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="类别">
          <el-select v-model="searchForm.category" placeholder="请选择类别" clearable style="width: 150px;">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 卡片视图 -->
    <div class="table-card" v-if="viewMode === 'card'">
      <div class="table-toolbar"><el-button type="primary" :icon="Plus" @click="handleAdd">新增品种</el-button></div>
      <div v-loading="loading" class="card-grid">
        <el-empty v-if="!tableData.length && !loading" description="暂无品种数据" />
        <div v-for="item in tableData" :key="item.id" class="variety-card">
          <div class="card-head">
            <h4 class="card-name">{{ item.name }}</h4>
            <el-tag :type="categoryColorMap[item.category] || 'info'" size="small">{{ item.category }}</el-tag>
          </div>
          <div class="card-body">
            <div class="card-prop"><span>生育期</span><strong>{{ item.growthPeriod }} 天</strong></div>
            <div class="card-prop"><span>产量潜力</span><strong>{{ item.yieldPotential }} kg/亩</strong></div>
            <div class="card-prop"><span>适宜区域</span><strong>{{ item.suitableRegion || '-' }}</strong></div>
          </div>
          <div class="card-footer">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(item)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(item)">删除</el-button>
          </div>
        </div>
      </div>
      <div class="pagination-wrapper" style="margin-top:16px;">
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[12,24,48]" layout="total, prev, pager, next" background @size-change="handleSizeChange" @current-change="handleCurrentChange" />
      </div>
    </div>

    <!-- 表格视图 -->
    <div class="table-card" v-else>
      <div class="table-toolbar"><el-button type="primary" :icon="Plus" @click="handleAdd">新增品种</el-button></div>
      <el-table v-loading="loading" :data="tableData" border stripe style="width:100%;" :header-cell-style="{background:'#f5f7fa',color:'#2d3436',fontWeight:600}" empty-text="暂无品种数据">
        <el-table-column prop="name" label="品种名称" min-width="130" show-overflow-tooltip />
        <el-table-column label="类别" width="100" align="center">
          <template #default="{row}"><el-tag :type="categoryColorMap[row.category]||'info'" size="small">{{row.category}}</el-tag></template>
        </el-table-column>
        <el-table-column prop="growthPeriod" label="生育期(天)" width="100" align="center" />
        <el-table-column prop="yieldPotential" label="产量潜力(kg/亩)" width="130" align="center" />
        <el-table-column prop="suitableRegion" label="适宜区域" min-width="120" show-overflow-tooltip />
        <el-table-column prop="mainFeatures" label="主要特征" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{row}">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper"><el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next, jumper" background @size-change="handleSizeChange" @current-change="handleCurrentChange" /></div>
    </div>

    <!-- 对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="品种名称" prop="name"><el-input v-model="formData.name" placeholder="请输入品种名称" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="类别" prop="category">
            <el-select v-model="formData.category" placeholder="请选择类别" style="width:100%;">
              <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="生育期(天)" prop="growthPeriod"><el-input-number v-model="formData.growthPeriod" :min="0" style="width:100%;" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="产量潜力(kg/亩)" prop="yieldPotential"><el-input-number v-model="formData.yieldPotential" :precision="1" :min="0" style="width:100%;" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="适宜区域" prop="suitableRegion"><el-input v-model="formData.suitableRegion" placeholder="请输入适宜种植区域" /></el-form-item>
        <el-form-item label="主要特征" prop="mainFeatures"><el-input v-model="formData.mainFeatures" type="textarea" :rows="3" placeholder="请输入主要特征描述" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取 消</el-button><el-button type="primary" :loading="formLoading" @click="handleSubmit">确 定</el-button></template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.page-header { display: flex; align-items: center; justify-content: space-between; }
.page-title { font-size: 20px; font-weight: 600; color: #2d3436; margin: 0; padding-left: 12px; border-left: 4px solid #2d6a4f; }
.stats-mini { display: flex; gap: 32px; background: #fff; border-radius: 12px; padding: 14px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.stat-item { font-size: 14px; color: #636e72; }
.stat-item strong { color: #2d6a4f; margin-left: 4px; }
.search-card { background: #fff; border-radius: 12px; padding: 20px 24px 4px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.search-card :deep(.el-form-item) { margin-bottom: 16px; }
.table-card { background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.table-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
/* 卡片网格 */
.card-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; }
.variety-card { border: 1px solid #e8ecf1; border-radius: 12px; padding: 20px; transition: all 0.3s; cursor: default; background: #fafbfc; }
.variety-card:hover { border-color: #2d6a4f; box-shadow: 0 4px 16px rgba(45,106,79,0.1); transform: translateY(-2px); }
.card-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.card-name { margin: 0; font-size: 16px; color: #2d3436; font-weight: 600; }
.card-body { margin-bottom: 12px; }
.card-prop { display: flex; justify-content: space-between; padding: 6px 0; font-size: 13px; color: #636e72; border-bottom: 1px dashed #eceff4; }
.card-prop:last-child { border-bottom: none; }
.card-prop strong { color: #2d3436; }
.card-footer { display: flex; justify-content: flex-end; gap: 8px; border-top: 1px solid #eceff4; padding-top: 12px; }
:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #2d6a4f; }
</style>
