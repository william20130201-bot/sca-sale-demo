/**
 * 应用状态模块
 * - sidebar: 侧边栏开关状态
 */
const state = {
  sidebar: {
    opened: true
  }
}

const mutations = {
  // 切换侧边栏
  TOGGLE_SIDEBAR: (state) => {
    state.sidebar.opened = !state.sidebar.opened
  }
}

const actions = {
  toggleSideBar({ commit }) {
    commit('TOGGLE_SIDEBAR')
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
