<script setup>
/**
 * 数据字典管理页面
 * 功能：字典树形表格展示、新增、编辑、删除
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
const dialogTitle = ref('新增字典')
const isEdit = ref(false)
const formLoading = ref(false)
const formRef = ref(null)

// ==================== 表单数据 ====================
const formData = reactive({
  id: null,
  parentId: null,
  dictType: '',
  dictLabel: '',
  dictValue: '',
  sortOrder: 0,
  status: 1,
  description: ''
})

// ==================== 字典树（用于父级选择） ====================
const dictTree = ref([])

// ==================== 表单校验规则 ====================
const formRules = {
  dictType: [
    { required: true, message: '请输入字典类型', trigger: 'blur' },
    { min: 2, max: 50, message: '字典类型长度2-50个字符', trigger: 'blur' }
  ],
  dictLabel: [
    { required: true, message: '请输入字典名称', trigger: 'blur' }
  ],
  dictValue: [
    { required: true, message: '请输入字典值', trigger: 'blur' }
  ]
}

// ==================== 方法 ====================

/** 获取字典树 */
const fetchData = async () => {
  tableLoading.value = true
  try {
    const res = await request.get('/system/dict/tree')
    tableData.value = res.data || []
    dictTree.value = JSON.parse(JSON.stringify(res.data || []))
  } catch (error) {
    console.error('获取字典树失败', error)
    tableData.value = []
    dictTree.value = []
  } finally {
    tableLoading.value = false
  }
}

/** 打开新增对话框 */
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增字典'
  resetForm()
  dialogVisible.value = true
}

/** 打开编辑对话框 */
const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑字典'
  resetForm()
  try {
    const res = await request.get('/system/dict/' + row.id)
    const data = res.data
    formData.id = data.id
    formData.parentId = data.parentId || null
    formData.dictType = data.dictType || ''
    formData.dictLabel = data.dictLabel || ''
    formData.dictValue = data.dictValue || ''
    formData.sortOrder = data.sortOrder || 0
    formData.status = data.status !== undefined ? data.status : 1
    formData.description = data.description || ''
  } catch (error) {
    console.error('获取字典详情失败', error)
  }
  dialogVisible.value = true
}

/** 重置表单 */
const resetForm = () => {
  formData.id = null
  formData.parentId = null
  formData.dictType = ''
  formData.dictLabel = ''
  formData.dictValue = ''
  formData.sortOrder = 0
  formData.status = 1
  formData.description = ''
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
        await request.put('/system/dict/' + formData.id, submitData)
        ElMessage.success('字典更新成功')
      } else {
        await request.post('/system/dict', submitData)
        ElMessage.success('字典创建成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch (error) {
      console.error('提交字典数据失败', error)
    } finally {
      formLoading.value = false
    }
  })
}

/** 删除字典 */
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除字典「${row.dictLabel}」吗？此操作不可撤销。`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    }
  ).then(async () => {
    try {
      await request.delete('/system/dict/' + row.id)
      ElMessage.success('字典删除成功')
      fetchData()
    } catch (error) {
      console.error('删除字典失败', error)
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
  <div class="dict-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">数据字典</h2>
    </div>

    <!-- 表格区域 -->
    <div class="table-card">
      <div class="table-toolbar">
        <div class="toolbar-left">
          <el-button type="primary" :icon="Plus" @click="handleAdd()">新增字典</el-button>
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
        empty-text="暂无字典数据"
      >
        <el-table-column prop="dictLabel" label="名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="dictType" label="字典类型" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag v-if="row.dictType" type="info" size="small">{{ row.dictType }}</el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="dictValue" label="字典值" min-width="130" show-overflow-tooltip>
          <template #default="{ row }">
            <code v-if="row.dictValue">{{ row.dictValue }}</code>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="备注" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.description">{{ row.description }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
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
      width="560px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        label-position="right"
      >
        <el-form-item label="上级字典" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="dictTree"
            placeholder="不选择则为顶级字典"
            clearable
            check-strictly
            :props="{ label: 'dictLabel', value: 'id', children: 'children' }"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item label="字典类型" prop="dictType">
          <el-input v-model="formData.dictType" placeholder="请输入字典类型，如 sys_user_status" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="字典名称" prop="dictLabel">
          <el-input v-model="formData.dictLabel" placeholder="请输入字典名称" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="字典值" prop="dictValue">
          <el-input v-model="formData.dictValue" placeholder="请输入字典值" maxlength="50" show-word-limit />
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

        <el-form-item label="备注" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
            maxlength="200"
            show-word-limit
          />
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
.dict-container {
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

/* ==================== 辅助 ==================== */
code {
  background: #f0f2f5;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 13px;
  color: #2d6a4f;
}

.text-muted {
  color: #c0c4cc;
  font-size: 13px;
}

/* ==================== 通用 ==================== */
:deep(.el-button--primary) {
  --el-button-bg-color: var(--primary-color, #2d6a4f);
  --el-button-border-color: var(--primary-color, #2d6a4f);
  --el-button-hover-bg-color: var(--primary-light, #40916c);
  --el-button-hover-border-color: var(--primary-light, #40916c);
}
</style>
