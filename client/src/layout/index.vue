<script setup>
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 侧边栏折叠
const isCollapse = ref(false)

// 当前激活的菜单
const activeMenu = computed(() => route.path)

// 菜单配置
const menus = [
  { path: '/dashboard', title: '系统首页', icon: 'DataBoard' },
  {
    title: '农田管理', icon: 'Crop', children: [
      { path: '/farmland/plot', title: '地块管理' },
      { path: '/farmland/soil', title: '土壤信息' },
      { path: '/farmland/quality', title: '质量等级' }
    ]
  },
  {
    title: '肥料管理', icon: 'Stamp', children: [
      { path: '/fertilizer/product', title: '产品管理' },
      { path: '/fertilizer/nutrient', title: '养分分析' },
      { path: '/fertilizer/company', title: '企业画像' },
      { path: '/fertilizer/trend', title: '趋势分析' },
      { path: '/fertilizer/recommend', title: '施肥推荐' }
    ]
  },
  {
    title: '作物管理', icon: 'Orange', children: [
      { path: '/crop/variety', title: '品种管理' },
      { path: '/crop/plan', title: '种植计划' },
      { path: '/crop/growth', title: '生长监测' }
    ]
  },
  {
    title: '病虫害防治', icon: 'Warning', children: [
      { path: '/pest/knowledge', title: '知识库' },
      { path: '/pest/monitor', title: '监测记录' },
      { path: '/pest/pesticide', title: '农药台账' }
    ]
  },
  {
    title: '灌溉管理', icon: 'Dish', children: [
      { path: '/irrigation/source', title: '水源管理' },
      { path: '/irrigation/well', title: '机井管理' },
      { path: '/irrigation/record', title: '灌溉记录' }
    ]
  },
  {
    title: '气象监测', icon: 'Cloudy', children: [
      { path: '/weather/data', title: '气象数据' },
      { path: '/weather/warning', title: '灾害预警' }
    ]
  },
  {
    title: 'AI智能助手', icon: 'Cpu', children: [
      { path: '/ai/chat', title: '农技问答' },
      { path: '/ai/diagnosis', title: '病虫害诊断' },
      { path: '/ai/report', title: '智能报告' },
      { path: '/ai/knowledge', title: '知识库' }
    ]
  },
  { path: '/dashboard/screen', title: '数据大屏', icon: 'Monitor' },
  {
    title: '系统管理', icon: 'Setting', children: [
      { path: '/system/user', title: '用户管理' },
      { path: '/system/role', title: '角色管理' },
      { path: '/system/menu', title: '菜单管理' },
      { path: '/system/org', title: '组织管理' },
      { path: '/system/log', title: '操作日志' },
      { path: '/system/dict', title: '数据字典' }
    ]
  }
]

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
  })
}

// 切换折叠
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}
</script>

<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <div class="sidebar" :class="{ collapsed: isCollapse }">
      <div class="sidebar-header">
        <div class="logo-icon">
          <el-icon :size="28"><Crop /></el-icon>
        </div>
        <span v-show="!isCollapse" class="logo-text">商丘农田管理系统</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="#1b4332"
        text-color="#b8d4c8"
        active-text-color="#ffffff"
        router
        class="sidebar-menu"
      >
        <template v-for="menu in menus" :key="menu.path || menu.title">
          <!-- 没有子菜单 -->
          <el-menu-item v-if="!menu.children" :index="menu.path">
            <el-icon><component :is="menu.icon" /></el-icon>
            <template #title>{{ menu.title }}</template>
          </el-menu-item>
          <!-- 有子菜单 -->
          <el-sub-menu v-else :index="menu.title">
            <template #title>
              <el-icon><component :is="menu.icon" /></el-icon>
              <span>{{ menu.title }}</span>
            </template>
            <el-menu-item v-for="child in menu.children" :key="child.path" :index="child.path">
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </div>

    <!-- 主要内容区 -->
    <div class="main-container" :class="{ expanded: isCollapse }">
      <!-- 顶部导航 -->
      <div class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" :size="22" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tooltip content="数据大屏" placement="bottom">
            <el-icon class="header-icon" :size="20" @click="router.push('/dashboard/screen')"><Monitor /></el-icon>
          </el-tooltip>
          <el-tooltip content="消息通知" placement="bottom">
            <el-badge :value="3" class="header-badge">
              <el-icon class="header-icon" :size="20"><Bell /></el-icon>
            </el-badge>
          </el-tooltip>
          <el-dropdown trigger="click">
            <div class="user-info">
              <el-avatar :size="36" icon="UserFilled" style="background: linear-gradient(135deg, #40916c, #52b788);" />
              <span class="user-name">{{ userStore.realName || userStore.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>
                  <el-icon><User /></el-icon> 个人信息
                </el-dropdown-item>
                <el-dropdown-item>
                  <el-icon><Key /></el-icon> 修改密码
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 页面内容 -->
      <div class="content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<style scoped>
.layout-container {
  height: 100vh;
  display: flex;
  overflow: hidden;
}

/* 侧边栏 */
.sidebar {
  width: 240px;
  background: var(--sidebar-bg);
  transition: width 0.3s;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.1);
}

.sidebar.collapsed {
  width: 64px;
}

.sidebar-header {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar.collapsed .sidebar-header {
  justify-content: center;
  padding: 0;
}

.logo-icon {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #52b788, #40916c);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.logo-text {
  font-size: 16px;
  font-weight: 700;
  color: white;
  white-space: nowrap;
  overflow: hidden;
}

.sidebar-menu {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  border-right: none;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 100%;
}

/* 主内容区 */
.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  transition: margin-left 0.3s;
}

/* 顶部栏 */
.header {
  height: 60px;
  background: var(--header-bg);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  cursor: pointer;
  color: var(--text-secondary);
  transition: color 0.3s;
}

.collapse-btn:hover {
  color: var(--primary-color);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-icon {
  cursor: pointer;
  color: var(--text-secondary);
  transition: color 0.3s;
}

.header-icon:hover {
  color: var(--primary-color);
}

.header-badge {
  line-height: 1;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.3s;
}

.user-info:hover {
  background: var(--bg-color);
}

.user-name {
  font-size: 14px;
  color: var(--text-primary);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 内容区 */
.content {
  flex: 1;
  padding: 16px 20px;
  overflow-y: auto;
  background: var(--bg-color);
}
</style>
