<template>
  <div class="contract-detail-container">
    <div class="detail-card" v-loading="loading">
      <div class="card-header">
        <div class="header-left">
          <el-button @click="goBack" icon="ArrowLeft" circle class="back-btn" />
          <div>
            <h2 class="contract-title">{{ contract.contractName || '合同详情' }}</h2>
            <span class="contract-code" v-if="contract.contractCode">{{ contract.contractCode }}</span>
          </div>
        </div>
        <el-tag :type="getStatusType(contract.status)" size="large" class="status-tag" effect="dark">
          {{ getStatusText(contract.status) }}
        </el-tag>
      </div>

      <div class="info-grid">
        <div class="info-item">
          <div class="info-label">关联项目</div>
          <div class="info-value">{{ contract.projectName || '-' }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">甲方</div>
          <div class="info-value">{{ contract.partyA || '-' }}</div>
        </div>
        <div class="info-item highlight">
          <div class="info-label">合同金额</div>
          <div class="info-value amount">¥{{ formatNumber(contract.amount) }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">签订日期</div>
          <div class="info-value">{{ formatDate(contract.signDate) }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">到期日期</div>
          <div class="info-value">{{ formatDate(contract.expireDate) }}</div>
        </div>
      </div>

      <div class="remark-section" v-if="contract.remark">
        <div class="remark-label">备注</div>
        <div class="remark-content">{{ contract.remark }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getContractDetail } from '@/api/contract'

const router = useRouter()
const route = useRoute()

const contract = ref({})
const loading = ref(false)

const formatDate = (date) => {
  if (!date) return '-'
  return date.substring(0, 10)
}

const formatNumber = (num) => {
  if (!num) return '0.00'
  return Number(num).toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

const getStatusType = (status) => {
  const statusMap = {
    '草稿': 'info',
    '执行中': 'primary',
    '已完成': 'success',
    '已终止': 'danger'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  return status || '未知'
}

const goBack = () => {
  router.back()
}

const loadContractDetail = async () => {
  const contractId = route.params.id
  if (!contractId) {
    ElMessage.error('合同ID不能为空')
    return
  }

  loading.value = true
  try {
    const res = await getContractDetail(contractId)
    if (res.code === 200) {
      contract.value = res.data
    } else {
      ElMessage.error(res.message || '获取合同详情失败')
    }
  } catch (error) {
    ElMessage.error('获取合同详情失败: ' + (error.message || error))
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadContractDetail()
})
</script>

<style scoped>
.contract-detail-container {
  padding: 20px;
  max-width: 960px;
  margin: 0 auto;
}

.detail-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 28px;
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  color: #fff;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.back-btn {
  background: rgba(255, 255, 255, 0.2) !important;
  border: none !important;
  color: #fff !important;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.35) !important;
}

.contract-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #fff;
}

.contract-code {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
  margin-top: 2px;
}

.status-tag {
  font-size: 14px;
  padding: 6px 16px;
  border-radius: 20px;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
  padding: 8px 0;
}

.info-item {
  padding: 16px 28px;
  border-bottom: 1px solid #f0f2f5;
}

.info-item:nth-child(odd) {
  border-right: 1px solid #f0f2f5;
}

.info-item.highlight {
  background: #fafbff;
}

.info-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 15px;
  color: #303133;
  font-weight: 500;
}

.info-value.amount {
  font-size: 22px;
  color: #409eff;
  font-weight: 700;
}

.remark-section {
  padding: 16px 28px;
  border-top: 1px solid #f0f2f5;
}

.remark-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.remark-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  background: #fafafa;
  padding: 12px 16px;
  border-radius: 6px;
  border: 1px solid #f0f2f5;
}
</style>
