import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Layout',
    component: () => import('../layouts/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('../pages/Dashboard.vue'),
      },
      {
        path: 'tenants',
        name: 'Tenants',
        component: () => import('../pages/Tenants.vue'),
      },
      {
        path: 'tenants/:id',
        name: 'TenantDetail',
        component: () => import('../pages/TenantDetail.vue'),
      },
      {
        path: 'features',
        name: 'Features',
        component: () => import('../pages/Features.vue'),
      },
      {
        path: 'versions',
        name: 'Versions',
        component: () => import('../pages/Versions.vue'),
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
