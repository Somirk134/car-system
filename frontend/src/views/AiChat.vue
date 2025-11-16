<template>
  <div class="ai-chat-container">
    <div class="chat-header">
      <RobotOutlined style="font-size: 24px; color: #1890ff;" />
      <span style="margin-left: 10px; font-size: 18px; font-weight: bold;">AI智能客服</span>
      <span style="margin-left: 10px; color: #999; font-size: 14px;">专业的汽车维修保养助手</span>
    </div>

    <div class="chat-messages" ref="messagesContainer">
      <div v-if="messages.length === 0" class="welcome-message">
        <RobotOutlined style="font-size: 48px; color: #1890ff; margin-bottom: 16px;" />
        <h3>您好！我是AI智能客服</h3>
        <p>我可以帮您解答关于车辆保养、维修、故障诊断等问题</p>
        <div class="quick-questions">
          <a-tag color="blue" @click="sendQuickQuestion('车辆多久需要保养一次？')">
            车辆多久需要保养一次？
          </a-tag>
          <a-tag color="blue" @click="sendQuickQuestion('发动机故障灯亮了怎么办？')">
            发动机故障灯亮了怎么办？
          </a-tag>
          <a-tag color="blue" @click="sendQuickQuestion('轮胎气压应该是多少？')">
            轮胎气压应该是多少？
          </a-tag>
        </div>
      </div>

      <div v-for="(msg, index) in messages" :key="index" class="message-item" :class="msg.role">
        <div class="message-avatar">
          <UserOutlined v-if="msg.role === 'user'" />
          <RobotOutlined v-else />
        </div>
        <div class="message-content">
          <div class="message-text">{{ msg.content }}</div>
          <div class="message-time">{{ msg.time }}</div>
        </div>
      </div>

      <div v-if="loading" class="message-item assistant">
        <div class="message-avatar">
          <RobotOutlined />
        </div>
        <div class="message-content">
          <div class="message-text typing">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </div>
      </div>
    </div>

    <div class="chat-input">
      <a-textarea
        v-model:value="inputMessage"
        placeholder="请输入您的问题..."
        :auto-size="{ minRows: 1, maxRows: 4 }"
        @pressEnter="handleSend"
        :disabled="loading"
      />
      <a-button
        type="primary"
        :loading="loading"
        @click="handleSend"
        :disabled="!inputMessage.trim()"
      >
        <template #icon>
          <SendOutlined />
        </template>
        发送
      </a-button>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { message } from 'ant-design-vue'
import { RobotOutlined, UserOutlined, SendOutlined } from '@ant-design/icons-vue'
import { sendMessage } from '@/api/ai'
import dayjs from 'dayjs'

const messages = ref([])
const inputMessage = ref('')
const loading = ref(false)
const messagesContainer = ref(null)

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 发送消息
const handleSend = async (e) => {
  if (e && e.shiftKey) {
    return // Shift+Enter 换行
  }
  
  if (e) {
    e.preventDefault()
  }

  const msg = inputMessage.value.trim()
  if (!msg || loading.value) return

  // 添加用户消息
  messages.value.push({
    role: 'user',
    content: msg,
    time: dayjs().format('HH:mm:ss')
  })

  inputMessage.value = ''
  scrollToBottom()

  // 调用AI接口
  loading.value = true
  try {
    console.log('发送消息到AI:', msg)
    const response = await sendMessage(msg)
    console.log('收到AI响应:', response)
    console.log('响应数据类型:', typeof response.data)
    console.log('响应数据内容:', response.data)
    
    // 添加AI回复
    if (response && response.data !== undefined && response.data !== null) {
      messages.value.push({
        role: 'assistant',
        content: response.data,
        time: dayjs().format('HH:mm:ss')
      })
      scrollToBottom()
    } else {
      console.error('响应数据格式错误:', response)
      message.error('AI响应格式错误')
    }
  } catch (error) {
    console.error('发送消息失败：', error)
    console.error('错误详情:', error.response)
    
    // 显示更详细的错误信息
    if (error.response) {
      message.error(`请求失败: ${error.response.status} - ${error.response.data?.message || '未知错误'}`)
    } else if (error.request) {
      message.error('网络请求失败，请检查网络连接')
    } else {
      message.error('发送失败，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}

// 快速提问
const sendQuickQuestion = (question) => {
  inputMessage.value = question
  handleSend()
}
</script>

<style scoped>
.ai-chat-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 180px);
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.chat-header {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.chat-messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background: #f5f7fa;
}

.welcome-message {
  text-align: center;
  padding: 60px 20px;
  color: #666;
}

.welcome-message h3 {
  margin: 16px 0 8px;
  color: #333;
}

.quick-questions {
  margin-top: 24px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.quick-questions .ant-tag {
  cursor: pointer;
  padding: 8px 16px;
  font-size: 14px;
}

.message-item {
  display: flex;
  margin-bottom: 20px;
  animation: fadeIn 0.3s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.message-item.user .message-avatar {
  background: #1890ff;
  color: white;
  margin-left: 12px;
}

.message-item.assistant .message-avatar {
  background: #f0f0f0;
  color: #1890ff;
  margin-right: 12px;
}

.message-content {
  max-width: 70%;
}

.message-text {
  padding: 12px 16px;
  border-radius: 8px;
  word-wrap: break-word;
  white-space: pre-wrap;
  line-height: 1.6;
}

.message-item.user .message-text {
  background: #1890ff;
  color: white;
  border-radius: 8px 8px 0 8px;
}

.message-item.assistant .message-text {
  background: white;
  color: #333;
  border-radius: 8px 8px 8px 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  padding: 0 4px;
}

.message-item.user .message-time {
  text-align: right;
}

.typing {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 16px !important;
}

.typing span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #1890ff;
  animation: typing 1.4s infinite;
}

.typing span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.5;
  }
  30% {
    transform: translateY(-10px);
    opacity: 1;
  }
}

.chat-input {
  padding: 16px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 12px;
  background: white;
}

.chat-input :deep(.ant-input) {
  border-radius: 8px;
}

.chat-input .ant-btn {
  height: auto;
  padding: 8px 24px;
  border-radius: 8px;
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #888;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #555;
}
</style>
