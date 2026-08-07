<template>
  <div class="settings-container">
    <el-tabs v-model="activeTab" type="border-card">

      <!-- ========== 系统设置 ========== -->
      <el-tab-pane label="系统设置" name="system">
        <el-card shadow="hover">
          <template #header><span>系统设置</span></template>
          <el-form :model="sysForm" label-width="120px" v-loading="sysLoading">
            <el-form-item label="系统名称">
              <el-input v-model="sysForm.systemName" placeholder="系统名称" />
            </el-form-item>
            <el-form-item label="版本号">
              <el-input v-model="sysForm.version" placeholder="版本号" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSysSettings">保存</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <!-- ========== 用户管理 ========== -->
      <el-tab-pane label="用户管理" name="user">
        <div class="action-bar">
          <el-button type="primary" @click="openUserDialog(null)">新增用户</el-button>
        </div>
        <div class="table-wrapper">
          <el-table :data="userList" stripe border v-loading="userLoading" style="width: 100%;">
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="realName" label="姓名" width="120" />
            <el-table-column prop="roleName" label="角色" width="120" show-overflow-tooltip />
            <el-table-column prop="phone" label="电话" width="130" />
            <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="openUserDialog(row)">编辑</el-button>
                <el-button type="warning" link size="small" @click="openPermDialog(row)">权限</el-button>
                <el-popconfirm title="确定删除该用户？" @confirm="deleteUser(row.id)">
                  <template #reference>
                    <el-button type="danger" link size="small" :disabled="row.id === 1">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- ========== 角色管理 ========== -->
      <el-tab-pane label="角色管理" name="role">
        <div class="action-bar">
          <el-button type="primary" @click="openRoleDialog(null)">新增角色</el-button>
        </div>
        <div class="table-wrapper">
          <el-table :data="roleList" stripe border v-loading="roleLoading" style="width: 100%;">
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="roleName" label="角色名称" width="150" />
            <el-table-column prop="roleCode" label="角色编码" width="150" />
            <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="openRoleDialog(row)">编辑</el-button>
                <el-button type="warning" link size="small" @click="applyRole(row)">应用</el-button>
                <el-popconfirm title="确定删除该角色？" @confirm="deleteRole(row.id)">
                  <template #reference>
                    <el-button type="danger" link size="small">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- ========== 新增/编辑用户弹窗 ========== -->
    <el-dialog v-model="userDialogVisible" :title="userForm.id ? '编辑用户' : '新增用户'" width="500px" destroy-on-close>
      <el-form :model="userForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="userForm.username" :disabled="!!userForm.id" placeholder="用户名" />
        </el-form-item>
        <el-form-item v-if="!userForm.id" label="密码">
          <el-input v-model="userForm.password" placeholder="密码" type="password" show-password />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="userForm.realName" placeholder="姓名" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="userForm.phone" placeholder="电话" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userForm.email" placeholder="邮箱" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="userForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUser">保存</el-button>
      </template>
    </el-dialog>

    <!-- ========== 权限编辑弹窗 ========== -->
    <el-dialog v-model="permDialogVisible" title="用户权限" width="700px" destroy-on-close>
      <div style="margin-bottom: 12px; font-weight: bold;">{{ permUserName }} 的权限</div>
      <div class="table-wrapper">
        <el-table :data="permList" border style="width: 100%;" v-loading="permLoading">
          <el-table-column prop="module" label="模块" width="150">
            <template #default="{ row }">{{ moduleLabel(row.module) }}</template>
          </el-table-column>
          <el-table-column label="查看" width="80" align="center">
            <template #default="{ row }"><el-switch v-model="row.canView" /></template>
          </el-table-column>
          <el-table-column label="新增" width="80" align="center">
            <template #default="{ row }"><el-switch v-model="row.canAdd" /></template>
          </el-table-column>
          <el-table-column label="编辑" width="80" align="center">
            <template #default="{ row }"><el-switch v-model="row.canEdit" /></template>
          </el-table-column>
          <el-table-column label="删除" width="80" align="center">
            <template #default="{ row }"><el-switch v-model="row.canDelete" /></template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="permDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePermissions">保存</el-button>
      </template>
    </el-dialog>

    <!-- ========== 新增/编辑角色弹窗 ========== -->
    <el-dialog v-model="roleDialogVisible" :title="roleForm.id ? '编辑角色' : '新增角色'" width="700px" destroy-on-close>
      <el-form :model="roleForm" label-width="80px">
        <el-form-item label="角色名称">
          <el-input v-model="roleForm.roleName" placeholder="角色名称" />
        </el-form-item>
        <el-form-item label="角色编码">
          <el-input v-model="roleForm.roleCode" placeholder="角色编码" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="roleForm.description" placeholder="描述" />
        </el-form-item>
      </el-form>
      <div style="margin-top: 16px; font-weight: bold;">权限模板</div>
      <div class="table-wrapper" style="margin-top: 8px;">
        <el-table :data="rolePerms" border style="width: 100%;">
          <el-table-column prop="module" label="模块" width="150">
            <template #default="{ row }">{{ moduleLabel(row.module) }}</template>
          </el-table-column>
          <el-table-column label="查看" width="80" align="center">
            <template #default="{ row }"><el-switch v-model="row.canView" /></template>
          </el-table-column>
          <el-table-column label="新增" width="80" align="center">
            <template #default="{ row }"><el-switch v-model="row.canAdd" /></template>
          </el-table-column>
          <el-table-column label="编辑" width="80" align="center">
            <template #default="{ row }"><el-switch v-model="row.canEdit" /></template>
          </el-table-column>
          <el-table-column label="删除" width="80" align="center">
            <template #default="{ row }"><el-switch v-model="row.canDelete" /></template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRole">保存</el-button>
      </template>
    </el-dialog>

    <!-- ========== 应用角色弹窗 ========== -->
    <el-dialog v-model="applyDialogVisible" title="应用角色权限到用户" width="450px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="角色">
          <span>{{ applyRoleName }}</span>
        </el-form-item>
        <el-form-item label="选择用户">
          <el-select v-model="applyUserId" placeholder="请选择用户" style="width: 100%;">
            <el-option v-for="u in userList" :key="u.id" :label="u.realName || u.username" :value="u.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmApplyRole">应用</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const activeTab = ref('system')

// ========== 模块名称映射 ==========
const moduleLabels = {
  'home': '概况', 'project': '项目', 'contract': '合同', 'finance': '财务',
  'outing': '外出', 'expense': '报账', 'product-list': '产品', 'rules': '规章',
  'invoice': '发票', 'settings': '设置', 'workbench': '工作台', 'warranty': '报修',
  'customer': '客户', 'supplier': '供应商', 'quote': '报价', 'material-apply': '资料申请',
  'material-cost': '物料成本', 'meeting-minutes': '会议纪要', 'absence-record': '考勤记录',
  'product-catalog': '建设清单'
}
const moduleLabel = (m) => moduleLabels[m] || m

// ========== 系统设置 ==========
const sysLoading = ref(false)
const sysForm = reactive({ systemName: '', version: '' })

const loadSysSettings = async () => {
  sysLoading.value = true
  try {
    const res = await request.get('/settings')
    if (res.code === 200 && res.data) {
      sysForm.systemName = res.data.systemName || ''
      sysForm.version = res.data.version || ''
    }
  } catch (e) { console.error(e) }
  finally { sysLoading.value = false }
}

const saveSysSettings = async () => {
  try {
    const res = await request.post('/settings', { ...sysForm })
    if (res.code === 200) ElMessage.success('保存成功')
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
}

// ========== 用户管理 ==========
const userLoading = ref(false)
const userList = ref([])
const userDialogVisible = ref(false)
const userForm = reactive({ id: null, username: '', password: '', realName: '', phone: '', email: '', status: 1 })

const loadUsers = async () => {
  userLoading.value = true
  try {
    const res = await request.get('/user/list')
    if (res.code === 200) userList.value = res.data || []
  } catch (e) { console.error(e) }
  finally { userLoading.value = false }
}

const openUserDialog = (row) => {
  if (row) {
    Object.assign(userForm, { id: row.id, username: row.username, password: '', realName: row.realName || '', phone: row.phone || '', email: row.email || '', status: row.status ?? 1 })
  } else {
    Object.assign(userForm, { id: null, username: '', password: '', realName: '', phone: '', email: '', status: 1 })
  }
  userDialogVisible.value = true
}

const saveUser = async () => {
  if (!userForm.username) { ElMessage.warning('请输入用户名'); return }
  const data = { ...userForm }
  if (!data.id && !data.password) { ElMessage.warning('请输入密码'); return }
  if (!data.id && data.password) data.password = data.password
  if (data.id && !data.password) delete data.password
  try {
    const res = await request.post('/user/save', data)
    if (res.code === 200) { ElMessage.success('保存成功'); userDialogVisible.value = false; loadUsers() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
}

const deleteUser = async (id) => {
  try {
    const res = await request.delete(`/user/delete/${id}`)
    if (res.code === 200) { ElMessage.success('删除成功'); loadUsers() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('删除失败') }
}

// ========== 权限管理 ==========
const permLoading = ref(false)
const permDialogVisible = ref(false)
const permList = ref([])
const permUserId = ref(null)
const permUserName = ref('')

const openPermDialog = async (row) => {
  permUserId.value = row.id
  permUserName.value = row.realName || row.username
  permDialogVisible.value = true
  permLoading.value = true
  try {
    const res = await request.get(`/user/permission/${row.id}`)
    if (res.code === 200) permList.value = res.data || []
  } catch (e) { console.error(e) }
  finally { permLoading.value = false }
}

const savePermissions = async () => {
  try {
    const res = await request.post('/user/permission/save', permList.value)
    if (res.code === 200) { ElMessage.success('权限保存成功'); permDialogVisible.value = false }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
}

// ========== 角色管理 ==========
const roleLoading = ref(false)
const roleList = ref([])
const roleDialogVisible = ref(false)
const roleForm = reactive({ id: null, roleName: '', roleCode: '', description: '' })
const rolePerms = ref([])

const ALL_MODULES = [
  { module: 'home', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'project', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'contract', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'finance', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'outing', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'expense', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'product-list', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'rules', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'invoice', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'settings', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'workbench', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'warranty', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'customer', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'supplier', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'quote', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'material-apply', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'material-cost', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'meeting-minutes', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'absence-record', canView: false, canAdd: false, canEdit: false, canDelete: false },
  { module: 'product-catalog', canView: false, canAdd: false, canEdit: false, canDelete: false }
]

const loadRoles = async () => {
  roleLoading.value = true
  try {
    const res = await request.get('/role/list')
    if (res.code === 200) roleList.value = res.data || []
  } catch (e) { console.error(e) }
  finally { roleLoading.value = false }
}

const openRoleDialog = async (row) => {
  if (row) {
    roleForm.id = row.id
    roleForm.roleName = row.roleName
    roleForm.roleCode = row.roleCode
    roleForm.description = row.description || ''
    // 加载角色权限
    try {
      const res = await request.get(`/role/permissions/${row.id}`)
      if (res.code === 200 && res.data) {
        rolePerms.value = res.data
      } else {
        rolePerms.value = JSON.parse(JSON.stringify(ALL_MODULES))
      }
    } catch (e) {
      rolePerms.value = JSON.parse(JSON.stringify(ALL_MODULES))
    }
  } else {
    Object.assign(roleForm, { id: null, roleName: '', roleCode: '', description: '' })
    rolePerms.value = JSON.parse(JSON.stringify(ALL_MODULES))
  }
  roleDialogVisible.value = true
}

const saveRole = async () => {
  if (!roleForm.roleName) { ElMessage.warning('请输入角色名称'); return }
  try {
    const res = await request.post('/role/save', {
      id: roleForm.id,
      roleName: roleForm.roleName,
      roleCode: roleForm.roleCode,
      description: roleForm.description,
      permissions: rolePerms.value
    })
    if (res.code === 200) { ElMessage.success('保存成功'); roleDialogVisible.value = false; loadRoles() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
}

const deleteRole = async (id) => {
  try {
    const res = await request.delete(`/role/delete/${id}`)
    if (res.code === 200) { ElMessage.success('删除成功'); loadRoles() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('删除失败') }
}

// ========== 应用角色 ==========
const applyDialogVisible = ref(false)
const applyRoleId = ref(null)
const applyRoleName = ref('')
const applyUserId = ref(null)

const applyRole = (row) => {
  applyRoleId.value = row.id
  applyRoleName.value = row.roleName
  applyUserId.value = null
  applyDialogVisible.value = true
}

const confirmApplyRole = async () => {
  if (!applyUserId.value) { ElMessage.warning('请选择用户'); return }
  try {
    const res = await request.post('/role/apply', { roleId: applyRoleId.value, userId: applyUserId.value })
    if (res.code === 200) { ElMessage.success('角色权限已应用到用户'); applyDialogVisible.value = false }
    else ElMessage.error(res.message || '应用失败')
  } catch (e) { ElMessage.error('应用失败') }
}

// ========== 初始化 ==========
onMounted(() => {
  loadSysSettings()
  loadUsers()
  loadRoles()
})
</script>

<style scoped>
.settings-container {
  padding: 20px;
}

.action-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.table-wrapper {
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}
</style>
