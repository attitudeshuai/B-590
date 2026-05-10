<template>
  <div class="profile-container">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <div class="header-left">
          <el-button icon="el-icon-arrow-left" @click="goBack">返回</el-button>
          <h2 class="page-title">个人中心</h2>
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
      <div class="profile-card">
        <!-- 头像区域 -->
        <div class="avatar-section">
          <el-avatar :size="100" class="large-avatar">
            {{ profile.nickname ? profile.nickname.charAt(0) : 'U' }}
          </el-avatar>
          <div class="user-meta">
            <h2 class="user-name">{{ profile.nickname || profile.username }}</h2>
            <el-tag :type="profile.role === 'admin' ? 'danger' : 'info'" size="medium">
              {{ profile.role === 'admin' ? '管理员' : '普通用户' }}
            </el-tag>
          </div>
        </div>

        <!-- 表单区域 -->
        <el-form
          ref="profileForm"
          :model="editForm"
          :rules="rules"
          label-width="100px"
          class="profile-form"
        >
          <el-form-item label="用户名">
            <el-input v-model="profile.username" disabled />
          </el-form-item>

          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input v-model="editForm.email" placeholder="请输入邮箱" />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input v-model="editForm.phone" placeholder="请输入手机号" />
          </el-form-item>

          <el-form-item label="注册时间">
            <el-input :value="formatTime(profile.createTime)" disabled />
          </el-form-item>

          <el-form-item label="最后登录">
            <el-input :value="formatTime(profile.lastLoginTime)" disabled />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="saving" @click="handleSave">
              保存修改
            </el-button>
            <el-button @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 账号安全 -->
      <div class="security-card">
        <h3 class="card-title">
          <i class="el-icon-lock"></i>
          账号安全
        </h3>
        <div class="security-item">
          <div class="security-info">
            <span class="security-label">登录密码</span>
            <span class="security-desc">定期修改密码可以保护账号安全</span>
          </div>
          <el-button size="small" @click="showPasswordDialog = true">修改密码</el-button>
        </div>
        <div class="security-item">
          <div class="security-info">
            <span class="security-label">账号状态</span>
            <span class="security-desc">当前账号状态正常</span>
          </div>
          <el-tag :type="profile.status === 1 ? 'success' : 'danger'">
            {{ profile.status === 1 ? '正常' : '已禁用' }}
          </el-tag>
        </div>
      </div>
    </main>

    <!-- 修改密码对话框 -->
    <el-dialog title="修改密码" :visible.sync="showPasswordDialog" width="400px">
      <el-form ref="passwordForm" :model="passwordForm" :rules="passwordRules" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getProfile, updateProfile } from '@/api/user'

export default {
  name: 'Profile',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.passwordForm.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    return {
      userInfo: {},
      profile: {},
      editForm: {
        nickname: '',
        email: '',
        phone: ''
      },
      rules: {
        nickname: [
          { required: true, message: '请输入昵称', trigger: 'blur' }
        ],
        email: [
          { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
        ],
        phone: [
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ]
      },
      saving: false,
      showPasswordDialog: false,
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        oldPassword: [
          { required: true, message: '请输入原密码', trigger: 'blur' }
        ],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认新密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.loadUserInfo()
    this.loadProfile()
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
      }
    },

    async loadProfile() {
      try {
        const res = await getProfile()
        this.profile = res.data
        this.editForm = {
          nickname: res.data.nickname || '',
          email: res.data.email || '',
          phone: res.data.phone || ''
        }
      } catch (error) {
        console.error('加载用户信息失败:', error)
      }
    },

    async handleSave() {
      this.$refs.profileForm.validate(async valid => {
        if (!valid) return

        this.saving = true
        try {
          const res = await updateProfile(this.editForm)
          this.profile = res.data
          // 更新本地存储
          const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
          userInfo.nickname = res.data.nickname
          localStorage.setItem('userInfo', JSON.stringify(userInfo))
          this.userInfo = userInfo
          this.$message.success('保存成功')
        } catch (error) {
          console.error('保存失败:', error)
        } finally {
          this.saving = false
        }
      })
    },

    resetForm() {
      this.editForm = {
        nickname: this.profile.nickname || '',
        email: this.profile.email || '',
        phone: this.profile.phone || ''
      }
    },

    handleChangePassword() {
      this.$refs.passwordForm.validate(valid => {
        if (!valid) return
        this.$message.info('密码修改功能开发中')
        this.showPasswordDialog = false
      })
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
.profile-container {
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
  max-width: 1200px;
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
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
}

.profile-card,
.security-card {
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  margin-bottom: 24px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 32px;
  padding-bottom: 32px;
  border-bottom: 1px solid #f0f0f0;
}

.large-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 40px;
  font-weight: 500;
}

.user-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-name {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.profile-form {
  max-width: 500px;
}

.profile-form >>> .el-form-item {
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-title i {
  color: #667eea;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.security-item:last-child {
  border-bottom: none;
}

.security-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.security-label {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.security-desc {
  font-size: 12px;
  color: #999;
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 16px;
  }

  .main-content {
    padding: 16px;
  }

  .profile-card,
  .security-card {
    padding: 24px;
  }

  .avatar-section {
    flex-direction: column;
    text-align: center;
  }
}
</style>
