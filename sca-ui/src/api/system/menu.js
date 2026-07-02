/**
 * 菜单管理接口
 */
import request from '@/utils/request'

// 菜单树形列表
export function menuTreeList() {
  return request({
    url: '/system/menu/treelist',
    method: 'get'
  })
}

// 新增菜单
export function addMenu(data) {
  return request({
    url: '/system/menu',
    method: 'post',
    data
  })
}

// 修改菜单
export function updateMenu(data) {
  return request({
    url: '/system/menu',
    method: 'put',
    data
  })
}

// 删除菜单
export function deleteMenu(id) {
  return request({
    url: '/system/menu/' + id,
    method: 'delete'
  })
}
