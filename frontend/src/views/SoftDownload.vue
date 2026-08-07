<template>
  <div class="soft-container">
    <div class="soft-header">
      <h3>软件下载</h3>
      <span style="color:#999;font-size:13px;">共 {{ fileList.length }} 个文件</span>
    </div>
    <div class="soft-grid">
      <div v-for="file in fileList" :key="file.name" class="soft-card" @click="downloadFile(file.name)">
        <div class="soft-icon">
          <el-icon :size="32" :color="getFileColor(file.name)"><Document /></el-icon>
        </div>
        <div class="soft-info">
          <div class="soft-name" :title="file.name">{{ file.name }}</div>
          <div class="soft-size">{{ file.sizeText }}</div>
        </div>
        <el-button type="primary" size="small" @click.stop="downloadFile(file.name)">
          <el-icon><Download /></el-icon>下载
        </el-button>
      </div>
    </div>
    <el-empty v-if="!loading && fileList.length === 0" description="暂无文件" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Document, Download } from '@element-plus/icons-vue'
import request from '@/utils/request'

const fileList = ref([])
const loading = ref(false)

const loadList = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/soft/list', method: 'get' })
    if (res.code === 200) fileList.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const downloadFile = (name) => {
  const link = document.createElement('a')
  link.href = `/api/soft/download/${encodeURIComponent(name)}`
  link.download = name
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

const getFileColor = (name) => {
  const lower = name.toLowerCase()
  if (lower.endsWith('.exe') || lower.endsWith('.msi')) return '#409eff'
  if (lower.endsWith('.zip') || lower.endsWith('.7z') || lower.endsWith('.rar')) return '#e6a23c'
  if (lower.endsWith('.apk')) return '#67c23a'
  if (lower.endsWith('.pdf')) return '#f56c6c'
  return '#909399'
}

onMounted(() => { loadList() })
</script>

<style scoped>
.soft-container { padding: 16px; }
.soft-header { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.soft-header h3 { margin: 0; }
.soft-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 12px; }
.soft-card {
  display: flex; align-items: center; gap: 14px;
  background: #fff; border-radius: 8px; padding: 14px 18px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08); cursor: pointer; transition: all 0.2s;
}
.soft-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.12); transform: translateY(-1px); }
.soft-icon { flex-shrink: 0; }
.soft-info { flex: 1; min-width: 0; }
.soft-name { font-size: 14px; color: #333; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.soft-size { font-size: 12px; color: #999; margin-top: 2px; }

@media (max-width: 767px) {
  .soft-container { padding: 8px; }
  .soft-grid { grid-template-columns: 1fr; }
}
</style>
