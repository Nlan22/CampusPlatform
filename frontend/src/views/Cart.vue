<template>
  <div class="cart-container">
    <a-card :title="'购物车'" :bordered="false" class="cart-card">
      <template v-if="cartItems.length > 0">
        <a-table
          :columns="columns"
          :data-source="cartItems"
          :pagination="false"
          :row-key="record => record.id"
          :bordered="false"
          class="cart-table"
        >
          <template #headerCell="{ column }">
            <template v-if="column.key === 'selection'">
              <a-checkbox v-model:checked="selectAll" @change="handleSelectAllChange" />
              <span style="margin-left: 8px;">全选</span>
            </template>
          </template>
          <template #bodyCell="{ column, record, index }">
            <template v-if="column.key === 'selection'">
              <a-checkbox :checked="selectedItems.includes(record.id)" @change="(e) => handleItemSelect(e, record.id)" />
            </template>
            <template v-else-if="column.key === 'name'">
              <div class="item-name">
                <img :src="record.images?.[0]?.url || 'https://via.placeholder.com/100'" :alt="record.title" class="item-image" />
                <div class="item-info">
                  <div class="item-title">{{ record.title }}</div>

                </div>
              </div>
            </template>
            <template v-else-if="column.key === 'price'">
              <span class="item-price">¥{{ record.price.toFixed(2) }}</span>
            </template>
            <template v-else-if="column.key === 'quantity'">
              <a-input-number
                v-model:value="record.quantity"
                :min="1"
                :max="99"
                @change="handleQuantityChange(record)"
                size="small"
              />
            </template>
            <template v-else-if="column.key === 'subtotal'">
              <span class="subtotal">¥{{ (record.price * record.quantity).toFixed(2) }}</span>
            </template>
            <template v-else-if="column.key === 'action'">
              <a-button danger size="small" @click="removeFromCart(record.id)" type="text">
                删除
              </a-button>
            </template>
          </template>
        </a-table>
        <div class="cart-footer">
          <div class="footer-left">
            <a-button @click="goHome">继续购物</a-button>
            <a-button danger type="text" @click="deleteSelected">删除选中商品</a-button>
          </div>
          <div class="footer-right">
            <div class="total-info">
              <span class="total-label">已选商品 {{ selectedCount }} 件</span>
              <div class="total-price">
                <span>合计：</span>
                <span class="total-amount">¥{{ selectedTotal.toFixed(2) }}</span>
              </div>
            </div>
            <a-button type="primary" size="large" @click="checkout">去结算</a-button>
          </div>
        </div>
      </template>
      <template v-else>
        <div class="empty-cart">
          <a-empty description="购物车还是空的，快去选购吧！" />
          <a-button type="primary" @click="goHome" style="margin-top: 20px;">去首页购物</a-button>
        </div>
      </template>
    </a-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import api from '../api';
import { useUserStore } from '../stores/user';

const router = useRouter();
const userStore = useUserStore();
const cartItems = ref([]);
const loading = ref(false);

// 选中的商品ID列表
const selectedItems = ref([]);

// 全选状态
const selectAll = ref(false);

const columns = [
  {
    title: '',
    key: 'selection',
    width: 60,
    align: 'center'
  },
  {
    title: '商品信息',
    dataIndex: 'title',
    key: 'name',
    width: 300
  },
  {
    title: '单价',
    dataIndex: 'price',
    key: 'price',
    width: 100,
    align: 'center'
  },
  {
    title: '数量',
    dataIndex: 'quantity',
    key: 'quantity',
    width: 120,
    align: 'center'
  },
  {
    title: '小计',
    dataIndex: 'subtotal',
    key: 'subtotal',
    width: 120,
    align: 'center'
  },
  {
    title: '操作',
    key: 'action',
    width: 100,
    align: 'center'
  }
];

// 计算已选商品数量
const selectedCount = computed(() => {
  return selectedItems.value.length;
});

// 计算已选商品总价
const selectedTotal = computed(() => {
  return cartItems.value
    .filter(item => selectedItems.value.includes(item.id))
    .reduce((sum, item) => sum + (item.price * item.quantity), 0);
});

// 所有商品总价（用于全选时）
const totalAmount = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + (item.price * item.quantity), 0);
});

// 处理全选变化
const handleSelectAllChange = (e) => {
  selectAll.value = e.target.checked;
  if (selectAll.value) {
    // 全选：将所有商品ID添加到选中列表
    selectedItems.value = cartItems.value.map(item => item.id);
  } else {
    // 取消全选：清空选中列表
    selectedItems.value = [];
  }
};

// 处理单个商品选择
const handleItemSelect = (e, id) => {
  if (e.target.checked) {
    // 添加到选中列表
    selectedItems.value.push(id);
  } else {
    // 从选中列表移除
    selectedItems.value = selectedItems.value.filter(itemId => itemId !== id);
  }
  // 更新全选状态
  selectAll.value = selectedItems.value.length === cartItems.value.length;
};

// 加载购物车数据
const loadCartItems = async () => {
  if (!userStore.token) {
    message.warning('请先登录');
    router.push('/login');
    return;
  }
  
  loading.value = true;
  try {
    const res = await api.get('/cart');
    cartItems.value = res.map(item => ({
      ...item,
      id: item.itemId,
      title: item.item?.title || '',
      price: item.item?.price || 0,
      images: item.item?.images || []
    }));
  } catch (e) {
    message.error('加载购物车数据失败: ' + e.message);
  } finally {
    loading.value = false;
  }
};

// 处理数量变化
const handleQuantityChange = async (record) => {
  if (!userStore.token) {
    message.warning('请先登录');
    router.push('/login');
    return;
  }
  
  try {
    await api.put(`/cart/items/${record.id}/quantity`, null, {
      params: { quantity: record.quantity }
    });
    message.success('数量已更新');
  } catch (e) {
    message.error('更新数量失败: ' + e.message);
  }
};

// 删除单个商品
const removeFromCart = async (id) => {
  if (!userStore.token) {
    message.warning('请先登录');
    router.push('/login');
    return;
  }
  
  try {
    await api.delete(`/cart/items/${id}`);
    cartItems.value = cartItems.value.filter(item => item.id !== id);
    // 从选中列表中移除
    selectedItems.value = selectedItems.value.filter(itemId => itemId !== id);
    // 更新全选状态
    selectAll.value = selectedItems.value.length === cartItems.value.length;
    message.success('商品已删除');
  } catch (e) {
    message.error('删除商品失败: ' + e.message);
  }
};

// 删除选中商品
const deleteSelected = async () => {
  if (selectedItems.value.length === 0) {
    message.warning('请先选择要删除的商品');
    return;
  }
  
  if (!userStore.token) {
    message.warning('请先登录');
    router.push('/login');
    return;
  }
  
  try {
    // 批量删除选中商品
    for (const id of selectedItems.value) {
      await api.delete(`/cart/items/${id}`);
    }
    cartItems.value = cartItems.value.filter(item => !selectedItems.value.includes(item.id));
    selectedItems.value = [];
    selectAll.value = false;
    message.success('选中商品已删除');
  } catch (e) {
    message.error('删除商品失败: ' + e.message);
  }
};

// 清空购物车
const clearCart = async () => {
  if (!userStore.token) {
    message.warning('请先登录');
    router.push('/login');
    return;
  }
  
  try {
    await api.delete('/cart');
    cartItems.value = [];
    selectedItems.value = [];
    selectAll.value = false;
    message.success('购物车已清空');
  } catch (e) {
    message.error('清空购物车失败: ' + e.message);
  }
};

// 去结算
const checkout = () => {
  if (selectedItems.value.length === 0) {
    message.warning('请先选择要结算的商品');
    return;
  }
  
  if (!userStore.token) {
    message.warning('请先登录');
    router.push('/login');
    return;
  }
  
  // 跳转到订单确认页面
  message.info('结算功能开发中');
};

// 去首页
const goHome = () => {
  router.push('/');
};

onMounted(() => {
  // 从API获取购物车数据
  loadCartItems();
});
</script>

<style scoped>
.cart-container {
  min-height: 100%;
  background-color: #f5f5f5;
  padding: 20px 0;
}

.cart-card {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
  overflow: hidden;
}

.cart-table {
  margin-bottom: 0;
}

.cart-table :deep(.ant-table-thead > tr > th) {
  background-color: #fafafa;
  border-bottom: 1px solid #f0f0f0;
  font-weight: 500;
}

.cart-table :deep(.ant-table-tbody > tr:hover) {
  background-color: #fffbf0;
}

.cart-table :deep(.ant-table-tbody > tr > td) {
  border-bottom: 1px solid #f0f0f0;
  vertical-align: middle;
}

.item-name {
  display: flex;
  align-items: center;
  gap: 16px;
}

.item-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-title {
  font-size: 14px;
  margin-bottom: 8px;
  font-weight: 500;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-meta {
  font-size: 12px;
  color: #999;
}

.item-price {
  font-size: 14px;
  font-weight: 500;
  color: #ff4d4f;
}

.subtotal {
  font-size: 16px;
  font-weight: bold;
  color: #ff4d4f;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding: 16px 24px;
  background-color: #fff;
  border-top: 1px solid #f0f0f0;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.05);
  position: sticky;
  bottom: 0;
  z-index: 10;
}

.footer-left {
  display: flex;
  gap: 16px;
  align-items: center;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.total-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.total-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}

.total-price {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.total-price span:first-child {
  font-size: 14px;
  color: #666;
}

.total-amount {
  font-size: 24px;
  font-weight: bold;
  color: #ff4d4f;
}

.empty-cart {
  text-align: center;
  padding: 60px 0;
  background-color: #fff;
}

.empty-cart :deep(.ant-empty) {
  margin-bottom: 20px;
}
</style>