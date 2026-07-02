/**
 * 应用入口文件
 * - 注册 Vue 实例
 * - 引入 Element UI、路由、Vuex、全局样式
 */
import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'

// Element UI
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'

// 全局样式
import './styles/index.scss'

// 关闭生产环境提示
Vue.config.productionTip = false

// 注册 Element UI
Vue.use(ElementUI, { size: 'small' })

new Vue({
  router,
  store,
  render: (h) => h(App)
}).$mount('#app')
