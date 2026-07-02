<template>
  <!-- 主布局：经典后台管理布局（侧边栏 + 顶部导航 + 内容区） -->
  <el-container class="main-layout">
    <!-- 侧边栏 -->
    <el-aside :width="sidebar.opened ? '210px' : '64px'" class="sidebar">
      <div class="logo">
        <span v-if="sidebar.opened">SCA 商城后台</span>
        <span v-else>SCA</span>
      </div>
      <!-- 菜单：根据路由配置生成 -->
      <el-menu
        :default-active="activeMenu"
        :collapse="!sidebar.opened"
        :unique-opened="true"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <template v-for="route in menuRoutes">
          <!-- 含子菜单的父级 -->
          <el-submenu
            v-if="route.children && route.children.length > 1"
            :key="route.path"
            :index="route.path"
          >
            <template slot="title">
              <i :class="route.meta && route.meta.icon"></i>
              <span>{{ route.meta && route.meta.title }}</span>
            </template>
            <el-menu-item
              v-for="child in route.children"
              :key="child.path"
              :index="resolvePath(route.path, child.path)"
            >
              <i :class="child.meta && child.meta.icon"></i>
              <span slot="title">{{ child.meta && child.meta.title }}</span>
            </el-menu-item>
          </el-submenu>
          <!-- 单一子菜单 -->
          <el-menu-item
            v-else-if="route.children && route.children.length === 1"
            :key="route.path"
            :index="resolvePath(route.path, route.children[0].path)"
          >
            <i :class="route.children[0].meta && route.children[0].meta.icon"></i>
            <span slot="title">{{ route.children[0].meta && route.children[0].meta.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container class="main-container">
      <!-- 顶部导航 -->
      <el-header class="navbar" height="50px">
        <div class="left">
          <!-- 折叠按钮 -->
          <i class="toggle-icon" :class="sidebar.opened ? 'el-icon-s-fold' : 'el-icon-s-unfold'" @click="toggleSidebar"></i>
          <!-- 面包屑 -->
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="right">
          <!-- 用户下拉菜单 -->
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="30" :src="avatar || defaultAvatar" class="avatar"></el-avatar>
              <span class="name">{{ nickName || userName || '用户' }}</span>
              <i class="el-icon-arrow-down"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="home">首页</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { constantRoutes } from '@/router'
import { mapGetters } from 'vuex'

export default {
  name: 'MainLayout',
  data() {
    return {
      // 默认头像
      defaultAvatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
    }
  },
  computed: {
    ...mapGetters(['userName', 'nickName', 'avatar', 'sidebar']),
    // 过滤出可显示的菜单路由（hidden 不显示）
    menuRoutes() {
      return constantRoutes.filter(
        (r) => !r.hidden && r.children && r.children.length
      )
    },
    // 当前激活菜单
    activeMenu() {
      return this.$route.path
    },
    // 当前页面标题
    currentTitle() {
      return this.$route.meta && this.$route.meta.title
    }
  },
  methods: {
    // 拼接菜单路径
    resolvePath(parent, child) {
      if (child.startsWith('/')) return child
      return (parent.endsWith('/') ? parent : parent + '/') + child
    },
    // 切换侧边栏
    toggleSidebar() {
      this.$store.dispatch('app/toggleSideBar')
    },
    // 下拉菜单命令
    handleCommand(command) {
      if (command === 'home') {
        this.$router.push('/')
      } else if (command === 'logout') {
        this.$confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(async () => {
          await this.$store.dispatch('user/logout')
          this.$router.push(`/login?redirect=${this.$route.fullPath}`)
        })
      }
    }
  }
}
</script>

<style scoped>
.main-layout {
  height: 100%;
}
.sidebar {
  background-color: #304156;
  transition: width 0.28s;
  overflow: hidden;
}
.logo {
  height: 50px;
  line-height: 50px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  background-color: #2b3a4d;
  overflow: hidden;
  white-space: nowrap;
}
.sidebar .el-menu {
  border-right: none;
}
.main-container {
  height: 100%;
}
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  padding: 0 16px;
}
.navbar .left {
  display: flex;
  align-items: center;
}
.toggle-icon {
  font-size: 20px;
  cursor: pointer;
  margin-right: 16px;
  color: #5a5e66;
}
.breadcrumb {
  line-height: 50px;
}
.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}
.user-info .avatar {
  margin-right: 8px;
}
.user-info .name {
  font-size: 14px;
  color: #303133;
}
.app-main {
  background-color: #f0f2f5;
  padding: 16px;
  overflow-y: auto;
}
/* 路由切换动画 */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}
.fade-transform-enter {
  opacity: 0;
  transform: translateX(-20px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}
</style>
