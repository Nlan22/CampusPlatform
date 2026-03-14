<template>
  <div class="admin-login">
    <div class="login-container">
      <h2 :style="{ color: '#00b386' }">管理员平台</h2>
      <a-tabs v-model:activeKey="activeTab">
        <a-tab-pane key="login" tab="登录">
          <a-form :model="loginForm" @finish="handleLogin" layout="vertical">
            <a-form-item label="用户名" :rules="[{ required: true, message: '请输入用户名' }]">
              <a-input v-model:value="loginForm.username" placeholder="请输入用户名" />
            </a-form-item>
            <a-form-item label="密码" :rules="[{ required: true, message: '请输入密码' }]">
              <a-input-password v-model:value="loginForm.password" placeholder="请输入密码" />
            </a-form-item>
            <a-form-item>
              <a-button type="primary" html-type="submit" block :style="{ backgroundColor: '#00b386', borderColor: '#00b386' }">登录</a-button>
            </a-form-item>
          </a-form>
        </a-tab-pane>
        <a-tab-pane key="register" tab="注册">
          <a-form :model="registerForm" @finish="handleRegister" layout="vertical">
            <a-form-item label="用户名" :rules="[{ required: true, message: '请输入用户名' }]">
              <a-input v-model:value="registerForm.username" placeholder="请输入用户名" />
            </a-form-item>
            <a-form-item label="密码" :rules="[{ required: true, message: '请输入密码' }]">
              <a-input-password v-model:value="registerForm.password" placeholder="请输入密码" />
            </a-form-item>
            <a-form-item label="昵称" :rules="[{ required: true, message: '请输入昵称' }]">
              <a-input v-model:value="registerForm.nickname" placeholder="请输入昵称" />
            </a-form-item>
            <a-form-item>
              <a-button type="primary" html-type="submit" block :style="{ backgroundColor: '#00b386', borderColor: '#00b386' }">注册</a-button>
            </a-form-item>
          </a-form>
        </a-tab-pane>
      </a-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import { useUserStore } from '../stores/user';
import { $http } from '../api';

const router = useRouter();
const userStore = useUserStore();
const activeTab = ref('login');

const loginForm = ref({
  username: '',
  password: ''
});

const registerForm = ref({
  username: '',
  password: '',
  nickname: ''
});

const handleLogin = async () => {
  try {
    // 响应拦截器已对Result做了解包，这里直接拿到data中的内容：
    // { token, user: { username, role, ... } }
    const res = await $http.post('/admin/login', loginForm.value);
    userStore.setToken(res.token);
    userStore.setProfile(res.user);
    message.success('登录成功');
    router.push('/admin/dashboard');
  } catch (error) {
    const msg = error?.message || '登录失败';
    message.error(msg);
  }
};

const handleRegister = async () => {
  try {
    await $http.post('/admin/register', registerForm.value);
    message.success('注册成功');
    // 注册成功后自动登录
    try {
      const res = await $http.post('/admin/login', {
        username: registerForm.value.username,
        password: registerForm.value.password
      });
      userStore.setToken(res.token);
      userStore.setProfile(res.user);
      message.success('登录成功');
      router.push('/admin/dashboard');
    } catch (loginError) {
      message.warning('注册成功，请手动登录');
      activeTab.value = 'login';
    }
  } catch (error) {
    const msg = error?.message || '注册失败';
    message.error(msg);
  }
};
</script>

<style scoped>
.admin-login {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f0f2f5;
}

.login-container {
  width: 400px;
  padding: 40px;
  border: 1px solid #d9d9d9;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  background-color: #fff;
}

.login-container h2 {
  text-align: center;
  margin-bottom: 24px;
  font-size: 24px;
  font-weight: 600;
}

:deep(.ant-tabs-nav .ant-tabs-tab-active .ant-tabs-tab-btn) {
  color: #00b386;
}

:deep(.ant-tabs-nav .ant-tabs-ink-bar) {
  background-color: #00b386;
}
</style>