import request from '@/utils/request'

// 创建会议
export function createMeeting(data) {
  return request({
    url: '/meeting',
    method: 'post',
    data
  })
}

// 更新会议
export function updateMeeting(data) {
  return request({
    url: '/meeting',
    method: 'put',
    data
  })
}

// 删除会议
export function deleteMeeting(id) {
  return request({
    url: `/meeting/${id}`,
    method: 'delete'
  })
}

// 获取会议详情
export function getMeetingDetail(id) {
  return request({
    url: `/meeting/${id}`,
    method: 'get'
  })
}

// 获取我组织的会议
export function getMyOrganizedMeetings(params) {
  return request({
    url: '/meeting/organized',
    method: 'get',
    params
  })
}

// 获取我参与的会议
export function getMyAttendingMeetings(params) {
  return request({
    url: '/meeting/attending',
    method: 'get',
    params
  })
}

// 确认参会
export function confirmAttendance(meetingId, status) {
  return request({
    url: `/meeting/confirm/${meetingId}`,
    method: 'post',
    params: { status }
  })
}

// 更新会议状态
export function updateMeetingStatus(id, status) {
  return request({
    url: `/meeting/status/${id}`,
    method: 'put',
    params: { status }
  })
}

// 保存会议纪要
export function saveMeetingMinutes(id, minutes) {
  return request({
    url: `/meeting/minutes/${id}`,
    method: 'post',
    data: minutes,
    headers: { 'Content-Type': 'text/plain' }
  })
}

// ==================== 腾讯会议相关 ====================

// 创建腾讯会议
export function createTencentMeeting(data) {
  return request({
    url: '/tencent-meeting/create',
    method: 'post',
    params: data
  })
}

// 取消腾讯会议
export function cancelTencentMeeting(meetingId, userId) {
  return request({
    url: `/tencent-meeting/${meetingId}`,
    method: 'delete',
    params: { userId }
  })
}

// 获取腾讯会议详情
export function getTencentMeetingDetail(meetingId) {
  return request({
    url: `/tencent-meeting/${meetingId}`,
    method: 'get'
  })
}

// 获取腾讯会议邀请链接
export function getTencentMeetingInviteLink(meetingId) {
  return request({
    url: `/tencent-meeting/${meetingId}/invite-link`,
    method: 'get'
  })
}

// 获取腾讯会议SDK签名（用于前端SDK初始化）
export function getTencentMeetingSdkSignature(userId) {
  return request({
    url: '/tencent-meeting/sdk-signature',
    method: 'get',
    params: { userId }
  })
}

