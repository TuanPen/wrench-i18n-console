<template>
  <div class="app-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="术语库" name="glossary">
        <el-form :inline="true">
          <el-form-item label="命名空间"><el-input v-model="glossaryQuery.namespace" clearable style="width: 150px" /></el-form-item>
          <el-form-item label="语言">
            <el-select v-model="glossaryQuery.locale" clearable filterable style="width: 160px">
              <el-option v-for="l in enabledLocales" :key="l.localeTag" :label="localeLabel(l.localeTag)" :value="l.localeTag" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button @click="loadGlossary">查询</el-button>
            <el-button type="primary" v-hasPermi="['i18n:collab:edit']" @click="openGlossary()">新增术语</el-button>
          </el-form-item>
        </el-form>
        <el-alert type="info" :closable="false" show-icon style="margin-bottom: 10px"
                  title="优选术语在默认语言译文中出现时，发布校验要求目标语言译文包含指定译法；翻译记忆与机翻结果仅供参考。" />
        <el-table v-loading="loading" :data="glossary" border>
          <el-table-column label="命名空间" prop="namespace" width="130" />
          <el-table-column label="源术语" prop="sourceTerm" min-width="160" />
          <el-table-column label="目标语言" prop="locale" width="110" />
          <el-table-column label="目标术语" prop="targetTerm" min-width="160" />
          <el-table-column label="优选" width="80">
            <template #default="{ row }"><el-tag :type="row.preferred ? 'danger' : 'info'">{{ row.preferred ? '优选' : '参考' }}</el-tag></template>
          </el-table-column>
          <el-table-column label="说明" prop="description" min-width="180" show-overflow-tooltip />
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" v-hasPermi="['i18n:collab:edit']" @click="openGlossary(row)">编辑</el-button>
              <el-button link type="danger" v-hasPermi="['i18n:collab:edit']" @click="removeGlossary(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="翻译记忆" name="memory">
        <el-form :inline="true">
          <el-form-item label="原文"><el-input v-model="memQuery.text" placeholder="输入原文，匹配已有译文" style="width: 260px" /></el-form-item>
          <el-form-item label="源语言">
            <el-select v-model="memQuery.sourceLocale" filterable style="width: 180px">
              <el-option v-for="l in enabledLocales" :key="l.localeTag" :label="localeLabel(l.localeTag)" :value="l.localeTag" />
            </el-select>
          </el-form-item>
          <el-form-item label="目标语言">
            <el-select v-model="memQuery.targetLocale" filterable style="width: 180px">
              <el-option v-for="l in enabledLocales" :key="l.localeTag" :label="localeLabel(l.localeTag)" :value="l.localeTag" />
            </el-select>
          </el-form-item>
          <el-form-item><el-button type="primary" @click="queryMemory">查询记忆</el-button></el-form-item>
        </el-form>
        <el-table :data="memoryHits" border>
          <el-table-column label="Key" prop="fullKey" min-width="200" />
          <el-table-column label="原文" prop="sourceText" min-width="200" show-overflow-tooltip />
          <el-table-column label="目标译文" prop="targetText" min-width="200" show-overflow-tooltip />
          <el-table-column label="匹配分" prop="score" width="90" />
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="机翻" name="mt">
        <el-alert type="warning" :closable="false" show-icon style="margin-bottom: 10px"
                  title="机翻结果仅供译员参考，必须人工审校并保存译文后才能发布；需在控制台配置 wrench.i18n.control.collab.mt：provider=baidu 时填百度翻译 APP ID/密钥（app-id/secret-key），provider=http 时填机翻接口 endpoint。可把机翻结果直接写入词条的草稿译文。" />
        <el-form :inline="true">
          <el-form-item label="源语言">
            <el-select v-model="mtQuery.sourceLocale" filterable style="width: 200px">
              <el-option v-for="l in enabledLocales" :key="l.localeTag" :label="localeLabel(l.localeTag)" :value="l.localeTag" />
            </el-select>
          </el-form-item>
          <el-form-item label="目标语言">
            <el-select v-model="mtQuery.targetLocales" multiple filterable collapse-tags collapse-tags-tooltip :max-collapse-tags="2"
                       placeholder="可多选，一条原文翻成多种语言" style="width: 300px">
              <el-option v-for="l in enabledLocales" :key="l.localeTag" :label="localeLabel(l.localeTag)" :value="l.localeTag" />
            </el-select>
          </el-form-item>
          <el-form-item label="从词条带入">
            <el-select v-model="mtPickKeyIds" multiple filterable collapse-tags collapse-tags-tooltip :max-collapse-tags="2"
                       placeholder="选择词条，把源语言译文带入原文" style="width: 340px">
              <el-option v-for="k in allKeys" :key="k.id" :label="keyOptionLabel(k)" :value="k.id" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button @click="fillMtFromKeys">带入原文</el-button>
          </el-form-item>
        </el-form>
        <el-form label-width="110px">
          <el-form-item label="原文（每行一条）">
            <el-input v-model="mtQuery.text" type="textarea" :rows="4" placeholder="每行一条待翻译文本，最多 20 条" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" v-hasPermi="['i18n:collab:mt']" :loading="mtLoading" @click="runMt">调用机翻</el-button>
          </el-form-item>
        </el-form>
        <div v-if="mtRows.length" class="mt-result">
          <div class="result-note">{{ mtResult && mtResult.note }}</div>
          <div style="margin-bottom: 8px">
            <el-button type="success" size="small" v-hasPermi="['i18n:translation:edit']" @click="saveAllMtRows">
              全部写入词条译文（{{ mtColumns.length }} 种语言）
            </el-button>
            <span class="mt-tip">写入后为草稿状态，需在「词条与译文」中审校</span>
          </div>
          <el-table :data="mtRows" border>
            <el-table-column type="index" width="50" />
            <el-table-column label="原文" prop="source" min-width="180" />
            <el-table-column label="写入词条" width="280">
              <template #default="{ row }">
                <el-select v-model="row.keyId" filterable clearable placeholder="选择要写入的词条" size="small" style="width: 100%">
                  <el-option v-for="k in allKeys" :key="k.id" :label="k.fullKey" :value="k.id" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column v-for="loc in mtColumns" :key="loc" :label="localeLabel(loc)" min-width="220">
              <template #default="{ row }">
                <el-input v-model="row.cells[loc].target" type="textarea" :autosize="{ minRows: 1, maxRows: 4 }"
                          size="small" :disabled="row.cells[loc].saved" />
                <div class="cell-actions">
                  <el-tag v-if="row.cells[loc].saved" type="success" size="small">已写入</el-tag>
                  <el-button v-else link type="primary" size="small" v-hasPermi="['i18n:translation:edit']"
                             :loading="row.cells[loc].saving" @click="saveMtCell(row, loc)">写入译文</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane label="审校任务" name="tasks">
        <div class="stats-row">
          <el-tag>总数 {{ taskStats.total || 0 }}</el-tag>
          <el-tag type="warning">待处理 {{ (taskStats.byStatus || {}).PENDING || 0 }}</el-tag>
          <el-tag type="success">已完成 {{ (taskStats.byStatus || {}).DONE || 0 }}</el-tag>
          <el-tag type="info">已取消 {{ (taskStats.byStatus || {}).CANCELLED || 0 }}</el-tag>
          <el-tag v-for="(count, name) in (taskStats.pendingByAssignee || {})" :key="name" type="danger">
            {{ assigneeLabel(name) }} 待处理 {{ count }}
          </el-tag>
        </div>

        <el-card shadow="never" class="task-card">
          <template #header>
            <div class="task-card-head">
              <span>分配审校任务</span>
              <el-button size="small" @click="loadTasks">刷新任务</el-button>
            </div>
          </template>
          <el-form label-width="90px">
            <el-row :gutter="12">
              <el-col :span="6">
                <el-form-item label="命名空间">
                  <el-select v-model="taskForm.namespace" filterable placeholder="选择命名空间" style="width: 100%"
                             @change="handleTaskScopeChange">
                    <el-option v-for="ns in namespaces" :key="ns.namespace" :label="ns.namespace" :value="ns.namespace" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="目标语言">
                  <el-select v-model="taskForm.targetLocales" multiple filterable collapse-tags collapse-tags-tooltip :max-collapse-tags="2"
                             placeholder="可多选，按语言分别生成任务" style="width: 100%" @change="handleTaskScopeChange">
                    <el-option v-for="l in enabledLocales" :key="l.localeTag" :label="localeLabel(l.localeTag)" :value="l.localeTag" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="负责人">
                  <el-select v-model="taskForm.assignee" filterable allow-create placeholder="选择用户（可手动输入用户名）" style="width: 100%">
                    <el-option v-for="u in users" :key="u.userName" :label="userLabel(u)" :value="u.userName" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="截止时间">
                  <el-date-picker v-model="taskForm.dueDate" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="标题">
                  <el-input v-model="taskForm.title" :placeholder="taskTitlePlaceholder" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="说明">
                  <el-input v-model="taskForm.note" placeholder="给负责人的补充说明" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>

          <div class="pending-head">
            <span class="pending-title">待审校译文（{{ pendingRows.length }} 条，已勾选 {{ pendingSelection.length }} 条）</span>
            <span class="pending-tip">仅列出所选命名空间与语言下状态为草稿（DRAFT）的译文；多语言会按语言分别生成审校任务</span>
            <el-button v-if="taskForm.namespace && taskForm.targetLocales.length" size="small" @click="loadPendingKeys">刷新待审校</el-button>
          </div>
          <el-table v-if="taskForm.namespace && taskForm.targetLocales.length" ref="pendingTableRef" v-loading="pendingLoading"
                    :data="pendingRows" size="small" border max-height="260" empty-text="所选命名空间/语言下没有待审校的草稿译文"
                    @selection-change="handlePendingSelection">
            <el-table-column type="selection" width="44" />
            <el-table-column label="语言" width="160">
              <template #default="{ row }">{{ localeLabel(row.locale) }}</template>
            </el-table-column>
            <el-table-column label="词条 Key" prop="fullKey" min-width="240" show-overflow-tooltip />
            <el-table-column label="草稿译文" prop="value" min-width="280" show-overflow-tooltip />
            <el-table-column label="状态" width="90">
              <template #default="{ row }"><el-tag size="small" type="warning">{{ row.status }}</el-tag></template>
            </el-table-column>
          </el-table>
          <el-alert v-else type="info" :closable="false" show-icon style="margin-top: 8px"
                    title="请先选择命名空间和目标语言，再勾选需要审校的译文" />
          <div style="margin-top: 10px">
            <el-button type="primary" v-hasPermi="['i18n:collab:task']" :loading="taskSubmitting" @click="submitTask">分配任务</el-button>
            <span class="pending-tip" style="margin-left: 8px">未填写标题时自动生成「命名空间 / 语言 审校任务」；多选语言会按语言拆成多个任务；分配后会给负责人发站内消息，截止前定时提醒，完成后停止提醒</span>
          </div>
        </el-card>

        <el-table :data="tasks" border style="margin-top: 12px">
          <el-table-column label="ID" prop="id" width="60" />
          <el-table-column label="标题" prop="title" min-width="180" show-overflow-tooltip />
          <el-table-column label="命名空间 / 语言" width="170">
            <template #default="{ row }">{{ row.namespace || '-' }} / {{ row.locale ? localeLabel(row.locale) : '-' }}</template>
          </el-table-column>
          <el-table-column label="负责人" width="130">
            <template #default="{ row }">{{ assigneeLabel(row.assignee) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 'DONE' ? 'success' : (row.status === 'PENDING' ? 'warning' : 'info')">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="审校进度" width="190">
            <template #default="{ row }">
              <template v-if="row.totalCount">
                <el-progress :percentage="progressPercent(row)" :stroke-width="10"
                             :status="row.reviewedCount >= row.totalCount ? 'success' : undefined" />
                <div class="progress-text">已审校 {{ row.reviewedCount }} / {{ row.totalCount }} 条</div>
              </template>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="关联词条" width="110">
            <template #default="{ row }">
              <el-popover v-if="(row.keyFullKeys || []).length" placement="top" trigger="hover" :width="460">
                <template #reference>
                  <el-button link type="primary">{{ row.keyFullKeys.length }} 条</el-button>
                </template>
                <div class="task-key-list">
                  <el-tag v-for="k in row.keyFullKeys" :key="k" size="small" type="info" class="key-link" @click="goToKey(row, k)">{{ k }}</el-tag>
                </div>
              </el-popover>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="截止" prop="dueDate" width="170">
            <template #default="{ row }">{{ row.dueDate || '-' }}</template>
          </el-table-column>
          <el-table-column label="说明" prop="note" min-width="140" show-overflow-tooltip />
          <el-table-column label="操作" width="190" fixed="right">
            <template #default="{ row }">
              <template v-if="row.status === 'PENDING'">
                <el-button link type="primary" @click="goToTaskKeys(row)">词条</el-button>
                <el-button link type="success" v-hasPermi="['i18n:collab:task']" @click="finishTask(row, 'complete')">完成</el-button>
                <el-button link type="warning" v-hasPermi="['i18n:collab:task']" @click="finishTask(row, 'cancel')">取消</el-button>
              </template>
              <el-button v-else link type="primary" @click="goToTaskKeys(row)">词条</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="glossaryOpen" :title="glossaryForm.id ? '编辑术语' : '新增术语'" width="520px" append-to-body>
      <el-form label-width="90px">
        <el-form-item label="命名空间"><el-input v-model="glossaryForm.namespace" placeholder="如 order" /></el-form-item>
        <el-form-item label="源术语"><el-input v-model="glossaryForm.sourceTerm" placeholder="默认语言中的术语" /></el-form-item>
        <el-form-item label="目标语言">
          <el-select v-model="glossaryForm.locale" filterable style="width: 100%">
            <el-option v-for="l in enabledLocales" :key="l.localeTag" :label="localeLabel(l.localeTag)" :value="l.localeTag" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标术语"><el-input v-model="glossaryForm.targetTerm" /></el-form-item>
        <el-form-item label="优选"><el-switch v-model="glossaryForm.preferred" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="glossaryForm.description" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="glossaryOpen = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="submitGlossary">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="I18nCollab">
import { ref, computed, nextTick, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import {
  listGlossary, saveGlossaryTerm, deleteGlossaryTerm, searchMemory, machineTranslate,
  listReviewTasks, getReviewTaskStats, createReviewTask, completeReviewTask, cancelReviewTask,
  listLocales, listKeys, listNamespaces, upsertTranslation
} from '@/api/i18n'
import { listUser } from '@/api/system/user'

const router = useRouter()
const route = useRoute()
const activeTab = ref(route.query.tab ? String(route.query.tab) : 'glossary')
const loading = ref(false)
const glossaryQuery = ref({ namespace: '', locale: '' })
const glossary = ref([])
const glossaryOpen = ref(false)
const glossaryForm = ref({})

const memQuery = ref({ text: '', sourceLocale: 'zh-CN', targetLocale: 'en-US' })
const memoryHits = ref([])

const mtQuery = ref({ sourceLocale: 'zh-CN', targetLocales: ['en-US'], text: '' })
const mtLoading = ref(false)
const mtResult = ref(null)
const mtRows = ref([])
// 本次机翻使用的目标语言快照，决定结果表格的动态列
const mtColumns = ref([])
const locales = ref([])
const allKeys = ref([])
const mtPickKeyIds = ref([])
// 通过「从词条带入」建立的原文→词条映射，机翻后自动关联到对应词条
let presetKeyLinks = new Map()

// 只展示语言注册中启用的语言；下拉统一展示「标签 · 说明」
const enabledLocales = computed(() => locales.value.filter(l => l.enabled !== false))

function localeLabel(tag) {
  if (!tag) return ''
  const item = locales.value.find(l => l.localeTag === tag)
  const note = item && (item.remark || item.displayName)
  return note ? `${tag} · ${note}` : tag
}

function sourceTextOf(key) {
  const t = (key.translations || []).find(x => x.locale === mtQuery.value.sourceLocale)
  return t && t.value ? t.value : ''
}

function keyOptionLabel(key) {
  const source = sourceTextOf(key)
  return source ? `${key.fullKey} · ${source}` : key.fullKey
}

function guessKeyId(source) {
  const text = (source || '').trim()
  if (presetKeyLinks.has(text)) return presetKeyLinks.get(text)
  const byText = allKeys.value.find(k => sourceTextOf(k).trim() === text)
  if (byText) return byText.id
  const byKey = allKeys.value.find(k => k.fullKey === text)
  return byKey ? byKey.id : null
}

function fillMtFromKeys() {
  if (!mtPickKeyIds.value.length) {
    ElMessage.warning('请先选择词条')
    return
  }
  const lines = []
  const missing = []
  const links = new Map()
  for (const id of mtPickKeyIds.value) {
    const key = allKeys.value.find(k => k.id === id)
    if (!key) continue
    const source = sourceTextOf(key).trim()
    if (source) {
      lines.push(source)
      links.set(source, key.id)
    } else {
      missing.push(key.fullKey)
    }
  }
  if (!lines.length) {
    ElMessage.warning(`所选词条都没有 ${mtQuery.value.sourceLocale} 译文，无法带入原文`)
    return
  }
  mtQuery.value.text = lines.join('\n')
  presetKeyLinks = links
  if (missing.length) {
    ElMessage.warning(`以下词条缺少 ${mtQuery.value.sourceLocale} 译文，已跳过：${missing.join('、')}`)
  } else {
    ElMessage.success(`已带入 ${lines.length} 条原文`)
  }
}

const taskForm = ref({ title: '', namespace: '', targetLocales: [], assignee: '', dueDate: null, note: '' })
const tasks = ref([])
const taskStats = ref({})
const namespaces = ref([])
const users = ref([])
const taskSubmitting = ref(false)
const pendingRows = ref([])
const pendingSelection = ref([])
const pendingLoading = ref(false)
const pendingTableRef = ref()

const taskTitlePlaceholder = computed(() => {
  const ns = taskForm.value.namespace || '命名空间'
  const locs = taskForm.value.targetLocales.length ? taskForm.value.targetLocales.join('、') : '语言'
  return `留空则自动生成：${ns} / ${locs} 审校任务`
})

function userLabel(u) {
  if (!u) return ''
  return u.nickName && u.nickName !== u.userName ? `${u.nickName}（${u.userName}）` : (u.userName || '')
}

function assigneeLabel(name) {
  if (!name) return '-'
  const u = users.value.find(x => x.userName === name)
  return u && u.nickName ? `${u.nickName}（${name}）` : name
}

function progressPercent(row) {
  if (!row || !row.totalCount) return 0
  return Math.min(100, Math.round((row.reviewedCount || 0) * 100 / row.totalCount))
}

async function loadGlossary() {
  loading.value = true
  try {
    glossary.value = (await listGlossary({
      namespace: glossaryQuery.value.namespace || undefined,
      locale: glossaryQuery.value.locale || undefined
    })) || []
  } finally {
    loading.value = false
  }
}

function openGlossary(row) {
  glossaryForm.value = row ? { ...row } : { namespace: '', sourceTerm: '', locale: 'en-US', targetTerm: '', preferred: true, description: '' }
  glossaryOpen.value = true
}

async function submitGlossary() {
  await saveGlossaryTerm(glossaryForm.value)
  ElMessage.success('保存成功')
  glossaryOpen.value = false
  await loadGlossary()
}

function removeGlossary(row) {
  ElMessageBox.confirm(`确定删除术语「${row.sourceTerm} → ${row.targetTerm}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteGlossaryTerm(row.id)
      ElMessage.success('已删除')
      await loadGlossary()
    }).catch(() => {})
}

async function queryMemory() {
  if (!memQuery.value.text || !memQuery.value.text.trim()) {
    ElMessage.warning('请输入原文')
    return
  }
  memoryHits.value = (await searchMemory({
    text: memQuery.value.text.trim(),
    sourceLocale: memQuery.value.sourceLocale,
    targetLocale: memQuery.value.targetLocale
  })) || []
  if (!memoryHits.value.length) ElMessage.info('未命中翻译记忆')
}

async function runMt() {
  const texts = (mtQuery.value.text || '').split(/\r?\n/).map(s => s.trim()).filter(Boolean)
  if (!texts.length) {
    ElMessage.warning('请每行输入一条原文')
    return
  }
  if (!mtQuery.value.sourceLocale || !mtQuery.value.targetLocales.length) {
    ElMessage.warning('请选择源语言和目标语言（可多选）')
    return
  }
  const targets = [...new Set(mtQuery.value.targetLocales)]
  mtLoading.value = true
  try {
    const resultByLocale = {}
    const failed = []
    // 逐语言调用，避免触发机翻侧 QPS 限流
    for (const locale of targets) {
      try {
        const result = await machineTranslate({
          sourceLocale: mtQuery.value.sourceLocale,
          targetLocale: locale,
          texts
        })
        resultByLocale[locale] = (result && result.translations) || []
      } catch (e) {
        failed.push(locale)
      }
    }
    if (failed.length) {
      ElMessage.warning(`${failed.join('、')} 机翻失败，请稍后重试或检查机翻配置`)
    }
    const okLocales = targets.filter(loc => !failed.includes(loc))
    if (!okLocales.length) return
    mtColumns.value = okLocales
    mtResult.value = { note: `共 ${texts.length} 条原文 × ${okLocales.length} 种目标语言，机翻结果仅供译员参考，请审校后写入词条译文` }
    mtRows.value = texts.map((source, i) => {
      const cells = {}
      for (const loc of okLocales) {
        cells[loc] = { target: (resultByLocale[loc] || [])[i] || '', saved: false, saving: false }
      }
      return { source, keyId: guessKeyId(source), cells }
    })
  } finally {
    mtLoading.value = false
  }
}

async function saveMtCell(row, locale, silent = false) {
  const cell = row.cells[locale]
  if (!row.keyId) {
    ElMessage.warning('请先选择要写入的词条')
    return false
  }
  const value = (cell.target || '').trim()
  if (!value) {
    ElMessage.warning('机翻结果为空，无法写入')
    return false
  }
  cell.saving = true
  try {
    await upsertTranslation(row.keyId, locale, { value, format: 'PLAIN', source: 'MT' })
    cell.saved = true
    const key = allKeys.value.find(k => k.id === row.keyId)
    if (key) {
      const rest = (key.translations || []).filter(t => t.locale !== locale)
      rest.push({ locale, value, status: 'DRAFT', format: 'PLAIN' })
      key.translations = rest
    }
    if (!silent) {
      ElMessage.success(`已写入 ${key ? key.fullKey : '词条'} 的 ${locale} 译文（草稿）`)
    }
    return true
  } finally {
    cell.saving = false
  }
}

async function saveAllMtRows() {
  const pendingCells = []
  const noKeyRows = []
  for (const row of mtRows.value) {
    const pending = mtColumns.value.filter(loc => !row.cells[loc].saved)
    if (!pending.length) continue
    if (!row.keyId) {
      noKeyRows.push(row.source)
      continue
    }
    for (const loc of pending) {
      if ((row.cells[loc].target || '').trim()) pendingCells.push({ row, loc })
    }
  }
  if (!pendingCells.length && !noKeyRows.length) {
    ElMessage.info('没有待写入的译文')
    return
  }
  if (noKeyRows.length) {
    ElMessage.warning(`还有 ${noKeyRows.length} 条原文未选择写入词条，请先选择后再全部写入`)
    return
  }
  let ok = 0
  for (const { row, loc } of pendingCells) {
    try {
      if (await saveMtCell(row, loc, true)) ok++
    } catch (e) {
      // 单条失败继续处理其余，错误由请求拦截器提示
    }
  }
  ElMessage.success(`已写入 ${ok} 条译文（草稿），请到「词条与译文」审校后发布`)
}

async function loadMeta() {
  try {
    const [ns, lc, keys] = await Promise.all([listNamespaces(), listLocales(), listKeys()])
    namespaces.value = ns || []
    locales.value = lc || []
    allKeys.value = keys || []
  } catch (e) {
    // ignore
  }
  try {
    const res = await listUser({ pageNum: 1, pageSize: 200 })
    users.value = (res && res.rows) || []
  } catch (e) {
    // 无用户列表权限时允许手动输入用户名
  }
}

function handleTaskScopeChange() {
  taskForm.value.title = ''
  loadPendingKeys()
}

async function loadPendingKeys() {
  pendingRows.value = []
  pendingSelection.value = []
  if (!taskForm.value.namespace || !taskForm.value.targetLocales.length) return
  pendingLoading.value = true
  try {
    const keys = (await listKeys({ namespace: taskForm.value.namespace })) || []
    const rows = []
    for (const loc of taskForm.value.targetLocales) {
      for (const k of keys) {
        const t = (k.translations || []).find(x => x.locale === loc)
        if (t && t.value && t.status !== 'REVIEWED') {
          rows.push({ keyId: k.id, fullKey: k.fullKey, locale: loc, value: t.value, status: t.status || 'DRAFT' })
        }
      }
    }
    rows.sort((a, b) => a.locale.localeCompare(b.locale) || a.fullKey.localeCompare(b.fullKey))
    pendingRows.value = rows
    await nextTick()
    if (pendingTableRef.value) {
      pendingRows.value.forEach(r => pendingTableRef.value.toggleRowSelection(r, true))
    }
  } finally {
    pendingLoading.value = false
  }
}

function handlePendingSelection(rows) {
  pendingSelection.value = rows || []
}

async function loadTasks() {
  const [list, stats] = await Promise.all([
    listReviewTasks({ limit: 100 }),
    getReviewTaskStats()
  ])
  tasks.value = list || []
  taskStats.value = stats || {}
}

async function submitTask() {
  if (!taskForm.value.namespace || !taskForm.value.targetLocales.length) {
    ElMessage.warning('请选择命名空间与目标语言（可多选）')
    return
  }
  if (!taskForm.value.assignee) {
    ElMessage.warning('请选择负责人')
    return
  }
  if (!pendingSelection.value.length) {
    ElMessage.warning('请勾选至少一条待审校译文')
    return
  }
  const grouped = new Map()
  for (const r of pendingSelection.value) {
    if (!grouped.has(r.locale)) grouped.set(r.locale, [])
    grouped.get(r.locale).push(r.keyId)
  }
  const locales = [...grouped.keys()]
  taskSubmitting.value = true
  try {
    let created = 0
    for (const loc of locales) {
      let title = (taskForm.value.title || '').trim()
      if (title && locales.length > 1) title = `${title}（${loc}）`
      await createReviewTask({
        title,
        namespace: taskForm.value.namespace,
        locale: loc,
        assignee: taskForm.value.assignee,
        dueDate: taskForm.value.dueDate || null,
        note: taskForm.value.note || '',
        keyIds: grouped.get(loc)
      })
      created++
    }
    if (locales.length > 1) {
      ElMessage.success(`已按语言分配 ${created} 个审校任务，共 ${pendingSelection.value.length} 条待审校译文`)
    } else {
      ElMessage.success(`已分配审校任务，共 ${pendingSelection.value.length} 条待审校译文`)
    }
    taskForm.value = {
      title: '', namespace: taskForm.value.namespace, targetLocales: [...taskForm.value.targetLocales],
      assignee: '', dueDate: null, note: ''
    }
    await Promise.all([loadTasks(), loadPendingKeys()])
  } finally {
    taskSubmitting.value = false
  }
}

async function finishTask(row, action) {
  try {
    if (action === 'complete') {
      if (row.totalCount && (row.reviewedCount || 0) < row.totalCount) {
        ElMessage.warning(`还有 ${row.totalCount - (row.reviewedCount || 0)} 条关联译文未审校，全部审校后才能完成任务`)
        return
      }
      await completeReviewTask(row.id)
      ElMessage.success('任务已完成')
    } else {
      await cancelReviewTask(row.id)
      ElMessage.success('任务已取消')
    }
    await loadTasks()
  } catch (e) {
    // 错误由请求拦截器提示（如后端校验未全部审校）
  }
}

function goToKey(row, key) {
  router.push({ path: '/i18n/keys', query: { namespace: row.namespace || '', focusKey: key, locale: row.locale || '' } })
}

function goToTaskKeys(row) {
  const keys = row.keyFullKeys || []
  if (!keys.length) {
    ElMessage.info('该任务没有关联词条')
    return
  }
  if (keys.length === 1) {
    goToKey(row, keys[0])
    return
  }
  router.push({ path: '/i18n/keys', query: { namespace: row.namespace || '', focusKeys: keys.join(','), locale: row.locale || '' } })
}

watch(() => route.query.tab, (tab) => {
  if (tab) activeTab.value = String(tab)
})

watch(activeTab, (tab) => {
  if (tab === 'tasks') {
    loadMeta()
    loadTasks()
    if (taskForm.value.namespace && taskForm.value.targetLocales.length) loadPendingKeys()
  }
})

onMounted(async () => {
  await Promise.all([loadGlossary(), loadTasks(), loadMeta()])
})
</script>

<style scoped>
.mt-result { margin-top: 12px; }
.result-note { color: #e6a23c; font-size: 12px; margin-bottom: 8px; }
.mt-tip { margin-left: 8px; color: #909399; font-size: 12px; }
.cell-actions { margin-top: 4px; text-align: right; }
.stats-row { display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; }
.task-card { margin-bottom: 4px; }
.task-card :deep(.el-card__header) { padding: 10px 14px; }
.task-card-head { display: flex; align-items: center; justify-content: space-between; }
.pending-head { display: flex; align-items: center; gap: 10px; margin: 4px 0 8px; flex-wrap: wrap; }
.pending-title { font-weight: 600; font-size: 13px; }
.pending-tip { color: #909399; font-size: 12px; }
.progress-text { color: #909399; font-size: 12px; margin-top: 2px; }
.task-key-list { display: flex; flex-wrap: wrap; gap: 6px; max-height: 260px; overflow-y: auto; }
.key-link { cursor: pointer; }
</style>
