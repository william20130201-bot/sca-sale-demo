/**
 * 全局 getters
 */
const getters = {
  userId: (state) => state.user.userId,
  userName: (state) => state.user.userName,
  nickName: (state) => state.user.nickName,
  avatar: (state) => state.user.avatar,
  roles: (state) => state.user.roles,
  permissions: (state) => state.user.permissions,
  sidebar: (state) => state.app.sidebar
}

export default getters
