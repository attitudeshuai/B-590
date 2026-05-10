<template>
  <div class="home-container">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <div class="logo-section">
          <div class="logo">
            <i class="el-icon-s-platform"></i>
          </div>
          <span class="brand">管理系统</span>
        </div>

        <div class="user-section">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="36" class="avatar">
                {{ userInfo.nickname ? userInfo.nickname.charAt(0) : 'U' }}
              </el-avatar>
              <span class="username">{{ userInfo.nickname || userInfo.username }}</span>
              <i class="el-icon-arrow-down"></i>
            </div>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item icon="el-icon-user" command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item icon="el-icon-s-custom" command="users">用户管理</el-dropdown-item>
              <el-dropdown-item icon="el-icon-document-copy" command="auditLogs">操作审计</el-dropdown-item>
              <el-dropdown-item divided icon="el-icon-switch-button" command="logout">
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 主要内容 -->
    <main class="main-content">
      <!-- 欢迎区域 -->
      <section class="welcome-section">
        <div class="welcome-text">
          <h1>欢迎回来，{{ userInfo.nickname || userInfo.username }}！</h1>
          <p>{{ currentTime }}</p>
        </div>
        <div class="welcome-decoration">
          <img src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 200 150'%3E%3Cdefs%3E%3ClinearGradient id='g1' x1='0%25' y1='0%25' x2='100%25' y2='100%25'%3E%3Cstop offset='0%25' stop-color='%23667eea'/%3E%3Cstop offset='100%25' stop-color='%23764ba2'/%3E%3C/linearGradient%3E%3C/defs%3E%3Crect x='20' y='30' width='160' height='100' rx='10' fill='url(%23g1)' opacity='0.1'/%3E%3Ccircle cx='60' cy='80' r='25' fill='url(%23g1)' opacity='0.2'/%3E%3Crect x='100' y='50' width='60' height='40' rx='5' fill='url(%23g1)' opacity='0.3'/%3E%3C/svg%3E" alt="decoration">
        </div>
      </section>

      <!-- 统计卡片 -->
      <section class="stats-section">
        <div class="stats-grid">
          <div class="stat-card" v-for="(stat, index) in stats" :key="index">
            <div class="stat-icon" :style="{ background: stat.gradient }">
              <i :class="stat.icon"></i>
            </div>
            <div class="stat-info">
              <h3 class="stat-value">{{ stat.value }}</h3>
              <p class="stat-label">{{ stat.label }}</p>
            </div>
            <div class="stat-trend" :class="stat.trend > 0 ? 'up' : 'down'">
              <i :class="stat.trend > 0 ? 'el-icon-top' : 'el-icon-bottom'"></i>
              {{ Math.abs(stat.trend) }}%
            </div>
          </div>
        </div>
      </section>

      <!-- 功能区域 -->
      <section class="features-section">
        <h2 class="section-title">快捷功能</h2>
        <div class="features-grid">
          <div
            class="feature-card"
            v-for="(feature, index) in features"
            :key="index"
            @click="handleFeatureClick(feature)"
          >
            <div class="feature-icon" :style="{ background: feature.gradient }">
              <i :class="feature.icon"></i>
            </div>
            <h3 class="feature-title">{{ feature.title }}</h3>
            <p class="feature-desc">{{ feature.desc }}</p>
          </div>
        </div>
      </section>

      <!-- 系统信息 -->
      <section class="info-section">
        <div class="info-grid">
          <div class="info-card">
            <h3 class="info-title">
              <i class="el-icon-info"></i>
              系统信息
            </h3>
            <div class="info-list">
              <div class="info-item">
                <span class="info-label">系统版本</span>
                <span class="info-value">v1.0.0</span>
              </div>
              <div class="info-item">
                <span class="info-label">当前用户</span>
                <span class="info-value">{{ userInfo.username }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">用户角色</span>
                <el-tag size="small" :type="userInfo.role === 'admin' ? 'danger' : ''">
                  {{ userInfo.role === 'admin' ? '管理员' : '普通用户' }}
                </el-tag>
              </div>
              <div class="info-item">
                <span class="info-label">安全加密</span>
                <el-tag size="small" type="success">国密SM2/SM4</el-tag>
              </div>
            </div>
          </div>

          <div class="info-card">
            <h3 class="info-title">
              <i class="el-icon-bell"></i>
              系统公告
            </h3>
            <div class="notice-list">
              <div class="notice-item" v-for="(notice, index) in notices" :key="index">
                <span class="notice-dot"></span>
                <span class="notice-text">{{ notice.text }}</span>
                <span class="notice-time">{{ notice.time }}</span>
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>

    <!-- 页脚 -->
    <footer class="footer">
      <p>© 2024 管理系统 · 保留所有权利</p>
    </footer>
  </div>
</template>

<script>
import { logout } from '@/api'

export default {
  name: 'Home',
  data() {
    return {
      userInfo: {},
      currentTime: '',
      stats: [
        {
          icon: 'el-icon-user',
          label: '用户总数',
          value: '1,234',
          trend: 12,
          gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
        },
        {
          icon: 'el-icon-document',
          label: '文档数量',
          value: '856',
          trend: 8,
          gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
        },
        {
          icon: 'el-icon-s-data',
          label: '今日访问',
          value: '2,456',
          trend: -3,
          gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
        },
        {
          icon: 'el-icon-s-order',
          label: '待处理事项',
          value: '23',
          trend: 5,
          gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
        }
      ],
      features: [
        {
          icon: 'el-icon-user-solid',
          title: '用户管理',
          desc: '管理系统用户账号',
          gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
          route: '/users'
        },
        {
          icon: 'el-icon-user',
          title: '个人中心',
          desc: '管理个人信息',
          gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
          route: '/profile'
        },
        {
          icon: 'el-icon-s-data',
          title: '数据统计',
          desc: '查看统计报表',
          gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
          route: '/users'
        },
        {
          icon: 'el-icon-document-copy',
          title: '日志管理',
          desc: '查看操作日志',
          gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
          route: '/audit-logs'
        },
        {
          icon: 'el-icon-s-claim',
          title: '权限管理',
          desc: '配置角色权限',
          gradient: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
          route: '/users'
        },
        {
          icon: 'el-icon-s-help',
          title: '帮助中心',
          desc: '查看使用帮助',
          gradient: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)',
          route: '/profile'
        }
      ],
      notices: [
        { text: '系统已更新至最新版本 v1.0.0', time: '今天' },
        { text: '新增国密加密功能，保障数据安全', time: '昨天' },
        { text: '欢迎使用管理系统', time: '3天前' }
      ]
    }
  },
  created() {
    this.loadUserInfo()
    this.updateTime()
    setInterval(this.updateTime, 1000)
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
      }
    },

    updateTime() {
      const now = new Date()
      const options = {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        weekday: 'long',
        hour: '2-digit',
        minute: '2-digit'
      }
      this.currentTime = now.toLocaleDateString('zh-CN', options)
    },

    handleCommand(command) {
      if (command === 'logout') {
        this.handleLogout()
      } else if (command === 'profile') {
        this.$router.push('/profile')
      } else if (command === 'users') {
        this.$router.push('/users')
      } else if (command === 'auditLogs') {
        this.$router.push('/audit-logs')
      }
    },

    async handleLogout() {
      try {
        await this.$confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        await logout()
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        this.$message.success('已退出登录')
        this.$router.push('/login')
      } catch (e) {
        // 取消操作
      }
    },

    handleFeatureClick(feature) {
      if (feature.route) {
        this.$router.push(feature.route)
      } else {
        this.$message.info(`功能"${feature.title}"正在开发中`)
      }
    }
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
}

/* 顶部导航 */
.header {
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.logo i {
  font-size: 22px;
  color: #fff;
}

.brand {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 8px;
  transition: background 0.3s;
}

.user-info:hover {
  background: #f5f7fa;
}

.avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-weight: 500;
}

.username {
  font-size: 14px;
  color: #333;
}

/* 主要内容 */
.main-content {
  flex: 1;
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
  width: 100%;
  box-sizing: border-box;
}

/* 欢迎区域 */
.welcome-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 32px;
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  overflow: hidden;
  position: relative;
}

.welcome-text h1 {
  font-size: 28px;
  margin: 0 0 8px;
  font-weight: 600;
}

.welcome-text p {
  margin: 0;
  opacity: 0.9;
  font-size: 14px;
}

.welcome-decoration {
  position: absolute;
  right: 32px;
  opacity: 0.3;
}

.welcome-decoration img {
  width: 200px;
  height: auto;
}

/* 统计卡片 */
.stats-section {
  margin-bottom: 24px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-shrink: 0;
}

.stat-icon i {
  font-size: 26px;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0 0 4px;
}

.stat-label {
  font-size: 13px;
  color: #999;
  margin: 0;
}

.stat-trend {
  font-size: 13px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 2px;
}

.stat-trend.up {
  color: #52c41a;
}

.stat-trend.down {
  color: #ff4d4f;
}

/* 功能区域 */
.features-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
}

.feature-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.feature-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0 auto 14px;
}

.feature-icon i {
  font-size: 24px;
  color: #fff;
}

.feature-title {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin: 0 0 6px;
}

.feature-desc {
  font-size: 12px;
  color: #999;
  margin: 0;
}

/* 信息区域 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.info-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.info-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-title i {
  color: #667eea;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 14px;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  padding-bottom: 0;
  border-bottom: none;
}

.info-label {
  color: #666;
  font-size: 14px;
}

.info-value {
  color: #333;
  font-size: 14px;
  font-weight: 500;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.notice-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.notice-dot {
  width: 6px;
  height: 6px;
  background: #667eea;
  border-radius: 50%;
  flex-shrink: 0;
}

.notice-text {
  flex: 1;
  font-size: 14px;
  color: #333;
}

.notice-time {
  font-size: 12px;
  color: #999;
}

/* 页脚 */
.footer {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 13px;
}

.footer p {
  margin: 0;
}

/* 响应式 */
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .features-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 16px;
  }

  .main-content {
    padding: 16px;
  }

  .welcome-section {
    padding: 24px;
  }

  .welcome-text h1 {
    font-size: 22px;
  }

  .welcome-decoration {
    display: none;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .brand {
    display: none;
  }
}

@media (max-width: 480px) {
  .features-grid {
    grid-template-columns: 1fr;
  }
}
</style>
