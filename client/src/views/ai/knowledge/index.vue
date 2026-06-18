<script setup>
/**
 * AI知识库管理页面
 * 功能：知识库条目的卡片展示、详情抽屉、新增编辑删除
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, View, Collection } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索 ====================
const searchForm = reactive({ keyword: '', category: '' })

// ==================== 分页 ====================
const page = ref(1); const size = ref(12); const total = ref(0)
const tableData = ref([]); const loading = ref(false)

// ==================== 对话框 ====================
const dialogVisible = ref(false); const dialogTitle = ref('新增知识条目'); const isEdit = ref(false)
const formLoading = ref(false); const formRef = ref(null)

const formData = reactive({ id: null, title: '', content: '', category: '', source: '', keywords: '' })
const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择类别', trigger: 'change' }]
}

// ==================== 详情抽屉 ====================
const detailVisible = ref(false)
const detailData = ref(null)

// ==================== 下拉 ====================
const categoryOptions = [
  { label: '种植技术', value: '种植技术' }, { label: '施肥管理', value: '施肥管理' },
  { label: '病虫害防治', value: '病虫害防治' }, { label: '土壤改良', value: '土壤改良' },
  { label: '灌溉技术', value: '灌溉技术' }, { label: '农业政策', value: '农业政策' },
  { label: '农机使用', value: '农机使用' }
]
const categoryColorMap = { '种植技术': 'success', '施肥管理': 'warning', '病虫害防治': 'danger', '土壤改良': '', '灌溉技术': 'primary', '农业政策': 'info', '农机使用': '' }

// ==================== 方法 ====================

const fetchData = async () => {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.category) params.category = searchForm.category
    const res = await request.get('/ai/knowledge/page', { params })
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
    const res = await request.get('/ai/knowledge/' + row.id)
    detailData.value = res.data
  } catch (e) {
    detailData.value = { ...row, content: row.content || '暂无详细内容' }
  }
  detailVisible.value = true
}

const handleAdd = () => { isEdit.value = false; dialogTitle.value = '新增知识条目'; resetForm(); dialogVisible.value = true }

const handleEdit = async (row) => {
  isEdit.value = true; dialogTitle.value = '编辑知识条目'
  try {
    const res = await request.get('/ai/knowledge/' + row.id)
    const d = res.data
    Object.assign(formData, {
      id: d.id, title: d.title || '', content: d.content || '',
      category: d.category || '', source: d.source || '', keywords: d.keywords || ''
    })
  } catch (e) { console.error('获取详情失败', e) }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, { id: null, title: '', content: '', category: '', source: '', keywords: '' })
  if (formRef.value) formRef.value.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return; formLoading.value = true
    try {
      if (isEdit.value) { await request.put('/ai/knowledge/' + formData.id, { ...formData }); ElMessage.success('更新成功') }
      else { await request.post('/ai/knowledge', { ...formData }); ElMessage.success('创建成功') }
      dialogVisible.value = false; fetchData()
    } catch (e) { console.error('提交失败', e) }
    finally { formLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除「${row.title}」吗？`, '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await request.delete('/ai/knowledge/' + row.id); ElMessage.success('删除成功'); if (tableData.value.length === 1 && page.value > 1) page.value--; fetchData() }
      catch (e) { console.error('删除失败', e) }
    }).catch(() => {})
}

onMounted(() => { fetchData() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">AI知识库管理</h2></div>

    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索标题/关键词" clearable :prefix-icon="Search" style="width:220px;" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="类别">
          <el-select v-model="searchForm.category" placeholder="请选择类别" clearable style="width:160px;">
            <el-option v-for="c in categoryOptions" :key="c.value" :label="c.label" :value="c.value" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button><el-button :icon="Refresh" @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-toolbar"><el-button type="primary" :icon="Plus" @click="handleAdd">新增知识</el-button></div>
      <div v-loading="loading" class="card-grid">
        <el-empty v-if="!tableData.length && !loading" description="暂无知识条目" />
        <div v-for="item in tableData" :key="item.id" class="knowledge-card" @click="handleView(item)">
          <div class="card-top">
            <el-icon :size="24" color="#2d6a4f"><Collection /></el-icon>
            <el-tag :type="categoryColorMap[item.category] || 'info'" size="small">{{ item.category }}</el-tag>
          </div>
          <h4 class="card-title">{{ item.title }}</h4>
          <p class="card-excerpt">{{ (item.content || '').slice(0, 80) || '暂无内容摘要' }}...</p>
          <div class="card-meta">
            <span class="meta-source">来源：{{ item.source || '--' }}</span>
            <span class="meta-views">浏览 {{ item.viewCount || 0 }}</span>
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
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="formData.title" placeholder="请输入知识标题" /></el-form-item>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="类别" prop="category"><el-select v-model="formData.category" placeholder="请选择类别" style="width:100%;"><el-option v-for="c in categoryOptions" :key="c.value" :label="c.label" :value="c.value" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="来源" prop="source"><el-input v-model="formData.source" placeholder="请输入来源" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="内容" prop="content"><el-input v-model="formData.content" type="textarea" :rows="6" placeholder="请输入知识内容（支持Markdown格式）" /></el-form-item>
        <el-form-item label="关键词" prop="keywords"><el-input v-model="formData.keywords" placeholder="请输入关键词，用逗号分隔" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取 消</el-button><el-button type="primary" :loading="formLoading" @click="handleSubmit">确 定</el-button></template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="知识详情" size="50%" destroy-on-close>
      <div v-if="detailData" class="detail-content">
        <div class="detail-header">
          <h2>{{ detailData.title }}</h2>
          <div class="detail-tags">
            <el-tag :type="categoryColorMap[detailData.category]||'info'">{{ detailData.category }}</el-tag>
            <el-tag type="info">来源：{{ detailData.source || '--' }}</el-tag>
          </div>
        </div>
        <el-divider />
        <div class="detail-body" v-html="renderMarkdown(detailData.content || '暂无内容')" />
        <div v-if="detailData.keywords" class="detail-keywords">
          <span class="kw-label">关键词：</span>
          <el-tag v-for="kw in (detailData.keywords || '').split(/[,，]/)" :key="kw" size="small" class="kw-tag">{{ kw.trim() }}</el-tag>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { defineComponent } from 'vue'
export default defineComponent({
  methods: {
    renderMarkdown(text) {
      if (!text) return ''
      return text
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\*(.*?)\*/g, '<em>$1</em>')
        .replace(/\n/g, '<br>')
    }
  }
})
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.page-header { display: flex; align-items: center; justify-content: space-between; }
.page-title { font-size: 20px; font-weight: 600; color: #2d3436; margin: 0; padding-left: 12px; border-left: 4px solid #2d6a4f; }
.search-card { background: #fff; border-radius: 12px; padding: 20px 24px 4px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.search-card :deep(.el-form-item) { margin-bottom: 16px; }
.table-card { background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.table-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }

/* 卡片 */
.card-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; }
.knowledge-card {
  border: 1px solid #e8ecf1; border-radius: 12px; padding: 20px; background: #fafbfc;
  cursor: pointer; transition: all 0.3s;
}
.knowledge-card:hover { border-color: #2d6a4f; box-shadow: 0 4px 16px rgba(45,106,79,0.1); transform: translateY(-2px); }
.card-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.card-title { margin: 0 0 8px; font-size: 15px; color: #2d3436; }
.card-excerpt { font-size: 13px; color: #636e72; line-height: 1.6; margin-bottom: 12px; }
.card-meta { display: flex; justify-content: space-between; font-size: 12px; color: #b2bec3; margin-bottom: 12px; }
.card-actions { display: flex; justify-content: flex-end; gap: 8px; border-top: 1px solid #eceff4; padding-top: 10px; }

/* 详情 */
.detail-content { padding: 4px 0; }
.detail-header h2 { margin: 0 0 12px; font-size: 22px; color: #2d3436; }
.detail-tags { display: flex; gap: 8px; }
.detail-body { line-height: 1.9; color: #2d3436; }
.detail-keywords { margin-top: 20px; padding-top: 16px; border-top: 1px solid #eceff4; }
.kw-label { font-size: 13px; color: #636e72; margin-right: 6px; }
.kw-tag { margin-right: 6px; margin-bottom: 4px; }

:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #2d6a4f; }
</style>
