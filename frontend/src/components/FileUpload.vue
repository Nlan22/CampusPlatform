<template>
  <div class="file-upload">
    <div class="upload-area" @click="triggerFileInput" :class="{ 'dragover': isDragover }">
      <input
        ref="fileInput"
        type="file"
        class="file-input"
        :accept="accept"
        :multiple="multiple"
        @change="handleFileChange"
        @dragover.prevent="isDragover = true"
        @dragleave.prevent="isDragover = false"
        @drop.prevent="handleDrop"
      />
      <div class="upload-content">
        <div class="upload-icon">
          <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
            <polyline points="7 10 12 15 17 10"/>
            <line x1="12" y1="15" x2="12" y2="3"/>
          </svg>
        </div>
        <p class="upload-text">{{ uploadText }}</p>
        <p class="upload-hint">{{ uploadHint }}</p>
      </div>
    </div>
    
    <!-- 预览区域 -->
    <div v-if="previewList.length > 0" class="preview-list">
      <div v-for="(item, index) in previewList" :key="index" class="preview-item">
        <img :src="item.url" :alt="item.name" class="preview-image" />
        <div class="preview-info">
          <span class="preview-name">{{ item.name }}</span>
          <span class="preview-size">{{ formatSize(item.size) }}</span>
        </div>
        <button class="preview-remove" @click="removePreview(index)">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="18" y1="6" x2="6" y2="18"/>
            <line x1="6" y1="6" x2="18" y2="18"/>
          </svg>
        </button>
      </div>
    </div>
    
    <!-- 上传进度 -->
    <div v-if="isUploading" class="upload-progress">
      <div class="progress-bar">
        <div class="progress-fill" :style="{ width: progress + '%' }"></div>
      </div>
      <span class="progress-text">{{ progress }}%</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import api from '../api';

const props = defineProps({
  accept: {
    type: String,
    default: 'image/jpeg,image/png,image/gif,image/webp'
  },
  multiple: {
    type: Boolean,
    default: false
  },
  maxSize: {
    type: Number,
    default: 10 * 1024 * 1024 // 10MB
  },
  uploadText: {
    type: String,
    default: '点击或拖拽文件到此处上传'
  },
  uploadHint: {
    type: String,
    default: '支持jpg、jpeg、png、gif、webp格式，单个文件最大10MB'
  }
});

const emit = defineEmits(['upload-success', 'upload-error', 'change']);

const fileInput = ref(null);
const isDragover = ref(false);
const previewList = ref([]);
const isUploading = ref(false);
const progress = ref(0);

const triggerFileInput = () => {
  fileInput.value.click();
};

const handleFileChange = (event) => {
  const files = event.target.files;
  processFiles(files);
};

const handleDrop = (event) => {
  isDragover.value = false;
  const files = event.dataTransfer.files;
  processFiles(files);
};

const processFiles = (files) => {
  const validFiles = [];
  
  for (let i = 0; i < files.length; i++) {
    const file = files[i];
    
    // 格式验证
    if (!props.accept.includes(file.type)) {
      emit('upload-error', new Error('文件格式不支持'));
      continue;
    }
    
    // 大小验证
    if (file.size > props.maxSize) {
      emit('upload-error', new Error(`文件大小超过限制，最大支持${formatSize(props.maxSize)}`));
      continue;
    }
    
    validFiles.push(file);
    
    // 生成预览
    const reader = new FileReader();
    reader.onload = (e) => {
      previewList.value.push({
        url: e.target.result,
        name: file.name,
        size: file.size,
        file: file
      });
    };
    reader.readAsDataURL(file);
  }
  
  if (validFiles.length > 0) {
    uploadFiles(validFiles);
  }
};

const uploadFiles = async (files) => {
  isUploading.value = true;
  
  try {
    for (let i = 0; i < files.length; i++) {
      const file = files[i];
      const formData = new FormData();
      formData.append('file', file);
      
      // 上传文件
      const response = await api.post('/media/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        },
        onUploadProgress: (progressEvent) => {
          progress.value = Math.round((progressEvent.loaded / progressEvent.total) * 100);
        }
      });
      
      emit('upload-success', response);
      emit('change', response);
    }
  } catch (error) {
    emit('upload-error', error);
  } finally {
    isUploading.value = false;
    progress.value = 0;
  }
};

const removePreview = (index) => {
  previewList.value.splice(index, 1);
};

const formatSize = (size) => {
  if (size < 1024) {
    return size + ' B';
  } else if (size < 1024 * 1024) {
    return (size / 1024).toFixed(2) + ' KB';
  } else {
    return (size / (1024 * 1024)).toFixed(2) + ' MB';
  }
};
</script>

<style scoped>
.file-upload {
  width: 100%;
}

.upload-area {
  border: 2px dashed #d1d5db;
  border-radius: 8px;
  padding: 32px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #f9fafb;
  position: relative;
  overflow: hidden;
}

.upload-area:hover {
  border-color: #3b82f6;
  background-color: #eff6ff;
}

.upload-area.dragover {
  border-color: #3b82f6;
  background-color: #eff6ff;
}

.file-input {
  display: none !important;
  position: absolute;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
  z-index: 1;
}

.upload-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.upload-icon {
  color: #9ca3af;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 16px;
  font-weight: 500;
  color: #374151;
  margin: 0;
}

.upload-hint {
  font-size: 14px;
  color: #6b7280;
  margin: 0;
}

.preview-list {
  margin-top: 16px;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.preview-item {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  background-color: #f9fafb;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-info {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 4px 8px;
  font-size: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.preview-name {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 70px;
}

.preview-size {
  font-size: 10px;
  opacity: 0.8;
}

.preview-remove {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.preview-remove:hover {
  background: rgba(239, 68, 68, 0.8);
}

.upload-progress {
  margin-top: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.progress-bar {
  flex: 1;
  height: 8px;
  background-color: #e5e7eb;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background-color: #3b82f6;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 14px;
  color: #374151;
  min-width: 40px;
}
</style>