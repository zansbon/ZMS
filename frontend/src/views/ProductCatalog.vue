<template>
  <div class="page-container">
    <div class="action-bar">
      <el-input v-model="search.keyword" placeholder="搜索名称" clearable style="width: 100%; max-width: 200px;" @clear="loadList" @keyup.enter="loadList" />
      <el-button type="primary" @click="loadList">搜索</el-button>
      <el-button type="success" @click="openDialog(null)">新增建设清单</el-button>
    </div>
    <el-table :data="list" stripe border v-loading="loading" style="width: 100%;">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="catalogName" label="清单名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="catalogCode" label="编号" width="200" show-overflow-tooltip />
      <el-table-column label="查看" width="80" align="center">
        <template #default="{ row }">
          <el-button v-if="row.quoteUrl || row.costUrl" type="primary" link size="small" @click="viewFiles(row)">查看</el-button>
          <span v-else style="color:#ccc;font-size:12px;">无</span>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 查看附件弹窗 -->
    <el-dialog v-model="viewVisible" :title="'附件 - ' + viewData.catalogName" width="700px" destroy-on-close>
      <div v-if="!viewData.quoteUrl && !viewData.costUrl" style="text-align:center;color:#999;padding:40px;">暂无附件</div>
      <div v-else>
        <div v-if="viewData.quoteUrl" style="margin-bottom:16px;">
          <div style="font-weight:500;margin-bottom:8px;">报价文件</div>
          <el-image :src="viewData.quoteUrl" :preview-src-list="[viewData.quoteUrl]" fit="contain" style="max-width:100%;max-height:500px;" />
        </div>
        <div v-if="viewData.costUrl">
          <div style="font-weight:500;margin-bottom:8px;">成本文件</div>
          <el-image :src="viewData.costUrl" :preview-src-list="[viewData.costUrl]" fit="contain" style="max-width:100%;max-height:500px;" />
        </div>
      </div>
      <template #footer>
        <el-button @click="viewVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑建设清单' : '新增建设清单'" width="500px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="清单名称" prop="catalogName">
          <el-input v-model="form.catalogName" />
        </el-form-item>
        <el-form-item label="编号" prop="catalogCode">
          <el-input v-model="form.catalogCode" />
        </el-form-item>
        <el-form-item label="报价文件">
          <el-upload action="#" :auto-upload="false" :on-change="(file) => handleUpload(file, 'quoteUrl')" :show-file-list="false">
            <el-button size="small" type="primary">上传</el-button>
          </el-upload>
          <el-link v-if="form.quoteUrl" type="primary" size="small" style="margin-left: 8px" @click="window.open(form.quoteUrl, '_blank')">查看</el-link>
        </el-form-item>
        <el-form-item label="成本文件">
          <el-upload action="#" :auto-upload="false" :on-change="(file) => handleUpload(file, 'costUrl')" :show-file-list="false">
            <el-button size="small" type="primary">上传</el-button>
          </el-upload>
          <el-link v-if="form.costUrl" type="primary" size="small" style="margin-left: 8px" @click="window.open(form.costUrl, '_blank')">查看</el-link>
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
import request from '@/utils/request'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const search = reactive({ keyword: '' })
const dialogVisible = ref(false)
const viewVisible = ref(false)
const viewData = reactive({ catalogName: '', quoteUrl: '', costUrl: '' })
const formRef = ref()
const form = reactive({
  id: null, catalogName: '', catalogCode: '', quoteUrl: '', costUrl: '', remark: ''
})
const rules = {
  catalogName: [{ required: true, message: '请输入名称', trigger: 'blur' }]
}

const loadList = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/product-catalog/list', method: 'get', params: { keyword: search.keyword } })
    if (res.code === 200) list.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const openDialog = (row) => {
  if (row) Object.assign(form, row)
  else Object.assign(form, { id: null, catalogName: '', catalogCode: '', quoteUrl: '', costUrl: '', remark: '' })
  dialogVisible.value = true
}

const viewFiles = (row) => {
  Object.assign(viewData, { catalogName: row.catalogName, quoteUrl: row.quoteUrl || '', costUrl: row.costUrl || '' })
  viewVisible.value = true
}

const handleUpload = async (file, field) => {
  try {
    const formData = new FormData()
    formData.append('file', file.raw)
    const res = await request({ url: '/upload', method: 'post', data: formData, headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.code === 200 && res.data) { form[field] = res.data.url; ElMessage.success('上传成功') }
  } catch (e) { ElMessage.error('上传失败') }
}

const handleSubmit = async () => {
  if (formRef.value) {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
  }
  saving.value = true
  try {
    const res = await request({ url: '/product-catalog/save', method: 'post', data: { ...form } })
    if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadList() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

const handleDelete = async (id) => {
  try {
    const res = await request({ url: `/product-catalog/delete/${id}`, method: 'delete' })
    if (res.code === 200) { ElMessage.success('删除成功'); loadList() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('删除失败') }
}

onMounted(() => loadList())
</script>

<style scoped>
.page-container { padding: 12px; }
.action-bar { display: flex; gap: 8px; margin-bottom: 12px; align-items: center; }
.table-wrapper { overflow-x: auto; -webkit-overflow-scrolling: touch; }
</style>
