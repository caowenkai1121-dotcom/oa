import dayjs from 'dayjs'

/**
 * 全局过滤器/格式化工具
 */

/**
 * 日期时间格式化
 * @param {string|Date|number} value 日期值
 * @param {string} format 格式，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {string}
 */
export function formatDateTime(value, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!value) return ''

  // 处理数组格式 [year, month, day, hour, minute, second]
  if (Array.isArray(value)) {
    const [year, month = 1, day = 1, hour = 0, minute = 0, second = 0] = value
    const date = new Date(year, month - 1, day, hour, minute, second)
    return dayjs(date).format(format)
  }

  const date = dayjs(value)
  if (!date.isValid()) return ''
  return date.format(format)
}

/**
 * 日期格式化
 * @param {string|Date|number} value
 * @returns {string} YYYY-MM-DD
 */
export function formatDate(value) {
  return formatDateTime(value, 'YYYY-MM-DD')
}

/**
 * 时间格式化
 * @param {string|Date|number} value
 * @returns {string} HH:mm:ss
 */
export function formatTime(value) {
  return formatDateTime(value, 'HH:mm:ss')
}

/**
 * 短日期时间格式化
 * @param {string|Date|number} value
 * @returns {string} YYYY-MM-DD HH:mm
 */
export function formatDateTimeShort(value) {
  return formatDateTime(value, 'YYYY-MM-DD HH:mm')
}

/**
 * 相对时间
 * @param {string|Date|number} value
 * @returns {string} 如：3天前
 */
export function formatRelative(value) {
  if (!value) return ''

  // 处理数组格式
  if (Array.isArray(value)) {
    const [year, month = 1, day = 1, hour = 0, minute = 0, second = 0] = value
    const date = new Date(year, month - 1, day, hour, minute, second)
    return dayjs(date).fromNow()
  }

  return dayjs(value).fromNow()
}

/**
 * 安装全局过滤器到Vue应用
 * @param {App} app Vue应用实例
 */
export function setupFilters(app) {
  // 注册全局过滤器（Vue 3不支持filters选项，改用全局属性）
  app.config.globalProperties.$formatDateTime = formatDateTime
  app.config.globalProperties.$formatDate = formatDate
  app.config.globalProperties.$formatTime = formatTime
  app.config.globalProperties.$formatRelative = formatRelative
}

export default {
  formatDateTime,
  formatDate,
  formatTime,
  formatDateTimeShort,
  formatRelative,
  setupFilters
}
