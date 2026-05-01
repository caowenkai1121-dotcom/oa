import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

export const useThemeStore = defineStore('theme', () => {
  // 主题模式: light, dark
  const mode = ref(localStorage.getItem('theme-mode') || 'light')

  // 主题色
  const primaryColor = ref(localStorage.getItem('theme-primary') || '#409eff')

  // 预设主题色
  const presetColors = [
    { name: '默认蓝', value: '#409eff' },
    { name: '翠绿', value: '#67c23a' },
    { name: '橙色', value: '#e6a23c' },
    { name: '红色', value: '#f56c6c' },
    { name: '紫色', value: '#9b59b6' },
    { name: '青色', value: '#00bcd4' }
  ]

  // 切换主题模式
  const toggleMode = () => {
    mode.value = mode.value === 'light' ? 'dark' : 'light'
  }

  // 设置主题模式
  const setMode = (newMode) => {
    mode.value = newMode
  }

  // 设置主题色
  const setPrimaryColor = (color) => {
    primaryColor.value = color
  }

  // 应用主题
  const applyTheme = () => {
    const html = document.documentElement

    // 应用暗色模式
    if (mode.value === 'dark') {
      html.classList.add('dark')
    } else {
      html.classList.remove('dark')
    }

    // 应用主题色
    html.style.setProperty('--el-color-primary', primaryColor.value)

    // 生成主题色的不同透明度变量
    const rgb = hexToRgb(primaryColor.value)
    if (rgb) {
      for (let i = 1; i <= 9; i++) {
        const alpha = i === 9 ? 0.9 : i * 0.1
        html.style.setProperty(`--el-color-primary-light-${10 - i}`, `rgba(${rgb.r}, ${rgb.g}, ${rgb.b}, ${alpha})`)
      }
    }
  }

  // 十六进制转RGB
  const hexToRgb = (hex) => {
    const result = /^#?([a-f\d]{2})([a-f\d]{2})([a-f\d]{2})$/i.exec(hex)
    return result ? {
      r: parseInt(result[1], 16),
      g: parseInt(result[2], 16),
      b: parseInt(result[3], 16)
    } : null
  }

  // 监听变化并应用
  watch(mode, (val) => {
    localStorage.setItem('theme-mode', val)
    applyTheme()
  })

  watch(primaryColor, (val) => {
    localStorage.setItem('theme-primary', val)
    applyTheme()
  })

  // 初始化应用主题
  applyTheme()

  return {
    mode,
    primaryColor,
    presetColors,
    toggleMode,
    setMode,
    setPrimaryColor,
    applyTheme
  }
})
