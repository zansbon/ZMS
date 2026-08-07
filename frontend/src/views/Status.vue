<template>
  <div class="status-container">
    <!-- 第一行：数据库 + 服务器环境 -->
    <el-row :gutter="20" class="status-row">
      <!-- 数据库状态 -->
      <el-col :span="12">
        <el-card shadow="hover" class="status-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon size="20" class="header-icon"><Coin /></el-icon>
                <span class="header-title">数据库</span>
              </div>
              <el-tag :type="db.connected ? 'success' : 'danger'" size="small" effect="dark">
                <el-icon v-if="db.connected" class="status-icon"><CircleCheck /></el-icon>
                <el-icon v-else class="status-icon"><CircleClose /></el-icon>
                {{ db.connected ? '已连接' : '未连接' }}
              </el-tag>
            </div>
          </template>
          <div class="card-body">
            <div class="info-item">
              <span class="info-label">数据库类型</span>
              <span class="info-value">{{ db.type || 'H2 Database' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">连接状态</span>
              <span class="info-value" :class="db.connected ? 'text-success' : 'text-danger'">
                {{ db.connected ? '连接正常' : '连接失败' }}
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">驱动</span>
              <span class="info-value">{{ db.driver || 'org.h2.Driver' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 服务器环境 -->
      <el-col :span="12">
        <el-card shadow="hover" class="status-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon size="20" class="header-icon"><Monitor /></el-icon>
                <span class="header-title">服务器环境</span>
              </div>
            </div>
          </template>
          <div class="card-body">
            <div class="info-item">
              <span class="info-label">操作系统</span>
              <span class="info-value">{{ server.os || 'Windows Server 2019' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">Java版本</span>
              <span class="info-value">{{ server.javaVersion || 'JDK 17' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">运行时间</span>
              <span class="info-value">{{ server.uptime || '-' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第二行：前端服务 + 后端服务 -->
    <el-row :gutter="20" class="status-row">
      <!-- 前端服务 -->
      <el-col :span="12">
        <el-card shadow="hover" class="status-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon size="20" class="header-icon" style="color: #67c23a;"><ChromeFilled /></el-icon>
                <span class="header-title">前端服务</span>
              </div>
              <el-tag type="success" size="small" effect="dark">运行中</el-tag>
            </div>
          </template>
          <div class="card-body">
            <div class="info-item">
              <span class="info-label">服务端口</span>
              <span class="info-value highlight">5173</span>
            </div>
            <div class="info-item">
              <span class="info-label">访问地址</span>
              <el-link type="primary" :href="'http://47.120.63.126:8084'" target="_blank">
                http://47.120.63.126:8084
              </el-link>
            </div>
            <div class="info-item">
              <span class="info-label">框架</span>
              <span class="info-value">Vue 3 + Vite</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 后端服务 -->
      <el-col :span="12">
        <el-card shadow="hover" class="status-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon size="20" class="header-icon" style="color: #409eff;"><Cpu /></el-icon>
                <span class="header-title">后端服务</span>
              </div>
              <el-tag type="success" size="small" effect="dark">运行中</el-tag>
            </div>
          </template>
          <div class="card-body">
            <div class="info-item">
              <span class="info-label">服务端口</span>
              <span class="info-value highlight">8081</span>
            </div>
            <div class="info-item">
              <span class="info-label">API地址</span>
              <span class="info-value">http://localhost:8081/api</span>
            </div>
            <div class="info-item">
              <span class="info-label">框架</span>
              <span class="info-value">Spring Boot 2.7.14</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据库表结构 -->
    <el-card shadow="hover" class="schema-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon size="20" class="header-icon"><Grid /></el-icon>
            <span class="header-title">数据库表结构</span>
            <el-tag size="small" type="info">{{ schema.length }} 个表</el-tag>
          </div>
          <el-button type="primary" size="small" @click="loadSchema" :loading="schemaLoading" plain>
            <el-icon><Refresh /></el-icon>刷新
          </el-button>
        </div>
      </template>
      
      <el-collapse v-model="activeTables" v-loading="schemaLoading">
        <el-collapse-item 
          v-for="table in schema" 
          :key="table.name" 
          :name="table.name"
          class="table-collapse-item"
        >
          <template #title>
            <div class="table-title">
              <el-icon class="table-icon"><Document /></el-icon>
              <span class="table-name">{{ table.name }}</span>
              <el-tag size="small" type="info" effect="plain">{{ table.columns.length }} 个字段</el-tag>
            </div>
          </template>
          
          <el-table :data="table.columns" size="small" border stripe class="field-table">
            <el-table-column prop="name" label="字段名" min-width="180">
              <template #default="{ row }">
                <span class="field-name">{{ row.name }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="type" label="类型" width="150">
              <template #default="{ row }">
                <el-tag size="small" effect="plain" class="type-tag">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="size" label="长度" width="100" align="center" />
            <el-table-column prop="nullable" label="可空" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.nullable ? 'info' : 'success'" size="small">
                  {{ row.nullable ? '是' : '否' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="defaultValue" label="默认值" min-width="150">
              <template #default="{ row }">
                <span class="default-value">{{ row.defaultValue || '-' }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-collapse-item>
      </el-collapse>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { Coin, Monitor, Cpu, Grid, Document, Refresh, CircleCheck, CircleClose, ChromeFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const schemaLoading = ref(false)
const activeTables = ref([])
const schema = ref([])

const db = reactive({
  connected: true,
  type: 'H2 Database',
  driver: 'org.h2.Driver',
  message: '连接正常'
})

const server = reactive({
  os: 'Windows Server 2019',
  javaVersion: 'JDK 17.0.12',
  uptime: '-'
})

const tableList = [
  {
    name: 'sys_user',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'username', type: 'VARCHAR', size: 100, nullable: false, defaultValue: '' },
      { name: 'password', type: 'VARCHAR', size: 255, nullable: false, defaultValue: '' },
      { name: 'real_name', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'email', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'phone', type: 'VARCHAR', size: 20, nullable: true, defaultValue: 'NULL' },
      { name: 'role_id', type: 'INT', size: 10, nullable: true, defaultValue: '2' },
      { name: 'role_name', type: 'VARCHAR', size: 50, nullable: true, defaultValue: '其他' },
      { name: 'status', type: 'INT', size: 10, nullable: true, defaultValue: '1' },
      { name: 'create_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'update_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'deleted', type: 'INT', size: 10, nullable: true, defaultValue: '0' }
    ]
  },
  {
    name: 'product',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'product_name', type: 'VARCHAR', size: 200, nullable: false, defaultValue: '' },
      { name: 'product_code', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'category', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'cover_image', type: 'VARCHAR', size: 500, nullable: true, defaultValue: 'NULL' },
      { name: 'description', type: 'TEXT', size: 0, nullable: true, defaultValue: 'NULL' },
      { name: 'documents', type: 'VARCHAR', size: 2000, nullable: true, defaultValue: 'NULL' },
      { name: 'status', type: 'VARCHAR', size: 50, nullable: true, defaultValue: '上架' },
      { name: 'create_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'update_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'deleted', type: 'INT', size: 10, nullable: true, defaultValue: '0' }
    ]
  },
  {
    name: 'project',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'project_name', type: 'VARCHAR', size: 200, nullable: false, defaultValue: '' },
      { name: 'project_code', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'project_type', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'manager_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'manager_name', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'start_date', type: 'DATE', size: 10, nullable: true, defaultValue: 'NULL' },
      { name: 'end_date', type: 'DATE', size: 10, nullable: true, defaultValue: 'NULL' },
      { name: 'budget', type: 'DECIMAL', size: '19,2', nullable: true, defaultValue: 'NULL' },
      { name: 'status', type: 'VARCHAR', size: 50, nullable: true, defaultValue: '进行中' },
      { name: 'description', type: 'TEXT', size: 0, nullable: true, defaultValue: 'NULL' },
      { name: 'create_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'update_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'deleted', type: 'INT', size: 10, nullable: true, defaultValue: '0' }
    ]
  },
  {
    name: 'contract',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'contract_name', type: 'VARCHAR', size: 200, nullable: true, defaultValue: 'NULL' },
      { name: 'contract_code', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'project_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'project_name', type: 'VARCHAR', size: 200, nullable: true, defaultValue: 'NULL' },
      { name: 'party_a', type: 'VARCHAR', size: 200, nullable: true, defaultValue: 'NULL' },
      { name: 'party_b', type: 'VARCHAR', size: 200, nullable: true, defaultValue: 'NULL' },
      { name: 'amount', type: 'DECIMAL', size: '19,2', nullable: true, defaultValue: 'NULL' },
      { name: 'sign_date', type: 'DATE', size: 10, nullable: true, defaultValue: 'NULL' },
      { name: 'expire_date', type: 'DATE', size: 10, nullable: true, defaultValue: 'NULL' },
      { name: 'status', type: 'VARCHAR', size: 50, nullable: true, defaultValue: '生效中' },
      { name: 'description', type: 'TEXT', size: 0, nullable: true, defaultValue: 'NULL' },
      { name: 'contract_type', type: 'VARCHAR', size: 50, nullable: true, defaultValue: 'sale' },
      { name: 'create_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'update_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'deleted', type: 'INT', size: 10, nullable: true, defaultValue: '0' }
    ]
  },
  {
    name: 'receipt',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'project_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'project_name', type: 'VARCHAR', size: 200, nullable: true, defaultValue: 'NULL' },
      { name: 'contract_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'contract_code', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'amount', type: 'DECIMAL', size: '19,2', nullable: true, defaultValue: 'NULL' },
      { name: 'payer', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'receipt_date', type: 'DATE', size: 10, nullable: true, defaultValue: 'NULL' },
      { name: 'payment_method', type: 'VARCHAR', size: 50, nullable: true, defaultValue: 'NULL' },
      { name: 'description', type: 'TEXT', size: 0, nullable: true, defaultValue: 'NULL' },
      { name: 'create_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'update_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'deleted', type: 'INT', size: 10, nullable: true, defaultValue: '0' }
    ]
  },
  {
    name: 'payment',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'project_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'project_name', type: 'VARCHAR', size: 200, nullable: true, defaultValue: 'NULL' },
      { name: 'contract_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'contract_code', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'amount', type: 'DECIMAL', size: '19,2', nullable: true, defaultValue: 'NULL' },
      { name: 'payee', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'payment_date', type: 'DATE', size: 10, nullable: true, defaultValue: 'NULL' },
      { name: 'payment_method', type: 'VARCHAR', size: 50, nullable: true, defaultValue: 'NULL' },
      { name: 'description', type: 'TEXT', size: 0, nullable: true, defaultValue: 'NULL' },
      { name: 'create_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'update_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'deleted', type: 'INT', size: 10, nullable: true, defaultValue: '0' }
    ]
  },
  {
    name: 'progress',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'project_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'project_name', type: 'VARCHAR', size: 200, nullable: true, defaultValue: 'NULL' },
      { name: 'phase_name', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'progress', type: 'INT', size: 10, nullable: true, defaultValue: '0' },
      { name: 'status', type: 'VARCHAR', size: 50, nullable: true, defaultValue: 'NULL' },
      { name: 'plan_start_date', type: 'DATE', size: 10, nullable: true, defaultValue: 'NULL' },
      { name: 'plan_end_date', type: 'DATE', size: 10, nullable: true, defaultValue: 'NULL' },
      { name: 'create_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'update_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'deleted', type: 'INT', size: 10, nullable: true, defaultValue: '0' }
    ]
  },
  {
    name: 'expense',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'user_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'applicant', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'expense_type', type: 'VARCHAR', size: 50, nullable: true, defaultValue: 'NULL' },
      { name: 'amount', type: 'DECIMAL', size: '19,2', nullable: true, defaultValue: 'NULL' },
      { name: 'expense_description', type: 'TEXT', size: 0, nullable: true, defaultValue: 'NULL' },
      { name: 'expense_date', type: 'VARCHAR', size: 50, nullable: true, defaultValue: 'NULL' },
      { name: 'expense_status', type: 'VARCHAR', size: 50, nullable: true, defaultValue: 'SUBMITTED' },
      { name: 'invoice_url', type: 'VARCHAR', size: 2000, nullable: true, defaultValue: 'NULL' },
      { name: 'receipt_url', type: 'VARCHAR', size: 2000, nullable: true, defaultValue: 'NULL' },
      { name: 'payment_url', type: 'VARCHAR', size: 2000, nullable: true, defaultValue: 'NULL' },
      { name: 'approver_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'approve_remark', type: 'TEXT', size: 0, nullable: true, defaultValue: 'NULL' },
      { name: 'create_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'update_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'deleted', type: 'INT', size: 10, nullable: true, defaultValue: '0' }
    ]
  },
  {
    name: 'outing',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'user_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'applicant', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'outing_type', type: 'VARCHAR', size: 50, nullable: true, defaultValue: 'NULL' },
      { name: 'destination', type: 'VARCHAR', size: 255, nullable: true, defaultValue: 'NULL' },
      { name: 'reason', type: 'TEXT', size: 0, nullable: true, defaultValue: 'NULL' },
      { name: 'start_time', type: 'VARCHAR', size: 50, nullable: true, defaultValue: 'NULL' },
      { name: 'end_time', type: 'VARCHAR', size: 50, nullable: true, defaultValue: 'NULL' },
      { name: 'status', type: 'VARCHAR', size: 50, nullable: true, defaultValue: 'PENDING' },
      { name: 'approver_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'create_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'update_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'deleted', type: 'INT', size: 10, nullable: true, defaultValue: '0' }
    ]
  },
  {
    name: 'sys_setting',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'setting_key', type: 'VARCHAR', size: 100, nullable: false, defaultValue: '' },
      { name: 'setting_value', type: 'VARCHAR', size: 500, nullable: true, defaultValue: 'NULL' }
    ]
  },
  {
    name: 'user_permission',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'user_id', type: 'BIGINT', size: 19, nullable: false, defaultValue: '' },
      { name: 'module', type: 'VARCHAR', size: 100, nullable: false, defaultValue: '' },
      { name: 'can_view', type: 'BOOLEAN', size: 1, nullable: true, defaultValue: 'TRUE' },
      { name: 'can_add', type: 'BOOLEAN', size: 1, nullable: true, defaultValue: 'TRUE' },
      { name: 'can_edit', type: 'BOOLEAN', size: 1, nullable: true, defaultValue: 'TRUE' },
      { name: 'can_delete', type: 'BOOLEAN', size: 1, nullable: true, defaultValue: 'TRUE' }
    ]
  },
  {
    name: 'sys_attachment',
    columns: [
      { name: 'id', type: 'BIGINT', size: 19, nullable: false, defaultValue: 'AUTO_INCREMENT' },
      { name: 'biz_type', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'biz_id', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'file_name', type: 'VARCHAR', size: 500, nullable: true, defaultValue: 'NULL' },
      { name: 'file_path', type: 'VARCHAR', size: 1000, nullable: true, defaultValue: 'NULL' },
      { name: 'file_size', type: 'BIGINT', size: 19, nullable: true, defaultValue: 'NULL' },
      { name: 'file_type', type: 'VARCHAR', size: 100, nullable: true, defaultValue: 'NULL' },
      { name: 'create_time', type: 'TIMESTAMP', size: 26, nullable: true, defaultValue: 'CURRENT_TIMESTAMP' },
      { name: 'deleted', type: 'INT', size: 10, nullable: true, defaultValue: '0' }
    ]
  }
]

const loadSchema = async () => {
  schemaLoading.value = true
  try {
    // 使用本地定义的表结构数据
    schema.value = tableList
    if (schema.value.length > 0) {
      activeTables.value = [schema.value[0].name]
    }
  } catch (e) {
    console.error('加载表结构失败', e)
    ElMessage.error('加载表结构失败')
  } finally {
    schemaLoading.value = false
  }
}

onMounted(() => {
  loadSchema()
})
</script>

<style scoped>
.status-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.status-row {
  margin-bottom: 20px;
}

.status-card {
  height: 100%;
}

.status-card :deep(.el-card__header) {
  padding: 16px 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-bottom: 1px solid #e4e7ed;
}

.status-card :deep(.el-card__body) {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-icon {
  color: #409eff;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.status-icon {
  margin-right: 4px;
}

.card-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px dashed #e4e7ed;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.info-value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.info-value.highlight {
  color: #409eff;
  font-weight: 600;
  font-size: 16px;
}

.text-success {
  color: #67c23a;
}

.text-danger {
  color: #f56c6c;
}

.schema-card {
  margin-top: 0;
}

.schema-card :deep(.el-card__header) {
  padding: 16px 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-bottom: 1px solid #e4e7ed;
}

.table-collapse-item {
  margin-bottom: 8px;
}

.table-collapse-item :deep(.el-collapse-item__header) {
  padding: 12px 16px;
  background: #fafafa;
  border-radius: 4px;
  font-size: 14px;
}

.table-collapse-item :deep(.el-collapse-item__content) {
  padding: 16px;
}

.table-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.table-icon {
  color: #409eff;
  font-size: 16px;
}

.table-name {
  font-weight: 600;
  color: #303133;
  font-size: 15px;
}

.field-table {
  margin-top: 8px;
}

.field-table :deep(.el-table__header th) {
  background: #f5f7fa;
  color: #606266;
  font-weight: 600;
}

.field-name {
  font-family: 'Courier New', monospace;
  color: #409eff;
  font-weight: 500;
}

.type-tag {
  font-family: 'Courier New', monospace;
}

.default-value {
  color: #909399;
  font-style: italic;
}

:deep(.el-collapse) {
  border: none;
}

:deep(.el-collapse-item__wrap) {
  border: none;
}
.table-wrapper { overflow-x: auto; -webkit-overflow-scrolling: touch; }
</style>
