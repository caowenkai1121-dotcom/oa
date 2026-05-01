import request from '@/utils/request'

// 创建公文
export function createDocument(data) {
  return request({
    url: '/document',
    method: 'post',
    data
  })
}

// 更新公文
export function updateDocument(data) {
  return request({
    url: '/document',
    method: 'put',
    data
  })
}

// 删除公文
export function deleteDocument(id) {
  return request({
    url: `/document/${id}`,
    method: 'delete'
  })
}

// 获取公文详情
export function getDocumentDetail(id) {
  return request({
    url: `/document/${id}`,
    method: 'get'
  })
}

// 提交审核
export function submitDocument(id) {
  return request({
    url: `/document/submit/${id}`,
    method: 'post'
  })
}

// 发布公文
export function publishDocument(id) {
  return request({
    url: `/document/publish/${id}`,
    method: 'post'
  })
}

// 归档公文
export function archiveDocument(id) {
  return request({
    url: `/document/archive/${id}`,
    method: 'post'
  })
}

// 获取我起草的公文
export function getMyDrafts(params) {
  return request({
    url: '/document/drafts',
    method: 'get',
    params
  })
}

// 获取待审核的公文
export function getPendingDocuments(params) {
  return request({
    url: '/document/pending',
    method: 'get',
    params
  })
}

// 获取已发布的公文列表
export function getPublishedDocuments(params) {
  return request({
    url: '/document/published',
    method: 'get',
    params
  })
}

// 标记已读
export function markDocumentAsRead(id) {
  return request({
    url: `/document/read/${id}`,
    method: 'post'
  })
}
