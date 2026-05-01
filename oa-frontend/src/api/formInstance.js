import request from '@/utils/request'

// 分页查询表单实例
export function getInstancePage(params) {
  return request.get('/form/instance/page', { params })
}

// 获取表单详情
export function getInstanceDetail(id) {
  return request.get(`/form/instance/${id}`)
}

// 保存草稿
export function saveDraft(data) {
  return request.post('/form/instance/draft', data)
}

// 提交表单
export function submitForm(data) {
  return request.post('/form/instance/submit', data)
}

// 更新表单实例
export function updateInstance(data) {
  return request.put('/form/instance', data)
}

// 删除表单实例
export function deleteInstance(id) {
  return request.delete(`/form/instance/${id}`)
}

// 撤回表单
export function withdrawForm(id) {
  return request.put(`/form/instance/${id}/withdraw`)
}

// 我发起的表单
export function getMyForms(params) {
  return request.get('/form/instance/mine', { params })
}

// 待我审批的表单
export function getTodoForms(params) {
  return request.get('/form/instance/todo', { params })
}

// 抄送我的表单
export function getCcForms(params) {
  return request.get('/form/instance/cc', { params })
}

// 导出表单数据
export function exportFormData(ids) {
  return request.post('/form/instance/export', ids, { responseType: 'blob' })
}

// 打印表单
export function getPrintContent(id) {
  return request.get(`/form/instance/${id}/print`)
}

// 根据审批记录ID获取表单实例
export function getByApprovalRecordId(approvalRecordId) {
  return request.get(`/form/instance/by-approval/${approvalRecordId}`)
}
