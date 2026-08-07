<template>
  <div class="page-container">
    <div class="action-bar">
      <el-input v-model="search.keyword" placeholder="搜索姓名" clearable style="width: 200px;" @clear="loadList" @keyup.enter="loadList" />
      <el-button type="primary" @click="loadList">搜索</el-button>
      <el-button type="success" @click="openDialog(null)">新增考勤</el-button>
    </div>
    <div class="table-wrapper">
    <el-table :data="list" stripe border v-loading="loading" style="width: 100%;">
      <el-table-column prop="userName" label="姓名" width="100" />
      <el-table-column prop="absenceDate" label="日期" width="110" />
      <el-table-column prop="period" label="时段" width="80">
        <template #default="{ row }">
          <el-tag size="small">{{ row.period }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="事由" min-width="150" show-overflow-tooltip />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确定删除该记录？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑考勤' : '新增考勤'" width="480px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="姓名" prop="userName">
          <el-select v-model="form.userName" placeholder="请选择" style="width: 100%;" filterable>
            <el-option v-for="u in userList" :key="u.id" :label="u.realName || u.username" :value="u.realName || u.username" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="absenceDate">
          <el-date-picker v-model="form.absenceDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="时段" prop="period">
          <el-select v-model="form.period" placeholder="请选择" style="width: 100%;">
            <el-option label="上午" value="上午" />
            <el-option label="下午" value="下午" />
            <el-option label="全天" value="全天" />
          </el-select>
        </el-form-item>
        <el-form-item label="事由">
          <el-input v-model="form.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAbsenceList, saveAbsence, deleteAbsence } from '@/api/absence'
import request from '@/utils/request'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const userList = ref([])
const search = reactive({ keyword: '' })
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, userName: '', absenceDate: '', period: '', remark: '' })
const rules = {
  userName: [{ required: true, message: '请选择姓名', trigger: 'change' }],
  absenceDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  period: [{ required: true, message: '请选择时段', trigger: 'change' }]
}

const loadList = async () => {
  loading.value = true
  try {
    const res = await getAbsenceList({ keyword: search.keyword })
    if (res.code === 200) list.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const loadUserList = async () => {
  try {
    const res = await request({ url: '/user/list', method: 'get' })
    if (res.code === 200) userList.value = res.data || []
  } catch (e) { console.error(e) }
}

const openDialog = (row) => {
  if (row) Object.assign(form, row)
  else Object.assign(form, { id: null, userName: '', absenceDate: '', period: '', remark: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (formRef.value) {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
  }
  saving.value = true
  try {
    const res = await saveAbsence({ ...form })
    if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadList() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

const handleDelete = async (id) => {
  try {
    const res = await deleteAbsence(id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadList() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('保存失败') }
}

onMounted(() => { loadList(); loadUserList() })
</script>

<style scoped>
.page-container { padding: 12px; }
.action-bar { display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; align-items: center; }
.table-wrapper {
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}
</style>
