<template>
  <div class="project-detail-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-button @click="goBack" :icon="ArrowLeft" circle />
            <span>{{ project.projectName || '项目详情' }}</span>
          </div>
          <div class="header-right">
            <el-tag :type="getStatusType(project.status)" style="margin-right: 8px;">{{ getStatusText(project.status) }}</el-tag>
            <el-button type="primary" @click="handleEdit">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
          </div>
        </div>
      </template>

      <!-- 基本信息 -->
      <el-descriptions :column="isMobile ? 1 : 3" border size="small" v-loading="loading">
        <el-descriptions-item label="项目名称">{{ project.projectName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="项目编号">{{ project.projectCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">{{ project.projectType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ project.managerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ formatDate(project.startDate) }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ formatDate(project.endDate) }}</el-descriptions-item>
        <el-descriptions-item label="预算">¥{{ formatNumber(project.budget) }}</el-descriptions-item>
      </el-descriptions>

      <!-- 项目进度流程图 -->
      <div v-if="project.projectProcess" style="margin-top: 12px;">
        <ProjectProcess :modelValue="project.projectProcess" readonly />
      </div>

      <!-- Tab 区域 -->
      <el-tabs v-model="activeTab" style="margin-top: 16px;" @tab-change="onTabChange">
        <!-- 项目说明 -->
        <el-tab-pane label="项目说明" name="info">
          <div class="tab-content">
            <div v-if="project.description" class="description-text">{{ project.description }}</div>
            <div v-else class="empty-text">暂无项目说明</div>
          </div>
        </el-tab-pane>

        <!-- 项目附件 -->
        <el-tab-pane label="项目附件" name="attachment">
          <div class="tab-content">
            <div class="attachment-list">
              <div v-for="type in attachmentTypes" :key="type.key" class="attachment-item">
                <div class="attachment-label">{{ type.label }}</div>
                <div class="attachment-content">
                  <template v-if="getAttachmentByType(type.key)">
                    <el-link type="primary" @click="previewAttachment(type.key)">
                      <el-icon><Document /></el-icon>
                      {{ getAttachmentByType(type.key).name }}
                    </el-link>
                    <el-button type="primary" link size="small" @click="downloadAttachment(type.key)">
                      <el-icon><Download /></el-icon>下载
                    </el-button>
                  </template>
                  <span v-else class="no-data">暂无</span>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 销售合同 -->
        <el-tab-pane label="销售合同" name="saleContract">
          <div class="tab-content">
            <div class="summary-bar" v-if="saleContractTotal > 0">
              <span>合同合计：<strong>¥{{ formatNumber(saleContractTotal) }}</strong></span>
            </div>
            <el-table :data="saleContracts" border stripe size="small" v-loading="contractLoading">
              <el-table-column type="index" label="序号" width="60" align="center" />
              <el-table-column prop="contractName" label="合同名称" min-width="140" show-overflow-tooltip />
              <el-table-column prop="contractCode" label="合同编号" width="120" />
              <el-table-column prop="partyA" label="甲方" width="120" show-overflow-tooltip />
              <el-table-column prop="amount" label="金额" width="110" align="right">
                <template #default="{ row }">¥{{ formatNumber(row.amount) }}</template>
              </el-table-column>
              <el-table-column prop="signDate" label="签订日期" width="110" align="center">
                <template #default="{ row }">{{ formatDate(row.signDate) }}</template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.status === '生效中' ? 'success' : 'info'" size="small">{{ row.status || '-' }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
            <div v-if="!contractLoading && saleContracts.length === 0" class="empty-text">暂无销售合同</div>
          </div>
        </el-tab-pane>

        <!-- 收款记录 -->
        <el-tab-pane label="收款记录" name="receipt">
          <div class="tab-content">
            <div class="summary-bar" v-if="receiptTotal > 0">
              <span>收款合计：<strong>¥{{ formatNumber(receiptTotal) }}</strong></span>
              <span style="margin-left: 24px; color: #e6a23c;">未收款金额：<strong>¥{{ formatNumber(saleContractTotal - receiptTotal) }}</strong></span>
            </div>
            <div class="table-wrapper">
            <el-table :data="receipts" border stripe size="small" v-loading="receiptLoading">
              <el-table-column type="index" label="序号" width="60" align="center" />
              <el-table-column prop="payer" label="付款方" width="120" show-overflow-tooltip />
              <el-table-column prop="amount" label="金额" width="110" align="right">
                <template #default="{ row }">¥{{ formatNumber(row.amount) }}</template>
              </el-table-column>
              <el-table-column prop="receiptDate" label="收款日期" width="110" align="center">
                <template #default="{ row }">{{ formatDate(row.receiptDate) }}</template>
              </el-table-column>
              <el-table-column prop="paymentMethod" label="收款方式" width="100" align="center" />
              <el-table-column prop="description" label="备注" min-width="140" show-overflow-tooltip />
            </el-table>
            </div>
            <div v-if="!receiptLoading && receipts.length === 0" class="empty-text">暂无收款记录</div>
          </div>
        </el-tab-pane>

        <!-- 采购合同 -->
        <el-tab-pane label="采购合同" name="purchaseContract">
          <div class="tab-content">
            <div class="summary-bar" v-if="purchaseContractTotal > 0">
              <span>合同合计：<strong>¥{{ formatNumber(purchaseContractTotal) }}</strong></span>
            </div>
            <el-table :data="purchaseContracts" border stripe size="small" v-loading="contractLoading">
              <el-table-column type="index" label="序号" width="60" align="center" />
              <el-table-column prop="contractName" label="合同名称" min-width="140" show-overflow-tooltip />
              <el-table-column prop="contractCode" label="合同编号" width="120" />
              <el-table-column prop="partyB" label="乙方" width="120" show-overflow-tooltip />
              <el-table-column prop="amount" label="金额" width="110" align="right">
                <template #default="{ row }">¥{{ formatNumber(row.amount) }}</template>
              </el-table-column>
              <el-table-column prop="signDate" label="签订日期" width="110" align="center">
                <template #default="{ row }">{{ formatDate(row.signDate) }}</template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.status === '生效中' ? 'success' : 'info'" size="small">{{ row.status || '-' }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
            <div v-if="!contractLoading && purchaseContracts.length === 0" class="empty-text">暂无采购合同</div>
          </div>
        </el-tab-pane>

        <!-- 付款记录 -->
        <el-tab-pane label="付款记录" name="payment">
          <div class="tab-content">
            <div class="summary-bar" v-if="paymentTotal > 0">
              <span>付款合计：<strong>¥{{ formatNumber(paymentTotal) }}</strong></span>
            </div>
            <el-table :data="payments" border stripe size="small" v-loading="paymentLoading">
              <el-table-column type="index" label="序号" width="60" align="center" />
              <el-table-column prop="payee" label="收款方" width="120" show-overflow-tooltip />
              <el-table-column prop="amount" label="金额" width="110" align="right">
                <template #default="{ row }">¥{{ formatNumber(row.amount) }}</template>
              </el-table-column>
              <el-table-column prop="paymentDate" label="付款日期" width="110" align="center">
                <template #default="{ row }">{{ formatDate(row.paymentDate) }}</template>
              </el-table-column>
              <el-table-column prop="paymentMethod" label="付款方式" width="100" align="center" />
              <el-table-column prop="description" label="备注" min-width="140" show-overflow-tooltip />
            </el-table>
            <div v-if="!paymentLoading && payments.length === 0" class="empty-text">暂无付款记录</div>
          </div>
        </el-tab-pane>

        <!-- 机密（仅管理员可见） -->
        <el-tab-pane v-if="isAdmin" label="机密" name="confidential">
          <div class="tab-content">
            <div class="confidential-header">
              <div class="confidential-box">
                <el-icon style="margin-right: 4px; color: #e6a23c;"><Lock /></el-icon>
                <span>项目描述（机密信息）</span>
              </div>
              <el-button v-if="!confidentialEditing" type="primary" size="small" @click="confidentialEditing = true">编辑</el-button>
              <template v-else>
                <el-button type="success" size="small" :loading="confidentialSaving" @click="saveConfidential">保存</el-button>
                <el-button size="small" @click="cancelConfidentialEdit">取消</el-button>
              </template>
            </div>
            <div v-if="!confidentialEditing" class="description-text confidential-text">{{ project.confidential || '暂无机密信息' }}</div>
            <el-input v-else v-model="confidentialDraft" type="textarea" :rows="6" placeholder="请输入机密信息" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit, Document, Download, Lock } from '@element-plus/icons-vue'
import { getProjectDetail } from '@/api/project'
import { getAllContracts } from '@/api/contract'
import { getReceiptByProject, getPaymentByProject } from '@/api/finance'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
import ProjectProcess from '@/components/ProjectProcess.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isAdmin = computed(() => userStore.user?.roleId === 1 || userStore.user?.id === 1)

const project = ref({})
const loading = ref(false)
const contractLoading = ref(false)
const receiptLoading = ref(false)
const paymentLoading = ref(false)
const activeTab = ref('info')
const isMobile = ref(window.innerWidth < 768)

const allContracts = ref([])
const receipts = ref([])
const payments = ref([])
const receiptTotal = ref(0)
const paymentTotal = ref(0)

// 机密编辑相关
const confidentialEditing = ref(false)
const confidentialSaving = ref(false)
const confidentialDraft = ref('')

// 按项目筛选：销售合同
const saleContracts = computed(() => {
  const pid = project.value.id
  if (!pid || !allContracts.value.length) return []
  return allContracts.value.filter(c => {
    const cpid = c.projectId || c.project_id
    return Number(cpid) === Number(pid) && (c.contractType === 'sale' || c.contract_type === 'sale')
  })
})

const saleContractTotal = computed(() => saleContracts.value.reduce((sum, c) => sum + (Number(c.amount) || 0), 0))

// 按项目筛选：采购合同
const purchaseContracts = computed(() => {
  const pid = project.value.id
  if (!pid || !allContracts.value.length) return []
  return allContracts.value.filter(c => {
    const cpid = c.projectId || c.project_id
    return Number(cpid) === Number(pid) && (c.contractType === 'purchase' || c.contract_type === 'purchase')
  })
})

const purchaseContractTotal = computed(() => purchaseContracts.value.reduce((sum, c) => sum + (Number(c.amount) || 0), 0))

// 附件类型定义
const attachmentTypes = [
  { key: 'scheme', label: '方案' },
  { key: 'cost', label: '成本' },
  { key: 'acceptance', label: '验收单' },
  { key: 'other', label: '其他' }
]

const getAttachmentByType = (type) => {
  if (!project.value.attachmentUrls) return null
  try {
    const attachments = JSON.parse(project.value.attachmentUrls)
    return attachments.find(item => item.type === type)
  } catch (e) {
    return null
  }
}

const previewAttachment = (type) => {
  const attachment = getAttachmentByType(type)
  if (attachment && attachment.url) {
    const ext = attachment.name.split('.').pop().toLowerCase()
    if (['docx', 'pptx', 'pdf', 'xlsx'].includes(ext)) {
      window.open(attachment.url, '_blank')
    } else {
      ElMessage.warning('不支持的文件格式')
    }
  }
}

const downloadAttachment = (type) => {
  const attachment = getAttachmentByType(type)
  if (attachment && attachment.url) {
    const link = document.createElement('a')
    link.href = attachment.url
    link.download = attachment.name
    link.click()
  }
}

const formatDate = (date) => {
  if (!date) return '-'
  return String(date).substring(0, 10)
}

const formatNumber = (num) => {
  if (!num) return '0.00'
  return Number(num).toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

const getStatusType = (status) => {
  const map = { '筹备中': 'info', '进行中': 'primary', '已完成': 'success', '已暂停': 'warning', '已取消': 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => status || '未知'

const goBack = () => router.back()

const handleEdit = () => {
  router.push({ name: 'Project', query: { editId: project.value.id } })
}

// 懒加载：切换 tab 时才加载数据
const onTabChange = (tab) => {
  if (tab === 'saleContract' || tab === 'purchaseContract') {
    if (allContracts.value.length === 0) loadContracts()
  }
  if (tab === 'receipt' && receipts.value.length === 0) loadReceipts()
  if (tab === 'payment' && payments.value.length === 0) loadPayments()
}

const loadProjectDetail = async () => {
  const projectId = route.params.id
  if (!projectId) { ElMessage.error('项目ID不能为空'); return }

  loading.value = true
  try {
    const res = await getProjectDetail(projectId)
    if (res.code === 200) {
      project.value = res.data
    } else {
      ElMessage.error(res.message || '获取项目详情失败')
    }
  } catch (error) {
    ElMessage.error('获取项目详情失败')
  } finally {
    loading.value = false
  }
}

const loadContracts = async () => {
  contractLoading.value = true
  try {
    const res = await getAllContracts()
    if (res.code === 200) allContracts.value = res.data || []
  } catch (e) { console.error(e) }
  finally { contractLoading.value = false }
}

const loadReceipts = async () => {
  receiptLoading.value = true
  try {
    const res = await getReceiptByProject(project.value.id)
    if (res.code === 200) {
      receipts.value = res.data || []
      receiptTotal.value = (res.data || []).reduce((sum, r) => sum + (Number(r.amount) || 0), 0)
    }
  } catch (e) { console.error(e) }
  finally { receiptLoading.value = false }
}

const loadPayments = async () => {
  paymentLoading.value = true
  try {
    const res = await getPaymentByProject(project.value.id)
    if (res.code === 200) {
      payments.value = res.data || []
      paymentTotal.value = (res.data || []).reduce((sum, r) => sum + (Number(r.amount) || 0), 0)
    }
  } catch (e) { console.error(e) }
  finally { paymentLoading.value = false }
}

// 机密编辑保存
const saveConfidential = async () => {
  confidentialSaving.value = true
  try {
    const res = await request({ url: '/project/update', method: 'put', data: { id: project.value.id, confidential: confidentialDraft.value } })
    if (res.code === 200) {
      project.value.confidential = confidentialDraft.value
      confidentialEditing.value = false
      ElMessage.success('机密信息保存成功')
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    confidentialSaving.value = false
  }
}

const cancelConfidentialEdit = () => {
  confidentialEditing.value = false
  confidentialDraft.value = project.value.confidential || ''
}

onMounted(() => { loadProjectDetail() })
</script>

<style scoped>
.project-detail-container { padding: 12px; }
.card-header { display: flex; align-items: center; justify-content: space-between; font-size: 18px; font-weight: bold; }
.header-left { display: flex; align-items: center; gap: 12px; }
.header-right { display: flex; align-items: center; }
.tab-content { padding: 8px 0; }
.description-text { line-height: 1.8; color: #333; white-space: pre-wrap; }
.attachment-list { display: flex; flex-direction: column; gap: 10px; }
.attachment-item { display: flex; align-items: center; padding: 10px 14px; background-color: #f5f7fa; border-radius: 4px; }
.attachment-label { width: 80px; font-weight: bold; color: #606266; }
.attachment-content { flex: 1; display: flex; align-items: center; gap: 12px; }
.summary-bar { padding: 8px 12px; background: #f0f9eb; border-radius: 4px; margin-bottom: 10px; font-size: 14px; color: #67c23a; }
.empty-text { color: #909399; text-align: center; padding: 30px; font-style: italic; }
.no-data { color: #909399; font-style: italic; }
.confidential-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.confidential-box { display: flex; align-items: center; font-size: 14px; color: #e6a23c; font-weight: 600; }
.confidential-text { background: #fdf6ec; padding: 12px; border-radius: 4px; border: 1px solid #faecd8; }

@media (max-width: 767px) {
  .project-detail-container { padding: 4px; }
}
</style>
