<template>
  <div class="home-container">
    <el-row :gutter="10" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409eff">
              <el-icon size="30"><Folder /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.projectCount }}</div>
              <div class="stat-label">项目总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67c23a">
              <el-icon size="30"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.contractCount }}</div>
              <div class="stat-label">合同总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #e6a23c">
              <el-icon size="30"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ formatNumber(stats.totalIncome) }}</div>
              <div class="stat-label">总收入</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #f56c6c">
              <el-icon size="30"><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ formatNumber(stats.totalExpense) }}</div>
              <div class="stat-label">总支出</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="10" style="margin-top: 10px">
      <el-col :span="10">
        <el-card shadow="hover">
          <template #header>
            <span style="font-weight: bold">项目状态分布</span>
          </template>
          <div ref="pieChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :span="14">
        <el-card shadow="hover">
          <template #header>
            <span style="font-weight: bold">月度收支趋势</span>
          </template>
          <div ref="lineChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="10" style="margin-top: 10px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span style="font-weight: bold">最近项目</span>
          </template>
          <div class="table-wrapper">
          <el-table :data="recentProjects" stripe>
            <el-table-column prop="projectName" label="项目名称" />
            <el-table-column prop="projectCode" label="编号" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">{{ row.status || '未知' }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span style="font-weight: bold">最近合同</span>
          </template>
          <div class="table-wrapper">
          <el-table :data="recentContracts" stripe>
            <el-table-column prop="contractName" label="合同名称" />
            <el-table-column prop="contractCode" label="编号" width="100" />
            <el-table-column prop="amount" label="金额" width="120">
              <template #default="{ row }">
                ¥{{ formatNumber(row.amount) }}
              </template>
            </el-table-column>
          </el-table>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { Folder, Document, Money, Wallet } from '@element-plus/icons-vue'
import { getAllProjects } from '@/api/project'
import { getAllContracts } from '@/api/contract'
import { getReceiptList, getPaymentList } from '@/api/finance'
import * as echarts from 'echarts'

const pieChartRef = ref(null)
const lineChartRef = ref(null)
let pieChart = null
let lineChart = null

const stats = ref({
  projectCount: 0,
  contractCount: 0,
  totalIncome: 0,
  totalExpense: 0
})

const recentProjects = ref([])
const recentContracts = ref([])

const formatNumber = (num) => {
  if (!num) return '0'
  return Number(num).toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

const getStatusType = (status) => {
  const statusMap = {
    '筹备中': 'info',
    '进行中': 'primary',
    '已完成': 'success',
    '已暂停': 'warning',
    '已取消': 'danger'
  }
  return statusMap[status] || 'info'
}

/* ---------- 饼图：项目状态分布 ---------- */
const initPieChart = (projects) => {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)

  const statusCount = {}
  projects.forEach(p => {
    const s = p.status || '未知'
    statusCount[s] = (statusCount[s] || 0) + 1
  })

  const colorMap = {
    '筹备中': '#909399',
    '进行中': '#409eff',
    '已完成': '#67c23a',
    '已暂停': '#e6a23c',
    '已取消': '#f56c6c',
    '未知': '#c0c4cc'
  }

  const pieData = Object.entries(statusCount).map(([name, value]) => ({
    name,
    value,
    itemStyle: { color: colorMap[name] || undefined }
  }))

  const isMobile = window.innerWidth <= 768
  pieChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: isMobile ? {
      orient: 'horizontal',
      bottom: 0,
      textStyle: { fontSize: 11 }
    } : {
      orient: 'vertical',
      right: 20,
      top: 'center',
      textStyle: { fontSize: 13 }
    },
    series: [{
      type: 'pie',
      radius: isMobile ? ['30%', '60%'] : ['40%', '70%'],
      center: isMobile ? ['50%', '40%'] : ['40%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: {
        borderRadius: 6,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: true,
        formatter: '{b}\n{c}个',
        fontSize: isMobile ? 11 : 12
      },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' },
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.2)' }
      },
      data: pieData
    }]
  })
}

/* ---------- 折线图：月度收支趋势 ---------- */
const initLineChart = (receipts, payments) => {
  if (!lineChartRef.value) return
  lineChart = echarts.init(lineChartRef.value)

  // 收集最近12个月
  const months = []
  const now = new Date()
  for (let i = 11; i >= 0; i--) {
    const d = new Date(now.getFullYear(), now.getMonth() - i, 1)
    const key = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
    months.push(key)
  }

  const incomeMap = {}
  const expenseMap = {}
  months.forEach(m => { incomeMap[m] = 0; expenseMap[m] = 0 })

  receipts.forEach(r => {
    const date = r.receiptDate || r.createTime || ''
    const m = date.substring(0, 7)
    if (incomeMap[m] !== undefined) incomeMap[m] += Number(r.amount) || 0
  })

  payments.forEach(p => {
    const date = p.paymentDate || p.createTime || ''
    const m = date.substring(0, 7)
    if (expenseMap[m] !== undefined) expenseMap[m] += Number(p.amount) || 0
  })

  const xLabels = months.map(m => {
    const parts = m.split('-')
    return `${parts[0].slice(2)}/${parts[1]}`
  })

  const isMobile = window.innerWidth <= 768
  lineChart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        let html = `<strong>${params[0].axisValue}</strong><br/>`
        params.forEach(p => {
          html += `${p.marker} ${p.seriesName}: ¥${Number(p.value).toLocaleString('zh-CN', { minimumFractionDigits: 2 })}<br/>`
        })
        return html
      }
    },
    legend: {
      data: ['收入', '支出'],
      top: 0,
      textStyle: { fontSize: isMobile ? 11 : 12 }
    },
    grid: isMobile ? {
      left: 40,
      right: 10,
      top: 35,
      bottom: 25
    } : {
      left: 60,
      right: 30,
      top: 40,
      bottom: 30
    },
    xAxis: {
      type: 'category',
      data: xLabels,
      axisLabel: { fontSize: isMobile ? 10 : 11 },
      boundaryGap: false
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        fontSize: isMobile ? 10 : 11,
        formatter: (v) => {
          if (v >= 10000) return (v / 10000).toFixed(1) + '万'
          return v
        }
      },
      splitLine: { lineStyle: { type: 'dashed' } }
    },
    series: [
      {
        name: '收入',
        type: 'line',
        data: months.map(m => incomeMap[m]),
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 2.5 },
        itemStyle: { color: '#67c23a' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103,194,58,0.25)' },
            { offset: 1, color: 'rgba(103,194,58,0.02)' }
          ])
        }
      },
      {
        name: '支出',
        type: 'line',
        data: months.map(m => expenseMap[m]),
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 2.5 },
        itemStyle: { color: '#f56c6c' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245,108,108,0.25)' },
            { offset: 1, color: 'rgba(245,108,108,0.02)' }
          ])
        }
      }
    ]
  })
}

/* ---------- 窗口自适应 ---------- */
const handleResize = () => {
  pieChart && pieChart.resize()
  lineChart && lineChart.resize()
}

/* ---------- 加载数据 ---------- */
const loadData = async () => {
  try {
    const [projectRes, contractRes, receiptRes, paymentRes] = await Promise.all([
      getAllProjects(),
      getAllContracts(),
      getReceiptList({ current: 1, size: 9999 }),
      getPaymentList({ current: 1, size: 9999 })
    ])

    let projects = []
    if (projectRes.code === 200) {
      projects = projectRes.data || []
      recentProjects.value = projects.slice(0, 5)
      stats.value.projectCount = projects.length
    }

    if (contractRes.code === 200) {
      const contracts = contractRes.data || []
      recentContracts.value = contracts.slice(0, 5)
      stats.value.contractCount = contracts.length
    }

    let receipts = []
    if (receiptRes.code === 200) {
      receipts = (receiptRes.data && receiptRes.data.records) || receiptRes.data || []
      stats.value.totalIncome = receipts.reduce((sum, r) => sum + (Number(r.amount) || 0), 0)
    }

    let payments = []
    if (paymentRes.code === 200) {
      payments = (paymentRes.data && paymentRes.data.records) || paymentRes.data || []
      stats.value.totalExpense = payments.reduce((sum, p) => sum + (Number(p.amount) || 0), 0)
    }

    await nextTick()
    initPieChart(projects)
    initLineChart(receipts, payments)
  } catch (error) {
    console.error('Load data error:', error)
  }
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  pieChart && pieChart.dispose()
  lineChart && lineChart.dispose()
})
</script>

<style scoped>
.home-container {
  padding: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 5px;
}

.chart-box {
  width: 100%;
  height: 340px;
}

.table-wrapper {
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}

@media (max-width: 768px) {
  .home-container {
    padding: 10px 5px;
  }

  /* 统计卡片一行两个 */
  .stats-row .el-col {
    max-width: 50% !important;
    flex: 0 0 50% !important;
  }

  .stats-row .el-col:nth-child(n+3) {
    margin-top: 8px;
  }

  .el-row + .el-row {
    margin-top: 8px !important;
  }

  /* 图表及表格区域上下堆叠，去掉 gutter */
  .el-row:not(.stats-row) .el-col {
    max-width: 100% !important;
    flex: 0 0 100% !important;
    padding-left: 0 !important;
    padding-right: 0 !important;
  }

  .el-row:not(.stats-row) {
    margin-left: 0 !important;
    margin-right: 0 !important;
  }

  .el-row:not(.stats-row) .el-col + .el-col {
    margin-top: 8px;
  }

  .el-card {
    border-radius: 6px;
    box-shadow: none;
  }

  .el-card__body {
    padding: 10px !important;
  }

  .el-card__header {
    padding: 8px 10px !important;
  }

  .stat-card {
    gap: 8px;
    flex-direction: column;
    align-items: flex-start;
  }

  .stat-icon {
    width: 36px;
    height: 36px;
  }

  .stat-value {
    font-size: 18px;
  }

  .stat-label {
    font-size: 11px;
  }

  .chart-box {
    height: 200px;
  }
}
</style>
