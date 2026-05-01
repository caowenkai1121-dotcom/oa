import dayjs from 'dayjs'

/**
 * 格式化日期时间
 * @param {string|Date|Array} datetime 日期时间
 * @param {string} format 格式，默认 'YYYY-MM-DD HH:mm:ss'
 */
export function formatDateTime(datetime, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!datetime) return ''

  // 处理数组格式 [year, month, day, hour, minute, second]
  if (Array.isArray(datetime)) {
    const [year, month = 1, day = 1, hour = 0, minute = 0, second = 0] = datetime
    const date = new Date(year, month - 1, day, hour, minute, second)
    return dayjs(date).format(format)
  }

  return dayjs(datetime).format(format)
}

/**
 * 格式化日期
 * @param {string|Date} date 日期
 */
export function formatDate(date) {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD')
}

/**
 * 格式化时间
 * @param {string|Date} time 时间
 */
export function formatTime(time) {
  if (!time) return ''
  return dayjs(time).format('HH:mm:ss')
}

/**
 * 格式化文件大小
 * @param {number} bytes 字节数
 */
export function formatFileSize(bytes) {
  if (!bytes || bytes === 0) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  let unitIndex = 0
  let size = bytes
  while (size >= 1024 && unitIndex < units.length - 1) {
    size /= 1024
    unitIndex++
  }
  return `${size.toFixed(2)} ${units[unitIndex]}`
}

/**
 * 相对时间
 * @param {string|Date} datetime 日期时间
 */
export function formatRelativeTime(datetime) {
  if (!datetime) return ''
  const now = dayjs()
  const target = dayjs(datetime)
  const diffMinutes = now.diff(target, 'minute')
  const diffHours = now.diff(target, 'hour')
  const diffDays = now.diff(target, 'day')

  if (diffMinutes < 1) return '刚刚'
  if (diffMinutes < 60) return `${diffMinutes}分钟前`
  if (diffHours < 24) return `${diffHours}小时前`
  if (diffDays < 7) return `${diffDays}天前`
  return formatDate(datetime)
}
