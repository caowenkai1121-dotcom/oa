import request from '@/utils/request'

// 分页查询角色
export function getRolePage(params) {
  return request({
    url: '/role/page',
    method: 'get',
    params
  })
}

// 获取所有角色
export function getRoleList() {
  return request({
    url: '/role/list',
    method: 'get'
  })
}

// 获取角色详情
export function getRoleById(id) {
  return request({
    url: `/role/${id}`,
    method: 'get'
  })
}

// 新增角色
export function addRole(data) {
  return request({
    url: '/role',
    method: 'post',
    data
  })
}

// 更新角色
export function updateRole(data) {
  return request({
    url: '/role',
    method: 'put',
    data
  })
}

// 删除角色
export function deleteRole(id) {
  return request({
    url: `/role/${id}`,
    method: 'delete'
  })
}

// 更新角色状态
export function updateRoleStatus(id, status) {
  return request({
    url: `/role/status/${id}`,
    method: 'put',
    params: { status }
  })
}
