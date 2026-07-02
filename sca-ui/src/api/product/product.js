/**
 * 商品管理接口
 */
import request from '@/utils/request'

// 商品分页列表
export function listProduct(query) {
  return request({
    url: '/product/list',
    method: 'get',
    params: query
  })
}

// 商品详情
export function getProduct(id) {
  return request({
    url: '/product/' + id,
    method: 'get'
  })
}

// 新增商品
export function addProduct(data) {
  return request({
    url: '/product',
    method: 'post',
    data
  })
}

// 修改商品
export function updateProduct(data) {
  return request({
    url: '/product',
    method: 'put',
    data
  })
}

// 删除商品
export function deleteProduct(id) {
  return request({
    url: '/product/' + id,
    method: 'delete'
  })
}

// 商品上架
export function publishProduct(id) {
  return request({
    url: '/product/publish/' + id,
    method: 'put'
  })
}

// 商品下架
export function unpublishProduct(id) {
  return request({
    url: '/product/unpublish/' + id,
    method: 'put'
  })
}
