import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

// ==================== 文件管理 ====================

/**
 * 上传文件
 */
export function uploadFile(file, folderId) {
  const formData = new FormData()
  formData.append('file', file)
  if (folderId) {
    formData.append('folderId', folderId)
  }
  return request.post('/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 更新文件信息
 */
export function updateFile(data) {
  return request.put('/file', data)
}

/**
 * 更新文件内容（在线编辑）
 */
export function updateFileContent(id, content) {
  // content 可能是字符串或对象
  const data = typeof content === 'string' ? { content } : content
  return request.put(`/file/content/${id}`, data)
}

/**
 * 删除文件
 */
export function deleteFile(id) {
  return request.delete(`/file/${id}`)
}

/**
 * 获取文件详情
 */
export function getFileDetail(id) {
  return request.get(`/file/${id}`)
}

/**
 * 获取文件列表
 */
export function getFileList(params) {
  return request.get('/file/list', { params })
}

/**
 * 获取我的文件
 */
export function getMyFiles(params) {
  return request.get('/file/my', { params })
}

/**
 * 获取公共文件
 */
export function getPublicFiles(params) {
  return request.get('/file/public', { params })
}

/**
 * 获取分享给我的文件
 */
export function getSharedFiles(params) {
  return request.get('/file/shared', { params })
}

/**
 * 分享文件给用户
 */
export function shareFile(data) {
  return request.post('/file/share', data)
}

/**
 * 创建分享链接
 */
export function createShareLink(data) {
  return request.post('/file/share/link', data)
}

/**
 * 通过分享码获取文件
 */
export function getFileByShareCode(shareCode, password) {
  return request.get(`/file/share/${shareCode}`, { params: { password } })
}

/**
 * 获取文件的分享记录
 */
export function getShareRecords(fileId) {
  return request.get(`/file/share/records/${fileId}`)
}

/**
 * 取消分享
 */
export function cancelShare(shareId) {
  return request.delete(`/file/share/${shareId}`)
}

/**
 * 设置文件权限
 */
export function setFilePermission(fileId, data) {
  return request.put(`/file/permission/${fileId}`, data)
}

/**
 * 检查文件权限
 */
export function checkFilePermission(fileId) {
  return request.get(`/file/permission/${fileId}`)
}

/**
 * 获取下载URL（带认证）
 */
export function getDownloadUrl(id, inline = false) {
  const userStore = useUserStore()
  const token = userStore.token
  const inlineParam = inline ? '&inline=true' : ''
  return `/api/file/download/${id}?token=${token}${inlineParam}`
}

/**
 * 获取预览URL（带认证，内联显示）
 */
export function getPreviewUrl(id) {
  return getDownloadUrl(id, true)
}

/**
 * 获取文件信息
 */
export function getFileInfo(id) {
  return request.get(`/file/${id}`)
}

/**
 * 获取文件版本历史
 */
export function getFileVersions(fileId) {
  return request.get(`/file/versions/${fileId}`)
}

/**
 * 预览文件
 */
export function getFilePreview(id) {
  return request.get(`/file/preview/${id}`)
}

/**
 * 回滚到指定版本
 */
export function rollbackFileVersion(fileId, version) {
  return request.post(`/file/rollback/${fileId}/${version}`)
}

// ==================== 文件夹管理 ====================

/**
 * 获取文件夹列表
 */
export function getFolderList(parentId) {
  return request.get('/folder/list', { params: { parentId } })
}

/**
 * 创建文件夹
 */
export function createFolder(data) {
  return request.post('/folder', data)
}

/**
 * 删除文件夹
 */
export function deleteFolder(id) {
  return request.delete(`/folder/${id}`)
}