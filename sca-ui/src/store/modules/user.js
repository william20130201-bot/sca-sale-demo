/**
 * 用户状态模块
 * - state: userId/userName/nickName/avatar/roles/permissions/token
 * - actions: login / getInfo / logout / resetToken
 */
import { login, getInfo, logout } from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'

const state = {
  token: getToken(),
  userId: '',
  userName: '',
  nickName: '',
  avatar: '',
  roles: [],
  permissions: []
}

const mutations = {
  SET_TOKEN: (state, token) => {
    state.token = token
  },
  SET_USER_INFO: (state, info) => {
    state.userId = info.userId
    state.userName = info.userName
    state.nickName = info.nickName
    state.avatar = info.avatar
    state.roles = info.roles || []
    state.permissions = info.permissions || []
  },
  RESET_STATE: (state) => {
    state.token = ''
    state.userId = ''
    state.userName = ''
    state.nickName = ''
    state.avatar = ''
    state.roles = []
    state.permissions = []
  }
}

const actions = {
  // 登录
  login({ commit }, userInfo) {
    const { username, password } = userInfo
    return new Promise((resolve, reject) => {
      login({ username: username.trim(), password })
        .then((response) => {
          const { data } = response
          const token = data.token
          commit('SET_TOKEN', token)
          setToken(token)
          resolve()
        })
        .catch((error) => {
          reject(error)
        })
    })
  },

  // 获取用户信息
  getInfo({ commit, state }) {
    return new Promise((resolve, reject) => {
      getInfo()
        .then((response) => {
          const { data } = response
          if (!data) {
            reject(new Error('获取用户信息失败，请重新登录'))
            return
          }
          commit('SET_USER_INFO', data)
          resolve(data)
        })
        .catch((error) => {
          reject(error)
        })
    })
  },

  // 退出登录
  logout({ commit, state }) {
    return new Promise((resolve, reject) => {
      logout()
        .then(() => {
          commit('RESET_STATE')
          removeToken()
          resolve()
        })
        .catch((error) => {
          reject(error)
        })
    })
  },

  // 重置 Token（拉取用户信息失败时调用）
  resetToken({ commit }) {
    return new Promise((resolve) => {
      commit('RESET_STATE')
      removeToken()
      resolve()
    })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
