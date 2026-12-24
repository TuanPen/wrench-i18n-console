<template>
  <div class="app-container">
    <el-card shadow="never" class="pointer-card">
      <div class="pointer-row">
        <div class="pointer-item">
          <div class="label">当前生效版本</div>
          <div class="value">{{ pointer.activeVersion ? 'v' + pointer.activeVersion : '未发布' }}</div>
        </div>
        <div class="pointer-item">
          <div class="label">上一版本</div>
          <div class="value">{{ pointer.previousVersion ? 'v' + pointer.previousVersion : '-' }}</div>
        </div>
        <div class="pointer-item">
          <div class="label">应急总闸</div>
          <div class="value">
            <el-tag :type="pointer.emergencyDisabled ? 'danger' : 'success'">
              {{ pointer.emergencyDisabled ? '已开启（统一按默认语言 en-US 渲染）' : '正常' }}
            </el-tag>
          </div>
        </div>
        <div class="pointer-item">
          <div class="label">最近更新</div>
          <div class="value small">{{ pointer.updatedBy || '-' }} · {{ pointer.updateTime || '-' }}</div>
        </div>
        <div class="pointer-actions">
          <el-button type="primary" @click="handlePublish">发布新版本</el-button>
          <el-button @click="handleValidate">发布校验</el-button>
          <el-button @click="openDiff">版本对比</el-button>
          <el-button :type="pointer.emergencyDisabled ? 'success' : 'danger'" plain @click="toggleEmergency">
            {{ pointer.emergencyDisabled ? '关闭应急总闸' : '开启应急总闸' }}
          </el-button>
          <el-button @click="loadAll">刷新</el-button>
        </div>
      </div>
    </el-card>

    <el-table v-loading="loading" :data="releases" border style="margin-top: 16px">
      <el-table-column label="版本" prop="version" width="80" />
      <el-table-column label="状态" prop="status" width="110">
        <template #default="{ row }">
          <el-tag :type="row.status === 'READY' ? 'success' : (row.status === 'FAILED' ? 'danger' : 'warning')">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="词条数" prop="keyCount" width="90" />
      <el-table-column label="分片数" prop="shardCount" width="90" />
      <el-table-column label="清单校验和" prop="manifestChecksum" min-width="180" show-overflow-tooltip />
      <el-table-column label="发布人" prop="createdBy" width="110" />
      <el-table-column label="发布时间" prop="createTime" width="180" />
      <el-table-column label="备注" prop="note" min-width="160" show-overflow-tooltip />
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button link type="warning" :disabled="row.status !== 'READY' || row.version === pointer.activeVersion" @click="handleRollback(row)">回滚到此版本</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="publishOpen" title="发布新版本" width="480px" append-to-body>
      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px"
                title="发布会依次执行门禁校验并生成不可变快照，随后自动切换生效指针；数据面会在轮询周期内自动生效。" />
      <el-form label-width="80px">
        <el-form-item label="发布备注">
          <el-input v-model="publishNote" type="textarea" :rows="3" placeholder="本次发布说明，可空" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="publishOpen = false">取消</el-button>
        <el-button type="primary" :loading="publishing" @click="confirmPublish">确认发布</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="diffOpen" title="版本内容对比" width="860px" append-to-body>
      <el-form :inline="true">
        <el-form-item label="基准版本">
          <el-select v-model="diffFrom" style="width: 130px">
            <el-option v-for="r in readyReleases" :key="r.version" :label="'v' + r.version" :value="r.version" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标版本">
          <el-select v-model="diffTo" style="width: 130px">
            <el-option v-for="r in readyReleases" :key="r.version" :label="'v' + r.version" :value="r.version" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadDiff">对比</el-button>
        </el-form-item>
      </el-form>
      <div v-if="diff">
        <el-descriptions :column="3" border size="small">
          <el-descriptions-item label="新增词条">{{ diff.addedKeys.length }}</el-descriptions-item>
          <el-descriptions-item label="删除词条">{{ diff.removedKeys.length }}</el-descriptions-item>
          <el-descriptions-item label="译文变化">{{ diff.translationChanges.length }}</el-descriptions-item>
          <el-descriptions-item label="规则变化">{{ diff.rulesChanged ? '有变化' : '无变化' }}</el-descriptions-item>
          <el-descriptions-item label="映射集新增/删除">
            {{ diff.addedMappingSets.length }} / {{ diff.removedMappingSets.length }}
          </el-descriptions-item>
          <el-descriptions-item label="映射集内容变化">{{ diff.changedMappingSets.length }}</el-descriptions-item>
        </el-descriptions>
        <div v-if="diff.addedKeys.length" class="section-title">新增词条</div>
        <div v-if="diff.addedKeys.length" class="diff-tags">
          <el-tag v-for="k in diff.addedKeys" :key="k" type="success" size="small">{{ k }}</el-tag>
        </div>
        <div v-if="diff.removedKeys.length" class="section-title">删除词条</div>
        <div v-if="diff.removedKeys.length" class="diff-tags">
          <el-tag v-for="k in diff.removedKeys" :key="k" type="danger" size="small">{{ k }}</el-tag>
        </div>
        <div v-if="diff.translationChanges.length" class="section-title">译文变化</div>
        <el-table v-if="diff.translationChanges.length" :data="diff.translationChanges" size="small" border max-height="320">
          <el-table-column label="Key" prop="fullKey" min-width="200" show-overflow-tooltip />
          <el-table-column label="语言" prop="locale" width="90" />
          <el-table-column label="变更前" prop="before" min-width="180" show-overflow-tooltip />
          <el-table-column label="变更后" prop="after" min-width="180" show-overflow-tooltip />
        </el-table>
      </div>
    </el-dialog>

    <el-dialog v-model="reportOpen" title="发布校验结果" width="560px" append-to-body>
      <el-result :icon="report.passed ? 'success' : 'error'"
                 :title="report.passed ? '校验通过' : '校验未通过'"
                 :sub-title="report.passed ? '可以发布' : '请根据错误项修正后再发布'">
      </el-result>
      <div v-if="(report.errors || []).length">
        <div class="section-title">错误</div>
        <ul class="report-list error"><li v-for="(e, i) in report.errors" :key="i">{{ e }}</li></ul>
      </div>
      <div v-if="(report.warnings || []).length">
        <div class="section-title">告警</div>
        <ul class="report-list"><li v-for="(w, i) in report.warnings" :key="i">{{ w }}</li></ul>
      </div>
      <template #footer><el-button type="primary" @click="reportOpen = false">知道了</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup name="I18nRelease">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getPointer, listReleases, validateRelease, publishRelease, rollbackRelease,
  emergencyDisable, emergencyEnable, getReleaseDiff
} from '@/api/i18n'
import { computed } from 'vue'

const loading = ref(false)
const publishing = ref(false)
const publishOpen = ref(false)
const publishNote = ref('')
const reportOpen = ref(false)
const diffOpen = ref(false)
const diffFrom = ref(null)
const diffTo = ref(null)
const diff = ref(null)
const report = ref({ passed: false, errors: [], warnings: [] })
const pointer = ref({})
const releases = ref([])
const readyReleases = computed(() => (releases.value || []).filter(r => r.status === 'READY')
  .sort((a, b) => b.version - a.version))

async function loadAll() {
  loading.value = true
  try {
    const [p, rs] = await Promise.all([getPointer(), listReleases()])
    pointer.value = p || {}
    releases.value = rs || []
  } finally {
    loading.value = false
  }
}

async function handleValidate() {
  const res = await validateRelease()
  report.value = res || { passed: false, errors: [], warnings: [] }
  reportOpen.value = true
}

async function handlePublish() {
  publishNote.value = ''
  publishOpen.value = true
}

async function confirmPublish() {
  publishing.value = true
  try {
    await publishRelease(publishNote.value)
    ElMessage.success('发布成功')
    publishOpen.value = false
    await loadAll()
  } finally {
    publishing.value = false
  }
}

function handleRollback(row) {
  ElMessageBox.confirm(`确定把生效版本回滚到 v${row.version} 吗？`, '回滚确认', { type: 'warning' }).then(async () => {
    await rollbackRelease(row.version)
    ElMessage.success(`已回滚到 v${row.version}`)
    loadAll()
  }).catch(() => {})
}

function toggleEmergency() {
  const target = !pointer.value.emergencyDisabled
  if (target) {
    ElMessageBox.prompt('开启后数据面会忽略请求语言与规则，统一按默认语言 en-US 渲染（不返回原始标记）；确定开启应急总闸吗？',
      '应急总闸', {
        type: 'warning',
        inputPlaceholder: '请填写开启原因（必填）',
        inputValidator: (value) => (value && value.trim() ? true : '请填写开启原因')
      }).then(async ({ value }) => {
      await emergencyDisable(value.trim())
      ElMessage.success('开启成功')
      loadAll()
    }).catch(() => {})
    return
  }
  ElMessageBox.confirm('确定关闭应急总闸并恢复正常翻译吗？', '应急总闸', { type: 'warning' }).then(async () => {
    await emergencyEnable()
    ElMessage.success('关闭成功')
    loadAll()
  }).catch(() => {})
}

function openDiff() {
  const ready = readyReleases.value
  diffFrom.value = ready.length > 1 ? ready[1].version : (ready[0] && ready[0].version) || null
  diffTo.value = ready.length ? ready[0].version : null
  diff.value = null
  diffOpen.value = true
  if (diffFrom.value && diffTo.value) loadDiff()
}

async function loadDiff() {
  if (!diffFrom.value || !diffTo.value) return
  diff.value = await getReleaseDiff(diffFrom.value, diffTo.value)
}

onMounted(loadAll)
</script>

<style scoped>
.pointer-card .pointer-row { display: flex; flex-wrap: wrap; align-items: center; gap: 28px; }
.pointer-card .label { color: #909399; font-size: 12px; margin-bottom: 6px; }
.pointer-card .value { font-size: 20px; font-weight: 600; }
.pointer-card .value.small { font-size: 13px; font-weight: 400; }
.pointer-actions { margin-left: auto; display: flex; flex-wrap: wrap; gap: 8px; }
.section-title { font-weight: 600; margin: 8px 0 4px; }
.report-list { margin: 0 0 8px 18px; padding: 0; font-size: 13px; }
.report-list.error { color: #f56c6c; }
.diff-tags { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 8px; }
</style>
