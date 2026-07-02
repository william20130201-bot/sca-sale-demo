/**
 * 库存管理接口
 */
import request from '@/utils/request'

// 库存分页列表
export function listInventory(query) {
  return request({
    url: '/inventory/list',
    method: 'get',
    params: query
  })
}

// 按商品查询库存
export function getInventoryByProduct(productId) {
  return request({
    url: '/inventory/product/' + productId,
    method: 'get'
  })
}

// 入库
export function stockIn(data) {
  return request({
    url: '/inventory/in',
    method: 'post',
    data
  })
}

// 出库
export function stockOut(data) {
  return request({
    url: '/inventory/out',
    method: 'post',
    data
  })
}
