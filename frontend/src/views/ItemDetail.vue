<template>
  <div>
    <a-spin :spinning="loading">
      <a-alert v-if="error" message="加载失败" description="请稍后重试" type="error" show-icon style="margin-bottom: 16px" />
      <a-card v-else-if="item" class="item-detail-card">
        <a-row :gutter="[16, 16]">
          <!-- 商品图片 -->
          <a-col :span="12">
            <a-image-preview-group>
              <div class="image-preview">
                <a-image
                  v-for="(img, index) in item.images || []"
                  :key="img.id || img.url"
                  :src="img.url"
                  class="main-image"
                  v-show="index === 0"
                />
                <img v-if="!item.images || item.images.length === 0" :src="'https://via.placeholder.com/400'" :alt="item.title" class="main-image" />
              </div>
            </a-image-preview-group>
          </a-col>
          <!-- 商品信息 -->
          <a-col :span="12">
            <div class="item-info">
              <h1 class="item-title">{{ item.title }}</h1>
              <div class="item-price">{{ item.price }} 元</div>
              <div class="item-meta">

                <div class="meta-item">
                  <span class="meta-label">成色：</span>
                  <span class="meta-value">{{ item.conditionLevel || '未填写' }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label">发布时间：</span>
                  <span class="meta-value">{{ item.createdAt || '未知' }}</span>
                </div>
              </div>
              <div class="seller-info">
                <a-avatar :src="item.seller?.avatar" size="large" />
                <div class="seller-details">
                  <div class="seller-name">{{ item.seller?.nickname || '匿名卖家' }}</div>
                </div>
                <a-button type="primary" @click="startChat" :loading="chatLoading" size="large">
                  发起聊天
                </a-button>
              </div>
              <div class="action-buttons">
                <a-button type="default" size="large" @click="addToCart">
                  <ShoppingCartOutlined /> 加入购物车
                </a-button>
              </div>
            </div>
          </a-col>
          <!-- 商品描述 -->
          <a-col :span="24">
            <div class="item-description">
              <h3>商品描述</h3>
              <div class="description-content">{{ item.description || '暂无描述' }}</div>
            </div>
          </a-col>
        </a-row>
      </a-card>
      <div v-else-if="!loading" class="empty">商品不存在</div>
    </a-spin>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import api from '../api';
import { message } from 'ant-design-vue';
import { useUserStore } from '../stores/user';
import { ShoppingCartOutlined } from '@ant-design/icons-vue';

const route = useRoute();
const router = useRouter();
const store = useUserStore();
const item = ref(null);
const loading = ref(false);
const chatLoading = ref(false);
const error = ref(false);

const load = async () => {
  loading.value = true;
  error.value = false;
  try {
    const res = await api.get(`/items/${route.params.id}`);
    item.value = res;
  } catch (e) {
    error.value = true;
    message.error('加载商品详情失败: ' + e.message);
  } finally {
    loading.value = false;
  }
};



const addToCart = async () => {
  if (!store.token) {
    message.warning('请先登录');
    router.push('/login');
    return;
  }
  try {
    await api.post(`/cart/items/${route.params.id}`);
    message.success('商品已加入购物车');
  } catch (e) {
    message.error('加入购物车失败: ' + e.message);
  }
};

const startChat = async () => {
  if (!store.token) {
    message.warning('请先登录');
    router.push('/login');
    return;
  }
  if (!item.value.seller || !item.value.seller.id) {
    message.error('卖家信息不完整，无法发起聊天');
    return;
  }
  // 检查是否是自己的商品，不允许与自己聊天
  try {
    const profileRes = await api.get('/auth/me');
    if (profileRes.id === item.value.seller.id) {
      message.warning('不能与自己发起聊天');
      return;
    }
  } catch (e) {
    message.error('获取用户信息失败: ' + e.message);
    return;
  }
  chatLoading.value = true;
  try {
    const res = await api.post('/chat/sessions', {}, { params: { peerId: item.value.seller.id } });
    router.push('/chat');
  } catch (e) {
    message.error('创建聊天会话失败: ' + e.message);
  } finally {
    chatLoading.value = false;
  }
};

onMounted(load);
</script>

<style scoped>
.item-detail-card {
  padding: 24px;
}

.image-preview {
  margin-bottom: 16px;
  border: 1px solid #f0f0f0;
  border-radius: 4px;
  padding: 16px;
  text-align: center;
  background-color: #fafafa;
}

.main-image {
  max-width: 100%;
  max-height: 400px;
  object-fit: contain;
}

.thumbnail-list {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding: 8px 0;
}

.thumbnail {
  cursor: pointer;
  border: 2px solid transparent;
  border-radius: 4px;
  transition: all 0.3s;
}

.thumbnail:hover, .thumbnail.active {
  border-color: #1890ff;
}

.item-info {
  padding: 0 16px;
}

.item-title {
  font-size: 24px;
  margin-bottom: 16px;
  line-height: 1.4;
}

.item-price {
  font-size: 32px;
  color: #f5222d;
  margin-bottom: 24px;
  font-weight: bold;
}

.item-meta {
  background-color: #fafafa;
  padding: 16px;
  border-radius: 4px;
  margin-bottom: 24px;
}

.meta-item {
  margin-bottom: 8px;
}

.meta-label {
  color: #999;
  margin-right: 8px;
}

.seller-info {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px;
  border: 1px solid #f0f0f0;
  border-radius: 4px;
  gap: 16px;
}

.seller-details {
  flex: 1;
}

.seller-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 4px;
}

.seller-campus {
  color: #999;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.item-description {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}

.item-description h3 {
  margin-bottom: 16px;
  font-size: 20px;
}

.description-content {
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.empty {
  text-align: center;
  padding: 40px 0;
  color: #999;
}
</style>
