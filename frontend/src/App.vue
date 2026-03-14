<template>
  <!-- 普通用户平台布局 -->
  <a-layout v-if="!isAdminRoute" style="min-height: 100vh; background-color: #f0f2f5">
    <a-layout-header class="header" :style="{ backgroundColor: '#fff', boxShadow: '0 2px 8px rgba(0, 0, 0, 0.09)' }">
      <div class="header-content">
        <!-- 左侧logo -->
        <div class="logo" :style="{ color: '#1890ff', fontWeight: 600, fontSize: '18px' }">校园二手交易平台</div>
        
        <!-- 居中导航区域 -->
        <div class="center-nav">
          <!-- 导航菜单 -->
          <a-menu mode="horizontal" theme="light" :selectedKeys="[active]" class="nav-menu" :style="{ backgroundColor: 'transparent', borderBottom: 'none' }">
            <a-menu-item key="home" @click="go('/')" :style="{ fontSize: '14px', fontWeight: 500 }">首页</a-menu-item>
            <a-menu-item key="category" @click="go('/category')" :style="{ fontSize: '14px', fontWeight: 500 }">分类</a-menu-item>
            <a-menu-item key="cart" @click="go('/cart')" :style="{ fontSize: '14px', fontWeight: 500 }">购物车</a-menu-item>
            <a-menu-item key="chat" @click="go('/chat')" :style="{ fontSize: '14px', fontWeight: 500 }">聊天</a-menu-item>
            <a-menu-item key="me" @click="go('/me')" :style="{ fontSize: '14px', fontWeight: 500 }">我的</a-menu-item>
          </a-menu>
          
          <!-- 搜索框 -->
          <div class="search-container">
            <a-input-search
              placeholder="搜索商品"
              @search="handleSearch"
              style="width: 320px"
              enter-button
              :style="{ borderRadius: '20px' }"
            />
          </div>
        </div>
        
        <!-- 右侧用户信息 -->
        <div class="user-info">
          <template v-if="userStore.token">
            <a-button type="primary" @click="go('/publish')" :style="{ marginRight: '16px', borderRadius: '20px', paddingLeft: '20px', paddingRight: '20px' }">我要发布</a-button>
            <div style="position: relative; margin-right: 16px;">
              <a-avatar :src="userStore.profile?.avatar || 'https://via.placeholder.com/32'" size="small" :style="{ cursor: 'pointer' }" @click="go('/me')" />
            </div>
            <a-button @click="userStore.logout(); go('/')" :style="{ marginRight: '8px' }">登出</a-button>
          </template>
          <template v-else>
            <a-button @click="go('/login')" :style="{ marginRight: '8px' }">登录</a-button>
            <a-button type="primary" @click="go('/login?tab=register')" :style="{ borderRadius: '20px', paddingLeft: '20px', paddingRight: '20px' }">注册</a-button>
          </template>
        </div>
      </div>
    </a-layout-header>
    <a-layout-content :style="{ padding: '24px', backgroundColor: '#f0f2f5', minHeight: 'calc(100vh - 64px)' }">
      <div :style="{ backgroundColor: '#fff', borderRadius: '8px', padding: '24px', boxShadow: '0 2px 8px rgba(0, 0, 0, 0.09)' }">
        <router-view />
      </div>
    </a-layout-content>
  </a-layout>
  
  <!-- 管理员平台布局 -->
  <div v-else class="admin-layout" :style="{ minHeight: '100vh', backgroundColor: '#f0f2f5' }">
    <router-view />
  </div>
</template>

<script setup>
import { computed, onMounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useUserStore } from './stores/user';
import api from './api';

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const active = computed(() => route.meta.menu || 'home');
const isAdminRoute = computed(() => route.path.startsWith('/admin'));
const go = (path) => {
  console.log('导航到:', path);
  router.push(path);
};

const handleSearch = (value) => {
  if (value) {
    router.push({ path: '/', query: { keyword: value } });
  }
};



// 检查登录状态并获取用户信息
const checkLoginStatus = async () => {
  if (userStore.token && !userStore.profile) {
    try {
      // 接口已在响应拦截器中做了Result解包，这里直接拿到用户对象
      const profileRes = await api.get('/auth/me');
      userStore.setProfile(profileRes);
    } catch (e) {
      console.error('获取用户信息失败:', e);
      // 如果获取失败，清除token，避免前端状态与后端不一致
      userStore.logout();
    }
  }
};

// 组件挂载时检查登录状态
onMounted(async () => {
  await checkLoginStatus();
});
</script>

<style scoped>
.header {
  padding: 0 50px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  height: 64px;
}

.logo {
  color: #fff;
  font-weight: 600;
  margin-right: 24px;
  font-size: 18px;
  display: flex;
  align-items: center;
}

.center-nav {
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 1;
  gap: 24px;
}

.nav-menu {
  display: flex;
  justify-content: center;
  background: transparent;
  align-items: center;
}

.search-container {
  margin: 0;
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>
