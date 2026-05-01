import request from '@/utils/request'

// 获取部门树
export function getDeptTree() {
  return request({
    url: '/dept/tree',
    method: 'get'
  })
}

// 获取部门详情
export function getDeptById(id) {
  return request({
    url: `/dept/${id}`,
    method: 'get'
  })
}

// 新增部门
export function addDept(data) {
  return request({
    url: '/dept',
    method: 'post',
    data
  })
}

// 更新部门
export function updateDept(data) {
  return request({
    url: '/dept',
    method: 'put',
    data
  })
}

// 删除部门
export function deleteDept(id) {
  return request({
    url: `/dept/${id}`,
    method: 'delete'
  })
}

// 更新部门状态
export function updateDeptStatus(id, status) {
  return request({
    url: `/dept/status/${id}`,
    method: 'put',
    params: { status }
  })
}

// 获取部门列表（扁平列表）
export function getDeptList(params) {
  return request({
    url: '/dept/list',
    method: 'get',
    params
  })
}
