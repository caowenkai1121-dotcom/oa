import request from '@/utils/request'

// ==================== 入职申请相关 ====================

// 获取入职申请列表
export function getEntryList(params) {
  return request({
    url: '/hr/entry/list',
    method: 'get',
    params
  })
}

// 获取入职申请详情
export function getEntryDetail(id) {
  return request({
    url: `/hr/entry/${id}`,
    method: 'get'
  })
}

// 提交入职申请
export function submitEntry(data) {
  return request({
    url: '/hr/entry',
    method: 'post',
    data
  })
}

// 更新入职申请
export function updateEntry(data) {
  return request({
    url: '/hr/entry',
    method: 'put',
    data
  })
}

// 删除入职申请
export function deleteEntry(id) {
  return request({
    url: `/hr/entry/${id}`,
    method: 'delete'
  })
}

// 入职审批通过
export function approveEntry(id, data) {
  return request({
    url: `/hr/entry/${id}/approve`,
    method: 'post',
    data
  })
}

// ==================== 转正申请相关 ====================

// 获取转正申请列表
export function getRegularList(params) {
  return request({
    url: '/hr/regular/list',
    method: 'get',
    params
  })
}

// 获取转正申请详情
export function getRegularDetail(id) {
  return request({
    url: `/hr/regular/${id}`,
    method: 'get'
  })
}

// 提交转正申请
export function submitRegular(data) {
  return request({
    url: '/hr/regular',
    method: 'post',
    data
  })
}

// 更新转正申请
export function updateRegular(data) {
  return request({
    url: '/hr/regular',
    method: 'put',
    data
  })
}

// 删除转正申请
export function deleteRegular(id) {
  return request({
    url: `/hr/regular/${id}`,
    method: 'delete'
  })
}

// 领导审批转正
export function leaderApproveRegular(id, data) {
  return request({
    url: `/hr/regular/${id}/leader`,
    method: 'post',
    data
  })
}

// 人事确认转正
export function hrConfirmRegular(id, data) {
  return request({
    url: `/hr/regular/${id}/hr`,
    method: 'post',
    data
  })
}

// ==================== 调动申请相关 ====================

// 获取调动申请列表
export function getTransferList(params) {
  return request({
    url: '/hr/transfer/list',
    method: 'get',
    params
  })
}

// 获取调动申请详情
export function getTransferDetail(id) {
  return request({
    url: `/hr/transfer/${id}`,
    method: 'get'
  })
}

// 提交调动申请
export function submitTransfer(data) {
  return request({
    url: '/hr/transfer',
    method: 'post',
    data
  })
}

// 更新调动申请
export function updateTransfer(data) {
  return request({
    url: '/hr/transfer',
    method: 'put',
    data
  })
}

// 删除调动申请
export function deleteTransfer(id) {
  return request({
    url: `/hr/transfer/${id}`,
    method: 'delete'
  })
}

// 原部门审批
export function originalDeptApprove(id, data) {
  return request({
    url: `/hr/transfer/${id}/original-dept`,
    method: 'post',
    data
  })
}

// 目标部门审批
export function targetDeptApprove(id, data) {
  return request({
    url: `/hr/transfer/${id}/target-dept`,
    method: 'post',
    data
  })
}

// 人事确认调动
export function hrConfirmTransfer(id, data) {
  return request({
    url: `/hr/transfer/${id}/hr`,
    method: 'post',
    data
  })
}

// ==================== 离职申请相关 ====================

// 获取离职申请列表
export function getResignList(params) {
  return request({
    url: '/hr/resign/list',
    method: 'get',
    params
  })
}

// 获取离职申请详情
export function getResignDetail(id) {
  return request({
    url: `/hr/resign/${id}`,
    method: 'get'
  })
}

// 提交离职申请
export function submitResign(data) {
  return request({
    url: '/hr/resign',
    method: 'post',
    data
  })
}

// 更新离职申请
export function updateResign(data) {
  return request({
    url: '/hr/resign',
    method: 'put',
    data
  })
}

// 删除离职申请
export function deleteResign(id) {
  return request({
    url: `/hr/resign/${id}`,
    method: 'delete'
  })
}

// 领导审批离职
export function leaderApproveResign(id, data) {
  return request({
    url: `/hr/resign/${id}/leader`,
    method: 'post',
    data
  })
}

// 工作交接确认
export function handoverConfirm(id) {
  return request({
    url: `/hr/resign/${id}/handover`,
    method: 'post'
  })
}

// 财务确认
export function financeConfirm(id, data) {
  return request({
    url: `/hr/resign/${id}/finance`,
    method: 'post',
    data
  })
}

// 人事确认离职
export function hrConfirmResign(id, data) {
  return request({
    url: `/hr/resign/${id}/hr`,
    method: 'post',
    data
  })
}

// 添加交接项
export function addHandoverItem(resignId, data) {
  return request({
    url: `/hr/resign/${resignId}/handover-item`,
    method: 'post',
    data
  })
}

// 更新交接项状态
export function updateHandoverItemStatus(itemId, data) {
  return request({
    url: `/hr/resign/handover-item/${itemId}/status`,
    method: 'put',
    data
  })
}

// 获取用户资产列表
export function getUserAssets(userId) {
  return request({
    url: `/hr/resign/user-assets/${userId}`,
    method: 'get'
  })
}
