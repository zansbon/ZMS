<template>
  <div class="project-process-horizontal">
    <div class="process-flow-horizontal">
      <!-- 售前 -->
      <div 
        class="process-node-mini" 
        :class="{ active: isActive('售前'), completed: isCompleted('售前') }"
        @click="toggleProcess('售前')"
      >
        <span class="node-text-mini">售前</span>
        <el-icon v-if="isActive('售前')" class="check-icon-mini"><Check /></el-icon>
      </div>
      
      <div class="process-arrow-mini">
        <el-icon><ArrowRight /></el-icon>
      </div>
      
      <!-- 签订合同 -->
      <div 
        class="process-node-mini" 
        :class="{ active: isActive('签订合同'), completed: isCompleted('签订合同') }"
        @click="toggleProcess('签订合同')"
      >
        <span class="node-text-mini">签订合同</span>
        <el-icon v-if="isActive('签订合同')" class="check-icon-mini"><Check /></el-icon>
      </div>
      
      <div class="process-arrow-mini">
        <el-icon><ArrowRight /></el-icon>
      </div>
      
      <!-- 采购 -->
      <div 
        class="process-node-mini" 
        :class="{ active: isActive('采购'), completed: isCompleted('采购') }"
        @click="toggleProcess('采购')"
      >
        <span class="node-text-mini">采购</span>
        <el-icon v-if="isActive('采购')" class="check-icon-mini"><Check /></el-icon>
      </div>
      
      <div class="process-arrow-mini">
        <el-icon><ArrowRight /></el-icon>
      </div>
      
      <!-- 施工 -->
      <div 
        class="process-node-mini" 
        :class="{ active: isActive('施工'), completed: isCompleted('施工') }"
        @click="toggleProcess('施工')"
      >
        <span class="node-text-mini">施工</span>
        <el-icon v-if="isActive('施工')" class="check-icon-mini"><Check /></el-icon>
      </div>
      
      <div class="process-arrow-mini">
        <el-icon><ArrowRight /></el-icon>
      </div>
      
      <!-- 验收 -->
      <div 
        class="process-node-mini" 
        :class="{ active: isActive('验收'), completed: isCompleted('验收') }"
        @click="toggleProcess('验收')"
      >
        <span class="node-text-mini">验收</span>
        <el-icon v-if="isActive('验收')" class="check-icon-mini"><Check /></el-icon>
      </div>
      
      <div class="process-arrow-mini">
        <el-icon><ArrowRight /></el-icon>
      </div>
      
      <!-- 收款 -->
      <div 
        class="process-node-mini" 
        :class="{ active: isActive('收款'), completed: isCompleted('收款') }"
        @click="toggleProcess('收款')"
      >
        <span class="node-text-mini">收款</span>
        <el-icon v-if="isActive('收款')" class="check-icon-mini"><Check /></el-icon>
      </div>
      
      <div class="process-arrow-mini">
        <el-icon><ArrowRight /></el-icon>
      </div>
      
      <!-- 售后 -->
      <div 
        class="process-node-mini" 
        :class="{ active: isActive('售后'), completed: isCompleted('售后') }"
        @click="toggleProcess('售后')"
      >
        <span class="node-text-mini">售后</span>
        <el-icon v-if="isActive('售后')" class="check-icon-mini"><Check /></el-icon>
      </div>
      
      <div class="process-arrow-mini">
        <el-icon><ArrowRight /></el-icon>
      </div>
      
      <!-- 项目结束 -->
      <div 
        class="process-node-mini end" 
        :class="{ active: isActive('项目结束'), completed: isCompleted('项目结束') }"
        @click="toggleProcess('项目结束')"
      >
        <span class="node-text-mini">结束</span>
        <el-icon v-if="isActive('项目结束')" class="check-icon-mini"><Check /></el-icon>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Check, ArrowRight } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  readonly: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'change'])

const processSteps = ['售前', '签订合同', '采购', '施工', '验收', '收款', '售后', '项目结束']

const selectedProcesses = computed(() => {
  return props.modelValue ? props.modelValue.split(',').filter(s => s) : []
})

const isActive = (step) => {
  return selectedProcesses.value.includes(step)
}

const isCompleted = (step) => {
  const index = processSteps.indexOf(step)
  const currentIndex = processSteps.findIndex(s => !selectedProcesses.value.includes(s))
  if (currentIndex === -1) return true
  return index < currentIndex
}

const toggleProcess = (step) => {
  if (props.readonly) return
  
  const current = [...selectedProcesses.value]
  const index = current.indexOf(step)
  
  if (index > -1) {
    current.splice(index, 1)
  } else {
    current.push(step)
  }
  
  const newValue = current.join(',')
  emit('update:modelValue', newValue)
  emit('change', current)
}
</script>

<style scoped>
.project-process-horizontal {
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
  overflow-x: auto;
}

.process-flow-horizontal {
  display: flex;
  align-items: center;
  gap: 4px;
  min-width: max-content;
}

.process-node-mini {
  padding: 4px 8px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  white-space: nowrap;
}

.process-node-mini:hover:not(.readonly) {
  border-color: #409eff;
}

.process-node-mini.active {
  background: #409eff;
  border-color: #409eff;
  color: #fff;
}

.process-node-mini.completed {
  background: #67c23a;
  border-color: #67c23a;
  color: #fff;
}

.process-node-mini.end {
  background: #f56c6c;
  border-color: #f56c6c;
  color: #fff;
}

.process-node-mini.end.active,
.process-node-mini.end.completed {
  background: #67c23a;
  border-color: #67c23a;
}

.node-text-mini {
  font-size: 11px;
}

.check-icon-mini {
  margin-left: 2px;
  font-size: 10px;
}

.process-arrow-mini {
  color: #c0c4cc;
  font-size: 12px;
}
</style>
