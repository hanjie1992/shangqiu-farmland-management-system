<script setup>
/**
 * 菜单管理页面
 * 功能：菜单树表格展示、新增、编辑、删除
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 树形表格数据 ====================
const tableData = ref([])
const tableLoading = ref(false)
// 默认全部展开
const defaultExpandAll = ref(true)

// ==================== 新增/编辑对话框 ====================
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const isEdit = ref(false)
const formLoading = ref(false)
const formRef = ref(null)

// ==================== 表单数据 ====================
const formData = reactive({
  id: null,
  parentId: null,
  name: '',
  type: 'M',
  path: '',
  component: '',
  icon: '',
  permission: '',
  sortOrder: 0,
  visible: 1,
  status: 1
})

// ==================== 菜单树（用于父级选择） ====================
const menuTree = ref([])

// ==================== 表单校验规则 ====================
const formRules = {
  name: [
    { required: true, message: '请输入菜单名称', trigger: 'blur' },
    { min: 2, max: 30, message: '菜单名称长度2-30个字符', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择菜单类型', trigger: 'change' }
  ],
  sortOrder: [
    { required: true, message: '请输入排序号', trigger: 'blur' }
  ]
}

// ==================== 常量映射 ====================
const typeMap = {
  'M': '目录',
  'C': '菜单',
  'B': '按钮'
}
const typeTagMap = {
  'M': '',
  'C': 'success',
  'B': 'warning'
}

// ==================== 常用图标列表 ====================
const iconOptions = [
  'DataBoard', 'Grid', 'TrendCharts', 'Medal', 'Box', 'PieChart',
  'OfficeBuilding', 'DataLine', 'MagicStick', 'Collection', 'Calendar',
  'Reading', 'WarningFilled', 'Notebook', 'Watermelon', 'Aim', 'List',
  'Sunny', 'Bell', 'ChatDotRound', 'Camera', 'Document', 'CollectionTag',
  'User', 'UserFilled', 'Menu', 'Tickets', 'Monitor', 'Setting',
  'HomeFilled', 'Search', 'Key', 'Crop'
]

// ==================== 方法 ====================

/** 获取菜单树 */
const fetchData = async () => {
  tableLoading.value = true
  try {
    const res = await request.get('/system/menu/tree')
    tableData.value = res.data || []
    menuTree.value = JSON.parse(JSON.stringify(res.data || []))
  } catch (error) {
    console.error('获取菜单树失败', error)
    tableData.value = []
    menuTree.value = []
  } finally {
    tableLoading.value = false
  }
}

/** 打开新增对话框 */
const handleAdd = (parentRow) => {
  isEdit.value = false
  dialogTitle.value = '新增菜单'
  resetForm()
  // 如果指定了父级菜单
  if (parentRow) {
    formData.parentId = parentRow.id
    // 如果父级是目录，默认新菜单类型为菜单；如果父级是菜单则为按钮
    if (parentRow.type === 'M') {
      formData.type = 'C'
    } else if (parentRow.type === 'C') {
      formData.type = 'B'
    }
  }
  dialogVisible.value = true
}

/** 打开编辑对话框 */
const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑菜单'
  resetForm()
  try {
    const res = await request.get('/system/menu/' + row.id)
    const data = res.data
    formData.id = data.id
    formData.parentId = data.parentId || null
    formData.name = data.name || ''
    formData.type = data.type || 'M'
    formData.path = data.path || ''
    formData.component = data.component || ''
    formData.icon = data.icon || ''
    formData.permission = data.permission || ''
    formData.sortOrder = data.sortOrder || 0
    formData.visible = data.visible !== undefined ? data.visible : 1
    formData.status = data.status !== undefined ? data.status : 1
  } catch (error) {
    console.error('获取菜单详情失败', error)
  }
  dialogVisible.value = true
}

/** 重置表单 */
const resetForm = () => {
  formData.id = null
  formData.parentId = null
  formData.name = ''
  formData.type = 'M'
  formData.path = ''
  formData.component = ''
  formData.icon = ''
  formData.permission = ''
  formData.sortOrder = 0
  formData.visible = 1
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
      // 清理：如果类型是目录或按钮，component可能不需要
      const submitData = { ...formData }
      if (submitData.type === 'M') {
        submitData.component = ''
        submitData.permission = ''
      } else if (submitData.type === 'B') {
        submitData.component = ''
        submitData.path = ''
      }
      if (submitData.parentId === null || submitData.parentId === undefined) {
        submitData.parentId = 0
      }

      if (isEdit.value) {
        await request.put('/system/menu/' + formData.id, submitData)
        ElMessage.success('菜单更新成功')
      } else {
        await request.post('/system/menu', submitData)
        ElMessage.success('菜单创建成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch (error) {
      console.error('提交菜单数据失败', error)
    } finally {
      formLoading.value = false
    }
  })
}

/** 删除菜单 */
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除菜单「${row.name}」吗？如果有子菜单也会一并删除。此操作不可撤销。`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    }
  ).then(async () => {
    try {
      await request.delete('/system/menu/' + row.id)
      ElMessage.success('菜单删除成功')
      fetchData()
    } catch (error) {
      console.error('删除菜单失败', error)
    }
  }).catch(() => {
    // 用户取消
  })
}

/** 根据类型获取配套提示 */
const getTypeHint = computed(() => {
  switch (formData.type) {
    case 'M': return '目录类型：需要填写路由路径和图标'
    case 'C': return '菜单类型：需要填写路由路径、组件路径和权限标识'
    case 'B': return '按钮类型：只需要填写权限标识'
    default: return ''
  }
})

// ==================== 生命周期 ====================
onMounted(() => {
  fetchData()
})
</script>

<template>
  <div class="menu-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">菜单管理</h2>
    </div>

    <!-- 表格区域 -->
    <div class="table-card">
      <div class="table-toolbar">
        <div class="toolbar-left">
          <el-button type="primary" :icon="Plus" @click="handleAdd()">新增根菜单</el-button>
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
        empty-text="暂无菜单数据"
      >
        <el-table-column prop="name" label="名称" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <el-icon v-if="row.icon" :size="16" style="margin-right: 6px; vertical-align: middle;">
              <component :is="row.icon" />
            </el-icon>
            <span style="vertical-align: middle;">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="80" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.icon" :size="18">
              <component :is="row.icon" />
            </el-icon>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="typeTagMap[row.type]" size="small">{{ typeMap[row.type] || row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <code v-if="row.path">{{ row.path }}</code>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="permission" label="权限标识" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag v-if="row.permission" type="info" size="small">{{ row.permission }}</el-tag>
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
        <el-table-column label="操作" width="220" align="center" fixed="right">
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
        label-width="100px"
        label-position="right"
      >
        <el-alert
          v-if="getTypeHint"
          :title="getTypeHint"
          type="info"
          :closable="false"
          show-icon
          style="margin-bottom: 16px;"
        />

        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="menuTree"
            placeholder="不选择则为根菜单"
            clearable
            check-strictly
            :props="{ label: 'name', value: 'id', children: 'children' }"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入菜单名称" maxlength="30" show-word-limit />
        </el-form-item>

        <el-form-item label="菜单类型" prop="type">
          <el-radio-group v-model="formData.type">
            <el-radio value="M">目录</el-radio>
            <el-radio value="C">菜单</el-radio>
            <el-radio value="B">按钮</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="formData.type !== 'B'" label="路由路径" prop="path">
          <el-input v-model="formData.path" placeholder="如 /system/user" />
        </el-form-item>

        <el-form-item v-if="formData.type === 'C'" label="组件路径" prop="component">
          <el-input v-model="formData.component" placeholder="如 system/user/index" />
        </el-form-item>

        <el-form-item label="图标" prop="icon">
          <el-select v-model="formData.icon" placeholder="请选择图标" clearable filterable style="width: 100%;">
            <el-option
              v-for="icon in iconOptions"
              :key="icon"
              :label="icon"
              :value="icon"
            >
              <div style="display: flex; align-items: center; gap: 8px;">
                <el-icon :size="16"><component :is="icon" /></el-icon>
                <span>{{ icon }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item v-if="formData.type !== 'M'" label="权限标识" prop="permission">
          <el-input v-model="formData.permission" placeholder="如 system:user:list" />
        </el-form-item>

        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" controls-position="right" style="width: 160px;" />
        </el-form-item>

        <el-form-item label="是否可见" prop="visible">
          <el-radio-group v-model="formData.visible">
            <el-radio :value="1">可见</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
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
.menu-container {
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
