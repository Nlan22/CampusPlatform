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
          <div style="font-size: 16px; font-weight: 600; color: #333;">商品审核</div>
          <div style="display: flex; align-items: center; gap: 16px;">
            <span style="color: #666;">欢迎，管理员</span>
          </div>
        </div>
      </a-layout-header>
      
      <!-- 内容区 -->
      <a-layout-content :style="{ padding: '24px', backgroundColor: '#f0f2f5' }">
        <a-card style="margin-bottom: 20px;">
          <a-table
            :columns="columns"
            :data-source="products"
            :pagination="{ pageSize: 10 }"
            :loading="loading"
            row-key="id"
          >
            <template #bodyCell="{ column, record }">
              <template v-if="column.key === 'image'">
                <div style="width: 80px; height: 80px; overflow: hidden; display: flex; align-items: center; justify-content: center;">
                  <a-image :src="record.images?.[0]?.url || 'https://via.placeholder.com/100'" style="max-width: 100%; max-height: 100%; object-fit: cover;" />
                </div>
              </template>
              <template v-else-if="column.key === 'status'">
                <a-tag :color="record.status === 'PENDING' ? 'orange' : record.status === 'APPROVED' ? 'green' : 'red'">
                  {{ record.status === 'PENDING' ? '待审核' : record.status === 'APPROVED' ? '已通过' : '已拒绝' }}
                </a-tag>
              </template>
              <template v-else-if="column.key === 'actions'">
                <a-button type="primary" size="small" @click="handleApprove(record)" style="margin-right: 8px; backgroundColor: '#00b386'; borderColor: '#00b386'">
                  通过
                </a-button>
                <a-button danger size="small" @click="handleReject(record)">
                  拒绝
                </a-button>
              </template>
            </template>
          </a-table>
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

const products = ref([]);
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

const columns = [
  { title: '商品ID', dataIndex: 'id', key: 'id' },
  { 
    title: '商品名称', 
    dataIndex: 'title', 
    key: 'title',
    customCell: (_, record) => {
      return {
        props: {
          title: record.description || '暂无描述'
        }
      };
    }
  },
  { title: '商品图片', key: 'image' },
  { title: '价格', dataIndex: 'price', key: 'price' },
  { title: '卖家', dataIndex: 'sellerName', key: 'sellerName' },
  { title: '状态', dataIndex: 'status', key: 'status' },
  { title: '提交时间', dataIndex: 'createdAt', key: 'createdAt' },
  { title: '操作', key: 'actions' }
];

const fetchProducts = async () => {
  loading.value = true;
  try {
    // 同样依赖响应拦截器解包Result
    const res = await $http.get('/admin/products/pending', {
      params: { page: 1, size: 100 }
    });
    // 后端返回的是Page对象，需要取records属性
    products.value = res.records || [];
  } catch (error) {
    console.error('获取商品审核列表失败:', error);
    message.error(error?.message || '获取商品审核列表失败');
    products.value = [];
  } finally {
    loading.value = false;
  }
};

const handleApprove = async (record) => {
  loading.value = true;
  try {
    await $http.put(`/admin/products/${record.id}/approve`);
    message.success('审核通过');
    await fetchProducts();
  } catch (error) {
    console.error('审核通过失败:', error);
    message.error(error?.message || '审核失败');
  } finally {
    loading.value = false;
  }
};

const handleReject = async (record) => {
  loading.value = true;
  try {
    await $http.put(`/admin/products/${record.id}/reject`);
    message.success('审核拒绝');
    await fetchProducts();
  } catch (error) {
    console.error('审核拒绝失败:', error);
    message.error(error?.message || '审核失败');
  } finally {
    loading.value = false;
  }
};

const handleRowClick = (record) => {
  return {
    onClick: (event) => {
      console.log('Row clicked:', record);
      // 检查点击目标是否在操作按钮区域
      const target = event.target;
      console.log('Click target:', target);
      if (target.closest('.ant-btn')) {
        console.log('Clicked on button, skipping navigation');
        return; // 如果点击的是按钮，不执行跳转
      }
      // 打开新窗口显示商品详情
      console.log('Navigating to:', `/items/${record.id}`);
      window.open(`/items/${record.id}`, '_blank');
    }
  };
};

onMounted(() => {
  fetchProducts();
});
</script>

<style scoped>
:deep(.ant-menu-item-selected) {
  background-color: rgba(255, 255, 255, 0.2) !important;
}

:deep(.ant-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.1) !important;
}
</style>