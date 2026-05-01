import request from '@/utils/request'

// 获取消息详情
export function getMessageDetail(id) {
  return request({
    url: `/message/${id}`,
    method: 'get'
  })
}

// 获取我的消息列表
export function getMyMessages(params) {
  return request({
    url: '/message/list',
    method: 'get',
    params
  })
}

// 标记为已读
export function markAsRead(id) {
  return request({
    url: `/message/read/${id}`,
    method: 'post'
  })
}

// 全部标记为已读
export function markAllAsRead() {
  return request({
    url: '/message/read/all',
    method: 'post'
  })
}

// 删除消息
export function deleteMessage(id) {
  return request({
    url: `/message/${id}`,
    method: 'delete'
  })
}

// 获取未读消息数量
export function getUnreadCount() {
  return request({
    url: '/message/unread/count',
    method: 'get'
  })
}
