<template>
  <a-layout style="min-height: 100vh; background-color: #f0f2f5">
    <!-- 侧边栏 -->
    <a-layout-sider width="200" :style="{ backgroundColor: '#00b386' }">
      <div class="logo" :style="{ color: '#fff', fontSize: '18px', fontWeight: '600', padding: '20px', textAlign: 'center' }">
        管理员平台
      </div>
      <a-menu
        mode="inline"
        :theme="'dark'"
        :selectedKeys="[currentKey]"
        :style="{ backgroundColor: '#00b386', borderRight: 'none' }"
      >
        <a-menu-item key="dashboard" @click="go('/admin/dashboard')">
          <template #icon>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
              <line x1="3" y1="9" x2="21" y2="9"></line>
              <line x1="9" y1="21" x2="9" y2="9"></line>
            </svg>
          </template>
          数据总览
        </a-menu-item>

        <a-menu-item key="approval" @click="go('/admin/approval')">
          <template #icon>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2"></path>
              <rect x="8" y="2" width="8" height="4" rx="1" ry="1"></rect>
            </svg>
          </template>
          商品审核
        </a-menu-item>
        <a-menu-item key="logs" @click="go('/admin/logs')">
          <template #icon>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
              <polyline points="14 2 14 8 20 8"></polyline>
              <line x1="16" y1="13" x2="8" y2="13"></line>
              <line x1="16" y1="17" x2="8" y2="17"></line>
              <polyline points="10 9 9 9 8 9"></polyline>
            </svg>
          </template>
          操作日志
        </a-menu-item>
        <a-menu-item key="logout" @click="handleLogout">
          <template #icon>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
              <polyline points="16 17 21 12 16 7"></polyline>
              <line x1="21" y1="12" x2="9" y2="12"></line>
            </svg>
          </template>
          退出登录
        </a-menu-item>
      </a-menu>
    </a-layout-sider>
    
    <!-- 主内容区 -->
    <a-layout>
      <!-- 顶部导航 -->
      <a-layout-header :style="{ backgroundColor: '#fff', boxShadow: '0 2px 8px rgba(0, 0, 0, 0.09)' }">
        <div style="display: flex; justify-content: space-between; align-items: center; height: 64px;">
          <div style="font-size: 16px; font-weight: 600; color: #333;">数据总览</div>
          <div style="display: flex; align-items: center; gap: 16px;">
            <span style="color: #666;">欢迎，管理员</span>
          </div>
        </div>
      </a-layout-header>
      
      <!-- 内容区 -->
      <a-layout-content :style="{ padding: '24px', backgroundColor: '#f0f2f5' }">
        <!-- 统计卡片 -->
        <div class="stats-cards">
          <a-card hoverable style="width: 240px; margin-right: 20px; margin-bottom: 20px;">
            <div class="stat-item">
              <div class="stat-number">{{ totalItems }}</div>
              <div class="stat-label">商品总数</div>
            </div>
          </a-card>
          <a-card hoverable style="width: 240px; margin-right: 20px; margin-bottom: 20px;">
            <div class="stat-item">
              <div class="stat-number">{{ pendingItems }}</div>
              <div class="stat-label">待审核商品</div>
            </div>
          </a-card>

          <a-card hoverable style="width: 240px; margin-bottom: 20px;">
            <div class="stat-item">
              <div class="stat-number">{{ totalUsers }}</div>
              <div class="stat-label">注册用户</div>
            </div>
          </a-card>
        </div>
        
        <!-- 图表区域 -->
        <div class="charts-container">
          <a-card title="商品分类分布" style="margin-right: 20px; margin-bottom: 20px; flex: 1;">
            <div style="height: 300px; display: flex; align-items: center; justify-content: center;">
              <!-- 这里可以集成ECharts或其他图表库 -->
              <div>图表区域</div>
            </div>
          </a-card>
          <a-card title="商品审核趋势" style="margin-bottom: 20px; flex: 1;">
            <div style="height: 300px; display: flex; align-items: center; justify-content: center;">
              <!-- 这里可以集成ECharts或其他图表库 -->
              <div>图表区域</div>
            </div>
          </a-card>
        </div>
        
        <!-- 最近活动 -->
        <a-card title="最近活动" style="margin-bottom: 20px;">
          <a-timeline>
            <a-timeline-item v-for="item in recentActivities" :key="item.id">
              {{ item.content }}
              <template #dot>
                <a-avatar style="background-color: #00b386; vertical-align: middle;">
                  {{ item.user.charAt(0) }}
                </a-avatar>
              </template>
            </a-timeline-item>
          </a-timeline>
        </a-card>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { message } from 'ant-design-vue';
import { useUserStore } from '../../stores/user';
import { $http } from '../../api';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const totalItems = ref(0);
const pendingItems = ref(0);
const totalUsers = ref(0);
const recentActivities = ref([
  { id: 1, user: '管理员', content: '审核通过了商品ID: 123' },
  { id: 2, user: '用户A', content: '上架了新商品' },
  { id: 3, user: '用户B', content: '修改了头像' }
]);

const currentKey = computed(() => {
  const path = route.path;
  if (path.includes('/dashboard')) return 'dashboard';
  if (path.includes('/approval')) return 'approval';
  if (path.includes('/logs')) return 'logs';
  return 'dashboard';
});

const go = (path) => {
  router.push(path);
};

const handleLogout = () => {
  userStore.logout();
  router.push('/admin/login');
  message.success('已退出登录');
};

const fetchDashboardData = async () => {
  try {
    // 后端通过Result.success包装，这里已在拦截器中解包，res即为stats数据对象
    const res = await $http.get('/admin/dashboard/stats');
    totalItems.value = res.totalItems ?? 0;
    pendingItems.value = res.pendingItems ?? 0;
    totalUsers.value = res.totalUsers ?? 0;
  } catch (error) {
    message.error(error?.message || '获取数据失败');
  }
};

onMounted(() => {
  fetchDashboardData();
});
</script>

<style scoped>
.stats-cards {
  display: flex;
  flex-wrap: wrap;
}

.stat-item {
  text-align: center;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #00b386;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.charts-container {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

:deep(.ant-menu-item-selected) {
  background-color: rgba(255, 255, 255, 0.2) !important;
}

:deep(.ant-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.1) !important;
}
</style>