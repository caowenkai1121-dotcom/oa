import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import relativeTime from 'dayjs/plugin/relativeTime'

import App from './App.vue'
import router from './router'
import './assets/styles/index.scss'
import './assets/styles/dark.scss'
import { setupFilters, formatDateTime, formatDate, formatTime } from './utils/filters'

// 配置dayjs
dayjs.locale('zh-cn')
dayjs.extend(relativeTime)

const app = createApp(App)

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册全局格式化方法
setupFilters(app)

app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })

// 全局属性
app.config.globalProperties.$dayjs = dayjs

app.mount('#app')
