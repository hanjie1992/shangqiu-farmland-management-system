<script setup>
/**
 * AI农技问答页面
 * 功能：聊天式AI问答，会话管理，快捷问题建议
 */
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Plus, Delete, User, Service } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 会话管理 ====================
const sessionList = ref([])
const activeSessionId = ref(null)
const sessionLoading = ref(false)

// ==================== 消息数据 ====================
const messages = ref([])
const inputText = ref('')
const isSending = ref(false)
const chatContainerRef = ref(null)

// ==================== 快捷建议 ====================
const suggestions = [
  '小麦施肥建议', '玉米病虫害防治', '土壤改良方法',
  '高标准农田标准', '农药安全使用规范', '节水灌溉技术',
  '花生种植技术', '棉花病虫害识别'
]

// ==================== 方法 ====================

/** 加载会话列表 */
const fetchSessions = async () => {
  try {
    const res = await request.get('/ai/chat/history')
    sessionList.value = res.data || []
    if (sessionList.value.length > 0 && !activeSessionId.value) {
      activeSessionId.value = sessionList.value[0].id
      fetchMessages(activeSessionId.value)
    } else if (sessionList.value.length === 0) {
      createSession()
    }
  } catch (e) {
    console.error('获取会话列表失败', e)
    // 离线模拟
    if (sessionList.value.length === 0) {
      sessionList.value = [{ id: 'mock-1', title: '默认会话', createTime: new Date().toISOString() }]
      activeSessionId.value = 'mock-1'
    }
  }
}

/** 加载会话消息 */
const fetchMessages = async (sessionId) => {
  sessionLoading.value = true
  try {
    const res = await request.get('/ai/chat/session/' + sessionId)
    messages.value = res.data || []
  } catch (e) {
    console.error('获取消息失败', e)
    messages.value = []
  }
  finally { sessionLoading.value = false; scrollToBottom() }
}

/** 创建新会话 */
const createSession = () => {
  const newSession = { id: 'session-' + Date.now(), title: '新对话', createTime: new Date().toISOString() }
  sessionList.value.unshift(newSession)
  activeSessionId.value = newSession.id
  messages.value = []
}

/** 删除会话 */
const deleteSession = (session) => {
  sessionList.value = sessionList.value.filter(s => s.id !== session.id)
  if (activeSessionId.value === session.id) {
    activeSessionId.value = sessionList.value[0]?.id || null
    messages.value = []
    if (activeSessionId.value) fetchMessages(activeSessionId.value)
  }
}

/** 模拟AI回复 */
const mockAIResponse = (question) => {
  const lowerQ = question.toLowerCase()
  let reply = ''

  if (lowerQ.includes('小麦') && (lowerQ.includes('施肥') || lowerQ.includes('肥料'))) {
    reply = '**小麦施肥建议**\n\n1. **基肥**：播种前每亩施用有机肥2000-3000kg，配合使用复合肥（N-P₂O₅-K₂O 15-15-15）40-50kg\n2. **追肥**：返青至拔节期追施尿素10-15kg/亩\n3. **叶面肥**：抽穗扬花期可喷施磷酸二氢钾0.2%溶液\n4. **注意事项**：根据土壤肥力状况适当调整用量，避免过量施氮导致倒伏'
  } else if (lowerQ.includes('玉米') && lowerQ.includes('病虫')) {
    reply = '**玉米病虫害防治指南**\n\n常见病害：\n- **大斑病**：发病初期用50%多菌灵可湿性粉剂500倍液喷雾\n- **玉米螟**：心叶末期用Bt乳剂2000倍液灌心\n\n防治要点：\n1. 选用抗病品种\n2. 合理轮作，清除田间病残体\n3. 适期播种，合理密植\n4. 科学用药，注意安全间隔期'
  } else if (lowerQ.includes('土壤') && (lowerQ.includes('改良') || lowerQ.includes('修复'))) {
    reply = '**土壤改良方法**\n\n1. **增施有机肥**：每亩增施腐熟农家肥2000-4000kg\n2. **秸秆还田**：作物收获后实施秸秆粉碎还田\n3. **绿肥种植**：冬闲田种植紫云英、苕子等绿肥\n4. **轮作倒茬**：禾本科与豆科作物轮作\n5. **深松耕**：每2-3年进行深松耕25-35cm\n6. **酸性土壤**：施用生石灰50-100kg/亩\n7. **盐碱地**：采用灌溉洗盐、排水排盐措施'
  } else if (lowerQ.includes('高标准农田')) {
    reply = '**高标准农田建设标准**\n\n1. **土地平整**：田块规整，适宜机械化作业\n2. **土壤改良**：耕作层厚度>25cm，有机质>15g/kg\n3. **灌溉设施**：灌溉保证率>75%，实现节水灌溉\n4. **排水设施**：排涝标准达到10年一遇\n5. **田间道路**：机耕路通达度>90%\n6. **农田防护**：农田林网控制率>85%\n7. **科技应用**：推广应用测土配方施肥、病虫害绿色防控等技术'
  } else if (lowerQ.includes('农药') && lowerQ.includes('安全')) {
    reply = '**农药安全使用规范**\n\n1. **对症用药**：根据病虫害种类选择合适农药\n2. **适时用药**：在病虫害发生初期施药\n3. **适量用药**：严格按照推荐剂量使用\n4. **安全间隔期**：遵守农药安全间隔期，确保农产品安全\n5. **交替用药**：避免长期使用单一农药品种\n6. **防护措施**：施药时穿戴防护用具\n7. **废弃物处理**：妥善处理农药包装废弃物'
  } else if (lowerQ.includes('灌溉') && (lowerQ.includes('节水') || lowerQ.includes('技术'))) {
    reply = '**节水灌溉技术**\n\n1. **滴灌技术**：通过管道系统将水直接输送到作物根部，节约用水30%-50%\n2. **喷灌技术**：利用喷头将水均匀喷洒，适用于多种作物\n3. **渗灌技术**：通过地下管道渗水灌溉，减少地表蒸发\n4. **覆盖保墒**：采用地膜、秸秆覆盖减少土壤水分蒸发\n5. **水肥一体化**：将灌溉与施肥结合，提高利用效率\n6. **智能灌溉**：基于土壤墒情传感器的精准灌溉决策'
  } else {
    reply = `关于"${question}"的问题，以下是一些建议：\n\n1. 建议查阅相关的农技推广资料\n2. 联系当地农技推广站获取专业指导\n3. 参考农业主管部门发布的技术规程\n4. 根据当地气候和土壤条件进行适当调整\n\n如需更详细的信息，请提供具体细节。`
  }

  return reply
}

/** 发送消息 */
const handleSend = async () => {
  const text = inputText.value.trim()
  if (!text || isSending.value) return

  // 添加用户消息
  messages.value.push({
    id: 'user-' + Date.now(), role: 'user', content: text,
    timestamp: new Date().toLocaleString()
  })
  inputText.value = ''
  scrollToBottom()

  isSending.value = true

  try {
    // 尝试调用后端API
    const res = await request.post('/ai/chat', {
      question: text,
      sessionId: activeSessionId.value
    })
    messages.value.push({
      id: 'ai-' + Date.now(), role: 'assistant',
      content: res.data?.answer || res.data?.content || '抱歉，无法获取回答。',
      timestamp: new Date().toLocaleString()
    })
  } catch (e) {
    // 后端不可用时使用模拟回复
    console.log('后端AI不可用，使用模拟回复')
    await new Promise(r => setTimeout(r, 800 + Math.random() * 1500))
    const reply = mockAIResponse(text)
    messages.value.push({
      id: 'ai-' + Date.now(), role: 'assistant', content: reply,
      timestamp: new Date().toLocaleString()
    })
  }
  finally { isSending.value = false; scrollToBottom() }
}

/** 点击快捷建议 */
const handleSuggestion = (text) => {
  inputText.value = text
  handleSend()
}

/** 滚动到底部 */
const scrollToBottom = () => {
  nextTick(() => {
    if (chatContainerRef.value) {
      chatContainerRef.value.scrollTop = chatContainerRef.value.scrollHeight
    }
  })
}

/** 简单Markdown渲染 */
const renderMarkdown = (text) => {
  if (!text) return ''
  return text
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.*?)\*/g, '<em>$1</em>')
    .replace(/\n/g, '<br>')
}

/** 回车发送 */
const handleKeyDown = (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    handleSend()
  }
}

onMounted(() => { fetchSessions() })
</script>

<template>
  <div class="chat-page">
    <!-- 左侧会话列表 -->
    <div class="chat-sidebar">
      <div class="sidebar-header">
        <el-button type="primary" :icon="Plus" @click="createSession" block>新建对话</el-button>
      </div>
      <div class="session-list">
        <div
          v-for="session in sessionList" :key="session.id"
          class="session-item"
          :class="{ active: session.id === activeSessionId }"
          @click="activeSessionId = session.id; fetchMessages(session.id)"
        >
          <el-icon><ChatDotRound /></el-icon>
          <span class="session-title">{{ session.title }}</span>
          <el-button type="danger" link :icon="Delete" size="small" @click.stop="deleteSession(session)" />
        </div>
        <el-empty v-if="sessionList.length === 0" description="暂无会话" :image-size="60" />
      </div>
    </div>

    <!-- 右侧聊天区域 -->
    <div class="chat-main">
      <!-- 消息列表 -->
      <div class="chat-messages" ref="chatContainerRef">
        <div v-if="messages.length === 0 && !sessionLoading" class="chat-welcome">
          <el-icon :size="48" color="#2d6a4f"><Service /></el-icon>
          <h3>AI农技问答助手</h3>
          <p>您好！我是智能农业技术问答助手，可以为您提供农田管理、作物种植、病虫害防治等方面的建议。</p>
          <div class="welcome-suggestions">
            <span v-for="s in suggestions" :key="s" class="welcome-chip" @click="handleSuggestion(s)">{{ s }}</span>
          </div>
        </div>

        <div v-for="msg in messages" :key="msg.id" class="message-wrapper" :class="msg.role">
          <div class="message-avatar">
            <el-icon v-if="msg.role === 'assistant'" :size="28" color="#2d6a4f"><Service /></el-icon>
            <el-icon v-else :size="28" color="#40916c"><User /></el-icon>
          </div>
          <div class="message-body">
            <div class="message-content" v-html="renderMarkdown(msg.content)" />
            <div class="message-time">{{ msg.timestamp }}</div>
          </div>
        </div>

        <!-- 加载状态 -->
        <div v-if="isSending" class="typing-indicator">
          <el-icon :size="28" color="#2d6a4f"><Service /></el-icon>
          <div class="typing-dots"><span></span><span></span><span></span></div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="chat-input-area">
        <div class="quick-suggestions">
          <span v-for="s in suggestions.slice(0, 4)" :key="s" class="quick-chip" @click="handleSuggestion(s)">{{ s }}</span>
        </div>
        <div class="input-row">
          <el-input
            v-model="inputText" type="textarea" :rows="2" placeholder="请输入您的问题..."
            resize="none" :disabled="isSending"
            @keydown="handleKeyDown"
          />
          <el-button type="primary" :loading="isSending" :disabled="!inputText.trim()" @click="handleSend">
            <el-icon v-if="!isSending"><ChatDotRound /></el-icon>
            <span v-if="!isSending">发送</span>
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.chat-page { display: flex; height: calc(100vh - 120px); gap: 0; background: #f0f4f0; border-radius: 12px; overflow: hidden; box-shadow: 0 2px 12px rgba(0,0,0,0.06); }

/* 左侧边栏 */
.chat-sidebar { width: 260px; background: #fff; border-right: 1px solid #e8ecf1; display: flex; flex-direction: column; }
.sidebar-header { padding: 16px; border-bottom: 1px solid #f0f0f0; }
.session-list { flex: 1; overflow-y: auto; padding: 8px; }
.session-item { display: flex; align-items: center; gap: 8px; padding: 10px 12px; border-radius: 8px; cursor: pointer; transition: all 0.2s; margin-bottom: 2px; }
.session-item:hover { background: #f5f7fa; }
.session-item.active { background: rgba(45,106,79,0.1); color: #2d6a4f; }
.session-title { flex: 1; font-size: 13px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

/* 右侧主区域 */
.chat-main { flex: 1; display: flex; flex-direction: column; background: #f8faf8; }
.chat-messages { flex: 1; overflow-y: auto; padding: 24px; }

/* 欢迎页 */
.chat-welcome { text-align: center; padding: 60px 40px; }
.chat-welcome h3 { margin: 16px 0 8px; color: #2d3436; font-size: 22px; }
.chat-welcome p { color: #636e72; font-size: 14px; line-height: 1.8; }
.welcome-suggestions { display: flex; flex-wrap: wrap; gap: 8px; justify-content: center; margin-top: 20px; }
.welcome-chip { padding: 8px 16px; background: #fff; border: 1px solid #d5e4d9; border-radius: 20px; cursor: pointer; font-size: 13px; color: #2d6a4f; transition: all 0.2s; }
.welcome-chip:hover { background: #2d6a4f; color: #fff; border-color: #2d6a4f; }

/* 消息列表 */
.message-wrapper { display: flex; gap: 12px; margin-bottom: 20px; }
.message-wrapper.assistant { flex-direction: row; }
.message-wrapper.user { flex-direction: row-reverse; }
.message-wrapper.user .message-content { background: #2d6a4f; color: #fff; }
.message-wrapper.user .message-time { text-align: right; }
.message-content { padding: 12px 16px; border-radius: 12px; background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,0.06); max-width: 75%; line-height: 1.7; font-size: 14px; }
.message-content :deep(strong) { color: inherit; }
.message-time { font-size: 11px; color: #b2bec3; margin-top: 4px; padding: 0 4px; }

/* 打字动画 */
.typing-indicator { display: flex; align-items: center; gap: 12px; padding-left: 4px; }
.typing-dots { display: flex; gap: 4px; }
.typing-dots span { width: 8px; height: 8px; border-radius: 50%; background: #2d6a4f; animation: typing 1.4s infinite both; }
.typing-dots span:nth-child(2) { animation-delay: 0.2s; }
.typing-dots span:nth-child(3) { animation-delay: 0.4s; }
@keyframes typing { 0%, 60%, 100% { transform: translateY(0); opacity: 0.3; } 30% { transform: translateY(-6px); opacity: 1; } }

/* 输入区域 */
.chat-input-area { border-top: 1px solid #e8ecf1; padding: 16px 24px; background: #fff; }
.quick-suggestions { display: flex; gap: 8px; margin-bottom: 10px; flex-wrap: wrap; }
.quick-chip { padding: 4px 12px; background: #f0f7f2; border-radius: 14px; cursor: pointer; font-size: 12px; color: #2d6a4f; transition: all 0.2s; }
.quick-chip:hover { background: #2d6a4f; color: #fff; }
.input-row { display: flex; gap: 12px; align-items: flex-end; }
.input-row :deep(.el-textarea__inner) { border-radius: 10px; }

:deep(.el-button--primary) { --el-button-bg-color: #2d6a4f; --el-button-border-color: #2d6a4f; --el-button-hover-bg-color: #40916c; --el-button-hover-border-color: #40916c; }
</style>
