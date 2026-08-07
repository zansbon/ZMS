<template>
  <div class="notebook-container">
    <div class="page-header">
      <el-button @click="goBack">返回工作台</el-button>
      <span class="page-title">记事本</span>
      <el-button type="primary" @click="openDialog(null)" style="margin-left: auto;">新增</el-button>
    </div>
    <div class="table-wrapper">
    <el-table :data="noteList" stripe border v-loading="loading">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">
          <span class="clickable-title" @click="viewNote(row)">{{ row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <span style="white-space: pre-wrap; word-break: break-word;">{{ row.content || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="附件" width="100" align="center">
        <template #default="{ row }">
          <template v-if="parseAttachments(row.attachments).length">
            <el-link type="primary" v-for="(file, i) in parseAttachments(row.attachments)" :key="i" @click="downloadFile(file.url, file.name)" style="margin-right:4px;">{{ file.name }}</el-link>
          </template>
          <span v-else style="color:#c0c4cc">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="createDate" label="入库日期" width="110" align="center">
        <template #default="{ row }">{{ formatDate(row.createDate) }}</template>
      </el-table-column>
      <el-table-column prop="userName" label="创建人" width="100" align="center" v-if="isAdmin">
        <template #default="{ row }">{{ row.userName || '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="90" align="center">
        <template #default="{ row }">
          <div style="display: flex; gap: 4px; justify-content: center; white-space: nowrap;">
            <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除该记事？" @confirm="handleDelete(row.id)">
              <template #reference><el-button type="danger" link size="small">删除</el-button></template>
            </el-popconfirm>
          </div>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑记事' : '新增记事'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="附件">
          <div class="upload-area">
            <el-button size="small" type="primary" plain @click="pickNoteFile">上传附件</el-button>
            <span style="font-size:12px;color:#909399;margin-left:8px;">支持Word、Excel、PPT</span>
          </div>
          <div class="attachment-list" v-if="form.attachments.length">
            <div class="attachment-item" v-for="(file, index) in form.attachments" :key="index">
              <el-icon><Document /></el-icon>
              <span class="attachment-name">{{ file.name }}</span>
              <el-button link type="danger" size="small" @click="removeAttachment(index)">删除</el-button>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 查看内容弹窗 -->
    <el-dialog v-model="viewVisible" :title="viewData.title" width="600px">
      <div class="note-view-content">{{ viewData.content || '暂无内容' }}</div>
      <div class="view-attachments" v-if="viewData.attachments.length">
        <div class="view-attachments-title">附件：</div>
        <div class="attachment-item" v-for="(file, index) in viewData.attachments" :key="index">
          <el-icon><Document /></el-icon>
          <el-link type="primary" @click="downloadFile(file.url, file.name)">{{ file.name }}</el-link>
        </div>
      </div>
      <template #footer>
        <el-button @click="viewVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Document } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const noteList = ref([])
const dialogVisible = ref(false)
const viewVisible = ref(false)

const form = reactive({ id: null, title: '', content: '', attachments: [] })
const viewData = reactive({ title: '', content: '', attachments: [] })

const isAdmin = computed(() => userStore.user?.roleId === 1)
const formatDate = (date) => { if (!date) return '-'; return (date + '').split(' ')[0] || date }
const goBack = () => { router.push({ path: '/workbench' }) }

const parseAttachments = (str) => {
  try { return str ? JSON.parse(str) : [] } catch (e) { return [] }
}

const downloadFile = (url, name) => { if (url) { const sep = url.includes('?') ? '&' : '?'; window.open(url + sep + 'name=' + encodeURIComponent(name || ''), '_blank') } }

const loadList = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/notebook/list', method: 'get', params: { userId: userStore.user?.id, isAdmin: isAdmin.value ? 1 : 0 } })
    if (res.code === 200) { noteList.value = res.data || [] }
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const openDialog = (row) => {
  if (row) {
    Object.assign(form, { id: row.id, title: row.title, content: row.content || '', attachments: parseAttachments(row.attachments) })
  } else {
    Object.assign(form, { id: null, title: '', content: '', attachments: [] })
  }
  dialogVisible.value = true
}

const pickNoteFile = () => {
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

const removeAttachment = (index) => { form.attachments.splice(index, 1) }

const handleSave = async () => {
  if (!form.title) { ElMessage.warning('请输入标题'); return }
  saving.value = true
  try {
    const data = { id: form.id, title: form.title, content: form.content, attachments: JSON.stringify(form.attachments), userId: userStore.user?.id, userName: userStore.user?.realName || userStore.user?.username }
    const res = await request({ url: '/notebook/save', method: 'post', data })
    if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadList() }
    else { ElMessage.error(res.message) }
  } catch (e) { ElMessage.error('保存失败') } finally { saving.value = false }
}

const handleDelete = async (id) => {
  try {
    const res = await request({ url: `/notebook/delete/${id}`, method: 'delete' })
    if (res.code === 200) { ElMessage.success('删除成功'); loadList() }
    else { ElMessage.error(res.message) }
  } catch (e) { ElMessage.error('删除失败') }
}

const viewNote = (row) => {
  viewData.title = row.title
  viewData.content = row.content || ''
  viewData.attachments = parseAttachments(row.attachments)
  viewVisible.value = true
}

onMounted(() => { loadList() })
</script>

<style scoped>
.notebook-container { padding: 8px; }
.page-header { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: 600; color: #1f2937; }
.clickable-title { color: #409eff; cursor: pointer; }
.clickable-title:hover { text-decoration: underline; }
.note-view-content { white-space: pre-wrap; word-break: break-word; font-size: 14px; line-height: 1.8; color: #374151; }
.view-attachments { margin-top: 16px; padding-top: 12px; border-top: 1px solid #ebeef5; }
.view-attachments-title { font-size: 14px; font-weight: 500; color: #606266; margin-bottom: 8px; }
.upload-area { display: flex; align-items: center; gap: 8px; }
.attachment-list { margin-top: 8px; }
.attachment-item { display: flex; align-items: center; gap: 6px; padding: 4px 0; }
.attachment-name { font-size: 13px; color: #606266; }
:deep(.el-table th) { background: #f5f7fa; color: #606266; font-weight: 600; }
:deep(.el-table td) { font-size: 14px; }
</style>
