<template>
  <div class="page-container">
    <div class="action-bar">
      <el-input v-model="search.keyword" placeholder="搜索项目名称/编号" clearable style="width: 100%; max-width: 200px;" @clear="loadList" @keyup.enter="loadList" />
      <el-button type="primary" @click="loadList">搜索</el-button>
      <el-button type="success" @click="openDialog(null)">新增报价</el-button>
    </div>
    <div class="table-wrapper">
    <el-table :data="list" stripe border v-loading="loading" style="width: 100%;">
      <el-table-column prop="projectNo" label="编号" min-width="100" show-overflow-tooltip />
      <el-table-column prop="projectName" label="项目名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="customerName" label="客户" min-width="120" show-overflow-tooltip />
      <el-table-column prop="quoteUnit" label="报价单位" min-width="140" show-overflow-tooltip />
      <el-table-column prop="quoteAmount" label="金额" min-width="120" align="right">
        <template #default="{ row }">{{ row.quoteAmount ? '¥' + Number(row.quoteAmount).toFixed(2) : '-' }}</template>
      </el-table-column>
      <el-table-column prop="quoteDate" label="报价日期" min-width="110" show-overflow-tooltip />
      <el-table-column prop="remark" label="备注" min-width="100" show-overflow-tooltip />
      <el-table-column label="操作" width="130" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openItemsDialog(row)">查看明细</el-button>
          <el-button type="warning" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确定删除该报价？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑报价弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑报价' : '新增报价'" width="550px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="编号">
          <el-input v-model="form.projectNo" />
        </el-form-item>
        <el-form-item label="项目名称" prop="projectName">
          <el-input v-model="form.projectName" />
        </el-form-item>
        <el-form-item label="客户">
          <el-input v-model="form.customerName" />
        </el-form-item>
        <el-form-item label="报价单位">
          <el-input v-model="form.quoteUnit" />
        </el-form-item>
        <el-form-item label="金额">
          <el-input-number v-model="form.quoteAmount" :precision="2" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="报价日期">
          <el-date-picker v-model="form.quoteDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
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

    <!-- 报价明细弹窗 -->
    <el-dialog v-model="itemsDialogVisible" :title="'报价明细 - ' + currentProject.projectName" width="900px" destroy-on-close>
      <div style="margin-bottom: 12px">
        <el-button type="success" size="small" @click="openItemForm(null)">新增明细项</el-button>
      </div>
      <el-table :data="itemList" stripe border size="small">
        <el-table-column prop="itemNo" label="序号" width="60" align="center" />
        <el-table-column prop="itemType" label="类型" width="80" />
        <el-table-column prop="model" label="型号" width="100" show-overflow-tooltip />
        <el-table-column prop="specification" label="规格" width="100" show-overflow-tooltip />
        <el-table-column prop="parameters" label="参数" width="120" show-overflow-tooltip />
        <el-table-column prop="unit" label="单位" width="60" align="center" />
        <el-table-column prop="quantity" label="数量" width="70" align="center" />
        <el-table-column prop="unitPrice" label="单价" width="100" align="right">
          <template #default="{ row }">{{ row.unitPrice ? '¥' + Number(row.unitPrice).toFixed(2) : '-' }}</template>
        </el-table-column>
        <el-table-column prop="subtotal" label="小计" width="100" align="right">
          <template #default="{ row }">{{ row.subtotal ? '¥' + Number(row.subtotal).toFixed(2) : '-' }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="80" show-overflow-tooltip />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openItemForm(row)">编辑</el-button>
            <el-popconfirm title="确定删除该明细项？" @confirm="handleDeleteItem(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="itemsDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑明细项弹窗 -->
    <el-dialog v-model="itemFormVisible" :title="itemForm.id ? '编辑明细项' : '新增明细项'" width="550px" destroy-on-close append-to-body>
      <el-form :model="itemForm" label-width="80px">
        <el-form-item label="序号"><el-input-number v-model="itemForm.itemNo" :min="1" style="width: 100%;" /></el-form-item>
        <el-form-item label="类型"><el-input v-model="itemForm.itemType" /></el-form-item>
        <el-form-item label="型号"><el-input v-model="itemForm.model" /></el-form-item>
        <el-form-item label="规格"><el-input v-model="itemForm.specification" /></el-form-item>
        <el-form-item label="参数"><el-input v-model="itemForm.parameters" /></el-form-item>
        <el-form-item label="单位"><el-input v-model="itemForm.unit" /></el-form-item>
        <el-form-item label="数量"><el-input-number v-model="itemForm.quantity" :min="0" style="width: 100%;" /></el-form-item>
        <el-form-item label="单价"><el-input-number v-model="itemForm.unitPrice" :precision="2" :min="0" style="width: 100%;" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="itemForm.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="itemFormVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSaveItem">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getQuoteProjectList, saveQuoteProject, deleteQuoteProject, getQuoteItems, saveQuoteItem, deleteQuoteItem } from '@/api/quote'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const search = reactive({ keyword: '' })
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  id: null, projectNo: '', projectName: '', customerName: '',
  quoteUnit: '', quoteAmount: null, quoteDate: '', remark: ''
})
const rules = { projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }] }

const itemsDialogVisible = ref(false)
const itemFormVisible = ref(false)
const currentProject = reactive({ id: null, projectName: '' })
const itemList = ref([])
const itemForm = reactive({
  id: null, projectId: null, itemNo: 1, itemType: '', model: '', specification: '',
  parameters: '', unit: '', quantity: 0, unitPrice: 0, remark: ''
})

const loadList = async () => {
  loading.value = true
  try {
    const res = await getQuoteProjectList({ keyword: search.keyword })
    if (res.code === 200) list.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const openDialog = (row) => {
  if (row) Object.assign(form, row)
  else Object.assign(form, { id: null, projectNo: '', projectName: '', customerName: '', quoteUnit: '', quoteAmount: null, quoteDate: '', remark: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (formRef.value) {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
  }
  saving.value = true
  try {
    const res = await saveQuoteProject({ ...form })
    if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadList() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

const handleDelete = async (id) => {
  try {
    const res = await deleteQuoteProject(id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadList() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('删除失败') }
}

const openItemsDialog = async (row) => {
  currentProject.id = row.id
  currentProject.projectName = row.projectName
  try {
    const res = await getQuoteItems(row.id)
    if (res.code === 200) itemList.value = res.data || []
  } catch (e) { console.error(e) }
  itemsDialogVisible.value = true
}

const openItemForm = (row) => {
  if (row) Object.assign(itemForm, row)
  else Object.assign(itemForm, { id: null, projectId: currentProject.id, itemNo: itemList.value.length + 1, itemType: '', model: '', specification: '', parameters: '', unit: '', quantity: 0, unitPrice: 0, remark: '' })
  itemFormVisible.value = true
}

const handleSaveItem = async () => {
  saving.value = true
  try {
    const data = { ...itemForm, projectId: currentProject.id }
    data.subtotal = data.quantity * data.unitPrice
    const res = await saveQuoteItem(data)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      itemFormVisible.value = false
      const res2 = await getQuoteItems(currentProject.id)
      if (res2.code === 200) itemList.value = res2.data || []
    } else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

const handleDeleteItem = async (id) => {
  try {
    const res = await deleteQuoteItem(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      const res2 = await getQuoteItems(currentProject.id)
      if (res2.code === 200) itemList.value = res2.data || []
    } else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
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
