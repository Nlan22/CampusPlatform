<template>
  <a-card title="个人中心">
    <a-spin :spinning="loading">
      <a-alert v-if="error" message="加载失败" description="请稍后重试" type="error" show-icon style="margin-bottom: 16px" />
      <div v-else-if="profile">
        <div class="profile-header">
          <div class="avatar-section">
            <div class="avatar-container">
              <a-avatar :src="profile?.avatar || 'https://via.placeholder.com/128'" size="large" style="width: 128px; height: 128px" />
              <div class="avatar-upload-btn">
                <a-button type="primary" @click="handleAvatarUpload">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
                    <polyline points="7 10 12 15 17 10"></polyline>
                    <line x1="12" y1="15" x2="12" y2="3"></line>
                  </svg>
                  上传头像
                </a-button>
                <input type="file" ref="fileInput" style="display: none" accept="image/*" @change="handleFileChange" />
              </div>
            </div>
            <h3 class="nickname">{{ profile?.nickname || '未设置' }}</h3>
          </div>
          <div class="profile-stats">
            <div class="stat-item">
              <div class="stat-value">{{ itemCount }}</div>
              <div class="stat-label">我的发布</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ orderCount }}</div>
              <div class="stat-label">我的订单</div>
            </div>
          </div>
        </div>
        
        <div class="profile-info">
          <a-descriptions bordered column="2">
            <a-descriptions-item label="手机号">{{ profile?.phone }}</a-descriptions-item>
            <a-descriptions-item label="学号">{{ profile?.studentId || '未设置' }}</a-descriptions-item>
            <a-descriptions-item label="邮箱">{{ profile?.email || '未设置' }}</a-descriptions-item>
            <a-descriptions-item label="QQ号">{{ profile?.qq || '未设置' }}</a-descriptions-item>
<!--            <a-descriptions-item label="校区">{{ profile?.campus?.name || profile?.campusId || '未设置' }}</a-descriptions-item>-->
            <a-descriptions-item label="角色">{{ profile?.role || '普通用户' }}</a-descriptions-item>
          </a-descriptions>
        </div>
        
        <div class="function-menu" style="margin-top: 24px">
          <h3 class="menu-title">功能菜单</h3>
          <a-grid :columns="3" :gutter="[16, 16]">
            <a-grid-item>
              <div class="menu-card" @click="goToMyItems">
                <div class="menu-icon">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="9" cy="21" r="1"></circle>
                    <circle cx="20" cy="21" r="1"></circle>
                    <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path>
                  </svg>
                </div>
                <div class="menu-title">我的发布</div>
              </div>
            </a-grid-item>
            <a-grid-item>
              <div class="menu-card" @click="goToCart">
                <div class="menu-icon">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="9" cy="21" r="1"></circle>
                    <circle cx="20" cy="21" r="1"></circle>
                    <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path>
                  </svg>
                </div>
                <div class="menu-title">购物车</div>
              </div>
            </a-grid-item>
            <a-grid-item>
              <div class="menu-card" @click="goToOrders">
                <div class="menu-icon">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <rect x="2" y="7" width="20" height="14" rx="2" ry="2"></rect>
                    <path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"></path>
                  </svg>
                </div>
                <div class="menu-title">我的订单</div>
              </div>
            </a-grid-item>
          </a-grid>
        </div>
        
        <div class="action-buttons" style="margin-top: 24px">
          <a-button @click="goToEditProfile()" type="primary">编辑资料</a-button>
          <a-button @click="logout">退出登录</a-button>
        </div>
        
        <!-- 编辑个人信息对话框 -->
        <a-modal
          v-model:open="editModalVisible"
          title="编辑个人信息"
          @ok="handleEditSubmit"
          @cancel="editModalVisible = false"
        >
          <a-form
            :model="editForm"
            layout="vertical"
          >
            <a-form-item label="昵称">
              <a-input v-model:value="editForm.nickname" placeholder="请输入昵称" />
            </a-form-item>
            <a-form-item label="手机号">
              <a-input v-model:value="editForm.phone" placeholder="请输入手机号" />
            </a-form-item>
            <a-form-item label="学号">
              <a-input v-model:value="editForm.studentId" placeholder="请输入学号" />
            </a-form-item>
            <a-form-item label="邮箱">
              <a-input v-model:value="editForm.email" placeholder="请输入邮箱" />
            </a-form-item>
            <a-form-item label="QQ号">
              <a-input v-model:value="editForm.qq" placeholder="请输入QQ号" />
            </a-form-item>
          </a-form>
        </a-modal>
      </div>
      <div v-else-if="!store.token" class="empty">
        <p>请先登录</p>
        <a-button type="primary" @click="login">去登录</a-button>
      </div>
      <div v-else class="empty">加载中...</div>
    </a-spin>
  </a-card>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue';
import api from '../api';
import { useUserStore } from '../stores/user';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';

const store = useUserStore();
const router = useRouter();
const profile = ref(null);
const loading = ref(false);
const error = ref(false);
const editModalVisible = ref(false);
const itemCount = ref(0);
const orderCount = ref(0);
const fileInput = ref(null);
const editForm = ref({
  nickname: '',
  phone: '',
  studentId: '',
  email: '',
  qq: ''
});



const load = async () => {
  if (!store.token) {
    return;
  }
  loading.value = true;
  error.value = false;
  try {
    console.log('开始获取用户信息');
    const profileRes = await api.get('/auth/me');
    console.log('后端返回的用户信息:', profileRes);
    console.log('后端返回的用户信息类型:', typeof profileRes);
    console.log('后端返回的用户信息是否包含studentId:', 'studentId' in profileRes);
    console.log('后端返回的用户信息是否包含qq:', 'qq' in profileRes);
    if (profileRes && typeof profileRes === 'object') {
      profile.value = profileRes;
      console.log('本地profile更新后:', profile.value);
      console.log('本地profile更新后是否包含studentId:', 'studentId' in profile.value);
      console.log('本地profile更新后是否包含qq:', 'qq' in profile.value);
      // 更新store中的profile
      store.setProfile(profileRes);
      console.log('store中的profile更新后:', store.profile);
      loadStats();
    } else {
      console.error('加载响应数据格式不正确:', profileRes);
      error.value = true;
      message.error('加载个人信息失败：响应数据格式错误');
    }
  } catch (e) {
    console.error('加载个人信息失败:', e);
    error.value = true;
    message.error('加载个人信息失败: ' + e.message);
  } finally {
    loading.value = false;
  }
};

const loadStats = async () => {
  try {
    // 加载我的发布数量
    const itemsRes = await api.get('/items', { params: { sellerId: profile.value.id } });
    itemCount.value = itemsRes.total;
    
    // 加载我的订单数量
    const ordersRes = await api.get('/orders/bought');
    orderCount.value = ordersRes.length;
  } catch (e) {
    console.error('加载统计数据失败: ' + e.message);
  }
};

const logout = () => {
  store.logout();
  router.push('/login');
  message.success('已退出登录');
};

const login = () => {
  router.push('/login');
};

const goToOrders = (type) => {
  if (type) {
    router.push(`/orders?type=${type}`);
  } else {
    router.push('/orders');
  }
};

const goToMyItems = () => {
  router.push('/items?type=my');
};

const goToCart = () => {
  router.push('/cart');
};

const goToEditProfile = () => {
  // 初始化编辑表单
  editForm.value = {
    nickname: profile.value?.nickname || '',
    phone: profile.value?.phone || '',
    studentId: profile.value?.studentId || '',
    email: profile.value?.email || '',
    qq: profile.value?.qq || ''
  };
  editModalVisible.value = true;
};

const handleEditSubmit = async () => {
  loading.value = true;
  try {
    // 发送更新请求
    console.log('开始更新个人资料:', editForm.value);
    const res = await api.put('/auth/profile', editForm.value);
    console.log('更新响应:', res);
    // 检查响应数据
    if (res && typeof res === 'object') {
      // 更新本地profile
      profile.value = res;
      console.log('本地profile更新后:', profile.value);
      // 更新store中的profile
      store.setProfile(res);
      console.log('store中的profile更新后:', store.profile);
      message.success('更新成功');
      editModalVisible.value = false;
    } else {
      console.error('更新响应数据格式不正确:', res);
      message.error('更新失败：响应数据格式错误');
    }
  } catch (e) {
    console.error('更新失败:', e);
    message.error('更新失败: ' + e.message);
  } finally {
    loading.value = false;
  }
};

// 处理头像上传按钮点击
const handleAvatarUpload = () => {
  // 触发文件输入框点击
  fileInput.value.click();
};

// 处理文件选择
const handleFileChange = async (event) => {
  const file = event.target.files[0];
  if (!file) return;
  
  // 验证文件
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/webp';
  if (!isJpgOrPng) {
    message.error('只能上传JPG、PNG或WebP格式的图片!');
    return;
  }
  const isLt2M = file.size / 1024 / 1024 < 2;
  if (!isLt2M) {
    message.error('图片大小不能超过2MB!');
    return;
  }
  
  // 上传文件
  loading.value = true;
  try {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('fileType', 'avatar');
    
    console.log('开始上传文件:', file.name);
    const res = await api.post('/media/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    
    console.log('上传响应:', res);
    const avatarUrl = res;
    console.log('头像URL:', avatarUrl);
    
    // 更新头像
    console.log('开始更新头像');
    const updateRes = await api.put('/auth/profile', { avatar: avatarUrl });
    console.log('更新响应:', updateRes);
    profile.value = updateRes;
    store.setProfile(updateRes);
    console.log('本地profile更新后:', profile.value);
    
    message.success('头像上传成功');
  } catch (e) {
    console.error('上传失败:', e);
    message.error('头像上传失败: ' + e.message);
  } finally {
    loading.value = false;
    // 清空文件输入
    event.target.value = '';
  }
};

onMounted(load);
</script>

<style scoped>
.profile-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f0f0f0;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.nickname {
  margin-top: 12px;
  margin-bottom: 8px;
  font-size: 18px;
  font-weight: 600;
}

.avatar-container {
  position: relative;
  display: inline-block;
}

.avatar-upload-btn {
  margin-top: 12px;
  display: flex;
  justify-content: center;
  width: 100%;
}

.avatar-upload-btn button {
  background-color: #1890ff;
  color: white;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.avatar-upload-btn button:hover {
  background-color: #40a9ff;
  transform: scale(1.05);
}

.upload-icon {
  width: 16px;
  height: 16px;
  color: white;
}

.avatar-upload-btn input {
  display: none;
}



.profile-stats {
  display: flex;
  gap: 48px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 4px;
}

.profile-info {
  margin-bottom: 24px;
}

.function-menu {
  margin-bottom: 24px;
}

.menu-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #333;
}

.menu-card {
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  padding: 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #fff;
}

.menu-card:hover {
  border-color: #1890ff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.menu-icon {
  font-size: 24px;
  margin-bottom: 12px;
  color: #1890ff;
}

.empty {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.empty p {
  margin-bottom: 16px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile-header {
    flex-direction: column;
    gap: 24px;
    text-align: center;
  }
  
  .profile-stats {
    gap: 24px;
  }
  
  .function-menu .a-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
