<template>
  <!-- 首页/工作台 -->
  <div class="app-container dashboard">
    <!-- 欢迎卡片 -->
    <el-card class="welcome-card" shadow="hover">
      <div class="welcome">
        <el-avatar :size="60" :src="avatar || defaultAvatar"></el-avatar>
        <div class="welcome-text">
          <h2>欢迎回来，{{ nickName || userName || '管理员' }}</h2>
          <p>欢迎使用 SCA 商城后台管理系统，祝您工作愉快！</p>
        </div>
      </div>
    </el-card>

    <!-- 数据统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="(item, index) in statList" :key="index">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <i :class="item.icon" :style="{ color: item.color, fontSize: '40px' }"></i>
            <div class="stat-info">
              <div class="stat-value">{{ item.value }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷入口 -->
    <el-card shadow="never" class="shortcut-card">
      <div slot="header">快捷入口</div>
      <el-row :gutter="16">
        <el-col :span="6" v-for="(shortcut, index) in shortcuts" :key="index">
          <div class="shortcut-item" @click="$router.push(shortcut.path)">
            <i :class="shortcut.icon" :style="{ color: shortcut.color }"></i>
            <span>{{ shortcut.label }}</span>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Dashboard',
  data() {
    return {
      defaultAvatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      statList: [
        { label: '商品总数', value: '128', icon: 'el-icon-goods', color: '#409EFF' },
        { label: '今日订单', value: '36', icon: 'el-icon-s-order', color: '#67C23A' },
        { label: '库存预警', value: '5', icon: 'el-icon-warning', color: '#E6A23C' },
        { label: '用户总数', value: '1,024', icon: 'el-icon-user', color: '#F56C6C' }
      ],
      shortcuts: [
        { label: '商品管理', path: '/product/index', icon: 'el-icon-goods', color: '#409EFF' },
        { label: '库存查询', path: '/inventory/index', icon: 'el-icon-box', color: '#67C23A' },
        { label: '用户管理', path: '/system/user', icon: 'el-icon-user', color: '#E6A23C' },
        { label: '入库记录', path: '/inventory/in', icon: 'el-icon-download', color: '#F56C6C' }
      ]
    }
  },
  computed: {
    ...mapGetters(['userName', 'nickName', 'avatar'])
  }
}
</script>

<style scoped>
.welcome-card {
  margin-bottom: 16px;
}
.welcome {
  display: flex;
  align-items: center;
}
.welcome-text {
  margin-left: 16px;
}
.welcome-text h2 {
  margin: 0 0 8px;
  font-size: 20px;
  color: #303133;
}
.welcome-text p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}
.stat-row {
  margin-bottom: 16px;
}
.stat-card {
  margin-bottom: 16px;
}
.stat-content {
  display: flex;
  align-items: center;
}
.stat-info {
  margin-left: 16px;
}
.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}
.shortcut-card {
  margin-bottom: 16px;
}
.shortcut-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px;
  cursor: pointer;
  border-radius: 4px;
  transition: background-color 0.3s;
}
.shortcut-item:hover {
  background-color: #f5f7fa;
}
.shortcut-item i {
  font-size: 36px;
  margin-bottom: 8px;
}
.shortcut-item span {
  font-size: 14px;
  color: #606266;
}
</style>
