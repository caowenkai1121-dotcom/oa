import request from '@/utils/request'

// 上传发票PDF并OCR识别
export function uploadInvoice(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/invoice/upload',
    method: 'post',
    headers: { 'Content-Type': 'multipart/form-data' },
    data: formData
  })
}

// OCR识别发票（不上传，仅返回识别结果）
export function ocrInvoice(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/invoice/ocr',
    method: 'post',
    headers: { 'Content-Type': 'multipart/form-data' },
    data: formData
  })
}

// 保存发票
export function saveInvoice(data) {
  return request({
    url: '/invoice/save',
    method: 'post',
    data
  })
}

// 更新发票
export function updateInvoice(data) {
  return request({
    url: '/invoice',
    method: 'put',
    data
  })
}

// 删除发票
export function deleteInvoice(id) {
  return request({
    url: `/invoice/${id}`,
    method: 'delete'
  })
}

// 批量删除发票
export function batchDeleteInvoice(ids) {
  return request({
    url: '/invoice/batch',
    method: 'delete',
    data: ids
  })
}

// 获取发票详情
export function getInvoiceDetail(id) {
  return request({
    url: `/invoice/${id}`,
    method: 'get'
  })
}

// 分页查询发票列表
export function getInvoicePage(params) {
  return request({
    url: '/invoice/page',
    method: 'get',
    params
  })
}

// 审核发票
export function auditInvoice(id, status, auditRemark) {
  return request({
    url: `/invoice/audit/${id}`,
    method: 'post',
    params: { status, auditRemark }
  })
}

// 导出发票列表
export function exportInvoice(params) {
  return request({
    url: '/invoice/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
