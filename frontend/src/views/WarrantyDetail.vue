<template>
  <div class="detail-container" v-loading="loading">
    <div class="detail-header">
      <el-button @click="$router.back()" :icon="ArrowLeft">返回</el-button>
      <h3 style="margin-left: 12px;">工单详情</h3>
      <el-tag :type="statusTagType(warranty.status)" size="large" style="margin-left: 12px;">{{ warranty.status }}</el-tag>
    </div>

    <!-- 两列布局 -->
    <div class="detail-two-col">
      <!-- 左列 -->
      <div class="detail-left">
        <!-- 流程进度 -->
        <div class="section-card" v-if="processSteps.length > 0">
          <h4 class="section-title">流程进度</h4>
          <div class="warranty-process">
            <template v-for="(step, idx) in processSteps" :key="idx">
              <div v-if="step.type === 'main'" class="process-main-node" :class="{ active: step.active, completed: step.completed }">
                <div class="process-node-content">{{ step.label }}</div>
                <div v-if="step.duration" class="process-node-duration">{{ step.duration }}</div>
              </div>
              <div v-else class="process-sub-column" :class="{ completed: step.completed }">
                <div class="process-sub-header">
                  <div class="process-sub-label" :class="{ completed: step.completed }">安装/维修</div>
                  <div v-if="step.duration" class="process-sub-duration">{{ step.duration }}</div>
                </div>
                <div class="timeline">
                  <template v-for="(sub, si) in step.items" :key="si">
                    <div v-if="sub.side" class="timeline-item timeline-side-item">
                      <div class="timeline-dot"></div>
                      <div class="timeline-side-card" :class="{ 'is-pending': sub.pending, 'is-completed': sub.completed }">
                        <span class="side-label">{{ sub.label }}</span>
                        <span v-if="sub.duration" class="side-duration">{{ sub.duration }}</span>
                      </div>
                    </div>
                    <div v-else class="timeline-item">
                      <div class="timeline-dot" :class="{ 'dot-green': sub.completed, 'dot-blue': sub.active, 'dot-red': sub.pending }"></div>
                      <div class="timeline-card" :class="{ active: sub.active, completed: sub.completed, pending: sub.pending }">
                        {{ sub.label }}
                        <span v-if="sub.duration" class="timeline-card-duration">{{ sub.duration }}</span>
                      </div>
                    </div>
                  </template>
                </div>
              </div>
              <div v-if="idx < processSteps.length - 1" class="process-arrow">→</div>
            </template>
          </div>
        </div>

        <!-- 基本信息 -->
        <div class="section-card">
          <h4 class="section-title">基本信息</h4>
          <el-descriptions :column="isMobile ? 1 : 2" border size="small">
            <el-descriptions-item label="工单编号">{{ warranty.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="工单类型">
              <el-tag :type="warranty.orderType === '安装工单' ? 'success' : 'warning'" size="small">{{ warranty.orderType }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="状态">{{ warranty.status }}</el-descriptions-item>
            <el-descriptions-item label="设备串号">{{ warranty.serialNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="车牌号">{{ warranty.plateNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="客户名称">{{ warranty.customerName }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ warranty.contactPhone }}</el-descriptions-item>
            <el-descriptions-item label="客户地址" :span="2">{{ warranty.customerAddress || '-' }}</el-descriptions-item>
            <el-descriptions-item label="需求描述" :span="2">{{ warranty.faultDescription }}</el-descriptions-item>
            <el-descriptions-item label="接单人">{{ warranty.createUserName }}</el-descriptions-item>
            <el-descriptions-item label="维修人员">{{ warranty.assignToUserName }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ warranty.createTime }}</el-descriptions-item>
            <el-descriptions-item label="派单时间">{{ warranty.assignTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="回单时间">{{ warranty.handleTime || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 处理结果 -->
        <div class="section-card" v-if="warranty.handleResult">
          <h4 class="section-title">处理结果</h4>
          <el-descriptions :column="isMobile ? 1 : 2" border size="small">
            <el-descriptions-item label="结果">
              <el-tag :type="warranty.handleResult === '成功' ? 'success' : 'danger'">{{ warranty.handleResult }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="处理说明">{{ warranty.handleContent || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 挂单信息 -->
        <div class="section-card" v-if="warranty.hangReason">
          <h4 class="section-title">挂单信息</h4>
          <el-descriptions :column="isMobile ? 1 : 2" border size="small">
            <el-descriptions-item label="挂单原因">{{ warranty.hangReason }}</el-descriptions-item>
            <el-descriptions-item label="预计恢复">{{ warranty.hangEstimateTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="挂单时间">{{ warranty.hangTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="恢复时间">{{ warranty.returnTime || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 评价信息 -->
        <div class="section-card" v-if="warranty.rating">
          <h4 class="section-title">质检评价</h4>
          <div style="display: flex; align-items: center; gap: 12px;">
            <el-rate v-model="warranty.rating" disabled :colors="['#f56c6c', '#e6a23c', '#67c23a', '#409eff', '#409eff']" />
            <span style="font-size: 14px; color: #666;">{{ warranty.rating }}星</span>
          </div>
          <div v-if="warranty.ratingComment" style="margin-top: 8px; color: #666;">{{ warranty.ratingComment }}</div>
        </div>
      </div>

      <!-- 右列：操作日志 -->
      <div class="section-card detail-right">
        <h4 class="section-title">操作日志</h4>
        <el-timeline>
          <el-timeline-item v-for="log in logs" :key="log.id" :timestamp="log.createTime" placement="top">
            <div class="log-item">
              <el-tag size="small" :type="logTagType(log.action)">{{ log.action }}</el-tag>
              <div class="log-detail">{{ log.actionDetail }}</div>
              <div v-if="getLogImages(log.id).length > 0" class="log-images">
                <el-image
                  v-for="img in getLogImages(log.id)"
                  :key="img.id"
                  :src="img.filePath"
                  :preview-src-list="previewList"
                  :initial-index="getPreviewIndex(img)"
                  fit="cover"
                  class="log-thumb"
                />
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
        <div v-if="logs.length === 0" style="color: #999; text-align: center; padding: 20px;">暂无操作日志</div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getOrderDetail } from '@/api/warranty'

const route = useRoute()
const loading = ref(false)
const isMobile = ref(window.innerWidth < 768)

const warranty = ref({})
const logs = ref([])
const attachments = ref([])

const processSteps = computed(() => {
  const w = warranty.value
  if (!w || !w.id) return []
  const status = w.status || ''
  const lg = logs.value || []

  const formatDuration = (startStr, endStr) => {
    if (!startStr) return ''
    const start = new Date(startStr.replace(' ', 'T'))
    const end = endStr ? new Date(endStr.replace(' ', 'T')) : new Date()
    const diffMs = end - start
    if (diffMs < 0) return ''
    const mins = Math.floor(diffMs / 60000)
    if (mins < 60) return mins + '分钟'
    const hours = Math.floor(mins / 60)
    const remainMins = mins % 60
    if (hours < 24) return hours + '小时' + (remainMins > 0 ? remainMins + '分钟' : '')
    const days = Math.floor(hours / 24)
    const remainHours = hours % 24
    return days + '天' + (remainHours > 0 ? remainHours + '小时' : '')
  }

  // 从日志中提取安装/维修环节的子步骤（带时间戳）
  const subSteps = []

  // 从提单日志中提取最初指派人
  const createLog = lg.find(l => l.action === '提单')
  const firstAssignee = createLog ? (createLog.actionDetail.match(/指派维修人员\[([^\]]+)\]/) || [])[1] : w.assignToUserName

  const repairLabel = w.orderType === '安装工单' ? '安装' : '维修'

  // 特殊处理：转派待审批状态，直接用工单当前数据构建
  if (status === '转派待审批' && w.assignToUserName && w.transferToUserName) {
    subSteps.push({ label: w.assignToUserName + ' 转派', completed: true, active: false, startTime: w.assignTime || w.createTime, endTime: w.updateTime })
    subSteps.push({ label: '转派 申请', completed: false, active: false, startTime: w.updateTime, endTime: null, side: true })
    subSteps.push({ label: w.transferToUserName + ' ' + repairLabel, completed: false, active: false, startTime: null, endTime: null, side: false })
  } else if (firstAssignee) {
    subSteps.push({ label: firstAssignee + ' ' + repairLabel, completed: false, active: false, startTime: w.assignTime || w.createTime, endTime: null })
  }
  let currentAssignee = firstAssignee || w.assignToUserName
  let originalAssignee = firstAssignee || w.assignToUserName
  if (status !== '转派待审批') {
  for (const log of lg) {
    const action = log.action || ''
    const detail = log.actionDetail || ''
    const logTime = log.createTime || ''
    if (action.includes('转派申请')) {
      if (!detail || action.includes('上传图片')) continue
      for (let i = subSteps.length - 1; i >= 0; i--) {
        if (!subSteps[i].endTime && !subSteps[i].side && (subSteps[i].label.includes('安装') || subSteps[i].label.includes('维修'))) {
          subSteps[i].label = subSteps[i].label.replace(/安装|维修/, '转派')
          subSteps[i].endTime = logTime
          subSteps[i].completed = true
          break
        }
      }
      const match = detail.match(/申请转派至\[([^\]]+)\]/)
      subSteps.push({ label: '转派 申请', completed: false, active: false, startTime: logTime, endTime: null, side: true })
      if (match) {
        subSteps.push({ label: match[1] + ' ' + repairLabel, completed: false, active: false, startTime: null, endTime: null, side: false })
        currentAssignee = match[1]
      }
    } else if (action.includes('转派审批通过')) {
      for (let i = subSteps.length - 1; i >= 0; i--) {
        if (subSteps[i].label === '转派 申请' && !subSteps[i].completed) { subSteps[i].label = '转派 申请:通过'; subSteps[i].completed = true; subSteps[i].active = false; subSteps[i].endTime = logTime; break }
      }
      for (let i = subSteps.length - 1; i >= 0; i--) {
        if (!subSteps[i].completed && !subSteps[i].side && (subSteps[i].label.includes('安装') || subSteps[i].label.includes('维修'))) {
          subSteps[i].startTime = logTime
          break
        }
      }
    } else if (action.includes('转派审批驳回')) {
      for (let i = subSteps.length - 1; i >= 0; i--) {
        if (subSteps[i].label === '转派 申请' && !subSteps[i].completed) { subSteps[i].label = '转派 申请:驳回'; subSteps[i].completed = true; subSteps[i].active = false; subSteps[i].endTime = logTime; break }
      }
      for (let i = subSteps.length - 1; i >= 0; i--) {
        if (!subSteps[i].completed && !subSteps[i].side && (subSteps[i].label.includes('安装') || subSteps[i].label.includes('维修'))) {
          subSteps.splice(i, 1)
          break
        }
      }
      const rejectMatch = detail.match(/退回原维修人员\[([^\]]+)\]/)
      const rejectAssignee = rejectMatch ? rejectMatch[1] : originalAssignee
      subSteps.push({ label: rejectAssignee + ' ' + repairLabel, completed: false, active: false, startTime: logTime, endTime: null })
      currentAssignee = rejectAssignee
    } else if (action.includes('挂单')) {
      for (let i = subSteps.length - 1; i >= 0; i--) {
        if (!subSteps[i].endTime && (subSteps[i].label.includes('安装') || subSteps[i].label.includes('维修'))) { subSteps[i].completed = true; subSteps[i].endTime = logTime; break }
      }
      subSteps.push({ label: '挂单', completed: true, active: false, startTime: logTime, endTime: logTime })
    } else if (action.includes('恢复')) {
      subSteps.push({ label: '恢复处理', completed: true, active: false, startTime: logTime, endTime: logTime })
      if (currentAssignee) {
        subSteps.push({ label: currentAssignee + ' ' + repairLabel, completed: false, active: false, startTime: logTime, endTime: null })
      }
    } else if (action.includes('回单')) {
      for (let i = subSteps.length - 1; i >= 0; i--) {
        if (!subSteps[i].endTime && (subSteps[i].label.includes('安装') || subSteps[i].label.includes('维修'))) { subSteps[i].completed = true; subSteps[i].active = false; subSteps[i].endTime = logTime; break }
      }
    }
  }
  }

  // 标记当前活跃的子步骤
  // 如果有"转派 申请"未完成，它显示红色；其后的维修人保持灰色
  const transferPendingIdx = subSteps.findIndex(s => s.label === '转派 申请' && !s.completed)
  if (transferPendingIdx >= 0) {
    subSteps[transferPendingIdx].active = true
    subSteps[transferPendingIdx].pending = true  // 红色标记
    // 李四保持灰色，不标记 active
  } else {
    // 只在主轴节点中找第一个未完成的
    const lastPending = subSteps.findIndex(s => !s.completed && !s.side)
    if (lastPending >= 0) subSteps[lastPending].active = true
  }

  // 为子步骤计算耗时
  for (const s of subSteps) {
    s.duration = formatDuration(s.startTime, s.endTime || (s.active ? null : s.endTime))
  }

  // 构建主流程（带耗时）
  const steps = []
  steps.push({ type: 'main', label: '新建工单', completed: true, active: false, duration: formatDuration(w.createTime, w.assignTime || (subSteps[0] ? subSteps[0].startTime : null)) })

  const repairCompleted = status === '待评价' || status === '竣工'
  const repairEndTime = w.handleTime || null
  steps.push({ type: 'sub', items: subSteps, completed: repairCompleted, active: !repairCompleted, duration: formatDuration(w.assignTime || w.createTime, repairEndTime) })

  const evalTime = w.handleTime
  const evalCompleted = status === '竣工'
  const evalActive = status === '待评价'
  steps.push({ type: 'main', label: '评价', completed: evalCompleted, active: evalActive, duration: evalCompleted ? formatDuration(evalTime, w.closeTime || null) : '' })

  steps.push({ type: 'main', label: '竣工', completed: status === '竣工', active: false, duration: '' })

  return steps
})

const previewList = computed(() => attachments.value.map(a => a.filePath))

const getPreviewIndex = (att) => {
  return attachments.value.findIndex(a => a.id === att.id)
}

// 根据 logId 获取对应日志的图片
const getLogImages = (logId) => {
  return attachments.value.filter(a => a.logId === logId)
}

const statusTagType = (status) => {
  const map = {
    '待安装/维修': 'warning',
    '转派待审批': 'danger',
    '挂单状态': 'info',
    '待评价': 'success',
    '竣工': ''
  }
  return map[status] || 'info'
}

const logTagType = (action) => {
  if (action.includes('驳回')) return 'danger'
  if (action.includes('通过')) return 'success'
  if (action.includes('挂单')) return 'info'
  if (action.includes('评价') || action.includes('竣工')) return 'success'
  return 'primary'
}

const loadDetail = async () => {
  const id = route.query.id
  if (!id) return
  loading.value = true
  try {
    const res = await getOrderDetail(id)
    if (res.code === 200 && res.data) {
      warranty.value = res.data.warranty || {}
      logs.value = (res.data.logs || []).filter(l => {
        if (l.action === '转派申请' && !l.actionDetail) return false
        if (l.action && l.action.includes('上传图片')) return false
        return true
      })
      // 把"上传图片"日志的附件重新关联到真正的"转派申请"日志
      const uploadLogIds = (res.data.logs || []).filter(l => l.action && l.action.includes('上传图片')).map(l => l.id)
      const allAtts = (res.data.attachments || []).map(a => {
        if (uploadLogIds.includes(a.logId)) {
          // 找到同工单最近的"转派申请"日志
          const targetLog = logs.value.find(l => l.action === '转派申请' && l.actionDetail)
          if (targetLog) return { ...a, logId: targetLog.id }
        }
        return a
      })
      attachments.value = allAtts
    }
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

onMounted(() => { loadDetail() })
</script>

<style scoped>
.detail-container { padding: 8px; }
.detail-header { display: flex; align-items: center; margin-bottom: 16px; }
.section-card { background: #fff; border-radius: 6px; padding: 16px; margin-bottom: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.08); }
.section-title { font-size: 15px; font-weight: 600; color: #333; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 1px solid #eee; }

/* 两列布局 */
.detail-two-col { display: flex; gap: 12px; align-items: flex-start; }
.detail-left { flex: 1; min-width: 0; }
.detail-right { flex: 1; min-width: 0; position: sticky; top: 12px; max-height: calc(100vh - 80px); overflow-y: auto; }
@media (max-width: 768px) {
  .detail-two-col { flex-direction: column; }
  .detail-right { position: static; max-height: none; }
}
.log-item { display: flex; flex-direction: column; gap: 4px; }
.log-detail { font-size: 13px; color: #666; }
.log-images { display: flex; flex-wrap: wrap; gap: 4px; margin-top: 4px; }
.log-thumb { width: 28px; height: 28px; border-radius: 3px; cursor: pointer; border: 1px solid #eee; flex-shrink: 0; }
.image-grid { display: flex; flex-wrap: wrap; gap: 12px; }
.image-item { display: flex; flex-direction: column; gap: 4px; }
.image-info { font-size: 12px; color: #999; width: 120px; }
.image-action { margin-right: 4px; }
.image-name { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

/* 流程进度 */
.warranty-process { display: flex; align-items: center; gap: 0; overflow-x: auto; padding: 12px 0; }
.process-main-node {
  flex-shrink: 0; padding: 10px 20px; border-radius: 8px; background: #f0f2f5;
  border: 2px solid #dcdfe6; color: #909399; font-size: 14px; font-weight: 600;
  transition: all 0.2s;
}
.process-main-node.completed { background: #e8f5e9; border-color: #67c23a; color: #67c23a; }
.process-main-node.active { background: #ecf5ff; border-color: #409eff; color: #409eff; box-shadow: 0 2px 8px rgba(64,158,255,0.3); }
.process-node-content { white-space: nowrap; }
.process-node-duration { font-size: 10px; color: #909399; margin-top: 2px; }

.process-arrow { flex-shrink: 0; padding: 0 8px; font-size: 18px; color: #c0c4cc; font-weight: bold; }

.process-sub-column { flex-shrink: 0; display: flex; flex-direction: column; align-items: stretch; gap: 8px; min-width: 200px; padding: 12px 16px; border: 2px solid #dcdfe6; border-radius: 12px; background: #fafafa; }
.process-sub-column.completed { border-color: #b3e19d; background: #f0f9eb; }
.process-sub-label { font-size: 11px; color: #909399; background: #f5f7fa; padding: 2px 10px; border-radius: 10px; align-self: center; }
.process-sub-label.completed { color: #67c23a; background: #e1f3d8; }
.process-sub-header { display: flex; align-items: center; justify-content: space-between; }
.process-sub-duration { font-size: 10px; color: #909399; }

/* 竖线时间轴 */
.timeline { position: relative; padding-left: 20px; min-width: 120px; }
.timeline::before {
  content: ''; position: absolute; left: 5px; top: 8px; bottom: 8px;
  width: 2px; background: #e4e7ed; border-radius: 1px;
}
.timeline-item { position: relative; padding: 6px 0; }
.timeline-dot {
  position: absolute; left: -20px; top: 12px;
  width: 12px; height: 12px; border-radius: 50%;
  background: #e4e7ed; border: 2px solid #fff; box-shadow: 0 0 0 1px #dcdfe6;
  z-index: 1;
}
.timeline-dot.dot-green { background: #67c23a; box-shadow: 0 0 0 2px rgba(103,194,58,0.3); }
.timeline-dot.dot-blue { background: #409eff; box-shadow: 0 0 0 2px rgba(64,158,255,0.3); }
.timeline-dot.dot-red { background: #f56c6c; box-shadow: 0 0 0 2px rgba(245,108,108,0.3); }

.timeline-card {
  display: inline-block; padding: 5px 12px; border-radius: 6px; font-size: 12px; font-weight: 500;
  background: #f5f7fa; border: 1.5px solid #e4e7ed; color: #909399; white-space: nowrap;
}
.timeline-card.completed { background: #f0f9eb; border-color: #b3e19d; color: #67c23a; }
.timeline-card.active { background: #ecf5ff; border-color: #a0cfff; color: #409eff; }
.timeline-card.pending { background: #fef0f0; border-color: #fab6b6; color: #f56c6c; }
.timeline-card-duration { font-size: 10px; color: #909399; margin-left: 6px; }

/* 侧面转派分支 */
.timeline-side-item { display: flex; align-items: center; gap: 0; }
.timeline-side-card {
  display: inline-flex; align-items: center; gap: 6px; padding: 4px 10px; border-radius: 4px;
  background: #fafafa; border: 1px dashed #dcdfe6; font-size: 11px; color: #909399;
  margin-left: 12px; position: relative;
}
.timeline-side-card::before {
  content: ''; position: absolute; left: -14px; top: 50%;
  width: 14px; height: 1.5px; background: #dcdfe6;
}
.timeline-side-card::after {
  content: ''; position: absolute; left: -16px; top: 50%; transform: translateY(-50%);
  border: 4px solid transparent; border-left: 5px solid #dcdfe6;
}
.timeline-side-card.is-completed { background: #f0f9eb; border-color: #b3e19d; color: #67c23a; }
.timeline-side-card.is-completed::before { background: #b3e19d; }
.timeline-side-card.is-completed::after { border-left-color: #b3e19d; }
.timeline-side-card.is-pending { background: #fef0f0; border-color: #fab6b6; color: #f56c6c; font-weight: 600; }
.timeline-side-card.is-pending::before { background: #fab6b6; }
.timeline-side-card.is-pending::after { border-left-color: #fab6b6; }
.side-label { white-space: nowrap; }
.side-duration { margin-left: 8px; font-size: 12px; color: #909399; }

@media (max-width: 767px) {
  .detail-container { padding: 4px; }
  .image-grid { gap: 8px; }
  .warranty-process { gap: 0; }
  .process-main-node { padding: 8px 12px; font-size: 12px; }
  .process-sub-column { min-width: 100px; }
  .process-sub-node { padding: 4px 10px; font-size: 11px; }
  .process-arrow { padding: 0 4px; font-size: 14px; }
}
</style>
