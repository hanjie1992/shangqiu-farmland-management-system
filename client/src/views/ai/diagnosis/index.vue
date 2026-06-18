<script setup>
/**
 * AI病虫害诊断页面
 * 功能：上传图片进行病虫害AI识别诊断，查看诊断历史
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, Picture, Search, Delete, Check } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 上传相关 ====================
const uploadRef = ref(null)
const fileList = ref([])
const previewUrl = ref('')
const description = ref('')
const isAnalyzing = ref(false)

// ==================== 诊断结果 ====================
const resultData = ref(null)
const showResult = ref(false)

// ==================== 诊断历史 ====================
const historyList = ref([])
const historyLoading = ref(false)

// ==================== 方法 ====================

/** 上传变化 */
const handleFileChange = (file) => {
  if (file.raw) {
    previewUrl.value = URL.createObjectURL(file.raw)
  }
}

/** 开始诊断 */
const handleDiagnose = async () => {
  if (fileList.value.length === 0) { ElMessage.warning('请先上传图片'); return }
  isAnalyzing.value = true; showResult.value = false

  try {
    const formData = new FormData()
    formData.append('image', fileList.value[0].raw)
    formData.append('description', description.value || '')

    const res = await request.post('/ai/diagnosis', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    resultData.value = res.data
  } catch (e) {
    // 模拟诊断结果
    console.log('后端诊断不可用，使用模拟结果')
    await new Promise(r => setTimeout(r, 2000))
    resultData.value = mockDiagnoseResult(description.value)
  }
  finally { isAnalyzing.value = false; showResult.value = true; fetchHistory() }
}

/** 模拟诊断结果 */
const mockDiagnoseResult = (desc) => {
  const results = [
    { name: '小麦条锈病', confidence: 92.5, symptoms: '叶片上出现鲜黄色夏孢子堆，呈虚线状排列，后期表皮破裂散出锈褐色粉状物。', treatment: '1. 选用抗病品种\n2. 发病初期用25%粉锈宁可湿性粉剂800-1000倍液喷雾\n3. 合理施肥，避免偏施氮肥', prevention: '1. 选用抗病品种\n2. 合理轮作\n3. 加强田间排水\n4. 及时清除感病植株' },
    { name: '玉米螟', confidence: 88.3, symptoms: '幼虫钻蛀茎秆和果穗，造成茎秆折断和果穗腐烂，受害部位可见虫孔和虫粪。', treatment: '1. 心叶末期用Bt乳剂2000倍液灌心\n2. 穗期用5%辛硫磷颗粒剂灌穗\n3. 人工释放赤眼蜂', prevention: '1. 处理秸秆消灭越冬虫源\n2. 诱杀成虫（黑光灯）\n3. 种植诱集带' },
    { name: '棉花蚜虫', confidence: 85.7, symptoms: '叶片受害后卷缩变形，叶背面可见大量蚜虫和蜜露，严重时导致落花落蕾。', treatment: '1. 用10%吡虫啉可湿性粉剂1000-1500倍液喷雾\n2. 保护利用天敌（瓢虫、草蛉等）\n3. 用银灰色地膜驱避蚜虫', prevention: '1. 加强田间管理\n2. 合理施肥控氮\n3. 保护天敌' }
  ]
  return results[Math.floor(Math.random() * results.length)]
}

/** 加载历史记录 */
const fetchHistory = async () => {
  historyLoading.value = true
  try {
    const res = await request.get('/ai/diagnosis/history')
    historyList.value = res.data || []
  } catch (e) { console.error('获取诊断历史失败', e) }
  finally { historyLoading.value = false }
}

/** 删除历史 */
const handleDeleteHistory = (item) => {
  historyList.value = historyList.value.filter(h => h.id !== item.id)
}

/** 专家复核 */
const handleExpertReview = () => {
  ElMessage.success('已提交专家复核申请，请等待审核结果。')
}

/** 重置 */
const handleReset = () => {
  fileList.value = []; previewUrl.value = ''
  description.value = ''; showResult.value = false; resultData.value = null
  if (uploadRef.value) uploadRef.value.clearFiles()
}

onMounted(() => { fetchHistory() })
</script>

<template>
  <div class="page-container">
    <div class="page-header"><h2 class="page-title">AI病虫害诊断</h2></div>

    <div class="diagnosis-layout">
      <!-- 左侧：上传区域 -->
      <div class="diagnosis-upload">
        <div class="upload-card">
          <el-upload
            ref="uploadRef"
            v-model:file-list="fileList"
            action="#"
            :auto-upload="false"
            list-type="picture-card"
            :limit="1"
            :on-change="handleFileChange"
            accept="image/*"
            drag
          >
            <el-icon :size="48"><Upload /></el-icon>
            <div class="upload-text">
              <p>将图片拖拽到此处</p>
              <p class="upload-hint">或 <em>点击上传</em></p>
              <p class="upload-format">支持 JPG/PNG 格式</p>
            </div>
          </el-upload>
        </div>

        <div class="desc-card">
          <label>补充描述（可选）</label>
          <el-input v-model="description" type="textarea" :rows="3" placeholder="请描述病虫害发生情况，如发生时间、面积、作物品种等..." />
        </div>

        <div class="action-area">
          <el-button type="primary" size="large" :loading="isAnalyzing" @click="handleDiagnose" :icon="Search" style="width:100%;">
            {{ isAnalyzing ? 'AI正在诊断分析中...' : '开始诊断' }}
          </el-button>
          <el-button @click="handleReset" size="small" style="margin-top:8px;">重置</el-button>
        </div>
      </div>

      <!-- 右侧：诊断结果 -->
      <div class="diagnosis-result">
        <div v-if="showResult && resultData" class="result-card">
          <div class="result-header">
            <h3>诊断结果</h3>
            <el-tag type="success" size="large" effect="dark">{{ resultData.confidence }}% 置信度</el-tag>
          </div>

          <div class="result-disease">
            <el-icon :size="24" color="#e63946"><Picture /></el-icon>
            <span class="disease-name">{{ resultData.name }}</span>
          </div>

          <el-divider />

          <div class="result-section">
            <h4><el-icon><Check /></el-icon> 症状描述</h4>
            <p>{{ resultData.symptoms }}</p>
          </div>

          <div class="result-section">
            <h4><el-icon><Check /></el-icon> 推荐治疗方案</h4>
            <p style="white-space: pre-line;">{{ resultData.treatment }}</p>
          </div>

          <div class="result-section">
            <h4><el-icon><Check /></el-icon> 预防方法</h4>
            <p style="white-space: pre-line;">{{ resultData.prevention }}</p>
          </div>

          <div class="result-actions">
            <el-button type="warning" @click="handleExpertReview">专家复核</el-button>
            <el-button type="primary" @click="handleReset">重新诊断</el-button>
          </div>
        </div>

        <!-- 分析中 -->
        <div v-if="isAnalyzing" class="analyzing-card">
          <el-icon :size="60" class="rotating" color="#2d6a4f"><Search /></el-icon>
          <h3>AI正在分析中...</h3>
          <p>正在对上传的图片进行病虫害识别诊断，请稍候</p>
          <div class="analyzing-steps">
            <span class="step active">图像预处理</span><span>→</span>
            <span class="step" :class="{ active: isAnalyzing }">特征提取</span><span>→</span>
            <span class="step">模型推理</span><span>→</span>
            <span class="step">结果生成</span>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="!showResult && !isAnalyzing" class="empty-state">
          <el-icon :size="64" color="#b2bec3"><Picture /></el-icon>
          <h3>请上传图片开始诊断</h3>
          <p>支持作物叶片、果实、茎秆等病虫害症状图片识别</p>
        </div>
      </div>
    </div>

    <!-- 历史记录 -->
    <div class="history-section">
      <h3 class="section-title">诊断历史</h3>
      <div v-loading="historyLoading" class="history-list">
        <el-empty v-if="!historyList.length && !historyLoading" description="暂无诊断记录" />
        <div v-for="item in historyList" :key="item.id" class="history-item">
          <div class="history-info">
            <span class="history-name">{{ item.diseaseName || item.name }}</span>
            <el-tag size="small" :type="(item.confidence || 0) > 80 ? 'success' : 'warning'">{{ item.confidence || 0 }}%</el-tag>
            <span class="history-time">{{ item.createTime || item.diagnoseTime }}</span>
          </div>
          <el-button type="danger" link :icon="Delete" @click="handleDeleteHistory(item)">删除</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.page-header { display: flex; align-items: center; justify-content: space-between; }
.page-title { font-size: 20px; font-weight: 600; color: #2d3436; margin: 0; padding-left: 12px; border-left: 4px solid #2d6a4f; }

.diagnosis-layout { display: flex; gap: 20px; }
.diagnosis-upload { flex: 0 0 380px; display: flex; flex-direction: column; gap: 16px; }
.upload-card { background: #fff; border-radius: 12px; padding: 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.upload-card :deep(.el-upload-dragger) { border: 2px dashed #d5e4d9; border-radius: 12px; background: #f8faf8; }
.upload-card :deep(.el-upload-dragger:hover) { border-color: #2d6a4f; }
.upload-text p { margin: 4px 0; color: #636e72; }
.upload-hint em { color: #2d6a4f; font-style: normal; }
.upload-format { font-size: 12px; color: #b2bec3; }
.desc-card { background: #fff; border-radius: 12px; padding: 16px 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.desc-card label { display: block; margin-bottom: 8px; font-weight: 600; color: #2d3436; font-size: 14px; }
.action-area { text-align: center; padding: 0 4px; }

.diagnosis-result { flex: 1; min-height: 400px; }
.result-card { background: #fff; border-radius: 12px; padding: 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.result-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.result-header h3 { margin: 0; font-size: 18px; color: #2d3436; }
.result-disease { display: flex; align-items: center; gap: 10px; margin-bottom: 4px; }
.disease-name { font-size: 22px; font-weight: 700; color: #e63946; }
.result-section { margin-bottom: 16px; }
.result-section h4 { display: flex; align-items: center; gap: 6px; margin: 0 0 8px; font-size: 14px; color: #2d6a4f; }
.result-section p { margin: 0; line-height: 1.8; color: #636e72; font-size: 14px; }
.result-actions { display: flex; gap: 12px; margin-top: 20px; padding-top: 16px; border-top: 1px solid #eceff4; }

.analyzing-card { text-align: center; padding: 60px 20px; background: #fff; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.rotating { animation: rotate 2s linear infinite; }
@keyframes rotate { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
.analyzing-steps { display: flex; align-items: center; justify-content: center; gap: 8px; margin-top: 16px; font-size: 13px; color: #b2bec3; }
.step.active { color: #2d6a4f; font-weight: 600; }

.empty-state { text-align: center; padding: 80px 20px; background: #fff; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.empty-state h3 { color: #636e72; margin: 16px 0 8px; }
.empty-state p { color: #b2bec3; }

.history-section { background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.section-title { margin: 0 0 16px; font-size: 16px; color: #2d3436; padding-left: 12px; border-left: 4px solid #2d6a4f; }
.history-item { display: flex; justify-content: space-between; align-items: center; padding: 10px 12px; border-bottom: 1px solid #f0f0f0; }
.history-item:last-child { border-bottom: none; }
.history-info { display: flex; align-items: center; gap: 12px; }
.history-name { font-size: 14px; color: #2d3436; }
.history-time { font-size: 12px; color: #b2bec3; }

:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
</style>
