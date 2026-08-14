import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/user/LoginView.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/user/RegisterView.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/user/ProfileView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/demand/list',
    name: 'DemandList',
    component: () => import('../views/demand/DemandListView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/demand/publish',
    redirect: { path: '/demand/list', query: { publish: '1' } }
  },
  {
    path: '/demand/:id(\\d+)',
    redirect: (to) => ({ path: '/demand/list', query: { id: to.params.id } })
  },
  {
    path: '/order/list',
    name: 'OrderList',
    component: () => import('../views/order/OrderListView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/order/:id(\\d+)',
    redirect: (to) => ({ path: '/order/list', query: { orderId: to.params.id } })
  },
  {
    path: '/review/:orderId(\\d+)',
    redirect: (to) => ({ path: '/order/list', query: { reviewOrderId: to.params.orderId } })
  },
  {
    path: '/notification',
    name: 'Notification',
    component: () => import('../views/notification/NotificationView.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (!to.meta.requiresAuth && token && (to.name === 'Login' || to.name === 'Register')) {
    next({ name: 'DemandList' })
  } else {
    next()
  }
})

export default router
