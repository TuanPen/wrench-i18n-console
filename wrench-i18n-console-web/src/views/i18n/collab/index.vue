<template>
  <div class="app-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="术语库" name="glossary">
        <el-form :inline="true">
          <el-form-item label="命名空间"><el-input v-model="glossaryQuery.namespace" clearable style="width: 150px" /></el-form-item>
          <el-form-item label="语言"><el-input v-model="glossaryQuery.locale" clearable style="width: 120px" /></el-form-item>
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
          <el-form-item label="源语言"><el-input v-model="memQuery.sourceLocale" style="width: 100px" /></el-form-item>
          <el-form-item label="目标语言"><el-input v-model="memQuery.targetLocale" style="width: 100px" /></el-form-item>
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
                  title="机翻结果仅供译员参考，必须人工审校并保存译文后才能发布；需在控制台配置 wrench.i18n.control.collab.mt：provider=baidu 时填百度翻译 APP ID/密钥（app-id/secret-key），provider=http 时填机翻接口 endpoint。" />
        <el-form :inline="true">
          <el-form-item label="源语言"><el-input v-model="mtQuery.sourceLocale" style="width: 100px" /></el-form-item>
          <el-form-item label="目标语言"><el-input v-model="mtQuery.targetLocale" style="width: 100px" /></el-form-item>
        </el-form>
        <el-form label-width="90px">
          <el-form-item label="原文（每行一条）">
            <el-input v-model="mtQuery.text" type="textarea" :rows="4" placeholder="每行一条待翻译文本，最多 20 条" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" v-hasPermi="['i18n:collab:mt']" :loading="mtLoading" @click="runMt">调用机翻</el-button>
          </el-form-item>
        </el-form>
        <div v-if="mtResult" class="mt-result">
          <div class="result-note">{{ mtResult.note }}</div>
          <el-table :data="mtRows" border>
            <el-table-column type="index" width="60" />
            <el-table-column label="原文" prop="source" min-width="220" />
            <el-table-column label="机翻结果（需人工审校）" prop="target" min-width="220" />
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
            {{ name }} 待处理 {{ count }}
          </el-tag>
        </div>
        <el-form :inline="true">
          <el-form-item label="标题"><el-input v-model="taskForm.title" style="width: 180px" /></el-form-item>
          <el-form-item label="命名空间"><el-input v-model="taskForm.namespace" style="width: 110px" /></el-form-item>
          <el-form-item label="语言"><el-input v-model="taskForm.locale" style="width: 90px" /></el-form-item>
          <el-form-item label="负责人"><el-input v-model="taskForm.assignee" placeholder="登录用户名" style="width: 120px" /></el-form-item>
          <el-form-item label="截止"><el-date-picker v-model="taskForm.dueDate" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 180px" /></el-form-item>
          <el-form-item label="说明"><el-input v-model="taskForm.note" style="width: 180px" /></el-form-item>
          <el-form-item>
            <el-button type="primary" v-hasPermi="['i18n:collab:task']" @click="submitTask">分配任务</el-button>
            <el-button @click="loadTasks">刷新</el-button>
          </el-form-item>
        </el-form>
        <el-table :data="tasks" border>
          <el-table-column label="ID" prop="id" width="60" />
          <el-table-column label="标题" prop="title" min-width="180" />
          <el-table-column label="命名空间/语言" width="150">
            <template #default="{ row }">{{ row.namespace || '-' }} / {{ row.locale || '-' }}</template>
          </el-table-column>
          <el-table-column label="负责人" prop="assignee" width="110" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'DONE' ? 'success' : (row.status === 'PENDING' ? 'warning' : 'info')">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="截止" prop="dueDate" width="170">
            <template #default="{ row }">{{ formatBeijingTime(row.dueDate) || '-' }}</template>
          </el-table-column>
          <el-table-column label="说明" prop="note" min-width="160" show-overflow-tooltip />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <template v-if="row.status === 'PENDING'">
                <el-button link type="success" v-hasPermi="['i18n:collab:task']" @click="finishTask(row, 'complete')">完成</el-button>
                <el-button link type="warning" v-hasPermi="['i18n:collab:task']" @click="finishTask(row, 'cancel')">取消</el-button>
              </template>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="glossaryOpen" :title="glossaryForm.id ? '编辑术语' : '新增术语'" width="520px" append-to-body>
      <el-form label-width="90px">
        <el-form-item label="命名空间"><el-input v-model="glossaryForm.namespace" placeholder="如 order" /></el-form-item>
        <el-form-item label="源术语"><el-input v-model="glossaryForm.sourceTerm" placeholder="默认语言中的术语" /></el-form-item>
        <el-form-item label="目标语言"><el-input v-model="glossaryForm.locale" placeholder="如 en-US" /></el-form-item>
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  listGlossary, saveGlossaryTerm, deleteGlossaryTerm, searchMemory, machineTranslate,
  listReviewTasks, getReviewTaskStats, createReviewTask, completeReviewTask, cancelReviewTask
} from '@/api/i18n'

const activeTab = ref('glossary')
const loading = ref(false)
const glossaryQuery = ref({ namespace: '', locale: '' })
const glossary = ref([])
const glossaryOpen = ref(false)
const glossaryForm = ref({})

const memQuery = ref({ text: '', sourceLocale: 'zh-CN', targetLocale: 'en-US' })
const memoryHits = ref([])

const mtQuery = ref({ sourceLocale: 'zh-CN', targetLocale: 'en-US', text: '' })
const mtLoading = ref(false)
const mtResult = ref(null)
const mtRows = computed(() => {
  if (!mtResult.value) return []
  const sources = (mtQuery.value.text || '').split(/\r?\n/).map(s => s.trim()).filter(Boolean)
  return (mtResult.value.translations || []).map((t, i) => ({ source: sources[i] || '', target: t }))
})

const taskForm = ref({ title: '', namespace: '', locale: '', assignee: '', dueDate: null, note: '' })
const tasks = ref([])
const taskStats = ref({})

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
  mtLoading.value = true
  try {
    mtResult.value = await machineTranslate({
      sourceLocale: mtQuery.value.sourceLocale,
      targetLocale: mtQuery.value.targetLocale,
      texts
    })
  } finally {
    mtLoading.value = false
  }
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
  if (!taskForm.value.title || !taskForm.value.assignee) {
    ElMessage.warning('请填写标题与负责人')
    return
  }
  await createReviewTask({
    title: taskForm.value.title,
    namespace: taskForm.value.namespace || '',
    locale: taskForm.value.locale || '',
    assignee: taskForm.value.assignee,
    dueDate: taskForm.value.dueDate || null,
    note: taskForm.value.note || ''
  })
  ElMessage.success('已分配')
  taskForm.value = { title: '', namespace: '', locale: '', assignee: '', dueDate: null, note: '' }
  await loadTasks()
}

async function finishTask(row, action) {
  if (action === 'complete') {
    await completeReviewTask(row.id)
    ElMessage.success('任务已完成')
  } else {
    await cancelReviewTask(row.id)
    ElMessage.success('任务已取消')
  }
  await loadTasks()
}

onMounted(async () => {
  await Promise.all([loadGlossary(), loadTasks()])
})
</script>

<style scoped>
.mt-result { margin-top: 12px; }
.result-note { color: #e6a23c; font-size: 12px; margin-bottom: 8px; }
.stats-row { display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; }
</style>
