import { createRouter, createWebHistory } from 'vue-router'

// 路由配置
const routes = [
  // 登录页
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  // 注册页
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  // 后台管理布局
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    redirect: '/admin/home',
    children: [
      { path: 'home', name: 'AdminHome', component: () => import('@/views/admin/Home.vue'), meta: { title: '首页' } },
      { path: 'user', name: 'AdminUser', component: () => import('@/views/admin/User.vue'), meta: { title: '用户管理' } },
      { path: 'role', name: 'AdminRole', component: () => import('@/views/admin/Role.vue'), meta: { title: '角色管理' } },
      { path: 'menu', name: 'AdminMenu', component: () => import('@/views/admin/Menu.vue'), meta: { title: '菜单管理' } },
      { path: 'category', name: 'AdminCategory', component: () => import('@/views/admin/Category.vue'), meta: { title: '分类管理' } },
      { path: 'product', name: 'AdminProduct', component: () => import('@/views/admin/Product.vue'), meta: { title: '商品管理' } },
      { path: 'blindbox', name: 'AdminBlindBox', component: () => import('@/views/admin/BlindBox.vue'), meta: { title: '盲盒管理' } },
      { path: 'order', name: 'AdminOrder', component: () => import('@/views/admin/Order.vue'), meta: { title: '订单管理' } },
      { path: 'notice', name: 'AdminNotice', component: () => import('@/views/admin/Notice.vue'), meta: { title: '公告管理' } },
      { path: 'profile', name: 'AdminProfile', component: () => import('@/views/admin/Profile.vue'), meta: { title: '个人信息' } }
    ]
  },
  // 前台布局（默认 / 显示前台首页）
  {
    path: '/',
    component: () => import('@/views/front/FrontLayout.vue'),
    children: [
      { path: '', name: 'FrontHome', component: () => import('@/views/front/FrontHome.vue'), meta: { title: '前台首页' } },
      { path: 'products', name: 'ProductList', component: () => import('@/views/front/ProductList.vue'), meta: { title: '商品列表' } },
      { path: 'product/:id', name: 'ProductDetail', component: () => import('@/views/front/ProductDetail.vue'), meta: { title: '商品详情' } },
      { path: 'blindbox', name: 'BlindBoxList', component: () => import('@/views/front/BlindBoxList.vue'), meta: { title: '盲盒列表' } },
      { path: 'cart', name: 'CartView', component: () => import('@/views/front/CartView.vue'), meta: { title: '购物车' } },
      { path: 'my-orders', name: 'MyOrders', component: () => import('@/views/front/MyOrders.vue'), meta: { title: '我的订单' } },
      { path: 'my-address', name: 'MyAddress', component: () => import('@/views/front/MyAddress.vue'), meta: { title: '收货地址' } },
      { path: 'my-profile', name: 'MyProfile', component: () => import('@/views/front/MyProfile.vue'), meta: { title: '个人中心' } }
    ]
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫：检查登录状态与权限
router.beforeEach((to, from, next) => {
  const user = JSON.parse(localStorage.getItem('blindbox-user') || '{}')
  // 白名单路径不需要登录
  const whiteList = ['/login', '/register', '/', '/products', '/blindbox']
  if (whiteList.includes(to.path) || to.path.startsWith('/product/')) {
    next()
  } else if (!user.id) {
    next('/login')
  } else if (to.path.startsWith('/admin') && user.roleId !== 1) {
    next('/')
  } else {
    next()
  }
})

export default router
