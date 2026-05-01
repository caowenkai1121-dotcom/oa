import request from '@/utils/request'

// 分页查询用户
export function getUserPage(params) {
  return request({
    url: '/user/page',
    method: 'get',
    params
  })
}

// 获取用户详情
export function getUserById(id) {
  return request({
    url: `/user/${id}`,
    method: 'get'
  })
}

// 新增用户
export function addUser(data) {
  return request({
    url: '/user',
    method: 'post',
    data
  })
}

// 更新用户
export function updateUser(data) {
  return request({
    url: '/user',
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(id) {
  return request({
    url: `/user/${id}`,
    method: 'delete'
  })
}

// 重置密码
export function resetPassword(id) {
  return request({
    url: `/user/reset-password/${id}`,
    method: 'put'
  })
}

// 分配角色
export function assignRole(data) {
  return request({
    url: '/user/assign-role',
    method: 'post',
    data
  })
}

// 更新用户状态
export function updateUserStatus(id, status) {
  return request({
    url: `/user/status/${id}`,
    method: 'put',
    params: { status }
  })
}

// 获取用户信息（别名，用于员工详情页）
export function getUserInfo(id) {
  return request({
    url: `/user/${id}`,
    method: 'get'
  })
}

// 获取用户列表（不分页）
export function getUserList() {
  return request({
    url: '/user/list',
    method: 'get'
  })
}

// 导出用户
export function exportUsers(params) {
  return request({
    url: '/user/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
