<script setup>
/**
 * 地块管理页面
 * 功能：地块信息查询、新增、编辑、删除、面积统计
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索条件 ====================
const searchForm = reactive({
  keyword: '',
  landType: '',
  districtCode: ''
})

// ==================== 分页参数 ====================
const page = ref(1)
const size = ref(10)
const total = ref(0)

// ==================== 表格数据 ====================
const tableData = ref([])
const tableLoading = ref(false)

// ==================== 面积统计 ====================
const statsData = reactive({
  totalArea: 0,
  plotCount: 0
})

// ==================== 对话框状态 ====================
const dialogVisible = ref(false)
const dialogTitle = ref('新增地块')
const isEdit = ref(false)
const formLoading = ref(false)
const formRef = ref(null)

// ==================== 表单数据 ====================
const formData = reactive({
  id: null,
  code: '',
  name: '',
  area: null,
  ownership: '',
  landType: '',
  soilType: '',
  longitude: null,
  latitude: null,
  address: '',
  districtCode: '',
  qualityGrade: null,
  isHighStandard: false,
  irrigationType: '',
  drainageCondition: ''
})

// ==================== 表单校验规则 ====================
const formRules = {
  code: [{ required: true, message: '请输入地块编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入地块名称', trigger: 'blur' }],
  area: [{ required: true, message: '请输入面积', trigger: 'blur' }],
  landType: [{ required: true, message: '请选择地类', trigger: 'change' }],
  districtCode: [{ required: true, message: '请输入行政区划代码', trigger: 'blur' }]
}

// ==================== 下拉选项 ====================
const landTypeOptions = [
  { label: '水田', value: '水田' },
  { label: '水浇地', value: '水浇地' },
  { label: '旱地', value: '旱地' }
]

const soilTypeOptions = [
  { label: '沙土', value: '沙土' },
  { label: '壤土', value: '壤土' },
  { label: '粘土', value: '粘土' },
  { label: '砂壤土', value: '砂壤土' }
]

const irrigationOptions = [
  { label: '喷灌', value: '喷灌' },
  { label: '滴灌', value: '滴灌' },
  { label: '漫灌', value: '漫灌' },
  { label: '渗灌', value: '渗灌' },
  { label: '无', value: '无' }
]

const drainageOptions = [
  { label: '良好', value: '良好' },
  { label: '一般', value: '一般' },
  { label: '较差', value: '较差' }
]

// ==================== 方法 ====================

/** 获取地块列表 */
const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = {
      page: page.value,
      size: size.value
    }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.landType) params.landType = searchForm.landType
    if (searchForm.districtCode) params.districtCode = searchForm.districtCode

    const res = await request.get('/farmland/plot/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (error) {
    console.error('获取地块列表失败', error)
    tableData.value = []
    total.value = 0
  } finally {
    tableLoading.value = false
  }
}

/** 获取面积统计 */
const fetchStats = async () => {
  try {
    const res = await request.get('/farmland/plot/map-data')
    if (res.data) {
      const plots = Array.isArray(res.data) ? res.data : []
      statsData.totalArea = plots.reduce((sum, p) => sum + (p.area || 0), 0).toFixed(2)
      statsData.plotCount = plots.length
    }
  } catch (error) {
    console.error('获取地块统计失败', error)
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
  searchForm.landType = ''
  searchForm.districtCode = ''
  page.value = 1
  fetchData()
}

/** 分页 */
const handleSizeChange = (val) => { size.value = val; page.value = 1; fetchData() }
const handleCurrentChange = (val) => { page.value = val; fetchData() }

/** 新增 */
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增地块'
  resetForm()
  dialogVisible.value = true
}

/** 编辑 */
const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑地块'
  try {
    const res = await request.get('/farmland/plot/' + row.id)
    const data = res.data
    Object.assign(formData, {
      id: data.id, code: data.code || '', name: data.name || '',
      area: data.area || null, ownership: data.ownership || '',
      landType: data.landType || '', soilType: data.soilType || '',
      longitude: data.longitude || null, latitude: data.latitude || null,
      address: data.address || '', districtCode: data.districtCode || '',
      qualityGrade: data.qualityGrade || null,
      isHighStandard: data.isHighStandard || false,
      irrigationType: data.irrigationType || '',
      drainageCondition: data.drainageCondition || ''
    })
  } catch (error) {
    console.error('获取地块详情失败', error)
  }
  dialogVisible.value = true
}

/** 重置表单 */
const resetForm = () => {
  Object.assign(formData, {
    id: null, code: '', name: '', area: null, ownership: '',
    landType: '', soilType: '', longitude: null, latitude: null,
    address: '', districtCode: '', qualityGrade: null,
    isHighStandard: false, irrigationType: '', drainageCondition: ''
  })
  if (formRef.value) formRef.value.resetFields()
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    formLoading.value = true
    try {
      const submitData = { ...formData }
      if (isEdit.value) {
        await request.put('/farmland/plot/' + formData.id, submitData)
        ElMessage.success('地块信息更新成功')
      } else {
        await request.post('/farmland/plot', submitData)
        ElMessage.success('地块创建成功')
      }
      dialogVisible.value = false
      fetchData()
      fetchStats()
    } catch (error) {
      console.error('提交地块数据失败', error)
    } finally {
      formLoading.value = false
    }
  })
}

/** 删除 */
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除地块「${row.name}」吗？此操作不可撤销。`,
    '删除确认',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await request.delete('/farmland/plot/' + row.id)
      ElMessage.success('地块删除成功')
      if (tableData.value.length === 1 && page.value > 1) page.value--
      fetchData()
      fetchStats()
    } catch (error) { console.error('删除地块失败', error) }
  }).catch(() => {})
}

// ==================== 生命周期 ====================
onMounted(() => {
  fetchData()
  fetchStats()
})
</script>

<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">地块管理</h2>
    </div>

    <!-- 面积统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon"><el-icon :size="32"><HomeFilled /></el-icon></div>
        <div class="stat-info">
          <div class="stat-label">耕地总面积</div>
          <div class="stat-value">{{ statsData.totalArea }} <span class="stat-unit">亩</span></div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon"><el-icon :size="32"><Grid /></el-icon></div>
        <div class="stat-info">
          <div class="stat-label">地块总数</div>
          <div class="stat-value">{{ statsData.plotCount }} <span class="stat-unit">块</span></div>
        </div>
      </div>
    </div>

    <!-- 搜索卡片 -->
    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="请输入地块名称/编号" clearable :prefix-icon="Search" @keyup.enter="handleSearch" style="width: 200px;" />
        </el-form-item>
        <el-form-item label="地类">
          <el-select v-model="searchForm.landType" placeholder="请选择地类" clearable style="width: 150px;">
            <el-option v-for="item in landTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="行政区划代码">
          <el-input v-model="searchForm.districtCode" placeholder="请输入区划代码" clearable style="width: 160px;" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格卡片 -->
    <div class="table-card">
      <div class="table-toolbar">
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增地块</el-button>
      </div>

      <el-table v-loading="tableLoading" :data="tableData" border stripe style="width: 100%;" :header-cell-style="{ background: '#f5f7fa', color: '#2d3436', fontWeight: 600 }" empty-text="暂无地块数据">
        <el-table-column prop="code" label="地块编号" min-width="120" show-overflow-tooltip />
        <el-table-column prop="name" label="名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="area" label="面积(亩)" width="100" align="center" />
        <el-table-column prop="landType" label="地类" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.landType === '水田' ? 'primary' : row.landType === '水浇地' ? 'success' : 'warning'" size="small">{{ row.landType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="soilType" label="土壤类型" width="100" align="center" />
        <el-table-column prop="qualityGrade" label="质量等级" width="90" align="center" />
        <el-table-column prop="currentCrop" label="当前作物" min-width="110" show-overflow-tooltip />
        <el-table-column label="高标准农田" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isHighStandard ? 'success' : 'info'" size="small">{{ row.isHighStandard ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10, 20, 50, 100]" layout="total, sizes, prev, pager, next, jumper" background @size-change="handleSizeChange" @current-change="handleCurrentChange" />
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="110px" label-position="right">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="地块编号" prop="code">
              <el-input v-model="formData.code" placeholder="请输入地块编号" maxlength="50" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="地块名称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入地块名称" maxlength="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="面积(亩)" prop="area">
              <el-input-number v-model="formData.area" :precision="2" :min="0" placeholder="请输入面积" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="权属" prop="ownership">
              <el-input v-model="formData.ownership" placeholder="请输入权属信息" maxlength="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="地类" prop="landType">
              <el-select v-model="formData.landType" placeholder="请选择地类" style="width: 100%;">
                <el-option v-for="item in landTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="土壤类型" prop="soilType">
              <el-select v-model="formData.soilType" placeholder="请选择土壤类型" style="width: 100%;">
                <el-option v-for="item in soilTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="经度" prop="longitude">
              <el-input-number v-model="formData.longitude" :precision="6" placeholder="请输入经度" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" prop="latitude">
              <el-input-number v-model="formData.latitude" :precision="6" placeholder="请输入纬度" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="地址" prop="address">
          <el-input v-model="formData.address" placeholder="请输入地址" maxlength="200" />
        </el-form-item>
        <el-form-item label="行政区划代码" prop="districtCode">
          <el-input v-model="formData.districtCode" placeholder="请输入行政区划代码" maxlength="20" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="质量等级" prop="qualityGrade">
              <el-input-number v-model="formData.qualityGrade" :min="1" :max="10" placeholder="1-10" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="高标准农田" prop="isHighStandard">
              <el-switch v-model="formData.isHighStandard" active-text="是" inactive-text="否" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="灌溉方式" prop="irrigationType">
              <el-select v-model="formData.irrigationType" placeholder="请选择灌溉方式" style="width: 100%;">
                <el-option v-for="item in irrigationOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排水条件" prop="drainageCondition">
              <el-select v-model="formData.drainageCondition" placeholder="请选择排水条件" style="width: 100%;">
                <el-option v-for="item in drainageOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="formLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }

/* 统计卡片 */
.stats-row { display: flex; gap: 16px; }
.stat-card {
  flex: 1; display: flex; align-items: center; gap: 16px;
  background: linear-gradient(135deg, #2d6a4f, #40916c);
  border-radius: 12px; padding: 20px 24px; color: #ffffff;
  box-shadow: 0 4px 16px rgba(45, 106, 79, 0.2);
}
.stat-icon { opacity: 0.8; }
.stat-label { font-size: 14px; opacity: 0.9; margin-bottom: 4px; }
.stat-value { font-size: 28px; font-weight: 700; }
.stat-unit { font-size: 14px; font-weight: 400; opacity: 0.8; }

/* 页面标题 */
.page-header { display: flex; align-items: center; justify-content: space-between; }
.page-title { font-size: 20px; font-weight: 600; color: #2d3436; margin: 0; padding-left: 12px; border-left: 4px solid #2d6a4f; }

/* 搜索卡片 */
.search-card { background: #fff; border-radius: 12px; padding: 20px 24px 4px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.search-card :deep(.el-form-item) { margin-bottom: 16px; }

/* 表格卡片 */
.table-card { background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.table-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }

:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #2d6a4f; }
</style>
