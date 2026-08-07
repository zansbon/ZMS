<template>
  <div class="page-container">
    <div class="action-bar">
      <el-input v-model="search.keyword" placeholder="搜索申请人/项目" clearable style="width: 200px;" @clear="loadList" @keyup.enter="loadList" />
      <el-button type="primary" @click="loadList">搜索</el-button>
      <el-button type="success" @click="openDialog(null)">新增资料申请</el-button>
      <el-button v-if="userStore.isAdmin" type="warning" @click="openWatermarkDialog">水印设置</el-button>
    </div>
    <div class="table-wrapper">
    <el-table :data="list" stripe border v-loading="loading" style="width: 100%;">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="applicant" label="申请人" width="100" />
      <el-table-column prop="projectName" label="项目名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="docTypes" label="资料类型" min-width="120" show-overflow-tooltip />
      <el-table-column prop="applyDate" label="申请日期" width="110" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ row.status || '待审批' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="approveRemark" label="审批备注" min-width="120" show-overflow-tooltip />
      <el-table-column v-if="!isMobile" label="文件下载" width="200">
        <template #default="{ row }">
          <template v-if="row.status === '已通过' && row.watermarkedFiles">
            <el-button v-for="(url, i) in row.watermarkedFiles.split(',').filter(f=>f)" :key="i" type="primary" size="small" @click="downloadFile(url, getDocLabel(row.docTypes, i))">
              {{ getDocLabel(row.docTypes, i) }}
            </el-button>
          </template>
          <span v-else style="color:#c0c4cc;">--</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" :width="isMobile ? '80' : '130'" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === '待审批' && userStore.isAdmin">
            <el-button type="success" link size="small" @click="handleApprove(row, true)">通过</el-button>
            <el-button type="danger" link size="small" @click="handleApprove(row, false)">驳回</el-button>
          </template>
          <template v-else-if="row.status === '已通过' && !row.watermarkedFiles && userStore.isAdmin">
            <el-button type="warning" link size="small" @click="regenerateWatermark(row)">重新生成盖章</el-button>
          </template>
          <el-popconfirm title="确定删除该申请？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small" :disabled="row.status !== '待审批' && !userStore.isAdmin">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- 新增弹窗 -->
    <el-dialog v-model="dialogVisible" title="新增资料申请" width="550px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="申请人">
          <el-input :model-value="userStore.user?.realName || userStore.user?.username" disabled />
        </el-form-item>
        <el-form-item label="项目名称" required>
          <el-input v-model="form.projectName" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="资料类型" required>
          <el-checkbox-group v-model="form.docTypesList">
            <el-checkbox label="营业执照" value="营业执照" />
            <el-checkbox label="法人身份证" value="法人身份证" />
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="申请日期">
          <el-input :model-value="new Date().toLocaleDateString('zh-CN')" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 审批弹窗 -->
    <el-dialog v-model="approveDialogVisible" title="审批" width="450px" destroy-on-close>
      <el-form :model="approveForm" label-width="80px">
        <el-form-item label="审批备注">
          <el-input v-model="approveForm.remark" type="textarea" :rows="3" placeholder="请输入审批备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button :type="approveForm.approved ? 'success' : 'danger'" :loading="saving" @click="submitApprove">确定</el-button>
      </template>
    </el-dialog>

    <!-- 盖章文件预览与下载 -->
    <el-dialog v-model="previewVisible" title="盖章文件" width="650px" destroy-on-close>
      <div v-if="previewUrls.length > 0" style="display:flex;flex-wrap:wrap;gap:16px;justify-content:center;">
        <div v-for="(item, i) in previewUrls" :key="i" style="display:flex;flex-direction:column;align-items:center;gap:8px;">
          <el-image :src="item.url" style="max-width:280px;max-height:380px;border:1px solid #eee;border-radius:4px;" fit="contain" :preview-src-list="previewUrls.map(p=>p.url)" />
          <span style="font-size:13px;color:#606266;">{{ item.label }}</span>
          <el-button type="primary" size="small" @click="downloadFile(item.url, item.label)">下载</el-button>
        </div>
      </div>
      <el-empty v-else description="暂无盖章文件" />
    </el-dialog>
    <!-- 水印设置弹窗 -->
    <el-dialog v-model="watermarkDialogVisible" title="水印设置" width="500px" destroy-on-close>
      <el-form :model="watermarkForm" label-width="80px">
        <el-form-item label="水印角度">
          <el-slider v-model="watermarkForm.watermarkAngle" :min="-90" :max="90" :step="1" show-input />
        </el-form-item>
        <el-form-item label="透明度">
          <el-slider v-model="watermarkForm.watermarkOpacity" :min="0" :max="255" :step="1" show-input />
        </el-form-item>
        <el-form-item label="字体">
          <el-select v-model="watermarkForm.watermarkFont" style="width: 100%;">
            <el-option label="黑体 (SimHei)" value="SimHei" />
            <el-option label="微软雅黑 (Microsoft YaHei)" value="Microsoft YaHei" />
            <el-option label="楷体 (KaiTi)" value="KaiTi" />
            <el-option label="宋体 (SimSun)" value="SimSun" />
            <el-option label="Arial" value="Arial" />
            <el-option label="Times New Roman" value="Times New Roman" />
          </el-select>
        </el-form-item>
        <el-form-item label="字号">
          <el-slider v-model="watermarkForm.watermarkFontSize" :min="12" :max="120" :step="1" show-input />
        </el-form-item>
        <el-form-item label="预览文字">
          <el-input v-model="watermarkForm.previewText" placeholder="请输入预览文字" />
        </el-form-item>
      </el-form>
      <div style="text-align:center;margin-top:8px;">
        <el-button type="info" @click="fetchWatermarkPreview">预览</el-button>
        <el-button type="primary" :loading="watermarkSaving" @click="saveWatermarkSettings">保存设置</el-button>
      </div>
      <div v-if="watermarkPreviewUrl" style="margin-top:16px;text-align:center;">
        <img :src="watermarkPreviewUrl" style="width:100%;border:1px solid #dcdfe6;" />
      </div>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getMaterialApplyList, saveMaterialApply, deleteMaterialApply } from '@/api/material'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const isMobile = ref(false)
const loading = ref(false)
const saving = ref(false)
const list = ref([])
const search = reactive({ keyword: '' })
const dialogVisible = ref(false)
const approveDialogVisible = ref(false)
const previewVisible = ref(false)
const previewUrls = ref([])
const form = reactive({
  id: null, projectName: '', docTypesList: [], applyDate: ''
})
const approveForm = reactive({
  id: null, approved: true, remark: ''
})

const statusType = (status) => {
  const map = { '已通过': 'success', '已驳回': 'danger', '待审批': 'warning' }
  return map[status] || 'info'
}

const getDocLabel = (docTypes, index) => {
  const types = (docTypes || '').split(',').filter(f => f)
  return types[index] || '文件下载'
}

const loadList = async () => {
  loading.value = true
  try {
    const res = await getMaterialApplyList({ keyword: search.keyword })
    if (res.code === 200) list.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const openDialog = (row) => {
  Object.assign(form, { id: null, projectName: '', docTypesList: [], applyDate: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.projectName) { ElMessage.warning('请输入项目名称'); return }
  if (form.docTypesList.length === 0) { ElMessage.warning('请选择资料类型'); return }
  saving.value = true
  try {
    const res = await saveMaterialApply({
      projectName: form.projectName,
      docTypes: form.docTypesList.join(','),
      applyDate: form.applyDate || new Date().toISOString().slice(0, 10),
      applicant: userStore.user?.realName || userStore.user?.username,
      userId: userStore.user?.id
    })
    if (res.code === 200) { ElMessage.success('提交成功'); dialogVisible.value = false; loadList() }
    else ElMessage.error(res.message || '提交失败')
  } catch (e) { ElMessage.error('提交失败') }
  finally { saving.value = false }
}

const handleApprove = (row, approved) => {
  Object.assign(approveForm, { id: row.id, approved, remark: '' })
  approveDialogVisible.value = true
}

const submitApprove = async () => {
  saving.value = true
  try {
    const res = await saveMaterialApply({
      id: approveForm.id,
      status: approveForm.approved ? '已通过' : '已驳回',
      approveRemark: approveForm.remark,
      approverId: userStore.user?.id
    })
    if (res.code === 200) { ElMessage.success('审批成功'); approveDialogVisible.value = false; loadList() }
    else ElMessage.error(res.message || '审批失败')
  } catch (e) { ElMessage.error('审批失败') }
  finally { saving.value = false }
}

const previewWatermarked = (row) => {
  const files = row.watermarkedFiles || ''
  const labels = (row.docTypes || '').split(',').filter(f => f)
  previewUrls.value = files.split(',').filter(f => f).map((url, i) => ({ url, label: labels[i] ? labels[i] + '盖章' : '盖章文件' }))
  previewVisible.value = true
}

const downloadFile = (url, label) => {
  const a = document.createElement('a')
  a.href = url
  a.download = label + '.png'
  a.target = '_blank'
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
}

const regenerateWatermark = async (row) => {
  try {
    const res = await saveMaterialApply({ id: row.id, status: '已通过' })
    if (res.code === 200) { ElMessage.success('重新生成成功'); loadList() }
    else ElMessage.error(res.message || '生成失败')
  } catch (e) { ElMessage.error('生成失败') }
}

const handleDelete = async (id) => {
  try {
    const res = await deleteMaterialApply(id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadList() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('删除失败') }
}

// ========== 水印设置相关 ==========
const watermarkDialogVisible = ref(false)
const watermarkSaving = ref(false)
const watermarkPreviewUrl = ref('')
const watermarkForm = reactive({
  watermarkAngle: -30,
  watermarkOpacity: 60,
  watermarkFont: 'SimHei',
  watermarkFontSize: 48,
  previewText: '项目名称水印预览'
})

let previewTimer = null

const fetchWatermarkPreview = async () => {
  try {
    const res = await request.get('/material-apply/watermark-preview', {
      params: {
        angle: watermarkForm.watermarkAngle,
        opacity: watermarkForm.watermarkOpacity,
        font: watermarkForm.watermarkFont,
        fontSize: watermarkForm.watermarkFontSize,
        text: watermarkForm.previewText
      }
    })
    if (res.code === 200) {
      watermarkPreviewUrl.value = res.data
    }
  } catch (e) {
    console.error(e)
  }
}

const saveWatermarkSettings = async () => {
  watermarkSaving.value = true
  try {
    const res = await request.post('/material-apply/watermark-settings', {
      watermarkAngle: watermarkForm.watermarkAngle,
      watermarkOpacity: watermarkForm.watermarkOpacity,
      watermarkFont: watermarkForm.watermarkFont,
      watermarkFontSize: watermarkForm.watermarkFontSize
    })
    if (res.code === 200) {
      ElMessage.success('水印设置保存成功')
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    watermarkSaving.value = false
  }
}

const loadWatermarkSettings = async () => {
  try {
    const res = await request.get('/settings')
    if (res.code === 200 && res.data) {
      const settings = Array.isArray(res.data) ? res.data : []
      settings.forEach(item => {
        if (item.key === 'watermarkAngle') watermarkForm.watermarkAngle = Number(item.value) ?? -30
        if (item.key === 'watermarkOpacity') watermarkForm.watermarkOpacity = Number(item.value) ?? 60
        if (item.key === 'watermarkFont') watermarkForm.watermarkFont = item.value || 'SimHei'
        if (item.key === 'watermarkFontSize') watermarkForm.watermarkFontSize = Number(item.value) ?? 48
      })
    }
  } catch (e) {
    console.error(e)
  }
}

const openWatermarkDialog = async () => {
  await loadWatermarkSettings()
  watermarkPreviewUrl.value = ''
  watermarkDialogVisible.value = true
  fetchWatermarkPreview()
}

watch(
  () => [watermarkForm.watermarkAngle, watermarkForm.watermarkOpacity, watermarkForm.watermarkFont, watermarkForm.watermarkFontSize, watermarkForm.previewText],
  () => {
    if (!watermarkDialogVisible.value) return
    if (previewTimer) clearTimeout(previewTimer)
    previewTimer = setTimeout(() => {
      fetchWatermarkPreview()
    }, 500)
  }
)

onMounted(() => {
  isMobile.value = window.innerWidth <= 768
  window.addEventListener('resize', () => { isMobile.value = window.innerWidth <= 768 })
  loadList()
})
</script>

<style scoped>
.page-container { padding: 12px; }
.action-bar { display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; align-items: center; }
.table-wrapper {
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}
</style>
