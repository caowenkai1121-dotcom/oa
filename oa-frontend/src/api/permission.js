import request from '@/utils/request'

// 获取菜单树
export function getMenuTree() {
  return request({
    url: '/permission/tree',
    method: 'get'
  })
}

// 获取角色的权限ID列表
export function getPermissionIdsByRoleId(roleId) {
  return request({
    url: `/permission/role/${roleId}`,
    method: 'get'
  })
}
