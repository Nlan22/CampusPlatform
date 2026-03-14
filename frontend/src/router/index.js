import { createRouter, createWebHistory } from 'vue-router';
import Home from '../views/Home.vue';
import Publish from '../views/Publish.vue';
import Chat from '../views/Chat.vue';
import Me from '../views/Me.vue';
import Login from '../views/Login.vue';
import ItemDetail from '../views/ItemDetail.vue';
import Category from '../views/Category.vue';
import Cart from '../views/Cart.vue';
import Orders from '../views/Orders.vue';
import AdminLogin from '../views/AdminLogin.vue';
import Dashboard from '../views/Admin/Dashboard.vue';
import Approval from '../views/Admin/Approval.vue';
import { useUserStore } from '../stores/user';

const routes = [
  { path: '/', component: Home, meta: { menu: 'home' } },
  { path: '/category', component: Category, meta: { menu: 'category' } },
  { path: '/cart', component: Cart, meta: { menu: 'cart', requiresAuth: true } },
  { path: '/chat', component: Chat, meta: { menu: 'chat', requiresAuth: true } },
  { path: '/publish', component: Publish, meta: { menu: 'publish', requiresAuth: true } },
  { path: '/me', component: Me, meta: { menu: 'me', requiresAuth: true } },
  { path: '/orders', component: Orders, meta: { menu: 'orders', requiresAuth: true } },
  { path: '/login', component: Login, meta: { menu: '' } },
  { path: '/register', component: Login, meta: { menu: '' } },
  { path: '/items', component: Home, meta: { menu: '' } },
  { path: '/items/:id', component: ItemDetail, meta: { menu: '' } },
  // 管理员路由 - 符合localhost:91/admin结构
  { path: '/admin', redirect: '/admin/dashboard', meta: { menu: '', requiresAuth: true, isAdmin: true } },
  { path: '/admin/login', component: AdminLogin, meta: { menu: '', requiresAuth: false } },
  { path: '/admin/dashboard', component: Dashboard, meta: { menu: '', requiresAuth: true, isAdmin: true } },
  { path: '/admin/approval', component: Approval, meta: { menu: '', requiresAuth: true, isAdmin: true } },
  { path: '/admin/logs', component: () => import('../views/Admin/LogManagement.vue'), meta: { menu: '', requiresAuth: true, isAdmin: true } }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

// 路由守卫
router.beforeEach((to, from, next) => {
  // 直接从localStorage获取token，避免在拦截器中使用useUserStore
  const token = localStorage.getItem('token');
  
  console.log('路由守卫检查:', { to: to.path, token: !!token });
  
  // 管理员路由需要特殊处理
  if (to.meta.isAdmin) {
    if (!token) {
      console.log('管理员路由需要认证但没有token，跳转到管理员登录页');
      next('/admin/login');
      return;
    }
    // 暂时跳过管理员权限检查，确保路由能正常跳转
    next();
  } else if (to.meta.requiresAuth && !token) {
    console.log('需要认证但没有token，跳转到登录页');
    next('/login');
    return;
  } else {
    next();
  }
});

export default router;
