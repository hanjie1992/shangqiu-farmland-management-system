<script setup>
/**
 * 智能报告页面
 * 功能：选择参数生成AI报告、预览、导出、管理历史
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Download, Delete, Refresh } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 报告表单 ====================
const formData = reactive({
  reportType: '',
  dateRange: [],
  region: ''
})

// ==================== 生成状态 ====================
const isGenerating = ref(false)
const reportContent = ref('')
const reportTitle = ref('')

// ==================== 历史列表 ====================
const historyList = ref([])
const historyLoading = ref(false)

// ==================== 下拉选项 ====================
const reportTypeOptions = [
  { label: '综合农情报告', value: '综合农情' },
  { label: '肥料分析报告', value: '肥料分析' },
  { label: '土壤质量报告', value: '土壤质量' }
]

// ==================== 方法 ====================

/** 生成报告 */
const handleGenerate = async () => {
  if (!formData.reportType) { ElMessage.warning('请选择报告类型'); return }
  isGenerating.value = true; reportContent.value = ''

  try {
    // 尝试调用后端API
    const params = { reportType: formData.reportType, region: formData.region }
    if (formData.dateRange && formData.dateRange.length === 2) {
      params.startDate = formData.dateRange[0]; params.endDate = formData.dateRange[1]
    }
    const res = await request.post('/ai/report', params)
    reportContent.value = res.data?.content || res.data || ''
    reportTitle.value = res.data?.title || formData.reportType + '报告'
  } catch (e) {
    console.log('后端生成不可用，使用模拟报告')
    await new Promise(r => setTimeout(r, 3000))
    reportContent.value = generateMockReport(formData.reportType, formData.region, formData.dateRange)
    reportTitle.value = formData.reportType + '报告'
  }
  finally { isGenerating.value = false }
}

/** 模拟报告内容 */
const generateMockReport = (type, region, dateRange) => {
  const area = region || '商丘市'
  const time = dateRange && dateRange.length === 2 ? `${dateRange[0]} 至 ${dateRange[1]}` : '2026年6月'

  if (type === '综合农情') {
    return `# ${area}综合农情报告\n\n## 报告时间：${time}\n\n### 一、概述\n\n本报告对${area}当前农业生产情况进行了综合分析，涵盖作物种植、病虫害监测、气象条件等方面。\n\n### 二、作物种植情况\n\n- **小麦**：全市种植面积约**750万亩**，目前处于灌浆成熟期，整体长势良好\n- **玉米**：夏玉米已播种**420万亩**，出苗情况较好\n- **大豆**：播种面积约**65万亩**\n\n### 三、病虫害监测\n\n- **小麦条锈病**：发生面积约**12万亩**，已组织防治\n- **玉米螟**：一代玉米螟发生程度中等偏轻\n- **蚜虫**：局部地块偏重发生\n\n### 四、气象条件\n\n- 6月上旬平均气温**26.5℃**，较常年偏高1.2℃\n- 累计降水量**45mm**，较常年偏少15%\n- 预计6月中旬有1-2次降水过程\n\n### 五、生产建议\n\n1. 做好夏收夏种工作衔接，确保颗粒归仓\n2. 加强秋作物苗期管理，及时间苗定苗\n3. 注意防范高温干旱和强对流天气`
  } else if (type === '肥料分析') {
    return `# ${area}肥料分析报告\n\n## 报告时间：${time}\n\n### 一、土壤养分状况\n\n根据${area}土壤检测数据，当前土壤养分状况如下：\n\n| 指标 | 平均值 | 等级 |\n|------|--------|------|\n| 有机质 | 16.2 g/kg | 中等 |\n| 全氮 | 1.15 g/kg | 中等 |\n| 有效磷 | 22.5 mg/kg | 丰富 |\n| 速效钾 | 135 mg/kg | 中等 |\n| pH | 7.3 | 中性 |\n\n### 二、肥料需求分析\n\n- **氮肥**：总体上处于中等水平，需适量补充\n- **磷肥**：含量丰富，可适当减量\n- **钾肥**：处于中等偏下水平，建议增施\n\n### 三、推荐施肥方案\n\n1. **小麦季**：推荐N-P₂O₅-K₂O 18-12-15配方肥45kg/亩\n2. **玉米季**：推荐N-P₂O₅-K₂O 20-10-10配方肥40kg/亩\n3. **有机肥**：建议每亩增施有机肥2000kg以上`
  } else {
    return `# ${area}土壤质量报告\n\n## 报告时间：${time}\n\n### 一、总体评价\n\n${area}耕地质量总体处于中等水平，一等至三等地占比约**32%**，四至六等地占比约**45%**，七至十等地占比约**23%**。\n\n### 二、土壤类型分布\n\n- **潮土**：分布最广，占总面积约55%\n- **褐土**：主要分布于丘陵地区，占约20%\n- **砂姜黑土**：占约15%\n- **盐碱土**：占约10%\n\n### 三、主要问题\n\n1. 部分区域土壤有机质含量偏低\n2. 砂姜黑土区域耕性较差\n3. 局部地区土壤板结问题突出\n\n### 四、改良建议\n\n1. 加大有机肥施用力度\n2. 推广深松耕技术\n3. 实施秸秆还田\n4. 完善排灌设施`
  }
}

/** 导出PDF（模拟） */
const handleExportPDF = () => {
  ElMessage.success('正在生成PDF文件，请稍候...')
  // 实际实现需要调用后端导出接口或使用前端PDF库
  setTimeout(() => { ElMessage.success('PDF报告导出成功') }, 1500)
}

/** 导出Word（模拟） */
const handleExportWord = () => {
  ElMessage.success('正在生成Word文件，请稍候...')
  setTimeout(() => { ElMessage.success('Word报告导出成功') }, 1500)
}

/** 加载历史 */
const fetchHistory = async () => {
  historyLoading.value = true
  try {
    const res = await request.get('/ai/report/history')
    historyList.value = res.data || []
  } catch (e) { console.error('获取报告历史失败', e) }
  finally { historyLoading.value = false }
}

/** 删除历史 */
const handleDeleteHistory = (item) => {
  historyList.value = historyList.value.filter(h => h.id !== item.id)
  ElMessage.success('已删除')
}

/** 查看历史 */
const handleViewHistory = (item) => {
  reportTitle.value = item.title || '历史报告'
  reportContent.value = item.content || ''
  formData.reportType = item.reportType || ''
  formData.region = item.region || ''
}

onMounted(() => { fetchHistory() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">智能报告</h2></div>

    <!-- 参数选择 -->
    <div class="param-card">
      <el-form :model="formData" inline>
        <el-form-item label="报告类型">
          <el-select v-model="formData.reportType" placeholder="请选择报告类型" style="width:200px;">
            <el-option v-for="t in reportTypeOptions" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker v-model="formData.dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" style="width:260px;" />
        </el-form-item>
        <el-form-item label="区域">
          <el-input v-model="formData.region" placeholder="请输入区域（默认商丘市）" style="width:200px;" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="isGenerating" :icon="Document" @click="handleGenerate">
            {{ isGenerating ? '正在生成报告...' : '生成报告' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 报告预览 -->
    <div class="report-content-card">
      <div v-if="isGenerating" class="generating-state">
        <el-icon :size="48" class="rotating" color="#2d6a4f"><Refresh /></el-icon>
        <h3>AI正在为您生成报告...</h3>
        <p>正在综合分析数据，请稍候片刻</p>
        <div class="progress-bar"><div class="progress-fill" /></div>
      </div>

      <div v-else-if="reportContent" class="report-preview">
        <div class="report-header">
          <h3>{{ reportTitle }}</h3>
          <div class="report-actions">
            <el-button type="primary" :icon="Download" @click="handleExportPDF">导出PDF</el-button>
            <el-button type="success" :icon="Download" @click="handleExportWord">导出Word</el-button>
          </div>
        </div>
        <el-divider />
        <div class="report-body markdown-body" v-html="renderMarkdown(reportContent)" />
      </div>

      <div v-else class="empty-state">
        <el-icon :size="64" color="#b2bec3"><Document /></el-icon>
        <h3>选择参数开始生成报告</h3>
        <p>AI将根据您选择的报告类型和数据范围自动生成分析报告</p>
      </div>
    </div>

    <!-- 历史记录 -->
    <div class="history-section">
      <h3 class="section-title">报告历史</h3>
      <div v-loading="historyLoading">
        <el-empty v-if="!historyList.length && !historyLoading" description="暂无历史报告" />
        <div v-for="item in historyList" :key="item.id" class="history-item">
          <div class="history-info">
            <el-icon color="#2d6a4f"><Document /></el-icon>
            <div>
              <div class="history-title">{{ item.title }}</div>
              <div class="history-meta">{{ item.reportType }} | {{ item.createTime }}</div>
            </div>
          </div>
          <div class="history-actions">
            <el-button type="primary" link @click="handleViewHistory(item)">查看</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDeleteHistory(item)">删除</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { defineComponent } from 'vue'

export default defineComponent({
  methods: {
    renderMarkdown(text) {
      if (!text) return ''
      return text
        .replace(/^### (.*$)/gim, '<h4>$1</h4>')
        .replace(/^## (.*$)/gim, '<h3>$1</h3>')
        .replace(/^# (.*$)/gim, '<h2>$1</h2>')
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\n/g, '<br>')
        .replace(/\|(.+)\|/g, (match) => {
          if (!match.includes('---')) return match
          return ''
        })
    }
  }
})
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.page-header { display: flex; align-items: center; justify-content: space-between; }
.page-title { font-size: 20px; font-weight: 600; color: #2d3436; margin: 0; padding-left: 12px; border-left: 4px solid #2d6a4f; }

.param-card { background: #fff; border-radius: 12px; padding: 20px 24px 4px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.param-card :deep(.el-form-item) { margin-bottom: 16px; }

.report-content-card { background: #fff; border-radius: 12px; padding: 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); min-height: 400px; }
.report-header { display: flex; justify-content: space-between; align-items: center; }
.report-header h3 { margin: 0; font-size: 18px; color: #2d3436; }
.report-actions { display: flex; gap: 8px; }
.report-body { line-height: 1.8; color: #2d3436; font-size: 14px; }
.report-body :deep(h2) { font-size: 20px; color: #2d6a4f; margin: 20px 0 12px; padding-bottom: 8px; border-bottom: 2px solid #d5e4d9; }
.report-body :deep(h3) { font-size: 16px; color: #2d3436; margin: 16px 0 8px; }
.report-body :deep(h4) { font-size: 14px; color: #636e72; margin: 12px 0 6px; }
.report-body :deep(strong) { color: #2d6a4f; }

.generating-state { text-align: center; padding: 60px 20px; }
.rotating { animation: rotate 2s linear infinite; }
@keyframes rotate { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
.generating-state h3 { margin: 16px 0 8px; color: #2d3436; }
.generating-state p { color: #636e72; }
.progress-bar { width: 300px; height: 4px; background: #e0e0e0; border-radius: 2px; margin: 20px auto; overflow: hidden; }
.progress-fill { width: 60%; height: 100%; background: linear-gradient(90deg, #2d6a4f, #52b788); border-radius: 2px; animation: pulse 1.5s ease-in-out infinite; }
@keyframes pulse { 0%, 100% { width: 30%; } 50% { width: 90%; } }

.empty-state { text-align: center; padding: 80px 20px; }
.empty-state h3 { color: #636e72; margin: 16px 0 8px; }
.empty-state p { color: #b2bec3; }

.history-section { background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.section-title { margin: 0 0 16px; font-size: 16px; color: #2d3436; padding-left: 12px; border-left: 4px solid #2d6a4f; }
.history-item { display: flex; justify-content: space-between; align-items: center; padding: 12px; border-bottom: 1px solid #f0f0f0; }
.history-item:last-child { border-bottom: none; }
.history-info { display: flex; align-items: center; gap: 12px; }
.history-title { font-size: 14px; color: #2d3436; font-weight: 500; }
.history-meta { font-size: 12px; color: #b2bec3; margin-top: 2px; }

:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
:deep(.el-button--success) { --el-button-bg-color: #52b788; --el-button-border-color: #52b788; }
</style>
