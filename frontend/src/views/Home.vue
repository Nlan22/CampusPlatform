<template>
    <div class="home-container">
      <a-spin :spinning="loading">
        <a-alert v-if="error" message="加载失败" description="请稍后重试" type="error" show-icon style="margin-bottom: 16px" />
        

        

        
        <!-- 商品列表 -->
        <div class="items-section">
          <h3 class="section-title">{{ isMyItems ? '我的发布' : '全部商品' }}</h3>
          <div class="action-buttons" v-if="isMyItems" style="margin-bottom: 16px">
            <a-button type="primary" @click="goToPublish">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="12" y1="5" x2="12" y2="19"></line>
                <line x1="5" y1="12" x2="19" y2="12"></line>
              </svg>
              发布新商品
            </a-button>
          </div>
          <a-row :gutter="[16, 16]" v-if="items.length > 0">
            <a-col :span="4" v-for="item in items" :key="item.id">
              <div class="item-card" @click="goToDetail(item.id)">
                <div class="item-image-container">
                  <img :src="item.images?.[0]?.url || 'https://via.placeholder.com/200'" :alt="item.title" class="item-image" />
                  <div v-if="isMyItems" class="status-tag" :class="item.status">
                    {{ getStatusText(item.status) }}
                  </div>
                </div>
                <div class="item-info">
                  <div class="item-title">{{ truncateText(item.title, 25) }}</div>
                  <div class="item-price">{{ item.price }} 元</div>
                  <div class="item-footer">
                    <div class="seller-info" v-if="!isMyItems">
                      <a-avatar :src="item.seller?.avatar || 'https://via.placeholder.com/32'" size="small" />
                      <span class="seller-name">{{ item.seller?.nickname || '匿名卖家' }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </a-col>
          </a-row>
          <div v-else-if="!loading" class="empty">
            <a-empty :description="isMyItems ? '您还没有发布商品' : '暂无商品'" />
            <a-button v-if="isMyItems" type="primary" @click="goToPublish" style="margin-top: 16px">
              去发布商品
            </a-button>
          </div>
        </div>
      </a-spin>
      
      <a-pagination
        style="margin-top: 16px; text-align: center"
        :current="page"
        :pageSize="size"
        :total="total"
        @change="onChange"
        @showSizeChange="onShowSizeChange"
      />
    </div>
  </template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import api from '../api';
import { useRouter, useRoute } from 'vue-router';
import { message } from 'ant-design-vue';
import { useUserStore } from '../stores/user';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();
const items = ref([]);
const categories = ref([]);
const page = ref(1);
const size = ref(24); // 每页24个商品，每行6个
const total = ref(0);
const loading = ref(false);
const error = ref(false);
const keyword = ref('');
const categoryId = ref('');
const sortBy = ref('createdAt');

// 检查是否为"我的发布"页面
const isMyItems = computed(() => route.query.type === 'my');

const load = async () => {
  loading.value = true;
  error.value = false;
  try {
    // 构造查询参数，避免将空字符串传给后端的 Long 类型参数
    const params = {
      page: page.value,
      size: size.value,
      sortBy: sortBy.value,
    };
    if (keyword.value) {
      params.keyword = keyword.value;
    }
    if (categoryId.value) {
      params.categoryId = categoryId.value;
    }
    
    // 如果是"我的发布"页面，添加sellerId参数
    if (isMyItems.value && userStore.profile) {
      params.sellerId = userStore.profile.id;
    }

    const res = await api.get('/items', { 
      params 
    });
    // 确保即使数据为空，也能正确处理
    console.log('加载商品列表成功:', res);
    items.value = res?.records || [];
    total.value = res?.total || 0;
  } catch (e) {
    error.value = true;
    message.error('加载商品列表失败: ' + e.message);
    // 发生错误时，设置为空数据，避免页面显示错误
    items.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
};



const loadCategories = async () => {
  try {
    console.log('开始加载分类数据');
    const res = await api.get('/categories');
    console.log('分类数据加载成功:', res);
    // 确保即使数据为空，也能正确处理
    categories.value = res || [];
  } catch (e) {
    console.error('加载分类列表失败:', e);
    // 即使发生错误，也将categories设置为空数组，避免页面显示错误
    categories.value = [];
  }
};

const onChange = (p) => {
  page.value = p;
  load();
};

const onShowSizeChange = (current, pageSize) => {
  page.value = 1;
  size.value = pageSize;
  load();
};

const search = () => {
  page.value = 1;
  load();
};

const goToDetail = (id) => {
  router.push(`/items/${id}`);
};

// 跳转到发布商品页面
const goToPublish = () => {
  router.push('/publish');
};

// 获取商品状态的中文文本
const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已驳回',
    'OFFLINE': '已下架',
    'SOLD': '已售出'
  };
  return statusMap[status] || status;
};

// 文本截断函数
const truncateText = (text, maxLength) => {
  if (!text) return '';
  if (text.length <= maxLength) return text;
  return text.substring(0, maxLength) + '...';
};

onMounted(() => {
  // 检查URL参数中的搜索关键词
  const urlKeyword = route.query.keyword;
  if (urlKeyword) {
    keyword.value = urlKeyword;
  }
  load();
  loadCategories();
});

// 监听路由变化，处理搜索参数
watch(
  () => route.query.keyword,
  (newKeyword) => {
    if (newKeyword) {
      keyword.value = newKeyword;
      page.value = 1;
      load();
    }
  }
);
</script>

<style scoped>
.home-container {
  max-width: 1600px;
  margin: 0 auto;
  padding: 0 20px;
}

/* 筛选区域 */
.filter-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px;
  background-color: #f9fafb;
  border-radius: 8px;
}

.search-box {
  flex: 1;
}

.filter-options {
  display: flex;
  align-items: center;
}

/* 热门商品和商品列表区域 */
.hot-section,
.items-section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #374151;
  border-left: 4px solid #3b82f6;
  padding-left: 12px;
}

/* 商品卡片 */
.item-card {
  border: 1px solid transparent;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
  background-color: #fff;
  width: 252px;
  height: 412px;
  margin: 0 auto;
  position: relative;
}

.item-card:hover {
  border-color: #e8e8e8;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.item-image-container {
  height: 280px;
  overflow: hidden;
  background-color: #fafafa;
  position: relative;
}

.item-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.item-card:hover .item-image {
  transform: scale(1.05);
}

/* 热门标签 */
.hot-tag {
  position: absolute;
  top: 8px;
  right: 8px;
  background-color: #f5222d;
  color: white;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  z-index: 1;
}

.item-info {
  padding: 12px;
  height: 132px;
  display: flex;
  flex-direction: column;
}

.item-title {
  font-size: 14px;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
  max-width: 100%;
  color: #374151;
}

.item-price {
  font-size: 16px;
  color: #f5222d;
  margin-bottom: 8px;
  font-weight: bold;
  flex-shrink: 0;
}

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #9ca3af;
  margin-top: auto;
}

.seller-info {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
}

.seller-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 80px;
}

.campus-info {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 80px;
  margin-left: auto;
}

.empty {
  text-align: center;
  padding: 40px 0;
  background-color: #f9fafb;
  border-radius: 8px;
  margin-top: 16px;
}

/* 商品状态标签 */
.status-tag {
  position: absolute;
  top: 8px;
  right: 8px;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  z-index: 1;
  color: white;
}

.status-tag.PENDING {
  background-color: #faad14;
}

.status-tag.APPROVED {
  background-color: #52c41a;
}

.status-tag.REJECTED {
  background-color: #f5222d;
}

.status-tag.OFFLINE {
  background-color: #999;
}

.status-tag.SOLD {
  background-color: #1890ff;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .filter-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .search-box {
    width: 100%;
  }
  
  .filter-options {
    width: 100%;
    justify-content: space-between;
  }
}

@media (max-width: 768px) {
  .home-container {
    padding: 0 10px;
  }
  
  .item-card {
    width: 100%;
    height: auto;
  }
  
  .item-image-container {
    height: 200px;
  }
  
  .item-info {
    height: auto;
    min-height: 120px;
  }
}
</style>
