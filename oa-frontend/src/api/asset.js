import request from '@/utils/request'

// 资产主数据API

// 新增资产
export function createAsset(data) {
  return request({
    url: '/asset',
    method: 'post',
    data
  })
}

// 更新资产
export function updateAsset(data) {
  return request({
    url: '/asset',
    method: 'put',
    data
  })
}

// 删除资产
export function deleteAsset(id) {
  return request({
    url: `/asset/${id}`,
    method: 'delete'
  })
}

// 获取资产详情
export function getAssetDetail(id) {
  return request({
    url: `/asset/${id}`,
    method: 'get'
  })
}

// 分页查询资产列表
export function getAssetPage(params) {
  return request({
    url: '/asset/page',
    method: 'get',
    params
  })
}

// 导出资产
export function exportAsset(params) {
  return request({
    url: '/asset/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 资产操作API

// 资产领用
export function receiveAsset(data) {
  return request({
    url: '/asset/receive',
    method: 'post',
    data
  })
}

// 资产归还
export function returnAsset(data) {
  return request({
    url: '/asset/return',
    method: 'post',
    data
  })
}

// 资产维修
export function repairAsset(data) {
  return request({
    url: '/asset/repair',
    method: 'post',
    data
  })
}

// 资产报废
export function scrapAsset(data) {
  return request({
    url: '/asset/scrap',
    method: 'post',
    data
  })
}

// 分页查询操作记录
export function getRecordPage(params) {
  return request({
    url: '/asset/record/page',
    method: 'get',
    params
  })
}

// 获取操作记录详情
export function getRecordDetail(id) {
  return request({
    url: `/asset/record/${id}`,
    method: 'get'
  })
}
