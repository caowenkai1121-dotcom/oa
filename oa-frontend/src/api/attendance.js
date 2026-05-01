import request from '@/utils/request'

// 上班打卡
export function clockIn() {
  return request({
    url: '/attendance/clock-in',
    method: 'post'
  })
}

// 下班打卡
export function clockOut() {
  return request({
    url: '/attendance/clock-out',
    method: 'post'
  })
}

// 获取今日考勤状态
export function getTodayStatus() {
  return request({
    url: '/attendance/today',
    method: 'get'
  })
}

// 获取考勤记录列表
export function getAttendanceList(params) {
  return request({
    url: '/attendance/list',
    method: 'get',
    params
  })
}

// 获取考勤统计
export function getAttendanceStatistics(params) {
  return request({
    url: '/attendance/statistics',
    method: 'get',
    params
  })
}
