<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <h2 class="logo-text">ZMS</h2>
      </template>
      <el-form :model="loginForm" :rules="rules" ref="formRef">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="密码" prefix-icon="Lock" />
        </el-form-item>
        <el-form-item prop="captchaCode">
          <div class="captcha-row">
            <el-input
              v-model="loginForm.captchaCode"
              placeholder="验证码"
              prefix-icon="Key"
              style="flex: 1"
              @keyup.enter="handleLogin"
            />
            <img
              :src="captchaImage"
              class="captcha-img"
              title="点击刷新验证码"
              @click="refreshCaptcha"
            />
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" style="width: 100%" :loading="loading" @click="handleLogin">登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <div class="copyright">Copyright &copy; 2026 泉州市中茂信息科技有限公司</div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, getCaptcha } from '@/api/login'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const captchaImage = ref('')
const captchaKey = ref('')

const loginForm = reactive({
  username: '',
  password: '',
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
    if (res.code === 200 && res.data) {
      captchaImage.value = res.data.image
      captchaKey.value = res.data.key
    }
  } catch (e) {
    console.error('获取验证码失败', e)
  }
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await login(loginForm.username, loginForm.password, captchaKey.value, loginForm.captchaCode)
    if (res.code === 200) {
        userStore.setUser(res.data)
        await userStore.loadPermissions()
        ElMessage.success('登录成功')
        const isAdmin = res.data.roleId === 1 || res.data.id === 1
        router.push(isAdmin ? '/' : '/workbench')
    } else {
      ElMessage.error(res.message || '登录失败')
      refreshCaptcha()
      loginForm.captchaCode = ''
    }
  } catch (error) {
    ElMessage.error('登录失败，请重试')
    refreshCaptcha()
    loginForm.captchaCode = ''
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  refreshCaptcha()
})
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 400px;
}

.login-card h2 {
  text-align: center;
  margin: 0;
  color: #409eff;
  font-size: 26px;
  letter-spacing: 6px;
  font-weight: bold;
}

.captcha-row {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.captcha-img {
  height: 40px;
  border-radius: 4px;
  cursor: pointer;
  border: 1px solid #dcdfe6;
  flex-shrink: 0;
}
.copyright {
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
  margin-top: 20px;
}

@media (max-width: 480px) {
  .login-card {
    width: calc(100% - 32px) !important;
    max-width: 400px;
  }
  .copyright {
    font-size: 12px;
  }
}
</style>
