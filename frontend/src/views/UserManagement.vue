<template>
  <div class="user-management-container">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <div class="header-left">
          <el-button icon="el-icon-arrow-left" @click="goBack">返回</el-button>
          <h2 class="page-title">用户管理</h2>
        </div>
        <div class="user-section">
          <el-avatar :size="36" class="avatar">
            {{ userInfo.nickname ? userInfo.nickname.charAt(0) : 'U' }}
          </el-avatar>
          <span class="username">{{ userInfo.nickname || userInfo.username }}</span>
        </div>
      </div>
    </header>

    <!-- 主要内容 -->
    <main class="main-content">
      <!-- 权限提示 -->
      <el-alert
        v-if="!isAdmin"
        title="您当前为普通用户，仅可查看用户列表，无法进行编辑操作"
        type="warning"
        show-icon
        :closable="false"
        class="permission-alert"
      />

      <!-- 用户列表卡片 -->
      <div class="users-card">
        <div class="card-header">
          <h3 class="card-title">
            <i class="el-icon-user"></i>
            用户列表
          </h3>
          <el-input
            v-model="searchKeyword"
            placeholder="搜索用户名或昵称"
            prefix-icon="el-icon-search"
            style="width: 250px"
            clearable
          />
        </div>

        <!-- 用户表格 -->
        <el-table
          v-loading="loading"
          :data="filteredUsers"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="nickname" label="昵称" width="120">
            <template slot-scope="{ row }">
              {{ row.nickname || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="email" label="邮箱" min-width="180">
            <template slot-scope="{ row }">
              {{ row.email || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="130">
            <template slot-scope="{ row }">
              {{ row.phone || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="role" label="角色" width="100">
            <template slot-scope="{ row }">
              <el-tag :type="row.role === 'admin' ? 'danger' : 'info'" size="small">
                {{ row.role === 'admin' ? '管理员' : '普通用户' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80">
            <template slot-scope="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="注册时间" width="160">
            <template slot-scope="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right" v-if="isAdmin">
            <template slot-scope="{ row }">
              <template v-if="row.id !== userInfo.userId">
                <el-button
                  type="text"
                  size="small"
                  @click="handleEditRole(row)"
                >
                  修改角色
                </el-button>
                <el-button
                  type="text"
                  size="small"
                  :style="{ color: row.status === 1 ? '#f56c6c' : '#67c23a' }"
                  @click="handleToggleStatus(row)"
                >
                  {{ row.status === 1 ? '禁用' : '启用' }}
                </el-button>
              </template>
              <span v-else class="self-tag">当前用户</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </main>

    <!-- 修改角色对话框 -->
    <el-dialog title="修改用户角色" :visible.sync="showRoleDialog" width="400px">
      <div class="role-dialog-content">
        <p class="role-user-info">
          用户：<strong>{{ currentEditUser.nickname || currentEditUser.username }}</strong>
        </p>
        <el-form label-width="80px">
          <el-form-item label="角色">
            <el-radio-group v-model="newRole">
              <el-radio label="admin">管理员</el-radio>
              <el-radio label="user">普通用户</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </div>
      <div slot="footer">
        <el-button @click="showRoleDialog = false">取消</el-button>
        <el-button type="primary" :loading="updating" @click="confirmUpdateRole">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAllUsers, updateUserRole, updateUserStatus } from '@/api/user'

export default {
  name: 'UserManagement',
  data() {
    return {
      userInfo: {},
      users: [],
      loading: false,
      searchKeyword: '',
      showRoleDialog: false,
      currentEditUser: {},
      newRole: '',
      updating: false
    }
  },
  computed: {
    isAdmin() {
      return this.userInfo.role === 'admin'
    },
    filteredUsers() {
      if (!this.searchKeyword) {
        return this.users
      }
      const keyword = this.searchKeyword.toLowerCase()
      return this.users.filter(user => {
        return (
          (user.username && user.username.toLowerCase().includes(keyword)) ||
          (user.nickname && user.nickname.toLowerCase().includes(keyword))
        )
      })
    }
  },
  created() {
    this.loadUserInfo()
    this.loadUsers()
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
      }
    },

    async loadUsers() {
      this.loading = true
      try {
        const res = await getAllUsers()
        this.users = res.data
      } catch (error) {
        console.error('加载用户列表失败:', error)
      } finally {
        this.loading = false
      }
    },

    handleEditRole(user) {
      this.currentEditUser = user
      this.newRole = user.role
      this.showRoleDialog = true
    },

    async confirmUpdateRole() {
      if (this.newRole === this.currentEditUser.role) {
        this.showRoleDialog = false
        return
      }

      this.updating = true
      try {
        await updateUserRole(this.currentEditUser.id, this.newRole)
        this.$message.success('角色更新成功')
        this.showRoleDialog = false
        this.loadUsers()
      } catch (error) {
        console.error('更新角色失败:', error)
      } finally {
        this.updating = false
      }
    },

    async handleToggleStatus(user) {
      const newStatus = user.status === 1 ? 0 : 1
      const action = newStatus === 0 ? '禁用' : '启用'

      try {
        await this.$confirm(
          `确定要${action}用户"${user.nickname || user.username}"吗？`,
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        await updateUserStatus(user.id, newStatus)
        this.$message.success(`${action}成功`)
        this.loadUsers()
      } catch (e) {
        // 取消操作
      }
    },

    formatTime(time) {
      if (!time) return '-'
      return new Date(time).toLocaleString('zh-CN')
    },

    goBack() {
      this.$router.push('/home')
    }
  }
}
</script>

<style scoped>
.user-management-container {
  min-height: 100vh;
  background: #f5f7fa;
}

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

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 10px;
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

.main-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

.permission-alert {
  margin-bottom: 24px;
}

.users-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-title i {
  color: #667eea;
}

.self-tag {
  color: #999;
  font-size: 12px;
}

.role-dialog-content {
  padding: 10px 0;
}

.role-user-info {
  margin-bottom: 20px;
  color: #666;
}

.role-user-info strong {
  color: #333;
}

/* 表格样式优化 */
.users-card >>> .el-table th {
  background: #fafafa;
  font-weight: 600;
  color: #333;
}

.users-card >>> .el-table td {
  padding: 12px 0;
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 16px;
  }

  .main-content {
    padding: 16px;
  }

  .users-card {
    padding: 16px;
  }

  .card-header {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }

  .card-header .el-input {
    width: 100% !important;
  }
}
</style>
