<template>
  <div class="page-container">
    <div class="action-bar">
      <el-input v-model="search.keyword" placeholder="搜索标题" clearable style="width: 200px;" @clear="loadList" @keyup.enter="loadList" />
      <el-button type="primary" @click="loadList">搜索</el-button>
      <el-button type="success" @click="openDialog(null)">新增会议纪要</el-button>
    </div>
    <el-table :data="list" stripe border v-loading="loading" style="width: 100%;">
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="meetingDate" label="日期" width="110" />
      <el-table-column prop="userName" label="记录人" width="100" />
      <el-table-column label="操作" width="130" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="viewDetail(row)">查看</el-button>
          <el-button type="warning" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确定删除该纪要？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑会议纪要' : '新增会议纪要'" width="650px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="日期" prop="meetingDate">
          <el-date-picker v-model="form.meetingDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="12" placeholder="请输入会议纪要内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看弹窗 -->
    <el-dialog v-model="viewDialogVisible" :title="viewItem.title" width="650px" destroy-on-close>
      <div style="margin-bottom: 8px; color: #999; font-size: 13px;">
        日期：{{ viewItem.meetingDate }} | 记录人：{{ viewItem.userName }}
      </div>
      <div style="white-space: pre-wrap; line-height: 1.8;">{{ viewItem.content }}</div>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMeetingList, saveMeeting, deleteMeeting } from '@/api/meeting'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const search = reactive({ keyword: '' })
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, title: '', meetingDate: '', content: '' })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  meetingDate: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

const viewDialogVisible = ref(false)
const viewItem = reactive({ title: '', meetingDate: '', userName: '', content: '' })

const loadList = async () => {
  loading.value = true
  try {
    const res = await getMeetingList({ keyword: search.keyword })
    if (res.code === 200) list.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const openDialog = (row) => {
  if (row) Object.assign(form, row)
  else Object.assign(form, { id: null, title: '', meetingDate: '', content: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (formRef.value) {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
  }
  saving.value = true
  try {
    const res = await saveMeeting({ ...form })
    if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadList() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

const handleDelete = async (id) => {
  try {
    const res = await deleteMeeting(id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadList() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('保存失败') }
}

const viewDetail = (row) => {
  Object.assign(viewItem, row)
  viewDialogVisible.value = true
}

onMounted(() => loadList())
</script>

<style scoped>
.page-container { padding: 12px; }
.action-bar { display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; align-items: center; }
.table-wrapper { overflow-x: auto; -webkit-overflow-scrolling: touch; }
</style>
