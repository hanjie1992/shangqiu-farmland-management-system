<script setup>
/**
 * 智能施肥推荐页面
 * 功能：地块选择、作物类型、产量目标、土壤数据录入、智能推荐、历史记录
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  MagicStick, Download, DocumentCopy, Delete, Coin,
  Select, Checked, CircleCheckFilled
} from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 响应式数据 ====================
const pageLoading = ref(true)
const recommendLoading = ref(false)
const hasRecommendation = ref(false)

// 地块选项
const farmPlots = ref([])

// 作物类型选项
const cropOptions = [
  { label: '小麦', value: '小麦' },
  { label: '玉米', value: '玉米' },
  { label: '大豆', value: '大豆' },
  { label: '花生', value: '花生' },
  { label: '棉花', value: '棉花' }
]

// 推荐表单
const recommendFormRef = ref(null)
const recommendForm = reactive({
  farmlandId: '',
  cropType: '',
  targetYield: null,
  soilN: null,
  soilP: null,
  soilK: null,
  soilOrganic: null
})

const formRules = {
  farmlandId: [{ required: true, message: '请选择农田地块', trigger: 'change' }],
  cropType: [{ required: true, message: '请选择作物类型', trigger: 'change' }],
  targetYield: [{ required: true, message: '请输入目标产量', trigger: 'blur' }],
  soilN: [{ required: true, message: '请输入土壤氮含量', trigger: 'blur' }],
  soilP: [{ required: true, message: '请输入土壤磷含量', trigger: 'blur' }],
  soilK: [{ required: true, message: '请输入土壤钾含量', trigger: 'blur' }],
  soilOrganic: [{ required: true, message: '请输入土壤有机质含量', trigger: 'blur' }]
}

// 推荐结果
const recommendResult = ref(null)

// 历史记录
const historyData = ref([])
const historyTotal = ref(0)
const historyPagination = reactive({ page: 1, size: 10 })
const historyLoading = ref(false)

// ==================== 初始化加载 ====================
/** 加载地块列表 */
const loadFarmPlots = async () => {
  try {
    const res = await request.get('/farmland/plot/page', {
      params: { page: 1, size: 999 }
    })
    farmPlots.value = res.data.content || []
  } catch (error) {
    ElMessage.error('获取地块列表失败')
  }
}

/** 加载推荐历史 */
const loadHistory = async () => {
  historyLoading.value = true
  try {
    const res = await request.get('/fertilizer/recommend/history', {
      params: {
        page: historyPagination.page,
        size: historyPagination.size
      }
    })
    historyData.value = res.data.content || []
    historyTotal.value = res.data.totalElements || 0
  } catch (error) {
    ElMessage.error('获取推荐历史失败')
    historyData.value = []
    historyTotal.value = 0
  } finally {
    historyLoading.value = false
  }
}

// ==================== 地块选择触发的自动填充 ====================
const handleFarmlandChange = (farmlandId) => {
  const plot = farmPlots.value.find(p => p.id === farmlandId)
  if (plot) {
    // 如果表单中的土壤数据为空，则自动填充地块数据
    if (recommendForm.soilN === null || recommendForm.soilN === undefined) {
      recommendForm.soilN = plot.soilN ?? plot.nitrogen ?? null
    }
    if (recommendForm.soilP === null || recommendForm.soilP === undefined) {
      recommendForm.soilP = plot.soilP ?? plot.phosphorus ?? null
    }
    if (recommendForm.soilK === null || recommendForm.soilK === undefined) {
      recommendForm.soilK = plot.soilK ?? plot.potassium ?? null
    }
    if (recommendForm.soilOrganic === null || recommendForm.soilOrganic === undefined) {
      recommendForm.soilOrganic = plot.soilOrganic ?? plot.organicMatter ?? null
    }
  }
}

// ==================== 智能推荐 ====================
const handleRecommend = async () => {
  if (!recommendFormRef.value) return
  await recommendFormRef.value.validate(async (valid) => {
    if (!valid) return
    recommendLoading.value = true
    try {
      const res = await request.post('/fertilizer/recommend', {
        farmlandId: recommendForm.farmlandId,
        cropType: recommendForm.cropType,
        targetYield: recommendForm.targetYield,
        soilN: recommendForm.soilN,
        soilP: recommendForm.soilP,
        soilK: recommendForm.soilK,
        soilOrganic: recommendForm.soilOrganic
      })
      recommendResult.value = res.data
      hasRecommendation.value = true
      ElMessage.success('智能推荐完成')
      // 刷新历史
      historyPagination.page = 1
      loadHistory()
    } catch (error) {
      ElMessage.error('推荐失败，请重试')
    } finally {
      recommendLoading.value = false
    }
  })
}

// ==================== 保存方案 ====================
const handleSavePlan = async () => {
  try {
    ElMessage.success('方案已保存')
    loadHistory()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// ==================== 导出PDF ====================
const handleExportPDF = async () => {
  try {
    // 简单的打印导出方式
    ElMessage.success('PDF导出已开始，请稍候...')
    window.print()
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

// ==================== 历史记录操作 ====================
const handleViewHistoryDetail = async (row) => {
  try {
    const res = await request.get(`/fertilizer/recommend/${row.id}`)
    recommendResult.value = res.data
    hasRecommendation.value = true
    ElMessage.success('已加载历史推荐方案')
    // 滚动到结果区域
    document.querySelector('.result-section')?.scrollIntoView({ behavior: 'smooth' })
  } catch (error) {
    ElMessage.error('加载推荐详情失败')
  }
}

const handleDeleteHistory = (row) => {
  ElMessageBox.confirm(
    '确定要删除该推荐记录吗？',
    '删除确认',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await request.delete(`/fertilizer/recommend/${row.id}`)
      ElMessage.success('删除成功')
      loadHistory()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleHistoryPageChange = (page) => {
  historyPagination.page = page
  loadHistory()
}

const handleHistorySizeChange = (size) => {
  historyPagination.size = size
  historyPagination.page = 1
  loadHistory()
}

// ==================== 辅助函数 ====================
/** 获取选中地块名称 */
const selectedFarmlandName = () => {
  if (!recommendForm.farmlandId) return ''
  const plot = farmPlots.value.find(p => p.id === recommendForm.farmlandId)
  return plot ? (plot.plotName || plot.name || '') : ''
}

/** 格式化金额 */
const formatCost = (cost) => {
  if (cost === undefined || cost === null) return '-'
  return cost.toFixed(2) + ' 元/亩'
}

// ==================== 生命周期 ====================
onMounted(async () => {
  pageLoading.value = true
  await Promise.all([loadFarmPlots(), loadHistory()]).catch(() => {
    ElMessage.error('初始化数据加载失败')
  })
  pageLoading.value = false
})
</script>

<template>
  <div class="page-container" v-loading="pageLoading">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2 class="page-title">智能施肥推荐</h2>
    </div>

    <!-- 左右两栏布局 -->
    <el-row :gutter="16" class="main-row">
      <!-- 左侧：表单卡片 -->
      <el-col :span="10">
        <div class="search-card form-card">
          <h3 class="card-title">
            <el-icon :size="18"><Select /></el-icon>
            施肥参数配置
          </h3>

          <el-form
            ref="recommendFormRef"
            :model="recommendForm"
            :rules="formRules"
            label-width="120px"
            label-position="top"
            size="default"
          >
            <el-form-item label="选择农田地块" prop="farmlandId">
              <el-select
                v-model="recommendForm.farmlandId"
                placeholder="请选择地块"
                filterable
                style="width: 100%"
                @change="handleFarmlandChange"
              >
                <el-option
                  v-for="plot in farmPlots"
                  :key="plot.id"
                  :label="plot.plotName || plot.name || `地块${plot.id}`"
                  :value="plot.id"
                />
              </el-select>
              <div v-if="selectedFarmlandName()" class="field-hint">
                已选择：{{ selectedFarmlandName() }}
              </div>
            </el-form-item>

            <el-form-item label="作物类型" prop="cropType">
              <el-select
                v-model="recommendForm.cropType"
                placeholder="请选择作物类型"
                style="width: 100%"
              >
                <el-option
                  v-for="item in cropOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="目标产量 (kg/亩)" prop="targetYield">
              <el-input-number
                v-model="recommendForm.targetYield"
                :min="100"
                :max="2000"
                :step="50"
                placeholder="如：500"
                style="width: 100%"
                controls-position="right"
              />
            </el-form-item>

            <el-divider content-position="left" style="margin: 12px 0">
              <span style="font-size: 13px; color: var(--text-secondary);">土壤肥力数据</span>
            </el-divider>

            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="土壤氮 N (mg/kg)" prop="soilN">
                  <el-input-number
                    v-model="recommendForm.soilN"
                    :min="0"
                    :max="500"
                    :precision="1"
                    placeholder="含氮量"
                    style="width: 100%"
                    controls-position="right"
                    size="small"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="土壤磷 P (mg/kg)" prop="soilP">
                  <el-input-number
                    v-model="recommendForm.soilP"
                    :min="0"
                    :max="500"
                    :precision="1"
                    placeholder="含磷量"
                    style="width: 100%"
                    controls-position="right"
                    size="small"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="土壤钾 K (mg/kg)" prop="soilK">
                  <el-input-number
                    v-model="recommendForm.soilK"
                    :min="0"
                    :max="500"
                    :precision="1"
                    placeholder="含钾量"
                    style="width: 100%"
                    controls-position="right"
                    size="small"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="有机质 (g/kg)" prop="soilOrganic">
                  <el-input-number
                    v-model="recommendForm.soilOrganic"
                    :min="0"
                    :max="100"
                    :precision="1"
                    placeholder="有机质"
                    style="width: 100%"
                    controls-position="right"
                    size="small"
                  />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item style="margin-top: 8px">
              <el-button
                type="primary"
                :icon="MagicStick"
                :loading="recommendLoading"
                class="btn-gradient"
                style="width: 100%; height: 44px; font-size: 15px; font-weight: 600;"
                @click="handleRecommend"
              >
                {{ recommendLoading ? '正在智能分析...' : '智能推荐' }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>

      <!-- 右侧：推荐结果卡片 -->
      <el-col :span="14">
        <div class="search-card result-section" v-if="hasRecommendation && recommendResult">
          <!-- 推荐方案标题 -->
          <div class="result-header">
            <div class="result-title-row">
              <h3 class="card-title" style="margin: 0">
                <el-icon :size="18"><MagicStick /></el-icon>
                推荐方案
              </h3>
              <el-tag type="success" size="small" effect="dark">
                <el-icon :size="12"><CircleCheckFilled /></el-icon>
                AI 智能推荐
              </el-tag>
            </div>
          </div>

          <!-- 方案摘要 -->
          <div class="result-summary">
            <el-descriptions :column="3" size="small" border>
              <el-descriptions-item label="地块">
                {{ selectedFarmlandName() || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="作物">
                {{ recommendForm.cropType || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="目标产量">
                {{ recommendForm.targetYield }} kg/亩
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 基肥方案 -->
          <div class="fertilizer-section">
            <h4 class="section-title">
              <span class="section-dot green"></span>
              基肥方案
            </h4>
            <el-table
              :data="recommendResult.baseFertilizers || recommendResult.base || []"
              border
              size="small"
              style="width: 100%"
            >
              <el-table-column label="序号" type="index" width="50" align="center" />
              <el-table-column prop="fertilizerName" label="肥料名称" min-width="150" />
              <el-table-column label="用量 (kg/亩)" width="120" align="center">
                <template #default="{ row }">
                  <span class="dosage-value">{{ row.dosage || row.amount || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="养分含量" width="160" align="center">
                <template #default="{ row }">
                  <span v-if="row.nutrientContent || row.npkContent">{{ row.nutrientContent || row.npkContent }}</span>
                  <span v-else-if="row.n && row.p && row.k" class="npk-inline">
                    N{{ row.n }}-P{{ row.p }}-K{{ row.k }}
                  </span>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <template #empty>
                <span style="color: var(--text-light)">暂未推荐基肥</span>
              </template>
            </el-table>
          </div>

          <!-- 追肥方案 -->
          <div class="fertilizer-section" style="margin-top: 16px">
            <h4 class="section-title">
              <span class="section-dot orange"></span>
              追肥方案
            </h4>
            <el-table
              :data="recommendResult.topDressings || recommendResult.dressing || []"
              border
              size="small"
              style="width: 100%"
            >
              <el-table-column label="序号" type="index" width="50" align="center" />
              <el-table-column prop="fertilizerName" label="肥料名称" min-width="150" />
              <el-table-column label="用量 (kg/亩)" width="120" align="center">
                <template #default="{ row }">
                  <span class="dosage-value">{{ row.dosage || row.amount || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="施用时间" width="120" align="center">
                <template #default="{ row }">
                  <el-tag size="small" type="warning">{{ row.applyTime || row.timing || '-' }}</el-tag>
                </template>
              </el-table-column>
              <template #empty>
                <span style="color: var(--text-light)">暂未推荐追肥</span>
              </template>
            </el-table>
          </div>

          <!-- 总成本估算 -->
          <div class="cost-estimate" v-if="recommendResult.totalCost || recommendResult.cost">
            <div class="cost-label">
              <el-icon :size="18"><Coin /></el-icon>
              预估总成本
            </div>
            <div class="cost-value">
              {{ formatCost(recommendResult.totalCost || recommendResult.cost) }}
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="result-actions">
            <el-button type="primary" :icon="DocumentCopy" @click="handleSavePlan">
              保存方案
            </el-button>
            <el-button :icon="Download" @click="handleExportPDF">
              导出PDF
            </el-button>
          </div>
        </div>

        <!-- 空状态：未推荐 -->
        <div class="search-card empty-result" v-else>
          <el-empty description="请填写左侧参数后点击「智能推荐」获取施肥方案" :image-size="140">
            <template #image>
              <el-icon :size="80" color="#b7e4c7"><MagicStick /></el-icon>
            </template>
          </el-empty>
        </div>
      </el-col>
    </el-row>

    <!-- 底部：历史推荐记录 -->
    <div class="table-card" style="margin-top: 16px">
      <div class="chart-header">
        <h3 class="chart-title">历史推荐记录</h3>
      </div>
      <el-table
        v-loading="historyLoading"
        :data="historyData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="地块" width="140" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.farmlandName || row.plotName || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="作物" width="80" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ row.cropType || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="目标产量 (kg/亩)" width="130" align="center">
          <template #default="{ row }">
            {{ row.targetYield || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="推荐时间" width="170" align="center">
          <template #default="{ row }">
            {{ row.createTime || row.recommendTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="预估成本" width="120" align="center">
          <template #default="{ row }">
            <span class="cost-cell">{{ row.totalCost ? formatCost(row.totalCost) : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="handleViewHistoryDetail(row)">查看</el-button>
            <el-divider direction="vertical" />
            <el-button link type="danger" :icon="Delete" @click="handleDeleteHistory(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无推荐记录" :image-size="80" />
        </template>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="historyPagination.page"
        v-model:page-size="historyPagination.size"
        :page-sizes="[10, 20, 50]"
        :total="historyTotal"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="handleHistoryPageChange"
        @size-change="handleHistorySizeChange"
      />
    </div>
  </div>
</template>

<style scoped lang="scss">
// 主布局行
.main-row {
  align-items: stretch;
}

// 表单卡片
.form-card {
  min-height: 520px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

// 地块选择提示
.field-hint {
  margin-top: 6px;
  font-size: 12px;
  color: var(--primary-light);
}

// ======== 推荐结果区域 ========
.result-section {
  min-height: 520px;
}

.result-header {
  margin-bottom: 16px;
}

.result-title-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.result-summary {
  margin-bottom: 16px;
}

// 基肥/追肥分区标题
.fertilizer-section {
  .section-title {
    font-size: 14px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0 0 10px;
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .section-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    display: inline-block;

    &.green { background: var(--primary-color); }
    &.orange { background: var(--accent-color); }
  }

  .dosage-value {
    font-weight: 600;
    color: var(--primary-color);
  }

  .npk-inline {
    font-family: 'Courier New', monospace;
    font-size: 12px;
    color: var(--text-secondary);
  }
}

// 成本估算
.cost-estimate {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  background: linear-gradient(135deg, rgba(45, 106, 79, 0.06), rgba(82, 183, 136, 0.08));
  border-radius: 10px;
  margin-top: 16px;
  border: 1px solid rgba(45, 106, 79, 0.15);

  .cost-label {
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .cost-value {
    font-size: 22px;
    font-weight: 700;
    color: var(--primary-color);
  }
}

// 结果操作按钮
.result-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

// 空结果
.empty-result {
  min-height: 520px;
  display: flex;
  align-items: center;
  justify-content: center;
}

// 图表标题行（复用trend样式）
.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

// 成本单元格
.cost-cell {
  font-weight: 600;
  color: var(--primary-color);
}

// 表单内部间距优化
.search-card :deep(.el-form-item) {
  margin-bottom: 14px;
}

// 表格空状态文字颜色
:deep(.el-table__empty-text) {
  color: var(--text-light);
}
</style>
