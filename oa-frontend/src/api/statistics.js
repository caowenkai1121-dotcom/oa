import request from '@/utils/request'

// 获取审批统计数据
export function getApprovalStats() {
  return request({
    url: '/statistics/approval',
    method: 'get'
  })
}

// 获取审批趋势数据
export function getApprovalTrend() {
  return request({
    url: '/statistics/approval/trend',
    method: 'get'
  })
}

// 获取考勤统计
export function getAttendanceStats() {
  return request({
    url: '/statistics/attendance',
    method: 'get'
  })
}

// 获取任务统计
export function getTaskStats() {
  return request({
    url: '/statistics/task',
    method: 'get'
  })
}

// 获取仪表盘概览数据
export function getDashboardStats() {
  return request({
    url: '/statistics/dashboard',
    method: 'get'
  })
}
