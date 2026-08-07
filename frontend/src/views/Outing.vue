<template>
  <div class="outing-container">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 我的外出 -->
      <el-tab-pane label="我的外出" name="mine">
        <div style="margin-bottom: 12px"><el-button type="primary" size="small" @click="openDialog">新增外出</el-button></div>
        <div class="table-wrapper">
        <el-table :data="myList" stripe border size="small" v-loading="loading">
          <el-table-column prop="applicant" label="申请人" width="100" />
          <el-table-column prop="outingType" label="类型" width="120"><template #default="{ row }"><el-tag :type="outingTypeTag(row.outingType)" size="small">{{ row.outingType || '-' }}</el-tag></template></el-table-column>
          <el-table-column prop="destination" label="目的地" width="150" />
          <el-table-column prop="reason" label="事由" />
          <el-table-column prop="startTime" label="开始时间" width="160" />
          <el-table-column prop="endTime" label="结束时间" width="160" />
          <el-table-column prop="status" label="状态" width="90"><template #default="{ row }"><el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag></template></el-table-column>
          <el-table-column label="审批备注" prop="approveRemark" width="140" />
          <el-table-column label="操作" width="110" fixed="right">
            <template #default="{ row }">
              <template v-if="row.status === '待审批'">
                <el-button type="warning" link size="small" @click="openRecallDialog(row)">回撤</el-button>
                <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)"><template #reference><el-button type="danger" link size="small">删除</el-button></template></el-popconfirm>
              </template>
              <template v-else><el-button type="primary" link size="small" @click="openDetailDialog(row)">查看</el-button></template>
            </template>
          </el-table-column>
        </el-table>
        </div>
      </el-tab-pane>

      <!-- 全部外出（需权限） -->
      <el-tab-pane v-if="userStore.canView('outing-all')" name="all">
        <template #label>全部外出</template>
        <div class="table-wrapper">
        <el-table :data="allList" stripe border size="small" v-loading="allLoading">
          <el-table-column prop="applicant" label="申请人" width="100" />
          <el-table-column prop="outingType" label="类型" width="120"><template #default="{ row }"><el-tag :type="outingTypeTag(row.outingType)" size="small">{{ row.outingType || '-' }}</el-tag></template></el-table-column>
          <el-table-column prop="destination" label="目的地" width="150" />
          <el-table-column prop="reason" label="事由" />
          <el-table-column prop="startTime" label="开始时间" width="160" />
          <el-table-column prop="endTime" label="结束时间" width="160" />
          <el-table-column prop="status" label="状态" width="90"><template #default="{ row }"><el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag></template></el-table-column>
          <el-table-column label="审批备注" prop="approveRemark" width="140" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="openAllEditDialog(row)">编辑</el-button>
              <el-button type="info" link size="small" @click="openDetailDialog(row)">查看</el-button>
              <el-popconfirm title="确定删除该申请？" @confirm="handleDeleteAll(row.id)"><template #reference><el-button type="danger" link size="small">删除</el-button></template></el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
        </div>
      </el-tab-pane>

      <!-- 待审批 -->
      <el-tab-pane v-if="isAdmin" name="pending">
        <template #label>待审批 <el-badge v-if="pendingList.length" :value="pendingList.length" :max="99" style="margin-left:4px" /></template>
        <div class="table-wrapper">
        <el-table :data="pendingList" stripe border size="small" v-loading="pendingLoading">
          <el-table-column prop="applicant" label="申请人" width="100" />
          <el-table-column prop="outingType" label="类型" width="120"><template #default="{ row }"><el-tag :type="outingTypeTag(row.outingType)" size="small">{{ row.outingType || '-' }}</el-tag></template></el-table-column>
          <el-table-column prop="destination" label="目的地" width="150" />
          <el-table-column prop="reason" label="事由" />
          <el-table-column prop="startTime" label="开始时间" width="160" />
          <el-table-column prop="endTime" label="结束时间" width="160" />
          <el-table-column prop="createTime" label="提交时间" width="160" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button type="success" size="small" @click="openApproveDialog(row.id)">批准</el-button>
              <el-button type="danger" size="small" @click="openRejectDialog(row.id)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
        </div>
      </el-tab-pane>

      <!-- 考勤预览 -->
      <el-tab-pane v-if="isAdmin" name="attendance">
        <template #label>考勤预览</template>
        <div style="margin-bottom: 16px; display: flex; align-items: center; gap: 12px; flex-wrap: wrap;">
          <el-select v-model="attUserId" placeholder="选择人员" filterable style="width: 140px" @change="loadAttendance">
            <el-option v-for="u in userList" :key="u.id" :label="u.realName || u.username" :value="u.id" />
          </el-select>
          <el-date-picker v-model="attMonth" type="month" format="YYYY年MM月" value-format="YYYY-MM" placeholder="选择月份" style="width: 160px" @change="loadAttendance" />
          <div style="margin-left: auto; display: flex; gap: 16px; font-size: 12px; color: #666;">
            <span style="color: #67c23a;"><span style="display:inline-block;width:12px;height:12px;background:#67c23a;border-radius:2px;vertical-align:middle;margin-right:2px;"></span> 正常</span>
            <span style="color: #f56c6c;"><span style="display:inline-block;width:12px;height:12px;background:#f56c6c;border-radius:2px;vertical-align:middle;margin-right:2px;"></span> 请假</span>
            <span style="color: #e6a23c;"><span style="display:inline-block;width:12px;height:12px;background:#e6a23c;border-radius:2px;vertical-align:middle;margin-right:2px;"></span> 调休</span>
            <span style="color: #409eff;"><span style="display:inline-block;width:12px;height:12px;background:#409eff;border-radius:2px;vertical-align:middle;margin-right:2px;"></span> 因公外出</span>
          </div>
        </div>
        <div v-loading="attLoading" class="att-calendar">
          <table class="att-table">
            <thead>
              <tr>
                <th class="week-hd" v-for="w in ['周日','周一','周二','周三','周四','周五','周六']" :key="w">{{ w }}</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(week, wi) in calWeeks" :key="wi">
                <td v-for="(day, di) in week" :key="wi+'-'+di" :class="['att-cell', !day ? 'att-empty' : isWeekend(di) ? 'att-weekend' : 'att-normal']">
                  <template v-if="day">
                    <div class="cell-date">{{ Number(day.split('-')[2]) }}</div>
                    <div v-if="!isWeekend(di)" class="cell-halves">
                      <el-tooltip :content="attHalfTitle(day, 'am')" placement="top" :disabled="!attHalfTitle(day, 'am')" :show-after="300">
                        <div :class="['cell-half', attHalfClass(day, 'am')]">上午</div>
                      </el-tooltip>
                      <el-tooltip :content="attHalfTitle(day, 'pm')" placement="top" :disabled="!attHalfTitle(day, 'pm')" :show-after="300">
                        <div :class="['cell-half', attHalfClass(day, 'pm')]">下午</div>
                      </el-tooltip>
                    </div>
                  </template>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 新增弹窗 -->
    <el-dialog v-model="dialogVisible" title="新增外出" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="类型"><el-select v-model="form.outingType" style="width:100%"><el-option label="个人事务请假" value="个人事务请假" /><el-option label="调休(因加班)" value="调休(因加班)" /><el-option label="因公外出" value="因公外出" /></el-select></el-form-item>
        <el-form-item label="目的地"><el-input v-model="form.destination" /></el-form-item>
        <el-form-item label="事由"><el-input v-model="form.reason" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="开始时间"><el-date-picker v-model="form.startTime" type="datetime" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm" style="width:100%" /></el-form-item>
        <el-form-item label="结束时间"><el-date-picker v-model="form.endTime" type="datetime" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="saving" @click="handleSave">提交</el-button></template>
    </el-dialog>

    <!-- 管理员编辑弹窗 -->
    <el-dialog v-model="allEditVisible" title="编辑外出申请" width="500px">
      <el-form :model="allEditForm" label-width="80px">
        <el-form-item label="申请人"><el-input v-model="allEditForm.applicant" disabled /></el-form-item>
        <el-form-item label="类型"><el-select v-model="allEditForm.outingType" style="width:100%"><el-option label="个人事务请假" value="个人事务请假" /><el-option label="调休(因加班)" value="调休(因加班)" /><el-option label="因公外出" value="因公外出" /></el-select></el-form-item>
        <el-form-item label="目的地"><el-input v-model="allEditForm.destination" /></el-form-item>
        <el-form-item label="事由"><el-input v-model="allEditForm.reason" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="开始时间"><el-date-picker v-model="allEditForm.startTime" type="datetime" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm" style="width:100%" /></el-form-item>
        <el-form-item label="结束时间"><el-date-picker v-model="allEditForm.endTime" type="datetime" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="allEditVisible = false">取消</el-button><el-button type="primary" :loading="allEditLoading" @click="handleSaveAll">保存</el-button></template>
    </el-dialog>

    <!-- 详情 -->
    <el-dialog v-model="detailVisible" title="外出详情" width="520px">
      <el-descriptions :column="1" border size="small">
        <el-descriptions-item label="申请人">{{ detailRow.applicant }}</el-descriptions-item>
        <el-descriptions-item label="类型"><el-tag :type="outingTypeTag(detailRow.outingType)" size="small">{{ detailRow.outingType || '-' }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="目的地">{{ detailRow.destination }}</el-descriptions-item>
        <el-descriptions-item label="事由">{{ detailRow.reason || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ detailRow.startTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ detailRow.endTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态"><el-tag :type="statusType(detailRow.status)" size="small">{{ detailRow.status }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="审批备注">{{ detailRow.approveRemark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ detailRow.createTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer><el-button @click="detailVisible = false">关闭</el-button></template>
    </el-dialog>

    <!-- 回撤 -->
    <el-dialog v-model="recallVisible" title="回撤编辑" width="500px">
      <el-form :model="recallForm" label-width="80px">
        <el-form-item label="类型"><el-select v-model="recallForm.outingType" style="width:100%"><el-option label="个人事务请假" value="个人事务请假" /><el-option label="调休(因加班)" value="调休(因加班)" /><el-option label="因公外出" value="因公外出" /></el-select></el-form-item>
        <el-form-item label="目的地"><el-input v-model="recallForm.destination" /></el-form-item>
        <el-form-item label="事由"><el-input v-model="recallForm.reason" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="开始时间"><el-date-picker v-model="recallForm.startTime" type="datetime" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm" style="width:100%" /></el-form-item>
        <el-form-item label="结束时间"><el-date-picker v-model="recallForm.endTime" type="datetime" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="recallVisible = false">取消</el-button><el-button type="primary" :loading="recallLoading" @click="handleRecallSubmit">重新提交</el-button></template>
    </el-dialog>

    <!-- 审批 -->
    <el-dialog v-model="approveVisible" title="批复意见" width="400px"><el-input v-model="approveRemark" type="textarea" :rows="3" placeholder="请输入批复意见（可选）" /><template #footer><el-button @click="approveVisible = false">取消</el-button><el-button type="success" @click="confirmApprove">确认批准</el-button></template></el-dialog>
    <el-dialog v-model="rejectVisible" title="驳回原因" width="400px"><el-input v-model="rejectRemark" type="textarea" :rows="3" placeholder="请输入驳回原因（可选）" /><template #footer><el-button @click="rejectVisible = false">取消</el-button><el-button type="danger" @click="confirmReject">确认驳回</el-button></template></el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.user?.roleId === 1 || userStore.user?.id === 1 || userStore.user?.roleName === '管理员')
const activeTab = ref('mine')

const loading = ref(false)
const allLoading = ref(false)
const pendingLoading = ref(false)
const saving = ref(false)
const recallLoading = ref(false)
const allEditLoading = ref(false)

const dialogVisible = ref(false)
const recallVisible = ref(false)
const detailVisible = ref(false)
const approveVisible = ref(false)
const rejectVisible = ref(false)
const allEditVisible = ref(false)

const myList = ref([])
const allList = ref([])
const pendingList = ref([])

const form = reactive({ outingType: '', destination: '', reason: '', startTime: '', endTime: '' })
const recallForm = reactive({ id: null, outingType: '', destination: '', reason: '', startTime: '', endTime: '' })
const detailRow = reactive({ applicant: '', outingType: '', destination: '', reason: '', startTime: '', endTime: '', status: '', approveRemark: '', createTime: '' })
const allEditForm = reactive({ id: null, applicant: '', outingType: '', destination: '', reason: '', startTime: '', endTime: '' })

const approveId = ref(null)
const approveRemark = ref('')
const rejectId = ref(null)
const rejectRemark = ref('')

const statusType = (s) => { if (s === '已批准') return 'success'; if (s === '待审批') return 'warning'; return 'danger' }
const outingTypeTag = (t) => { if (t === '个人事务请假') return 'info'; if (t === '调休(因加班)') return 'warning'; if (t === '因公外出') return 'primary'; return 'info' }

const loadMyList = async () => { loading.value = true; try { const res = await request({ url: '/outing/list', method: 'get', params: { userId: userStore.user?.id } }); if (res.code === 200) myList.value = res.data || [] } catch (e) { console.error(e) } finally { loading.value = false } }
const loadAllList = async () => { if (!isAdmin.value) return; allLoading.value = true; try { const res = await request({ url: '/outing/list', method: 'get' }); if (res.code === 200) allList.value = res.data || [] } catch (e) { console.error(e) } finally { allLoading.value = false } }
const loadPending = async () => { if (!isAdmin.value) return; pendingLoading.value = true; try { const res = await request({ url: '/outing/pending', method: 'get' }); if (res.code === 200) pendingList.value = res.data || [] } catch (e) { console.error(e) } finally { pendingLoading.value = false } }
const refreshAll = () => { loadMyList(); if (isAdmin.value) { loadAllList(); loadPending() } }

const openDialog = () => { Object.assign(form, { outingType: '', destination: '', reason: '', startTime: '', endTime: '' }); dialogVisible.value = true }
const handleSave = async () => {
  if (!form.outingType) { ElMessage.warning('请选择类型'); return }
  if (!form.destination) { ElMessage.warning('请填写目的地'); return }
  saving.value = true
  try { const res = await request({ url: '/outing/save', method: 'post', data: { ...form, userId: userStore.user?.id, applicant: userStore.user?.realName || userStore.user?.username } }); if (res.code === 200) { ElMessage.success(res.message); dialogVisible.value = false; refreshAll() } else ElMessage.error(res.message) } catch (e) { ElMessage.error('提交失败') } finally { saving.value = false }
}

const handleDelete = async (id) => { try { const res = await request({ url: `/outing/delete/${id}`, method: 'delete' }); if (res.code === 200) { ElMessage.success('删除成功'); refreshAll() } else ElMessage.error(res.message) } catch (e) { ElMessage.error('删除失败') } }

const openRecallDialog = (row) => { Object.assign(recallForm, { id: row.id, outingType: row.outingType, destination: row.destination, reason: row.reason, startTime: row.startTime, endTime: row.endTime }); recallVisible.value = true }
const handleRecallSubmit = async () => {
  if (!recallForm.destination) { ElMessage.warning('请填写目的地'); return }
  recallLoading.value = true
  try { await request({ url: `/outing/delete/${recallForm.id}`, method: 'delete' }); const res = await request({ url: '/outing/save', method: 'post', data: { outingType: recallForm.outingType, destination: recallForm.destination, reason: recallForm.reason, startTime: recallForm.startTime, endTime: recallForm.endTime, userId: userStore.user?.id, applicant: userStore.user?.realName || userStore.user?.username } }); if (res.code === 200) { ElMessage.success('回撤并重新提交成功'); recallVisible.value = false; refreshAll() } else ElMessage.error(res.message) } catch (e) { ElMessage.error('操作失败') } finally { recallLoading.value = false }
}

const openDetailDialog = (row) => { Object.assign(detailRow, row); detailVisible.value = true }

const openApproveDialog = (id) => { approveId.value = id; approveRemark.value = ''; approveVisible.value = true }
const openRejectDialog = (id) => { rejectId.value = id; rejectRemark.value = ''; rejectVisible.value = true }
const handleApprove = async (id, action, remark) => { try { const res = await request({ url: `/outing/approve/${id}`, method: 'post', data: { action, remark: remark || '', approverId: userStore.user?.id } }); if (res.code === 200) { ElMessage.success('审批完成'); refreshAll() } else ElMessage.error(res.message) } catch (e) { ElMessage.error('审批失败') } }
const confirmApprove = async () => { await handleApprove(approveId.value, 'approve', approveRemark.value); approveVisible.value = false }
const confirmReject = async () => { await handleApprove(rejectId.value, 'reject', rejectRemark.value); rejectVisible.value = false }

// 全部外出管理
const openAllEditDialog = (row) => { Object.assign(allEditForm, { id: row.id, applicant: row.applicant, outingType: row.outingType, destination: row.destination, reason: row.reason, startTime: row.startTime, endTime: row.endTime }); allEditVisible.value = true }
const handleSaveAll = async () => {
  allEditLoading.value = true
  try { const res = await request({ url: '/outing/update', method: 'post', data: { id: allEditForm.id, outingType: allEditForm.outingType, destination: allEditForm.destination, reason: allEditForm.reason, startTime: allEditForm.startTime, endTime: allEditForm.endTime } }); if (res.code === 200) { ElMessage.success('保存成功'); allEditVisible.value = false; refreshAll() } else ElMessage.error(res.message) } catch (e) { ElMessage.error('保存失败') } finally { allEditLoading.value = false }
}
const handleDeleteAll = async (id) => { try { const res = await request({ url: `/outing/delete/${id}`, method: 'delete' }); if (res.code === 200) { ElMessage.success('删除成功'); refreshAll() } else ElMessage.error(res.message) } catch (e) { ElMessage.error('删除失败') } }

onMounted(() => { refreshAll(); loadUsers() })

// === 考勤预览 ===
const attUserId = ref(null)
const attMonth = ref(new Date().toISOString().slice(0, 7))
const attLoading = ref(false)
const attRecords = ref([])
const userList = ref([])

const loadUsers = async () => {
  try {
    const res = await request({ url: '/user/list', method: 'get' })
    if (res.code === 200) {
      userList.value = res.data || []
      if (!attUserId.value && userList.value.length) attUserId.value = userList.value[0].id
    }
  } catch (e) { console.error(e) }
}

const loadAttendance = async () => {
  if (!attUserId.value || !attMonth.value) return
  attLoading.value = true
  try {
    const res = await request({ url: '/outing/list', method: 'get', params: { userId: attUserId.value } })
    if (res.code === 200) {
      attRecords.value = (res.data || []).filter(i => i.status === '已批准')
    }
  } catch (e) { console.error(e) } finally { attLoading.value = false }
}

// 按周分组日历（周日排第一列），calWeeks[weekIndex][dayIndex(0=Sun..6=Sat)]
const calWeeks = computed(() => {
  if (!attMonth.value) return []
  const [y, m] = attMonth.value.split('-').map(Number)
  const first = new Date(y, m - 1, 1)
  // 找到本周日（日历第一列）
  let start = new Date(first)
  const dow = start.getDay() // 0=Sun
  start.setDate(start.getDate() - dow)

  const weeks = []
  const cur = new Date(start)
  while (true) {
    const week = []
    for (let i = 0; i < 7; i++) {
      const yy = cur.getFullYear(), mm = cur.getMonth(), dd = cur.getDate()
      if (yy === y && mm === m - 1) {
        week.push(`${yy}-${String(mm + 1).padStart(2, '0')}-${String(dd).padStart(2, '0')}`)
      } else {
        week.push(null)
      }
      cur.setDate(cur.getDate() + 1)
    }
    weeks.push(week)
    if (cur.getFullYear() > y || (cur.getFullYear() === y && cur.getMonth() > m - 1)) break
  }
  return weeks
})

// di=0(Sun) 或 di=6(Sat) 为周末
const isWeekend = (di) => di === 0 || di === 6

const getRecord = (dateStr, period) => {
  for (const r of attRecords.value) {
    const s = (r.startTime || '').slice(0, 10)
    const e = (r.endTime || '').slice(0, 10)
    if (dateStr >= s && dateStr <= e) {
      // 整天或跨天
      if (s < dateStr && e > dateStr) return r
      // 同一天
      if (s === dateStr && e === dateStr) {
        const sh = parseInt((r.startTime || '09:00').slice(11, 13))
        const eh = parseInt((r.endTime || '18:00').slice(11, 13))
        if (period === 'am' && sh < 12) return r
        if (period === 'pm' && eh >= 12) return r
      }
      // 开始当天（跨天）
      if (s === dateStr && e > dateStr) {
        const sh = parseInt((r.startTime || '09:00').slice(11, 13))
        if (period === 'am' && sh < 12) return r
        if (period === 'pm') return r
      }
      // 结束当天（跨天）
      if (e === dateStr && s < dateStr) {
        const eh = parseInt((r.endTime || '18:00').slice(11, 13))
        if (period === 'pm' && eh >= 12) return r
        if (period === 'am') return r
      }
    }
  }
  return null
}

const attHalfClass = (dateStr, period) => {
  const r = getRecord(dateStr, period)
  if (!r) return 'half-normal'
  if (r.outingType === '个人事务请假') return 'half-leave'
  if (r.outingType === '调休(因加班)') return 'half-comp'
  return 'half-out'
}

const attHalfTitle = (dateStr, period) => {
  const r = getRecord(dateStr, period)
  if (!r) return ''
  return `${r.outingType} - ${r.reason || r.destination || ''}`
}

</script>

<style scoped>
.outing-container { padding: 20px; }
.att-calendar { max-width: 900px; }
.att-table { width: 100%; border-collapse: separate; border-spacing: 4px; table-layout: fixed; }
.att-table th.week-hd {
  background: #409eff; color: #fff; font-size: 13px; font-weight: 600;
  padding: 8px 0; border-radius: 6px; text-align: center;
}
.att-table th.week-hd:first-child,
.att-table th.week-hd:last-child { background: #c0c4cc; }
.att-cell {
  background: #fff; border-radius: 8px; padding: 8px 6px;
  vertical-align: top; min-height: 70px; text-align: center;
  border: 1px solid #e8e8e8;
}
.att-empty { background: transparent; border: none; }
.att-weekend { background: #f0f0f0; border-color: #e0e0e0; }
.cell-date { font-size: 14px; font-weight: 700; color: #303133; margin-bottom: 6px; }
.att-weekend .cell-date { color: #c0c4cc; }
.cell-halves { display: flex; flex-direction: column; gap: 4px; }
.cell-half {
  font-size: 11px; color: #fff; border-radius: 4px; padding: 3px 0;
  text-align: center; line-height: 1.4;
}
.half-normal { background: #67c23a; }
.half-leave { background: #f56c6c; }
.half-comp { background: #e6a23c; }
.half-out { background: #409eff; }
</style>
