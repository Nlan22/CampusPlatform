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
          <div style="font-size: 16px; font-weight: 600; color: #333;">操作日志管理</div>
          <div style="display: flex; align-items: center; gap: 16px;">
            <span style="color: #666;">欢迎，管理员</span>
          </div>
        </div>
      </a-layout-header>
      
      <!-- 内容区 -->
      <a-layout-content :style="{ padding: '24px', backgroundColor: '#f0f2f5' }">
        <a-card>
          <a-table
            :columns="columns"
            :data-source="logs.data"
            :pagination="pagination"
            :loading="loading"
            row-key="id"
          >
            <template #bodyCell="{ column, record }">
              <template v-if="column.key === 'createdAt'">
                {{ formatDate(record.createdAt) }}
              </template>
              <template v-else-if="column.key === 'details'">
                <a-tooltip :title="record.details">
                  <div class="log-details">{{ record.details }}</div>
                </a-tooltip>
              </template>
            </template>
          </a-table>
        </a-card>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { message } from 'ant-design-vue';
import { useUserStore } from '../../stores/user';
import { $http } from '../../api';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const logs = ref({ data: [], total: 0 });
const loading = ref(false);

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

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  onChange: (page, pageSize) => {
    pagination.current = page;
    pagination.pageSize = pageSize;
    fetchLogs();
  }
});

const columns = [
  {
    title: '操作时间',
    dataIndex: 'createdAt',
    key: 'createdAt',
    width: 180
  },
  {
    title: '操作人',
    dataIndex: 'operator',
    key: 'operator',
    width: 120
  },
  {
    title: '操作类型',
    dataIndex: 'operation',
    key: 'operation',
    width: 120
  },
  {
    title: '操作目标',
    dataIndex: 'target',
    key: 'target',
    width: 120
  },
  {
    title: '操作详情',
    dataIndex: 'details',
    key: 'details'
  },
  {
    title: '日志ID',
    dataIndex: 'id',
    key: 'id',
    width: 100
  }
];

const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  });
};

const fetchLogs = async () => {
  loading.value = true;
  try {
    // 后端返回 Page<OperationLog>，拦截器已解包Result
    const res = await $http.get('/admin/logs', {
      params: {
        page: pagination.current,
        size: pagination.pageSize
      }
    });
    logs.value.data = res.records || [];
    logs.value.total = res.total || 0;
    pagination.total = res.total || 0;
  } catch (error) {
    message.error(error?.message || '获取日志失败');
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchLogs();
});
</script>

<style scoped>
.log-details {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 300px;
}

:deep(.ant-menu-item-selected) {
  background-color: rgba(255, 255, 255, 0.2) !important;
}

:deep(.ant-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.1) !important;
}
</style>