<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px"
              title="模拟器调用数据面同一转换管线（当前数据面生效快照版本与线上 /inner/v1/transform 完全一致），用于调试规则、译文、字段映射与日期格式化；数据面未启动时会返回连接失败。" />

    <el-card shadow="never" style="margin-bottom: 12px">
      <el-form :model="form" label-width="110px">
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="模拟路由">
              <el-input v-model="form.route" placeholder="如 /api/order/detail" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="响应 Content-Type">
              <el-select v-model="form.contentType" style="width: 100%">
                <el-option label="application/json" value="application/json" />
                <el-option label="text/plain" value="text/plain" />
                <el-option label="text/html" value="text/html" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="显式语言">
              <el-input v-model="form.locale" placeholder="如 en-US（最高优先级，可空）" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="Accept-Language">
              <el-input v-model="form.acceptLanguage" placeholder="如 zh-CN,en;q=0.8" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="路由默认语言">
              <el-input v-model="form.routeDefaultLocale" placeholder="可空" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="选项">
              <el-checkbox v-model="form.optOut">模拟 X-I18n: off（跳过转换）</el-checkbox>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="示例响应体">
          <el-input v-model="form.body" type="textarea" :rows="8" placeholder="粘贴上游返回的 JSON / 文本，可包含 $i18n{namespace.module.name}" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="running" @click="runSimulate">运行模拟</el-button>
          <el-button @click="resetForm">重置</el-button>
          <el-input v-model="sampleName" placeholder="样例名称" style="width: 200px; margin-left: 16px" />
          <el-button type="success" plain @click="handleSaveSample">保存样例</el-button>
          <el-button v-if="currentSampleId" @click="handleSaveAsNew">另存为新样例</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" v-if="result">
      <template #header>
        <div class="result-header">
          <span>模拟结果</span>
          <div>
            <el-tag :type="verdictType(result.verdict)" style="margin-right: 8px">{{ result.verdict }}</el-tag>
            <el-tag :type="result.changed ? 'success' : 'info'">changed: {{ result.changed }}</el-tag>
          </div>
        </div>
      </template>

      <el-descriptions :column="4" border size="small">
        <el-descriptions-item label="生效语言">{{ result.locale || '-' }}</el-descriptions-item>
        <el-descriptions-item label="快照版本">{{ result.version || '-' }}</el-descriptions-item>
        <el-descriptions-item label="命中规则">{{ result.ruleName || '-' }}（{{ result.ruleId ?? '-' }}）</el-descriptions-item>
        <el-descriptions-item label="转换模式">{{ result.mode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="规则命名空间">{{ (result.namespaces || []).join(', ') || '全部' }}</el-descriptions-item>
        <el-descriptions-item label="词条渲染">{{ result.markersResolved }}</el-descriptions-item>
        <el-descriptions-item label="字段映射命中">{{ result.mappingHits }}</el-descriptions-item>
        <el-descriptions-item label="格式化命中">{{ result.formatHits }}</el-descriptions-item>
        <el-descriptions-item label="缺失词条">{{ result.missingCount }}</el-descriptions-item>
        <el-descriptions-item label="耗时(ms)">{{ result.elapsedMs }}</el-descriptions-item>
      </el-descriptions>

      <div class="section-title" v-if="(result.resolvedKeys || []).length">渲染的词条</div>
      <div class="tags-row" v-if="(result.resolvedKeys || []).length">
        <el-tag v-for="k in result.resolvedKeys" :key="k" type="success" size="small">{{ k }}</el-tag>
      </div>
      <div class="section-title" v-if="(result.missingKeys || []).length">缺失的词条</div>
      <div class="tags-row" v-if="(result.missingKeys || []).length">
        <el-tag v-for="k in result.missingKeys" :key="k" type="danger" size="small">{{ k.replace(/\|/g, ' · ') }}</el-tag>
      </div>

      <el-row :gutter="12" style="margin-top: 8px">
        <el-col :span="12">
          <div class="section-title">响应头改写建议（Delta）</div>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="setHeaders">
              <div v-for="(v, k) in (result.setHeaders || {})" :key="k">{{ k }}: {{ v }}</div>
              <span v-if="!result.setHeaders || !Object.keys(result.setHeaders).length">-</span>
            </el-descriptions-item>
            <el-descriptions-item label="addVary">{{ (result.addVary || []).join(', ') || '-' }}</el-descriptions-item>
            <el-descriptions-item label="removeHeaders">{{ (result.removeHeaders || []).join(', ') || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-col>
        <el-col :span="12">
          <div class="section-title">最终返回 body</div>
          <el-input :model-value="prettyBody" type="textarea" :rows="12" readonly />
        </el-col>
      </el-row>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <template #header>已保存的调试样例</template>
      <el-table :data="samples" size="small" border>
        <el-table-column label="ID" prop="id" width="70" />
        <el-table-column label="名称" prop="name" min-width="160" />
        <el-table-column label="路由" prop="route" min-width="180" />
        <el-table-column label="Accept-Language" prop="acceptLanguage" width="150" />
        <el-table-column label="显式语言" prop="locale" width="100" />
        <el-table-column label="创建人" prop="createdBy" width="100" />
        <el-table-column label="创建时间" prop="createTime" width="180" />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button link type="primary" @click="loadSample(row)">加载</el-button>
            <el-button link type="danger" @click="handleDeleteSample(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!samples.length" description="暂无保存的样例" />
    </el-card>
  </div>
</template>

<script setup name="I18nSimulate">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  simulateTransform, listSimulateSamples, saveSimulateSample, deleteSimulateSample
} from '@/api/i18n'

const DEFAULT_BODY = `{
  "code": 0,
  "data": {
    "status": "PAID",
    "summary": "$i18n{order.items.summary; n=3}",
    "createdAt": "2026-12-22T09:30:00+08:00",
    "buttons": ["$i18n{order.action.cancel}", "$i18n{order.action.detail}"]
  }
}`

const running = ref(false)
const result = ref(null)
const samples = ref([])
const sampleName = ref('')
const currentSampleId = ref(null)
const form = ref(defaultForm())

function defaultForm() {
  return {
    route: '/api/order/detail',
    contentType: 'application/json',
    locale: '',
    acceptLanguage: 'en-US',
    userLocale: '',
    cookieLocale: '',
    routeDefaultLocale: '',
    optOut: false,
    body: DEFAULT_BODY
  }
}

const prettyBody = computed(() => {
  const raw = result.value ? result.value.body : ''
  if (!raw) return ''
  try {
    return JSON.stringify(JSON.parse(raw), null, 2)
  } catch (e) {
    return raw
  }
})

function verdictType(verdict) {
  if (verdict === 'hit') return 'success'
  if (verdict === 'miss') return 'info'
  if (verdict === 'degraded') return 'danger'
  return 'warning'
}

function buildPayload() {
  return {
    route: form.value.route || undefined,
    contentType: form.value.contentType || 'application/json',
    locale: form.value.locale || undefined,
    acceptLanguage: form.value.acceptLanguage || undefined,
    userLocale: form.value.userLocale || undefined,
    cookieLocale: form.value.cookieLocale || undefined,
    routeDefaultLocale: form.value.routeDefaultLocale || undefined,
    optOut: form.value.optOut,
    body: form.value.body || ''
  }
}

async function runSimulate() {
  running.value = true
  try {
    result.value = await simulateTransform(buildPayload())
  } finally {
    running.value = false
  }
}

function resetForm() {
  form.value = defaultForm()
  result.value = null
  currentSampleId.value = null
  sampleName.value = ''
}

async function loadSamples() {
  try {
    samples.value = (await listSimulateSamples()) || []
  } catch (e) {
    // ignore
  }
}

async function handleSaveSample() {
  if (!sampleName.value || !sampleName.value.trim()) {
    ElMessage.warning('请填写样例名称')
    return
  }
  await saveSimulateSample({
    id: currentSampleId.value || undefined,
    name: sampleName.value.trim(),
    ...buildPayload()
  })
  ElMessage.success('样例已保存')
  await loadSamples()
}

function handleSaveAsNew() {
  currentSampleId.value = null
  handleSaveSample()
}

function loadSample(row) {
  currentSampleId.value = row.id
  sampleName.value = row.name
  form.value = {
    route: row.route || '',
    contentType: row.contentType || 'application/json',
    locale: row.locale || '',
    acceptLanguage: row.acceptLanguage || '',
    userLocale: row.userLocale || '',
    cookieLocale: row.cookieLocale || '',
    routeDefaultLocale: row.routeDefaultLocale || '',
    optOut: !!row.optOut,
    body: row.body || ''
  }
  result.value = null
  ElMessage.success(`已加载样例：${row.name}`)
}

function handleDeleteSample(row) {
  ElMessageBox.confirm(`确定删除样例「${row.name}」吗？`, '提示', { type: 'warning' }).then(async () => {
    await deleteSimulateSample(row.id)
    if (currentSampleId.value === row.id) currentSampleId.value = null
    ElMessage.success('已删除')
    loadSamples()
  }).catch(() => {})
}

onMounted(loadSamples)
</script>

<style scoped>
.result-header { display: flex; align-items: center; justify-content: space-between; }
.section-title { font-weight: 600; margin: 10px 0 6px; }
.tags-row { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 8px; }
</style>
