<template>
  <div class="contract-container">
    <div class="tabs-container">
      <div 
        class="tab-item" 
        :class="{ active: currentContractType === 'sale' }"
        @click="switchTab('sale')"
      >
        销售合同
      </div>
      <div 
        class="tab-item" 
        :class="{ active: currentContractType === 'purchase' }"
        @click="switchTab('purchase')"
      >
        采购合同
      </div>
    </div>

    <div class="search-bar">
      <div class="search-left">
        <el-input 
          v-model="searchKeyword" 
          :placeholder="currentContractType === 'sale' ? '搜索销售合同名称/编号/项目名称' : '搜索采购合同名称/编号/项目名称'" 
          style="width: 100%; max-width: 350px" 
          clearable 
          @clear="loadContracts"
        />
        <el-button type="primary" @click="loadContracts">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>
      <el-button type="primary" @click="handleAdd" v-if="userStore.canAdd('contract')">
        新增{{ currentContractType === 'sale' ? '销售' : '采购' }}合同
      </el-button>
    </div>

    <div class="table-container">
      <div class="table-wrapper">
      <el-table :data="contractList" stripe v-loading="loading" border>
        <el-table-column prop="contractName" label="合同名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="contractCode" label="合同编号" width="140" />
        <el-table-column prop="projectName" label="关联项目" width="140" show-overflow-tooltip />
        <el-table-column :label="currentContractType === 'sale' ? '客户' : '供应商'" width="140" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.partyA }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="合同金额" width="140" align="right">
          <template #default="{ row }">
            <span :class="currentContractType === 'sale' ? 'amount-income' : 'amount-expense'">
              {{ currentContractType === 'sale' ? '+' : '-' }}¥{{ formatNumber(row.amount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="signDate" label="签订日期" width="120" align="center">
          <template #default="{ row }">
            {{ formatDate(row.signDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="expireDate" label="到期日期" width="120" align="center">
          <template #default="{ row }">
            {{ formatDate(row.expireDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">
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
    </div>

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[10, 20, 50, 100]"
        @change="loadContracts"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑合同' : '新增' + (currentContractType === 'sale' ? '销售' : '采购') + '合同'" width="700px" destroy-on-close>
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="合同类型" prop="contractType">
              <el-radio-group v-model="form.contractType" @change="onContractTypeChange">
                <el-radio-button label="sale">销售合同</el-radio-button>
                <el-radio-button label="purchase">采购合同</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同状态" prop="status">
              <el-select v-model="form.status" placeholder="选择状态" style="width: 100%">
                <el-option label="生效中" value="生效中" />
                <el-option label="已到期" value="已到期" />
                <el-option label="已终止" value="已终止" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="合同名称" prop="contractName">
              <el-input v-model="form.contractName" placeholder="请输入合同名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同编号" prop="contractCode">
              <el-input v-model="form.contractCode" placeholder="请输入合同编号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="关联项目" prop="projectId">
              <el-select v-model="form.projectId" placeholder="选择项目" style="width: 100%" filterable>
                <el-option v-for="item in projectList" :key="item.id" :label="item.projectName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="form.contractType === 'sale' ? '客户名称' : '供应商'" prop="partyA">
              <el-input v-model="form.partyA" :placeholder="form.contractType === 'sale' ? '请输入客户名称' : '请输入供应商名称'" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="合同金额" prop="amount">
              <el-input-number v-model="form.amount" :precision="2" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="签订日期" prop="signDate">
              <el-date-picker v-model="form.signDate" type="date" placeholder="选择签订日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="到期日期" prop="expireDate">
              <el-date-picker v-model="form.expireDate" type="date" placeholder="选择到期日期" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="备注" prop="description">
          <el-input v-model="form.description" type="textarea" rows="3" placeholder="请输入备注说明" />
        </el-form-item>

        <el-form-item label="附件" prop="attachmentUrl">
          <div class="attachment-upload">
            <el-upload
              v-if="!form.attachmentUrl"
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :on-change="handleAttachmentChange"
              :show-file-list="false"
              accept=".pdf,.doc,.docx"
            >
              <el-button type="primary">
                <el-icon><Upload /></el-icon>上传附件
              </el-button>
              <template #tip>
                <div class="el-upload__tip">支持 PDF、DOC、DOCX 格式</div>
              </template>
            </el-upload>
            <div v-else class="file-preview">
              <el-link type="primary" :href="form.attachmentUrl" target="_blank">
                <el-icon><Document /></el-icon> {{ getFileName(form.attachmentUrl) }}
              </el-link>
              <el-button link type="danger" @click="removeAttachment">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" width="620px" :show-close="true" class="detail-dialog-wrap" destroy-on-close>
      <div class="detail-card">
        <div class="detail-header">
          <div>
            <h2 class="detail-title">{{ detailData.contractName || '合同详情' }}</h2>
            <div class="detail-code" v-if="detailData.contractCode">{{ detailData.contractCode }}</div>
          </div>
          <el-tag :type="detailData.status === '生效中' ? 'success' : detailData.status === '已终止' ? 'danger' : 'info'" effect="dark" size="large" round>{{ detailData.status || '-' }}</el-tag>
        </div>
        <div class="detail-grid">
          <div class="detail-cell">
            <span class="cell-label">合同类型</span>
            <span class="cell-value">{{ detailData.contractType === 'sale' ? '销售合同' : '采购合同' }}</span>
          </div>
          <div class="detail-cell">
            <span class="cell-label">关联项目</span>
            <span class="cell-value">{{ detailData.projectName || '-' }}</span>
          </div>
          <div class="detail-cell">
            <span class="cell-label">{{ detailData.contractType === 'sale' ? '客户' : '供应商' }}</span>
            <span class="cell-value">{{ detailData.partyA || '-' }}</span>
          </div>
          <div class="detail-cell amount-cell">
            <span class="cell-label">合同金额</span>
            <span class="cell-value amount">¥{{ formatNumber(detailData.amount) }}</span>
          </div>
          <div class="detail-cell">
            <span class="cell-label">签订日期</span>
            <span class="cell-value">{{ formatDate(detailData.signDate) }}</span>
          </div>
          <div class="detail-cell">
            <span class="cell-label">到期日期</span>
            <span class="cell-value">{{ formatDate(detailData.expireDate) }}</span>
          </div>
        </div>
        <div class="detail-bottom">
          <div class="bottom-row">
            <span class="cell-label">附件</span>
            <a v-if="detailData.attachmentUrl" :href="detailData.attachmentUrl" target="_blank" class="attach-link">查看附件</a>
            <span v-else class="no-data">无</span>
          </div>
          <div class="bottom-row" v-if="detailData.description">
            <span class="cell-label">备注</span>
            <span class="remark-text">{{ detailData.description }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  House, Folder, Document, Timer, Money, User, Setting,
  ArrowDown, SwitchButton, Van, Tickets, Notebook, Box, Files,
  Search, Edit, Delete, View, Upload
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const currentContractType = ref('sale')
const loading = ref(false)
const searchKeyword = ref('')
const contractList = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailData = ref({})
const isEdit = ref(false)
const formRef = ref(null)

const rules = {
  contractName: [{ required: true, message: '请输入合同名称', trigger: 'blur' }],
  contractCode: [{ required: true, message: '请输入合同编号', trigger: 'blur' }],
  projectId: [{ required: true, message: '请选择关联项目', trigger: 'change' }],
  partyA: [{ required: true, message: '请输入合作方名称', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入合同金额', trigger: 'blur' }],
  signDate: [{ required: true, message: '请选择签订日期', trigger: 'change' }],
  expireDate: [{ required: true, message: '请选择到期日期', trigger: 'change' }]
}

const form = reactive({
  id: null,
  contractName: '',
  contractCode: '',
  projectId: null,
  projectName: '',
  partyA: '',
  partyB: '',
  amount: 0,
  signDate: null,
  expireDate: null,
  status: '生效中',
  description: '',
  contractType: 'sale',
  attachmentUrl: ''
})

const projectList = ref([])

const formatNumber = (num) => {
  if (!num) return '0.00'
  return Number(num).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const getStatusType = (status) => {
  const map = { '生效中': 'success', '已到期': 'warning', '已终止': 'info' }
  return map[status] || 'info'
}

const getFileName = (url) => {
  if (!url) return ''
  const parts = url.split('/')
  return parts[parts.length - 1] || url
}

const loadContracts = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/contract/list',
      method: 'get',
      params: {
        current: page.value,
        size: pageSize.value,
        keyword: searchKeyword.value,
        contractType: currentContractType.value
      }
    })
    if (res.code === 200) {
      contractList.value = res.data?.records || res.data?.list || []
      total.value = res.data?.total || 0
    } else {
      ElMessage.error(res.message || '加载合同列表失败')
    }
  } catch (e) {
    console.error('加载合同列表失败', e)
    ElMessage.error('加载合同列表失败')
  } finally {
    loading.value = false
  }
}

const loadProjectList = async () => {
  try {
    const res = await request({ 
      url: '/project/list', 
      method: 'get',
      params: { page: 1, size: 9999 }
    })
    if (res.code === 200) {
      projectList.value = res.data?.records || res.data || []
    }
  } catch (e) {
    console.error('加载项目列表失败', e)
  }
}

const switchTab = (type) => {
  currentContractType.value = type
  page.value = 1
  loadContracts()
}

const onContractTypeChange = () => {
  form.partyA = ''
}

const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.contractName = ''
  form.contractCode = ''
  form.projectId = null
  form.projectName = ''
  form.partyA = ''
  form.partyB = ''
  form.amount = 0
  form.signDate = null
  form.expireDate = null
  form.status = '生效中'
  form.description = ''
  form.contractType = currentContractType.value
  form.attachmentUrl = ''
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  if (row.signDate) form.signDate = new Date(row.signDate)
  if (row.expireDate) form.expireDate = new Date(row.expireDate)
  dialogVisible.value = true
}

const handleView = (row) => {
  detailData.value = { ...row }
  detailVisible.value = true
}

const handleAttachmentChange = (file) => {
  const mockUrl = `/uploads/contract_${Date.now()}_${file.name}`
  form.attachmentUrl = mockUrl
  ElMessage.success('附件上传成功')
}

const removeAttachment = () => {
  form.attachmentUrl = ''
  ElMessage.success('附件已删除')
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    const selectedProject = projectList.value.find(p => p.id === form.projectId)
    const submitData = {
      ...form,
      projectName: selectedProject?.projectName || '',
      signDate: form.signDate ? formatDate(form.signDate) : null,
      expireDate: form.expireDate ? formatDate(form.expireDate) : null
    }
    
    if (isEdit.value) {
      await request({ url: '/contract/update', method: 'put', data: submitData })
      ElMessage.success('修改成功')
    } else {
      await request({ url: '/contract/save', method: 'post', data: submitData })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadContracts()
  } catch (e) {
    console.error('保存合同失败', e)
    ElMessage.error('保存失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除合同"${row.contractName}"吗？`,
      '确认删除',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await request({ url: `/contract/delete/${row.id}`, method: 'delete' })
    ElMessage.success('删除成功')
    loadContracts()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除合同失败', e)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadProjectList()
  loadContracts()
})
</script>

<style scoped>
.contract-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.tabs-container {
  display: flex;
  border-bottom: 1px solid #e4e7ed;
  background: #fff;
  padding: 0 20px;
  margin: -20px -20px 20px -20px;
}

.tab-item {
  padding: 16px 24px;
  cursor: pointer;
  font-size: 14px;
  color: #606266;
  border-bottom: 2px solid transparent;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 6px;
}

.tab-item:hover {
  color: #409eff;
}

.tab-item.active {
  color: #409eff;
  border-bottom-color: #409eff;
  font-weight: 500;
}

.search-bar {
  background: #fff;
  padding: 16px 20px;
  border-radius: 4px;
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-left {
  display: flex;
  gap: 12px;
  align-items: center;
}

.table-container {
  background: #fff;
  border-radius: 4px;
  padding: 20px;
}

.pagination-container {
  background: #fff;
  padding: 16px 20px;
  border-radius: 4px;
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.amount-income {
  color: #67c23a;
  font-weight: 600;
}

.amount-expense {
  color: #f56c6c;
  font-weight: 600;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.attachment-upload {
  display: flex;
  align-items: center;
}

.file-preview {
  display: flex;
  align-items: center;
  gap: 12px;
}

:deep(.el-table th) {
  background: #f5f7fa;
  color: #606266;
  font-weight: 600;
}

.detail-card {
  margin: -20px;
}

.detail-header {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  padding: 24px 28px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #fff;
}

.detail-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #fff;
}

.detail-code {
  font-size: 13px;
  color: rgba(255,255,255,0.7);
  margin-top: 4px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  border-bottom: 1px solid #ebeef5;
}

.detail-cell {
  padding: 16px 28px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  border-right: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
}

.detail-cell:nth-child(even) {
  border-right: none;
}

.detail-cell:nth-last-child(-n+2) {
  border-bottom: none;
}

.detail-cell.amount-cell {
  background: #f0f7ff;
}

.cell-label {
  font-size: 12px;
  color: #909399;
}

.cell-value {
  font-size: 15px;
  color: #303133;
  font-weight: 500;
}

.cell-value.amount {
  font-size: 24px;
  color: #409eff;
  font-weight: 700;
}

.detail-bottom {
  padding: 0;
}

.bottom-row {
  padding: 16px 28px;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  border-top: 1px solid #ebeef5;
}

.bottom-row .cell-label {
  flex-shrink: 0;
  min-width: 36px;
}

.attach-link {
  color: #409eff;
  font-size: 14px;
  text-decoration: none;
}

.attach-link:hover {
  text-decoration: underline;
}

.no-data {
  color: #c0c4cc;
  font-size: 14px;
}

.remark-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

:deep(.detail-dialog-wrap .el-dialog__header) {
  padding: 0;
  margin: 0;
  display: none;
}

:deep(.detail-dialog-wrap .el-dialog__body) {
  padding: 0;
}

:deep(.detail-dialog-wrap .el-dialog) {
  border-radius: 12px;
  overflow: hidden;
}
</style>