<script setup>
/**
 * 用户管理页面
 * 功能：用户列表查询、新增、编辑、删除、重置密码、状态切换
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Key } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 搜索条件 ====================
const searchForm = reactive({
  username: '',
  orgId: null,
  status: null
})

// ==================== 分页参数 ====================
const page = ref(1)
const size = ref(10)
const total = ref(0)

// ==================== 表格数据 ====================
const tableData = ref([])
const tableLoading = ref(false)

// ==================== 对话框状态 ====================
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const isEdit = ref(false)
const formLoading = ref(false)
const formRef = ref(null)

// ==================== 重置密码对话框 ====================
const passwordDialogVisible = ref(false)
const passwordForm = reactive({
  userId: null,
  newPassword: '123456'
})
const passwordFormRef = ref(null)

// ==================== 表单数据 ====================
const formData = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: '',
  orgId: null,
  status: 1,
  roleIds: []
})

// ==================== 表单校验规则 ====================
const formRules = computed(() => ({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 30, message: '用户名长度3-30个字符', trigger: 'blur' }
  ],
  password: isEdit.value ? [] : [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  orgId: [
    { required: true, message: '请选择所属组织', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}))

// 密码校验规则
const passwordRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20个字符', trigger: 'blur' }
  ]
}

// ==================== 可选数据 ====================
const orgTree = ref([])
const roleList = ref([])
const statusOptions = [
  { label: '启用', value: 1 },
  { label: '禁用', value: 0 }
]

// ==================== 方法 ====================

/** 获取组织树 */
const fetchOrgTree = async () => {
  try {
    const res = await request.get('/system/org/tree')
    orgTree.value = res.data || []
  } catch (error) {
    console.error('获取组织树失败', error)
  }
}

/** 获取角色列表 */
const fetchRoleList = async () => {
  try {
    const res = await request.get('/system/role/list')
    roleList.value = res.data || []
  } catch (error) {
    console.error('获取角色列表失败', error)
  }
}

/** 查询用户列表 */
const fetchData = async () => {
  tableLoading.value = true
  try {
    const params = {
      page: page.value,
      size: size.value,
      ...searchForm
    }
    // 移除空值参数
    Object.keys(params).forEach(key => {
      if (params[key] === null || params[key] === '' || params[key] === undefined) {
        delete params[key]
      }
    })
    const res = await request.get('/system/user/page', { params })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (error) {
    console.error('查询用户列表失败', error)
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
  searchForm.username = ''
  searchForm.orgId = null
  searchForm.status = null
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
  dialogTitle.value = '新增用户'
  resetForm()
  dialogVisible.value = true
}

/** 打开编辑对话框 */
const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑用户'
  resetForm()
  try {
    const res = await request.get('/system/user/' + row.id)
    const data = res.data
    formData.id = data.id
    formData.username = data.username || ''
    formData.realName = data.realName || ''
    formData.email = data.email || ''
    formData.phone = data.phone || ''
    formData.orgId = data.orgId || null
    formData.status = data.status !== undefined ? data.status : 1
    formData.roleIds = data.roleIds || []
  } catch (error) {
    console.error('获取用户详情失败', error)
  }
  dialogVisible.value = true
}

/** 重置表单 */
const resetForm = () => {
  formData.id = null
  formData.username = ''
  formData.password = ''
  formData.realName = ''
  formData.email = ''
  formData.phone = ''
  formData.orgId = null
  formData.status = 1
  formData.roleIds = []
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
      // 编辑时不需要password字段
      if (isEdit.value) {
        delete submitData.password
      }
      if (isEdit.value) {
        await request.put('/system/user/' + formData.id, submitData)
        ElMessage.success('用户更新成功')
      } else {
        await request.post('/system/user', submitData)
        ElMessage.success('用户创建成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch (error) {
      console.error('提交用户数据失败', error)
    } finally {
      formLoading.value = false
    }
  })
}

/** 删除用户 */
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除用户「${row.username}」吗？此操作不可撤销。`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    }
  ).then(async () => {
    try {
      await request.delete('/system/user/' + row.id)
      ElMessage.success('用户删除成功')
      // 如果当前页数据删完了，回退一页
      if (tableData.value.length === 1 && page.value > 1) {
        page.value--
      }
      fetchData()
    } catch (error) {
      console.error('删除用户失败', error)
    }
  }).catch(() => {
    // 用户取消删除
  })
}

/** 切换用户状态 */
const handleStatusChange = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const statusText = newStatus === 1 ? '启用' : '禁用'
  try {
    await request.put('/system/user/' + row.id, {
      ...row,
      status: newStatus
    })
    ElMessage.success(`用户已${statusText}`)
    fetchData()
  } catch (error) {
    console.error('切换用户状态失败', error)
    // 恢复原状态
    row.status = row.status === 1 ? 0 : 1
  }
}

/** 打开重置密码对话框 */
const handleOpenPassword = (row) => {
  passwordForm.userId = row.id
  passwordForm.newPassword = '123456'
  passwordDialogVisible.value = true
  if (passwordFormRef.value) {
    passwordFormRef.value.resetFields()
  }
}

/** 提交重置密码 */
const handleResetPassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await request.put('/system/user/' + passwordForm.userId + '/reset-password', {
        password: passwordForm.newPassword
      })
      ElMessage.success('密码重置成功')
      passwordDialogVisible.value = false
    } catch (error) {
      console.error('重置密码失败', error)
    }
  })
}

// ==================== 生命周期 ====================
onMounted(() => {
  fetchOrgTree()
  fetchRoleList()
  fetchData()
})
</script>

<template>
  <div class="user-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">用户管理</h2>
    </div>

    <!-- 搜索区域 -->
    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="用户名">
          <el-input
            v-model="searchForm.username"
            placeholder="请输入用户名"
            clearable
            :prefix-icon="Search"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="所属组织">
          <el-tree-select
            v-model="searchForm.orgId"
            :data="orgTree"
            placeholder="请选择组织"
            clearable
            check-strictly
            :props="{ label: 'name', value: 'id', children: 'children' }"
            style="width: 200px;"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 140px;">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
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
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增用户</el-button>
      </div>

      <el-table
        v-loading="tableLoading"
        :data="tableData"
        border
        stripe
        style="width: 100%;"
        :header-cell-style="{ background: '#f5f7fa', color: '#2d3436', fontWeight: 600 }"
        empty-text="暂无用户数据"
      >
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip />
        <el-table-column prop="realName" label="姓名" min-width="100" show-overflow-tooltip />
        <el-table-column prop="orgName" label="所属组织" min-width="140" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" min-width="130" show-overflow-tooltip />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              :active-value="1"
              :inactive-value="0"
              active-text="启用"
              inactive-text="禁用"
              inline-prompt
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link :icon="Key" @click="handleOpenPassword(row)">重置密码</el-button>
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
      width="600px"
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
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="formData.username"
            placeholder="请输入用户名"
            :disabled="isEdit"
            maxlength="30"
            show-word-limit
          />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input
            v-model="formData.password"
            type="password"
            placeholder="请输入密码"
            show-password
            maxlength="20"
          />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="formData.realName" placeholder="请输入姓名" maxlength="20" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="所属组织" prop="orgId">
          <el-tree-select
            v-model="formData.orgId"
            :data="orgTree"
            placeholder="请选择所属组织"
            check-strictly
            :props="{ label: 'name', value: 'id', children: 'children' }"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="角色" prop="roleIds">
          <el-select
            v-model="formData.roleIds"
            multiple
            placeholder="请选择角色"
            style="width: 100%;"
          >
            <el-option
              v-for="item in roleList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="formLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 重置密码对话框 -->
    <el-dialog
      v-model="passwordDialogVisible"
      title="重置密码"
      width="450px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="100px"
      >
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
            maxlength="20"
          />
        </el-form-item>
        <el-alert
          type="info"
          :closable="false"
          show-icon
          style="margin-bottom: 8px;"
        >
          <template #title>默认密码为 123456，建议用户登录后修改密码。</template>
        </el-alert>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleResetPassword">确认重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.user-container {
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

:deep(.el-switch.is-checked .el-switch__core) {
  background-color: var(--primary-color, #2d6a4f);
  border-color: var(--primary-color, #2d6a4f);
}
</style>
