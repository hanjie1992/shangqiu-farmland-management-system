<script setup>
/**
 * 组织管理页面
 * 功能：组织树形表格展示、新增、编辑、删除
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 树形表格数据 ====================
const tableData = ref([])
const tableLoading = ref(false)
const defaultExpandAll = ref(true)

// ==================== 新增/编辑对话框 ====================
const dialogVisible = ref(false)
const dialogTitle = ref('新增组织')
const isEdit = ref(false)
const formLoading = ref(false)
const formRef = ref(null)

// ==================== 表单数据 ====================
const formData = reactive({
  id: null,
  parentId: null,
  name: '',
  orgType: 'DEPT',
  districtCode: '',
  leader: '',
  phone: '',
  address: '',
  sortOrder: 0,
  status: 1
})

// ==================== 组织树（用于父级选择） ====================
const orgTree = ref([])

// ==================== 表单校验规则 ====================
const formRules = {
  name: [
    { required: true, message: '请输入组织名称', trigger: 'blur' },
    { min: 2, max: 50, message: '组织名称长度2-50个字符', trigger: 'blur' }
  ],
  orgType: [
    { required: true, message: '请选择组织类型', trigger: 'change' }
  ]
}

// ==================== 下拉选项 ====================
const orgTypeOptions = [
  { label: '市级单位', value: 'CITY' },
  { label: '区县单位', value: 'DISTRICT' },
  { label: '乡镇单位', value: 'TOWN' },
  { label: '村级组织', value: 'VILLAGE' },
  { label: '部门', value: 'DEPT' },
  { label: '其他', value: 'OTHER' }
]

const orgTypeMap = {
  'CITY': '市级单位',
  'DISTRICT': '区县单位',
  'TOWN': '乡镇单位',
  'VILLAGE': '村级组织',
  'DEPT': '部门',
  'OTHER': '其他'
}

// ==================== 方法 ====================

/** 获取组织树 */
const fetchData = async () => {
  tableLoading.value = true
  try {
    const res = await request.get('/system/org/tree')
    tableData.value = res.data || []
    orgTree.value = JSON.parse(JSON.stringify(res.data || []))
  } catch (error) {
    console.error('获取组织树失败', error)
    tableData.value = []
    orgTree.value = []
  } finally {
    tableLoading.value = false
  }
}

/** 打开新增对话框 */
const handleAdd = (parentRow) => {
  isEdit.value = false
  dialogTitle.value = '新增组织'
  resetForm()
  if (parentRow) {
    formData.parentId = parentRow.id
  }
  dialogVisible.value = true
}

/** 打开编辑对话框 */
const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑组织'
  resetForm()
  try {
    const res = await request.get('/system/org/' + row.id)
    const data = res.data
    formData.id = data.id
    formData.parentId = data.parentId || null
    formData.name = data.name || ''
    formData.orgType = data.orgType || 'DEPT'
    formData.districtCode = data.districtCode || ''
    formData.leader = data.leader || ''
    formData.phone = data.phone || ''
    formData.address = data.address || ''
    formData.sortOrder = data.sortOrder || 0
    formData.status = data.status !== undefined ? data.status : 1
  } catch (error) {
    console.error('获取组织详情失败', error)
  }
  dialogVisible.value = true
}

/** 重置表单 */
const resetForm = () => {
  formData.id = null
  formData.parentId = null
  formData.name = ''
  formData.orgType = 'DEPT'
  formData.districtCode = ''
  formData.leader = ''
  formData.phone = ''
  formData.address = ''
  formData.sortOrder = 0
  formData.status = 1
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    formLoading.value = true
    try {
      const submitData = { ...formData }
      if (submitData.parentId === null || submitData.parentId === undefined) {
        submitData.parentId = 0
      }

      if (isEdit.value) {
        await request.put('/system/org/' + formData.id, submitData)
        ElMessage.success('组织更新成功')
      } else {
        await request.post('/system/org', submitData)
        ElMessage.success('组织创建成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch (error) {
      console.error('提交组织数据失败', error)
    } finally {
      formLoading.value = false
    }
  })
}

/** 删除组织 */
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除组织「${row.name}」吗？如果有子组织也会一并删除。此操作不可撤销。`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    }
  ).then(async () => {
    try {
      await request.delete('/system/org/' + row.id)
      ElMessage.success('组织删除成功')
      fetchData()
    } catch (error) {
      console.error('删除组织失败', error)
    }
  }).catch(() => {
    // 用户取消
  })
}

// ==================== 生命周期 ====================
onMounted(() => {
  fetchData()
})
</script>

<template>
  <div class="org-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">组织管理</h2>
    </div>

    <!-- 表格区域 -->
    <div class="table-card">
      <div class="table-toolbar">
        <div class="toolbar-left">
          <el-button type="primary" :icon="Plus" @click="handleAdd()">新增根组织</el-button>
          <el-button @click="defaultExpandAll = !defaultExpandAll">
            {{ defaultExpandAll ? '折叠全部' : '展开全部' }}
          </el-button>
        </div>
      </div>

      <el-table
        v-loading="tableLoading"
        :data="tableData"
        row-key="id"
        border
        stripe
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :default-expand-all="defaultExpandAll"
        style="width: 100%;"
        :header-cell-style="{ background: '#f5f7fa', color: '#2d3436', fontWeight: 600 }"
        empty-text="暂无组织数据"
      >
        <el-table-column prop="name" label="名称" min-width="200" show-overflow-tooltip />
        <el-table-column label="类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag type="success" size="small">{{ orgTypeMap[row.orgType] || row.orgType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="districtCode" label="行政区划代码" width="140" align="center" show-overflow-tooltip />
        <el-table-column prop="leader" label="负责人" width="110" show-overflow-tooltip />
        <el-table-column prop="phone" label="电话" width="140" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Plus" size="small" @click="handleAdd(row)">添加子级</el-button>
            <el-button type="primary" link :icon="Edit" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="620px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        label-position="right"
      >
        <el-form-item label="上级组织" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="orgTree"
            placeholder="不选择则为根组织"
            clearable
            check-strictly
            :props="{ label: 'name', value: 'id', children: 'children' }"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item label="组织名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入组织名称" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="组织类型" prop="orgType">
          <el-select v-model="formData.orgType" placeholder="请选择组织类型" style="width: 100%;">
            <el-option
              v-for="item in orgTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="行政区划代码" prop="districtCode">
          <el-input v-model="formData.districtCode" placeholder="请输入行政区划代码" maxlength="12" show-word-limit />
        </el-form-item>

        <el-form-item label="负责人" prop="leader">
          <el-input v-model="formData.leader" placeholder="请输入负责人姓名" maxlength="20" />
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入联系电话" maxlength="11" />
        </el-form-item>

        <el-form-item label="地址" prop="address">
          <el-input v-model="formData.address" placeholder="请输入详细地址" maxlength="200" show-word-limit />
        </el-form-item>

        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" controls-position="right" style="width: 160px;" />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="formLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.org-container {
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

/* ==================== 表格卡片 ==================== */
.table-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.toolbar-left {
  display: flex;
  gap: 8px;
}

/* ==================== 通用 ==================== */
:deep(.el-button--primary) {
  --el-button-bg-color: var(--primary-color, #2d6a4f);
  --el-button-border-color: var(--primary-color, #2d6a4f);
  --el-button-hover-bg-color: var(--primary-light, #40916c);
  --el-button-hover-border-color: var(--primary-light, #40916c);
}
</style>
