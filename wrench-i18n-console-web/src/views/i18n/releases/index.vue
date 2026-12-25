<template>
  <div class="app-container">
    <div class="scope-bar">
      <span class="scope-label">发布作用域：</span>
      <el-select v-model="currentScope" style="width: 240px" @change="onScopeChange">
        <el-option v-for="s in scopes" :key="s.scope" :value="s.scope"
                   :label="`${s.scope}${s.name ? ' · ' + s.name : ''}`" :disabled="s.enabled === false" />
      </el-select>
      <span class="scope-tip">每个作用域独立发布、回滚与应急总闸；数据面通过 wrench.i18n.sidecar.release-scope 绑定</span>
    </div>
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
            <div v-if="pointer.emergencyDisabled" class="emergency-meta">
              <span v-if="pointer.emergencyReason">原因：{{ pointer.emergencyReason }}</span>
              <span v-if="pointer.emergencyUntil"> · 到期：{{ formatTime(pointer.emergencyUntil) }}</span>
            </div>
          </div>
        </div>
        <div class="pointer-item">
          <div class="label">最近更新</div>
          <div class="value small">{{ pointer.updatedBy || '-' }} · {{ formatTime(pointer.updateTime) || '-' }}</div>
        </div>
        <div class="pointer-actions">
          <el-button type="primary" @click="handlePublish">发布新版本</el-button>
          <el-button @click="handleValidate">发布校验</el-button>
          <el-button @click="openDiff">版本对比</el-button>
          <el-button @click="openDraftDiff">草稿对比</el-button>
          <el-button v-hasPermi="['i18n:release:publish']" @click="openSubmitApproval">提交审批</el-button>
          <el-button @click="openApprovals">审批列表</el-button>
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
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="warning" :disabled="row.status !== 'READY' || row.version === pointer.activeVersion" @click="handleRollback(row)">回滚到此版本</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="publishOpen" title="发布新版本" width="520px" append-to-body>
      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px"
                title="发布会依次执行门禁校验并生成不可变快照，随后自动切换生效指针；数据面会在轮询周期内自动生效。" />
      <el-alert v-if="pointer.requireApproval" type="warning" :closable="false" show-icon style="margin-bottom: 12px"
                title="当前已开启发布审批开关：必须选择审批通过且内容未变化的审批单，发布时校验草稿指纹。" />
      <el-form label-width="90px">
        <el-form-item v-if="pointer.requireApproval" label="审批单">
          <el-select v-model="publishApprovalId" placeholder="选择已通过的审批单" style="width: 100%">
            <el-option v-for="a in approvedApprovals" :key="a.id"
                       :label="`#${a.id} ${a.requestedBy} · ${a.note || '无说明'}`" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布备注">
          <el-input v-model="publishNote" type="textarea" :rows="3" placeholder="本次发布说明，可空" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="publishOpen = false">取消</el-button>
        <el-button type="primary" :loading="publishing" @click="confirmPublish">确认发布</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="approvalOpen" title="提交发布审批" width="520px" append-to-body>
      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px"
                title="提交时记录当前草稿内容指纹；审批通过后若草稿有改动，发布会被拒绝并要求重新提交审批。" />
      <el-form label-width="100px">
        <el-form-item label="申请说明">
          <el-input v-model="approvalNote" type="textarea" :rows="3" placeholder="本次发布内容说明" />
        </el-form-item>
        <el-form-item label="定时发布">
          <el-date-picker v-model="approvalPublishAt" type="datetime" style="width: 100%"
                          value-format="YYYY-MM-DDTHH:mm:ss" placeholder="留空表示审批通过后手动发布" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approvalOpen = false">取消</el-button>
        <el-button type="primary" :loading="submittingApproval" @click="confirmSubmitApproval">提交审批</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="approvalsOpen" title="发布审批与定时发布" width="1040px" append-to-body>
      <div style="margin-bottom: 8px; display: flex; justify-content: space-between; align-items: center">
        <el-alert type="info" :closable="false" show-icon style="flex: 1; margin-right: 12px"
                  title="审批人不能与申请人相同；定时发布由控制台维护任务扫描执行，草稿变化会导致定时发布失败并记录原因。" />
        <el-button @click="loadApprovals">刷新</el-button>
      </div>
      <el-table :data="approvals" border size="small" max-height="460">
        <el-table-column label="ID" prop="id" width="60" />
        <el-table-column label="状态" prop="status" width="100">
          <template #default="{ row }">
            <el-tag :type="approvalTagType(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="说明" prop="note" min-width="150" show-overflow-tooltip />
        <el-table-column label="申请人 / 时间" width="180">
          <template #default="{ row }">
            <div>{{ row.requestedBy }}</div>
            <div class="sub-text">{{ formatTime(row.requestedAt) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="审批人 / 时间" width="180">
          <template #default="{ row }">
            <div>{{ row.approvedBy || '-' }}</div>
            <div class="sub-text">{{ formatTime(row.approvedAt) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="定时发布" width="210">
          <template #default="{ row }">
            <div v-if="row.publishAt">{{ formatTime(row.publishAt) }}</div>
            <div v-if="row.scheduleStatus" class="sub-text">{{ row.scheduleStatus }}</div>
            <div v-if="row.scheduleError" class="error-text">{{ row.scheduleError }}</div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button v-hasPermi="['i18n:release:approve']" link type="success" @click="handleApprove(row)">通过</el-button>
              <el-button v-hasPermi="['i18n:release:approve']" link type="danger" @click="handleReject(row)">驳回</el-button>
            </template>
            <el-button v-if="row.status === 'PENDING' || row.status === 'APPROVED'" v-hasPermi="['i18n:release:publish']"
                       link type="warning" @click="handleCancelApproval(row)">取消</el-button>
            <el-button v-if="row.status === 'APPROVED' && !row.publishAt" v-hasPermi="['i18n:release:publish']"
                       link type="primary" @click="quickPublishFromApproval(row)">立即发布</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="diffOpen" :title="diffMode === 'draft' ? `草稿 vs 生效版本${pointer.activeVersion ? ' v' + pointer.activeVersion : ''}` : '版本内容对比'" width="900px" append-to-body>
      <el-form v-if="diffMode === 'versions'" :inline="true">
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
      <el-alert v-else type="info" :closable="false" show-icon style="margin-bottom: 12px"
                title="基准为当前生效版本快照，目标为当前数据库草稿（与发布时构建逻辑一致）；用于发布前确认变更。" />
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
        <el-empty v-if="!diff.addedKeys.length && !diff.removedKeys.length && !diff.translationChanges.length && !diff.rulesChanged && !diff.addedMappingSets.length && !diff.removedMappingSets.length && !diff.changedMappingSets.length" description="草稿与基准版本内容一致" />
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

    <el-dialog v-model="emergencyOpen" title="开启应急总闸" width="520px" append-to-body>
      <el-alert type="warning" :closable="false" show-icon style="margin-bottom: 12px"
                title="开启后数据面会忽略请求语言与规则，统一按默认语言 en-US 渲染（不返回原始标记）；建议填写到期时间以便自动恢复。" />
      <el-form label-width="90px">
        <el-form-item label="开启原因">
          <el-input v-model="emergencyReason" type="textarea" :rows="2" placeholder="必填，写入审计" />
        </el-form-item>
        <el-form-item label="到期时间">
          <el-date-picker v-model="emergencyUntil" type="datetime" style="width: 100%"
                          value-format="YYYY-MM-DDTHH:mm:ss" placeholder="可选，到期自动关闭应急总闸" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="emergencyOpen = false">取消</el-button>
        <el-button type="danger" :loading="emergencySubmitting" @click="confirmEmergency">确认开启</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="I18nRelease">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getPointer, listReleases, validateRelease, publishRelease, rollbackRelease,
  emergencyDisable, emergencyEnable, getReleaseDiff, getDraftDiff,
  listApprovals, submitApproval, approveApproval, rejectApproval, cancelApproval, listScopes
} from '@/api/i18n'

const loading = ref(false)
const scopes = ref([])
const currentScope = ref('default')
const publishing = ref(false)
const publishOpen = ref(false)
const publishNote = ref('')
const publishApprovalId = ref(null)
const reportOpen = ref(false)
const diffOpen = ref(false)
const diffMode = ref('versions')
const diffFrom = ref(null)
const diffTo = ref(null)
const diff = ref(null)
const report = ref({ passed: false, errors: [], warnings: [] })
const pointer = ref({})
const releases = ref([])
const approvals = ref([])
const approvalOpen = ref(false)
const approvalsOpen = ref(false)
const approvalNote = ref('')
const approvalPublishAt = ref(null)
const submittingApproval = ref(false)
const emergencyOpen = ref(false)
const emergencyReason = ref('')
const emergencyUntil = ref(null)
const emergencySubmitting = ref(false)

const readyReleases = computed(() => (releases.value || []).filter(r => r.status === 'READY')
  .sort((a, b) => b.version - a.version))
const approvedApprovals = computed(() => (approvals.value || []).filter(a => a.status === 'APPROVED'))

function formatTime(v) {
  return v ? String(v).replace('T', ' ') : ''
}

function approvalTagType(status) {
  if (status === 'APPROVED') return 'success'
  if (status === 'PENDING') return 'warning'
  if (status === 'USED') return 'info'
  if (status === 'REJECTED') return 'danger'
  return 'info'
}

async function loadScopes() {
  try {
    const list = (await listScopes()) || []
    scopes.value = list
    if (list.length && !list.some(s => s.scope === currentScope.value)) {
      currentScope.value = list[0].scope
    }
  } catch (e) {
    scopes.value = [{ scope: 'default', name: '默认作用域', enabled: true }]
  }
}

function onScopeChange() {
  diff.value = null
  loadAll()
}

async function loadAll() {
  loading.value = true
  try {
    const [p, rs, as] = await Promise.all([
      getPointer(currentScope.value),
      listReleases(currentScope.value),
      listApprovals(50, currentScope.value).catch(() => [])
    ])
    pointer.value = p || {}
    releases.value = rs || []
    approvals.value = as || []
  } finally {
    loading.value = false
  }
}

async function loadApprovals() {
  try {
    approvals.value = (await listApprovals(50, currentScope.value)) || []
  } catch (e) {
    // ignore
  }
}

async function handleValidate() {
  const res = await validateRelease(currentScope.value)
  report.value = res || { passed: false, errors: [], warnings: [] }
  reportOpen.value = true
}

function handlePublish() {
  publishNote.value = ''
  publishApprovalId.value = approvedApprovals.value.length ? approvedApprovals.value[0].id : null
  publishOpen.value = true
}

async function confirmPublish() {
  if (pointer.value.requireApproval && !publishApprovalId.value) {
    ElMessage.warning('请选择已通过的审批单，或先提交发布审批')
    return
  }
  publishing.value = true
  try {
    await publishRelease(publishNote.value, publishApprovalId.value || undefined, currentScope.value)
    ElMessage.success('发布成功')
    publishOpen.value = false
    await loadAll()
  } finally {
    publishing.value = false
  }
}

function handleRollback(row) {
  ElMessageBox.prompt(`回滚到 v${row.version} 的原因（必填，写入审计）`, '回滚确认', {
    type: 'warning',
    inputPlaceholder: '如：生产译文异常回退',
    inputValidator: (value) => (value && value.trim() ? true : '请填写回滚原因')
  }).then(async ({ value }) => {
    await rollbackRelease(row.version, value.trim(), currentScope.value)
    ElMessage.success(`已回滚到 v${row.version}`)
    loadAll()
  }).catch(() => {})
}

function toggleEmergency() {
  if (pointer.value.emergencyDisabled) {
    ElMessageBox.confirm('确定关闭应急总闸并恢复正常翻译吗？', '应急总闸', { type: 'warning' }).then(async () => {
      await emergencyEnable(currentScope.value)
      ElMessage.success('关闭成功')
      loadAll()
    }).catch(() => {})
    return
  }
  emergencyReason.value = ''
  emergencyUntil.value = null
  emergencyOpen.value = true
}

async function confirmEmergency() {
  if (!emergencyReason.value || !emergencyReason.value.trim()) {
    ElMessage.warning('请填写开启原因')
    return
  }
  emergencySubmitting.value = true
  try {
    await emergencyDisable(emergencyReason.value.trim(), emergencyUntil.value || undefined, currentScope.value)
    ElMessage.success('开启成功')
    emergencyOpen.value = false
    loadAll()
  } finally {
    emergencySubmitting.value = false
  }
}

function openSubmitApproval() {
  approvalNote.value = ''
  approvalPublishAt.value = null
  approvalOpen.value = true
}

async function confirmSubmitApproval() {
  submittingApproval.value = true
  try {
    await submitApproval(approvalNote.value, approvalPublishAt.value || undefined, currentScope.value)
    ElMessage.success('已提交审批')
    approvalOpen.value = false
    await loadAll()
  } finally {
    submittingApproval.value = false
  }
}

function openApprovals() {
  approvalsOpen.value = true
  loadApprovals()
}

function handleApprove(row) {
  ElMessageBox.prompt(`审批通过 #${row.id}（可填写审批说明）`, '发布审批', {
    inputPlaceholder: '审批说明，可空',
    inputValue: ''
  }).then(async ({ value }) => {
    await approveApproval(row.id, value || '')
    ElMessage.success('已通过')
    loadAll()
  }).catch(() => {})
}

function handleReject(row) {
  ElMessageBox.prompt(`驳回 #${row.id} 的原因`, '发布审批', {
    inputPlaceholder: '驳回原因，可空',
    inputValue: ''
  }).then(async ({ value }) => {
    await rejectApproval(row.id, value || '')
    ElMessage.success('已驳回')
    loadAll()
  }).catch(() => {})
}

function handleCancelApproval(row) {
  ElMessageBox.confirm(`确定取消审批单 #${row.id} 吗？`, '提示', { type: 'warning' }).then(async () => {
    await cancelApproval(row.id)
    ElMessage.success('已取消')
    loadAll()
  }).catch(() => {})
}

function quickPublishFromApproval(row) {
  publishApprovalId.value = row.id
  publishNote.value = row.note || ''
  publishOpen.value = true
}

function openDiff() {
  diffMode.value = 'versions'
  const ready = readyReleases.value
  diffFrom.value = ready.length > 1 ? ready[1].version : (ready[0] && ready[0].version) || null
  diffTo.value = ready.length ? ready[0].version : null
  diff.value = null
  diffOpen.value = true
  if (diffFrom.value && diffTo.value) loadDiff()
}

function openDraftDiff() {
  diffMode.value = 'draft'
  diff.value = null
  diffOpen.value = true
  loadDiff()
}

async function loadDiff() {
  if (diffMode.value === 'draft') {
    diff.value = await getDraftDiff(pointer.value.activeVersion || undefined, currentScope.value)
    return
  }
  if (!diffFrom.value || !diffTo.value) return
  diff.value = await getReleaseDiff(diffFrom.value, diffTo.value, currentScope.value)
}

onMounted(async () => {
  await loadScopes()
  await loadAll()
})
</script>

<style scoped>
.scope-bar { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; flex-wrap: wrap; }
.scope-label { font-weight: 600; }
.scope-tip { color: #909399; font-size: 12px; }
.pointer-card .pointer-row { display: flex; flex-wrap: wrap; align-items: center; gap: 28px; }
.pointer-card .label { color: #909399; font-size: 12px; margin-bottom: 6px; }
.pointer-card .value { font-size: 20px; font-weight: 600; }
.pointer-card .value.small { font-size: 13px; font-weight: 400; }
.emergency-meta { font-size: 12px; font-weight: 400; color: #e6a23c; margin-top: 4px; max-width: 320px; }
.pointer-actions { margin-left: auto; display: flex; flex-wrap: wrap; gap: 8px; }
.section-title { font-weight: 600; margin: 8px 0 4px; }
.report-list { margin: 0 0 8px 18px; padding: 0; font-size: 13px; }
.report-list.error { color: #f56c6c; }
.diff-tags { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 8px; }
.sub-text { color: #909399; font-size: 12px; }
.error-text { color: #f56c6c; font-size: 12px; }
</style>
