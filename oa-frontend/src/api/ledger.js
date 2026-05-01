import request from '@/utils/request'

// 创建台账记录
export function createLedger(data) {
  return request({
    url: '/ledger',
    method: 'post',
    data
  })
}

// 更新台账记录
export function updateLedger(data) {
  return request({
    url: '/ledger',
    method: 'put',
    data
  })
}

// 删除台账记录
export function deleteLedger(id) {
  return request({
    url: `/ledger/${id}`,
    method: 'delete'
  })
}

// 获取台账详情
export function getLedgerDetail(id) {
  return request({
    url: `/ledger/${id}`,
    method: 'get'
  })
}

// 分页查询台账列表
export function getLedgerPage(params) {
  return request({
    url: '/ledger/page',
    method: 'get',
    params
  })
}

// 获取收支统计
export function getLedgerStatistics(params) {
  return request({
    url: '/ledger/statistics',
    method: 'get',
    params
  })
}
