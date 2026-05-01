<template>
  <div class="login-container">
    <!-- 粒子背景 -->
    <LoginParticles />

    <!-- 登录框 -->
    <div class="login-box">
      <div class="login-header">
        <img src="@/assets/logo.svg" alt="Logo" class="logo" />
        <h1>企业OA办公系统</h1>
        <p>高效协作 · 智慧办公</p>
      </div>

      <el-tabs v-model="activeTab" class="login-tabs">
        <!-- 账号密码登录 -->
        <el-tab-pane label="账号登录" name="account">
          <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form">
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                prefix-icon="User"
                size="large"
                clearable
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                size="large"
                show-password
                @keyup.enter="handleLogin"
              />
            </el-form-item>
            <el-form-item v-if="showCaptcha" prop="captcha">
              <div class="captcha-input">
                <el-input
                  v-model="loginForm.captcha"
                  placeholder="请输入验证码"
                  prefix-icon="Key"
                  size="large"
                  clearable
                  @keyup.enter="handleLogin"
                />
                <img
                  :src="captchaUrl"
                  alt="验证码"
                  class="captcha-img"
                  @click="refreshCaptcha"
                  title="点击刷新"
                />
              </div>
            </el-form-item>
            <el-form-item>
              <div class="form-options">
                <el-checkbox v-model="loginForm.rememberMe" label="记住密码" />
                <el-link type="primary" @click="showForgotPassword">忘记密码？</el-link>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="login-btn"
                :loading="loading"
                @click="handleLogin"
              >
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
          </el-form>

          <!-- 其他登录方式 -->
          <div class="other-login">
            <div class="divider">
              <span>其他登录方式</span>
            </div>
            <div class="login-icons">
              <el-tooltip content="手机验证码登录" placement="top">
                <div class="login-icon" @click="switchToPhone">
                  <el-icon><Iphone /></el-icon>
                </div>
              </el-tooltip>
              <el-tooltip content="企业微信登录" placement="top">
                <div class="login-icon" @click="handleWxLogin">
                  <el-icon><ChatDotRound /></el-icon>
                </div>
              </el-tooltip>
              <el-tooltip content="钉钉登录" placement="top">
                <div class="login-icon" @click="handleDingLogin">
                  <el-icon><Connection /></el-icon>
                </div>
              </el-tooltip>
            </div>
          </div>
        </el-tab-pane>

        <!-- 手机验证码登录 -->
        <el-tab-pane label="验证码登录" name="phone">
          <el-form ref="phoneFormRef" :model="phoneForm" :rules="phoneRules" class="login-form">
            <el-form-item prop="phone">
              <el-input
                v-model="phoneForm.phone"
                placeholder="请输入手机号"
                prefix-icon="Iphone"
                size="large"
                clearable
              />
            </el-form-item>
            <el-form-item prop="code">
              <div class="captcha-input">
                <el-input
                  v-model="phoneForm.code"
                  placeholder="请输入验证码"
                  prefix-icon="Key"
                  size="large"
                  clearable
                  @keyup.enter="handlePhoneLogin"
                />
                <el-button
                  type="primary"
                  size="large"
                  :disabled="countdown > 0"
                  :loading="sendingCode"
                  @click="sendSmsCode"
                  style="width: 120px; border-radius: 12px;"
                >
                  {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
                </el-button>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="login-btn"
                :loading="loading"
                @click="handlePhoneLogin"
              >
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 注册 -->
        <el-tab-pane label="新用户注册" name="register">
          <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" class="login-form">
            <el-form-item prop="username">
              <el-input
                v-model="registerForm.username"
                placeholder="请输入用户名"
                prefix-icon="User"
                size="large"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                size="large"
                show-password
              />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请确认密码"
                prefix-icon="Lock"
                size="large"
                show-password
              />
            </el-form-item>
            <el-form-item prop="realName">
              <el-input
                v-model="registerForm.realName"
                placeholder="请输入真实姓名"
                prefix-icon="UserFilled"
                size="large"
              />
            </el-form-item>
            <el-form-item prop="phone">
              <el-input
                v-model="registerForm.phone"
                placeholder="请输入手机号"
                prefix-icon="Iphone"
                size="large"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="login-btn"
                :loading="loading"
                @click="handleRegister"
              >
                {{ loading ? '注册中...' : '注 册' }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <div class="login-footer">
        <p>默认管理员账号：admin / admin123</p>
      </div>
    </div>

    <!-- 登录成功动画 -->
    <transition name="fade">
      <div v-if="showSuccess" class="success-overlay">
        <div class="success-icon">
          <el-icon><Check /></el-icon>
        </div>
        <div class="success-text">登录成功，正在跳转...</div>
      </div>
    </transition>

    <!-- 忘记密码对话框 -->
    <el-dialog v-model="forgotVisible" title="找回密码" width="400px" class="forgot-dialog">
      <el-form :model="forgotForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="forgotForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="forgotForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="forgotVisible = false">取消</el-button>
        <el-button type="primary" @click="handleForgot">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { register } from '@/api/auth'
import { ElMessage } from 'element-plus'
import { Iphone, ChatDotRound, Connection, Check } from '@element-plus/icons-vue'
import LoginParticles from '@/components/LoginParticles.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('account')
const loading = ref(false)
const sendingCode = ref(false)
const countdown = ref(0)
const loginFormRef = ref(null)
const phoneFormRef = ref(null)
const registerFormRef = ref(null)
const showSuccess = ref(false)
const showCaptcha = ref(false)
const captchaUrl = ref('')

// 登录表单
const loginForm = reactive({
  username: '',
  password: '',
  rememberMe: false,
  captcha: ''
})

// 登录验证规则
const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captcha: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

// 手机登录表单
const phoneForm = reactive({
  phone: '',
  code: ''
})

// 手机登录验证规则
const phoneRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

// 注册表单
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  phone: ''
})

// 注册验证规则
const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

// 忘记密码
const forgotVisible = ref(false)
const forgotForm = reactive({
  username: '',
  phone: ''
})

// 刷新验证码
const refreshCaptcha = () => {
  captchaUrl.value = `/api/captcha?t=${Date.now()}`
}

// 切换到手机登录
const switchToPhone = () => {
  activeTab.value = 'phone'
}

// 发送短信验证码
const sendSmsCode = async () => {
  if (!phoneForm.phone) {
    ElMessage.warning('请输入手机号')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(phoneForm.phone)) {
    ElMessage.warning('手机号格式不正确')
    return
  }

  sendingCode.value = true
  try {
    // 模拟发送验证码
    ElMessage.success('验证码已发送')
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (error) {
    console.error(error)
  } finally {
    sendingCode.value = false
  }
}

// 企业微信登录
const handleWxLogin = () => {
  ElMessage.info('企业微信登录功能开发中')
}

// 钉钉登录
const handleDingLogin = () => {
  ElMessage.info('钉钉登录功能开发中')
}

const showForgotPassword = () => {
  forgotVisible.value = true
}

const handleForgot = () => {
  ElMessage.info('请联系管理员重置密码')
  forgotVisible.value = false
}

// 登录
const handleLogin = async () => {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(loginForm)
    showSuccess.value = true

    // 延迟跳转，展示成功动画
    setTimeout(() => {
      const redirect = route.query.redirect || '/'
      router.push(redirect)
    }, 800)
  } catch (error) {
    console.error(error)
    // 登录失败显示验证码
    showCaptcha.value = true
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

// 手机验证码登录
const handlePhoneLogin = async () => {
  const valid = await phoneFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    // 模拟手机登录
    ElMessage.success('登录成功')
    showSuccess.value = true
    setTimeout(() => {
      router.push('/')
    }, 800)
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 注册
const handleRegister = async () => {
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await register({
      username: registerForm.username,
      password: registerForm.password,
      realName: registerForm.realName,
      phone: registerForm.phone
    })
    ElMessage.success('注册申请已提交，请等待管理员审核')
    activeTab.value = 'account'
    loginForm.username = registerForm.username
    loginForm.password = ''
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 记住密码功能
onMounted(() => {
  const savedUsername = localStorage.getItem('remembered_username')
  const savedPassword = localStorage.getItem('remembered_password')
  if (savedUsername && savedPassword) {
    loginForm.username = savedUsername
    loginForm.password = savedPassword
    loginForm.rememberMe = true
  }
})
</script>

<style lang="scss" scoped>
@use '@/assets/styles/login.scss';
</style>
