<template>
  <a-row :gutter="16">
    <a-col :span="8">
      <a-spin :spinning="sessionsLoading">
        <a-alert v-if="sessionsError" message="加载会话失败" description="请稍后重试" type="error" show-icon style="margin-bottom: 16px" />
        <a-list v-else :data-source="sessions" bordered>
          <template #renderItem="{ item }">
            <a-list-item @click="pick(item)" :class="{ 'unread': item.unreadCount > 0 }">
              <a-avatar slot="avatar" :src="item.peer?.avatar || 'https://via.placeholder.com/32'" size="small" />
              <a-list-item-meta 
                :title="item.peer?.nickname || '未知用户'" 
                :description="item.lastMsg || ''"
              />
              <a-badge v-if="item.unreadCount > 0" :count="item.unreadCount" />
              <a-popconfirm
                title="确定要删除这个会话吗？"
                @confirm="deleteSession(item.id)"
                ok-text="确定"
                cancel-text="取消"
              >
                <a-button size="small" danger style="margin-left: 8px">删除</a-button>
              </a-popconfirm>
            </a-list-item>
          </template>
        </a-list>
      </a-spin>
    </a-col>
    <a-col :span="16">
      <div class="chat-window">
        <div v-if="currentSession" class="chat-header">
          <a-avatar :src="currentSession.peer?.avatar || 'https://via.placeholder.com/32'" size="small" />
          <span class="peer-name">{{ currentSession.peer?.nickname || '未知用户' }}</span>
        </div>
        <a-spin :spinning="messagesLoading">
          <a-alert v-if="messagesError" message="加载消息失败" description="请稍后重试" type="error" show-icon style="margin-bottom: 16px" />
          <div v-else class="msg-list">
            <div v-if="messages.length === 0 && currentSession" class="empty-msg">暂无消息</div>
            <div v-else-if="!currentSession" class="empty-msg">请选择会话</div>
            <div v-for="m in messages" :key="m.id" :class="m.senderId === me ? 'msg-item me' : 'msg-item other'">
              <a-avatar v-if="m.senderId !== me" :src="currentSession.peer?.avatar || 'https://via.placeholder.com/32'" size="small" />
              <div class="msg-content" :class="m.senderId === me ? 'me' : 'other'">
                <div class="msg-text">{{ m.content }}</div>
                <div class="msg-time">{{ formatTime(m.createdAt) }}</div>
              </div>
              <a-avatar v-if="m.senderId === me" :src="profile?.avatar || 'https://via.placeholder.com/32'" size="small" />
            </div>
          </div>
        </a-spin>
        <a-space style="margin-top: 12px" v-if="currentSession">
          <a-input v-model:value="text" @pressEnter="send" placeholder="输入消息" style="width: 400px" />
          <a-button type="primary" @click="send" :loading="sending">发送</a-button>
        </a-space>
      </div>
    </a-col>
  </a-row>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import api from '../api';
import { useUserStore } from '../stores/user';
import { message } from 'ant-design-vue';
import { useRouter } from 'vue-router';

const store = useUserStore();
const router = useRouter();
const sessions = ref([]);
const messages = ref([]);
const currentSession = ref(null);
const text = ref('');
const me = ref(0);
const profile = ref(null);
const sessionsLoading = ref(false);
const messagesLoading = ref(false);
const sending = ref(false);
const sessionsError = ref(false);
const messagesError = ref(false);

const loadSessions = async () => {
  if (!store.token) {
    message.warning('请先登录');
    router.push('/login');
    return;
  }
  sessionsLoading.value = true;
  sessionsError.value = false;
  try {
    const res = await api.get('/chat/sessions');
    sessions.value = res.records.map(session => ({
      ...session,
      unreadCount: session.unreadA === me.value ? session.unreadB : session.unreadA
    }));
  } catch (e) {
    sessionsError.value = true;
    message.error('加载会话列表失败: ' + e.message);
  } finally {
    sessionsLoading.value = false;
  }
};

const pick = async (s) => {
  currentSession.value = s;
  messagesLoading.value = true;
  messagesError.value = false;
  try {
    const res = await api.get(`/chat/sessions/${s.id}/messages`);
    messages.value = res.records.reverse();
    // 标记已读
    await api.put(`/chat/sessions/${s.id}/read`);
    // 重新加载会话列表，更新未读计数
    await loadSessions();
  } catch (e) {
    messagesError.value = true;
    message.error('加载消息失败: ' + e.message);
  } finally {
    messagesLoading.value = false;
  }
};

const send = async () => {
  if (!text.value || !currentSession.value) return;
  sending.value = true;
  try {
    await api.post('/chat/messages', {
      sessionId: currentSession.value.id,
      contentType: 'TEXT',
      content: text.value
    });
    text.value = '';
    await pick(currentSession.value);
  } catch (e) {
    message.error('发送消息失败: ' + e.message);
  } finally {
    sending.value = false;
  }
};

const deleteSession = async (sessionId) => {
  try {
    await api.delete(`/chat/sessions/${sessionId}`);
    message.success('会话已删除');
    // 如果删除的是当前选中的会话，清空当前会话和消息列表
    if (currentSession.value && currentSession.value.id === sessionId) {
      currentSession.value = null;
      messages.value = [];
    }
    // 重新加载会话列表
    await loadSessions();
  } catch (e) {
    message.error('删除会话失败: ' + e.message);
  }
};

const formatTime = (timeStr) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
};

onMounted(async () => {
  if (!store.token) {
    message.warning('请先登录');
    router.push('/login');
    return;
  }
  try {
    const profileRes = await api.get('/auth/me');
    profile.value = profileRes;
    me.value = profileRes.id;
    await loadSessions();
  } catch (e) {
    message.error('获取用户信息失败: ' + e.message);
  }
});
</script>

<style scoped>
.chat-window {
  border: 1px solid #eee;
  min-height: 400px;
  padding: 12px;
  border-radius: 8px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.chat-header {
  display: flex;
  align-items: center;
  padding: 8px 0;
  margin-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.peer-name {
  margin-left: 8px;
  font-weight: 500;
  font-size: 16px;
}

.msg-list {
  flex: 1;
  overflow-y: auto;
  min-height: 320px;
  padding: 8px 0;
}

.msg-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 16px;
  padding: 0 8px;
}

.msg-item.me {
  flex-direction: row-reverse;
}

.msg-content {
  max-width: 70%;
  margin: 0 8px;
  padding: 8px 12px;
  border-radius: 16px;
  position: relative;
}

.msg-content.me {
  background-color: #e6f7ff;
  border-bottom-right-radius: 4px;
}

.msg-content.other {
  background-color: #f0f0f0;
  border-bottom-left-radius: 4px;
}

.msg-text {
  word-wrap: break-word;
  line-height: 1.4;
}

.msg-time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  text-align: right;
}

.empty-msg {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.unread {
  background-color: #f6ffed;
}

.unread:hover {
  background-color: #f0f9ff;
}
</style>
