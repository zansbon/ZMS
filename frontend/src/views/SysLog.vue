<template>
  <div class="page-container">
    <div class="action-bar">
      <el-input v-model="search.keyword" placeholder="搜索用户名/操作" clearable style="width: 200px;" @clear="loadList" @keyup.enter="loadList" />
      <el-button type="primary" @click="loadList">搜索</el-button>
    </div>
    <div class="table-wrapper">
    <el-table :data="list" stripe border v-loading="loading" style="width: 100%;">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip />
      <el-table-column prop="operation" label="操作内容" min-width="200" show-overflow-tooltip />
      <el-table-column prop="createTime" label="操作时间" min-width="160" show-overflow-tooltip />
    </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const list = ref([])
const search = reactive({ keyword: '' })

const loadList = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/sys-log/list', method: 'get', params: { keyword: search.keyword } })
    if (res.code === 200) list.value = res.data || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

onMounted(() => loadList())
</script>

<style scoped>
.page-container { padding: 12px; }
.action-bar { display: flex; gap: 8px; margin-bottom: 12px; align-items: center; }
.table-wrapper { overflow-x: auto; -webkit-overflow-scrolling: touch; }
</style>
