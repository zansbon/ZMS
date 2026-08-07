import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { module: 'home' }
      },
      {
        path: 'project',
        name: 'Project',
        component: () => import('@/views/Project.vue'),
        meta: { module: 'project' }
      },
      {
        path: 'project-detail/:id',
        name: 'ProjectDetail',
        component: () => import('@/views/ProjectDetail.vue'),
        meta: { module: 'project' }
      },
      {
        path: 'contract',
        name: 'Contract',
        component: () => import('@/views/Contract.vue'),
        meta: { module: 'contract' }
      },
      {
        path: 'finance',
        name: 'Finance',
        component: () => import('@/views/Finance.vue'),
        meta: { module: 'finance' }
      },
      {
        path: 'outing',
        name: 'Outing',
        component: () => import('@/views/Outing.vue'),
        meta: { module: 'outing' }
      },
      {
        path: 'expense',
        name: 'Expense',
        component: () => import('@/views/Expense.vue'),
        meta: { module: 'expense' }
      },
      {
        path: 'product-list',
        name: 'ProductList',
        component: () => import('@/views/ProductList.vue'),
        meta: { module: 'product-list' }
      },
      {
        path: 'rules',
        name: 'Rules',
        component: () => import('@/views/Rules.vue'),
        meta: { module: 'rules' }
      },
      {
        path: 'soft',
        name: 'SoftDownload',
        component: () => import('@/views/SoftDownload.vue'),
        meta: { module: 'soft' }
      },
      {
        path: 'invoice',
        name: 'Invoice',
        component: () => import('@/views/Invoice.vue'),
        meta: { module: 'invoice' }
      },
      {
        path: 'warranty',
        name: 'Warranty',
        component: () => import('@/views/Warranty.vue'),
        meta: { module: 'warranty' }
      },
      {
        path: 'warranty-detail',
        name: 'WarrantyDetail',
        component: () => import('@/views/WarrantyDetail.vue'),
        meta: { module: 'warranty' }
      },
      {
        path: 'warranty-approval',
        name: 'WarrantyApproval',
        component: () => import('@/views/WarrantyApproval.vue'),
        meta: { module: 'warranty' }
      },
      {
        path: 'status',
        name: 'Status',
        component: () => import('@/views/Status.vue'),
        meta: { module: 'status' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { module: 'profile' }
      },
      {
        path: 'workbench',
        name: 'Workbench',
        component: () => import('@/views/Workbench.vue'),
        meta: { module: 'workbench' }
      },
      {
        path: 'workbench/pending',
        name: 'WorkbenchPending',
        component: () => import('@/views/WorkbenchPending.vue'),
        meta: { module: 'workbench' }
      },
      {
        path: 'workbench/history',
        name: 'WorkbenchHistory',
        component: () => import('@/views/WorkbenchHistory.vue'),
        meta: { module: 'workbench' }
      },
      {
        path: 'workbench/notebook',
        name: 'NotebookList',
        component: () => import('@/views/NotebookList.vue'),
        meta: { module: 'workbench' }
      },
      {
        path: 'customer',
        name: 'Customer',
        component: () => import('@/views/Customer.vue'),
        meta: { module: 'customer' }
      },
      {
        path: 'supplier',
        name: 'Supplier',
        component: () => import('@/views/Supplier.vue'),
        meta: { module: 'supplier' }
      },
      {
        path: 'quote',
        name: 'Quote',
        component: () => import('@/views/Quote.vue'),
        meta: { module: 'quote' }
      },
      {
        path: 'material-apply',
        name: 'MaterialApply',
        component: () => import('@/views/MaterialApply.vue'),
        meta: { module: 'material-apply' }
      },
      {
        path: 'material-cost',
        name: 'MaterialCost',
        component: () => import('@/views/MaterialCost.vue'),
        meta: { module: 'material-cost' }
      },
      {
        path: 'meeting-minutes',
        name: 'MeetingMinutes',
        component: () => import('@/views/MeetingMinutes.vue'),
        meta: { module: 'meeting-minutes' }
      },
      {
        path: 'absence-record',
        name: 'AbsenceRecord',
        component: () => import('@/views/AbsenceRecord.vue'),
        meta: { module: 'absence-record' }
      },
      {
        path: 'product-catalog',
        name: 'ProductCatalog',
        component: () => import('@/views/ProductCatalog.vue'),
        meta: { module: 'product-catalog' }
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/Settings.vue'),
        meta: { module: 'settings' }
      },
      {
        path: 'sys-log',
        name: 'SysLog',
        component: () => import('@/views/SysLog.vue'),
        meta: { module: 'sys-log' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.path !== '/login' && !userStore.user) {
    next('/login')
    return
  }
  if (to.path === '/login' && userStore.user) {
    next(userStore.isAdmin ? '/' : '/workbench')
    return
  }
  // 模块级权限校验（首页和工作台不做拦截，避免死循环）
  if (to.path !== '/' && to.path !== '/workbench') {
    const module = to.meta?.module
    if (module && !userStore.canView(module)) {
      ElMessage.warning('您没有访问该页面的权限')
      next(userStore.isAdmin ? '/' : '/workbench')
      return
    }
  }
  next()
})

export default router

