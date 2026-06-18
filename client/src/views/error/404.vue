<script setup>
/**
 * 404 页面不存在
 * 功能：友好的 404 提示，返回首页按钮
 */
import { useRouter } from 'vue-router'
import { HomeFilled } from '@element-plus/icons-vue'

const router = useRouter()

/** 返回首页 */
const goHome = () => {
  router.push('/dashboard')
}
</script>

<template>
  <div class="not-found-container">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="deco-circle deco-1"></div>
      <div class="deco-circle deco-2"></div>
      <div class="deco-circle deco-3"></div>
      <div class="deco-grid"></div>
    </div>

    <!-- 主体内容 -->
    <div class="not-found-content">
      <!-- 404 大号数字 -->
      <div class="error-code">
        <span class="digit digit-4">4</span>
        <span class="digit digit-0">
          <el-icon :size="120"><Crop /></el-icon>
        </span>
        <span class="digit digit-4">4</span>
      </div>

      <!-- 提示信息 -->
      <h2 class="error-title">页面未找到</h2>
      <p class="error-description">
        抱歉，您访问的页面不存在或已被移除。<br />
        请检查URL是否正确，或返回首页。
      </p>

      <!-- 操作按钮 -->
      <div class="error-actions">
        <el-button
          type="primary"
          size="large"
          :icon="HomeFilled"
          class="home-btn"
          @click="goHome"
        >
          返回首页
        </el-button>
      </div>

      <!-- 底部提示 -->
      <p class="error-footer">
        商丘市农业农村局智能农田管理系统
      </p>
    </div>
  </div>
</template>

<style scoped>
.not-found-container {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: linear-gradient(160deg, #f0faf3 0%, #e8f5e9 30%, #ffffff 100%);
}

/* ==================== 背景装饰 ==================== */
.bg-decoration {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.deco-circle {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(45, 106, 79, 0.08), rgba(64, 145, 108, 0.04));
}

.deco-1 {
  width: 500px;
  height: 500px;
  top: -150px;
  right: -100px;
}

.deco-2 {
  width: 300px;
  height: 300px;
  bottom: -80px;
  left: -60px;
}

.deco-3 {
  width: 180px;
  height: 180px;
  bottom: 20%;
  right: 15%;
  background: linear-gradient(135deg, rgba(45, 106, 79, 0.12), rgba(82, 183, 136, 0.06));
}

.deco-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(45, 106, 79, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(45, 106, 79, 0.03) 1px, transparent 1px);
  background-size: 80px 80px;
}

/* ==================== 主体内容 ==================== */
.not-found-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  position: relative;
  z-index: 1;
  padding: 40px;
}

/* 404 数字 */
.error-code {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 16px;
}

.digit {
  font-size: 160px;
  font-weight: 800;
  line-height: 1;
  font-family: 'Arial', 'Helvetica', sans-serif;
}

.digit-4 {
  background: linear-gradient(135deg, #1b4332, #2d6a4f);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.digit-0 {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 140px;
  height: 140px;
  background: linear-gradient(135deg, #2d6a4f, #52b788);
  border-radius: 50%;
  color: #ffffff;
  animation: pulse-icon 2.5s ease-in-out infinite;
}

@keyframes pulse-icon {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(45, 106, 79, 0.4);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 0 0 20px rgba(45, 106, 79, 0);
  }
}

/* 标题和描述 */
.error-title {
  font-size: 26px;
  font-weight: 700;
  color: #2d3436;
  margin: 0 0 12px 0;
}

.error-description {
  font-size: 15px;
  color: #636e72;
  line-height: 1.8;
  margin: 0 0 32px 0;
  max-width: 400px;
}

/* 按钮 */
.error-actions {
  margin-bottom: 40px;
}

.home-btn {
  height: 48px;
  padding: 0 36px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #2d6a4f, #40916c);
  border: none;
  box-shadow: 0 4px 16px rgba(45, 106, 79, 0.3);
  transition: all 0.3s;
}

.home-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(45, 106, 79, 0.4);
}

/* 底部文字 */
.error-footer {
  font-size: 13px;
  color: #b2bec3;
  margin: 0;
}

/* ==================== 响应式 ==================== */
@media (max-width: 768px) {
  .digit {
    font-size: 100px;
  }

  .digit-0 {
    width: 90px;
    height: 90px;
  }

  .digit-0 :deep(.el-icon) {
    font-size: 70px !important;
  }

  .error-title {
    font-size: 20px;
  }

  .error-description {
    font-size: 14px;
  }
}
</style>
