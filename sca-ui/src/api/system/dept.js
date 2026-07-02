/**
 * 部门管理接口
 */
import request from '@/utils/request'

// 部门树形列表
export function deptTreeList() {
  return request({
    url: '/system/dept/treelist',
    method: 'get'
  })
}

// 新增部门
export function addDept(data) {
  return request({
    url: '/system/dept',
    method: 'post',
    data
  })
}

// 修改部门
export function updateDept(data) {
  return request({
    url: '/system/dept',
    method: 'put',
    data
  })
}

// 删除部门
export function deleteDept(id) {
  return request({
    url: '/system/dept/' + id,
    method: 'delete'
  })
}
