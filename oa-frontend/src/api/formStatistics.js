import request from '@/utils/request'

// 获取表单统计概览
export function getStatistics(templateId) {
  return request.get('/form/statistics/overview', { params: { templateId } })
}

// 获取各模板统计
export function getTemplateStatistics() {
  return request.get('/form/statistics/template')
}

// 获取趋势统计
export function getTrendStatistics(params) {
  return request.get('/form/statistics/trend', { params })
}

// 获取部门统计
export function getDeptStatistics(templateId) {
  return request.get('/form/statistics/dept', { params: { templateId } })
}

// 获取操作日志
export function getOperationLogs(params) {
  return request.get('/form/statistics/log', { params })
}
