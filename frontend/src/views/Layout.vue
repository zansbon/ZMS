<template>
  <el-container class="layout-container">
    <el-drawer
      v-model="drawerVisible"
      direction="ltr"
      size="140px"
      :show-close="false"
      class="mobile-drawer"
    >
      <template #header>
        <div class="drawer-logo">ZMS</div>
      </template>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#1a2332"
        text-color="#bfcbd9"
        active-text-color="#ffffff"
        class="drawer-menu"
        @select="drawerVisible = false"
      >
        <el-menu-item v-for="item in visibleMenus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>
    </el-drawer>
    <el-aside width="90px">
      <div class="logo">ZMS</div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#1a2332"
        text-color="#bfcbd9"
        active-text-color="#ffffff"
        class="menu"
      >
        <el-menu-item v-for="item in visibleMenus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header>
        <div class="mobile-menu-btn" @click="drawerVisible = true">
          <el-icon><Fold /></el-icon>
        </div>
        <div class="header-content">
          <h3>{{ currentTitle }}</h3>
          <div class="header-right">
            <router-link v-if="userStore.canView('workbench')" to="/workbench" class="nav-link">工作台</router-link>
            <router-link v-if="userStore.canView('rules')" to="/rules" class="nav-link">规章</router-link>
            <el-dropdown trigger="click" @command="handleCommand">
              <span class="user-dropdown">
                <el-icon style="margin-right: 4px"><User /></el-icon>
                {{ userStore.user?.realName || userStore.user?.username || '用户' }}
                <el-icon style="margin-left: 4px"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人
                  </el-dropdown-item>
                  <el-dropdown-item command="settings" v-if="userStore.canView('settings')">
                    <el-icon><Setting /></el-icon>设置
                  </el-dropdown-item>
                  <el-dropdown-item command="meeting-minutes" v-if="userStore.canView('meeting-minutes')">
                    <el-icon><Notebook /></el-icon>会议纪要
                  </el-dropdown-item>
                  <el-dropdown-item command="sys-log" v-if="userStore.canView('sys-log')">
                    <el-icon><Document /></el-icon>系统日志
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon>退出
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  House, Folder, Document, Timer, Money, User, Setting,
  ArrowDown, SwitchButton, Van, Tickets, Notebook, Box, Files,
  Shop, Coin, Calendar, FolderOpened, Fold
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isMobile = ref(false)
const drawerVisible = ref(false)

const activeMenu = computed(() => route.path)

const allMenus = [
  { path: '/home', label: '概况', icon: House, module: 'home' },
  { path: '/project', label: '项目', icon: Folder, module: 'project' },
  { path: '/contract', label: '合同', icon: Document, module: 'contract' },
  { path: '/finance', label: '财务', icon: Money, module: 'finance' },
  { path: '/outing', label: '外出', icon: Van, module: 'outing' },
  { path: '/expense', label: '报账', icon: Tickets, module: 'expense' },
  { path: '/product-list', label: '产品', icon: Box, module: 'product-list' },
  { path: '/invoice', label: '发票', icon: Files, module: 'invoice' },
  { path: '/warranty', label: '报修', icon: Tickets, module: 'warranty' },
  { path: '/customer', label: '客户', icon: User, module: 'customer' },
  { path: '/supplier', label: '供应商', icon: Shop, module: 'supplier' },
  { path: '/material-apply', label: '资料申请', icon: Box, module: 'material-apply' }
]

const visibleMenus = computed(() => {
  return allMenus.filter(item => userStore.canView(item.module))
})

const titleMap = {
  '/home': '概况',
  '/project': '项目管理',
  '/project-detail': '项目详情',
  '/contract': '合同管理',
  '/finance': '财务管理',
  '/outing': '外出管理',
  '/expense': '报账管理',
  '/product-list': '产品管理',
  '/rules': '规章制度',
  '/soft': '软件下载',
  '/invoice': '发票管理',
  '/workbench': '工作台',
  '/workbench/pending': '待办事务',
  '/workbench/history': '历史事务',
  '/workbench/notebook': '记事本',
  '/warranty': '报修工单',
  '/warranty-detail': '工单详情',
  '/warranty-approval': '转派审批',
  '/profile': '个人中心',
  '/settings': '系统设置',
  '/status': '系统状态',
  '/customer': '客户管理',
  '/supplier': '供应商管理',
  '/quote': '报价管理',
  '/material-apply': '资料申请',
  '/material-cost': '物料成本',
  '/meeting-minutes': '会议纪要',
  '/absence-record': '考勤记录',
  '/product-catalog': '建设清单'
}

const currentTitle = computed(() => titleMap[route.path] || '中茂信息系统')

const handleResize = () => {
  isMobile.value = window.innerWidth <= 768
}

onMounted(() => {
  handleResize()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})

watch(() => route.path, () => {
  drawerVisible.value = false
})

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'settings') {
    router.push('/settings')
  } else if (command === 'meeting-minutes') {
    router.push('/meeting-minutes')
  } else if (command === 'sys-log') {
    router.push('/sys-log')
  } else if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout-container { height: 100vh; }
.el-aside { background-color: #1a2332; }
.logo { height: 60px; display: flex; align-items: center; justify-content: center; font-size: 24px; font-weight: bold; color: #409eff; }
.menu { border-right: none; }
.menu .el-menu-item { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 56px; line-height: 1; padding: 0 !important; font-size: 12px; }
.menu .el-menu-item .el-icon { margin-right: 0; margin-bottom: 2px; }
.menu .el-menu-item.is-active { background-color: #409eff !important; }
.el-header { background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,0.1); display: flex; align-items: center; position: relative; }

.mobile-menu-btn {
  display: none;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  background: linear-gradient(135deg, #1a2332, #2a3a52);
  border-radius: 10px;
  cursor: pointer;
  color: #409eff;
  font-size: 18px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  transition: all 0.3s ease;
  border: 1px solid rgba(64, 158, 255, 0.3);
}

.mobile-menu-btn:active {
  transform: scale(0.92);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.3);
}

.header-content { width: 100%; display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; align-items: center; gap: 16px; }
.nav-link { color: #409eff; text-decoration: none; font-size: 14px; padding: 6px 12px; border-radius: 4px; border: 1px solid #409eff; transition: all 0.2s; }
.nav-link:hover { background: #ecf5ff; color: #337ecc; border-color: #337ecc; }
.user-dropdown { display: flex; align-items: center; cursor: pointer; font-size: 14px; color: #333; padding: 6px 12px; border-radius: 4px; transition: background 0.2s; }
.user-dropdown:hover { background: #f5f7fa; }

.drawer-logo {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  padding: 0;
  margin: 0;
}

.drawer-menu {
  border-right: none;
}

.drawer-menu .el-menu-item {
  height: 48px;
  line-height: 48px;
}

.drawer-menu .el-menu-item.is-active {
  background-color: #409eff !important;
}

/* 移动端抽屉样式覆盖 - 去除白色边框和背景 */
:deep(.el-drawer) {
  background-color: #1a2332 !important;
  box-shadow: 4px 0 16px rgba(0,0,0,0.3) !important;
}

:deep(.el-drawer__header) {
  background-color: #1a2332 !important;
  color: #409eff;
  margin-bottom: 0;
  padding: 16px;
  border-bottom: none;
}

:deep(.el-drawer__body) {
  background-color: #1a2332 !important;
  padding: 0;
}

@media (max-width: 768px) {
  .el-aside {
    display: none;
  }
  .el-header {
    padding: 0 8px !important;
  }
  .mobile-menu-btn {
    display: flex;
  }
  .header-content h3 {
    font-size: 16px;
    margin-left: 4px;
  }
  .header-right .nav-link {
    display: none;
  }
}
</style>
