<template>
  <div class="login-page">
    <el-card class="login-card">
      <template #header>
        <div class="title">校园心理社区</div>
      </template>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" @submit.prevent>
            <el-form-item label="用户ID">
              <el-input v-model="loginForm.userId" placeholder="请输入用户ID" clearable />
            </el-form-item>
            <el-form-item label="密码">
              <el-input
                v-model="loginForm.password"
                type="password"
                show-password
                placeholder="请输入密码"
                clearable
              />
            </el-form-item>
            <el-button type="primary" :loading="loginLoading" class="full-btn" @click="handleLogin">
              登录
            </el-button>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" @submit.prevent>
            <el-form-item label="角色">
              <el-radio-group v-model="registerForm.role">
                <el-radio value="student">学生</el-radio>
                <el-radio value="counselor">心理咨询师</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="用户ID">
              <el-input v-model="registerForm.userId" placeholder="请输入用户ID" clearable />
            </el-form-item>
            <el-form-item label="密码">
              <el-input
                v-model="registerForm.password"
                type="password"
                show-password
                placeholder="请设置密码（至少6位）"
                clearable
              />
            </el-form-item>
            <el-form-item label="验证码">
              <div class="code-row">
                <el-input v-model="registerForm.code" placeholder="请输入验证码" clearable />
                <el-button native-type="button" :disabled="codeCountdown > 0" @click="sendCode">
                  {{ codeCountdown > 0 ? `${codeCountdown}s后重试` : '发送验证码' }}
                </el-button>
              </div>
            </el-form-item>
            <p v-if="simulatedCode" class="code-tip">模拟验证码：{{ simulatedCode }}</p>
            <p v-if="verifyHintText" class="code-tip warn">{{ verifyHintText }}</p>
            <el-button
              type="primary"
              :loading="registerLoading"
              class="full-btn"
              @click="handleRegister"
            >
              注册
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import type { RegisterVerifyHint } from '@/api/auth'
import { loginApi, registerApi, sendRegisterCodeApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import { wsService } from '@/utils/ws'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref<'login' | 'register'>('login')
const loginLoading = ref(false)
const registerLoading = ref(false)
const codeCountdown = ref(0)
const simulatedCode = ref('')
const verifyHintText = ref('')
let timer: ReturnType<typeof setInterval> | null = null
type ApiRequestError = Error & { code?: number; data?: unknown }

const loginForm = reactive({
  userId: '',
  password: ''
})

const registerForm = reactive({
  userId: '',
  password: '',
  code: '',
  role: 'student'
})

const handleLogin = async () => {
  if (!loginForm.userId.trim() || !loginForm.password.trim()) {
    ElMessage.warning('请输入用户ID和密码')
    return
  }
  loginLoading.value = true
  try {
    const token = await loginApi(loginForm.userId.trim(), loginForm.password.trim())
    userStore.setUser(token, loginForm.userId.trim(), null)
    wsService.connect()
    ElMessage.success('登录成功')
    router.push('/')
  } finally {
    loginLoading.value = false
  }
}

const startCodeCountdown = (seconds: number) => {
  codeCountdown.value = seconds
  if (timer) {
    clearInterval(timer)
  }
  timer = setInterval(() => {
    if (codeCountdown.value <= 1) {
      codeCountdown.value = 0
      if (timer) {
        clearInterval(timer)
        timer = null
      }
      return
    }
    codeCountdown.value -= 1
  }, 1000)
}

const sendCode = async () => {
  if (!registerForm.userId.trim()) {
    ElMessage.warning('请先输入用户ID')
    return
  }
  try {
    const res = await sendRegisterCodeApi(registerForm.userId.trim())
    simulatedCode.value = res.code
    verifyHintText.value = ''
    startCodeCountdown(60)
    ElMessage.success('验证码已生成（模拟）')
  } catch (err: any) {
    console.error('发送验证码失败:', err)
    if (err?.code === 400) {
      ElMessage.error(err.message || '请求参数有误')
    } else if (!err?.response) {
      ElMessage.error('网络连接失败，请检查后端服务是否启动')
    } else {
      ElMessage.error(err?.response?.data?.message || err.message || '发送验证码失败')
    }
  }
}

const handleRegister = async () => {
  if (!registerForm.userId.trim() || !registerForm.password.trim() || !registerForm.code.trim()) {
    ElMessage.warning('请完整填写注册信息')
    return
  }
  if (registerForm.password.trim().length < 6) {
    ElMessage.warning('密码长度至少 6 位')
    return
  }
  registerLoading.value = true
  try {
    await registerApi(
      registerForm.userId.trim(),
      registerForm.password.trim(),
      registerForm.code.trim(),
      registerForm.role
    )
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    loginForm.userId = registerForm.userId.trim()
    loginForm.password = ''
    registerForm.code = ''
    registerForm.role = 'student'
    verifyHintText.value = ''
  } catch (error) {
    const apiError = error as ApiRequestError
    const hint = (apiError.data ?? null) as RegisterVerifyHint | null
    if (!hint) {
      return
    }
    if (typeof hint.lockSeconds === 'number' && hint.lockSeconds > 0) {
      verifyHintText.value = `验证已锁定，请在 ${hint.lockSeconds} 秒后重试`
      return
    }
    if (typeof hint.remainingAttempts === 'number') {
      verifyHintText.value = `验证码错误，剩余 ${hint.remainingAttempts} 次尝试`
    }
  } finally {
    registerLoading.value = false
  }
}

onBeforeUnmount(() => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #eaf5ff, #f4fbf7);
}

.login-card {
  width: 440px;
}

.title {
  font-size: 22px;
  font-weight: 600;
  text-align: center;
}

.full-btn {
  width: 100%;
}

.code-row {
  width: 100%;
  display: flex;
  gap: 10px;
}

.code-tip {
  margin: -4px 0 10px;
  color: #7f8a9d;
}

.code-tip.warn {
  color: #d03050;
}
</style>
