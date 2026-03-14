<template>
  <div class="login-container">
    <a-row justify="center" style="min-height: 100vh; align-items: center">
      <a-col :span="8">
        <a-card title="校园二手交易平台" class="login-card" :bordered="false" :hoverable="true">
          <a-tabs v-model:activeKey="tab" centered>
            <a-tab-pane key="login" tab="登录" />
            <a-tab-pane key="register" tab="注册" />
          </a-tabs>
          
          <!-- 登录表单 -->
          <a-form
            v-if="tab === 'login'"
            :model="loginForm"
            @finish="doLogin"
            style="margin-top: 24px"
            layout="vertical"
          >
            <a-form-item name="phone" :rules="[{ required: true, message: '请输入手机号' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号' }]">
              <a-input
                v-model:value="loginForm.phone"
                placeholder="手机号"
                size="large"
                prefix-icon="<MobileOutlined />"
              />
            </a-form-item>
            <a-form-item name="password" :rules="[{ required: true, message: '请输入密码' }]">
              <a-input-password
                v-model:value="loginForm.password"
                placeholder="密码"
                size="large"
                prefix-icon="<LockOutlined />"
              />
            </a-form-item>
            <a-form-item>
              <a-button type="primary" htmlType="submit" block size="large" :loading="loading">
                登录
              </a-button>
            </a-form-item>
          </a-form>
          
          <!-- 注册表单 -->
          <a-form
            v-else
            :model="regForm"
            @finish="doRegister"
            style="margin-top: 24px"
            layout="vertical"
          >
            <a-form-item name="phone" :rules="[{ required: true, message: '请输入手机号' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号' }]">
              <a-input
                v-model:value="regForm.phone"
                placeholder="手机号"
                size="large"
                prefix-icon="<MobileOutlined />"
              />
            </a-form-item>
            <a-form-item name="password" :rules="[{ required: true, message: '请输入密码', min: 6 }]">
              <a-input-password
                v-model:value="regForm.password"
                placeholder="密码（至少6位）"
                size="large"
                prefix-icon="<LockOutlined />"
              />
            </a-form-item>
            <a-form-item name="confirmPassword" :rules="[
              { required: true, message: '请确认密码' },
              ({ getFieldValue }) => ({
                validator(_, value) {
                  if (!value || getFieldValue('password') === value) {
                    return Promise.resolve();
                  }
                  return Promise.reject(new Error('两次输入的密码不一致'));
                },
              }),
            ]">
              <a-input-password
                v-model:value="regForm.confirmPassword"
                placeholder="确认密码"
                size="large"
                prefix-icon="<LockOutlined />"
              />
            </a-form-item>
            <a-form-item name="nickname" :rules="[{ required: true, message: '请输入昵称' }]">
              <a-input
                v-model:value="regForm.nickname"
                placeholder="昵称"
                size="large"
                prefix-icon="<UserOutlined />"
              />
            </a-form-item>
            <a-form-item>
              <a-button type="primary" htmlType="submit" block size="large" :loading="loading">
                注册
              </a-button>
            </a-form-item>
          </a-form>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { MobileOutlined, LockOutlined, UserOutlined } from '@ant-design/icons-vue';
import api from '../api';
import { message } from 'ant-design-vue';
import { useUserStore } from '../stores/user';
import { useRouter, useRoute } from 'vue-router';

const store = useUserStore();
const router = useRouter();
const route = useRoute();

const tab = ref('login');
const loginForm = ref({ phone: '', password: '' });
const regForm = ref({ phone: '', password: '', confirmPassword: '', nickname: '' });
const loading = ref(false);

const doLogin = async () => {
  loading.value = true;
  try {
    const res = await api.post('/auth/login', loginForm.value);
    store.setToken(res);
    // 获取用户信息
    const profileRes = await api.get('/auth/me');
    store.setProfile(profileRes);
    message.success('登录成功');
    router.push('/');
  } catch (e) {
    message.error('登录失败: ' + e.message);
  } finally {
    loading.value = false;
  }
};

const doRegister = async () => {
  loading.value = true;
  try {
    // 移除confirmPassword字段，后端不需要
    const { confirmPassword, ...registerData } = regForm.value;
    
    console.log('注册数据:', registerData);
    
    // 使用api实例发送请求，确保响应拦截器能够正确处理
    const res = await api.post('/auth/register', registerData);
    console.log('注册成功:', res);
    
    store.setToken(res);
    // 获取用户信息
    const profileRes = await api.get('/auth/me');
    store.setProfile(profileRes);
    message.success('注册并登录成功');
    router.push('/');
  } catch (e) {
    console.error('注册错误:', e);
    message.error('注册失败: ' + (e.message || '未知错误'));
  } finally {
    loading.value = false;
  }
};

// 根据当前路由决定默认显示登录还是注册
const syncTabWithRoute = () => {
  if (route.path === '/register' || route.query.tab === 'register') {
    tab.value = 'register';
  } else {
    tab.value = 'login';
  }
};

onMounted(() => {
  syncTabWithRoute();
  // 初始化表单字段
  regForm.value.nickname = '';
});

// 监听路由变化（例如从头部点击“注册”按钮时，只是 query 变化，组件不会销毁重建）
watch(
  () => ({ path: route.path, tab: route.query.tab }),
  () => {
    syncTabWithRoute();
  }
);
</script>

<style scoped>
.login-container {
  background-color: #f0f2f5;
  padding: 40px 0;
  min-height: 100vh;
}

.login-card {
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
</style>
