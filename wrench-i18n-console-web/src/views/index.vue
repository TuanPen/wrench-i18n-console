<template>
  <div class="app-container home">
    <el-row :gutter="16">
      <el-col :xs="24" :sm="8">
        <el-card shadow="hover">
          <div class="stat-label">当前生效版本</div>
          <div class="stat-value">{{ pointer.activeVersion ? 'v' + pointer.activeVersion : '未发布' }}</div>
          <div class="stat-sub">上一版本：{{ pointer.previousVersion ? 'v' + pointer.previousVersion : '-' }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="8">
        <el-card shadow="hover">
          <div class="stat-label">应急总闸</div>
          <div class="stat-value">
            <el-tag :type="pointer.emergencyDisabled ? 'danger' : 'success'" size="large">
              {{ pointer.emergencyDisabled ? '已开启（按默认语言 en-US 渲染）' : '正常' }}
            </el-tag>
          </div>
          <div class="stat-sub">更新人：{{ pointer.updatedBy || '-' }} {{ formatTime(pointer.updateTime) }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="8">
        <el-card shadow="hover">
          <div class="stat-label">最新发布</div>
          <div class="stat-value">{{ latest ? 'v' + latest.version : '-' }}</div>
          <div class="stat-sub" v-if="latest">词条 {{ latest.keyCount || 0 }} 个 · 分片 {{ latest.shardCount || 0 }} 个</div>
          <div class="stat-sub" v-else>还没有发布记录</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="quick-card">
      <template #header><span>快捷入口</span></template>
      <div class="quick-links">
        <el-button type="primary" @click="$router.push('/i18n/keys')">词条与译文</el-button>
        <el-button @click="$router.push('/i18n/namespaces')">命名空间</el-button>
        <el-button @click="$router.push('/i18n/locales')">语言注册</el-button>
        <el-button @click="$router.push('/i18n/mappings')">映射集</el-button>
        <el-button @click="$router.push('/i18n/rules')">转换规则</el-button>
        <el-button @click="$router.push('/i18n/releases')">发布与回滚</el-button>
        <el-button @click="$router.push('/i18n/audits')">审计日志</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup name="Index">
import { ref, onMounted } from 'vue'
import { getPointer, listReleases } from '@/api/i18n'

const pointer = ref({})
const latest = ref(null)

function formatTime(v) {
  return v ? String(v).replace('T', ' ') : ''
}

async function loadData() {
  try {
    const [p, releases] = await Promise.all([getPointer(), listReleases()])
    pointer.value = p || {}
    const list = releases || []
    latest.value = list.length ? list[0] : null
  } catch (e) {
    // 错误提示由请求封装统一处理
  }
}

onMounted(loadData)
</script>

<style scoped>
.home .stat-label { color: #909399; font-size: 13px; }
.home .stat-value { font-size: 26px; font-weight: 600; margin: 10px 0 6px; }
.home .stat-sub { color: #909399; font-size: 12px; min-height: 18px; }
.home .quick-card { margin-top: 16px; }
.home .quick-links { display: flex; flex-wrap: wrap; gap: 10px; }
</style>
