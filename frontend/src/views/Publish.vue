<template>
  <a-card title="发布商品">
    <a-spin :spinning="loading">
      <a-alert v-if="error" message="加载失败" description="请稍后重试" type="error" show-icon style="margin-bottom: 16px" />
      <a-form v-else :model="form" label-col="{span:4}" wrapper-col="{span:16}">
        <a-form-item label="标题" :label-col="{span:4}" :wrapper-col="{span:16}">
          <a-input v-model:value="form.title" placeholder="请输入商品标题" />
        </a-form-item>
        <a-form-item label="描述" :label-col="{span:4}" :wrapper-col="{span:16}">
          <a-textarea v-model:value="form.description" placeholder="请输入商品详细描述" :rows="4" />
        </a-form-item>
        <a-form-item label="分类" :rules="[{ required: true, message: '请选择商品分类' }]" :label-col="{span:4}" :wrapper-col="{span:16}">
          <a-select v-model:value="form.categoryId" placeholder="请选择分类">
            <a-select-option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item label="价格" :rules="[{ required: true, message: '请输入价格' }]" :label-col="{span:4}" :wrapper-col="{span:16}">
          <a-input-number v-model:value="form.price" :min="0" placeholder="请输入价格" />
        </a-form-item>
        <a-form-item label="成色" :label-col="{span:4}" :wrapper-col="{span:16}">
          <a-input v-model:value="form.conditionLevel" placeholder="例如：九成新" />
        </a-form-item>
        <a-form-item label="商品图片" :label-col="{span:4}" :wrapper-col="{span:16}">
          <FileUpload 
            :multiple="true" 
            @upload-success="handleUploadSuccess" 
            @upload-error="handleUploadError"
          />
        </a-form-item>
        <a-form-item wrapper-col="{offset:4}">
          <a-button type="primary" @click="submit" :loading="submitting">提交审核</a-button>
        </a-form-item>
      </a-form>
    </a-spin>
  </a-card>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import api from '../api';
import { message } from 'ant-design-vue';
import { useRouter } from 'vue-router';
import { useUserStore } from '../stores/user';
import FileUpload from '../components/FileUpload.vue';

const router = useRouter();
const store = useUserStore();

const form = ref({
  title: '',
  description: '',
  categoryId: null,
  price: 0,
  conditionLevel: ''
});
const imageUrls = ref([]);
const categories = ref([]);
const loading = ref(false);
const submitting = ref(false);
const error = ref(false);

const loadBasic = async () => {
  loading.value = true;
  error.value = false;
  try {
    console.log('开始加载分类列表');
    const categoriesRes = await api.get('/categories');
    console.log('分类列表加载成功:', categoriesRes);
    categories.value = categoriesRes || [];
    
    console.log('分类列表加载完成');
  } catch (e) {
    console.error('加载分类列表失败:', e);
    error.value = true;
    message.error('加载分类列表失败: ' + e.message);
  } finally {
    loading.value = false;
  }
};

const handleUploadSuccess = (response) => {
  imageUrls.value.push(response);
  message.success('图片上传成功');
};

const handleUploadError = (error) => {
  message.error('图片上传失败: ' + error.message);
};

const submit = async () => {
  if (!store.token) {
    message.warning('请先登录');
    router.push('/login');
    return;
  }
  
  // 表单验证
  if (!form.value.title) {
    message.error('请输入商品标题');
    return;
  }
  if (!form.value.categoryId) {
    message.error('请选择商品分类');
    return;
  }
  if (!form.value.price || form.value.price <= 0) {
    message.error('请输入有效的价格');
    return;
  }
  if (imageUrls.value.length === 0) {
    message.error('请至少上传一张商品图片');
    return;
  }
  
  submitting.value = true;
  try {
    const payload = { ...form.value, imageUrls: imageUrls.value };
    console.log('提交商品请求:', payload);
    const response = await api.post('/items', payload);
    console.log('提交商品响应:', response);
    message.success('提交成功，等待审核');
    router.push('/');
  } catch (e) {
    console.error('提交商品失败:', e);
    console.error('错误类型:', typeof e);
    console.error('错误构造函数:', e.constructor.name);
    console.error('错误详情:', JSON.stringify(e, null, 2));
    
    let errorMessage = '未知错误';
    
    if (e instanceof Error) {
      errorMessage = e.message;
    } else if (typeof e === 'string') {
      errorMessage = e;
    } else if (e.response && e.response.data) {
      if (typeof e.response.data === 'string') {
        errorMessage = e.response.data;
      } else if (e.response.data.message) {
        errorMessage = e.response.data.message;
      } else if (e.response.data.msg) {
        errorMessage = e.response.data.msg;
      } else {
        errorMessage = JSON.stringify(e.response.data);
      }
    } else {
      errorMessage = JSON.stringify(e);
    }
    
    message.error('提交失败: ' + errorMessage);
  } finally {
    submitting.value = false;
  }
};

onMounted(loadBasic);
</script>
