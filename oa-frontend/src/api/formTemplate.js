import request from '@/utils/request'

// 分页查询模板列表
export function getTemplatePage(params) {
  return request.get('/form/template/page', { params })
}

// 获取模板详情
export function getTemplateDetail(id) {
  return request.get(`/form/template/${id}`)
}

// 创建模板
export function createTemplate(data) {
  return request.post('/form/template', data)
}

// 更新模板
export function updateTemplate(data) {
  return request.put('/form/template', data)
}

// 删除模板
export function deleteTemplate(id) {
  return request.delete(`/form/template/${id}`)
}

// 发布模板
export function publishTemplate(id) {
  return request.put(`/form/template/${id}/publish`)
}

// 停用模板
export function disableTemplate(id) {
  return request.put(`/form/template/${id}/disable`)
}

// 复制模板
export function copyTemplate(id) {
  return request.post(`/form/template/${id}/copy`)
}

// 获取用户可发起的表单列表
export function getCanSubmitForms() {
  return request.get('/form/template/can-submit')
}

// 根据分类获取模板列表
export function getTemplatesByCategory(categoryId) {
  return request.get(`/form/template/by-category/${categoryId}`)
}

// 检查编码是否存在
export function checkFormCode(formCode, excludeId) {
  return request.get('/form/template/check-code', { params: { formCode, excludeId } })
}
