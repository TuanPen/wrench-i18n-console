<template>
  <div v-if="visible" class="emergency-banner">
    <div class="banner-main">
      <span class="banner-title">应急总闸已开启</span>
      <span>当前所有可翻译响应统一按默认语言 en-US 渲染（不返回原始标记）。</span>
      <span v-if="pointer.emergencyReason">原因：{{ pointer.emergencyReason }}</span>
      <span v-if="pointer.emergencyUntil">
        计划于 {{ formatTime(pointer.emergencyUntil) }} 自动恢复（剩余 {{ remainingText }}）
      </span>
    </div>
    <el-button link type="primary" @click="load">刷新</el-button>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { getPointerStatus } from '@/api/i18n'
import useUserStore from '@/store/modules/user'

const userStore = useUserStore()
const pointer = ref({})
const now = ref(Date.now())
let pollTimer = null
let tickTimer = null

const visible = computed(() => !!pointer.value.emergencyDisabled)

const remainingText = computed(() => {
  if (!pointer.value.emergencyUntil) return ''
  const end = parseTime(pointer.value.emergencyUntil)
  const diff = Math.max(0, end - now.value)
  if (!end) return ''
  const totalSeconds = Math.floor(diff / 1000)
  const h = Math.floor(totalSeconds / 3600)
  const m = Math.floor((totalSeconds % 3600) / 60)
  const s = totalSeconds % 60
  return h > 0 ? `${h}小时${m}分` : (m > 0 ? `${m}分${s}秒` : `${s}秒`)
})

function parseTime(value) {
  if (!value) return 0
  return new Date(String(value).replace(' ', 'T')).getTime()
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ') : ''
}

async function load() {
  // 首次登录强制改密期间后端会拒绝除改密外的接口，此时不轮询，避免无意义的 403
  if (userStore.forceChangePwd) return
  try {
    pointer.value = (await getPointerStatus()) || {}
  } catch (e) {
    // 静默失败，不干扰页面
  }
}

function startPolling() {
  if (pollTimer) return
  load()
  pollTimer = setInterval(load, 30000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

watch(() => userStore.forceChangePwd, (forced) => {
  if (forced) {
    stopPolling()
    pointer.value = {}
  } else {
    startPolling()
  }
}, { immediate: true })

onMounted(() => {
  // forceChangePwd 为 false 时由 watch(immediate) 启动轮询，无需重复触发
  tickTimer = setInterval(() => { now.value = Date.now() }, 5000)
})

onUnmounted(() => {
  stopPolling()
  if (tickTimer) clearInterval(tickTimer)
})
</script>

<style scoped>
.emergency-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: 0 0 12px;
  padding: 10px 16px;
  background: #fef0f0;
  border: 1px solid #fbc4c4;
  border-radius: 4px;
  color: #c45656;
  font-size: 13px;
}
.banner-main { display: flex; flex-wrap: wrap; gap: 12px; align-items: center; }
.banner-title { font-weight: 700; }
</style>
