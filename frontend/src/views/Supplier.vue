<template>
  <div class="page-container">
    <div class="action-bar">
      <el-input v-model="search.keyword" placeholder="搜索供应商名称" clearable style="width: 100%; max-width: 200px;" @clear="loadList" @keyup.enter="loadList" />
      <el-button type="primary" @click="loadList">搜索</el-button>
      <el-button type="success" @click="openDialog(null)">新增供应商</el-button>
    </div>
    <div class="table-wrapper">
    <el-table :data="list" stripe border v-loading="loading" style="width: 100%;">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="supplierName" label="供应商名称" min-width="120" show-overflow-tooltip />
      <el-table-column prop="legalPerson" label="法人" width="90" />
      <el-table-column prop="contactPerson" label="联系人" width="100" />
      <el-table-column prop="contactPhone" label="联系电话" width="120" />
      <el-table-column prop="companyAddress" label="公司地址" min-width="150" show-overflow-tooltip />
      <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确定删除该供应商？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑供应商' : '新增供应商'" width="600px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="供应商名称" prop="supplierName">
          <el-input v-model="form.supplierName" />
        </el-form-item>
        <el-form-item label="法人">
          <el-input v-model="form.legalPerson" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contactPerson" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getSupplierList, saveSupplier, deleteSupplier } from '@/api/supplier'
import request from '@/utils/request'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const search = reactive({ keyword: '' })
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  id: null, supplierName: '', legalPerson: '', contactPerson: '', contactPhone: '',
  bankName: '', bankAccount: '', licenseNo: '', companyAddress: '', remark: '', licenseUrl: ''
})
const rules = { supplierName: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }] }

const loadList = async () => {
  loading.value = true
  try {
    const res = await getSupplierList({ keyword: search.keyword })
    if (res.code === 200) list.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const openDialog = (row) => {
  if (row) Object.assign(form, row)
  else Object.assign(form, { id: null, supplierName: '', legalPerson: '', contactPerson: '', contactPhone: '', bankName: '', bankAccount: '', licenseNo: '', companyAddress: '', remark: '', licenseUrl: '' })
  dialogVisible.value = true
}

const handleUpload = async (file) => {
  try {
    const formData = new FormData()
    formData.append('file', file.raw)
    const res = await request({ url: '/upload', method: 'post', data: formData, headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.code === 200 && res.data) { form.licenseUrl = res.data.url; ElMessage.success('上传成功') }
  } catch (e) { ElMessage.error('上传失败') }
}

const handleSubmit = async () => {
  if (formRef.value) {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
  }
  saving.value = true
  try {
    const res = await saveSupplier({ ...form })
    if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadList() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

const handleDelete = async (id) => {
  try {
    const res = await deleteSupplier(id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadList() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('删除失败') }
}

onMounted(() => loadList())
</script>

<style scoped>
.page-container { padding: 12px; }
.action-bar { display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; align-items: center; }
</style>
