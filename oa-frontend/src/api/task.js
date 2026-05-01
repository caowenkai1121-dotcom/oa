import request from '@/utils/request'

// 创建任务
export function createTask(data) {
  return request({
    url: '/task',
    method: 'post',
    data
  })
}

// 更新任务
export function updateTask(data) {
  return request({
    url: '/task',
    method: 'put',
    data
  })
}

// 删除任务
export function deleteTask(id) {
  return request({
    url: `/task/${id}`,
    method: 'delete'
  })
}

// 获取任务详情
export function getTaskDetail(id) {
  return request({
    url: `/task/${id}`,
    method: 'get'
  })
}

// 获取我创建的任务
export function getMyCreatedTask(params) {
  return request({
    url: '/task/created',
    method: 'get',
    params
  })
}

// 获取我负责的任务
export function getMyAssignedTask(params) {
  return request({
    url: '/task/assigned',
    method: 'get',
    params
  })
}

// 获取我参与的任务
export function getMyParticipatedTask(params) {
  return request({
    url: '/task/participated',
    method: 'get',
    params
  })
}

// 更新任务状态
export function updateTaskStatus(id, status) {
  return request({
    url: `/task/status/${id}`,
    method: 'put',
    params: { status }
  })
}

// 更新任务进度
export function updateTaskProgress(id, progress) {
  return request({
    url: `/task/progress/${id}`,
    method: 'put',
    params: { progress }
  })
}
