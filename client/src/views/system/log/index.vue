<script setup>
/**
 * 操作日志页面（只读）
 * 功能：操作日志列表查询、查看详情
 */
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, View } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索条件 ====================
const searchForm = reactive({
  keyword: '',
  module: '',
  dateRange: []
})

// ==================== 分页参数 ====================
const page = ref(1)
const size = ref(10)
const total = ref(0)

// ==================== 表格数据 ====================
const tableData = ref([])
const tableLoading = ref(false)

// ==================== 详情对话框 ====================
const detailVisible = ref(false)
const detailData = ref({})

// ==================== 下拉选项 ====================
const moduleOptions = [
  { label: '用户管理', value: '用户管理' },
  { label: '角色管理', value: '角色管理' },
  { label: '菜单管理', value: '菜单管理' },
  { label: '组织管理', value: '组织管理' },
  { label: '数据字典', value: '数据字典' },
  { label: '地块管理', value: '地块管理' },
  { label: '土壤信息', value: '土壤信息' },
  { label: '肥料管理', value: '肥料管理' },
  { label: '作物管理', value: '作物管理' },
  { label: '病虫害防治', value: '病虫害防治' },
  { label: '灌溉管理', value: '灌溉管理' },
  { label: '气象监测', value: '气象监测' },
  { label: '系统登录', value: '系统登录' }
]

const statusMap = {
  'SUCCESS': '成功',
  'FAIL': '失败',
  'success': '成功',
  'fail': '失败'
}

// ==================== 方法 ====================

/** 查询日志列表 */
const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = {
      page: page.value,
      size: size.value
    }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.module) params.module = searchForm.module
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    const res = await request.get('/system/log/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (error) {
    console.error('查询操作日志失败', error)
    tableData.value = []
    total.value = 0
  } finally {
    tableLoading.value = false
  }
}

/** 搜索 */
const handleSearch = () => {
  page.value = 1
  fetchData()
}

/** 重置搜索 */
const handleReset = () => {
  searchForm.keyword = ''
  searchForm.module = ''
  searchForm.dateRange = []
  page.value = 1
  fetchData()
}

/** 分页 - 每页条数变化 */
const handleSizeChange = (val) => {
  size.value = val
  page.value = 1
  fetchData()
}

/** 分页 - 页码变化 */
const handleCurrentChange = (val) => {
  page.value = val
  fetchData()
}

/** 查看详情 */
const handleViewDetail = (row) => {
  detailData.value = { ...row }
  detailVisible.value = true
}

// ==================== 生命周期 ====================
onMounted(() => {
  fetchData()
})
</script>

<template>
  <div class="log-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">操作日志</h2>
    </div>

    <!-- 搜索区域 -->
    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="操作人/描述"
            clearable
            :prefix-icon="Search"
            @keyup.enter="handleSearch"
            style="width: 200px;"
          />
        </el-form-item>
        <el-form-item label="操作模块">
          <el-select v-model="searchForm.module" placeholder="请选择模块" clearable style="width: 160px;">
            <el-option v-for="item in moduleOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 280px;"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格区域 -->
    <div class="table-card">
      <el-table
        v-loading="tableLoading"
        :data="tableData"
        border
        stripe
        style="width: 100%;"
        :header-cell-style="{ background: '#f5f7fa', color: '#2d3436', fontWeight: 600 }"
        empty-text="暂无操作日志"
      >
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="operator" label="操作人" min-width="100" show-overflow-tooltip />
        <el-table-column prop="module" label="模块" width="120" align="center">
          <template #default="{ row }">
            <el-tag type="info" size="small">{{ row.module }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operation" label="操作类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag
              size="small"
              :type="row.operation === 'DELETE' ? 'danger' : row.operation === 'CREATE' ? 'success' : row.operation === 'UPDATE' ? 'warning' : 'info'"
            >
              {{ row.operation || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestUrl" label="请求URL" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" show-overflow-tooltip />
        <el-table-column label="耗时" width="90" align="center">
          <template #default="{ row }">
            <span :style="{ color: row.duration > 1000 ? '#e74c3c' : row.duration > 500 ? '#f39c12' : '#27ae60' }">
              {{ row.duration || 0 }}ms
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SUCCESS' || row.status === 'success' ? 'success' : 'danger'" size="small">
              {{ statusMap[row.status] || row.status || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="80" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="View" size="small" @click="handleViewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="操作日志详情"
      width="680px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-descriptions :column="2" border size="default" label-width="120px">
        <el-descriptions-item label="日志编号">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ detailData.operator || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作模块">
          <el-tag type="info" size="small">{{ detailData.module || '-' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="操作类型">
          <el-tag
            size="small"
            :type="detailData.operation === 'DELETE' ? 'danger' : detailData.operation === 'CREATE' ? 'success' : detailData.operation === 'UPDATE' ? 'warning' : 'info'"
          >
            {{ detailData.operation || '-' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="请求方法">{{ detailData.requestMethod || '-' }}</el-descriptions-item>
        <el-descriptions-item label="请求URL">{{ detailData.requestUrl || '-' }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ detailData.ip || '-' }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ detailData.duration || 0 }} ms</el-descriptions-item>
        <el-descriptions-item label="操作状态">
          <el-tag :type="detailData.status === 'SUCCESS' || detailData.status === 'success' ? 'success' : 'danger'" size="small">
            {{ statusMap[detailData.status] || detailData.status || '-' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ detailData.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item :span="2" label="请求参数">
          <div class="json-content">{{ detailData.requestParams || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item :span="2" label="响应结果">
          <div class="json-content">{{ detailData.responseResult || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item :span="2" label="错误信息">
          <div class="json-content" style="color: #e74c3c;">{{ detailData.errorMsg || '-' }}</div>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.log-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* ==================== 页面标题 ==================== */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #2d3436;
  margin: 0;
  padding-left: 12px;
  border-left: 4px solid var(--primary-color, #2d6a4f);
}

/* ==================== 搜索卡片 ==================== */
.search-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px 24px 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.search-card :deep(.el-form-item) {
  margin-bottom: 16px;
}

/* ==================== 表格卡片 ==================== */
.table-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* ==================== JSON内容 ==================== */
.json-content {
  max-height: 200px;
  overflow-y: auto;
  background: #f8f9fa;
  padding: 12px;
  border-radius: 6px;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  color: #2d3436;
  white-space: pre-wrap;
  word-break: break-all;
  line-height: 1.6;
}

/* ==================== 通用 ==================== */
:deep(.el-button--primary) {
  --el-button-bg-color: var(--primary-color, #2d6a4f);
  --el-button-border-color: var(--primary-color, #2d6a4f);
  --el-button-hover-bg-color: var(--primary-light, #40916c);
  --el-button-hover-border-color: var(--primary-light, #40916c);
}

:deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: var(--primary-color, #2d6a4f);
}
</style>
