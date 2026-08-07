<template>
  <div class="invoice-page">
    <div class="page-header">
      <h2>鍙戠エ鍙拌处</h2>
      <div class="header-actions">
        <el-date-picker
          v-model="currentMonth"
          type="month"
          placeholder="閫夋嫨鏈堜唤"
          format="YYYY-MM"
          value-format="YYYY-MM"
          @change="handleMonthChange"
        />
        <el-button type="primary" @click="exportData">
          <el-icon><Download /></el-icon>瀵煎嚭
        </el-button>
      </div>
    </div>

    <!-- 姹囨€诲崱鐗?-->
    <el-row :gutter="20" class="summary-cards">
      <el-col :span="6">
        <div class="summary-card">
          <div class="card-title">璐㈠姟-鏀跺叆绁?/div>
          <div class="card-amount amount-income">楼 {{ formatAmount(financeIncomeTotal) }}</div>
          <div class="card-count">{{ financeIncomeCount }} 寮?/div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="summary-card">
          <div class="card-title">璐㈠姟-鏀嚭绁?/div>
          <div class="card-amount amount-expense">楼 {{ formatAmount(financeExpenseTotal) }}</div>
          <div class="card-count">{{ financeExpenseCount }} 寮?/div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="summary-card">
          <div class="card-title">鎶ヨ处-鍙戠エ</div>
          <div class="card-amount amount-expense">楼 {{ formatAmount(expenseInvoiceTotal) }}</div>
          <div class="card-count">{{ expenseInvoiceCount }} 寮?/div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="summary-card">
          <div class="card-title">鏈湀鍚堣</div>
          <div class="card-amount" :class="totalAmount >= 0 ? 'amount-income' : 'amount-expense'">
            楼 {{ formatAmount(Math.abs(totalAmount)) }}
          </div>
          <div class="card-tag" :class="totalAmount >= 0 ? 'tag-income' : 'tag-expense'">
            {{ totalAmount >= 0 ? '鍑€鏀跺叆' : '鍑€鏀嚭' }}
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 鍙戠エ娓呭崟琛ㄦ牸 -->
    <div class="table-section">
      <h3>鍙戠エ娓呭崟</h3>
      <el-table :data="invoiceList" v-loading="loading" border stripe>
        <el-table-column type="index" label="搴忓彿" width="60" align="center" />
        <el-table-column prop="category" label="绫诲埆" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.category === '璐㈠姟' ? 'success' : 'warning'" size="small">
              {{ row.category }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="鏀跺叆绁?鏀嚭绁? width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === '鏀跺叆绁? ? 'success' : 'danger'" size="small">
              {{ row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sourceType" label="鏉ユ簮" width="120">
          <template #default="{ row }">
            {{ row.sourceType }}
          </template>
        </el-table-column>
        <el-table-column prop="date" label="鏃ユ湡" width="110" align="center" />
        <el-table-column prop="amount" label="閲戦" width="130" align="right">
          <template #default="{ row }">
            <span :class="row.type === '鏀跺叆绁? ? 'amount-income' : 'amount-expense'">
              {{ row.type === '鏀跺叆绁? ? '+' : '-' }}楼{{ formatAmount(row.amount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="party" label="瀵规柟鍗曚綅" min-width="150" show-overflow-tooltip />
        <el-table-column prop="projectName" label="鍏宠仈椤圭洰" min-width="150" show-overflow-tooltip />
        <el-table-column prop="description" label="璇存槑" min-width="200" show-overflow-tooltip />
        <el-table-column label="闄勪欢" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <div class="attachment-actions">
              <el-button 
                v-if="row.invoiceUrl" 
                link 
                type="primary" 
                size="small"
                @click="downloadFile(row.invoiceUrl, '鍙戠エ')"
              >
                <el-icon><Document /></el-icon>鍙戠エPDF
              </el-button>
              <el-button 
                v-if="row.receiptUrl" 
                link 
                type="success" 
                size="small"
                @click="downloadFile(row.receiptUrl, '鏀舵嵁')"
              >
                <el-icon><Picture /></el-icon>鏀舵嵁
              </el-button>
              <span v-if="!row.invoiceUrl && !row.receiptUrl" class="no-attachment">-</span>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="invoiceList.length === 0 && !loading" description="鏈湀鏃犲彂绁ㄨ褰? />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Document, Picture } from '@element-plus/icons-vue'
import request from '@/utils/request'

const currentMonth = ref(new Date().toISOString().slice(0, 7))
const loading = ref(false)
const invoiceList = ref([])

// 姹囨€昏绠?const financeIncomeTotal = computed(() => {
  return invoiceList.value
    .filter(item => item.category === '璐㈠姟' && item.type === '鏀跺叆绁?)
    .reduce((sum, item) => sum + (Number(item.amount) || 0), 0)
})

const financeIncomeCount = computed(() => {
  return invoiceList.value.filter(item => item.category === '璐㈠姟' && item.type === '鏀跺叆绁?).length
})

const financeExpenseTotal = computed(() => {
  return invoiceList.value
    .filter(item => item.category === '璐㈠姟' && item.type === '鏀嚭绁?)
    .reduce((sum, item) => sum + (Number(item.amount) || 0), 0)
})

const financeExpenseCount = computed(() => {
  return invoiceList.value.filter(item => item.category === '璐㈠姟' && item.type === '鏀嚭绁?).length
})

const expenseInvoiceTotal = computed(() => {
  return invoiceList.value
    .filter(item => item.category === '鎶ヨ处')
    .reduce((sum, item) => sum + (Number(item.amount) || 0), 0)
})

const expenseInvoiceCount = computed(() => {
  return invoiceList.value.filter(item => item.category === '鎶ヨ处').length
})

const totalAmount = computed(() => {
  const income = invoiceList.value
    .filter(item => item.type === '鏀跺叆绁?)
    .reduce((sum, item) => sum + (Number(item.amount) || 0), 0)
  const expense = invoiceList.value
    .filter(item => item.type === '鏀嚭绁?)
    .reduce((sum, item) => sum + (Number(item.amount) || 0), 0)
  return income - expense
})

const formatAmount = (amount) => {
  if (!amount || isNaN(amount)) return '0.00'
  return Number(amount).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const loadInvoiceData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/invoice/list',
      method: 'get',
      params: { month: currentMonth.value }
    })
    if (res.code === 200) {
      invoiceList.value = res.data || []
    } else {
      ElMessage.error(res.message || '鍔犺浇鍙戠エ鏁版嵁澶辫触')
    }
  } catch (e) {
    console.error('鍔犺浇鍙戠エ鏁版嵁澶辫触', e)
    ElMessage.error('鍔犺浇鍙戠エ鏁版嵁澶辫触')
  } finally {
    loading.value = false
  }
}

const handleMonthChange = () => {
  loadInvoiceData()
}

const downloadFile = (url, type) => {
  if (!url) {
    ElMessage.warning('鏂囦欢涓嶅瓨鍦?)
    return
  }
  // 鍒涘缓涓存椂閾炬帴涓嬭浇
  const link = document.createElement('a')
  link.href = url
  link.download = `${type}_${currentMonth.value}_${Date.now()}.pdf`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  ElMessage.success(`寮€濮嬩笅杞?{type}`)
}

const exportData = () => {
  if (invoiceList.value.length === 0) {
    ElMessage.warning('鏆傛棤鏁版嵁鍙鍑?)
    return
  }
  // 瀵煎嚭CSV
  const headers = ['搴忓彿', '绫诲埆', '鏀跺叆绁?鏀嚭绁?, '鏉ユ簮', '鏃ユ湡', '閲戦', '瀵规柟鍗曚綅', '鍏宠仈椤圭洰', '璇存槑']
  const rows = invoiceList.value.map((item, index) => [
    index + 1,
    item.category,
    item.type,
    item.sourceType,
    item.date,
    item.amount,
    item.party,
    item.projectName,
    item.description
  ])
  const csvContent = [headers.join(','), ...rows.map(r => r.join(','))].join('\n')
  const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = `鍙戠エ鍙拌处_${currentMonth.value}.csv`
  link.click()
  ElMessage.success('瀵煎嚭鎴愬姛')
}

onMounted(() => {
  loadInvoiceData()
})
</script>

<style scoped>
.invoice-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: #fff;
  padding: 16px 20px;
  border-radius: 8px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.summary-cards {
  margin-bottom: 20px;
}

.summary-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.card-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 12px;
}

.card-amount {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
}

.amount-income {
  color: #67c23a;
}

.amount-expense {
  color: #f56c6c;
}

.card-count {
  font-size: 12px;
  color: #909399;
}

.card-tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.tag-income {
  background: #e1f3d8;
  color: #67c23a;
}

.tag-expense {
  background: #fde2e2;
  color: #f56c6c;
}

.table-section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.table-section h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  padding-left: 12px;
  border-left: 4px solid #409eff;
}

.attachment-actions {
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: center;
}

.no-attachment {
  color: #c0c4cc;
}
</style>

