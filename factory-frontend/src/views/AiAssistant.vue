<template>
  <div class="ai-container">
    <div class="glass-panel chat-box">
      <div class="chat-header">
        <el-icon class="ai-icon"><ChatDotRound /></el-icon>
        <h3>DeepSeek AI Assistant</h3>
      </div>
      
      <div class="chat-history">
        <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
          <div class="message-content">{{ msg.content }}</div>
        </div>
        <div v-if="loading" class="message assistant typing">
          <div class="message-content">Thinking...</div>
        </div>
      </div>
      
      <div class="chat-input">
        <el-input 
          v-model="inputMsg" 
          placeholder="Ask me anything about the factory..." 
          @keyup.enter="sendMessage"
        >
          <template #append>
            <el-button @click="sendMessage" :loading="loading">
              <el-icon><Position /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import request from '../utils/request'

const messages = ref([
  { role: 'assistant', content: 'Hello! I am your DeepSeek AI Assistant. How can I help you manage the factory today?' }
])
const inputMsg = ref('')
const loading = ref(false)

const sendMessage = async () => {
  if (!inputMsg.value.trim()) return
  
  const userText = inputMsg.value
  messages.value.push({ role: 'user', content: userText })
  inputMsg.value = ''
  loading.value = true
  
  try {
    const response = await request.post('/ai/chat', { prompt: userText })
    if (response.code === 200) {
      messages.value.push({ role: 'assistant', content: response.data })
    } else {
      messages.value.push({ role: 'assistant', content: 'Error: ' + response.msg })
    }
  } catch (error) {
    console.warn('Backend unavailable, using simulated response')
    messages.value.push({ 
      role: 'assistant', 
      content: `[Simulated Response]: You asked "${userText}".\n\nThe Spring Boot backend is currently unavailable (Maven dependencies are still downloading). When the backend is online and your DeepSeek API key is configured in application.yml, this message will be replaced by the actual AI response.`
    })
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.ai-container {
  height: calc(100vh - 120px);
  display: flex;
  justify-content: center;
}
.chat-box {
  width: 100%;
  max-width: 800px;
  display: flex;
  flex-direction: column;
  height: 100%;
}
.chat-header {
  padding: 20px;
  border-bottom: 1px solid var(--glass-border);
  display: flex;
  align-items: center;
  gap: 10px;
}
.ai-icon {
  font-size: 24px;
  color: #a78bfa;
}
.chat-header h3 {
  margin: 0;
  color: var(--text-primary);
}
.chat-history {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 15px;
}
.message {
  display: flex;
  max-width: 80%;
}
.message.user {
  align-self: flex-end;
}
.message.assistant {
  align-self: flex-start;
}
.message-content {
  padding: 12px 16px;
  border-radius: 12px;
  background: var(--glass-bg);
  border: 1px solid var(--glass-border);
  line-height: 1.5;
}
.message.user .message-content {
  background: rgba(59, 130, 246, 0.2);
  border-color: rgba(59, 130, 246, 0.4);
}
.chat-input {
  padding: 20px;
  border-top: 1px solid var(--glass-border);
}
:deep(.el-input-group__append) {
  background-color: #3b82f6 !important;
  color: white !important;
  border: none !important;
}
</style>