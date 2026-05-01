<template>
  <el-drawer v-model="visible" title="主题设置" size="320px" direction="rtl">
    <div class="theme-settings">
      <!-- 主题模式 -->
      <div class="setting-section">
        <div class="section-title">主题模式</div>
        <div class="mode-options">
          <div
            class="mode-option"
            :class="{ active: themeStore.mode === 'light' }"
            @click="themeStore.setMode('light')"
          >
            <div class="mode-preview light">
              <el-icon><Sunny /></el-icon>
            </div>
            <span>明亮模式</span>
          </div>
          <div
            class="mode-option"
            :class="{ active: themeStore.mode === 'dark' }"
            @click="themeStore.setMode('dark')"
          >
            <div class="mode-preview dark">
              <el-icon><Moon /></el-icon>
            </div>
            <span>暗黑模式</span>
          </div>
        </div>
      </div>

      <!-- 主题色 -->
      <div class="setting-section">
        <div class="section-title">主题色</div>
        <div class="color-options">
          <div
            v-for="color in themeStore.presetColors"
            :key="color.value"
            class="color-option"
            :class="{ active: themeStore.primaryColor === color.value }"
            :style="{ background: color.value }"
            @click="themeStore.setPrimaryColor(color.value)"
          >
            <el-icon v-if="themeStore.primaryColor === color.value"><Check /></el-icon>
          </div>
        </div>
      </div>

      <!-- 布局设置 -->
      <div class="setting-section">
        <div class="section-title">布局设置</div>
        <div class="layout-options">
          <div class="layout-option">
            <span>固定头部</span>
            <el-switch v-model="layoutSettings.fixedHeader" />
          </div>
          <div class="layout-option">
            <span>显示标签栏</span>
            <el-switch v-model="layoutSettings.showTabs" />
          </div>
          <div class="layout-option">
            <span>侧边栏Logo</span>
            <el-switch v-model="layoutSettings.showLogo" />
          </div>
          <div class="layout-option">
            <span>灰色模式</span>
            <el-switch v-model="layoutSettings.grayMode" @change="handleGrayMode" />
          </div>
        </div>
      </div>

      <!-- 界面设置 -->
      <div class="setting-section">
        <div class="section-title">界面设置</div>
        <div class="layout-options">
          <div class="layout-option">
            <span>开启动画</span>
            <el-switch v-model="layoutSettings.enableAnimation" />
          </div>
          <div class="layout-option">
            <span>色弱模式</span>
            <el-switch v-model="layoutSettings.colorWeak" @change="handleColorWeak" />
          </div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="setting-actions">
        <el-button @click="handleReset">重置</el-button>
        <el-button type="primary" @click="handleCopyConfig">复制配置</el-button>
      </div>
    </div>
  </el-drawer>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Sunny, Moon, Check } from '@element-plus/icons-vue'
import { useThemeStore } from '@/stores/theme'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue'])

const themeStore = useThemeStore()

const visible = ref(props.modelValue)

watch(() => props.modelValue, (val) => {
  visible.value = val
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

// 布局设置
const layoutSettings = reactive({
  fixedHeader: localStorage.getItem('layout-fixedHeader') !== 'false',
  showTabs: localStorage.getItem('layout-showTabs') !== 'false',
  showLogo: localStorage.getItem('layout-showLogo') !== 'false',
  grayMode: localStorage.getItem('layout-grayMode') === 'true',
  enableAnimation: localStorage.getItem('layout-enableAnimation') !== 'false',
  colorWeak: localStorage.getItem('layout-colorWeak') === 'true'
})

// 监听布局设置变化
watch(layoutSettings, (val) => {
  Object.keys(val).forEach(key => {
    localStorage.setItem(`layout-${key}`, val[key])
  })
}, { deep: true })

// 灰色模式
const handleGrayMode = (val) => {
  if (val) {
    document.documentElement.style.filter = 'grayscale(100%)'
  } else {
    document.documentElement.style.filter = ''
  }
}

// 色弱模式
const handleColorWeak = (val) => {
  if (val) {
    document.documentElement.style.filter = 'invert(80%)'
  } else {
    document.documentElement.style.filter = layoutSettings.grayMode ? 'grayscale(100%)' : ''
  }
}

// 重置
const handleReset = () => {
  themeStore.setMode('light')
  themeStore.setPrimaryColor('#409eff')

  Object.assign(layoutSettings, {
    fixedHeader: true,
    showTabs: true,
    showLogo: true,
    grayMode: false,
    enableAnimation: true,
    colorWeak: false
  })

  document.documentElement.style.filter = ''
  ElMessage.success('已重置为默认配置')
}

// 复制配置
const handleCopyConfig = () => {
  const config = {
    theme: {
      mode: themeStore.mode,
      primaryColor: themeStore.primaryColor
    },
    layout: { ...layoutSettings }
  }

  navigator.clipboard.writeText(JSON.stringify(config, null, 2))
  ElMessage.success('配置已复制到剪贴板')
}
</script>

<style scoped>
.theme-settings {
  padding: 0 10px;
}

.setting-section {
  margin-bottom: 30px;
}

.section-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--el-text-color-primary);
  margin-bottom: 15px;
  padding-left: 10px;
  border-left: 3px solid var(--el-color-primary);
}

.mode-options {
  display: flex;
  gap: 15px;
}

.mode-option {
  flex: 1;
  text-align: center;
  cursor: pointer;
  padding: 10px;
  border: 2px solid transparent;
  border-radius: 8px;
  transition: all 0.3s;
}

.mode-option:hover {
  border-color: var(--el-color-primary-light-5);
}

.mode-option.active {
  border-color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}

.mode-preview {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 10px;
  font-size: 24px;
}

.mode-preview.light {
  background: #f5f7fa;
  color: #606266;
  border: 1px solid #e4e7ed;
}

.mode-preview.dark {
  background: #1d1d1d;
  color: #cfd3dc;
  border: 1px solid #4c4d4f;
}

.mode-option span {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.color-options {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.color-option {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 16px;
  transition: transform 0.3s;
  border: 2px solid transparent;
}

.color-option:hover {
  transform: scale(1.1);
}

.color-option.active {
  border-color: var(--el-text-color-primary);
}

.layout-options {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.layout-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: var(--el-fill-color-lighter);
  border-radius: 8px;
}

.layout-option span {
  font-size: 14px;
  color: var(--el-text-color-regular);
}

.setting-actions {
  display: flex;
  gap: 10px;
  margin-top: 30px;
}

.setting-actions .el-button {
  flex: 1;
}
</style>
