import request from '@/utils/request'

// 创建日程
export function createSchedule(data) {
  return request({
    url: '/schedule',
    method: 'post',
    data
  })
}

// 更新日程
export function updateSchedule(data) {
  return request({
    url: '/schedule',
    method: 'put',
    data
  })
}

// 删除日程
export function deleteSchedule(id) {
  return request({
    url: `/schedule/${id}`,
    method: 'delete'
  })
}

// 获取日程详情
export function getScheduleDetail(id) {
  return request({
    url: `/schedule/${id}`,
    method: 'get'
  })
}

// 获取指定时间范围的日程
export function getScheduleByRange(start, end) {
  return request({
    url: '/schedule/range',
    method: 'get',
    params: { start, end }
  })
}

// 获取今日日程
export function getTodaySchedule() {
  return request({
    url: '/schedule/today',
    method: 'get'
  })
}
