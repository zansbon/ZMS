<template>
  <div class="warranty-container">
    <!-- 统计卡片（仅管理员） -->
    <div v-if="userStore.isAdmin" class="stats-section">
      <!-- 第一行：全部 -->
      <div class="stat-row">
        <div class="stat-row-label">全部</div>
        <div class="stat-card" style="border-left: 4px solid #409eff;" @click="searchByTypeAndStatus('', '')">
          <div class="stat-num">{{ stats.total }}</div>
          <div class="stat-label">全部工单</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #67c23a;" @click="searchByTypeAndStatus('安装工单', '')">
          <div class="stat-num">{{ stats.installTotal }}</div>
          <div class="stat-label">安装</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #e6a23c;" @click="searchByTypeAndStatus('维修工单', '')">
          <div class="stat-num">{{ stats.repairTotal }}</div>
          <div class="stat-label">维修</div>
        </div>
      </div>
      <!-- 第二行：安装类 -->
      <div class="stat-row">
        <div class="stat-row-label">安装类</div>
        <div class="stat-card" style="border-left: 4px solid #67c23a;" @click="searchByTypeAndStatus('安装工单', '')">
          <div class="stat-num">{{ stats.install?.total }}</div>
          <div class="stat-label">全部</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #e6a23c;" @click="searchByTypeAndStatus('安装工单', '待安装/维修')">
          <div class="stat-num">{{ stats.install?.pending }}</div>
          <div class="stat-label">待安装</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #f56c6c;" @click="searchByTypeAndStatus('安装工单', '转派待审批')">
          <div class="stat-num">{{ stats.install?.transferPending }}</div>
          <div class="stat-label">转派审批</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #909399;" @click="searchByTypeAndStatus('安装工单', '挂单状态')">
          <div class="stat-num">{{ stats.install?.hang }}</div>
          <div class="stat-label">挂单</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #409eff;" @click="searchByTypeAndStatus('安装工单', '待评价')">
          <div class="stat-num">{{ stats.install?.evaluating }}</div>
          <div class="stat-label">待评价</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #67c23a;" @click="searchByTypeAndStatus('安装工单', '竣工')">
          <div class="stat-num">{{ stats.install?.completed }}</div>
          <div class="stat-label">竣工</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #f56c6c;">
          <div class="stat-num">{{ stats.install?.timeout }}</div>
          <div class="stat-label">超时</div>
        </div>
      </div>
      <!-- 第三行：维修类 -->
      <div class="stat-row">
        <div class="stat-row-label">维修类</div>
        <div class="stat-card" style="border-left: 4px solid #e6a23c;" @click="searchByTypeAndStatus('维修工单', '')">
          <div class="stat-num">{{ stats.repair?.total }}</div>
          <div class="stat-label">全部</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #e6a23c;" @click="searchByTypeAndStatus('维修工单', '待安装/维修')">
          <div class="stat-num">{{ stats.repair?.pending }}</div>
          <div class="stat-label">待维修</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #f56c6c;" @click="searchByTypeAndStatus('维修工单', '转派待审批')">
          <div class="stat-num">{{ stats.repair?.transferPending }}</div>
          <div class="stat-label">转派审批</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #909399;" @click="searchByTypeAndStatus('维修工单', '挂单状态')">
          <div class="stat-num">{{ stats.repair?.hang }}</div>
          <div class="stat-label">挂单</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #409eff;" @click="searchByTypeAndStatus('维修工单', '待评价')">
          <div class="stat-num">{{ stats.repair?.evaluating }}</div>
          <div class="stat-label">待评价</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #67c23a;" @click="searchByTypeAndStatus('维修工单', '竣工')">
          <div class="stat-num">{{ stats.repair?.completed }}</div>
          <div class="stat-label">竣工</div>
        </div>
        <div class="stat-card" style="border-left: 4px solid #f56c6c;">
          <div class="stat-num">{{ stats.repair?.timeout }}</div>
          <div class="stat-label">超时</div>
        </div>
      </div>
    </div>

    <!-- 操作栏 -->
    <div class="action-bar">
      <el-button type="primary" @click="openCreateDialog" v-if="canCreateWarranty">新建工单</el-button>
      <el-button type="warning" @click="openFlowConfigDialog" v-if="userStore.isAdmin">流程配置</el-button>
      <el-button type="danger" @click="$router.push('/warranty-approval')" v-if="userStore.isAdmin">
        转派审批 ({{ (stats.install?.transferPending || 0) + (stats.repair?.transferPending || 0) }})
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="search.keyword" placeholder="工单号/客户/串号/车牌" clearable style="width: 180px;" @clear="loadList" @keyup.enter="loadList" />
      <el-select v-model="search.orderType" placeholder="工单类型" clearable style="width: 120px;" @change="loadList">
        <el-option label="安装工单" value="安装工单" />
        <el-option label="维修工单" value="维修工单" />
      </el-select>
      <el-select v-model="search.status" placeholder="工单状态" clearable style="width: 120px;" @change="loadList">
        <el-option label="待安装/维修" value="待安装/维修" />
        <el-option label="转派待审批" value="转派待审批" />
        <el-option label="挂单状态" value="挂单状态" />
        <el-option label="待评价" value="待评价" />
        <el-option label="竣工" value="竣工" />
      </el-select>
      <el-date-picker v-model="search.dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期"
        value-format="YYYY-MM-DD" style="width: 200px;" @change="loadList" />
      <el-button type="primary" @click="loadList">搜索</el-button>
    </div>

    <!-- 工单列表 -->
    <div class="table-wrapper">
    <el-table :data="list" stripe border v-loading="loading" style="width: 100%;">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="orderNo" label="工单编号" width="150" show-overflow-tooltip />
      <el-table-column prop="orderType" label="类型" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.orderType === '安装工单' ? 'success' : 'warning'" size="small">{{ row.orderType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="customerName" label="客户名称" width="100" show-overflow-tooltip />
      <el-table-column prop="contactPhone" label="联系电话" width="110" align="center" />
      <el-table-column prop="faultDescription" label="需求描述" min-width="140" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)" size="small">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="assignToUserName" label="维修人员" width="90" align="center" />
      <el-table-column prop="createTime" label="创建时间" width="160" align="center" />
      <el-table-column label="操作" width="160" fixed="right" align="center">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="viewDetail(row)">详情</el-button>
          <!-- 管理员：审核、删除 -->
          <el-button v-if="userStore.isAdmin && row.status === '转派待审批'" type="danger" link size="small" @click="$router.push('/warranty-approval')">审核</el-button>
          <el-button v-if="userStore.isAdmin" type="danger" link size="small" @click="handleDeleteWarranty(row)">删除</el-button>
          <!-- 非管理员且非环节1、环节3人员操作 -->
          <template v-if="!userStore.isAdmin && !isStage1User && !isStage3User">
            <template v-if="row.status === '待安装/维修'">
              <el-button type="success" link size="small" @click="openReturnDialog(row)">回单</el-button>
              <el-button type="warning" link size="small" @click="openTransferDialog(row)">转派</el-button>
              <el-button type="info" link size="small" @click="openHangDialog(row)">挂单</el-button>
            </template>
            <template v-if="row.status === '挂单状态'">
              <el-button type="success" link size="small" @click="handleResume(row)">恢复</el-button>
            </template>
          </template>
          <!-- 环节3人员评价 -->
          <el-button v-if="!userStore.isAdmin && isStage3User && row.status === '待评价'" type="warning" link size="small" @click="openEvaluateDialog(row)">评价</el-button>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- 新建工单弹窗 -->
    <el-dialog v-model="createDialogVisible" title="新建工单" :width="isMobile ? '95%' : '600px'" destroy-on-close>
      <el-form :model="createForm" label-width="100px" :rules="createRules" ref="createFormRef">
        <el-form-item label="工单类型" prop="orderType">
          <el-radio-group v-model="createForm.orderType">
            <el-radio value="维修工单">维修工单</el-radio>
            <el-radio value="安装工单">安装工单</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="设备串号" prop="serialNo">
          <el-input v-model="createForm.serialNo" placeholder="请输入设备串号" />
        </el-form-item>
        <el-form-item label="车牌号">
          <el-input v-model="createForm.plateNo" placeholder="请输入车牌号" />
        </el-form-item>
        <el-form-item label="客户名称" prop="customerName">
          <el-input v-model="createForm.customerName" placeholder="请输入客户名称" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="createForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="客户地址">
          <el-input v-model="createForm.customerAddress" placeholder="请输入客户地址" />
        </el-form-item>
        <el-form-item label="需求描述" prop="faultDescription">
          <el-input v-model="createForm.faultDescription" type="textarea" :rows="3" placeholder="请输入故障描述或安装需求" />
        </el-form-item>
        <el-form-item label="维修人员" prop="assignToUserId">
          <el-select v-model="createForm.assignToUserId" placeholder="请选择维修人员" style="width: 100%;">
            <el-option v-for="u in repairUsers" :key="u.id" :value="String(u.id)" :label="u.realName || u.username" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleCreate">提交工单</el-button>
      </template>
    </el-dialog>

    <!-- 回单弹窗 -->
    <el-dialog v-model="returnDialogVisible" title="完工回单" :width="isMobile ? '95%' : '550px'" destroy-on-close>
      <el-form :model="returnForm" label-width="100px">
        <el-form-item label="工单编号">
          <el-tag>{{ returnForm.orderNo }}</el-tag>
        </el-form-item>
        <el-form-item label="结果" required>
          <el-radio-group v-model="returnForm.handleResult">
            <el-radio value="成功">成功</el-radio>
            <el-radio value="失败">失败</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理过程" required>
          <el-input v-model="returnForm.handleContent" type="textarea" :rows="4" placeholder="请输入维修/安装过程、处理方案、问题解决详情" />
        </el-form-item>
        <el-form-item label="现场图片">
          <UploadArea :files="returnForm.files" @update:files="returnForm.files = $event" accept="image/*" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="returnDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleReturn">提交回单</el-button>
      </template>
    </el-dialog>

    <!-- 转派申请弹窗 -->
    <el-dialog v-model="transferDialogVisible" title="申请转派" :width="isMobile ? '95%' : '550px'" destroy-on-close>
      <el-form :model="transferForm" label-width="100px">
        <el-form-item label="转派原因" required>
          <el-input v-model="transferForm.transferReason" type="textarea" :rows="3" placeholder="请说明无法处理的原因" />
        </el-form-item>
        <el-form-item label="现场图片">
          <UploadArea :files="transferForm.files" @update:files="transferForm.files = $event" accept="image/*" />
        </el-form-item>
        <el-form-item label="目标人员" required>
          <el-select v-model="transferForm.transferToUserId" placeholder="请选择转派目标维修人员" style="width: 100%;">
            <el-option v-for="u in repairUsers" :key="u.id" :value="String(u.id)" :label="u.realName || u.username" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="transferDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleTransfer">提交转派申请</el-button>
      </template>
    </el-dialog>

    <!-- 挂单弹窗 -->
    <el-dialog v-model="hangDialogVisible" title="申请挂单" :width="isMobile ? '95%' : '550px'" destroy-on-close>
      <el-form :model="hangForm" label-width="100px">
        <el-form-item label="挂单原因" required>
          <el-input v-model="hangForm.hangReason" type="textarea" :rows="3" placeholder="请说明挂单原因（如客户车辆外出、无法到场等）" />
        </el-form-item>
        <el-form-item label="预计恢复时间">
          <el-date-picker v-model="hangForm.hangEstimateTime" type="datetime" placeholder="选择预计恢复时间" value-format="YYYY-MM-DD HH:mm" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="现场图片">
          <UploadArea :files="hangForm.files" @update:files="hangForm.files = $event" accept="image/*" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="hangDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleHang">提交挂单</el-button>
      </template>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog v-model="evaluateDialogVisible" title="质检评价" :width="isMobile ? '95%' : '500px'" destroy-on-close>
      <el-form :model="evaluateForm" label-width="100px">
        <el-form-item label="工单编号">
          <el-tag>{{ evaluateForm.orderNo }}</el-tag>
        </el-form-item>
        <el-form-item label="结果">
          <el-tag :type="evaluateForm.handleResult === '成功' ? 'success' : 'danger'">{{ evaluateForm.handleResult }}</el-tag>
        </el-form-item>
        <el-form-item label="评分" required>
          <el-rate v-model="evaluateForm.rating" show-text :texts="['很差', '差', '一般', '好', '非常好']" :colors="['#f56c6c', '#e6a23c', '#67c23a', '#409eff', '#409eff']" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="evaluateForm.ratingComment" type="textarea" :rows="3" placeholder="请输入评价内容（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleEvaluate">提交评价</el-button>
      </template>
    </el-dialog>

    <!-- 流程配置弹窗 -->
    <el-dialog v-model="flowConfigVisible" title="流程环节配置" :width="isMobile ? '95%' : '650px'" destroy-on-close>
      <div class="flow-config-hint">配置三大业务环节的名称、操作人员和时限。</div>
      <div v-for="(stage, index) in flowForm.stages" :key="index" class="flow-stage-card">
        <div class="flow-stage-header">
          <span class="stage-title">环节{{ index + 1 }}</span>
          <el-input v-model="stage.stageName" :placeholder="defaultStageNames[index]" style="width: 160px;" />
          <div style="margin-left: 12px; display: flex; align-items: center; gap: 4px;">
            <span style="font-size: 13px; color: #666;">时限</span>
            <el-input-number v-model="stage.timeLimit" :min="0" :max="720" size="small" style="width: 120px;" />
            <span style="font-size: 12px; color: #999;">小时(0不限)</span>
          </div>
          <div v-if="index === 1" style="margin-left: 12px; display: flex; align-items: center; gap: 4px;">
            <span style="font-size: 13px; color: #666;">最大转派</span>
            <el-input-number v-model="stage.maxTransferCount" :min="0" :max="99" size="small" style="width: 100px;" />
            <span style="font-size: 12px; color: #999;">次(0不限)</span>
          </div>
        </div>
        <div class="flow-stage-users">
          <el-checkbox-group v-model="stage.selectedUserIds">
            <el-checkbox v-for="user in userList" :key="user.id" :value="user.id">
              {{ user.realName || user.username }}
            </el-checkbox>
          </el-checkbox-group>
        </div>
      </div>
      <template #footer>
        <el-button @click="flowConfigVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveFlowConfig">保存配置</el-button>
      </template>
    </el-dialog>

    <!-- 业绩统计弹窗 -->
    <el-dialog v-model="performanceVisible" title="人员业绩统计" :width="isMobile ? '95%' : '500px'" destroy-on-close>
      <div style="margin-bottom: 12px;">
        <el-date-picker v-model="performanceMonth" type="month" placeholder="选择月份" value-format="YYYY-MM" @change="loadPerformance" />
      </div>
      <el-table :data="performanceData" border>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="name" label="维修人员" />
        <el-table-column prop="count" label="工单数量" width="100" align="center" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import UploadArea from '@/components/UploadArea.vue'
import request from '@/utils/request'
import {
  createOrder, getOrderList, returnOrder, transferApply,
  hangOrder, resumeOrder, evaluateOrder, getStatistics,
  getPerformance, saveAttachments, getFlowConfig, saveFlowConfig as apiSaveFlowConfig, getUserList
} from '@/api/warranty'

const router = useRouter()
const userStore = useUserStore()
const canCreateWarranty = computed(() => {
  if (userStore.isAdmin) return false
  if (stage1UserIds.value.length === 0) return true
  return stage1UserIds.value.includes(userStore.user?.id)
})
const isStage1User = computed(() => {
  if (userStore.isAdmin) return false
  if (stage1UserIds.value.length === 0) return false
  return stage1UserIds.value.includes(userStore.user?.id)
})
const isStage3User = computed(() => {
  if (userStore.isAdmin) return false
  if (stage3UserIds.value.length === 0) return false
  return stage3UserIds.value.includes(userStore.user?.id)
})

const loading = ref(false)
const saving = ref(false)
const isMobile = ref(false)
const list = ref([])
const userList = ref([])
const repairUsers = ref([])

const stats = reactive({ total: 0, installTotal: 0, repairTotal: 0, install: { total: 0, pending: 0, transferPending: 0, hang: 0, evaluating: 0, completed: 0, timeout: 0 }, repair: { total: 0, pending: 0, transferPending: 0, hang: 0, evaluating: 0, completed: 0, timeout: 0 } })

const search = reactive({ keyword: '', orderType: '', status: '', dateRange: null })

const defaultStageNames = ['派单环节', '安装维修环节', '质检环节']

// 弹窗控制
const createDialogVisible = ref(false)
const returnDialogVisible = ref(false)
const transferDialogVisible = ref(false)
const hangDialogVisible = ref(false)
const evaluateDialogVisible = ref(false)
const flowConfigVisible = ref(false)
const performanceVisible = ref(false)
const stage1UserIds = ref([])
const stage3UserIds = ref([])

// 表单数据
const createForm = reactive({
  orderType: '维修工单', serialNo: '', plateNo: '', customerName: '',
  contactPhone: '', customerAddress: '', faultDescription: '', assignToUserId: ''
})
const createRules = {
  orderType: [{ required: true, message: '请选择工单类型', trigger: 'change' }],
  customerName: [{ required: true, message: '请输入客户名称', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  faultDescription: [{ required: true, message: '请输入需求描述', trigger: 'blur' }],
  assignToUserId: [{ required: true, message: '请选择维修人员', trigger: 'change' }]
}
const returnForm = reactive({ id: null, orderNo: '', handleResult: '', handleContent: '', files: [] })
const transferForm = reactive({ id: null, transferReason: '', transferToUserId: '', files: [] })
const hangForm = reactive({ id: null, hangReason: '', hangEstimateTime: '', files: [] })
const evaluateForm = reactive({ id: null, orderNo: '', handleResult: '', rating: 0, ratingComment: '' })

const flowForm = reactive({
  stages: [
    { stageName: '派单环节', selectedUserIds: [], timeLimit: 0, maxTransferCount: 0 },
    { stageName: '安装维修环节', selectedUserIds: [], timeLimit: 24, maxTransferCount: 0 },
    { stageName: '质检环节', selectedUserIds: [], timeLimit: 48, maxTransferCount: 0 }
  ]
})

const performanceMonth = ref('')
const performanceData = ref([])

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

const checkMobile = () => { isMobile.value = window.innerWidth < 768 }

const searchByTypeAndStatus = (orderType, status) => {
  search.orderType = orderType
  search.status = status
  loadList()
}

const loadList = async () => {
  loading.value = true
  try {
    const params = {}
    if (search.keyword) params.keyword = search.keyword
    if (search.orderType) params.orderType = search.orderType
    if (search.status) params.status = search.status
    if (search.dateRange && search.dateRange.length === 2) {
      params.startDate = search.dateRange[0]
      params.endDate = search.dateRange[1]
    }
    // 非管理员只能看到自己参与过的工单
    if (!userStore.isAdmin && userStore.user?.id) {
      params.repairUserId = userStore.user.id
    }
    const res = await getOrderList(params)
    if (res.code === 200) list.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const loadStatistics = async () => {
  try {
    const res = await getStatistics()
    if (res.code === 200 && res.data) {
      stats.total = res.data.total || 0
      stats.installTotal = res.data.installTotal || 0
      stats.repairTotal = res.data.repairTotal || 0
      if (res.data.install) Object.assign(stats.install, res.data.install)
      if (res.data.repair) Object.assign(stats.repair, res.data.repair)
    }
  } catch (e) { console.error(e) }
}

const loadUserList = async () => {
  try {
    const res = await getUserList()
    if (res.code === 200) {
      userList.value = res.data || []
      // 维修人员：优先取流程配置第二环节的人员，无配置则取全部用户
      try {
        const cfgRes = await getFlowConfig()
        if (cfgRes.code === 200 && cfgRes.data && cfgRes.data.length > 0) {
          const stage1 = cfgRes.data.find(c => c.stageOrder === 1) || cfgRes.data[0]
          if (stage1 && stage1.userIds) {
            stage1UserIds.value = stage1.userIds.split(',').map(s => Number(s.trim())).filter(n => n)
          }
          const stage2 = cfgRes.data.find(c => c.stageOrder === 2) || cfgRes.data[1]
          if (stage2 && stage2.userIds) {
            const ids = stage2.userIds.split(',').map(s => Number(s.trim())).filter(n => n)
            repairUsers.value = userList.value.filter(u => ids.includes(u.id))
          } else {
            repairUsers.value = userList.value
          }
          const stage3 = cfgRes.data.find(c => c.stageOrder === 3) || cfgRes.data[2]
          if (stage3 && stage3.userIds) {
            stage3UserIds.value = stage3.userIds.split(',').map(s => Number(s.trim())).filter(n => n)
          }
        } else {
          repairUsers.value = userList.value
        }
      } catch (e) {
        repairUsers.value = userList.value
      }
    }
  } catch (e) { console.error(e) }
}

const loadPerformance = async () => {
  try {
    const res = await getPerformance({ month: performanceMonth.value })
    if (res.code === 200 && res.data) {
      performanceData.value = Object.entries(res.data).map(([name, count]) => ({ name, count }))
    }
  } catch (e) { console.error(e) }
}

// 打开弹窗
const openCreateDialog = () => {
  Object.assign(createForm, { orderType: '维修工单', serialNo: '', plateNo: '', customerName: '', contactPhone: '', customerAddress: '', faultDescription: '', assignToUserId: '' })
  createDialogVisible.value = true
}

const openReturnDialog = (row) => {
  Object.assign(returnForm, { id: row.id, orderNo: row.orderNo, handleResult: '', handleContent: '', files: [] })
  returnDialogVisible.value = true
}

const openTransferDialog = (row) => {
  Object.assign(transferForm, { id: row.id, transferReason: '', transferToUserId: '', files: [] })
  transferDialogVisible.value = true
}

const openHangDialog = (row) => {
  Object.assign(hangForm, { id: row.id, hangReason: '', hangEstimateTime: '', files: [] })
  hangDialogVisible.value = true
}

const openEvaluateDialog = (row) => {
  Object.assign(evaluateForm, { id: row.id, orderNo: row.orderNo, handleResult: row.handleResult || '', rating: 0, ratingComment: '' })
  evaluateDialogVisible.value = true
}

const openFlowConfigDialog = async () => {
  try {
    const res = await getFlowConfig()
    if (res.code === 200 && res.data && res.data.length > 0) {
      flowForm.stages.forEach((s, i) => { s.selectedUserIds = []; s.timeLimit = 0; s.maxTransferCount = 0 })
      res.data.forEach((cfg, i) => {
        if (i < 3) {
          flowForm.stages[i].stageName = cfg.stageName || defaultStageNames[i]
          flowForm.stages[i].selectedUserIds = cfg.userIds ? cfg.userIds.split(',').map(s => Number(s.trim())).filter(n => n) : []
          flowForm.stages[i].timeLimit = cfg.timeLimit || 0
          flowForm.stages[i].maxTransferCount = cfg.maxTransferCount || 0
        }
      })
    }
  } catch (e) { console.error(e) }
  flowConfigVisible.value = true
}

const viewDetail = (row) => {
  router.push({ path: '/warranty-detail', query: { id: row.id } })
}

// 上传图片并保存记录
const uploadAndSaveAttachments = async (warrantyId, action, files) => {
  if (!files || files.length === 0) return
  try {
    // 先上传每个文件到服务器获取 URL
    const uploadedFiles = []
    for (const file of files) {
      if (file.path) {
        uploadedFiles.push(file)
        continue
      }
      if (file.raw) {
        const fd = new FormData()
        fd.append('file', file.raw)
        const result = await new Promise((resolve, reject) => {
          const xhr = new XMLHttpRequest()
          xhr.open('POST', '/api/upload', true)
          xhr.timeout = 120000
          xhr.onload = () => {
            if (xhr.status >= 200 && xhr.status < 300) {
              try { resolve(JSON.parse(xhr.responseText)) } catch (e) { reject(new Error('解析响应失败')) }
            } else { reject(new Error('HTTP ' + xhr.status)) }
          }
          xhr.onerror = () => reject(new Error('网络错误'))
          xhr.ontimeout = () => reject(new Error('上传超时'))
          xhr.send(fd)
        })
        if (result.code === 200 && result.data) {
          uploadedFiles.push({ name: file.name, path: result.data.url, size: file.raw.size, type: file.raw.type })
        } else { ElMessage.error(result.message || '文件上传失败') }
      }
    }
    if (uploadedFiles.length > 0) {
      await saveAttachments({ warrantyId, action, files: uploadedFiles })
    }
  } catch (e) { console.error('保存附件失败', e) }
}

// 提交操作
const handleCreate = async () => {
  if (!createForm.customerName) { ElMessage.warning('请输入客户名称'); return }
  if (!createForm.contactPhone) { ElMessage.warning('请输入联系电话'); return }
  if (!createForm.faultDescription) { ElMessage.warning('请输入需求描述'); return }
  if (!createForm.assignToUserId) { ElMessage.warning('请选择维修人员'); return }

  saving.value = true
  try {
    const res = await createOrder({
      ...createForm,
      createUserId: userStore.user?.id,
      createUserName: userStore.user?.realName || userStore.user?.username
    })
    if (res.code === 200) {
      ElMessage.success('工单创建成功')
      createDialogVisible.value = false
      loadList()
      loadStatistics()
    } else { ElMessage.error(res.message || '创建失败') }
  } catch (e) { ElMessage.error('创建失败') }
  finally { saving.value = false }
}

const handleReturn = async () => {
  if (!returnForm.handleResult) { ElMessage.warning('请选择结果'); return }
  if (!returnForm.handleContent) { ElMessage.warning('请输入处理过程'); return }

  saving.value = true
  try {
    const res = await returnOrder({
      id: returnForm.id,
      handleResult: returnForm.handleResult,
      handleContent: returnForm.handleContent,
      operatorName: userStore.user?.realName || userStore.user?.username
    })
    if (res.code === 200) {
      ElMessage.success('回单成功')
      returnDialogVisible.value = false
      await uploadAndSaveAttachments(returnForm.id, '回单', returnForm.files)
      loadList()
      loadStatistics()
    } else { ElMessage.error(res.message || '回单失败') }
  } catch (e) { ElMessage.error('回单失败') }
  finally { saving.value = false }
}

const handleTransfer = async () => {
  if (!transferForm.transferReason) { ElMessage.warning('请输入转派原因'); return }
  if (!transferForm.transferToUserId) { ElMessage.warning('请选择目标人员'); return }

  saving.value = true
  try {
    const res = await transferApply({
      id: transferForm.id,
      transferReason: transferForm.transferReason,
      transferToUserId: transferForm.transferToUserId,
      operatorName: userStore.user?.realName || userStore.user?.username
    })
    if (res.code === 200) {
      ElMessage.success('转派申请已提交')
      transferDialogVisible.value = false
      await uploadAndSaveAttachments(transferForm.id, '转派申请', transferForm.files)
      loadList()
      loadStatistics()
    } else { ElMessage.error(res.message || '转派失败') }
  } catch (e) { ElMessage.error('转派失败') }
  finally { saving.value = false }
}

const handleHang = async () => {
  if (!hangForm.hangReason) { ElMessage.warning('请输入挂单原因'); return }

  saving.value = true
  try {
    const res = await hangOrder({
      id: hangForm.id,
      hangReason: hangForm.hangReason,
      hangEstimateTime: hangForm.hangEstimateTime,
      operatorName: userStore.user?.realName || userStore.user?.username
    })
    if (res.code === 200) {
      ElMessage.success('挂单成功')
      hangDialogVisible.value = false
      await uploadAndSaveAttachments(hangForm.id, '挂单', hangForm.files)
      loadList()
      loadStatistics()
    } else { ElMessage.error(res.message || '挂单失败') }
  } catch (e) { ElMessage.error('挂单失败') }
  finally { saving.value = false }
}

const handleDeleteWarranty = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除此工单？删除后不可恢复。', '删除工单', { type: 'warning' })
    const res = await request({ url: `/warranty/delete/${row.id}`, method: 'delete' })
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadList()
      loadStatistics()
    } else { ElMessage.error(res.message || '删除失败') }
  } catch (e) { if (e !== 'cancel') { console.error('删除工单失败:', e); ElMessage.error(e?.response?.data?.message || e?.message || '删除失败') } }
}

const handleResume = async (row) => {
  try {
    await ElMessageBox.confirm('确定恢复此工单？恢复后可继续处理。', '恢复工单', { type: 'warning' })
  } catch { return }

  saving.value = true
  try {
    const res = await resumeOrder({
      id: row.id,
      operatorName: userStore.user?.realName || userStore.user?.username
    })
    if (res.code === 200) {
      ElMessage.success('工单已恢复')
      loadList()
      loadStatistics()
    } else { ElMessage.error(res.message || '恢复失败') }
  } catch (e) { ElMessage.error('恢复失败') }
  finally { saving.value = false }
}

const handleEvaluate = async () => {
  if (!evaluateForm.rating) { ElMessage.warning('请进行评分'); return }

  saving.value = true
  try {
    const res = await evaluateOrder({
      id: evaluateForm.id,
      rating: evaluateForm.rating,
      ratingComment: evaluateForm.ratingComment,
      operatorName: userStore.user?.realName || userStore.user?.username
    })
    if (res.code === 200) {
      ElMessage.success('评价完成，工单已竣工')
      evaluateDialogVisible.value = false
      loadList()
      loadStatistics()
    } else { ElMessage.error(res.message || '评价失败') }
  } catch (e) { ElMessage.error('评价失败') }
  finally { saving.value = false }
}

const saveFlowConfig = async () => {
  for (const s of flowForm.stages) {
    if (!s.stageName.trim()) { ElMessage.warning('请填写环节名称'); return }
    if (s.selectedUserIds.length === 0) { ElMessage.warning(`"${s.stageName}" 请至少选择一个人员`); return }
  }
  saving.value = true
  try {
    const stages = flowForm.stages.map((s, i) => {
      const userIds = s.selectedUserIds.join(',')
      const userNames = s.selectedUserIds.map(uid => {
        const u = userList.value.find(u => u.id === uid)
        return u ? (u.realName || u.username) : ''
      }).join(',')
      return { stageOrder: i + 1, stageName: s.stageName, userIds, userNames, timeLimit: s.timeLimit || 0, maxTransferCount: s.maxTransferCount || 0 }
    })
    const res = await apiSaveFlowConfig({ stages })
    if (res.code === 200) {
      ElMessage.success('流程配置保存成功')
      flowConfigVisible.value = false
    } else { ElMessage.error(res.message || '保存失败') }
  } catch (e) { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
  loadList()
  loadUserList()
  loadStatistics()
  // 默认当前月
  performanceMonth.value = new Date().toISOString().slice(0, 7)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', checkMobile)
})
</script>

<style scoped>
.warranty-container { padding: 8px; }
.stats-section { display: flex; flex-direction: column; gap: 8px; margin-bottom: 12px; }
.stat-row { display: flex; gap: 8px; align-items: stretch; flex-wrap: wrap; }
.stat-row-label { display: flex; align-items: center; padding: 0 12px; background: #f0f2f5; border-radius: 6px; font-size: 13px; font-weight: 600; color: #333; min-width: 60px; justify-content: center; }
.stat-card { flex: 1; min-width: 100px; background: #fff; border-radius: 6px; padding: 10px 14px; box-shadow: 0 1px 3px rgba(0,0,0,0.08); cursor: pointer; transition: box-shadow 0.2s; }
.stat-card:hover { box-shadow: 0 2px 8px rgba(0,0,0,0.15); }
.stat-num { font-size: 22px; font-weight: 600; color: #333; }
.stat-label { font-size: 12px; color: #999; margin-top: 2px; }
.action-bar { margin-bottom: 10px; display: flex; gap: 8px; flex-wrap: wrap; }
.search-bar { display: flex; gap: 8px; margin-bottom: 10px; flex-wrap: wrap; align-items: center; }
.flow-config-hint { font-size: 13px; color: #999; margin-bottom: 12px; }
.flow-stage-card { border: 1px solid #e4e7ed; border-radius: 6px; padding: 12px; margin-bottom: 10px; }
.flow-stage-header { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; flex-wrap: wrap; }
.stage-title { font-weight: 600; font-size: 14px; color: #333; }
.flow-stage-users { padding-left: 0; }
.flow-stage-users .el-checkbox { margin-right: 12px; margin-bottom: 4px; }
.table-wrapper { overflow-x: auto; -webkit-overflow-scrolling: touch; }

@media (max-width: 767px) {
  .warranty-container { padding: 4px; }
  .stats-section { gap: 6px; }
  .stat-row { gap: 4px; }
  .stat-row-label { min-width: 44px; font-size: 12px; padding: 0 6px; }
  .stat-card { min-width: 80px; padding: 8px; }
  .stat-num { font-size: 18px; }
  .search-bar { gap: 6px; }
}
</style>
