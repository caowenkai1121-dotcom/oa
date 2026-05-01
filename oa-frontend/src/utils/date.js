import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import relativeTime from 'dayjs/plugin/relativeTime'

// 配置dayjs
dayjs.locale('zh-cn')
dayjs.extend(relativeTime)

/**
 * 日期格式化常量
 */
export const DATE_FORMAT = {
  DATETIME: 'YYYY-MM-DD HH:mm:ss',
  DATE: 'YYYY-MM-DD',
  TIME: 'HH:mm:ss',
  DATETIME_MINI: 'YYYY-MM-DD HH:mm',
  MONTH: 'YYYY-MM',
  YEAR: 'YYYY'
}

/**
 * 格式化日期时间
 * @param {string|Date|number} value 日期值
 * @param {string} format 格式化模式，默认 YYYY-MM-DD HH:mm:ss
 * @returns {string} 格式化后的字符串
 */
export function formatDateTime(value, format = DATE_FORMAT.DATETIME) {
  if (!value) return ''
  const date = dayjs(value)
  if (!date.isValid()) return ''
  return date.format(format)
}

/**
 * 格式化日期
 * @param {string|Date|number} value 日期值
 * @returns {string} YYYY-MM-DD
 */
export function formatDate(value) {
  return formatDateTime(value, DATE_FORMAT.DATE)
}

/**
 * 格式化时间
 * @param {string|Date|number} value 时间值
 * @returns {string} HH:mm:ss
 */
export function formatTime(value) {
  return formatDateTime(value, DATE_FORMAT.TIME)
}

/**
 * 获取相对时间描述
 * @param {string|Date|number} value 日期值
 * @returns {string} 如：3 天前
 */
export function formatRelative(value) {
  if (!value) return ''
  return dayjs(value).fromNow()
}

/**
 * 判断是否为今天
 * @param {string|Date|number} value 日期值
 * @returns {boolean}
 */
export function isToday(value) {
  return dayjs(value).isSame(dayjs(), 'day')
}

/**
 * 判断是否为本周
 * @param {string|Date|number} value 日期值
 * @returns {boolean}
 */
export function isThisWeek(value) {
  return dayjs(value).isSame(dayjs(), 'week')
}

/**
 * 判断是否为本月
 * @param {string|Date|number} value 日期值
 * @returns {boolean}
 */
export function isThisMonth(value) {
  return dayjs(value).isSame(dayjs(), 'month')
}

/**
 * 获取当前日期时间
 * @param {string} format 格式化模式
 * @returns {string}
 */
export function getNow(format = DATE_FORMAT.DATETIME) {
  return dayjs().format(format)
}

/**
 * 获取今天日期
 * @returns {string} YYYY-MM-DD
 */
export function getToday() {
  return dayjs().format(DATE_FORMAT.DATE)
}

/**
 * 日期加减
 * @param {string|Date|number} value 日期值
 * @param {number} amount 数量
 * @param {string} unit 单位 day/week/month/year
 * @param {string} format 输出格式
 * @returns {string}
 */
export function dateAdd(value, amount, unit = 'day', format = DATE_FORMAT.DATE) {
  return dayjs(value).add(amount, unit).format(format)
}

/**
 * 计算两个日期差值
 * @param {string|Date|number} date1 日期1
 * @param {string|Date|number} date2 日期2
 * @param {string} unit 单位 day/hour/minute/second
 * @returns {number}
 */
export function dateDiff(date1, date2, unit = 'day') {
  return dayjs(date1).diff(dayjs(date2), unit)
}

export default dayjs
