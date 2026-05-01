import request from '@/utils/request'

// ==================== 会议室管理 ====================

/**
 * 获取会议室列表
 */
export function getRoomList() {
  return request.get('/meeting-room/list')
}

/**
 * 获取会议室分页
 */
export function getRoomPage(params) {
  return request.get('/meeting-room/page', { params })
}

/**
 * 获取会议室详情
 */
export function getRoomDetail(id) {
  return request.get(`/meeting-room/${id}`)
}

/**
 * 创建会议室
 */
export function createRoom(data) {
  return request.post('/meeting-room', data)
}

/**
 * 更新会议室
 */
export function updateRoom(data) {
  return request.put('/meeting-room', data)
}

/**
 * 删除会议室
 */
export function deleteRoom(id) {
  return request.delete(`/meeting-room/${id}`)
}

/**
 * 更新会议室状态
 */
export function updateRoomStatus(id, status) {
  return request.put(`/meeting-room/status/${id}`, null, { params: { status } })
}

// ==================== 预约管理 ====================

/**
 * 获取预约列表
 */
export function getBookingList(params) {
  return request.get('/meeting-room/booking/list', { params })
}

/**
 * 获取我的预约
 */
export function getMyBookings(params) {
  return request.get('/meeting-room/booking/my', { params })
}

/**
 * 创建预约
 */
export function createBooking(data) {
  return request.post('/meeting-room/booking', data)
}

/**
 * 取消预约
 */
export function cancelBooking(id, reason) {
  return request.put(`/meeting-room/booking/cancel/${id}`, null, { params: { reason } })
}

/**
 * 删除预约
 */
export function deleteBooking(id) {
  return request.delete(`/meeting-room/booking/${id}`)
}
