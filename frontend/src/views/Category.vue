<template>
  <div class="category-container">
    <a-row :gutter="16">
      <!-- 左侧分类列表 -->
      <a-col :span="4" class="category-sidebar">
        <a-list
          :data-source="categories"
          class="category-list"
        >
          <template #renderItem="{ item }">
            <a-list-item
              :class="{ active: selectedCategory === item.id }"
              @click="handleCategoryClick(item)"
            >
              {{ item.name }}
            </a-list-item>
          </template>
        </a-list>
      </a-col>
      <!-- 右侧商品列表 -->
      <a-col :span="20" class="category-content">
        <a-card :title="selectedCategory ? categories.find(c => c.id === selectedCategory).name : '全部商品'" :bordered="false">
          <a-row :gutter="[16, 16]">
            <a-col :span="4" v-for="item in categoryItems" :key="item.id">
              <div class="item-card" @click="goToItemDetail(item.id)">
                <div class="item-image-container">
                  <img :src="item.images?.[0]?.url || 'https://via.placeholder.com/200'" :alt="item.title" class="item-image" />
                </div>
                <div class="item-info">
                  <div class="item-title">{{ truncateText(item.title, 25) }}</div>
                  <div class="item-price">{{ item.price }} 元</div>
                  <div class="item-footer">
                    <div class="seller-info">
                      <a-avatar :src="item.seller?.avatarUrl" size="small" />
                      <span class="seller-name">{{ item.seller?.nickname || '匿名卖家' }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </a-col>
          </a-row>
          <a-pagination
            style="margin-top: 16px; text-align: center"
            :current="page"
            :pageSize="size"
            :total="total"
            @change="handlePageChange"
          />
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import api from '../api';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import { useUserStore } from '../stores/user';

const router = useRouter();
const userStore = useUserStore();
const categories = ref([]);
const categoryItems = ref([]);
const selectedCategory = ref(null);
const page = ref(1);
const size = ref(24); // 每页24个商品，每行6个
const total = ref(0);

const loadCategories = async () => {
  try {
    const res = await api.get('/categories');
    // 确保即使数据为空，也能正确处理
    console.log('加载分类成功:', res);
    categories.value = res || [];
    if (categories.value.length > 0) {
      selectedCategory.value = categories.value[0].id;
      loadItems();
    }
  } catch (e) {
    message.error('加载分类失败');
    // 发生错误时，设置为空数组，避免页面显示错误
    categories.value = [];
  }
};

const loadItems = async () => {
  if (!selectedCategory.value) return;
  try {
    const res = await api.get('/items', {
      params: {
        categoryId: selectedCategory.value,
        page: page.value,
        size: size.value
      }
    });
    // 确保即使数据为空，也能正确处理
    console.log('加载分类商品成功:', res);
    categoryItems.value = res?.records || [];
    total.value = res?.total || 0;
  } catch (e) {
    message.error('加载商品失败');
    // 发生错误时，设置为空数据，避免页面显示错误
    categoryItems.value = [];
    total.value = 0;
  }
};



const handleCategoryClick = (category) => {
  selectedCategory.value = category.id;
  page.value = 1;
  loadItems();
};

const goToItemDetail = (id) => {
  router.push(`/items/${id}`);
};

const handlePageChange = (p) => {
  page.value = p;
  loadItems();
};

// 文本截断函数
const truncateText = (text, maxLength) => {
  if (!text) return '';
  if (text.length <= maxLength) return text;
  return text.substring(0, maxLength) + '...';
};

onMounted(() => {
  loadCategories();
});
</script>

<style scoped>
.category-container {
  min-height: 100%;
}

.category-sidebar {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
}

.category-list {
  border-right: 1px solid #f0f0f0;
}

.category-list :deep(.ant-list-item) {
  cursor: pointer;
  transition: all 0.3s;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.category-list :deep(.ant-list-item:last-child) {
  border-bottom: none;
}

.category-list :deep(.ant-list-item:hover) {
  background-color: #fafafa;
}

.category-list :deep(.ant-list-item.active) {
  background-color: #fff1f0;
  border-right: 3px solid #ff4d4f;
  font-weight: 500;
  color: #ff4d4f;
}

.category-content {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
  overflow: hidden;
}

.category-content :deep(.ant-card) {
  border: none;
  box-shadow: none;
}

.category-content :deep(.ant-card-head) {
  border-bottom: 1px solid #f0f0f0;
  background-color: #fafafa;
}

/* 商品卡片样式，与首页保持一致 */
.item-card {
  border: 1px solid transparent;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
  background-color: #fff;
  /* 宽高比约为1.5:1 */
  aspect-ratio: 1.5 / 1;
}

.item-card:hover {
  border-color: #e8e8e8;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.item-image-container {
  /* 图片高度占卡片的三分之二 */
  height: 66.67%;
  overflow: hidden;
  background-color: #fafafa;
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

.item-info {
  padding: 12px;
  height: 33.33%;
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
  color: #999;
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
</style>