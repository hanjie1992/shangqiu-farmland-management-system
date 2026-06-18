import { createRouter, createWebHistory } from 'vue-router'

/**
 * 路由配置 - 商丘市农业农村局智能农田管理系统
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      // 系统首页
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/dashboard/index.vue'), meta: { title: '系统首页', icon: 'DataBoard' } },
      // 农田管理
      { path: 'farmland/plot', name: 'FarmlandPlot', component: () => import('@/views/farmland/plot/index.vue'), meta: { title: '地块管理', icon: 'Grid' } },
      { path: 'farmland/soil', name: 'SoilSample', component: () => import('@/views/farmland/soil/index.vue'), meta: { title: '土壤信息', icon: 'TrendCharts' } },
      { path: 'farmland/quality', name: 'FarmlandQuality', component: () => import('@/views/farmland/quality/index.vue'), meta: { title: '质量等级', icon: 'Medal' } },
      // 肥料管理
      { path: 'fertilizer/product', name: 'FertilizerProduct', component: () => import('@/views/fertilizer/product/index.vue'), meta: { title: '产品管理', icon: 'Box' } },
      { path: 'fertilizer/nutrient', name: 'FertilizerNutrient', component: () => import('@/views/fertilizer/nutrient/index.vue'), meta: { title: '养分分析', icon: 'PieChart' } },
      { path: 'fertilizer/company', name: 'FertilizerCompany', component: () => import('@/views/fertilizer/company/index.vue'), meta: { title: '企业画像', icon: 'OfficeBuilding' } },
      { path: 'fertilizer/trend', name: 'FertilizerTrend', component: () => import('@/views/fertilizer/trend/index.vue'), meta: { title: '趋势分析', icon: 'DataLine' } },
      { path: 'fertilizer/recommend', name: 'FertilizerRecommend', component: () => import('@/views/fertilizer/recommend/index.vue'), meta: { title: '施肥推荐', icon: 'MagicStick' } },
      // 作物管理
      { path: 'crop/variety', name: 'CropVariety', component: () => import('@/views/crop/variety/index.vue'), meta: { title: '品种管理', icon: 'Collection' } },
      { path: 'crop/plan', name: 'PlantingPlan', component: () => import('@/views/crop/plan/index.vue'), meta: { title: '种植计划', icon: 'Calendar' } },
      { path: 'crop/growth', name: 'CropGrowth', component: () => import('@/views/crop/growth/index.vue'), meta: { title: '生长监测', icon: 'TrendCharts' } },
      // 病虫害防治
      { path: 'pest/knowledge', name: 'PestKnowledge', component: () => import('@/views/pest/knowledge/index.vue'), meta: { title: '知识库', icon: 'Reading' } },
      { path: 'pest/monitor', name: 'PestMonitor', component: () => import('@/views/pest/monitor/index.vue'), meta: { title: '监测记录', icon: 'WarningFilled' } },
      { path: 'pest/pesticide', name: 'PesticideUsage', component: () => import('@/views/pest/pesticide/index.vue'), meta: { title: '农药台账', icon: 'Notebook' } },
      // 灌溉管理
      { path: 'irrigation/source', name: 'WaterSource', component: () => import('@/views/irrigation/source/index.vue'), meta: { title: '水源管理', icon: 'Watermelon' } },
      { path: 'irrigation/well', name: 'IrrigationWell', component: () => import('@/views/irrigation/well/index.vue'), meta: { title: '机井管理', icon: 'Aim' } },
      { path: 'irrigation/record', name: 'IrrigationRecord', component: () => import('@/views/irrigation/record/index.vue'), meta: { title: '灌溉记录', icon: 'List' } },
      // 气象监测
      { path: 'weather/data', name: 'WeatherData', component: () => import('@/views/weather/data/index.vue'), meta: { title: '气象数据', icon: 'Sunny' } },
      { path: 'weather/warning', name: 'DisasterWarning', component: () => import('@/views/weather/warning/index.vue'), meta: { title: '灾害预警', icon: 'Bell' } },
      // AI智能助手
      { path: 'ai/chat', name: 'AiChat', component: () => import('@/views/ai/chat/index.vue'), meta: { title: '农技问答', icon: 'ChatDotRound' } },
      { path: 'ai/diagnosis', name: 'AiDiagnosis', component: () => import('@/views/ai/diagnosis/index.vue'), meta: { title: '病虫害诊断', icon: 'Camera' } },
      { path: 'ai/report', name: 'AiReport', component: () => import('@/views/ai/report/index.vue'), meta: { title: '智能报告', icon: 'Document' } },
      { path: 'ai/knowledge', name: 'AiKnowledge', component: () => import('@/views/ai/knowledge/index.vue'), meta: { title: '知识库', icon: 'CollectionTag' } },
      // 系统管理
      { path: 'system/user', name: 'SystemUser', component: () => import('@/views/system/user/index.vue'), meta: { title: '用户管理', icon: 'User' } },
      { path: 'system/role', name: 'SystemRole', component: () => import('@/views/system/role/index.vue'), meta: { title: '角色管理', icon: 'UserFilled' } },
      { path: 'system/menu', name: 'SystemMenu', component: () => import('@/views/system/menu/index.vue'), meta: { title: '菜单管理', icon: 'Menu' } },
      { path: 'system/org', name: 'SystemOrg', component: () => import('@/views/system/org/index.vue'), meta: { title: '组织管理', icon: 'OfficeBuilding' } },
      { path: 'system/log', name: 'SystemLog', component: () => import('@/views/system/log/index.vue'), meta: { title: '操作日志', icon: 'Tickets' } },
      { path: 'system/dict', name: 'SystemDict', component: () => import('@/views/system/dict/index.vue'), meta: { title: '数据字典', icon: 'Notebook' } },
      // 数据大屏
      { path: 'dashboard/screen', name: 'DataScreen', component: () => import('@/views/dashboard/screen/index.vue'), meta: { title: '数据大屏', icon: 'Monitor' } }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在', noAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 商丘市农业农村局智能农田管理系统` : '商丘市农业农村局智能农田管理系统'

  const token = localStorage.getItem('token')
  if (to.meta.noAuth) {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router
