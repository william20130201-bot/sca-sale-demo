/**
 * Token 工具：基于 js-cookie 实现 Token 的存取删
 * Token 的 key 统一为 'Admin-Token'
 */
import Cookies from 'js-cookie'

const TokenKey = 'Admin-Token'

// 获取 Token
export function getToken() {
  return Cookies.get(TokenKey)
}

// 设置 Token，默认有效期 1 天
export function setToken(token) {
  return Cookies.set(TokenKey, token, { expires: 1 })
}

// 删除 Token
export function removeToken() {
  return Cookies.remove(TokenKey)
}
