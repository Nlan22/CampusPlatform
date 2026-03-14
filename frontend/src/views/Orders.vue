<template>
  <a-card title="我的订单" class="orders-container">
    <a-spin :spinning="loading">
      <!-- 订单状态筛选 -->
      <a-tabs v-model:activeKey="activeTab" @change="handleTabChange">
        <a-tab-pane key="all" tab="全部订单" />
        <a-tab-pane key="PENDING" tab="待处理" />
        <a-tab-pane key="COMPLETED" tab="已完成" />
        <a-tab-pane key="CANCELLED" tab="已取消" />
      </a-tabs>
      
      <!-- 订单列表 -->
      <a-table
        :columns="columns"
        :data-source="filteredOrders"
        :pagination="false"
        bordered
        style="margin-top: 16px"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'orderItems'">
            <div class="order-items">
              <div class="order-item" v-for="item in record.orderItems" :key="item.id">
                <img :src="item.images?.[0]?.url || 'https://via.placeholder.com/80'" :alt="item.title" class="item-image" />
                <div class="item-info">
                  <div class="item-title">{{ item.title }}</div>
                  <div class="item-price">
                    <span>{{ item.price }} 元 × {{ item.quantity }}</span>
                  </div>
                </div>
              </div>
            </div>
          </template>
          <template v-else-if="column.key === 'totalAmount'">
            <div class="order-total">
              <div>共 {{ record.orderItems?.length || 0 }} 件商品</div>
              <div class="total-amount">合计：{{ record.totalAmount }} 元</div>
            </div>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">{{ getStatusText(record.status) }}</a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <div class="order-actions">
              <a-button v-if="record.status === 'PENDING'" type="primary" size="small" @click="confirmReceipt(record)">
                确认收货
              </a-button>
              <a-button v-if="record.status === 'PENDING'" danger size="small" @click="cancelOrder(record)">
                取消订单
              </a-button>
              <a-button size="small" @click="viewOrderDetail(record)">
                订单详情
              </a-button>
            </div>
          </template>
        </template>
      </a-table>
      
      <!-- 分页 -->
      <a-pagination
        style="margin-top: 16px; text-align: center"
        :current="page"
        :pageSize="size"
        :total="total"
        @change="handlePageChange"
      />
    </a-spin>
  </a-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import api from '../api';
import { useRouter } from 'vue-router';

const router = useRouter();
const activeTab = ref('all');
const orders = ref([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);
const loading = ref(false);

const columns = [
  {
    title: '订单号',
    dataIndex: 'orderNo',
    key: 'orderNo'
  },
  {
    title: '下单时间',
    dataIndex: 'createdAt',
    key: 'createdAt',
    width: 180
  },
  {
    title: '商品信息',
    dataIndex: 'orderItems',
    key: 'orderItems'
  },
  {
    title: '订单金额',
    dataIndex: 'totalAmount',
    key: 'totalAmount',
    width: 120,
    align: 'right'
  },
  {
    title: '订单状态',
    dataIndex: 'status',
    key: 'status',
    width: 100,
    align: 'center'
  },
  {
    title: '操作',
    key: 'action',
    width: 200,
    align: 'center'
  }
];

// 加载订单数据
const loadOrders = async () => {
  loading.value = true;
  try {
    // 获取我买到的订单
    const boughtOrders = await api.get('/orders/bought');
    // 获取我卖出的订单
    const soldOrders = await api.get('/orders/sold');
    // 合并订单数据
    orders.value = [...(boughtOrders || []), ...(soldOrders || [])];
    total.value = orders.value.length;
  } catch (e) {
    message.error('加载订单失败: ' + e.message);
  } finally {
    loading.value = false;
  }
};

// 过滤后的订单列表
const filteredOrders = computed(() => {
  if (activeTab.value === 'all') {
    return orders.value;
  }
  return orders.value.filter(order => order.status === activeTab.value);
});

// 获取订单状态文本
const getStatusText = (status) => {
  const statusMap = {
    PENDING: '待处理',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  };
  return statusMap[status] || '未知状态';
};

// 获取订单状态颜色
const getStatusColor = (status) => {
  const colorMap = {
    PENDING: 'orange',
    COMPLETED: 'green',
    CANCELLED: 'gray'
  };
  return colorMap[status] || 'default';
};

// 切换标签页
const handleTabChange = (key) => {
  activeTab.value = key;
  page.value = 1;
};

// 支付订单
const payOrder = (record) => {
  message.info(`支付订单：${record.orderNo}`);
};

// 确认收货
const confirmReceipt = async (record) => {
  try {
    await api.post(`/orders/${record.id}/confirm`);
    message.success('确认收货成功');
    loadOrders();
  } catch (e) {
    message.error('确认收货失败: ' + e.message);
  }
};

// 评价订单
const reviewOrder = (record) => {
  message.info(`评价订单：${record.orderNo}`);
};

// 取消订单
const cancelOrder = async (record) => {
  try {
    await api.post(`/orders/${record.id}/cancel`);
    message.success('取消订单成功');
    loadOrders();
  } catch (e) {
    message.error('取消订单失败: ' + e.message);
  }
};

// 查看订单详情
const viewOrderDetail = (record) => {
  message.info(`查看订单详情：${record.orderNo}`);
};

// 分页变化
const handlePageChange = (p) => {
  page.value = p;
};

onMounted(() => {
  loadOrders();
});
</script>

<style scoped>
.orders-container {
  height: 100%;
}

.order-items {
  max-height: 120px;
  overflow-y: auto;
}

.order-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.item-image {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 12px;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-title {
  font-size: 14px;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-price {
  font-size: 12px;
  color: #999;
}

.order-total {
  text-align: right;
}

.total-amount {
  font-weight: bold;
  color: #f5222d;
  margin-top: 4px;
}

.order-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: center;
}
</style>