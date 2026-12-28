<template>
  <div class="app-container home">
    <div class="dash-header">
      <div>
        <div class="dash-title">运行概览</div>
        <div class="dash-subtitle">
          作用域 {{ overview.scope || 'default' }} · 数据截至 {{ generatedText }} · 每 30 秒自动刷新
        </div>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="loadData(true)">刷新</el-button>
    </div>

    <el-skeleton v-if="!loaded && loading" :rows="6" animated />

    <el-result v-else-if="error && !groups.length" icon="warning" title="指标数据加载失败" :sub-title="error">
      <template #extra>
        <el-button type="primary" @click="loadData(true)">重新加载</el-button>
      </template>
    </el-result>

    <template v-else>
      <section v-for="group in groups" :key="group.key" class="metric-section" :class="'group-' + group.key">
        <div class="section-head">
          <span class="section-bar"></span>
          <span class="section-title">{{ group.title }}</span>
        </div>
        <el-row :gutter="16">
          <el-col v-for="card in group.cards" :key="card.code" :xs="24" :sm="24" :md="12">
            <div class="metric-card">
              <div class="card-head">
                <span class="metric-name">{{ card.name }}</span>
                <span class="status-pill" :class="'st-' + (card.statusType || 'info')">
                  <i class="status-dot"></i>{{ card.statusLabel || '—' }}
                </span>
              </div>
              <div class="metric-main">
                <span class="metric-value">{{ card.value }}</span>
                <span v-if="card.unit" class="metric-unit">{{ card.unit }}</span>
              </div>
              <div class="trend" :class="'tone-' + (card.trendTone || 'neutral')">
                <el-icon class="trend-icon"><component :is="trendIcons[card.trendDirection] || Minus" /></el-icon>
                <span>{{ card.trendText || '—' }}</span>
              </div>
              <div class="metric-desc" :title="card.description">{{ card.description || '—' }}</div>
              <div class="metric-foot">更新于 {{ formatTime(card.updatedAt) }}</div>
            </div>
          </el-col>
        </el-row>
      </section>
    </template>
  </div>
</template>

<script setup name="Index">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { Refresh, Top, Bottom, Minus } from '@element-plus/icons-vue'
import { getDashboardOverview } from '@/api/i18n'

const REFRESH_INTERVAL = 30000
const trendIcons = { up: Top, down: Bottom, flat: Minus }

const loading = ref(false)
const loaded = ref(false)
const error = ref('')
const overview = ref({ scope: 'default', generatedAt: null, groups: [] })
let refreshTimer = null

const groups = computed(() => overview.value.groups || [])
const generatedText = computed(() => formatTime(overview.value.generatedAt))

function formatTime(value) {
  if (!value) return '--'
  const text = String(value).replace('T', ' ')
  return text.length >= 19 ? text.slice(5, 19) : text
}

async function loadData(manual = false) {
  if (loading.value) return
  if (manual || !loaded.value) loading.value = true
  try {
    const data = await getDashboardOverview(overview.value.scope || 'default')
    overview.value = data || { groups: [] }
    loaded.value = true
    error.value = ''
  } catch (e) {
    if (!loaded.value) {
      error.value = (e && e.message) || '加载首页指标失败'
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
  refreshTimer = setInterval(() => loadData(false), REFRESH_INTERVAL)
})

onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
})
</script>

<style scoped>
.home { max-width: 1440px; }
.dash-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}
.dash-title { font-size: 18px; font-weight: 600; color: #303133; line-height: 26px; }
.dash-subtitle { margin-top: 4px; font-size: 12px; color: #909399; }

.metric-section { margin-bottom: 18px; }
.metric-section.group-system { --accent: #409eff; }
.metric-section.group-issue { --accent: #e6a23c; }
.metric-section.group-effect { --accent: #67c23a; }
.metric-section.group-performance { --accent: #13c2c2; }

.section-head { display: flex; align-items: center; gap: 8px; margin-bottom: 10px; }
.section-bar { width: 4px; height: 14px; border-radius: 2px; background: var(--accent); }
.section-title { font-size: 14px; font-weight: 600; color: #303133; }

.metric-card {
  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 164px;
  box-sizing: border-box;
  padding: 16px 18px 12px 20px;
  margin-bottom: 16px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
  transition: box-shadow .2s ease, border-color .2s ease;
}
.metric-card::before {
  content: "";
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: var(--accent);
}
.metric-card:hover { border-color: #e4e7ed; box-shadow: 0 4px 16px rgba(0, 0, 0, .08); }

.card-head { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.metric-name { font-size: 14px; color: #606266; line-height: 20px; }
.status-pill {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 0 8px;
  font-size: 12px;
  line-height: 20px;
  border-radius: 10px;
  white-space: nowrap;
}
.status-dot { display: inline-block; width: 6px; height: 6px; border-radius: 50%; background: currentColor; }
.st-success { color: #3d8b1f; background: #f0f9eb; }
.st-warning { color: #b88230; background: #fdf6ec; }
.st-danger { color: #c45656; background: #fef0f0; }
.st-info { color: #73767a; background: #f4f4f5; }

.metric-main { display: flex; align-items: baseline; gap: 6px; margin: 10px 0 4px; }
.metric-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  line-height: 36px;
  font-variant-numeric: tabular-nums;
}
.metric-unit { font-size: 13px; color: #909399; }

.trend { display: flex; align-items: center; gap: 4px; font-size: 12px; line-height: 18px; }
.trend-icon { font-size: 12px; }
.tone-positive { color: #67c23a; }
.tone-negative { color: #f56c6c; }
.tone-neutral { color: #909399; }

.metric-desc {
  display: -webkit-box;
  margin: 8px 0 10px;
  font-size: 12px;
  color: #606266;
  line-height: 18px;
  overflow: hidden;
  text-overflow: ellipsis;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.metric-foot {
  margin-top: auto;
  padding-top: 8px;
  border-top: 1px dashed #f0f2f5;
  font-size: 12px;
  color: #c0c4cc;
  line-height: 16px;
}

@media (max-width: 768px) {
  .dash-header { flex-direction: column; align-items: stretch; }
  .metric-value { font-size: 24px; }
}
</style>
