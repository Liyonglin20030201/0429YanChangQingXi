import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const Layout = () => import('@/layout/index.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      }
    ]
  },
  {
    path: '/device',
    component: Layout,
    name: 'Device',
    meta: { title: '设备管理', icon: 'Monitor' },
    children: [
      {
        path: 'info',
        name: 'DeviceInfo',
        component: () => import('@/views/device/info/index.vue'),
        meta: { title: '设备信息', icon: 'Monitor' }
      },
      {
        path: 'type',
        name: 'DeviceType',
        component: () => import('@/views/device/type/index.vue'),
        meta: { title: '设备类型', icon: 'Menu' }
      }
    ]
  },
  {
    path: '/plan',
    component: Layout,
    name: 'Plan',
    meta: { title: '计划管理', icon: 'Calendar' },
    children: [
      {
        path: 'list',
        name: 'PlanList',
        component: () => import('@/views/plan/list/index.vue'),
        meta: { title: '清洗计划', icon: 'Calendar' }
      },
      {
        path: 'reminder',
        name: 'PlanReminder',
        component: () => import('@/views/plan/reminder/index.vue'),
        meta: { title: '计划提醒', icon: 'Bell' }
      }
    ]
  },
  {
    path: '/task',
    component: Layout,
    name: 'Task',
    meta: { title: '任务管理', icon: 'List' },
    children: [
      {
        path: 'list',
        name: 'TaskList',
        component: () => import('@/views/task/list/index.vue'),
        meta: { title: '任务列表', icon: 'List' }
      },
      {
        path: 'execute',
        name: 'TaskExecute',
        component: () => import('@/views/task/execute/index.vue'),
        meta: { title: '任务执行', icon: 'Edit' }
      }
    ]
  },
  {
    path: '/inspection',
    component: Layout,
    name: 'Inspection',
    meta: { title: '检验管理', icon: 'Check' },
    children: [
      {
        path: 'standard',
        name: 'InspectionStandard',
        component: () => import('@/views/inspection/standard/index.vue'),
        meta: { title: '检验标准', icon: 'Document' }
      },
      {
        path: 'record',
        name: 'InspectionRecord',
        component: () => import('@/views/inspection/record/index.vue'),
        meta: { title: '检验记录', icon: 'DataAnalysis' }
      }
    ]
  },
  {
    path: '/inventory',
    component: Layout,
    name: 'Inventory',
    meta: { title: '库存管理', icon: 'ShoppingCart' },
    children: [
      {
        path: 'item',
        name: 'InventoryItem',
        component: () => import('@/views/inventory/item/index.vue'),
        meta: { title: '物品管理', icon: 'Box' }
      },
      {
        path: 'transaction',
        name: 'InventoryTransaction',
        component: () => import('@/views/inventory/transaction/index.vue'),
        meta: { title: '库存记录', icon: 'Transaction' }
      },
      {
        path: 'alert',
        name: 'InventoryAlert',
        component: () => import('@/views/inventory/alert/index.vue'),
        meta: { title: '库存预警', icon: 'Warning' }
      }
    ]
  },
  {
    path: '/system',
    component: Layout,
    name: 'System',
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'role',
        name: 'SystemRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'Peoples' }
      },
      {
        path: 'menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理', icon: 'Menu' }
      },
      {
        path: 'log',
        name: 'SystemLog',
        component: () => import('@/views/system/log/index.vue'),
        meta: { title: '操作日志', icon: 'Document' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const token = localStorage.getItem('token')

  if (to.path === '/login') {
    if (token) {
      next('/')
    } else {
      next()
    }
  } else {
    if (token) {
      if (!userStore.userInfo) {
        await userStore.getUserInfo()
      }
      next()
    } else {
      next('/login')
    }
  }
})

export default router
