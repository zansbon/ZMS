<template>
  <div class="page-container">
    <div class="action-bar">
      <el-input v-model="search.keyword" placeholder="搜索客户名称" clearable style="width: 100%; max-width: 200px;" @clear="loadList" @keyup.enter="loadList" />
      <el-button type="primary" @click="loadList">搜索</el-button>
      <el-button type="success" @click="openDialog(null)">新增客户</el-button>
    </div>
    <div class="table-wrapper">
    <el-table :data="list" stripe border v-loading="loading" style="width: 100%;">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="customerName" label="客户名称" min-width="120" show-overflow-tooltip />
      <el-table-column prop="manager" label="负责人" width="100" />
      <el-table-column prop="managerPhone" label="联系电话" width="120" />
      <el-table-column prop="companyAddress" label="公司地址" min-width="150" show-overflow-tooltip />
      <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-button type="warning" link size="small" @click="openPersonDialog(row)">联系人</el-button>
          <el-popconfirm title="确定删除该客户？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- 新增/编辑客户弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑客户' : '新增客户'" width="600px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="客户名称" prop="customerName">
          <el-input v-model="form.customerName" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.manager" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.managerPhone" />
        </el-form-item>
        <el-form-item label="开户银行">
          <el-input v-model="form.bankName" />
        </el-form-item>
        <el-form-item label="银行账号">
          <el-input v-model="form.bankAccount" />
        </el-form-item>
        <el-form-item label="营业执照号">
          <el-input v-model="form.licenseNo" />
        </el-form-item>
        <el-form-item label="公司地址">
          <el-input v-model="form.companyAddress" />
        </el-form-item>
        <el-form-item label="营业执照">
          <el-upload action="#" :auto-upload="false" :on-change="(file) => handleUpload(file)" :show-file-list="false" accept="image/*,.pdf">
            <el-button size="small" type="primary">上传</el-button>
          </el-upload>
          <el-link v-if="form.licenseUrl" type="primary" size="small" style="margin-left: 8px" @click="window.open(form.licenseUrl, '_blank')">查看</el-link>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 联系人弹窗 -->
    <el-dialog v-model="personDialogVisible" :title="'联系人 - ' + currentCustomer.customerName" width="700px" destroy-on-close>
      <div style="margin-bottom: 12px">
        <el-button type="success" size="small" @click="openPersonForm(null)">新增联系人</el-button>
      </div>
      <div class="table-wrapper">
      <el-table :data="personList" stripe border size="small">
        <el-table-column prop="personName" label="姓名" width="90" />
        <el-table-column prop="phone" label="电话" width="120" />
        <el-table-column prop="position" label="职位" width="100" />
        <el-table-column prop="birthDate" label="生日" width="110" />
        <el-table-column prop="hometown" label="籍贯" width="90" />
        <el-table-column prop="familyInfo" label="家庭信息" min-width="120" show-overflow-tooltip />
        <el-table-column prop="hobbies" label="爱好" min-width="100" show-overflow-tooltip />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openPersonForm(row)">编辑</el-button>
            <el-popconfirm title="确定删除该联系人？" @confirm="handleDeletePerson(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      </div>
      <template #footer>
        <el-button @click="personDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑联系人弹窗 -->
    <el-dialog v-model="personFormVisible" :title="personForm.id ? '编辑联系人' : '新增联系人'" width="500px" destroy-on-close append-to-body>
      <el-form :model="personForm" label-width="80px">
        <el-form-item label="姓名"><el-input v-model="personForm.personName" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="personForm.phone" /></el-form-item>
        <el-form-item label="职位"><el-input v-model="personForm.position" /></el-form-item>
        <el-form-item label="生日"><el-date-picker v-model="personForm.birthDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" /></el-form-item>
        <el-form-item label="籍贯"><el-input v-model="personForm.hometown" /></el-form-item>
        <el-form-item label="家庭信息"><el-input v-model="personForm.familyInfo" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="爱好"><el-input v-model="personForm.hobbies" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="personFormVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSavePerson">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCustomerList, saveCustomer, deleteCustomer, getCustomerPersons, saveCustomerPerson, deleteCustomerPerson } from '@/api/customer'
import request from '@/utils/request'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const search = reactive({ keyword: '' })
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  id: null, customerName: '', manager: '', managerPhone: '', bankName: '',
  bankAccount: '', licenseNo: '', companyAddress: '', remark: '', licenseUrl: ''
})
const rules = { customerName: [{ required: true, message: '请输入客户名称', trigger: 'blur' }] }

const personDialogVisible = ref(false)
const personFormVisible = ref(false)
const currentCustomer = reactive({ id: null, customerName: '' })
const personList = ref([])
const personForm = reactive({
  id: null, customerId: null, personName: '', phone: '', position: '',
  birthDate: '', hometown: '', familyInfo: '', hobbies: ''
})

const loadList = async () => {
  loading.value = true
  try {
    const res = await getCustomerList({ keyword: search.keyword })
    if (res.code === 200) list.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const openDialog = (row) => {
  if (row) {
    Object.assign(form, row)
  } else {
    Object.assign(form, { id: null, customerName: '', manager: '', managerPhone: '', bankName: '', bankAccount: '', licenseNo: '', companyAddress: '', remark: '', licenseUrl: '' })
  }
  dialogVisible.value = true
}

const handleUpload = async (file) => {
  try {
    const formData = new FormData()
    formData.append('file', file.raw)
    const res = await request({ url: '/upload', method: 'post', data: formData, headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.code === 200 && res.data) {
      form.license_url = res.data.url
      ElMessage.success('上传成功')
    }
  } catch (e) { ElMessage.error('上传失败') }
}

const handleSubmit = async () => {
  if (formRef.value) {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
  }
  saving.value = true
  try {
    const res = await saveCustomer({ ...form })
    if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadList() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

const handleDelete = async (id) => {
  try {
    const res = await deleteCustomer(id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadList() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('删除失败') }
}

const openPersonDialog = async (row) => {
  currentCustomer.id = row.id
  currentCustomer.customerName = row.customerName
  try {
    const res = await getCustomerPersons(row.id)
    if (res.code === 200) personList.value = res.data || []
  } catch (e) { console.error(e) }
  personDialogVisible.value = true
}

const openPersonForm = (row) => {
  if (row) {
    Object.assign(personForm, row)
  } else {
    Object.assign(personForm, { id: null, customerId: currentCustomer.id, personName: '', phone: '', position: '', birthDate: '', hometown: '', familyInfo: '', hobbies: '' })
  }
  personFormVisible.value = true
}

const handleSavePerson = async () => {
  saving.value = true
  try {
    const res = await saveCustomerPerson({ ...personForm })
    if (res.code === 200) {
      ElMessage.success('保存成功')
      personFormVisible.value = false
      const res2 = await getCustomerPersons(currentCustomer.id)
      if (res2.code === 200) personList.value = res2.data || []
    } else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

const handleDeletePerson = async (id) => {
  try {
    const res = await deleteCustomerPerson(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      const res2 = await getCustomerPersons(currentCustomer.id)
      if (res2.code === 200) personList.value = res2.data || []
    } else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('删除失败') }
}

onMounted(() => loadList())
</script>

<style scoped>
.page-container { padding: 12px; }
.action-bar { display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; align-items: center; }
.table-wrapper {
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}
</style>
