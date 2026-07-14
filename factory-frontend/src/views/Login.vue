<template>
  <div class="login-wrapper">
    <div class="animated-bg"></div>
    <div class="login-container">
      <div class="glass-panel login-card">
        <div class="card-header">
          <div class="logo-icon"><el-icon><Setting /></el-icon></div>
          <h2>玩具汽车工厂管理系统</h2>
          <p class="subtitle">Toy Car Factory Manufacturing System</p>
        </div>

        <el-form :model="loginForm" :rules="rules" ref="formRef" label-position="top">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="loginForm.username" placeholder="请输入用户名" size="large">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password size="large" @keyup.enter="handleLogin">
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item label="验证码" prop="captchaCode">
            <div class="captcha-row">
              <el-input v-model="loginForm.captchaCode" placeholder="请输入验证码" size="large" @keyup.enter="handleLogin">
                <template #prefix><el-icon><Key /></el-icon></template>
              </el-input>
              <img
                :src="captchaImage"
                class="captcha-img"
                @click="refreshCaptcha"
                title="点击刷新验证码"
              />
            </div>
          </el-form-item>

          <el-button type="primary" size="large" @click="handleLogin" class="login-btn" :loading="loading">
            登 录
          </el-button>
        </el-form>

        <div class="demo-hint">
          <p>演示账号: admin / 123456</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../store/auth'
import { getCaptcha } from '../api/auth'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const formRef = ref(null)
const captchaImage = ref('')

const loginForm = reactive({
  username: '',
  password: '',
  captchaKey: '',
  captchaCode: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captchaCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const refreshCaptcha = async () => {
  try {
    const res = await getCaptcha()
    const data = res.data || res
    loginForm.captchaKey = data.captchaKey
    captchaImage.value = data.captchaImage
  } catch (e) {
    ElMessage.error('获取验证码失败')
  }
}

onMounted(() => {
  refreshCaptcha()
})

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authStore.login(loginForm.username, loginForm.password, loginForm.captchaKey, loginForm.captchaCode)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (err) {
    // eslint-disable-next-line no-console
    console.error('[login] error', err)
    ElMessage.error(err?.message || '登录失败')
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrapper {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background-color: #0b1020;
  background-image:
    radial-gradient(at 0% 0%, rgba(59, 130, 246, 0.22) 0px, transparent 50%),
    radial-gradient(at 100% 100%, rgba(139, 92, 246, 0.22) 0px, transparent 50%),
    radial-gradient(at 50% 50%, rgba(14, 165, 233, 0.1) 0px, transparent 50%);
}

.animated-bg {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle at 30% 70%, rgba(59, 130, 246, 0.18) 0%, transparent 40%),
              radial-gradient(circle at 70% 30%, rgba(139, 92, 246, 0.15) 0%, transparent 40%);
  animation: rotate 30s linear infinite;
  z-index: 1;
}

@keyframes rotate {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.login-container {
  position: relative;
  z-index: 2;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

.glass-panel {
  background: rgba(21, 27, 51, 0.65);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(148, 163, 184, 0.15);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.4);
  border-radius: 20px;
}

.login-card {
  width: 420px;
  padding: 44px 40px;
  box-sizing: border-box;
}

.card-header { text-align: center; margin-bottom: 32px; }
.logo-icon {
  font-size: 40px;
  color: #60a5fa;
  background: rgba(59, 130, 246, 0.15);
  width: 68px;
  height: 68px;
  border-radius: 18px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
  box-shadow: 0 0 40px rgba(59, 130, 246, 0.2);
  animation: pulse 2.5s infinite ease-in-out;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); box-shadow: 0 0 40px rgba(59, 130, 246, 0.2); }
  50% { transform: scale(1.05); box-shadow: 0 0 60px rgba(59, 130, 246, 0.4); }
}

.card-header h2 { margin: 0; font-size: 24px; font-weight: 700; color: #f1f5f9; letter-spacing: 0.5px; }
.subtitle { color: #94a3b8; font-size: 13px; margin-top: 8px; }

.login-btn { width: 100%; margin-top: 8px; font-size: 15px; font-weight: 600; border-radius: 10px; height: 44px; }

.demo-hint {
  text-align: center;
  margin-top: 20px;
  padding: 10px 14px;
  background: rgba(59, 130, 246, 0.08);
  border: 1px solid rgba(59, 130, 246, 0.15);
  border-radius: 10px;
  color: #60a5fa;
  font-size: 12px;
  font-weight: 500;
}

.captcha-row {
  display: flex;
  gap: 12px;
  width: 100%;
  align-items: center;
}

.captcha-img {
  height: 40px;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid rgba(148, 163, 184, 0.15);
  flex-shrink: 0;
  background: rgba(11, 16, 32, 0.6);
}

.captcha-img:hover {
  opacity: 0.8;
}

:deep(.el-form-item__label) { color: #cbd5e1 !important; font-weight: 500; }

:deep(.el-input__wrapper) {
  background: rgba(11, 16, 32, 0.6) !important;
  border-radius: 10px !important;
  padding: 4px 14px !important;
  box-shadow: 0 0 0 1px rgba(148, 163, 184, 0.12) inset !important;
  transition: all 0.2s ease;
}
:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(59, 130, 246, 0.5) inset !important;
}
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #3b82f6, 0 0 20px rgba(59, 130, 246, 0.15) !important;
}
:deep(.el-input__inner) {
  color: #f1f5f9 !important;
  font-size: 14px;
  height: 40px;
}
:deep(.el-input__inner::placeholder) {
  color: #64748b !important;
}
:deep(.el-input__prefix, .el-input__suffix) {
  color: #64748b;
}
</style>