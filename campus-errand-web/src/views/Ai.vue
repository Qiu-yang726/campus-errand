<template>
  <div class="page">
    <div class="card" style="max-width:820px">
      <div class="card-title">智能客服</div>
      <div class="chat-box" ref="boxRef">
        <div v-for="(m, i) in messages" :key="i" class="chat-row" :class="{ mine: m.role === 'user' }">
          <div class="bubble">{{ m.content }}</div>
        </div>
        <div v-if="loading" class="chat-row"><div class="bubble">正在思考...</div></div>
      </div>
      <div class="quick-row">
        <button v-for="q in quickQuestions" :key="q" @click="ask(q)" :disabled="loading">{{ q }}</button>
      </div>
      <div style="display:flex;gap:8px;margin-top:12px">
        <el-input v-model="input" placeholder="请输入问题，例如：订单一直没人接怎么办？"
                  @keyup.enter="send" :disabled="loading" />
        <el-button type="primary" @click="send" :loading="loading">发送</el-button>
      </div>
      <p class="hint">提示：AI 回答基于平台规则生成，涉及资金与纠纷请以人工客服处理结果为准。</p>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { aiChat } from '@/api'

const messages = ref([{ role: 'assistant', content: '你好，我是帮帮跑智能客服，有什么可以帮你？' }])
const input = ref('')
const loading = ref(false)
const sessionId = ref('')
const boxRef = ref(null)
const quickQuestions = ['订单一直没人接怎么办？', '如何成为跑腿员？', '信用分怎么计算？', '取消订单会退款吗？']

const scrollBottom = async () => {
  await nextTick()
  if (boxRef.value) { boxRef.value.scrollTop = boxRef.value.scrollHeight }
}

const send = async () => {
  const text = input.value.trim()
  if (!text || loading.value) return
  input.value = ''
  await ask(text)
}

const ask = async text => {
  if (!text || loading.value) return
  messages.value.push({ role: 'user', content: text })
  loading.value = true
  scrollBottom()
  try {
    const data = await aiChat({ sessionId: sessionId.value, content: text })
    sessionId.value = data.sessionId
    messages.value.push({ role: 'assistant', content: data.reply })
  } catch (e) {
    messages.value.push({ role: 'assistant', content: '网络异常，请稍后再试。' })
  } finally {
    loading.value = false
    scrollBottom()
  }
}
</script>

<style scoped>
.quick-row { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 12px; }
.quick-row button {
  border: 1px solid var(--app-border);
  background: #fff;
  color: var(--app-text-regular);
  border-radius: 999px;
  padding: 5px 12px;
  font-size: 12px;
  cursor: pointer;
}
.quick-row button:hover:not(:disabled) { border-color: var(--app-primary); color: var(--app-primary); }
.hint { color: var(--app-muted); font-size: 12px; margin-top: 10px; }
</style>
