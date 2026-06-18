<script setup>
/**
 * 角色管理页面
 * 功能：角色列表查询、新增、编辑、删除、分配菜单权限
 */
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Lock } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索条件 ====================
const searchForm = reactive({
  name: ''
})

// ==================== 分页参数 ====================
const page = ref(1)
const size = ref(10)
const total = ref(0)

// ==================== 表格数据 ====================
const tableData = ref([])
const tableLoading = ref(false)

// ==================== 新增/编辑对话框 ====================
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const isEdit = ref(false)
const formLoading = ref(false)
const formRef = ref(null)

// ==================== 权限分配对话框 ====================
const permDialogVisible = ref(false)
const permRoleId = ref(null)
const permRoleName = ref('')
const menuTree = ref([])
const checkedMenuIds = ref([])
const menuTreeRef = ref(null)
const permLoading = ref(false)
// 半选节点
const halfCheckedMenuIds = ref([])

// ==================== 表单数据 ====================
const formData = reactive({
  id: null,
  name: '',
  code: '',
  description: '',
  dataScope: 'ALL',
  sortOrder: 0
})

// ==================== 表单校验规则 ====================
const formRules = {
  name: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 30, message: '角色名称长度2-30个字符', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入角色编码', trigger: 'blur' },
    { min: 2, max: 30, message: '角色编码长度2-30个字符', trigger: 'blur' }
  ],
  dataScope: [
    { required: true, message: '请选择数据权限范围', trigger: 'change' }
  ]
}

// ==================== 下拉选项 ====================
const dataScopeOptions = [
  { label: '全部数据', value: 'ALL' },
  { label: '本组织数据', value: 'ORG' },
  { label: '本组织及下级', value: 'ORG_AND_CHILD' },
  { label: '仅本人数据', value: 'SELF' }
]

const dataScopeMap = {
  'ALL': '全部数据',
  'ORG': '本组织数据',
  'ORG_AND_CHILD': '本组织及下级',
  'SELF': '仅本人数据'
}

// ==================== 方法 ====================

/** 查询角色列表 */
const fetchData = async () => {
  tableLoading.value = true
  try {
    const res = await request.get('/system/role/list', {
      params: {
        page: page.value,
        size: size.value,
        ...searchForm
      }
    })
    // 角色列表可能直接返回数组或分页数据
    if (res.data && Array.isArray(res.data.content)) {
      tableData.value = res.data.content
      total.value = res.data.totalElements || 0
    } else if (Array.isArray(res.data)) {
      tableData.value = res.data
      total.value = res.data.length
    } else {
      tableData.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('查询角色列表失败', error)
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
  searchForm.name = ''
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

/** 打开新增对话框 */
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增角色'
  resetForm()
  dialogVisible.value = true
}

/** 打开编辑对话框 */
const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑角色'
  resetForm()
  try {
    const res = await request.get('/system/role/' + row.id)
    const data = res.data
    formData.id = data.id
    formData.name = data.name || ''
    formData.code = data.code || ''
    formData.description = data.description || ''
    formData.dataScope = data.dataScope || 'ALL'
    formData.sortOrder = data.sortOrder || 0
  } catch (error) {
    console.error('获取角色详情失败', error)
  }
  dialogVisible.value = true
}

/** 重置表单 */
const resetForm = () => {
  formData.id = null
  formData.name = ''
  formData.code = ''
  formData.description = ''
  formData.dataScope = 'ALL'
  formData.sortOrder = 0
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
      if (isEdit.value) {
        await request.put('/system/role/' + formData.id, formData)
        ElMessage.success('角色更新成功')
      } else {
        await request.post('/system/role', formData)
        ElMessage.success('角色创建成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch (error) {
      console.error('提交角色数据失败', error)
    } finally {
      formLoading.value = false
    }
  })
}

/** 删除角色 */
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除角色「${row.name}」吗？删除后，拥有该角色的用户将失去相应权限。此操作不可撤销。`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    }
  ).then(async () => {
    try {
      await request.delete('/system/role/' + row.id)
      ElMessage.success('角色删除成功')
      if (tableData.value.length === 1 && page.value > 1) {
        page.value--
      }
      fetchData()
    } catch (error) {
      console.error('删除角色失败', error)
    }
  }).catch(() => {
    // 用户取消
  })
}

/** 打开权限分配对话框 */
const handleAssignPermission = async (row) => {
  permRoleId.value = row.id
  permRoleName.value = row.name
  // 加载菜单树
  try {
    const res = await request.get('/system/menu/tree')
    menuTree.value = res.data || []
  } catch (error) {
    console.error('获取菜单树失败', error)
    menuTree.value = []
  }
  // 加载角色已有菜单权限
  try {
    const res = await request.get('/system/role/' + row.id + '/menus')
    checkedMenuIds.value = res.data || []
    halfCheckedMenuIds.value = []
  } catch (error) {
    console.error('获取角色菜单权限失败', error)
    checkedMenuIds.value = []
    halfCheckedMenuIds.value = []
  }
  permDialogVisible.value = true

  // 等待DOM更新后设置选中状态
  await nextTick()
  if (menuTreeRef.value) {
    menuTreeRef.value.setCheckedKeys(checkedMenuIds.value, false)
  }
}

/** 提交权限分配 */
const handlePermSubmit = async () => {
  permLoading.value = true
  try {
    // 获取选中的菜单ID（全选 + 半选）
    const checkedKeys = menuTreeRef.value ? menuTreeRef.value.getCheckedKeys(false) : []
    const halfCheckedKeys = menuTreeRef.value ? menuTreeRef.value.getHalfCheckedKeys() : []
    const allMenuIds = [...checkedKeys, ...halfCheckedKeys]

    await request.post('/system/role/' + permRoleId.value + '/menus', {
      menuIds: allMenuIds
    })
    ElMessage.success('菜单权限分配成功')
    permDialogVisible.value = false
  } catch (error) {
    console.error('分配菜单权限失败', error)
  } finally {
    permLoading.value = false
  }
}

/** 过滤空节点（el-tree需要） */
const filterEmptyChildren = (data) => {
  if (!data || !Array.isArray(data)) return []
  return data.filter(node => {
    if (node.children && node.children.length === 0) {
      delete node.children
    } else if (node.children) {
      node.children = filterEmptyChildren(node.children)
    }
    return true
  })
}

// ==================== 生命周期 ====================
onMounted(() => {
  fetchData()
})
</script>

<template>
  <div class="role-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">角色管理</h2>
    </div>

    <!-- 搜索区域 -->
    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="角色名称">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入角色名称"
            clearable
            :prefix-icon="Search"
            @keyup.enter="handleSearch"
            style="width: 220px;"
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
      <div class="table-toolbar">
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增角色</el-button>
      </div>

      <el-table
        v-loading="tableLoading"
        :data="tableData"
        border
        stripe
        style="width: 100%;"
        :header-cell-style="{ background: '#f5f7fa', color: '#2d3436', fontWeight: 600 }"
        empty-text="暂无角色数据"
      >
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="角色名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="code" label="角色编码" min-width="140" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
        <el-table-column label="数据权限范围" width="140" align="center">
          <template #default="{ row }">
            <el-tag type="success" size="small">{{ dataScopeMap[row.dataScope] || row.dataScope }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
        <el-table-column prop="createTime" label="创建时间" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link :icon="Lock" @click="handleAssignPermission(row)">分配权限</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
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
        label-width="120px"
        label-position="right"
      >
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入角色名称" maxlength="30" show-word-limit />
        </el-form-item>
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="formData.code" placeholder="请输入角色编码，如 ROLE_ADMIN" :disabled="isEdit" maxlength="30" show-word-limit />
        </el-form-item>
        <el-form-item label="角色描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="数据权限范围" prop="dataScope">
          <el-select v-model="formData.dataScope" placeholder="请选择数据权限范围" style="width: 100%;">
            <el-option
              v-for="item in dataScopeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" controls-position="right" style="width: 160px;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="formLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 分配权限对话框 -->
    <el-dialog
      v-model="permDialogVisible"
      :title="`分配菜单权限 - ${permRoleName}`"
      width="520px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-tree
        ref="menuTreeRef"
        :data="menuTree"
        show-checkbox
        node-key="id"
        :props="{ label: 'name', children: 'children' }"
        :default-expand-all="false"
        :default-checked-keys="checkedMenuIds"
        default-expand-all
        highlight-current
        empty-text="暂无菜单数据"
      >
        <template #default="{ node, data }">
          <span class="menu-tree-node">
            <el-icon v-if="data.icon" style="margin-right: 6px;">
              <component :is="data.icon" />
            </el-icon>
            <span>{{ node.label }}</span>
            <el-tag
              v-if="data.type"
              size="small"
              :type="data.type === 'M' ? '' : data.type === 'C' ? 'success' : 'warning'"
              style="margin-left: 8px;"
            >
              {{ data.type === 'M' ? '目录' : data.type === 'C' ? '菜单' : '按钮' }}
            </el-tag>
          </span>
        </template>
      </el-tree>
      <template #footer>
        <el-button @click="permDialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="permLoading" @click="handlePermSubmit">保存权限</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.role-container {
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

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* ==================== 菜单树节点 ==================== */
.menu-tree-node {
  display: flex;
  align-items: center;
  font-size: 14px;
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

:deep(.el-tree) {
  max-height: 400px;
  overflow-y: auto;
}
</style>
