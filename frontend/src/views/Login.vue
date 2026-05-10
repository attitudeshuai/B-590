<template>
  <div class="login-container">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <!-- 登录卡片 -->
    <div class="login-card">
      <div class="login-header">
        <div class="logo">
          <i class="el-icon-s-platform"></i>
        </div>
        <h1 class="title">管理系统</h1>
        <p class="subtitle">安全 · 高效 · 智能</p>
      </div>

      <el-form
        ref="loginForm"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            prefix-icon="el-icon-user"
            size="large"
            @keyup.enter.native="handleLogin"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            size="large"
            show-password
            @keyup.enter.native="handleLogin"
          />
        </el-form-item>

        <el-form-item prop="captcha">
          <div class="captcha-wrapper">
            <el-input
              v-model="loginForm.captcha"
              placeholder="请输入验证码"
              prefix-icon="el-icon-picture-outline"
              size="large"
              class="captcha-input"
              @keyup.enter.native="handleLogin"
            />
            <div class="captcha-image" @click="refreshCaptcha">
              <img
                v-if="captchaImage"
                :src="captchaImage"
                alt="验证码"
                title="点击刷新"
              />
              <div v-else class="captcha-loading">
                <i class="el-icon-loading"></i>
              </div>
            </div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-button"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <p class="hint">
          <i class="el-icon-info"></i>
          测试账号: admin / 123456
        </p>
        <p class="security-hint">
          <i class="el-icon-lock"></i>
          数据传输已启用国密加密保护
        </p>
      </div>
    </div>

    <!-- 版权信息 -->
    <div class="copyright">
      © 2024 管理系统 · 保留所有权利
    </div>
  </div>
</template>

<script>
import { getCaptcha, login } from '@/api'
import { sm4Encrypt } from '@/utils/sm-crypto'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: '',
        captcha: ''
      },
      loginRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
        ],
        captcha: [
          { required: true, message: '请输入验证码', trigger: 'blur' }
        ]
      },
      captchaImage: '',
      captchaKey: '',
      loading: false
    }
  },
  created() {
    this.refreshCaptcha()
  },
  methods: {
    // 刷新验证码
    async refreshCaptcha() {
      try {
        this.captchaImage = ''
        const res = await getCaptcha()
        this.captchaImage = res.data.captchaImage
        this.captchaKey = res.data.captchaKey
      } catch (error) {
        console.error('获取验证码失败:', error)
      }
    },

    // 登录
    handleLogin() {
      this.$refs.loginForm.validate(async valid => {
        if (!valid) return

        this.loading = true
        try {
          // 使用SM4加密用户名和密码
          const encryptedUsername = sm4Encrypt(this.loginForm.username)
          const encryptedPassword = sm4Encrypt(this.loginForm.password)

          const res = await login({
            username: encryptedUsername,
            password: encryptedPassword,
            captcha: this.loginForm.captcha,
            captchaKey: this.captchaKey
          })

          // 保存token和用户信息
          localStorage.setItem('token', res.data.token)
          localStorage.setItem('userInfo', JSON.stringify(res.data))

          this.$message.success('登录成功')

          // 跳转到首页或redirect地址
          const redirect = this.$route.query.redirect || '/home'
          this.$router.push(redirect)
        } catch (error) {
          // 刷新验证码
          this.refreshCaptcha()
          this.loginForm.captcha = ''
        } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
  padding: 20px;
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
  pointer-events: none;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 400px;
  height: 400px;
  top: -100px;
  right: -100px;
  animation: float 6s ease-in-out infinite;
}

.circle-2 {
  width: 300px;
  height: 300px;
  bottom: -50px;
  left: -50px;
  animation: float 8s ease-in-out infinite reverse;
}

.circle-3 {
  width: 200px;
  height: 200px;
  top: 50%;
  left: 10%;
  animation: float 10s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(5deg); }
}

/* 登录卡片 */
.login-card {
  width: 100%;
  max-width: 420px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10px);
  position: relative;
  z-index: 1;
}

.login-header {
  text-align: center;
  margin-bottom: 35px;
}

.logo {
  width: 70px;
  height: 70px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0 auto 20px;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
}

.logo i {
  font-size: 36px;
  color: #fff;
}

.title {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px;
}

.subtitle {
  font-size: 14px;
  color: #999;
  margin: 0;
}

/* 表单样式 */
.login-form {
  margin-bottom: 20px;
}

.login-form >>> .el-input__inner {
  height: 48px;
  line-height: 48px;
  border-radius: 12px;
  border: 1px solid #e4e7ed;
  font-size: 15px;
  transition: all 0.3s;
}

.login-form >>> .el-input__inner:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.15);
}

.login-form >>> .el-input__prefix {
  left: 12px;
}

.login-form >>> .el-input--prefix .el-input__inner {
  padding-left: 44px;
}

.login-form >>> .el-form-item {
  margin-bottom: 22px;
}

/* 验证码 */
.captcha-wrapper {
  display: flex;
  gap: 12px;
}

.captcha-input {
  flex: 1;
}

.captcha-image {
  width: 130px;
  height: 48px;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  border: 1px solid #e4e7ed;
  background: #f5f7fa;
  transition: all 0.3s;
}

.captcha-image:hover {
  border-color: #667eea;
  transform: scale(1.02);
}

.captcha-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.captcha-loading {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #999;
}

/* 登录按钮 */
.login-button {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 500;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  transition: all 0.3s;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
}

.login-button:active {
  transform: translateY(0);
}

/* 页脚 */
.login-footer {
  text-align: center;
}

.hint {
  font-size: 13px;
  color: #909399;
  margin: 0 0 8px;
}

.hint i {
  margin-right: 4px;
}

.security-hint {
  font-size: 12px;
  color: #52c41a;
  margin: 0;
}

.security-hint i {
  margin-right: 4px;
}

/* 版权 */
.copyright {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
}

/* 响应式 */
@media (max-width: 480px) {
  .login-card {
    padding: 30px 24px;
    border-radius: 16px;
  }

  .logo {
    width: 60px;
    height: 60px;
  }

  .logo i {
    font-size: 30px;
  }

  .title {
    font-size: 24px;
  }

  .circle-1 {
    width: 250px;
    height: 250px;
  }

  .circle-2 {
    width: 200px;
    height: 200px;
  }

  .circle-3 {
    display: none;
  }
}
</style>
