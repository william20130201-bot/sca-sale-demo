/**
 * Axios 请求封装
 * - 请求拦截器：自动携带 Token，开启 NProgress 进度条
 * - 响应拦截器：关闭进度条，统一处理业务错误与 HTTP 错误
 */
import axios from 'axios'
import { Message, MessageBox } from 'element-ui'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken, removeToken } from './auth'

NProgress.configure({ showSpinner: false })

// 创建 axios 实例
const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API || '/',
  timeout: 10000,
  withCredentials: false
})

// ===================== 请求拦截器 =====================
service.interceptors.request.use(
  (config) => {
    NProgress.start()
    // 若存在 Token，则在请求头中携带
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  (error) => {
    NProgress.done()
    return Promise.reject(error)
  }
)

// ===================== 响应拦截器 =====================
service.interceptors.response.use(
  (response) => {
    NProgress.done()
    const res = response.data
    // 约定后端返回结构 { code:200, data:{...}, message:'...' }
    if (res.code !== 200) {
      // 401: Token 失效或未登录
      if (res.code === 401) {
        MessageBox.confirm('登录状态已过期，请重新登录', '系统提示', {
          confirmButtonText: '重新登录',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          removeToken()
          location.reload()
        })
      } else {
        Message({
          message: res.message || '请求异常',
          type: 'error',
          duration: 3000
        })
      }
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  (error) => {
    NProgress.done()
    let message = error.message
    if (error.response) {
      const status = error.response.status
      if (status === 401) {
        message = '登录已过期，请重新登录'
        removeToken()
        setTimeout(() => location.reload(), 1500)
      } else if (status === 403) {
        message = '没有权限访问该资源'
      } else if (status === 404) {
        message = '请求资源不存在'
      } else if (status >= 500) {
        message = '服务器内部错误'
      }
    } else if (error.message.includes('timeout')) {
      message = '请求超时，请稍后重试'
    }
    Message({ message, type: 'error', duration: 3000 })
    return Promise.reject(error)
  }
)

export default service
