import request from '@/utils/request'

// 创建培训
export function createTraining(data) {
  return request({
    url: '/training',
    method: 'post',
    data
  })
}

// 更新培训
export function updateTraining(data) {
  return request({
    url: '/training',
    method: 'put',
    data
  })
}

// 删除培训
export function deleteTraining(id) {
  return request({
    url: `/training/${id}`,
    method: 'delete'
  })
}

// 获取培训详情
export function getTrainingDetail(id) {
  return request({
    url: `/training/${id}`,
    method: 'get'
  })
}

// 分页查询培训列表
export function getTrainingPage(params) {
  return request({
    url: '/training/page',
    method: 'get',
    params
  })
}

// 获取我参与的培训
export function getMyTraining(params) {
  return request({
    url: '/training/my',
    method: 'get',
    params
  })
}

// 签到
export function signTraining(trainingId) {
  return request({
    url: `/training/sign/${trainingId}`,
    method: 'post'
  })
}

// 更新培训状态
export function updateTrainingStatus(id, status) {
  return request({
    url: `/training/status/${id}`,
    method: 'put',
    params: { status }
  })
}
