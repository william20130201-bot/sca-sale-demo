/**
 * 出入库日志接口
 */
import request from '@/utils/request'

// 入库日志列表
export function listInLog(query) {
  return request({
    url: '/inventory/log/in',
    method: 'get',
    params: query
  })
}

// 出库日志列表
export function listOutLog(query) {
  return request({
    url: '/inventory/log/out',
    method: 'get',
    params: query
  })
}
