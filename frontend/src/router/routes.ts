import type { RouteRecordRaw } from 'vue-router'

export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', public: true },
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台', permission: 'dashboard:view' },
      },
      {
        path: 'asset/profile',
        name: 'AssetProfile',
        component: () => import('@/views/asset/index.vue'),
        meta: { title: '资产档案', permission: 'asset:list' },
      },
      {
        path: 'asset/code',
        name: 'AssetCode',
        component: () => import('@/views/code/index.vue'),
        meta: { title: '编码绑定', permission: 'asset:code' },
      },
      {
        path: 'asset/location',
        name: 'AssetLocation',
        component: () => import('@/views/location/index.vue'),
        meta: { title: '位置管理', permission: 'asset:location' },
      },
      {
        path: 'asset/transfer',
        name: 'AssetTransfer',
        component: () => import('@/views/transfer/index.vue'),
        meta: { title: '调拨管理', permission: 'asset:transfer' },
      },
      {
        path: 'asset/status',
        name: 'AssetStatus',
        component: () => import('@/views/status/index.vue'),
        meta: { title: '状态维护', permission: 'asset:status' },
      },
      {
        path: 'asset/depreciation',
        name: 'AssetDepreciation',
        component: () => import('@/views/depreciation/index.vue'),
        meta: { title: '折旧管理', permission: 'asset:depreciation' },
      },
      {
        path: 'asset/inventory',
        name: 'AssetInventory',
        component: () => import('@/views/inventory/index.vue'),
        meta: { title: '盘点管理', permission: 'asset:inventory' },
      },
      {
        path: 'asset/repair',
        name: 'AssetRepair',
        component: () => import('@/views/repair/index.vue'),
        meta: { title: '报修管理', permission: 'asset:repair' },
      },
      {
        path: 'asset/scrap',
        name: 'AssetScrap',
        component: () => import('@/views/scrap/index.vue'),
        meta: { title: '报废管理', permission: 'asset:scrap' },
      },
      {
        path: 'asset/ledger',
        name: 'AssetLedger',
        component: () => import('@/views/ledger/index.vue'),
        meta: { title: '资产台账', permission: 'asset:ledger' },
      },
      {
        path: 'system/users',
        name: 'SystemUsers',
        component: () => import('@/views/system/users.vue'),
        meta: { title: '用户管理', permission: 'system:user' },
      },
      {
        path: 'system/roles',
        name: 'SystemRoles',
        component: () => import('@/views/system/roles.vue'),
        meta: { title: '角色管理', permission: 'system:role' },
      },
      {
        path: 'system/menus',
        name: 'SystemMenus',
        component: () => import('@/views/system/menus.vue'),
        meta: { title: '菜单管理', permission: 'system:menu' },
      },
      {
        path: 'system/depts',
        name: 'SystemDepts',
        component: () => import('@/views/system/depts.vue'),
        meta: { title: '部门管理', permission: 'system:dept' },
      },
      {
        path: 'system/dicts',
        name: 'SystemDicts',
        component: () => import('@/views/system/dicts.vue'),
        meta: { title: '字典管理', permission: 'system:dict' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard',
  },
]
