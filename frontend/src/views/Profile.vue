<template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <div style="display: flex; align-items: center; justify-content: space-between">
          <span style="font-weight: bold">个人中心</span>
          <div v-if="!editing">
            <el-button type="primary" size="small" @click="startEdit">编辑</el-button>
          </div>
          <div v-else>
            <el-button size="small" @click="cancelEdit">取消</el-button>
            <el-button type="primary" size="small" :loading="saving" @click="saveProfile">保存</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">{{ userStore.user?.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">
          <template v-if="!editing">{{ userStore.user?.realName || '-' }}</template>
          <el-input v-else v-model="form.realName" size="small" style="width: 260px" placeholder="请输入真实姓名" />
        </el-descriptions-item>
        <el-descriptions-item label="邮箱">
          <template v-if="!editing">{{ userStore.user?.email || '-' }}</template>
          <el-input v-else v-model="form.email" size="small" style="width: 260px" placeholder="请输入邮箱" />
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          <template v-if="!editing">{{ userStore.user?.phone || '-' }}</template>
          <el-input v-else v-model="form.phone" size="small" style="width: 260px" placeholder="请输入手机号" />
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card style="margin-top: 16px">
      <template #header>
        <span style="font-weight: bold">修改密码</span>
      </template>
      <el-form :model="pwdForm" :rules="pwdRules" ref="pwdRef" label-width="100px" style="max-width: 400px">
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="pwdSaving" @click="changePassword">确认修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const editing = ref(false)
const saving = ref(false)

const form = reactive({
  realName: '',
  email: '',
  phone: ''
})

const pwdRef = ref(null)
const pwdSaving = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 3, message: '密码至少3位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请再次输入新密码', trigger: 'blur' }, { validator: validateConfirm, trigger: 'blur' }]
}

const startEdit = () => {
  form.realName = userStore.user?.realName || ''
  form.email = userStore.user?.email || ''
  form.phone = userStore.user?.phone || ''
  editing.value = true
}

const cancelEdit = () => {
  editing.value = false
}

const saveProfile = async () => {
  saving.value = true
  try {
    const res = await request({
      url: '/user/update',
      method: 'post',
      data: {
        id: userStore.user?.id,
        realName: form.realName,
        email: form.email,
        phone: form.phone
      }
    })
    if (res.code === 200) {
      const updated = { ...userStore.user, realName: form.realName, email: form.email, phone: form.phone }
      userStore.setUser(updated)
      editing.value = false
      ElMessage.success('更新成功')
    } else {
      ElMessage.error(res.message || '更新失败')
    }
  } catch (e) {
    ElMessage.error('更新失败: ' + (e.message || '网络错误'))
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  const valid = await pwdRef.value.validate().catch(() => false)
  if (!valid) return
  pwdSaving.value = true
  try {
    const res = await request({
      url: '/user/changePassword',
      method: 'post',
      data: {
        id: userStore.user?.id,
        oldPassword: pwdForm.oldPassword,
        newPassword: pwdForm.newPassword
      }
    })
    if (res.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      pwdForm.oldPassword = ''
      pwdForm.newPassword = ''
      pwdForm.confirmPassword = ''
      setTimeout(() => {
        userStore.logout()
        window.location.href = '/login'
      }, 1000)
    } else {
      ElMessage.error(res.message || '修改失败')
    }
  } catch (e) {
    ElMessage.error('修改失败: ' + (e.message || '网络错误'))
  } finally {
    pwdSaving.value = false
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
}
</style>
