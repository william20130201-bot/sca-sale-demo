/**
 * vue-cli 配置文件
 * - 配置前端服务端口为 80
 * - 配置后端 API 代理：/auth、/system、/product、/inventory 统一转发到网关 8000
 */
const path = require('path')

module.exports = {
  // 部署应用包时的基本 URL
  publicPath: '/',
  // 生产环境构建输出目录
  outputDir: 'dist',
  // 静态资源目录
  assetsDir: 'static',
  lintOnSave: false,
  // 开发服务器配置
  devServer: {
    host: '0.0.0.0',
    port: 80,
    open: true,
    overlay: {
      warnings: false,
      errors: true
    },
    // 代理配置：将后端接口统一代理到网关地址
    proxy: {
      '/auth': {
        target: 'http://localhost:8000',
        changeOrigin: true
      },
      '/system': {
        target: 'http://localhost:8000',
        changeOrigin: true
      },
      '/product': {
        target: 'http://localhost:8000',
        changeOrigin: true
      },
      '/inventory': {
        target: 'http://localhost:8000',
        changeOrigin: true
      }
    }
  },
  configureWebpack: {
    name: 'SCA 商城后台',
    resolve: {
      alias: {
        '@': path.resolve(__dirname, 'src')
      }
    }
  }
}
