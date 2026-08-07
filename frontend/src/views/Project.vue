<template>
  <div class="project-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>项目管理</span>
          <el-button type="primary" @click="handleAdd" v-if="userStore.canAdd('project')">新增项目</el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-input v-model="searchKeyword" placeholder="搜索项目名称/编号/负责人" style="width: 300px" clearable @clear="loadProjects" />
        <el-button type="primary" @click="loadProjects">搜索</el-button>
      </div>

      <div class="table-wrapper">
      <el-table :data="projectList" stripe v-loading="loading" border>
        <el-table-column prop="projectName" label="项目名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="projectCode" label="项目编号" width="120" />
        <el-table-column prop="projectType" label="项目类型" width="100" />
        <el-table-column prop="managerName" label="负责人" width="100" />
        <el-table-column label="项目进度" width="200">
          <template #default="{ row }">
            <div class="process-preview">
              <el-tag v-for="step in getProcessSteps(row.projectProcess)" :key="step" size="small" type="success" style="margin: 2px">
                {{ step }}
              </el-tag>
              <span v-if="!row.projectProcess" class="no-process">未设置</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="110">
          <template #default="{ row }">
            {{ formatDate(row.startDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="endDate" label="结束日期" width="110">
          <template #default="{ row }">
            {{ formatDate(row.endDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="budget" label="预算" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.budget) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="router.push('/project-detail/' + row.id)">
              <el-icon><View /></el-icon>查看
            </el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      </div>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        class="pagination"
        @change="loadProjects"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑项目' : '新增项目'" width="700px">
      <el-form :model="form" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目名称" prop="projectName">
              <el-input v-model="form.projectName" placeholder="请输入项目名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目编号" prop="projectCode">
              <el-input v-model="form.projectCode" placeholder="请输入项目编号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目类型" prop="projectType">
              <el-select v-model="form.projectType" placeholder="选择类型" style="width: 100%">
                <el-option label="设备销售" value="设备销售" />
                <el-option label="软件销售" value="软件销售" />
                <el-option label="运维服务" value="运维服务" />
                <el-option label="系统集成" value="系统集成" />
                <el-option label="弱电智能化" value="弱电智能化" />
                <el-option label="咨询服务" value="咨询服务" />
                <el-option label="数据中心" value="数据中心" />
                <el-option label="软件开发" value="软件开发" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="负责人" prop="managerName">
              <el-input v-model="form.managerName" placeholder="请输入负责人" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始日期" prop="startDate">
              <el-date-picker v-model="form.startDate" type="date" placeholder="选择开始日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期" prop="endDate">
              <el-date-picker v-model="form.endDate" type="date" placeholder="选择结束日期" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="预算" prop="budget">
              <el-input-number v-model="form.budget" :precision="2" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="成本预估" prop="estimatedCost">
              <el-input-number v-model="form.estimatedCost" :precision="2" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="选择状态" style="width: 100%">
                <el-option label="进行中" value="进行中" />
                <el-option label="已完成" value="已完成" />
                <el-option label="已暂停" value="已暂停" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="项目进度" prop="projectProcess">
          <ProjectProcess v-model="form.projectProcess" />
        </el-form-item>
        <el-form-item label="项目附件">
          <div class="attachment-upload-section">
            <!-- 方案上传 -->
            <div class="upload-row">
              <span class="upload-label">方案</span>
              <el-upload
                v-if="!getAttachmentByType('invoice')"
                class="upload-inline"
                action="#"
                :auto-upload="false"
                :on-change="(file) => handleAttachmentChange(file, 'invoice')"
                :show-file-list="false"
                accept=".pdf,.jpg,.jpeg,.png"
              >
                <el-button size="small" type="primary">
                  <el-icon><Upload /></el-icon>上传
                </el-button>
              </el-upload>
              <template v-else>
                <el-link type="primary" size="small" @click="previewAttachment('invoice')">
                  {{ getAttachmentByType('invoice').name }}
                </el-link>
                <el-button link type="danger" size="small" @click="removeAttachment('invoice')">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </template>
            </div>
            
            <!-- 成本上传 -->
            <div class="upload-row">
              <span class="upload-label">成本</span>
              <el-upload
                v-if="!getAttachmentByType('contract')"
                class="upload-inline"
                action="#"
                :auto-upload="false"
                :on-change="(file) => handleAttachmentChange(file, 'contract')"
                :show-file-list="false"
                accept=".pdf,.doc,.docx"
              >
                <el-button size="small" type="primary">
                  <el-icon><Upload /></el-icon>上传
                </el-button>
              </el-upload>
              <template v-else>
                <el-link type="primary" size="small" @click="previewAttachment('contract')">
                  {{ getAttachmentByType('contract').name }}
                </el-link>
                <el-button link type="danger" size="small" @click="removeAttachment('contract')">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </template>
            </div>
            
            <!-- 验收单上传 -->
            <div class="upload-row">
              <span class="upload-label">验收单</span>
              <el-upload
                v-if="!getAttachmentByType('acceptance')"
                class="upload-inline"
                action="#"
                :auto-upload="false"
                :on-change="(file) => handleAttachmentChange(file, 'acceptance')"
                :show-file-list="false"
                accept=".pdf,.jpg,.jpeg,.png"
              >
                <el-button size="small" type="primary">
                  <el-icon><Upload /></el-icon>上传
                </el-button>
              </el-upload>
              <template v-else>
                <el-link type="primary" size="small" @click="previewAttachment('acceptance')">
                  {{ getAttachmentByType('acceptance').name }}
                </el-link>
                <el-button link type="danger" size="small" @click="removeAttachment('acceptance')">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </template>
            </div>
            
            <!-- 其他附件上传 -->
            <div class="upload-row">
              <span class="upload-label">其他</span>
              <el-upload
                v-if="!getAttachmentByType('other')"
                class="upload-inline"
                action="#"
                :auto-upload="false"
                :on-change="(file) => handleAttachmentChange(file, 'other')"
                :show-file-list="false"
                accept=".pdf,.doc,.docx,.xls,.xlsx,.jpg,.jpeg,.png"
              >
                <el-button size="small" type="primary">
                  <el-icon><Upload /></el-icon>上传
                </el-button>
              </el-upload>
              <template v-else>
                <el-link type="primary" size="small" @click="previewAttachment('other')">
                  {{ getAttachmentByType('other').name }}
                </el-link>
                <el-button link type="danger" size="small" @click="removeAttachment('other')">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </template>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="项目说明" prop="description">
          <el-input v-model="form.description" type="textarea" rows="3" placeholder="请输入项目说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看弹窗 -->
    <el-dialog v-model="viewDialogVisible" title="项目详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="项目名称">{{ viewForm.projectName }}</el-descriptions-item>
        <el-descriptions-item label="项目编号">{{ viewForm.projectCode }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">{{ viewForm.projectType }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ viewForm.managerName }}</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ formatDate(viewForm.startDate) }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ formatDate(viewForm.endDate) }}</el-descriptions-item>
        <el-descriptions-item label="预算">¥{{ formatNumber(viewForm.budget) }}</el-descriptions-item>
        <el-descriptions-item label="成本预估">¥{{ formatNumber(viewForm.estimatedCost) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="viewForm.status === '已完成' ? 'success' : viewForm.status === '已暂停' ? 'warning' : 'primary'">
            {{ viewForm.status }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <div class="process-section">
        <div class="section-title">项目进度</div>
        <ProjectProcess v-model="viewForm.projectProcess" @change="handleViewProcessChange" />
      </div>
      
      <div class="attachment-section">
        <div class="section-title">项目附件</div>
        <div class="attachment-list">
          <div v-for="(file, index) in viewForm.attachmentList" :key="index" class="attachment-item">
            <el-link type="primary" @click="downloadFile(file.url, file.name)">
              <el-icon><Document /></el-icon>{{ file.name }}
            </el-link>
          </div>
          <div v-if="!viewForm.attachmentList || viewForm.attachmentList.length === 0" class="no-attachment">
            暂无附件
          </div>
        </div>
      </div>
      
      <el-descriptions :column="1" border>
        <el-descriptions-item label="项目说明">{{ viewForm.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="机密信息" v-if="userStore.canView('project_confidential')">{{ viewForm.confidential || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, Edit, Delete, Document, Upload } from '@element-plus/icons-vue'
import request from '@/utils/request'
import ProjectProcess from '@/components/ProjectProcess.vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const route = useRoute()
const router = useRouter()

const loading = ref(false)
const searchKeyword = ref('')
const projectList = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const isEdit = ref(false)

const form = reactive({
  id: null,
  projectName: '',
  projectCode: '',
  projectType: '',
  managerId: null,
  managerName: '',
  startDate: null,
  endDate: null,
  budget: 0,
  estimatedCost: 0,
  status: '进行中',
  projectProcess: '',
  attachmentList: [],
  description: ''
})

const viewForm = reactive({
  id: null,
  projectName: '',
  projectCode: '',
  projectType: '',
  managerName: '',
  startDate: null,
  endDate: null,
  budget: 0,
  estimatedCost: 0,
  status: '',
  projectProcess: '',
  attachmentList: [],
  description: ''
})

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const formatNumber = (num) => {
  if (!num) return '0.00'
  return Number(num).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const getProcessSteps = (processStr) => {
  if (!processStr) return []
  return processStr.split(',').filter(s => s)
}

const loadProjects = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/project/list',
      method: 'get',
      params: {
        current: page.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    if (res.code === 200) {
      projectList.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载项目列表失败', e)
  } finally {
    loading.value = false
  }
  return Promise.resolve()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    projectName: '',
    projectCode: '',
    projectType: '',
    managerId: null,
    managerName: '',
    startDate: null,
    endDate: null,
    budget: 0,
    estimatedCost: 0,
    status: '进行中',
    projectProcess: '',
    attachmentList: [],
    description: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  // 解析附件JSON字符串
  let attachmentList = []
  if (row.attachmentUrls) {
    try {
      attachmentList = JSON.parse(row.attachmentUrls)
    } catch (e) {
      console.error('解析附件失败:', e)
    }
  }
  Object.assign(form, { ...row, attachmentList })
  dialogVisible.value = true
}

const handleView = (row) => {
  // 解析附件JSON字符串
  let attachmentList = []
  if (row.attachmentUrls) {
    try {
      attachmentList = JSON.parse(row.attachmentUrls)
    } catch (e) {
      console.error('解析附件失败:', e)
    }
  }
  Object.assign(viewForm, { ...row, attachmentList })
  viewDialogVisible.value = true
}

const handleSave = async () => {
  try {
    const data = { ...form }
    if (data.startDate) {
      data.startDate = formatDate(data.startDate)
    }
    if (data.endDate) {
      data.endDate = formatDate(data.endDate)
    }
    
    // 上传附件
    if (data.attachmentList && data.attachmentList.length > 0) {
      const uploadedAttachments = []
      for (const item of data.attachmentList) {
        if (item.file && item.file instanceof File) {
          // 需要上传的文件
          const formData = new FormData()
          formData.append('file', item.file)
          const uploadRes = await request({
            url: '/upload',
            method: 'post',
            data: formData,
            headers: { 'Content-Type': 'multipart/form-data' }
          })
          if (uploadRes.code === 200) {
            uploadedAttachments.push({
              type: item.type,
              name: item.name,
              url: uploadRes.data.url
            })
          }
        } else if (item.url) {
          // 已存在的附件
          uploadedAttachments.push(item)
        }
      }
      data.attachmentList = uploadedAttachments
    }
    
    // 将附件列表转为JSON字符串存储
    if (data.attachmentList && data.attachmentList.length > 0) {
      data.attachmentUrls = JSON.stringify(data.attachmentList)
    } else {
      data.attachmentUrls = ''
    }
    
    if (isEdit.value) {
      await request({ url: '/project/update', method: 'put', data })
      ElMessage.success('修改成功')
    } else {
      await request({ url: '/project/save', method: 'post', data })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadProjects()
  } catch (e) {
    console.error('保存失败:', e)
    ElMessage.error('保存失败: ' + (e.message || e))
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该项目吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request({ url: `/project/delete/${row.id}`, method: 'delete' })
    ElMessage.success('删除成功')
    loadProjects()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleViewProcessChange = async (steps) => {
  try {
    const data = {
      id: viewForm.id,
      projectProcess: steps.join(',')
    }
    await request({ url: '/project/update', method: 'put', data })
    ElMessage.success('项目进度更新成功')
    loadProjects()
  } catch (e) {
    ElMessage.error('更新失败')
  }
}

// 附件相关方法
const getAttachmentByType = (type) => {
  if (!form.attachmentList || form.attachmentList.length === 0) return null
  return form.attachmentList.find(item => item.type === type)
}

const handleAttachmentChange = (file, type) => {
  if (!form.attachmentList) {
    form.attachmentList = []
  }
  // 移除同类型的旧附件
  const index = form.attachmentList.findIndex(item => item.type === type)
  if (index > -1) {
    form.attachmentList.splice(index, 1)
  }
  // 添加新附件
  form.attachmentList.push({
    type: type,
    name: file.name,
    file: file.raw
  })
}

const previewAttachment = (type) => {
  const attachment = getAttachmentByType(type)
  if (attachment && attachment.url) {
    window.open(attachment.url, '_blank')
  } else {
    ElMessage.info('暂无可预览的附件')
  }
}

const removeAttachment = (type) => {
  if (!form.attachmentList) return
  const index = form.attachmentList.findIndex(item => item.type === type)
  if (index > -1) {
    form.attachmentList.splice(index, 1)
    ElMessage.success('附件已移除')
  }
}

const downloadFile = (url, name) => {
  if (url) {
    const link = document.createElement('a')
    link.href = url
    link.download = name || 'download'
    link.click()
  } else {
    ElMessage.info('暂无可下载的附件')
  }
}

onMounted(() => {
  loadProjects()
  // 检查是否有编辑参数，从详情页跳转过来
  const editId = route.query.editId
  if (editId) {
    const project = projectList.value.find(p => p.id == editId)
    if (project) {
      handleEdit(project)
    } else {
      // 如果列表中还没有该项目，先加载列表再编辑
      loadProjects().then(() => {
        const p = projectList.value.find(p => p.id == editId)
        if (p) handleEdit(p)
      })
    }
  }
})
</script>

<style scoped>
.project-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  margin-bottom: 20px;
  display: flex;
  gap: 12px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.process-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.no-process {
  color: #909399;
  font-size: 12px;
}

.process-section {
  margin: 16px 0;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
}

.attachment-section {
  margin: 16px 0;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
}

.section-title {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  margin-bottom: 8px;
}

.attachment-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.attachment-upload-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 4px;
}

.upload-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.upload-label {
  width: 60px;
  color: #606266;
  font-size: 14px;
  font-weight: 500;
}

.upload-inline {
  display: inline-block;
}

.file-size {
  font-size: 12px;
  color: #909399;
}

.selected-files {
  margin-top: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
}

.file-count {
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
}

.file-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 8px;
  background: #fff;
  border-radius: 4px;
  margin-bottom: 4px;
}

.file-item .file-name {
  font-size: 13px;
  color: #303133;
}

.no-attachment {
  color: #909399;
  font-size: 12px;
}

.upload-section {
  width: 100%;
}

.table-wrapper {
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}
</style>
