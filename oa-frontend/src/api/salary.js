import request from '@/utils/request'

// 创建薪资记录
export function createSalary(data) {
  return request({
    url: '/salary',
    method: 'post',
    data
  })
}

// 更新薪资记录
export function updateSalary(data) {
  return request({
    url: '/salary',
    method: 'put',
    data
  })
}

// 删除薪资记录
export function deleteSalary(id) {
  return request({
    url: `/salary/${id}`,
    method: 'delete'
  })
}

// 获取薪资详情
export function getSalaryDetail(id) {
  return request({
    url: `/salary/${id}`,
    method: 'get'
  })
}

// 分页查询薪资列表(管理员)
export function getSalaryPage(params) {
  return request({
    url: '/salary/page',
    method: 'get',
    params
  })
}

// 获取我的薪资列表
export function getMySalary(params) {
  return request({
    url: '/salary/my',
    method: 'get',
    params
  })
}

// 发放薪资
export function publishSalary(id) {
  return request({
    url: `/salary/publish/${id}`,
    method: 'post'
  })
}

// 批量发放薪资
export function batchPublishSalary(year, month) {
  return request({
    url: '/salary/publish/batch',
    method: 'post',
    params: { year, month }
  })
}
