import request from '@/utils/request'

// ==================== 员工档案 ====================

/**
 * 获取员工档案列表
 */
export function getEmployeeList(params) {
  return request.get('/employee/list', { params })
}

/**
 * 获取员工档案详情
 */
export function getEmployeeDetail(userId) {
  return request.get(`/employee/detail/${userId}`)
}

/**
 * 更新员工档案
 */
export function updateEmployee(data) {
  return request.put('/employee', data)
}

// ==================== 员工合同 ====================

/**
 * 获取员工合同列表
 */
export function getContractList(params) {
  return request.get('/employee/contract/list', { params })
}

/**
 * 获取员工合同详情
 */
export function getContractDetail(id) {
  return request.get(`/employee/contract/${id}`)
}

/**
 * 创建员工合同
 */
export function createContract(data) {
  return request.post('/employee/contract', data)
}

/**
 * 更新员工合同
 */
export function updateContract(data) {
  return request.put('/employee/contract', data)
}

/**
 * 删除员工合同
 */
export function deleteContract(id) {
  return request.delete(`/employee/contract/${id}`)
}

// ==================== 教育经历 ====================

/**
 * 获取教育经历列表
 */
export function getEducationList(userId) {
  return request.get(`/employee/education/list/${userId}`)
}

/**
 * 创建教育经历
 */
export function createEducation(data) {
  return request.post('/employee/education', data)
}

/**
 * 更新教育经历
 */
export function updateEducation(data) {
  return request.put('/employee/education', data)
}

/**
 * 删除教育经历
 */
export function deleteEducation(id) {
  return request.delete(`/employee/education/${id}`)
}

// ==================== 工作经历 ====================

/**
 * 获取工作经历列表
 */
export function getWorkHistoryList(userId) {
  return request.get(`/employee/work-history/list/${userId}`)
}

/**
 * 创建工作经历
 */
export function createWorkHistory(data) {
  return request.post('/employee/work-history', data)
}

/**
 * 更新工作经历
 */
export function updateWorkHistory(data) {
  return request.put('/employee/work-history', data)
}

/**
 * 删除工作经历
 */
export function deleteWorkHistory(id) {
  return request.delete(`/employee/work-history/${id}`)
}

// ==================== 家庭成员 ====================

/**
 * 获取家庭成员列表
 */
export function getFamilyList(userId) {
  return request.get(`/employee/family/list/${userId}`)
}

/**
 * 创建家庭成员
 */
export function createFamily(data) {
  return request.post('/employee/family', data)
}

/**
 * 更新家庭成员
 */
export function updateFamily(data) {
  return request.put('/employee/family', data)
}

/**
 * 删除家庭成员
 */
export function deleteFamily(id) {
  return request.delete(`/employee/family/${id}`)
}

// ==================== 证件管理 ====================

/**
 * 获取证件列表
 */
export function getCertificateList(userId) {
  return request.get(`/employee/certificate/list/${userId}`)
}

/**
 * 创建证件
 */
export function createCertificate(data) {
  return request.post('/employee/certificate', data)
}

/**
 * 更新证件
 */
export function updateCertificate(data) {
  return request.put('/employee/certificate', data)
}

/**
 * 删除证件
 */
export function deleteCertificate(id) {
  return request.delete(`/employee/certificate/${id}`)
}
