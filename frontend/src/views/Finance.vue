<template>
  <div class="finance-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="收入管理" name="receipt">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>收入管理</span>
              <el-button type="primary" @click="handleAddReceipt" v-if="canAddFinance">新增收入</el-button>
            </div>
          </template>

          <div class="table-wrapper">
          <el-table :data="receiptList" stripe v-loading="loading">
            <el-table-column prop="projectName" label="项目名称" min-width="120" />
            <el-table-column prop="contractCode" label="合同编号" width="120" />
            <el-table-column prop="amount" label="收入金额" width="120">
              <template #default="{ row }">
                <span style="color: #67c23a; font-weight: bold;">¥{{ formatNumber(row.amount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="payer" label="付款方" width="220" />
            <el-table-column prop="receiptDate" label="收款日期" width="120">
              <template #default="{ row }">
                {{ formatDate(row.receiptDate) }}
              </template>
            </el-table-column>
            <el-table-column prop="paymentMethod" label="支付方式" width="100" />
            <el-table-column label="发票" width="120">
              <template #default="{ row }">
                <div v-if="row.invoiceUrl">
                  <el-link 
                    v-for="(url, index) in parseInvoiceUrls(row.invoiceUrl)" 
                    :key="index" 
                    type="primary" 
                    :href="url" 
                    target="_blank"
                    style="margin-right: 8px;"
                  >
                    发票{{ index + 1 }}
                  </el-link>
                </div>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleEditReceipt(row)" v-if="canEditFinance">编辑</el-button>
                <el-button type="danger" link @click="handleDeleteReceipt(row)" v-if="canDeleteFinance">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          </div>

          <el-pagination
            v-model:current-page="receiptPage"
            v-model:page-size="receiptPageSize"
            :total="receiptTotal"
            layout="total, sizes, prev, pager, next"
            class="pagination"
            @current-change="loadReceiptList"
            @size-change="loadReceiptList"
          />
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="支出管理" name="payment">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>支出管理</span>
              <el-button type="primary" @click="handleAddPayment" v-if="canAddFinance">新增支出</el-button>
            </div>
          </template>

          <div class="table-wrapper">
          <el-table :data="paymentList" stripe v-loading="loading">
            <el-table-column prop="projectName" label="项目名称" min-width="120" />
            <el-table-column prop="contractCode" label="合同编号" width="120" />
            <el-table-column prop="amount" label="支出金额" width="120">
              <template #default="{ row }">
                <span style="color: #f56c6c; font-weight: bold;">¥{{ formatNumber(row.amount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="payee" label="收款方" width="120" />
            <el-table-column prop="paymentDate" label="支付日期" width="120">
              <template #default="{ row }">
                {{ formatDate(row.paymentDate) }}
              </template>
            </el-table-column>
            <el-table-column prop="paymentMethod" label="支付方式" width="100" />
            <el-table-column label="发票" width="120">
              <template #default="{ row }">
                <div v-if="row.invoiceUrl">
                  <el-link 
                    v-for="(url, index) in parseInvoiceUrls(row.invoiceUrl)" 
                    :key="index" 
                    type="primary" 
                    :href="url" 
                    target="_blank"
                    style="margin-right: 8px;"
                  >
                    发票{{ index + 1 }}
                  </el-link>
                </div>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleEditPayment(row)" v-if="canEditFinance">编辑</el-button>
                <el-button type="danger" link @click="handleDeletePayment(row)" v-if="canDeleteFinance">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          </div>

          <el-pagination
            v-model:current-page="paymentPage"
            v-model:page-size="paymentPageSize"
            :total="paymentTotal"
            layout="total, sizes, prev, pager, next"
            class="pagination"
            @current-change="loadPaymentList"
            @size-change="loadPaymentList"
          />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 收入弹窗 -->
    <el-dialog v-model="receiptDialogVisible" :title="receiptForm.id ? '编辑收入' : '新增收入'" width="600px">
      <el-form :model="receiptForm" label-width="100px">
        <el-form-item label="项目">
          <el-select v-model="receiptForm.projectId" placeholder="选择项目" style="width: 100%">
            <el-option v-for="item in projectList" :key="item.id" :label="item.projectName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="合同编号">
          <el-input v-model="receiptForm.contractCode" placeholder="请输入合同编号" />
        </el-form-item>
        <el-form-item label="收入金额">
          <el-input-number v-model="receiptForm.amount" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="付款方">
          <el-input v-model="receiptForm.payer" placeholder="请输入付款方" />
        </el-form-item>
        <el-form-item label="收款日期">
          <el-date-picker v-model="receiptForm.receiptDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="receiptForm.paymentMethod" placeholder="选择支付方式" style="width: 100%">
            <el-option label="银行转账" value="银行转账" />
            <el-option label="现金" value="现金" />
            <el-option label="支票" value="支票" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="receiptForm.description" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
        <el-form-item label="发票">
          <el-upload
            action="#"
            :auto-upload="false"
            :on-change="(file) => handleReceiptInvoiceChange(file)"
            :on-remove="(file) => handleReceiptInvoiceRemove(file)"
            :file-list="receiptForm.invoiceFileList"
            :limit="2"
            accept=".pdf,.jpg,.jpeg,.png"
            list-type="text"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持上传2份PDF或JPG文件</div>
            </template>
          </el-upload>
          <div v-if="receiptForm.invoiceUrls && receiptForm.invoiceUrls.length > 0" class="file-preview">
            <div v-for="(url, index) in receiptForm.invoiceUrls" :key="index" class="file-item">
              <el-link type="primary" :href="url" target="_blank">查看发票{{ index + 1 }}</el-link>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="receiptDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveReceipt">确定</el-button>
      </template>
    </el-dialog>

    <!-- 支出弹窗 -->
    <el-dialog v-model="paymentDialogVisible" :title="paymentForm.id ? '编辑支出' : '新增支出'" width="600px">
      <el-form :model="paymentForm" label-width="100px">
        <el-form-item label="项目">
          <el-select v-model="paymentForm.projectId" placeholder="选择项目" style="width: 100%">
            <el-option v-for="item in projectList" :key="item.id" :label="item.projectName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="合同编号">
          <el-select v-model="paymentForm.contractCode" placeholder="请选择合同编号" style="width: 100%" filterable clearable @change="onContractChange">
            <el-option v-for="c in filteredContracts" :key="c.id" :label="c.contractCode" :value="c.contractCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="支出金额">
          <el-input-number v-model="paymentForm.amount" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="收款方">
          <el-select v-model="paymentForm.payee" placeholder="请选择供应商" style="width: 100%" filterable clearable>
            <el-option v-for="s in supplierList" :key="s.id" :label="s.supplierName" :value="s.supplierName" />
          </el-select>
        </el-form-item>
        <el-form-item label="支付日期">
          <el-date-picker v-model="paymentForm.paymentDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="paymentForm.paymentMethod" placeholder="选择支付方式" style="width: 100%">
            <el-option label="银行转账" value="银行转账" />
            <el-option label="现金" value="现金" />
            <el-option label="支票" value="支票" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="paymentForm.description" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
        <el-form-item label="发票">
          <el-upload
            action="#"
            :auto-upload="false"
            :on-change="(file) => handlePaymentInvoiceChange(file)"
            :on-remove="(file) => handlePaymentInvoiceRemove(file)"
            :file-list="paymentForm.invoiceFileList"
            :limit="2"
            accept=".pdf,.jpg,.jpeg,.png"
            list-type="text"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持上传2份PDF或JPG文件</div>
            </template>
          </el-upload>
          <div v-if="paymentForm.invoiceUrls && paymentForm.invoiceUrls.length > 0" class="file-preview">
            <div v-for="(url, index) in paymentForm.invoiceUrls" :key="index" class="file-item">
              <el-link type="primary" :href="url" target="_blank">查看发票{{ index + 1 }}</el-link>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="paymentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePayment">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReceiptList, saveReceipt, updateReceipt, deleteReceipt, getPaymentList, savePayment, updatePayment, deletePayment } from '@/api/finance'
import { getAllProjects } from '@/api/project'
import { getAllContracts } from '@/api/contract'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const canAddFinance = computed(() => userStore.canAdd('finance'))
const canEditFinance = computed(() => userStore.canEdit('finance'))
const canDeleteFinance = computed(() => userStore.canDelete('finance'))

const activeTab = ref('receipt')
const loading = ref(false)

// 项目列表
const projectList = ref([])
// 合同列表
const contractList = ref([])
const supplierList = ref([])

// 收入列表
const receiptList = ref([])
const receiptPage = ref(1)
const receiptPageSize = ref(10)
const receiptTotal = ref(0)

// 支出列表
const paymentList = ref([])
const paymentPage = ref(1)
const paymentPageSize = ref(10)
const paymentTotal = ref(0)

// 收入弹窗
const receiptDialogVisible = ref(false)
const receiptForm = reactive({
  id: null,
  projectId: null,
  contractCode: '',
  amount: 0,
  payer: '',
  receiptDate: new Date(),
  paymentMethod: '',
  description: '',
  invoiceFileList: [],
  invoiceUrls: []
})

// 支出弹窗
const paymentDialogVisible = ref(false)
const paymentForm = reactive({
  id: null,
  projectId: null,
  contractCode: '',
  amount: 0,
  payee: '',
  paymentDate: new Date(),
  paymentMethod: '',
  description: '',
  invoiceFileList: [],
  invoiceUrls: []
})

// 加载项目列表
const loadProjectList = async () => {
  try {
    const res = await getAllProjects()
    if (res.code === 200) {
      projectList.value = res.data || []
    }
  } catch (e) {
    console.error('加载项目列表失败', e)
  }
}

// 加载收入列表
const loadReceiptList = async () => {
  loading.value = true
  try {
    const res = await getReceiptList({
      current: receiptPage.value,
      size: receiptPageSize.value
    })
    if (res.code === 200) {
      receiptList.value = res.data.records || []
      receiptTotal.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载收入列表失败', e)
  } finally {
    loading.value = false
  }
}

// 加载支出列表
const loadPaymentList = async () => {
  loading.value = true
  try {
    const res = await getPaymentList({
      current: paymentPage.value,
      size: paymentPageSize.value
    })
    if (res.code === 200) {
      paymentList.value = res.data.records || []
      paymentTotal.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载支出列表失败', e)
  } finally {
    loading.value = false
  }
}

// 格式化金额
const formatNumber = (num) => {
  if (!num) return '0.00'
  return parseFloat(num).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

// 解析发票URL列表
const parseInvoiceUrls = (invoiceUrl) => {
  if (!invoiceUrl) return []
  try {
    const urls = JSON.parse(invoiceUrl)
    return Array.isArray(urls) ? urls : [urls]
  } catch (e) {
    return invoiceUrl ? [invoiceUrl] : []
  }
}

// 打开新增收入弹窗
const handleAddReceipt = () => {
  receiptForm.id = null
  receiptForm.projectId = null
  receiptForm.contractCode = ''
  receiptForm.amount = 0
  receiptForm.payer = ''
  receiptForm.receiptDate = new Date()
  receiptForm.paymentMethod = ''
  receiptForm.description = ''
  receiptForm.invoiceFileList = []
  receiptForm.invoiceUrls = []
  receiptDialogVisible.value = true
}

// 打开发票上传
const handleReceiptInvoiceChange = (file) => {
  if (!receiptForm.invoiceFileList) {
    receiptForm.invoiceFileList = []
  }
  receiptForm.invoiceFileList.push(file)
}

// 删除发票
const handleReceiptInvoiceRemove = (file) => {
  const index = receiptForm.invoiceFileList.indexOf(file)
  if (index > -1) {
    receiptForm.invoiceFileList.splice(index, 1)
  }
}

// 保存收入
const handleSaveReceipt = async () => {
  try {
    // 获取选中的项目名称
    const selectedProject = projectList.value.find(p => p.id === receiptForm.projectId)
    const projectName = selectedProject ? selectedProject.projectName : ''
    
    // 格式化日期
    const formatDateForSubmit = (date) => {
      if (!date) return null
      const d = new Date(date)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    }
    
    // 上传发票文件
    let invoiceUrls = receiptForm.invoiceUrls || []
    if (receiptForm.invoiceFileList && receiptForm.invoiceFileList.length > 0) {
      for (const file of receiptForm.invoiceFileList) {
        if (file.raw) {
          const formData = new FormData()
          formData.append('file', file.raw)
          const uploadRes = await request({
            url: '/upload',
            method: 'post',
            data: formData,
            headers: { 'Content-Type': 'multipart/form-data' }
          })
          if (uploadRes.code === 200 && uploadRes.data) {
            invoiceUrls.push(uploadRes.data.url)
          }
        }
      }
    }
    
    const submitData = {
      ...receiptForm,
      projectName: projectName,
      receiptDate: formatDateForSubmit(receiptForm.receiptDate),
      invoiceUrl: invoiceUrls.length > 0 ? JSON.stringify(invoiceUrls) : ''
    }
    
    if (receiptForm.id) {
      await updateReceipt(submitData)
    } else {
      await saveReceipt(submitData)
    }
    ElMessage.success('保存成功')
    receiptDialogVisible.value = false
    loadReceiptList()
  } catch (e) {
    console.error('保存收入失败', e)
    ElMessage.error('保存失败: ' + (e.response?.data?.message || e.message))
  }
}

// 编辑收入
const handleEditReceipt = (row) => {
  Object.assign(receiptForm, row)
  // 解析发票URL列表
  if (row.invoiceUrl) {
    try {
      receiptForm.invoiceUrls = JSON.parse(row.invoiceUrl)
    } catch (e) {
      receiptForm.invoiceUrls = row.invoiceUrl ? [row.invoiceUrl] : []
    }
  } else {
    receiptForm.invoiceUrls = []
  }
  receiptForm.invoiceFileList = []
  receiptDialogVisible.value = true
}

// 删除收入
const handleDeleteReceipt = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该收入记录吗？', '提示', { type: 'warning' })
    await deleteReceipt(row.id)
    ElMessage.success('删除成功')
    loadReceiptList()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除收入失败', e)
      ElMessage.error('删除失败')
    }
  }
}

// 打开新增支出弹窗
const handleAddPayment = () => {
  paymentForm.id = null
  paymentForm.projectId = null
  paymentForm.contractCode = ''
  paymentForm.amount = 0
  paymentForm.payee = ''
  paymentForm.paymentDate = new Date()
  paymentForm.paymentMethod = ''
  paymentForm.description = ''
  paymentForm.invoiceFileList = []
  paymentForm.invoiceUrls = []
  paymentDialogVisible.value = true
}

// 打开发票上传
const handlePaymentInvoiceChange = (file) => {
  if (!paymentForm.invoiceFileList) {
    paymentForm.invoiceFileList = []
  }
  paymentForm.invoiceFileList.push(file)
}

// 删除发票
const handlePaymentInvoiceRemove = (file) => {
  const index = paymentForm.invoiceFileList.indexOf(file)
  if (index > -1) {
    paymentForm.invoiceFileList.splice(index, 1)
  }
}

// 保存支出
const handleSavePayment = async () => {
  try {
    // 获取选中的项目名称
    const selectedProject = projectList.value.find(p => p.id === paymentForm.projectId)
    const projectName = selectedProject ? selectedProject.projectName : ''
    
    // 格式化日期
    const formatDateForSubmit = (date) => {
      if (!date) return null
      const d = new Date(date)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    }
    
    // 上传发票文件
    let invoiceUrls = paymentForm.invoiceUrls || []
    if (paymentForm.invoiceFileList && paymentForm.invoiceFileList.length > 0) {
      for (const file of paymentForm.invoiceFileList) {
        if (file.raw) {
          const formData = new FormData()
          formData.append('file', file.raw)
          const uploadRes = await request({
            url: '/upload',
            method: 'post',
            data: formData,
            headers: { 'Content-Type': 'multipart/form-data' }
          })
          if (uploadRes.code === 200 && uploadRes.data) {
            invoiceUrls.push(uploadRes.data.url)
          }
        }
      }
    }
    
    const submitData = {
      ...paymentForm,
      projectName: projectName,
      paymentDate: formatDateForSubmit(paymentForm.paymentDate),
      invoiceUrl: invoiceUrls.length > 0 ? JSON.stringify(invoiceUrls) : ''
    }
    
    if (paymentForm.id) {
      await updatePayment(submitData)
    } else {
      await savePayment(submitData)
    }
    ElMessage.success('保存成功')
    paymentDialogVisible.value = false
    loadPaymentList()
  } catch (e) {
    console.error('保存支出失败', e)
    ElMessage.error('保存失败: ' + (e.response?.data?.message || e.message))
  }
}

// 编辑支出
const handleEditPayment = (row) => {
  Object.assign(paymentForm, row)
  // 解析发票URL列表
  if (row.invoiceUrl) {
    try {
      paymentForm.invoiceUrls = JSON.parse(row.invoiceUrl)
    } catch (e) {
      paymentForm.invoiceUrls = row.invoiceUrl ? [row.invoiceUrl] : []
    }
  } else {
    paymentForm.invoiceUrls = []
  }
  paymentForm.invoiceFileList = []
  paymentDialogVisible.value = true
}

// 删除支出
const handleDeletePayment = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该支出记录吗？', '提示', { type: 'warning' })
    await deletePayment(row.id)
    ElMessage.success('删除成功')
    loadPaymentList()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除支出失败', e)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadProjectList()
  loadContractList()
  loadReceiptList()
  loadPaymentList()
  loadSupplierList()
})

// 加载供应商列表
const loadSupplierList = async () => {
  try {
    const res = await request({ url: '/supplier/list', method: 'get' })
    if (res.code === 200) supplierList.value = res.data || []
  } catch (e) { console.error(e) }
}

// 加载合同列表
const loadContractList = async () => {
  try {
    const res = await getAllContracts()
    if (res.code === 200) {
      contractList.value = res.data || []
    }
  } catch (e) { console.error(e) }
}

// 根据选中的项目过滤合同
const filteredContracts = computed(() => {
  if (!paymentForm.projectId) return contractList.value
  return contractList.value.filter(c => c.projectId === paymentForm.projectId)
})

// 选择合同后自动填充
const onContractChange = (val) => {
  const c = contractList.value.find(item => item.contractCode === val)
  if (c) {
    if (c.projectId) paymentForm.projectId = c.projectId
    if (c.contractName) paymentForm.contractName = c.contractName
  }
}
</script>

<style scoped>
.finance-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.file-preview {
  margin-top: 8px;
}

.file-item {
  margin-top: 5px;
}

.el-upload__tip {
  color: #909399;
  font-size: 12px;
  margin-top: 5px;
}

.table-wrapper {
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}
</style>
