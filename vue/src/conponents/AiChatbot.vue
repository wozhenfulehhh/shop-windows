<template>
  <div class="chatbot-container">
    <!-- 悬浮按钮 -->
    <div class="chat-button" @click="toggleChat" v-if="!isOpen">
      <i class="el-icon-chat-dot-round"></i>
      <span>智能客服</span>
    </div>

    <!-- 聊天窗口 -->
    <div class="chat-window" v-show="isOpen">
      <!-- 头部 -->
      <div class="chat-header">
        <span>🤖 AI 购物助手</span>
        <i class="el-icon-close" @click="toggleChat" style="cursor: pointer;"></i>
      </div>
      
      <!-- 消息区 -->
      <div class="chat-body" ref="chatBody">
        <div 
          v-for="(msg, index) in messages" :key="index" 
          :class="['message-wrapper', msg.role === 'user' ? 'user-msg' : 'ai-msg']"
        >
          <div class="message-content">
            <!-- 直接渲染文本或者支持markdown（此处简化为文本），可以使用v-html或者{{ msg.content }} -->
            <span v-if="msg.content">{{ msg.content }}</span>
            <span v-else class="loading-dots">...</span>
          </div>
        </div>
      </div>

      <!-- 输入区 -->
      <div class="chat-footer">
        <el-input 
          v-model="inputMsg" 
          placeholder="问点什么吧，比如推荐商品、退款规则..." 
          @keyup.enter.native="sendMessage"
          :disabled="isGenerating"
          size="small"
        >
          <template slot="append">
            <el-button @click="sendMessage" icon="el-icon-s-promotion" :disabled="isGenerating"></el-button>
          </template>
        </el-input>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "AiChatbot",
  data() {
    return {
      isOpen: false,
      inputMsg: "",
      isGenerating: false,
      messages: [
        { role: 'ai', content: '您好！我是您的智能导购助手，很高兴为您服务~ 您可以让我为您推荐热销商品、查询商品信息或了解退换货等平台规则哦。' }
      ]
    };
  },
  methods: {
    toggleChat() {
      this.isOpen = !this.isOpen;
      if (this.isOpen) {
        this.scrollToBottom();
      }
    },
    scrollToBottom() {
      this.$nextTick(() => {
        const chatBody = this.$refs.chatBody;
        if (chatBody) {
          chatBody.scrollTop = chatBody.scrollHeight;
        }
      });
    },
    async sendMessage() {
      if (!this.inputMsg.trim() || this.isGenerating) return;

      const userMessage = this.inputMsg.trim();
      this.inputMsg = "";
      
      // 添加用户消息
      this.messages.push({ role: 'user', content: userMessage });
      this.scrollToBottom();
      
      // 添加AI加载中消息（内容暂时为空）
      const aiMessageIndex = this.messages.length;
      this.messages.push({ role: 'ai', content: '' });
      this.scrollToBottom();

      this.isGenerating = true;

      try {
        // 由于需要携带Token（如果有的话）并支持流式接收 SSE 数据
        // fetch 原生支持流式获取 body()
        let token = "";
        let user = localStorage.getItem("user") ? JSON.parse(localStorage.getItem("user")) : {};
        if (user && user.token) {
          token = user.token;
        }
        
        const response = await fetch(`http://localhost:9999/ai/chat/stream?message=${encodeURIComponent(userMessage)}`, {
          method: 'GET',
          headers: {
            'token': token
          }
        });

        if (!response.ok) {
          throw new Error('网络请求异常');
        }

        // 读取流式数据
        const reader = response.body.getReader();
        const decoder = new TextDecoder("utf-8");

        while (true) {
          const { done, value } = await reader.read();
          if (done) break;
          
          let chunk = decoder.decode(value, { stream: true });
          
          // Spring AI 默认流式返回是以 "data: xxx\n\n" 格式的 SSE 数据
          // 这里做一个简单的处理提取实际文字
          // 真正的 SSE 会有 prefix 'data:'，所以我们需要正则或 split 提取
          const lines = chunk.split('\n');
          for (let line of lines) {
             if (line.startsWith('data:')) {
               const dataStr = line.replace('data:', '').trim();
               if (dataStr && dataStr !== '[DONE]') { // 这里假设 [DONE] 代表结束，如果有配置的话
                 // 很多大模型直接吐字，不做JSON包裹。
                 // 但出于兼容性，我们直接拼接，如果发现返回是JSON格式则取其字段
                 this.messages[aiMessageIndex].content += dataStr.replace(/\\n/g, '\n');
                 this.scrollToBottom();
               }
             } else if (line.trim() !== '') {
               // 有可能后端直接吐出来的是流式字符而不是严格的SSE data结构（根据各种底层框架实际行为）
               // 我们也可以选择直接累加（非data开头的话）。但要注意过滤各种空行。
               // 实际运行如果乱码可调整此处逻辑
             }
          }
           // 这里我们更简单一点，如果 /stream 返回的是标准的 reactor Flux<String>
           // Spring WebFlux 返回 SSE 时可能仅仅是纯文本块加上 data: 
           // 实际上上面逻辑就大致可以支持
        }
      } catch (error) {
        console.error(error);
        this.messages[aiMessageIndex].content = "抱歉，由于网络或模型原因，我暂时无法回答。";
      } finally {
        this.isGenerating = false;
        this.scrollToBottom();
      }
    }
  }
};
</script>

<style scoped>
.chatbot-container {
  position: fixed;
  right: 20px;
  bottom: 80px;
  z-index: 9999;
}

.chat-button {
  background-color: #409EFF;
  color: white;
  width: 120px;
  height: 45px;
  border-radius: 25px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  transition: all 0.3s;
}

.chat-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0,0,0,0.2);
}

.chat-button i {
  font-size: 20px;
  margin-right: 5px;
}

.chat-window {
  width: 350px;
  height: 500px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 5px 20px rgba(0,0,0,0.2);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-header {
  background-color: #409EFF;
  color: white;
  padding: 15px;
  font-weight: bold;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-body {
  flex: 1;
  padding: 15px;
  overflow-y: auto;
  background-color: #f5f7fa;
}

.message-wrapper {
  margin-bottom: 15px;
  display: flex;
}

.user-msg {
  justify-content: flex-end;
}

.ai-msg {
  justify-content: flex-start;
}

.message-content {
  max-width: 80%;
  padding: 10px 15px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.5;
  white-space: pre-wrap; /* 允许显示换行 */
  word-break: break-all;
}

.user-msg .message-content {
  background-color: #409EFF;
  color: white;
  border-bottom-right-radius: 0;
}

.ai-msg .message-content {
  background-color: white;
  color: #333;
  border: 1px solid #ebeef5;
  border-bottom-left-radius: 0;
}

.chat-footer {
  padding: 10px;
  background-color: white;
  border-top: 1px solid #ebeef5;
}

/* 简单的加载动画 */
.loading-dots {
  display: inline-block;
  animation: typing 1.5s infinite steps(4);
  font-weight: bold;
}

@keyframes typing {
  0% { content: "."; }
  33% { content: ".."; }
  66% { content: "..."; }
}
</style>
