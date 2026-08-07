<template>
  <div class="approval-container">
    <div class="approval-header">
      <el-button @click="$router.back()" :icon="ArrowLeft">返回</el-button>
      <h3 style="margin-left: 12px;">转派审批管理</h3>
      <el-tag type="danger" style="margin-left: 12px;">{{ pendingList.length }} 条待审批</el-tag>
    </div>

    <!-- 批量操作 -->
    <div class="batch-bar" v-if="pendingList.length > 0">
      <el-button type="success" @click="batchApprove(true)">批量通过</el-button>
      <el-button type="danger" @click="batchApprove(false)">批量驳回</el-button>
    </div>

    <!-- 待审批列表 -->
    <div class="table-wrapper">
    <el-table :data="pendingList" stripe border v-loading="loading">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="orderNo" label="工单编号" width="150" show-overflow-tooltip />
      <el-table-column prop="orderType" label="类型" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.orderType === '安装工单' ? 'success' : 'warning'" size="small">{{ row.orderType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="customerName" label="客户名称" width="100" show-overflow-tooltip />
      <el-table-column prop="assignToUserName" label="原维修人员" width="100" align="center" />
      <el-table-column prop="transferReason" label="转派原因" min-width="140" show-overflow-tooltip />
      <el-table-column prop="transferToUserName" label="目标人员" width="100" align="center" />
      <el-table-column prop="createTime" label="申请时间" width="160" align="center" />
      <el-table-column label="操作" width="120" fixed="right" align="center">
        <template #default="{ row }">
          <el-button type="success" link @click="handleApprove(row, true)">通过</el-button>
          <el-button type="danger" link @click="handleApprove(row, false)">驳回</el-button>
          <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <div v-if="!loading && pendingList.length === 0" style="text-align: center; padding: 40px; color: #999;">
      暂无待审批工单
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getOrderList, transferApprove, transferApproveBatch } from '@/api/warranty'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const pendingList = ref([])

const loadPendingList = async () => {
  loading.value = true
  try {
    const res = await getOrderList({ status: '转派待审批' })
    if (res.code === 200) pendingList.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const handleApprove = async (row, approved) => {
  const action = approved ? '通过' : '驳回'
  try {
    await ElMessageBox.confirm(`确定${action}该转派申请？`, '转派审批', { type: approved ? 'success' : 'warning' })
  } catch { return }

  loading.value = true
  try {
    const res = await transferApprove({
      id: row.id,
      approved: String(approved),
      operatorName: userStore.user?.realName || userStore.user?.username
    })
    if (res.code === 200) {
      ElMessage.success(`转派申请已${action}`)
      loadPendingList()
    } else { ElMessage.error(res.message || '操作失败') }
  } catch (e) { ElMessage.error('操作失败') }
  finally { loading.value = false }
}

const batchApprove = async (approved) => {
  const action = approved ? '通过' : '驳回'
  try {
    await ElMessageBox.confirm(`确定批量${action}所有 ${pendingList.value.length} 条转派申请？`, '批量审批', { type: approved ? 'success' : 'warning' })
  } catch { return }

  loading.value = true
  try {
    const items = pendingList.value.map(w => ({ id: w.id }))
    const res = await transferApproveBatch({
      items,
      approved: String(approved),
      operatorName: userStore.user?.realName || userStore.user?.username
    })
    if (res.code === 200) {
      ElMessage.success(`批量${action}成功`)
      loadPendingList()
    } else { ElMessage.error(res.message || '操作失败') }
  } catch (e) { ElMessage.error('操作失败') }
  finally { loading.value = false }
}

const viewDetail = (row) => {
  router.push({ path: '/warranty-detail', query: { id: row.id } })
}

onMounted(() => { loadPendingList() })
</script>

<style scoped>
.approval-container { padding: 8px; }
.approval-header { display: flex; align-items: center; margin-bottom: 16px; }
.batch-bar { margin-bottom: 12px; display: flex; gap: 8px; }
</style>
