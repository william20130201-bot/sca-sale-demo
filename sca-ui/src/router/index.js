/**
 * 路由配置 + 全局前置守卫
 * - 静态路由：登录页、404、主布局及其子页面
 * - 权限守卫：未登录跳转 /login，已登录访问 /login 跳转首页
 */
import Vue from 'vue'
import VueRouter from 'vue-router'
import { getToken } from '@/utils/auth'
import store from '@/store'

Vue.use(VueRouter)

/**
 * 路由 meta 说明：
 * - title:    页面标题（用于导航/标签）
 * - icon:     菜单图标（Element UI 图标类名）
 * - requiresAuth: 是否需要登录
 */
export const constantRoutes = [
  {
    path: '/login',
    component: () => import('@/views/login/Index.vue'),
    hidden: true
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/index.vue'),
        meta: { title: '工作台', icon: 'el-icon-s-home', requiresAuth: true }
      }
    ]
  },
  {
    path: '/system',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/system/user',
    meta: { title: '系统管理', icon: 'el-icon-setting' },
    children: [
      {
        path: 'user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'el-icon-user', requiresAuth: true }
      },
      {
        path: 'role',
        name: 'SystemRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'el-icon-s-custom', requiresAuth: true }
      },
      {
        path: 'menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理', icon: 'el-icon-menu', requiresAuth: true }
      },
      {
        path: 'dept',
        name: 'SystemDept',
        component: () => import('@/views/system/dept/index.vue'),
        meta: { title: '部门管理', icon: 'el-icon-office-building', requiresAuth: true }
      }
    ]
  },
  {
    path: '/product',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/product/index',
    meta: { title: '商品管理', icon: 'el-icon-goods' },
    children: [
      {
        path: 'index',
        name: 'ProductList',
        component: () => import('@/views/product/index.vue'),
        meta: { title: '商品列表', icon: 'el-icon-goods', requiresAuth: true }
      },
      {
        path: 'category',
        name: 'ProductCategory',
        component: () => import('@/views/product/category.vue'),
        meta: { title: '商品分类', icon: 'el-icon-files', requiresAuth: true }
      }
    ]
  },
  {
    path: '/inventory',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/inventory/index',
    meta: { title: '库存管理', icon: 'el-icon-box' },
    children: [
      {
        path: 'index',
        name: 'InventoryList',
        component: () => import('@/views/inventory/index.vue'),
        meta: { title: '库存查询', icon: 'el-icon-box', requiresAuth: true }
      },
      {
        path: 'in',
        name: 'InventoryIn',
        component: () => import('@/views/inventory/in.vue'),
        meta: { title: '入库记录', icon: 'el-icon-download', requiresAuth: true }
      },
      {
        path: 'out',
        name: 'InventoryOut',
        component: () => import('@/views/inventory/out.vue'),
        meta: { title: '出库记录', icon: 'el-icon-upload2', requiresAuth: true }
      }
    ]
  },
  {
    path: '/404',
    component: () => import('@/views/404.vue'),
    hidden: true
  },
  { path: '*', redirect: '/404', hidden: true }
]

const router = new VueRouter({
  mode: 'hash',
  scrollBehavior: () => ({ y: 0 }),
  routes: constantRoutes
})

// 全局前置守卫：登录态校验
const whiteList = ['/login', '/404'] // 免登录白名单

router.beforeEach(async (to, from, next) => {
  const hasToken = getToken()
  if (hasToken) {
    if (to.path === '/login') {
      // 已登录则跳转首页
      next({ path: '/' })
    } else {
      // 若未获取用户信息，则拉取
      const hasUserInfo = store.getters.userId
      if (!hasUserInfo) {
        try {
          await store.dispatch('user/getInfo')
          next()
        } catch (error) {
          // 拉取用户信息失败，清除 Token 并跳转登录
          await store.dispatch('user/resetToken')
          next(`/login?redirect=${to.path}`)
        }
      } else {
        next()
      }
    }
  } else {
    // 白名单直接放行
    if (whiteList.indexOf(to.path) !== -1) {
      next()
    } else {
      next(`/login?redirect=${to.path}`)
    }
  }
})

export default router
