<template>
  <div class="upload-area">
    <div v-for="(file, index) in files" :key="index" class="file-item">
      <div class="file-info">
        <el-icon class="file-icon"><Document /></el-icon>
        <span class="file-name">{{ file.name }}</span>
        <el-icon class="delete-icon" @click="removeFile(index)">
          <Close />
        </el-icon>
      </div>
    </div>
    <div v-if="files.length < max" class="upload-trigger" @click="triggerUpload">
      <el-icon class="upload-icon"><Upload /></el-icon>
      <span class="upload-text">点击上传</span>
    </div>
    <input
      ref="fileInput"
      type="file"
      :accept="accept"
      style="display: none"
      @change="handleFileChange"
    />
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { Document, Close, Upload } from '@element-plus/icons-vue'

const props = defineProps({
  files: { type: Array, default: () => [] },
  accept: { type: String, default: '*' },
  max: { type: Number, default: 3 }
})

const emit = defineEmits(['add', 'remove', 'update:files'])

const fileInput = ref(null)

const triggerUpload = async () => {
  await nextTick()
  if (fileInput.value) {
    fileInput.value.click()
  }
}

const handleFileChange = (e) => {
  const file = e.target.files[0]
  if (file) {
    const newFiles = [...props.files, { name: file.name, raw: file }]
    emit('add', { name: file.name, raw: file })
    emit('update:files', newFiles)
  }
  e.target.value = ''
}

const removeFile = (index) => {
  const newFiles = [...props.files]
  newFiles.splice(index, 1)
  emit('remove', index)
  emit('update:files', newFiles)
}
</script>

<style scoped>
.upload-area {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.file-item {
  background: #f5f7fa;
  border-radius: 4px;
  padding: 8px 12px;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.file-icon {
  color: #409eff;
  font-size: 16px;
}

.file-name {
  font-size: 13px;
  color: #606266;
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.delete-icon {
  color: #f56c6c;
  font-size: 14px;
  cursor: pointer;
}

.delete-icon:hover {
  color: #ff4d4f;
}

.upload-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-trigger:hover {
  border-color: #409eff;
  background: #f0f7ff;
}

.upload-icon {
  font-size: 16px;
  color: #606266;
}

.upload-text {
  font-size: 13px;
  color: #606266;
}
</style>
