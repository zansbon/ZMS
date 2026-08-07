<template>
  <div class="pending-container">
    <div class="page-header">
      <el-button @click="goBack">返回工作台</el-button>
      <span class="page-title">待办事务</span>
      <el-button type="primary" @click="openDialog(null)" v-if="userStore.canAdd('workbench')" style="margin-left: auto;">新增交办事务</el-button>
    </div>
    <div class="table-wrapper">
    <el-table :data="pendingList" stripe border v-loading="loading">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="title" label="事务标题" min-width="160" show-overflow-tooltip />
      <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <span style="white-space: pre-wrap; word-break: break-word;">{{ row.content || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="deadline" label="时限" width="110" align="center">
        <template #default="{ row }">{{ formatDate(row.deadline) }}</template>
      </el-table-column>
      <el-table-column prop="progress" label="进展" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">
          <span style="white-space: pre-wrap; word-break: break-word;">{{ row.progress || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="assignToUserName" label="交办给" width="100" align="center">
        <template #default="{ row }">{{ row.assignToUserName || '-' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-tag type="warning" size="small">待办</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" align="center">
        <template #default="{ row }">
          <div style="display: flex; gap: 4px; justify-content: center; white-space: nowrap;">
            <el-button type="success" link size="small" @click="handleSetCompleted(row.id)" v-if="userStore.isAdmin">设为已办</el-button>
            <el-button type="primary" link size="small" @click="openProgressDialog(row)" v-if="canEditProgress(row) || userStore.isAdmin">回复进展</el-button>
            <el-button type="primary" link size="small" @click="openDialog(row)" v-if="userStore.isAdmin">编辑</el-button>
            <el-popconfirm title="确定删除该事务？" @confirm="handleDelete(row.id)" v-if="userStore.isAdmin">
              <template #reference><el-button type="danger" link size="small">删除</el-button></template>
            </el-popconfirm>
          </div>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑交办事务' : '新增交办事务'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="事务标题" required>
          <el-input v-model="form.title" placeholder="请输入事务标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入事务内容" />
        </el-form-item>
        <el-form-item label="时限(截止日期)">
          <el-date-picker v-model="form.deadline" type="date" placeholder="选择截止日期" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="交办给">
          <el-select v-model="form.assignToUserId" placeholder="选择员工" style="width: 100%" filterable @change="handleUserSelect">
            <el-option v-for="user in userList" :key="user.id" :label="user.realName || user.username" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="附件">
          <div style="margin-bottom: 8px;">
            <el-button size="small" type="primary" plain @click="pickTaskFile">上传附件</el-button>
            <span style="font-size:12px;color:#909399;margin-left:8px;">支持Word、Excel、PPT</span>
          </div>
          <div style="display:flex;flex-wrap:wrap;gap:8px;" v-if="form.attachments.length">
            <div v-for="(file, index) in form.attachments" :key="index" style="display:flex;align-items:center;gap:4px;background:#f5f7fa;padding:4px 8px;border-radius:4px;">
              <span style="font-size:12px;">{{ file.name }}</span>
              <el-button link type="danger" size="small" @click="form.attachments.splice(index, 1)">删除</el-button>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 编辑进展弹窗 -->
    <el-dialog v-model="progressDialogVisible" title="编辑进展" width="500px">
      <el-form label-width="80px">
        <el-form-item label="进展内容">
          <el-input v-model="progressForm.progress" type="textarea" :rows="4" placeholder="请输入进展情况" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="progressDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingProgress" @click="handleSaveProgress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const savingProgress = ref(false)
const list = ref([])
const userList = ref([])
const dialogVisible = ref(false)
const progressDialogVisible = ref(false)

const form = reactive({ id: null, title: '', content: '', deadline: '', assignToUserId: null, assignToUserName: '', attachments: [] })
const progressForm = reactive({ id: null, progress: '' })

const pendingList = computed(() => list.value.filter(item => item.completed !== 1))
const formatDate = (date) => { if (!date) return '-'; return (date + '').split(' ')[0] || date }
const canEditProgress = (item) => { return item.assignToUserId === userStore.user?.id }
const goBack = () => { router.push({ path: '/workbench' }) }

const loadUserList = async () => {
  try {
    const res = await request({ url: '/user/list', method: 'get' })
    if (res.code === 200) { userList.value = res.data || [] }
  } catch (e) { console.error(e) }
}

const loadList = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/work-task/list', method: 'get', params: { userId: userStore.user?.id, roleId: userStore.user?.roleId } })
    if (res.code === 200) { list.value = res.data || [] }
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const openDialog = (row) => {
  if (row) {
    let attachments = []
    try { attachments = row.attachments ? JSON.parse(row.attachments) : [] } catch (e) { attachments = [] }
    Object.assign(form, { id: row.id, title: row.title, content: row.content || '', deadline: row.deadline ? row.deadline.split(' ')[0] : '', assignToUserId: row.assignToUserId, assignToUserName: row.assignToUserName || '', attachments })
  } else {
    Object.assign(form, { id: null, title: '', content: '', deadline: '', assignToUserId: null, assignToUserName: '', attachments: [] })
  }
  dialogVisible.value = true
}

const handleUserSelect = (userId) => {
  const user = userList.value.find(u => u.id === userId)
  if (user) { form.assignToUserName = user.realName || user.username }
}

const handleSave = async () => {
  if (!form.title) { ElMessage.warning('请输入事务标题'); return }
  saving.value = true
  try {
    const data = { id: form.id, title: form.title, content: form.content, deadline: form.deadline || null, assignToUserId: form.assignToUserId || null, assignToUserName: form.assignToUserName || null, createUserId: userStore.user?.id, createUserName: userStore.user?.realName || userStore.user?.username, attachments: JSON.stringify(form.attachments) }
    const res = await request({ url: '/work-task/save', method: 'post', data })
    if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadList() }
    else { ElMessage.error(res.message) }
  } catch (e) { ElMessage.error('保存失败') } finally { saving.value = false }
}

const handleDelete = async (id) => {
  try {
    const res = await request({ url: `/work-task/delete/${id}`, method: 'delete' })
    if (res.code === 200) { ElMessage.success('删除成功'); loadList() }
    else { ElMessage.error(res.message) }
  } catch (e) { ElMessage.error('删除失败') }
}

const handleSetCompleted = async (id) => {
  try {
    const res = await request({ url: '/work-task/update-completed', method: 'post', data: { id, completed: 1 } })
    if (res.code === 200) { ElMessage.success('已设为已办'); loadList() }
    else { ElMessage.error(res.message) }
  } catch (e) { ElMessage.error('操作失败') }
}

const openProgressDialog = (row) => { progressForm.id = row.id; progressForm.progress = row.progress || ''; progressDialogVisible.value = true }

const handleSaveProgress = async () => {
  savingProgress.value = true
  try {
    const res = await request({ url: '/work-task/update-progress', method: 'post', data: { id: progressForm.id, progress: progressForm.progress } })
    if (res.code === 200) { ElMessage.success('更新成功'); progressDialogVisible.value = false; loadList() }
    else { ElMessage.error(res.message) }
  } catch (e) { ElMessage.error('更新失败') } finally { savingProgress.value = false }
}

const pickTaskFile = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.doc,.docx,.xls,.xlsx,.ppt,.pptx'
  input.multiple = true
  input.onchange = async () => {
    const files = Array.from(input.files)
    for (const file of files) {
      try {
        const fd = new FormData()
        fd.append('file', file)
        const xhr = new XMLHttpRequest()
        const result = await new Promise((resolve, reject) => {
          xhr.open('POST', '/api/upload', true)
          xhr.timeout = 120000
          xhr.onload = () => {
            if (xhr.status >= 200 && xhr.status < 300) {
              try { resolve(JSON.parse(xhr.responseText)) } catch (e) { reject(new Error('解析响应失败')) }
            } else { reject(new Error('HTTP ' + xhr.status)) }
          }
          xhr.onerror = () => reject(new Error('网络错误'))
          xhr.ontimeout = () => reject(new Error('上传超时'))
          xhr.send(fd)
        })
        if (result.code === 200 && result.data) {
          form.attachments.push({ url: result.data.url, name: Date.now() + '-' + (result.data.name || file.name) })
        } else { ElMessage.error(result.message || '上传失败') }
      } catch (err) { ElMessage.error('上传失败: ' + err.message) }
    }
  }
  input.click()
}

onMounted(() => { loadList(); loadUserList() })
</script>

<style scoped>
.pending-container { padding: 8px; }
.page-header { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: 600; color: #1f2937; }
:deep(.el-table th) { background: #f5f7fa; color: #606266; font-weight: 600; }
:deep(.el-table td) { font-size: 14px; }
.table-wrapper { overflow-x: auto; -webkit-overflow-scrolling: touch; }
</style>
