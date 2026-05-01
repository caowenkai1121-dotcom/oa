import request from '@/utils/request'

// ==================== 流程定义相关 ====================

/**
 * 部署流程定义
 */
export function deployProcess(data) {
  return request.post('/flowable/process/deploy', data)
}

/**
 * 通过文件部署流程定义
 */
export function deployProcessByFile(name, file) {
  const formData = new FormData()
  formData.append('name', name)
  formData.append('file', file)
  return request.post('/flowable/process/deploy/file', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 获取流程定义列表
 */
export function getProcessDefinitionList(keyword) {
  return request.get('/flowable/process/definition/list', { params: { keyword } })
}

/**
 * 获取流程定义XML
 */
export function getProcessDefinitionXml(processDefinitionId) {
  return request.get(`/flowable/process/definition/xml/${processDefinitionId}`)
}

/**
 * 删除流程定义
 */
export function deleteDeployment(deploymentId, cascade = false) {
  return request.delete(`/flowable/process/definition/${deploymentId}`, { params: { cascade } })
}

/**
 * 挂起流程定义
 */
export function suspendProcessDefinition(processDefinitionId) {
  return request.put(`/flowable/process/definition/suspend/${processDefinitionId}`)
}

/**
 * 激活流程定义
 */
export function activateProcessDefinition(processDefinitionId) {
  return request.put(`/flowable/process/definition/activate/${processDefinitionId}`)
}

// ==================== 流程实例相关 ====================

/**
 * 启动流程实例
 */
export function startProcess(data) {
  return request.post('/flowable/process/start', data)
}

/**
 * 获取流程实例列表
 */
export function getProcessInstanceList(businessType) {
  return request.get('/flowable/process/instance/list', { params: { businessType } })
}

/**
 * 删除流程实例
 */
export function deleteProcessInstance(processInstanceId, deleteReason) {
  return request.delete(`/flowable/process/instance/${processInstanceId}`, { params: { deleteReason } })
}

/**
 * 获取流程图URL
 */
export function getProcessDiagramUrl(processInstanceId) {
  return `/api/flowable/process/diagram/${processInstanceId}`
}

// ==================== 任务相关 ====================

/**
 * 获取待办任务
 */
export function getTodoTasks(params) {
  return request.get('/flowable/task/todo', { params })
}

/**
 * 获取已办任务
 */
export function getDoneTasks(params) {
  return request.get('/flowable/task/done', { params })
}

/**
 * 获取我发起的流程
 */
export function getMyProcesses(params) {
  return request.get('/flowable/task/mine', { params })
}

/**
 * 获取任务详情
 */
export function getTaskDetail(taskId) {
  return request.get(`/flowable/task/detail/${taskId}`)
}

/**
 * 完成任务（同意）
 */
export function completeTask(taskId, opinion) {
  return request.post(`/flowable/task/complete/${taskId}`, null, { params: { opinion } })
}

/**
 * 拒绝任务
 */
export function rejectTask(taskId, opinion) {
  return request.post(`/flowable/task/reject/${taskId}`, null, { params: { opinion } })
}

/**
 * 退回任务
 */
export function backTask(taskId, targetNodeKey, opinion) {
  return request.post(`/flowable/task/back/${taskId}`, null, { params: { targetNodeKey, opinion } })
}

/**
 * 转交任务
 */
export function delegateTask(taskId, targetUserId, opinion) {
  return request.post(`/flowable/task/delegate/${taskId}`, null, { params: { targetUserId, opinion } })
}

/**
 * 加签
 */
export function addSigner(taskId, addUserIds, opinion) {
  return request.post(`/flowable/task/addSigner/${taskId}`, addUserIds, { params: { opinion } })
}

/**
 * 认领任务
 */
export function claimTask(taskId) {
  return request.post(`/flowable/task/claim/${taskId}`)
}

/**
 * 取消认领
 */
export function unclaimTask(taskId) {
  return request.post(`/flowable/task/unclaim/${taskId}`)
}

/**
 * 撤回流程
 */
export function withdrawProcess(processInstanceId) {
  return request.post(`/flowable/task/withdraw/${processInstanceId}`)
}

/**
 * 获取任务审批历史
 */
export function getTaskHistory(processInstanceId) {
  return request.get(`/flowable/task/history/${processInstanceId}`)
}

/**
 * 获取审批时间线
 */
export function getApprovalTimeline(processInstanceId) {
  return request.get(`/flowable/task/timeline/${processInstanceId}`)
}

/**
 * 判断是否可审批
 */
export function canApprove(taskId) {
  return request.get(`/flowable/task/canApprove/${taskId}`)
}

/**
 * 获取可执行操作
 */
export function getAvailableActions(taskId) {
  return request.get(`/flowable/task/actions/${taskId}`)
}
