import request from '@/utils/request'

// 获取分类树形结构
export function getCategoryTree() {
  return request.get('/form/category/tree')
}

// 获取所有分类列表
export function getAllCategories() {
  return request.get('/form/category/list')
}

// 创建分类
export function createCategory(data) {
  return request.post('/form/category', data)
}

// 更新分类
export function updateCategory(data) {
  return request.put('/form/category', data)
}

// 删除分类
export function deleteCategory(id) {
  return request.delete(`/form/category/${id}`)
}

// 更新分类状态
export function updateCategoryStatus(id, status) {
  return request.put(`/form/category/${id}/status`, null, { params: { status } })
}
