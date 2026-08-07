<template>
  <div class="product-container">
    <div class="product-header">
      <el-button type="primary" @click="openDialog(null)">新增产品</el-button>
    </div>

    <div class="product-grid" v-loading="loading">
      <div v-if="!list.length && !loading" class="empty-tip">
        <el-empty description="暂无产品，点击上方按钮新增" />
      </div>
      <div class="product-card" v-for="item in list" :key="item.id">
        <div class="card-cover" @click="openDetail(item)">
          <img v-if="item.coverImage" :src="item.coverImage" />
          <div v-else class="cover-placeholder"><el-icon size="36" color="#c0c4cc"><Box /></el-icon></div>
          <el-tag class="card-status" :type="item.status === '上架' ? 'success' : 'info'" size="small" effect="dark">{{ item.status }}</el-tag>
        </div>
        <div class="card-body">
          <div class="card-title" @click="openDetail(item)">{{ item.productName }}</div>
          <div class="card-code" v-if="item.productCode">{{ item.productCode }}</div>
          <div class="card-category" v-if="item.category"><el-tag size="small" type="primary" effect="plain">{{ item.category }}</el-tag></div>
          <div class="card-desc">{{ item.description || '暂无说明' }}</div>
          <div class="card-docs" v-if="parseUrls(item.documents).length">
            <span v-for="(doc, i) in parseUrls(item.documents)" :key="i" class="doc-tag" @click="downloadFile(doc)">
              <el-icon size="12" style="margin-right:2px"><Download /></el-icon>{{ getDocLabel(doc, i) }}
            </span>
          </div>
          <div class="card-actions">
            <el-button type="primary" link size="small" @click="openDialog(item)">编辑</el-button>
            <el-popconfirm title="确定删除该产品？" @confirm="handleDelete(item.id)">
              <template #reference><el-button type="danger" link size="small">删除</el-button></template>
            </el-popconfirm>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑产品' : '新增产品'" width="640px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="产品名称"><el-input v-model="form.productName" /></el-form-item>
        <el-form-item label="产品编号"><el-input v-model="form.productCode" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category" style="width:100%" allow-create filterable>
            <el-option label="软件产品" value="软件产品" />
            <el-option label="硬件产品" value="硬件产品" />
            <el-option label="解决方案" value="解决方案" />
            <el-option label="技术服务" value="技术服务" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio label="上架">上架</el-radio>
            <el-radio label="下架">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="封面图">
          <div class="cover-upload-area">
            <img v-if="form.coverImage" :src="form.coverImage" class="cover-preview" />
            <el-button size="small" type="primary" plain @click="pickFile('cover')">{{ form.coverImage ? '更换封面' : '上传封面' }}</el-button>
          </div>
        </el-form-item>
        <el-form-item label="产品说明">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="文档材料">
          <div class="doc-upload-area">
            <div v-for="(doc, i) in form.docList" :key="i" class="doc-item">
              <span class="doc-item-name" @click="downloadFile(doc)">
                <span class="doc-mini-badge" :class="'ext-' + getDocExt(doc)">{{ getDocExt(doc).toUpperCase() }}</span>
                {{ getDocLabel(doc, i) }}
              </span>
              <el-icon size="14" class="doc-item-remove" @click="form.docList.splice(i, 1)"><Close /></el-icon>
            </div>
            <el-button v-if="form.docList.length < 10" size="small" type="primary" plain :loading="docUploading" @click="pickFile('doc')">
              <el-icon size="12" style="margin-right:4px"><Plus /></el-icon>上传文档({{ form.docList.length }}/10)
            </el-button>
            <div class="doc-tip">支持 Word、PPT、PDF，单个不超过20MB</div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 产品详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="detailRow.productName" width="680px">
      <div class="detail-content">
        <div class="detail-cover" v-if="detailRow.coverImage"><img :src="detailRow.coverImage" /></div>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="产品名称">{{ detailRow.productName }}</el-descriptions-item>
          <el-descriptions-item label="产品编号">{{ detailRow.productCode || '-' }}</el-descriptions-item>
          <el-descriptions-item label="分类">
            <el-tag v-if="detailRow.category" size="small" type="primary" effect="plain">{{ detailRow.category }}</el-tag>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="detailRow.status === '上架' ? 'success' : 'info'" size="small">{{ detailRow.status }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>
        <div class="detail-section">
          <div class="section-title">产品说明</div>
          <div class="section-body">{{ detailRow.description || '暂无说明' }}</div>
        </div>
        <div class="detail-section">
          <div class="section-title">文档材料</div>
          <div class="section-body doc-list" v-if="detailRow.docList && detailRow.docList.length">
            <div v-for="(doc, i) in detailRow.docList" :key="i" class="doc-download-card" @click="downloadFile(doc)">
              <span class="doc-ext-badge" :class="'ext-' + getDocExt(doc)">{{ getDocExt(doc).toUpperCase() }}</span>
              <span class="doc-dl-name">{{ getDocLabel(doc, i) }}</span>
              <el-icon size="14" color="#409eff"><Download /></el-icon>
            </div>
          </div>
          <div v-else class="section-body" style="color:#999">暂无文档</div>
        </div>
      </div>
      <template #footer><el-button @click="detailVisible = false">关闭</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Box, Document, Close, Plus, Download } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const saving = ref(false)
const docUploading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const list = ref([])

const form = reactive({ id: null, productName: '', productCode: '', category: '', coverImage: '', description: '', status: '上架', docList: [] })
const detailRow = reactive({ productName: '', productCode: '', category: '', coverImage: '', description: '', status: '', docList: [] })

const parseUrls = (str) => str ? str.split(',').filter(Boolean) : []
const joinUrls = (arr) => (arr || []).filter(Boolean).join(',')
const getDocExt = (url) => url ? url.split('.').pop().toLowerCase() : ''
const getDocLabel = (url, index) => {
  const ext = getDocExt(url)
  const m = { pdf: 'PDF文档', doc: 'Word文档', docx: 'Word文档', ppt: 'PPT文档', pptx: 'PPT文档' }
  return (m[ext] || '文档') + '-' + (index + 1)
}

const downloadFile = (url) => {
  if (!url) return
  fetch(url).then(r => r.blob()).then(blob => {
    const a = document.createElement('a')
    a.href = window.URL.createObjectURL(blob)
    a.download = url.split('/').pop() || 'download'
    document.body.appendChild(a); a.click(); document.body.removeChild(a)
    window.URL.revokeObjectURL(a.href)
  }).catch(() => window.open(url, '_blank'))
}

// 使用 XMLHttpRequest 上传，最可靠
const xhrUpload = (file) => {
  return new Promise((resolve, reject) => {
    const xhr = new XMLHttpRequest()
    const fd = new FormData()
    fd.append('file', file)
    xhr.open('POST', '/api/upload', true)
    xhr.timeout = 120000
    xhr.onload = () => {
      console.log('[Upload] status:', xhr.status, 'response:', xhr.responseText)
      if (xhr.status >= 200 && xhr.status < 300) {
        try {
          const res = JSON.parse(xhr.responseText)
          resolve(res)
        } catch (e) {
          reject(new Error('解析响应失败: ' + xhr.responseText.substring(0, 200)))
        }
      } else {
        reject(new Error('HTTP ' + xhr.status + ': ' + xhr.responseText.substring(0, 200)))
      }
    }
    xhr.onerror = () => {
      console.error('[Upload] network error')
      reject(new Error('网络错误'))
    }
    xhr.ontimeout = () => {
      console.error('[Upload] timeout')
      reject(new Error('上传超时'))
    }
    xhr.send(fd)
  })
}

// 动态创建 input 选择文件并上传
const pickFile = (type) => {
  const input = document.createElement('input')
  input.type = 'file'
  if (type === 'cover') {
    input.accept = 'image/jpeg,image/png,image/gif,image/bmp,.jpg,.jpeg,.png,.gif,.bmp'
  } else {
    input.accept = 'application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document,application/vnd.ms-powerpoint,application/vnd.openxmlformats-officedocument.presentationml.presentation,.doc,.docx,.ppt,.pptx,.pdf'
  }
  input.onchange = async () => {
    const file = input.files[0]
    if (!file) return
    const ext = file.name.split('.').pop().toLowerCase()

    if (type === 'cover') {
      if (!['jpg','jpeg','png','gif','bmp'].includes(ext)) { ElMessage.warning('仅支持图片格式'); return }
      if (file.size > 10 * 1024 * 1024) { ElMessage.warning('图片不能超过10MB'); return }
      try {
        const res = await xhrUpload(file)
        if (res.code === 200 && res.data) { form.coverImage = res.data.url; ElMessage.success('封面上传成功') }
        else { ElMessage.error(res.message || '上传失败') }
      } catch (err) { ElMessage.error('上传失败: ' + err.message) }
    } else {
      if (!['doc','docx','ppt','pptx','pdf'].includes(ext)) { ElMessage.warning('仅支持Word、PPT、PDF'); return }
      if (file.size > 20 * 1024 * 1024) { ElMessage.warning('文件不能超过20MB'); return }
      docUploading.value = true
      try {
        console.log('[Doc Upload] file:', file.name, 'size:', file.size, 'type:', file.type)
        const res = await xhrUpload(file)
        console.log('[Doc Upload] response:', res)
        if (res.code === 200 && res.data) { form.docList.push(res.data.url); ElMessage.success('文档上传成功') }
        else { ElMessage.error('上传失败: ' + (res.message || JSON.stringify(res))) }
      } catch (err) { console.error('[Doc Upload] error:', err); ElMessage.error('上传失败: ' + err.message) }
      finally { docUploading.value = false }
    }
  }
  input.click()
}

const loadList = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/product-item/list', method: 'get' })
    if (res.code === 200) list.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const openDialog = (row) => {
  if (row) {
    Object.assign(form, { id: row.id, productName: row.productName, productCode: row.productCode, category: row.category, coverImage: row.coverImage || '', description: row.description || '', status: row.status || '上架', docList: parseUrls(row.documents) })
  } else {
    Object.assign(form, { id: null, productName: '', productCode: '', category: '', coverImage: '', description: '', status: '上架', docList: [] })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!form.productName) { ElMessage.warning('请输入产品名称'); return }
  saving.value = true
  try {
    const data = { id: form.id, productName: form.productName, productCode: form.productCode, category: form.category, coverImage: form.coverImage, description: form.description, status: form.status, documents: joinUrls(form.docList) }
    const res = await request({ url: '/product-item/save', method: 'post', data })
    if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadList() }
    else ElMessage.error(res.message)
  } catch (e) { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

const handleDelete = async (id) => {
  try {
    const res = await request({ url: `/product-item/delete/${id}`, method: 'delete' })
    if (res.code === 200) { ElMessage.success('删除成功'); loadList() }
    else ElMessage.error(res.message)
  } catch (e) { ElMessage.error('删除失败') }
}

const openDetail = (row) => {
  Object.assign(detailRow, { productName: row.productName, productCode: row.productCode, category: row.category, coverImage: row.coverImage || '', description: row.description || '', status: row.status, docList: parseUrls(row.documents) })
  detailVisible.value = true
}

onMounted(() => loadList())
</script>

<style scoped>
.product-container { padding: 20px; }
.product-header { margin-bottom: 20px; }
.product-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 20px; }
.empty-tip { grid-column: 1 / -1; }
.product-card { border-radius: 10px; overflow: hidden; background: #fff; box-shadow: 0 2px 12px rgba(0,0,0,0.06); border: 1px solid #ebeef5; transition: all 0.2s; }
.product-card:hover { box-shadow: 0 6px 20px rgba(0,0,0,0.1); transform: translateY(-2px); }
.card-cover { height: 160px; background: #f5f7fa; display: flex; align-items: center; justify-content: center; cursor: pointer; position: relative; overflow: hidden; }
.card-cover img { width: 100%; height: 100%; object-fit: cover; }
.cover-placeholder { display: flex; align-items: center; justify-content: center; width: 100%; height: 100%; }
.card-status { position: absolute; top: 8px; right: 8px; }
.card-body { padding: 14px 16px; }
.card-title { font-size: 16px; font-weight: 600; color: #1f2937; cursor: pointer; margin-bottom: 4px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.card-title:hover { color: #409eff; }
.card-code { font-size: 12px; color: #9ca3af; margin-bottom: 6px; }
.card-category { margin-bottom: 8px; }
.card-desc { font-size: 13px; color: #6b7280; line-height: 1.6; margin-bottom: 10px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.card-docs { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 10px; }
.doc-tag { display: inline-flex; align-items: center; background: #f0f5ff; color: #409eff; border: 1px solid #d4e4ff; border-radius: 4px; padding: 2px 8px; font-size: 11px; cursor: pointer; transition: all 0.15s; }
.doc-tag:hover { background: #409eff; color: #fff; }
.card-actions { display: flex; gap: 8px; border-top: 1px solid #f0f0f0; padding-top: 10px; }
.cover-upload-area { display: flex; align-items: center; gap: 12px; }
.cover-preview { width: 80px; height: 60px; object-fit: cover; border-radius: 6px; border: 1px solid #ebeef5; }
.doc-upload-area { width: 100%; }
.doc-item { display: inline-flex; align-items: center; gap: 6px; background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 6px; padding: 5px 10px; font-size: 12px; color: #334155; margin: 0 6px 6px 0; }
.doc-item-name { cursor: pointer; display: inline-flex; align-items: center; gap: 4px; }
.doc-item-name:hover { color: #409eff; }
.doc-item-remove { cursor: pointer; color: #f56c6c; }
.doc-item-remove:hover { background: #fde2e2; border-radius: 50%; }
.doc-tip { font-size: 11px; color: #9ca3af; margin-top: 6px; }
.doc-mini-badge { display: inline-flex; align-items: center; justify-content: center; padding: 1px 5px; border-radius: 3px; font-size: 9px; font-weight: 700; color: #fff; }
.ext-pdf { background: #f56c6c; }
.ext-doc, .ext-docx { background: #409eff; }
.ext-ppt, .ext-pptx { background: #e6a23c; }
.detail-cover { margin-bottom: 16px; border-radius: 8px; overflow: hidden; max-height: 240px; }
.detail-cover img { width: 100%; object-fit: cover; }
.detail-section { margin-top: 16px; }
.section-title { font-size: 14px; font-weight: 600; color: #1f2937; margin-bottom: 8px; padding-left: 8px; border-left: 3px solid #409eff; }
.section-body { font-size: 13px; color: #4b5563; line-height: 1.8; white-space: pre-wrap; }
.doc-list { display: flex; flex-wrap: wrap; gap: 10px; white-space: normal; }
.doc-download-card { display: inline-flex; align-items: center; gap: 10px; background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 10px 16px; cursor: pointer; transition: all 0.15s; }
.doc-download-card:hover { background: #eef5ff; border-color: #409eff; }
.doc-ext-badge { display: inline-flex; align-items: center; justify-content: center; min-width: 38px; height: 28px; border-radius: 4px; font-size: 10px; font-weight: 700; color: #fff; padding: 0 4px; }
.doc-dl-name { font-size: 13px; color: #334155; font-weight: 500; }
</style>
