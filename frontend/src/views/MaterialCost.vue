<template>
  <div class="page-container">
    <div class="action-bar">
      <el-input v-model="search.keyword" placeholder="搜索名称/型号" clearable style="width: 200px;" @clear="loadList" @keyup.enter="loadList" />
      <el-button type="primary" @click="loadList">搜索</el-button>
      <el-button type="success" @click="openDialog(null)">新增物料成本</el-button>
    </div>
    <div class="table-wrapper">
    <el-table :data="list" stripe border v-loading="loading" style="width: 100%;">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="name" label="名称" min-width="120" show-overflow-tooltip />
      <el-table-column prop="model" label="型号" width="150" show-overflow-tooltip />
      <el-table-column prop="specification" label="规格" width="100" show-overflow-tooltip />
      <el-table-column prop="manufacturer" label="厂家" width="120" show-overflow-tooltip />
      <el-table-column prop="contact" label="联系方式" width="120" />
      <el-table-column prop="cost" label="成本价" width="100" align="right">
        <template #default="{ row }">{{ row.cost ? '¥' + Number(row.cost).toFixed(2) : '-' }}</template>
      </el-table-column>
      <el-table-column prop="marketPrice" label="市场价" width="100" align="right">
        <template #default="{ row }">{{ row.marketPrice ? '¥' + Number(row.marketPrice).toFixed(2) : '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确定删除该记录？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑物料成本' : '新增物料成本'" width="550px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类"><el-input v-model="form.category" /></el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="型号"><el-input v-model="form.model" /></el-form-item>
        <el-form-item label="规格"><el-input v-model="form.specification" /></el-form-item>
        <el-form-item label="参数"><el-input v-model="form.parameters" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="厂家"><el-input v-model="form.manufacturer" /></el-form-item>
        <el-form-item label="联系方式"><el-input v-model="form.contact" /></el-form-item>
        <el-form-item label="成本价"><el-input-number v-model="form.cost" :precision="2" :min="0" style="width: 100%;" /></el-form-item>
        <el-form-item label="市场价"><el-input-number v-model="form.marketPrice" :precision="2" :min="0" style="width: 100%;" /></el-form-item>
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
import { getMaterialCostList, saveMaterialCost, deleteMaterialCost } from '@/api/material'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const search = reactive({ keyword: '' })
const dialogVisible = ref(false)
const form = reactive({
  id: null, category: '', name: '', model: '', specification: '',
  parameters: '', manufacturer: '', contact: '', cost: 0, marketPrice: 0
})

const loadList = async () => {
  loading.value = true
  try {
    const res = await getMaterialCostList({ keyword: search.keyword })
    if (res.code === 200) list.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const openDialog = (row) => {
  if (row) Object.assign(form, row)
  else Object.assign(form, { id: null, category: '', name: '', model: '', specification: '', parameters: '', manufacturer: '', contact: '', cost: 0, marketPrice: 0 })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  saving.value = true
  try {
    const res = await saveMaterialCost({ ...form })
    if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadList() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

const handleDelete = async (id) => {
  try {
    const res = await deleteMaterialCost(id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadList() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('保存失败') }
}

onMounted(() => loadList())
</script>

<style scoped>
.page-container { padding: 12px; }
.action-bar { display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; align-items: center; }
.table-wrapper { overflow-x: auto; -webkit-overflow-scrolling: touch; }
</style>
