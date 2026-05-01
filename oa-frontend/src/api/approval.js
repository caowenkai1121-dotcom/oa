import request from '@/utils/request'

// ==================== 审批类型相关 ====================

// 获取类型列表
export function getTypeList(params) {
  return request({
    url: '/approval/type/list',
    method: 'get',
    params
  })
}

// 获取启用的类型列表
export function getEnabledTypes() {
  return request({
    url: '/approval/type/enabled',
    method: 'get'
  })
}

// 获取类型详情
export function getTypeDetail(id) {
  return request({
    url: `/approval/type/${id}`,
    method: 'get'
  })
}

// 创建类型
export function createType(data) {
  return request({
    url: '/approval/type',
    method: 'post',
    data
  })
}

// 更新类型
export function updateType(data) {
  return request({
    url: '/approval/type',
    method: 'put',
    data
  })
}

// 删除类型
export function deleteType(id) {
  return request({
    url: `/approval/type/${id}`,
    method: 'delete'
  })
}

// 更新类型状态
export function updateTypeStatus(id, status) {
  return request({
    url: `/approval/type/status/${id}`,
    method: 'put',
    params: { status }
  })
}

// ==================== 审批任务相关 ====================

// 获取待办列表
export function getTodoList(params) {
  return request({
    url: '/approval/task/todo',
    method: 'get',
    params
  })
}

// 获取已办列表
export function getDoneList(params) {
  return request({
    url: '/approval/task/done',
    method: 'get',
    params
  })
}

// 获取我发起的列表
export function getMineList(params) {
  return request({
    url: '/approval/task/mine',
    method: 'get',
    params
  })
}

// 获取抄送我的列表
export function getCcList(params) {
  return request({
    url: '/approval/task/cc',
    method: 'get',
    params
  })
}

// 获取审批详情
export function getApprovalDetail(recordId) {
  return request({
    url: `/approval/task/detail/${recordId}`,
    method: 'get'
  })
}

// 执行审批操作
export function executeAction(data) {
  return request({
    url: '/approval/task/action',
    method: 'post',
    data
  })
}

// 撤回申请
export function withdrawApproval(recordId) {
  return request({
    url: `/approval/task/withdraw/${recordId}`,
    method: 'post'
  })
}

// ==================== 审批流程相关 ====================

// 获取流程列表
export function getFlowList(params) {
  return request({
    url: '/approval/flow/list',
    method: 'get',
    params
  })
}

// 获取流程详情
export function getFlowDetail(id) {
  return request({
    url: `/approval/flow/${id}`,
    method: 'get'
  })
}

// 创建流程
export function createFlow(data) {
  return request({
    url: '/approval/flow',
    method: 'post',
    data
  })
}

// 更新流程
export function updateFlow(data) {
  return request({
    url: '/approval/flow',
    method: 'put',
    data
  })
}

// 删除流程
export function deleteFlow(id) {
  return request({
    url: `/approval/flow/${id}`,
    method: 'delete'
  })
}

// 更新流程状态
export function updateFlowStatus(id, status) {
  return request({
    url: `/approval/flow/status/${id}`,
    method: 'put',
    params: { status }
  })
}

// 根据业务类型获取流程
export function getFlowByBusinessType(businessType) {
  return request({
    url: `/approval/flow/businessType/${businessType}`,
    method: 'get'
  })
}

// ==================== 请假申请相关 ====================

export function getLeaveList(params) {
  return request({
    url: '/approval/leave/list',
    method: 'get',
    params
  })
}

export function getLeaveDetail(id) {
  return request({
    url: `/approval/leave/${id}`,
    method: 'get'
  })
}

export function submitLeave(data) {
  return request({
    url: '/approval/leave',
    method: 'post',
    data
  })
}

export function updateLeave(data) {
  return request({
    url: '/approval/leave',
    method: 'put',
    data
  })
}

export function deleteLeave(id) {
  return request({
    url: `/approval/leave/${id}`,
    method: 'delete'
  })
}

// ==================== 加班申请相关 ====================

export function getOvertimeList(params) {
  return request({
    url: '/approval/overtime/list',
    method: 'get',
    params
  })
}

export function getOvertimeDetail(id) {
  return request({
    url: `/approval/overtime/${id}`,
    method: 'get'
  })
}

export function submitOvertime(data) {
  return request({
    url: '/approval/overtime',
    method: 'post',
    data
  })
}

export function updateOvertime(data) {
  return request({
    url: '/approval/overtime',
    method: 'put',
    data
  })
}

export function deleteOvertime(id) {
  return request({
    url: `/approval/overtime/${id}`,
    method: 'delete'
  })
}

// ==================== 出差申请相关 ====================

export function getTravelList(params) {
  return request({
    url: '/approval/travel/list',
    method: 'get',
    params
  })
}

export function getTravelDetail(id) {
  return request({
    url: `/approval/travel/${id}`,
    method: 'get'
  })
}

export function submitTravel(data) {
  return request({
    url: '/approval/travel',
    method: 'post',
    data
  })
}

export function updateTravel(data) {
  return request({
    url: '/approval/travel',
    method: 'put',
    data
  })
}

export function deleteTravel(id) {
  return request({
    url: `/approval/travel/${id}`,
    method: 'delete'
  })
}

// ==================== 报销申请相关 ====================

export function getExpenseList(params) {
  return request({
    url: '/approval/expense/list',
    method: 'get',
    params
  })
}

export function getExpenseDetail(id) {
  return request({
    url: `/approval/expense/${id}`,
    method: 'get'
  })
}

export function submitExpense(data) {
  return request({
    url: '/approval/expense',
    method: 'post',
    data
  })
}

export function updateExpense(data) {
  return request({
    url: '/approval/expense',
    method: 'put',
    data
  })
}

export function deleteExpense(id) {
  return request({
    url: `/approval/expense/${id}`,
    method: 'delete'
  })
}

// ==================== 审批代理相关 ====================

// 获取代理人设置
export function getAgentSetting() {
  return request({
    url: '/approval/agent/setting',
    method: 'get'
  })
}

// 设置审批代理人
export function setAgent(data) {
  return request({
    url: '/approval/agent',
    method: 'post',
    data
  })
}

// 取消审批代理
export function cancelAgent() {
  return request({
    url: '/approval/agent',
    method: 'delete'
  })
}

// 获取代理记录
export function getAgentRecords(params) {
  return request({
    url: '/approval/agent/records',
    method: 'get',
    params
  })
}

// ==================== 催办提醒相关 ====================

// 发送催办提醒
export function sendReminder(recordId, data) {
  return request({
    url: `/approval/reminder/${recordId}`,
    method: 'post',
    data
  })
}

// 获取催办记录
export function getReminderRecords(recordId) {
  return request({
    url: `/approval/reminder/${recordId}`,
    method: 'get'
  })
}

// ==================== 审批统计相关 ====================

// 获取审批效率统计
export function getApprovalStatistics(params) {
  return request({
    url: '/approval/statistics',
    method: 'get',
    params
  })
}

// 获取部门审批统计
export function getDeptApprovalStatistics(params) {
  return request({
    url: '/approval/statistics/dept',
    method: 'get',
    params
  })
}

// 获取个人审批统计
export function getPersonalApprovalStatistics(params) {
  return request({
    url: '/approval/statistics/personal',
    method: 'get',
    params
  })
}

// 获取审批超时统计
export function getTimeoutStatistics(params) {
  return request({
    url: '/approval/statistics/timeout',
    method: 'get',
    params
  })
}

// ==================== 流程模板相关 ====================

// 获取流程模板列表
export function getFlowTemplates() {
  return request({
    url: '/approval/flow/templates',
    method: 'get'
  })
}

// 从模板创建流程
export function createFlowFromTemplate(templateId, data) {
  return request({
    url: `/approval/flow/template/${templateId}`,
    method: 'post',
    data
  })
}
