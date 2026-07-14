import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../store/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { noAuth: true }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
      // System Management
      { path: 'users', name: 'UserManagement', component: () => import('../views/system/UserManagement.vue'), meta: { role: 'admin' } },
      // Materials & BOM
      { path: 'materials', name: 'MaterialManagement', component: () => import('../views/material/MaterialManagement.vue'), meta: { roles: ['admin', 'planner'] } },
      { path: 'boms', name: 'BomManagement', component: () => import('../views/material/BomManagement.vue'), meta: { roles: ['admin', 'planner'] } },
      // Orders
      { path: 'orders', name: 'SalesOrderManagement', component: () => import('../views/order/SalesOrderManagement.vue'), meta: { roles: ['admin', 'planner'] } },
      // Planning
      { path: 'routings', name: 'RoutingManagement', component: () => import('../views/planning/RoutingManagement.vue'), meta: { roles: ['admin', 'planner'] } },
      { path: 'work-orders', name: 'WorkOrderManagement', component: () => import('../views/planning/WorkOrderManagement.vue'), meta: { roles: ['admin', 'planner', 'manager'] } },
      // Execution
      { path: 'operator-tasks', name: 'OperatorTasks', component: () => import('../views/execution/OperatorTasks.vue'), meta: { role: 'operator' } },
      // Quality
      { path: 'qa', name: 'QaManagement', component: () => import('../views/quality/QaManagement.vue'), meta: { role: 'qa' } },
      // Warehouse
      { path: 'inventory', name: 'InventoryManagement', component: () => import('../views/warehouse/InventoryManagement.vue'), meta: { roles: ['admin', 'warehouse'] } },
      // Andon
      { path: 'andon', name: 'AndonBoard', component: () => import('../views/andon/AndonBoard.vue'), meta: { roles: ['admin', 'manager', 'maintenance', 'operator'] } },
      // AI
      { path: 'ai-assistant', name: 'AiAssistant', component: () => import('../views/AiAssistant.vue') },
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  if (to.meta.noAuth) {
    next()
    return
  }

  if (!authStore.isLoggedIn) {
    next('/login')
    return
  }

  // Check role permission
  if (to.meta.role) {
    if (authStore.role !== to.meta.role && authStore.role !== 'admin') {
      next('/dashboard')
      return
    }
  }
  if (to.meta.roles) {
    const allowed = to.meta.roles.includes(authStore.role) || authStore.role === 'admin'
    if (!allowed) {
      next('/dashboard')
      return
    }
  }

  next()
})

export default router
