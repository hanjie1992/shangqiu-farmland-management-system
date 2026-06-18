<script setup>
/**
 * 肥料产品管理页面
 * 功能：产品CRUD、Excel导入导出、配料管理
 */
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Upload, Download, Search, Refresh } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 响应式数据 ====================
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedRows = ref([])

// 搜索参数
const searchForm = reactive({
  keyword: '',
  productForm: '',
  categoryLabel: '',
  clusterLabel: '',
  province: '',
  dateRange: []
})

const pagination = reactive({
  page: 1,
  size: 10
})

// 产品形态选项
const productFormOptions = [
  { label: '粉剂', value: '粉剂' },
  { label: '颗粒', value: '颗粒' },
  { label: '液体', value: '液体' },
  { label: '水剂', value: '水剂' }
]

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增产品')
const dialogLoading = ref(false)
const isEdit = ref(false)

const productFormRef = ref(null)
const productFormData = reactive({
  id: null,
  companyName: '',
  productName: '',
  productForm: '',
  totalNitrogen: null,
  p2o5: null,
  k2o: null,
  totalInorganicNutrient: null,
  organicMatter: null,
  chlorineCondition: '',
  registrationNo: '',
  validDate: '',
  categoryLabel: '',
  clusterLabel: '',
  province: '',
  manufacturer: '',
  standardCode: '',
  ingredients: []
})

// 配料子表数据
const ingredientList = ref([])

// 表单校验规则
const rules = {
  companyName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  productName: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
  productForm: [{ required: true, message: '请选择产品形态', trigger: 'change' }],
  registrationNo: [{ required: true, message: '请输入登记证号', trigger: 'blur' }]
}

// 导入相关
const importLoading = ref(false)
const uploadRef = ref(null)

// ==================== 数据加载 ====================
/** 查询产品列表 */
const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      keyword: searchForm.keyword || undefined,
      productForm: searchForm.productForm || undefined,
      categoryLabel: searchForm.categoryLabel || undefined,
      clusterLabel: searchForm.clusterLabel || undefined,
      province: searchForm.province || undefined
    }
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    const res = await request.get('/fertilizer/product/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (error) {
    ElMessage.error('获取产品列表失败')
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

/** 获取产品详情（含配料） */
const fetchProductDetail = async (id) => {
  try {
    const [productRes, ingredientsRes] = await Promise.all([
      request.get(`/fertilizer/product/${id}`),
      request.get(`/fertilizer/product/${id}/ingredients`)
    ])
    const data = productRes.data
    Object.assign(productFormData, {
      id: data.id,
      companyName: data.companyName || '',
      productName: data.productName || '',
      productForm: data.productForm || '',
      totalNitrogen: data.totalNitrogen,
      p2o5: data.p2o5,
      k2o: data.k2o,
      totalInorganicNutrient: data.totalInorganicNutrient,
      organicMatter: data.organicMatter,
      chlorineCondition: data.chlorineCondition || '',
      registrationNo: data.registrationNo || '',
      validDate: data.validDate || '',
      categoryLabel: data.categoryLabel || '',
      clusterLabel: data.clusterLabel || '',
      province: data.province || '',
      manufacturer: data.manufacturer || '',
      standardCode: data.standardCode || ''
    })
    ingredientList.value = (ingredientsRes.data || []).map((item, index) => ({
      ...item,
      __key: Date.now() + index
    }))
  } catch (error) {
    ElMessage.error('获取产品详情失败')
  }
}

// ==================== 搜索与分页 ====================
const handleSearch = () => {
  pagination.page = 1
  fetchData()
}

const handleReset = () => {
  Object.assign(searchForm, {
    keyword: '',
    productForm: '',
    categoryLabel: '',
    clusterLabel: '',
    province: '',
    dateRange: []
  })
  pagination.page = 1
  fetchData()
}

const handlePageChange = (page) => {
  pagination.page = page
  fetchData()
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  fetchData()
}

// ==================== 新增/编辑 ====================
/** 打开新增对话框 */
const handleAdd = () => {
  dialogTitle.value = '新增产品'
  isEdit.value = false
  resetFormData()
  ingredientList.value = []
  dialogVisible.value = true
}

/** 打开编辑对话框 */
const handleEdit = (row) => {
  dialogTitle.value = '编辑产品'
  isEdit.value = true
  resetFormData()
  // 先填充基本信息，再异步拉取详情
  Object.assign(productFormData, {
    id: row.id,
    companyName: row.companyName || '',
    productName: row.productName || '',
    productForm: row.productForm || '',
    totalNitrogen: row.totalNitrogen,
    p2o5: row.p2o5,
    k2o: row.k2o,
    totalInorganicNutrient: row.totalInorganicNutrient,
    organicMatter: row.organicMatter,
    chlorineCondition: row.chlorineCondition || '',
    registrationNo: row.registrationNo || '',
    validDate: row.validDate || '',
    categoryLabel: row.categoryLabel || '',
    clusterLabel: row.clusterLabel || '',
    province: row.province || '',
    manufacturer: row.manufacturer || '',
    standardCode: row.standardCode || ''
  })
  fetchProductDetail(row.id)
  dialogVisible.value = true
}

/** 重置表单数据 */
const resetFormData = () => {
  Object.assign(productFormData, {
    id: null,
    companyName: '',
    productName: '',
    productForm: '',
    totalNitrogen: null,
    p2o5: null,
    k2o: null,
    totalInorganicNutrient: null,
    organicMatter: null,
    chlorineCondition: '',
    registrationNo: '',
    validDate: '',
    categoryLabel: '',
    clusterLabel: '',
    province: '',
    manufacturer: '',
    standardCode: ''
  })
  if (productFormRef.value) {
    productFormRef.value.resetFields()
  }
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!productFormRef.value) return
  await productFormRef.value.validate(async (valid) => {
    if (!valid) return
    dialogLoading.value = true
    try {
      const payload = {
        ...productFormData,
        ingredients: ingredientList.value.map(({ __key, ...item }) => item)
      }
      if (isEdit.value) {
        await request.put(`/fertilizer/product/${productFormData.id}`, payload)
        ElMessage.success('产品更新成功')
      } else {
        await request.post('/fertilizer/product', payload)
        ElMessage.success('产品添加成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch (error) {
      ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
    } finally {
      dialogLoading.value = false
    }
  })
}

// ==================== 删除 ====================
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除产品 "${row.productName}" 吗？此操作不可恢复。`,
    '删除确认',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await request.delete(`/fertilizer/product/${row.id}`)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// ==================== 导入导出 ====================
/** Excel导入 */
const handleImportSuccess = async (response, file) => {
  importLoading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file.raw)
    await request.post('/fertilizer/product/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    ElMessage.success('导入成功')
    fetchData()
    // 清空上传列表
    if (uploadRef.value) {
      uploadRef.value.clearFiles()
    }
  } catch (error) {
    ElMessage.error('导入失败，请检查文件格式')
  } finally {
    importLoading.value = false
  }
}

/** Excel导出 */
const handleExport = async () => {
  try {
    const response = await request.get('/fertilizer/product/export', {
      responseType: 'blob'
    })
    const blob = new Blob([response], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `肥料产品数据_${new Date().toISOString().slice(0, 10)}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

// ==================== 配料子表操作 ====================
const handleAddIngredient = () => {
  ingredientList.value.push({
    __key: Date.now(),
    rawMaterialName: '',
    nutrientContent: null,
    ratio: null
  })
}

const handleRemoveIngredient = (index) => {
  ingredientList.value.splice(index, 1)
}

// ==================== 产品形态标签颜色 ====================
const getProductFormTagType = (form) => {
  const map = { '粉剂': 'info', '颗粒': 'warning', '液体': 'primary', '水剂': 'success' }
  return map[form] || 'info'
}

// ==================== NPK 条形图颜色 ====================
const npkBarStyle = (value, max = 50) => {
  const pct = Math.min((value / max) * 100, 100)
  return { width: pct + '%' }
}

// ==================== 生命周期 ====================
onMounted(() => {
  fetchData()
})
</script>

<template>
  <div class="page-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2 class="page-title">肥料产品管理</h2>
    </div>

    <!-- 搜索区域 -->
    <div class="search-card">
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="关键字">
          <el-input
            v-model="searchForm.keyword"
            placeholder="产品名称 / 企业名称"
            clearable
            :prefix-icon="Search"
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="产品形态">
          <el-select
            v-model="searchForm.productForm"
            placeholder="全部"
            clearable
            style="width: 140px"
          >
            <el-option
              v-for="item in productFormOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="分类标签">
          <el-input
            v-model="searchForm.categoryLabel"
            placeholder="分类标签"
            clearable
            style="width: 140px"
          />
        </el-form-item>
        <el-form-item label="聚类标签">
          <el-input
            v-model="searchForm.clusterLabel"
            placeholder="聚类标签"
            clearable
            style="width: 140px"
          />
        </el-form-item>
        <el-form-item label="省份">
          <el-input
            v-model="searchForm.province"
            placeholder="省份"
            clearable
            style="width: 140px"
          />
        </el-form-item>
        <el-form-item label="有效期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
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
      <!-- 操作按钮栏 -->
      <div class="toolbar">
        <div class="toolbar-left">
          <el-button type="primary" :icon="Plus" class="btn-gradient" @click="handleAdd">
            新增产品
          </el-button>
          <el-button
            type="danger"
            :icon="Delete"
            :disabled="selectedRows.length === 0"
            @click="handleDelete(selectedRows[0])"
          >
            批量删除
          </el-button>
        </div>
        <div class="toolbar-right">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :show-file-list="false"
            accept=".xlsx,.xls"
            :on-change="handleImportSuccess"
          >
            <el-button :icon="Upload" :loading="importLoading">导入Excel</el-button>
          </el-upload>
          <el-button :icon="Download" @click="handleExport">导出Excel</el-button>
        </div>
      </div>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        style="width: 100%; margin-top: 16px"
        @selection-change="(rows) => (selectedRows = rows)"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column prop="companyName" label="企业名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="productName" label="产品名称" min-width="150" show-overflow-tooltip />
        <el-table-column label="产品形态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getProductFormTagType(row.productForm)" size="small">
              {{ row.productForm || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- NPK 条形图 -->
        <el-table-column label="总氮%" width="120" align="center">
          <template #default="{ row }">
            <div class="npk-cell">
              <span class="npk-value">{{ row.totalNitrogen ?? '-' }}</span>
              <div class="npk-bar">
                <div class="npk-bar-inner n-bar" :style="npkBarStyle(row.totalNitrogen)" />
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="P₂O₅%" width="120" align="center">
          <template #default="{ row }">
            <div class="npk-cell">
              <span class="npk-value">{{ row.p2o5 ?? '-' }}</span>
              <div class="npk-bar">
                <div class="npk-bar-inner p-bar" :style="npkBarStyle(row.p2o5)" />
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="K₂O%" width="120" align="center">
          <template #default="{ row }">
            <div class="npk-cell">
              <span class="npk-value">{{ row.k2o ?? '-' }}</span>
              <div class="npk-bar">
                <div class="npk-bar-inner k-bar" :style="npkBarStyle(row.k2o)" />
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="totalInorganicNutrient" label="总无机养分%" width="120" align="center" />
        <el-table-column prop="organicMatter" label="有机质%" width="90" align="center" />
        <el-table-column prop="chlorineCondition" label="含氯情况" width="100" align="center">
          <template #default="{ row }">
            {{ row.chlorineCondition || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="registrationNo" label="登记证号" width="150" show-overflow-tooltip />
        <el-table-column prop="validDate" label="有效期" width="110" align="center" />
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-divider direction="vertical" />
            <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无产品数据" :image-size="100" />
        </template>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="productFormRef"
        :model="productFormData"
        :rules="rules"
        label-width="120px"
        label-position="right"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="企业名称" prop="companyName">
              <el-input v-model="productFormData.companyName" placeholder="请输入企业名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品名称" prop="productName">
              <el-input v-model="productFormData.productName" placeholder="请输入产品名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="产品形态" prop="productForm">
              <el-select v-model="productFormData.productForm" placeholder="请选择产品形态" style="width: 100%">
                <el-option
                  v-for="item in productFormOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="登记证号" prop="registrationNo">
              <el-input v-model="productFormData.registrationNo" placeholder="请输入登记证号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="总氮(%)">
              <el-input-number v-model="productFormData.totalNitrogen" :min="0" :max="99" :precision="1" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="P₂O₅(%)">
              <el-input-number v-model="productFormData.p2o5" :min="0" :max="99" :precision="1" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="K₂O(%)">
              <el-input-number v-model="productFormData.k2o" :min="0" :max="99" :precision="1" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="总无机养分(%)">
              <el-input-number v-model="productFormData.totalInorganicNutrient" :min="0" :max="99" :precision="1" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="有机质(%)">
              <el-input-number v-model="productFormData.organicMatter" :min="0" :max="99" :precision="1" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="含氯情况">
              <el-input v-model="productFormData.chlorineCondition" placeholder="如：高氯/中氯/低氯/无氯" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="有效期">
              <el-date-picker
                v-model="productFormData.validDate"
                type="date"
                placeholder="选择有效期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类标签">
              <el-input v-model="productFormData.categoryLabel" placeholder="分类标签" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="聚类标签">
              <el-input v-model="productFormData.clusterLabel" placeholder="聚类标签" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="省份">
              <el-input v-model="productFormData.province" placeholder="省份" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生产厂家">
              <el-input v-model="productFormData.manufacturer" placeholder="生产厂家" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="标准代号">
          <el-input v-model="productFormData.standardCode" placeholder="如：GB/T 15063-2020" />
        </el-form-item>

        <!-- 配料子表 -->
        <el-divider content-position="left">配料成分</el-divider>
        <div class="ingredient-section">
          <el-button type="primary" size="small" :icon="Plus" plain @click="handleAddIngredient">
            添加配料
          </el-button>
          <el-table :data="ingredientList" border size="small" style="margin-top: 10px">
            <el-table-column label="序号" type="index" width="60" align="center" />
            <el-table-column label="原料名称" min-width="180">
              <template #default="{ row }">
                <el-input v-model="row.rawMaterialName" placeholder="原料名称" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="养分含量(%)" width="150">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.nutrientContent"
                  :min="0"
                  :max="100"
                  :precision="1"
                  size="small"
                  style="width: 100%"
                  controls-position="right"
                />
              </template>
            </el-table-column>
            <el-table-column label="配比(%)" width="150">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.ratio"
                  :min="0"
                  :max="100"
                  :precision="1"
                  size="small"
                  style="width: 100%"
                  controls-position="right"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ $index }">
                <el-button link type="danger" :icon="Delete" size="small" @click="handleRemoveIngredient($index)">
                  删除
                </el-button>
              </template>
            </el-table-column>
            <template #empty>
              <el-empty description="暂无配料数据，请点击上方按钮添加" :image-size="60" />
            </template>
          </el-table>
        </div>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" class="btn-gradient" :loading="dialogLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
// 工具栏
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;

  &-left,
  &-right {
    display: flex;
    align-items: center;
    gap: 10px;
  }
}

// 搜索表单间距
.search-form {
  :deep(.el-form-item) {
    margin-bottom: 0;
  }
}

// NPK 条形图单元格
.npk-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;

  .npk-value {
    font-size: 13px;
    font-weight: 500;
    color: var(--text-primary);
  }

  .npk-bar {
    width: 70px;
    height: 6px;
    background: #f0f0f0;
    border-radius: 3px;
    overflow: hidden;

    .npk-bar-inner {
      height: 100%;
      border-radius: 3px;
      transition: width 0.3s;

      &.n-bar {
        background: linear-gradient(90deg, #40916c, #52b788);
      }
      &.p-bar {
        background: linear-gradient(90deg, #e9c46a, #f4a261);
      }
      &.k-bar {
        background: linear-gradient(90deg, #457b9d, #6baed6);
      }
    }
  }
}

// 配料区域
.ingredient-section {
  padding: 0 12px;
}

// 对话框表单
.el-dialog {
  :deep(.el-form-item) {
    margin-bottom: 18px;
  }
}
</style>
