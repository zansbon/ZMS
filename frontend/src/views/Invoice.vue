<template>
  <div class="invoice-page">
    <!-- 头部查询区域 -->
    <div class="page-header">
      <h2>发票详细页</h2>
      <div class="header-actions">
        <el-date-picker
          v-model="currentMonth"
          type="month"
          placeholder="选择月份"
          format="YYYY-MM"
          value-format="YYYY-MM"
          style="width: 100%; max-width: 150px"
        />
        <el-button type="primary" @click="handleQuery">
          <el-icon><Search /></el-icon>查询
        </el-button>
      </div>
    </div>

    <!-- 汇总卡片 -->
    <el-row :gutter="20" class="summary-cards">
      <el-col :span="8">
        <div class="summary-card income">
          <div class="card-title">财务-收入票</div>
          <div class="card-amount">¥ {{ formatAmount(financeIncomeTotal) }}</div>
          <div class="card-count">{{ financeIncomeCount }} 张</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="summary-card expense">
          <div class="card-title">财务-支出票</div>
          <div class="card-amount">¥ {{ formatAmount(financeExpenseTotal) }}</div>
          <div class="card-count">{{ financeExpenseCount }} 张</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="summary-card receipt">
          <div class="card-title">报账-发票/收据</div>
          <div class="card-amount">¥ {{ formatAmount(expenseTotal) }}</div>
          <div class="card-count">{{ expenseCount }} 张</div>
        </div>
      </el-col>
    </el-row>

    <!-- 财务汇总卡 -->
    <el-card class="detail-card">
      <template #header>
        <div class="card-header">
          <span class="card-title-text">财务汇总</span>
          <el-tag type="primary" effect="dark">{{ currentMonth || '全部' }}</el-tag>
        </div>
      </template>

          <div class="table-wrapper">
          <el-table :data="financeList" stripe v-loading="loading" border size="small">
        <el-table-column type="index" label="序号" width="50" align="center" />
        <el-table-column label="类别" width="80" align="center">
          <template #default="{ row }">
            <el-tag type="primary" size="small">财务</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="收入票/支出票" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === '收入票' ? 'success' : 'danger'" size="small">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="date" label="日期" width="100" align="center">
          <template #default="{ row }">
            {{ formatDate(row.date) }}
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="项目名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="contractCode" label="合同编号" width="110" show-overflow-tooltip />
        <el-table-column label="收付金额" width="110" align="right">
          <template #default="{ row }">
            <span :class="row.type === '收入票' ? 'amount-income' : 'amount-expense'">
              ¥{{ formatAmount(row.amount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="counterparty" label="收付款方" width="120" show-overflow-tooltip />
        <el-table-column prop="paymentMethod" label="支付方式" width="90" align="center" />
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
        <el-table-column label="发票附件" width="150" align="center">
          <template #default="{ row }">
            <div class="attachment-list">
              <div v-for="(url, index) in row.attachments" :key="index" class="attachment-item">
                <el-link 
                  type="primary" 
                  :href="url" 
                  target="_blank"
                  :underline="false"
                  size="small"
                >
                  <el-icon><Document /></el-icon>
                  {{ getAttachmentName(url, index) }}
                </el-link>
              </div>
              <span v-if="!row.attachments || row.attachments.length === 0" class="no-attachment">-</span>
            </div>
          </template>
        </el-table-column>
      </el-table>
      </div>
    </el-card>

    <!-- 报账汇总卡 -->
    <el-card class="detail-card">
      <template #header>
        <div class="card-header">
          <span class="card-title-text">报账汇总</span>
          <el-tag type="warning" effect="dark">{{ currentMonth || '全部' }}</el-tag>
        </div>
      </template>

      <div class="table-wrapper">
      <el-table :data="expenseList" stripe v-loading="loading" border size="small">
        <el-table-column type="index" label="序号" width="50" align="center" />
        <el-table-column label="类别" width="80" align="center">
          <template #default="{ row }">
            <el-tag type="warning" size="small">报账</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="收入票/支出票" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === '收入票' ? 'success' : 'danger'" size="small">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="date" label="日期" width="100" align="center">
          <template #default="{ row }">
            {{ formatDate(row.date) }}
          </template>
        </el-table-column>
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="expenseType" label="报账类别" width="100" align="center" />
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">
            <span class="amount-expense">¥{{ formatAmount(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" min-width="150" show-overflow-tooltip />
        <el-table-column label="发票附件" width="150" align="center">
          <template #default="{ row }">
            <div class="attachment-list">
              <div v-for="(url, index) in row.attachments" :key="index" class="attachment-item">
                <el-link 
                  type="primary" 
                  :href="url" 
                  target="_blank"
                  :underline="false"
                  size="small"
                >
                  <el-icon><Document /></el-icon>
                  {{ getAttachmentName(url, index) }}
                </el-link>
              </div>
              <span v-if="!row.attachments || row.attachments.length === 0" class="no-attachment">-</span>
            </div>
          </template>
        </el-table-column>
      </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Document } from '@element-plus/icons-vue'
import { getReceiptList } from '@/api/finance'
import request from '@/utils/request'

const currentMonth = ref('')
const loading = ref(false)

// 原始数据
const financeIncomeRaw = ref([])
const financeExpenseRaw = ref([])
const expenseRaw = ref([])
const offlineRaw = ref([])

// 过滤后的财务数据
const financeList = computed(() => {
  const list = []
  
  // 财务收入
  financeIncomeRaw.value.forEach(item => {
    list.push({
      id: item.id,
      type: '收入票',
      date: item.receiptDate,
      projectName: item.projectName || '-',
      contractCode: item.contractCode || '-',
      amount: item.amount,
      counterparty: item.payer || '-',
      paymentMethod: item.paymentMethod || '-',
      remark: item.description || item.remark || '',
      attachments: parseInvoiceUrls(item.invoiceUrl)
    })
  })

  // 财务支出
  financeExpenseRaw.value.forEach(item => {
    list.push({
      id: item.id,
      type: '支出票',
      date: item.paymentDate,
      projectName: item.projectName || '-',
      contractCode: item.contractCode || '-',
      amount: item.amount,
      counterparty: item.payee || '-',
      paymentMethod: item.paymentMethod || '-',
      remark: item.description || item.remark || '',
      attachments: parseInvoiceUrls(item.invoiceUrl)
    })
  })
  
  // 按日期排序
  return list.sort((a, b) => new Date(b.date) - new Date(a.date))
})

// 过滤后的报账数据（含线下报账）
const expenseList = computed(() => {
  const onlineList = expenseRaw.value.map(item => ({
    id: item.id,
    source: '线上',
    type: '支出票',
    date: item.expenseDate,
    applicant: item.applicant || '-',
    expenseType: item.expenseType || '-',
    amount: item.amount,
    description: item.expenseDescription || '-',
    attachments: parseInvoiceUrls(item.invoiceUrl || item.receiptUrl)
  }))
  const offlineList = offlineRaw.value.map(item => {
    const urls = [item.invoiceUrl, item.invoiceUrl2, item.invoiceUrl3, item.receiptUrl, item.receiptUrl2, item.receiptUrl3, item.paymentUrl, item.paymentUrl2, item.paymentUrl3].filter(Boolean)
    return {
      id: 'offline_' + item.id,
      source: '线下',
      type: '支出票',
      date: item.createTime,
      applicant: item.userName || '-',
      expenseType: item.mainCategory || '-',
      amount: item.amount,
      description: (item.subCategory || '') + (item.remark ? ' - ' + item.remark : ''),
      attachments: urls
    }
  })
  return [...onlineList, ...offlineList].sort((a, b) => new Date(b.date) - new Date(a.date))
})

// 汇总统计（根据月份过滤）
const financeIncomeTotal = computed(() => {
  return financeIncomeRaw.value.reduce((sum, item) => sum + (parseFloat(item.amount) || 0), 0)
})
const financeIncomeCount = computed(() => financeIncomeRaw.value.length)

const financeExpenseTotal = computed(() => {
  return financeExpenseRaw.value.reduce((sum, item) => sum + (parseFloat(item.amount) || 0), 0)
})
const financeExpenseCount = computed(() => financeExpenseRaw.value.length)

const expenseTotal = computed(() => {
  const onlineTotal = expenseRaw.value.reduce((sum, item) => sum + (parseFloat(item.amount) || 0), 0)
  const offlineTotal = offlineRaw.value.reduce((sum, item) => sum + Math.abs(parseFloat(item.amount) || 0), 0)
  return onlineTotal + offlineTotal
})
const expenseCount = computed(() => expenseRaw.value.length + offlineRaw.value.length)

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

// 获取附件名称
const getAttachmentName = (url, index) => {
  if (!url) return `附件${index + 1}`
  const ext = url.split('.').pop().toLowerCase()
  if (ext === 'pdf') {
    return `发票${index + 1}.pdf`
  } else if (['jpg', 'jpeg', 'png'].includes(ext)) {
    return `收据${index + 1}.${ext}`
  }
  return `附件${index + 1}`
}

// 格式化金额
const formatAmount = (num) => {
  if (!num) return '0.00'
  return parseFloat(num).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

// 检查日期是否在选择的月份内
const isInSelectedMonth = (dateStr) => {
  if (!currentMonth.value) return true
  if (!dateStr) return false
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  return `${year}-${month}` === currentMonth.value
}

// 查询数据
const handleQuery = async () => {
  loading.value = true
  try {
    // 加载财务收入
    const receiptRes = await getReceiptList({})
    if (receiptRes.code === 200) {
      const allReceipts = receiptRes.data?.records || []
      financeIncomeRaw.value = allReceipts.filter(item => 
        item.invoiceUrl && isInSelectedMonth(item.receiptDate)
      )
    }
    
    // 加载财务支出
    const paymentRes = await request({
      url: '/payment/list',
      method: 'get',
      params: {}
    })
    if (paymentRes.code === 200) {
      const allPayments = paymentRes.data?.records || []
      financeExpenseRaw.value = allPayments.filter(item => 
        item.invoiceUrl && isInSelectedMonth(item.paymentDate)
      )
    }
    
    // 加载报账数据（只显示已审批的）
    const expenseRes = await request({
      url: '/expense/list',
      method: 'get',
      params: { expenseStatus: 'APPROVED' }
    })
    if (expenseRes.code === 200) {
      const allExpenses = Array.isArray(expenseRes.data) ? expenseRes.data : (expenseRes.data?.records || [])
      expenseRaw.value = allExpenses.filter(item =>
        (item.invoiceUrl || item.receiptUrl) && isInSelectedMonth(item.expenseDate)
      )
    }

    // 加载线下报账数据
    const offlineRes = await request({
      url: '/offline-expense/list',
      method: 'get'
    })
    if (offlineRes.code === 200) {
      const allOffline = Array.isArray(offlineRes.data) ? offlineRes.data : (offlineRes.data?.records || [])
      offlineRaw.value = allOffline.filter(item =>
        isInSelectedMonth(item.createTime)
      )
    }
    
    ElMessage.success('查询成功')
  } catch (e) {
    console.error('查询失败', e)
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  // 默认显示当前月份
  const now = new Date()
  currentMonth.value = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
  // 自动查询
  handleQuery()
})
</script>

<style scoped>
.invoice-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.summary-cards {
  margin-bottom: 20px;
}

.summary-card {
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  color: white;
}

.summary-card.income {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
}

.summary-card.expense {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
}

.summary-card.receipt {
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
}

.card-title {
  font-size: 14px;
  margin-bottom: 10px;
  opacity: 0.9;
}

.card-amount {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
}

.card-count {
  font-size: 12px;
  opacity: 0.8;
}

.detail-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title-text {
  font-size: 16px;
  font-weight: bold;
}

.amount-income {
  color: #67c23a;
  font-weight: bold;
}

.amount-expense {
  color: #f56c6c;
  font-weight: bold;
}

.attachment-list {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.attachment-item {
  display: flex;
  align-items: center;
  justify-content: center;
}

.no-attachment {
  color: #909399;
  font-size: 12px;
}
</style>
