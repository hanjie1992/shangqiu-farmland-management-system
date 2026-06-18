<script setup>
/**
 * 企业画像页面
 * 功能：企业搜索、卡片/表格视图切换、企业画像详情、相似企业推荐
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search, Refresh, View, OfficeBuilding, LocationFilled, DataBoard,
  Goods, Phone, User, Tickets, Coin
} from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 响应式数据 ====================
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

// 搜索参数
const searchForm = reactive({
  keyword: '',
  province: ''
})

const pagination = reactive({
  page: 1,
  size: 12
})

// 视图切换：table / card
const viewMode = ref('card')

// 详情弹窗
const detailVisible = ref(false)
const detailLoading = ref(false)
const currentCompany = ref(null)
const companyProducts = ref([])
const similarCompanies = ref([])

// ==================== 数据加载 ====================
/** 查询企业列表 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/fertilizer/company/page', {
      params: {
        page: pagination.page,
        size: pagination.size,
        keyword: searchForm.keyword || undefined,
        province: searchForm.province || undefined
      }
    })
    tableData.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (error) {
    ElMessage.error('获取企业列表失败')
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

/** 获取企业详情 */
const fetchCompanyDetail = async (id) => {
  detailLoading.value = true
  try {
    const [companyRes, similarRes] = await Promise.all([
      request.get(`/fertilizer/company/${id}`),
      request.get(`/fertilizer/company/${id}/similar`)
    ])
    currentCompany.value = companyRes.data
    companyProducts.value = companyRes.data.products || []
    similarCompanies.value = similarRes.data || []
  } catch (error) {
    ElMessage.error('获取企业详情失败')
  } finally {
    detailLoading.value = false
  }
}

// ==================== 搜索与分页 ====================
const handleSearch = () => {
  pagination.page = 1
  fetchData()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.province = ''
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

// ==================== 详情弹窗 ====================
const handleViewDetail = (row) => {
  currentCompany.value = { ...row }
  companyProducts.value = []
  similarCompanies.value = []
  fetchCompanyDetail(row.id)
  detailVisible.value = true
}

// ==================== 辅助函数 ====================
/** 获取主营类别列表 */
const getMainCategories = (row) => {
  if (!row.mainCategories) return '-'
  if (Array.isArray(row.mainCategories)) return row.mainCategories.join('、')
  return row.mainCategories
}

/** NPK 小条形图宽度 */
const miniBarWidth = (value, max = 30) => {
  return Math.min((value / max) * 100, 100) + '%'
}

/** 相似度百分比 */
const similarityPercent = (value) => {
  if (value === undefined || value === null) return '0%'
  if (typeof value === 'number' && value <= 1) return (value * 100).toFixed(0) + '%'
  return value + '%'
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
      <h2 class="page-title">企业画像</h2>
    </div>

    <!-- 搜索区域 -->
    <div class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="关键字">
          <el-input
            v-model="searchForm.keyword"
            placeholder="企业名称"
            clearable
            :prefix-icon="Search"
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="省份">
          <el-input
            v-model="searchForm.province"
            placeholder="省份"
            clearable
            :prefix-icon="LocationFilled"
            style="width: 160px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
        <!-- 视图切换 -->
        <el-form-item style="float: right">
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button value="card">
              <el-icon><Grid /></el-icon> 卡片
            </el-radio-button>
            <el-radio-button value="table">
              <el-icon><List /></el-icon> 表格
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </div>

    <!-- 内容区域 -->
    <div class="table-card">
      <!-- 卡片视图 -->
      <div v-if="viewMode === 'card'" v-loading="loading" class="card-grid">
        <el-row :gutter="16">
          <el-col
            v-for="item in tableData"
            :key="item.id"
            :xs="24"
            :sm="12"
            :md="8"
            :lg="6"
            style="margin-bottom: 16px"
          >
            <div class="company-card card-hover" @click="handleViewDetail(item)">
              <!-- 卡片头部 -->
              <div class="card-top">
                <div class="card-avatar">
                  <el-icon :size="28"><OfficeBuilding /></el-icon>
                </div>
                <div class="card-info">
                  <div class="card-name">{{ item.companyName }}</div>
                  <div class="card-province">
                    <el-icon :size="14"><LocationFilled /></el-icon>
                    {{ item.province || '未知' }}
                  </div>
                </div>
                <div class="card-badge">
                  <el-tag type="success" effect="plain" size="small">
                    {{ item.productCount || 0 }} 个产品
                  </el-tag>
                </div>
              </div>
              <!-- 主营类别 -->
              <div class="card-categories">
                <span class="label">主营: </span>
                <span>{{ getMainCategories(item) }}</span>
              </div>
              <!-- NPK 均值条形图 -->
              <div class="card-npk-bars">
                <div class="npk-item">
                  <span class="npk-label">N</span>
                  <div class="npk-bar-bg">
                    <div class="npk-bar-fill n-fill" :style="{ width: miniBarWidth(item.avgNitrogen) }" />
                  </div>
                  <span class="npk-num">{{ item.avgNitrogen?.toFixed(1) || '-' }}%</span>
                </div>
                <div class="npk-item">
                  <span class="npk-label">P</span>
                  <div class="npk-bar-bg">
                    <div class="npk-bar-fill p-fill" :style="{ width: miniBarWidth(item.avgP2o5) }" />
                  </div>
                  <span class="npk-num">{{ item.avgP2o5?.toFixed(1) || '-' }}%</span>
                </div>
                <div class="npk-item">
                  <span class="npk-label">K</span>
                  <div class="npk-bar-bg">
                    <div class="npk-bar-fill k-fill" :style="{ width: miniBarWidth(item.avgK2o) }" />
                  </div>
                  <span class="npk-num">{{ item.avgK2o?.toFixed(1) || '-' }}%</span>
                </div>
              </div>
              <!-- 查看详情 -->
              <div class="card-footer-action">
                <el-button link type="primary" :icon="View">查看详情</el-button>
              </div>
            </div>
          </el-col>
        </el-row>
        <el-empty v-if="!loading && tableData.length === 0" description="暂无企业数据" :image-size="120" />
      </div>

      <!-- 表格视图 -->
      <div v-else v-loading="loading">
        <el-table :data="tableData" border stripe style="width: 100%">
          <el-table-column label="序号" type="index" width="60" align="center" />
          <el-table-column prop="companyName" label="企业名称" min-width="180" show-overflow-tooltip />
          <el-table-column label="省份" width="100" align="center">
            <template #default="{ row }">
              <el-tag type="info" effect="plain" size="small">{{ row.province || '-' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="产品数量" width="100" align="center">
            <template #default="{ row }">
              <span class="count-badge">{{ row.productCount || 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="主营类别" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">
              {{ getMainCategories(row) }}
            </template>
          </el-table-column>
          <el-table-column label="平均N%" width="110" align="center">
            <template #default="{ row }">
              <div class="mini-npk">
                <div class="mini-npk-bar">
                  <div class="mini-npk-fill n-fill" :style="{ width: miniBarWidth(row.avgNitrogen) }" />
                </div>
                <span>{{ row.avgNitrogen?.toFixed(1) || '-' }}%</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="平均P%" width="110" align="center">
            <template #default="{ row }">
              <div class="mini-npk">
                <div class="mini-npk-bar">
                  <div class="mini-npk-fill p-fill" :style="{ width: miniBarWidth(row.avgP2o5) }" />
                </div>
                <span>{{ row.avgP2o5?.toFixed(1) || '-' }}%</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="平均K%" width="110" align="center">
            <template #default="{ row }">
              <div class="mini-npk">
                <div class="mini-npk-bar">
                  <div class="mini-npk-fill k-fill" :style="{ width: miniBarWidth(row.avgK2o) }" />
                </div>
                <span>{{ row.avgK2o?.toFixed(1) || '-' }}%</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right" align="center">
            <template #default="{ row }">
              <el-button link type="primary" :icon="View" @click="handleViewDetail(row)">详情</el-button>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无企业数据" :image-size="100" />
          </template>
        </el-table>
      </div>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[12, 24, 48, 96]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>

    <!-- 企业详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="企业画像详情"
      width="900px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div v-loading="detailLoading" class="company-detail">
        <template v-if="currentCompany">
          <!-- 企业基本信息 -->
          <el-descriptions :column="2" border title="企业信息" class="detail-section">
            <el-descriptions-item label="企业名称" :span="2">
              <strong>{{ currentCompany.companyName }}</strong>
            </el-descriptions-item>
            <el-descriptions-item label="省份">
              <el-tag type="success" effect="plain">{{ currentCompany.province || '-' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="产品数量">
              <span class="count-num">{{ currentCompany.productCount || 0 }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="统一社会信用代码">
              {{ currentCompany.creditCode || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="联系人">
              {{ currentCompany.contactPerson || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">
              {{ currentCompany.contactPhone || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="详细地址" :span="2">
              {{ currentCompany.address || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="主营类别" :span="2">
              {{ getMainCategories(currentCompany) }}
            </el-descriptions-item>
            <el-descriptions-item label="法人代表">
              {{ currentCompany.legalPerson || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="成立日期">
              {{ currentCompany.establishDate || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="注册资金" :span="2">
              {{ currentCompany.registeredCapital ? currentCompany.registeredCapital + ' 万元' : '-' }}
            </el-descriptions-item>
          </el-descriptions>

          <!-- 企业产品列表 -->
          <div class="detail-section" style="margin-top: 20px">
            <h4 class="section-title">旗下产品 ({{ companyProducts.length }})</h4>
            <el-table :data="companyProducts" border size="small" style="width: 100%">
              <el-table-column label="序号" type="index" width="50" align="center" />
              <el-table-column prop="productName" label="产品名称" min-width="150" show-overflow-tooltip />
              <el-table-column prop="productForm" label="形态" width="80" align="center">
                <template #default="{ row }">
                  <el-tag size="small">{{ row.productForm || '-' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="N-P-K (%)" width="150" align="center">
                <template #default="{ row }">
                  <span class="npk-text">
                    {{ row.totalNitrogen || '-' }} - {{ row.p2o5 || '-' }} - {{ row.k2o || '-' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="registrationNo" label="登记证号" width="150" show-overflow-tooltip />
              <template #empty>
                <el-empty description="暂无产品" :image-size="60" />
              </template>
            </el-table>
          </div>

          <!-- 相似企业 -->
          <div class="detail-section" style="margin-top: 20px">
            <h4 class="section-title">相似企业 (Jaccard相似度)</h4>
            <div v-if="similarCompanies.length > 0" class="similar-list">
              <div
                v-for="item in similarCompanies"
                :key="item.id"
                class="similar-item"
              >
                <div class="similar-left">
                  <div class="similar-name">{{ item.companyName }}</div>
                  <div class="similar-province">
                    <el-icon :size="12"><LocationFilled /></el-icon>
                    {{ item.province || '-' }}
                  </div>
                  <div class="similar-categories" v-if="item.mainCategories">
                    {{ Array.isArray(item.mainCategories) ? item.mainCategories.join('、') : item.mainCategories }}
                  </div>
                </div>
                <div class="similar-right">
                  <el-progress
                    type="circle"
                    :percentage="parseInt(similarityPercent(item.similarity || item.jaccardSimilarity))"
                    :width="60"
                    :stroke-width="6"
                    :color="'#52b788'"
                  >
                    <span style="font-size:12px;color:#2d6a4f">{{ similarityPercent(item.similarity || item.jaccardSimilarity) }}</span>
                  </el-progress>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无相似企业数据" :image-size="60" />
          </div>
        </template>
        <el-empty v-else description="暂无企业信息" :image-size="100" />
      </div>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
// ======== 卡片网格视图 ========
.card-grid {
  min-height: 200px;
}

.company-card {
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 18px;
  cursor: pointer;

  .card-top {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    margin-bottom: 14px;
  }

  .card-avatar {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    background: linear-gradient(135deg, #2d6a4f, #52b788);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .card-info {
    flex: 1;
    min-width: 0;
  }

  .card-name {
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .card-province {
    font-size: 12px;
    color: var(--text-secondary);
    display: flex;
    align-items: center;
    gap: 4px;
    margin-top: 4px;
  }

  .card-badge {
    flex-shrink: 0;
  }

  .card-categories {
    font-size: 12px;
    color: var(--text-secondary);
    margin-bottom: 12px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;

    .label {
      color: var(--text-primary);
      font-weight: 500;
    }
  }

  // NPK 小条形图
  .card-npk-bars {
    display: flex;
    flex-direction: column;
    gap: 8px;
    margin-bottom: 12px;

    .npk-item {
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .npk-label {
      width: 14px;
      font-size: 11px;
      font-weight: 700;
      color: var(--text-secondary);
      text-align: center;
    }

    .npk-bar-bg {
      flex: 1;
      height: 6px;
      background: #f0f4f0;
      border-radius: 3px;
      overflow: hidden;
    }

    .npk-bar-fill {
      height: 100%;
      border-radius: 3px;

      &.n-fill { background: linear-gradient(90deg, #40916c, #52b788); }
      &.p-fill { background: linear-gradient(90deg, #e9c46a, #f4a261); }
      &.k-fill { background: linear-gradient(90deg, #457b9d, #6baed6); }
    }

    .npk-num {
      width: 40px;
      font-size: 11px;
      color: var(--text-secondary);
      text-align: right;
    }
  }

  .card-footer-action {
    text-align: center;
    padding-top: 8px;
    border-top: 1px solid var(--border-color);
  }
}

// ======== 表格视图中的 NPK 条形图 ========
.mini-npk {
  display: flex;
  align-items: center;
  gap: 6px;
  justify-content: center;

  .mini-npk-bar {
    width: 50px;
    height: 5px;
    background: #f0f0f0;
    border-radius: 3px;
    overflow: hidden;
  }

  .mini-npk-fill {
    height: 100%;
    border-radius: 3px;

    &.n-fill { background: #40916c; }
    &.p-fill { background: #e9c46a; }
    &.k-fill { background: #457b9d; }
  }

  span {
    font-size: 12px;
    color: var(--text-secondary);
  }
}

// 产品数量徽章
.count-badge {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 12px;
  background: rgba(45, 106, 79, 0.1);
  color: #2d6a4f;
  font-weight: 600;
  font-size: 13px;
}

// ======== 企业详情弹窗 ========
.company-detail {
  .detail-section {
    margin-bottom: 8px;
  }

  .section-title {
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0 0 10px;
    padding-left: 12px;
    border-left: 3px solid var(--primary-color);
  }

  .count-num {
    font-size: 18px;
    font-weight: 700;
    color: var(--primary-color);
  }

  .npk-text {
    font-family: 'Courier New', monospace;
    font-weight: 600;
    color: var(--primary-color);
    font-size: 13px;
  }
}

// 相似企业列表
.similar-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.similar-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: #f8faf8;
  border-radius: 10px;
  border: 1px solid var(--border-color);
  transition: all 0.3s;

  &:hover {
    background: #f0f7f2;
    border-color: #52b788;
  }
}

.similar-left {
  flex: 1;

  .similar-name {
    font-weight: 600;
    color: var(--text-primary);
    font-size: 14px;
  }

  .similar-province {
    font-size: 12px;
    color: var(--text-secondary);
    display: flex;
    align-items: center;
    gap: 4px;
    margin-top: 4px;
  }

  .similar-categories {
    font-size: 12px;
    color: var(--text-light);
    margin-top: 2px;
  }
}

.similar-right {
  flex-shrink: 0;
  margin-left: 16px;
}
</style>
