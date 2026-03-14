import axios from 'axios';

// 创建axios实例
const api = axios.create({
  baseURL: '/api'
});

// 请求拦截器
api.interceptors.request.use((config) => {
  // 直接从localStorage获取token，避免在拦截器中使用useUserStore
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// 响应拦截器
api.interceptors.response.use(
  (resp) => {
    // 确保即使数据为空，也返回正确的格式
    console.log('响应成功:', resp);
    // 处理后端返回的Result结构，直接返回data字段
    if (resp.data && resp.data.code === 1) {
      return resp.data.data || {};
    } else if (resp.data && resp.data.code === 0) {
      throw new Error(resp.data.msg || '请求失败');
    }
    // 如果没有code字段，直接返回data
    return resp.data || {};
  },
  (err) => {
    // 处理错误情况
    console.error('响应失败:', err);
    console.error('错误响应:', err.response);
    
    // 处理401错误，跳转到登录页
    if (err.response?.status === 401) {
      console.error('Token expired or invalid, redirecting to login');
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    
    let msg = '请求失败';
    
    if (err.response?.data) {
      if (typeof err.response.data === 'string') {
        msg = err.response.data;
      } else if (err.response.data.message) {
        msg = err.response.data.message;
      } else if (err.response.data.msg) {
        msg = err.response.data.msg;
      } else {
        // 尝试将对象转换为字符串，但避免"[object Object]"
        try {
          msg = JSON.stringify(err.response.data);
        } catch (e) {
          msg = '请求失败';
        }
      }
    } else if (err.message) {
      msg = err.message;
    }
    
    return Promise.reject(new Error(msg));
  }
);

// 同时支持默认导出和命名导出
export default api;
export const $http = api;
