<template>
  <div class="app-container">
    <el-form :inline="true" :model="queryParams">
      <el-form-item label="Key">
        <el-input v-model="queryParams.keyPrefix" placeholder="按 Key 开头筛选，如 order.action" clearable style="width: 260px" @keyup.enter="handleQuery" @clear="handleQuery" />
      </el-form-item>
      <el-form-item label="命名空间">
        <el-select v-model="queryParams.namespace" clearable placeholder="全部" style="width: 180px" @change="handleQuery">
          <el-option v-for="ns in namespaces" :key="ns.namespace" :label="ns.namespace" :value="ns.namespace" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button type="primary" v-hasPermi="['i18n:key:edit']" @click="handleAdd">新增词条</el-button>
        <el-button @click="getList">刷新</el-button>
        <el-button v-hasPermi="['i18n:key:list']" @click="handleExport('csv')">导出 CSV</el-button>
        <el-button v-hasPermi="['i18n:key:list']" @click="handleExport('json')">导出 JSON</el-button>
        <el-dropdown v-hasPermi="['i18n:key:list']" style="margin: 0 8px" @command="handleExportConstants">
          <el-button>导出常量<el-icon style="margin-left: 4px"><arrow-down /></el-icon></el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="ts">TypeScript</el-dropdown-item>
              <el-dropdown-item command="java">Java</el-dropdown-item>
              <el-dropdown-item command="json">JSON</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-upload v-hasPermi="['i18n:key:import']" style="display: inline-block; margin: 0 8px"
                   :show-file-list="false" :http-request="handleImport" accept=".csv,.json">
          <el-button>导入</el-button>
        </el-upload>
        <el-checkbox v-model="importOverwrite">覆盖已有</el-checkbox>
      </el-form-item>
      <el-form-item>
        <el-button :disabled="!selectedIds.length" v-hasPermi="['i18n:translation:review']"
                   @click="handleBatchReview">批量审校</el-button>
        <el-button :disabled="!selectedIds.length" v-hasPermi="['i18n:translation:edit']"
                   @click="handleCopyTranslations">复制译文</el-button>
        <el-button :disabled="!selectedIds.length" v-hasPermi="['i18n:key:edit']"
                   @click="handleBatchDeprecate">批量废弃</el-button>
        <span v-if="selectedIds.length" style="margin-left: 8px; color: #909399">已选 {{ selectedIds.length }} 项</span>
      </el-form-item>
    </el-form>

    <el-alert v-if="focusKeySet.length" type="info" show-icon style="margin-bottom: 10px"
              :title="`当前仅显示审校任务关联的 ${focusKeySet.length} 个词条${focusLocale ? '（语言：' + focusLocale + '）' : ''}`"
              @close="clearFocusKeys" />
    <el-table ref="tableRef" v-loading="loading" :data="pagedList" border @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="44" />
      <el-table-column label="ID" prop="id" width="70" />
      <el-table-column label="完整 Key" prop="fullKey" min-width="240" show-overflow-tooltip />
      <el-table-column label="命名空间" prop="namespace" width="120" show-overflow-tooltip />
      <el-table-column label="类型" prop="keyType" width="110" />
      <el-table-column label="状态" prop="lifecycle" width="100">
        <template #default="{ row }">
          <el-tag :type="row.lifecycle === 'ACTIVE' ? 'success' : 'info'">{{ row.lifecycle }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="参数签名" prop="placeholderSig" width="140" show-overflow-tooltip />
      <el-table-column label="译文" width="190">
        <template #default="{ row }">
          <el-popover v-if="(row.translations || []).length" placement="top" trigger="hover" :width="440">
            <template #reference>
              <span class="trans-summary">
                <el-tag size="small" type="success" effect="plain">已审校 {{ reviewedCount(row) }}</el-tag>
                <el-tag v-if="draftCount(row) > 0" size="small" type="warning" effect="plain">草稿 {{ draftCount(row) }}</el-tag>
                <span class="trans-total">共 {{ row.translations.length }} 种</span>
              </span>
            </template>
            <div class="trans-pop-list">
              <el-tag v-for="t in row.translations" :key="t.locale" size="small"
                      :type="t.status === 'REVIEWED' ? 'success' : 'warning'">
                {{ localeLabel(t.locale) }} · {{ t.status === 'REVIEWED' ? '已审校' : '草稿' }}
              </el-tag>
            </div>
          </el-popover>
          <span v-else class="trans-empty">未翻译</span>
        </template>
      </el-table-column>
      <el-table-column label="说明" prop="description" min-width="160" show-overflow-tooltip />
      <el-table-column label="更新时间" prop="updateTime" width="170">
        <template #default="{ row }">{{ row.updateTime }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="primary" @click="openTranslations(row)">译文</el-button>
          <el-button link type="danger" :disabled="row.lifecycle !== 'ACTIVE'" v-hasPermi="['i18n:key:edit']"
                     @click="handleDeprecate(row)">废弃</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="handlePageChange" />

    <el-dialog v-model="editOpen" :title="editTitle" width="940px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="命名空间" prop="namespace">
              <el-select v-model="form.namespace" filterable allow-create :disabled="isEdit" style="width: 100%">
                <el-option v-for="ns in namespaces" :key="ns.namespace" :label="ns.namespace" :value="ns.namespace" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="模块" prop="module">
              <el-input v-model="form.module" :disabled="isEdit" placeholder="如 action" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="词条名" prop="name">
              <el-input v-model="form.name" :disabled="isEdit" placeholder="如 cancel" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="类型">
              <el-select v-model="form.keyType" style="width: 100%">
                <el-option label="UI" value="UI" />
                <el-option label="ERROR" value="ERROR" />
                <el-option label="CONTENT_META" value="CONTENT_META" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最大长度">
              <el-input-number v-model="form.maxLength" :min="0" :max="5000" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="完整 Key">
              <el-input :model-value="fullKeyPreview" disabled />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="说明">
          <el-input v-model="form.description" />
        </el-form-item>
        <el-form-item label="使用场景">
          <el-input v-model="form.context" type="textarea" :rows="2" placeholder="给译者看的上下文" />
        </el-form-item>
        <el-divider content-position="left">译文</el-divider>
        <el-table :data="form.translations" size="small" border>
          <el-table-column label="语言" width="150">
            <template #default="{ row }">
              <el-select v-model="row.locale" size="small" filterable allow-create style="width: 100%">
                <el-option v-for="l in locales" :key="l.localeTag" :label="localeLabel(l.localeTag)" :value="l.localeTag" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="译文模板" min-width="340">
            <template #default="{ row }">
              <icu-editor
                v-if="row.format === 'ICU'"
                :model-value="row.value"
                :locale="row.locale"
                :max-length="form.maxLength || 0"
                :expected-signature="expectedFor(form.translations, row).signature"
                :expected-locale="expectedFor(form.translations, row).locale"
                @update:model-value="val => row.value = val"
              />
              <el-input v-else v-model="row.value" size="small" type="textarea" :autosize="{ minRows: 1, maxRows: 4 }"
                        placeholder="PLAIN 直接写文本；ICU 支持 {n} 等占位符" />
            </template>
          </el-table-column>
          <el-table-column label="格式" width="110">
            <template #default="{ row }">
              <el-select v-model="row.format" size="small">
                <el-option label="PLAIN" value="PLAIN" />
                <el-option label="ICU" value="ICU" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ $index }">
              <el-button link type="danger" size="small" @click="form.translations.splice($index, 1)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-button style="margin-top: 8px" size="small" @click="addTranslationRow">+ 添加译文</el-button>
      </el-form>
      <template #footer>
        <el-button @click="editOpen = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="transOpen" :title="transTitle" width="920px" append-to-body>
      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 10px"
                title="修改译文后状态回到草稿，点击“审校”后变为 REVIEWED；ICU 格式请使用编辑器填写，占位符签名需与其他语言一致" />
      <div class="trans-toolbar">
        <el-button type="success" size="small" :loading="reviewingAll" :disabled="pendingReviewCount === 0"
                   v-hasPermi="['i18n:translation:review']" @click="reviewAllTranslations">
          一键审校（{{ pendingReviewCount }} 条待审校）
        </el-button>
        <span class="trans-toolbar-tip">会自动先保存已修改的译文，再把该词条所有草稿译文变为 REVIEWED</span>
      </div>
      <el-table :data="transRows" size="small" border>
        <el-table-column label="语言" width="190">
          <template #default="{ row }">{{ localeLabel(row.locale) }}</template>
        </el-table-column>
        <el-table-column label="译文模板" min-width="340">
          <template #default="{ row }">
            <icu-editor
              v-if="row.format === 'ICU'"
              :model-value="row.value"
              :locale="row.locale"
              :max-length="currentKeyMaxLength"
              :expected-signature="expectedFor(transRows, row).signature"
              :expected-locale="expectedFor(transRows, row).locale"
              @update:model-value="val => { row.value = val; markTransDirty(row) }"
            />
            <el-input v-else v-model="row.value" type="textarea" :autosize="{ minRows: 1, maxRows: 4 }" size="small" @input="markTransDirty(row)" />
          </template>
        </el-table-column>
        <el-table-column label="格式" width="110">
          <template #default="{ row }">
            <el-select v-model="row.format" size="small" @change="markTransDirty(row)">
              <el-option label="PLAIN" value="PLAIN" />
              <el-option label="ICU" value="ICU" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 'REVIEWED' ? 'success' : 'warning'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="saveRowTranslation(row)">保存</el-button>
            <el-button link type="success" size="small" :disabled="row.status === 'REVIEWED' && !row.dirty" @click="reviewRow(row)">审校</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup name="I18nKey">
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { saveAs } from 'file-saver'
import IcuEditor from '@/components/IcuEditor'
import { validateIcuTemplate } from '@/utils/icuTemplate'
import {
  listKeys, getKey, saveKey, upsertTranslation, reviewTranslation, deprecateKey,
  listNamespaces, listLocales, exportKeys, exportKeyConstants, importKeys, batchReviewTranslations,
  batchDeprecateKeys, copyTranslations
} from '@/api/i18n'

const loading = ref(false)
const submitting = ref(false)
const editOpen = ref(false)
const transOpen = ref(false)
const isEdit = ref(false)
const editTitle = ref('')
const transTitle = ref('')
const list = ref([])
const namespaces = ref([])
const locales = ref([])
const formRef = ref()
const tableRef = ref()
const queryParams = ref({ namespace: undefined, keyPrefix: '', pageNum: 1, pageSize: 10 })
const form = ref({ translations: [] })
const currentKeyId = ref(null)
const currentKeyMaxLength = ref(0)
const transRows = ref([])
const reviewingAll = ref(false)
const selectedIds = ref([])
const focusKeySet = ref([])
const focusLocale = ref('')
const importOverwrite = ref(false)
const route = useRoute()

const rules = {
  namespace: [{ required: true, message: '请输入命名空间', trigger: 'change' }],
  module: [{ required: true, message: '请输入模块', trigger: 'blur' }],
  name: [{ required: true, message: '请输入词条名', trigger: 'blur' }]
}
const fullKeyPreview = computed(() => [form.value.namespace, form.value.module, form.value.name].filter(Boolean).join('.'))

// 下拉与列表统一展示「标签 · 说明」，未维护说明时退回显示名，再退回标签
function localeLabel(tag) {
  if (!tag) return ''
  const item = locales.value.find(l => l.localeTag === tag)
  const note = item && (item.remark || item.displayName)
  return note ? `${tag} · ${note}` : tag
}

function reviewedCount(row) {
  return (row.translations || []).filter(t => t.status === 'REVIEWED').length
}

function draftCount(row) {
  return (row.translations || []).length - reviewedCount(row)
}

const filteredList = computed(() => {
  if (focusKeySet.value.length) {
    return list.value.filter(k => focusKeySet.value.includes(k.fullKey))
  }
  const prefix = (queryParams.value.keyPrefix || '').trim().toLowerCase()
  if (!prefix) return list.value
  return list.value.filter(k => (k.fullKey || '').toLowerCase().startsWith(prefix))
})
const total = computed(() => filteredList.value.length)
const pagedList = computed(() => {
  const start = (queryParams.value.pageNum - 1) * queryParams.value.pageSize
  return filteredList.value.slice(start, start + queryParams.value.pageSize)
})

watch(() => [queryParams.value.keyPrefix, queryParams.value.pageSize], () => {
  queryParams.value.pageNum = 1
})

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function handlePageChange() {
  selectedIds.value = []
  if (tableRef.value) tableRef.value.clearSelection()
}

async function getList() {
  loading.value = true
  try {
    list.value = (await listKeys({ namespace: queryParams.value.namespace || undefined })) || []
    const maxPage = Math.max(1, Math.ceil(filteredList.value.length / queryParams.value.pageSize))
    if (queryParams.value.pageNum > maxPage) queryParams.value.pageNum = maxPage
  } finally {
    loading.value = false
  }
}

async function loadMeta() {
  try {
    const [ns, lc] = await Promise.all([listNamespaces(), listLocales()])
    namespaces.value = ns || []
    locales.value = lc || []
  } catch (e) {
    // ignore
  }
}

function addTranslationRow() {
  form.value.translations.push({ locale: '', value: '', format: 'PLAIN' })
}

function handleAdd(preset = {}) {
  isEdit.value = false
  editTitle.value = preset.name ? '新增词条（来自缺失词条补录）' : '新增词条'
  form.value = {
    namespace: preset.namespace || queryParams.value.namespace || (namespaces.value[0] && namespaces.value[0].namespace) || '',
    module: preset.module || '', name: preset.name || '', keyType: 'UI', description: '', context: '', maxLength: 0,
    translations: [{ locale: (locales.value[0] && locales.value[0].localeTag) || 'zh-CN', value: '', format: 'PLAIN' }]
  }
  editOpen.value = true
  if (formRef.value) formRef.value.clearValidate()
}

async function handleEdit(row) {
  try {
    const detail = await getKey(row.id)
    form.value = {
      id: detail.id,
      namespace: detail.namespace,
      module: detail.module,
      name: detail.name,
      keyType: detail.keyType || 'UI',
      description: detail.description,
      context: detail.context,
      maxLength: detail.maxLength || 0,
      translations: (detail.translations || []).map(t => ({ locale: t.locale, value: t.value, format: t.format || 'PLAIN' }))
    }
    isEdit.value = true
    editTitle.value = '编辑词条'
    editOpen.value = true
    if (formRef.value) formRef.value.clearValidate()
  } catch (e) {
    // ignore
  }
}

function rowSignatureInfo(row) {
  if (!row || !String(row.locale || '').trim()) return null
  const value = String(row.value == null ? '' : row.value)
  if (!value.trim()) return null
  if (row.format === 'ICU') {
    const r = validateIcuTemplate(value)
    return r.valid ? { signature: r.signature } : null
  }
  return { signature: '' }
}

function expectedFor(rows, row) {
  for (const other of rows || []) {
    if (other === row) continue
    const info = rowSignatureInfo(other)
    if (info) return { signature: info.signature, locale: other.locale || '' }
  }
  return { signature: null, locale: '' }
}

function showValidationErrors(errors) {
  if (!errors || !errors.length) return
  const text = errors.length === 1 ? errors[0] : errors.map((e, i) => `${i + 1}. ${e}`).join('\n')
  ElMessageBox.alert(text, '译文校验未通过', { type: 'warning' }).catch(() => {})
}

function validateTranslations(rows, maxLength) {
  const errors = []
  const sigs = []
  ;(rows || []).forEach((row, index) => {
    const label = row.locale || `第 ${index + 1} 行`
    const value = String(row.value == null ? '' : row.value)
    if (!String(row.locale || '').trim() || value === '') return
    if (value.length > 1000) {
      errors.push(`${label}：译文长度 ${value.length} 超过 1000 字符`)
      return
    }
    if (maxLength > 0 && value.length > maxLength) {
      errors.push(`${label}：译文长度 ${value.length} 超过词条最大长度 ${maxLength}`)
    }
    if (row.format === 'ICU') {
      const r = validateIcuTemplate(value)
      if (!r.valid) {
        const e = r.error || {}
        errors.push(`${label}：ICU 语法错误（位置 ${e.index != null ? e.index : 0}）：${e.message || '模板格式不正确'}`)
        return
      }
      sigs.push({ label, signature: r.signature })
    } else {
      sigs.push({ label, signature: '' })
    }
  })
  if (sigs.length > 1) {
    const base = sigs[0]
    for (let i = 1; i < sigs.length; i++) {
      if (sigs[i].signature !== base.signature) {
        errors.push(`占位符签名不一致：${base.label} 为 ${base.signature || '无参数'}，${sigs[i].label} 为 ${sigs[i].signature || '无参数'}`)
      }
    }
  }
  return errors
}

function validateSingleRow(row, allRows, maxLength) {
  const errors = []
  const label = row.locale || '当前译文'
  const value = String(row.value == null ? '' : row.value)
  if (!value.trim()) {
    errors.push(`${label}：译文不能为空`)
    return errors
  }
  if (value.length > 1000) {
    errors.push(`${label}：译文长度 ${value.length} 超过 1000 字符`)
    return errors
  }
  if (maxLength > 0 && value.length > maxLength) {
    errors.push(`${label}：译文长度 ${value.length} 超过词条最大长度 ${maxLength}`)
  }
  let signature = ''
  if (row.format === 'ICU') {
    const r = validateIcuTemplate(value)
    if (!r.valid) {
      const e = r.error || {}
      errors.push(`${label}：ICU 语法错误（位置 ${e.index != null ? e.index : 0}）：${e.message || '模板格式不正确'}`)
      return errors
    }
    signature = r.signature
  }
  for (const other of allRows || []) {
    if (other === row) continue
    const info = rowSignatureInfo(other)
    if (info && info.signature !== signature) {
      errors.push(`占位符签名与其他语言不一致：当前为 ${signature || '无参数'}，${other.locale || '其他语言'} 为 ${info.signature || '无参数'}`)
      break
    }
  }
  return errors
}

function submitForm() {
  formRef.value.validate(async valid => {
    if (!valid) return
    const payload = { ...form.value }
    payload.translations = (payload.translations || []).filter(t => t.locale && t.value !== undefined && t.value !== null && String(t.value) !== '')
    const errors = validateTranslations(payload.translations, form.value.maxLength || 0)
    if (errors.length) {
      showValidationErrors(errors)
      return
    }
    submitting.value = true
    try {
      await saveKey(payload)
      ElMessage.success('保存成功')
      editOpen.value = false
      getList()
    } finally {
      submitting.value = false
    }
  })
}

function mapTransRows(detail) {
  return (detail.translations || []).map(t => ({
    locale: t.locale, value: t.value, format: t.format || 'PLAIN', status: t.status, dirty: false
  }))
}

const pendingReviewCount = computed(() => transRows.value.filter(r => r.status !== 'REVIEWED' || r.dirty).length)

function markTransDirty(row) {
  row.dirty = true
  if (row.status === 'REVIEWED') row.status = 'DRAFT'
}

async function openTranslations(row) {
  try {
    const detail = await getKey(row.id)
    currentKeyId.value = detail.id
    currentKeyMaxLength.value = detail.maxLength || 0
    transTitle.value = `译文管理 · ${detail.fullKey}`
    transRows.value = mapTransRows(detail)
    transOpen.value = true
  } catch (e) {
    // ignore
  }
}

async function saveRowTranslation(row) {
  const errors = validateSingleRow(row, transRows.value, currentKeyMaxLength.value)
  if (errors.length) {
    showValidationErrors(errors)
    return
  }
  try {
    const updated = await upsertTranslation(currentKeyId.value, row.locale, { value: row.value, format: row.format })
    transRows.value = mapTransRows(updated)
    ElMessage.success('已保存')
    getList()
  } catch (e) {
    // ignore
  }
}

async function reviewRow(row) {
  try {
    const value = String(row.value == null ? '' : row.value).trim()
    if (!value) {
      ElMessage.warning('译文为空，无法审校')
      return
    }
    if (row.dirty) {
      const errors = validateSingleRow(row, transRows.value, currentKeyMaxLength.value)
      if (errors.length) {
        showValidationErrors(errors)
        return
      }
      const saved = await upsertTranslation(currentKeyId.value, row.locale, { value: row.value, format: row.format })
      transRows.value = mapTransRows(saved)
    }
    const updated = await reviewTranslation(currentKeyId.value, row.locale)
    transRows.value = mapTransRows(updated)
    ElMessage.success('已审校')
    getList()
  } catch (e) {
    // ignore
  }
}

async function reviewAllTranslations() {
  const pending = transRows.value.filter(r => r.status !== 'REVIEWED' || r.dirty)
  if (!pending.length) {
    ElMessage.info('全部译文已审校')
    return
  }
  const emptyCount = pending.filter(r => !String(r.value == null ? '' : r.value).trim()).length
  if (emptyCount > 0) {
    ElMessage.warning(`有 ${emptyCount} 条译文为空，请先填写后再一键审校`)
    return
  }
  const errors = validateTranslations(transRows.value, currentKeyMaxLength.value)
  if (errors.length) {
    showValidationErrors(errors)
    return
  }
  reviewingAll.value = true
  try {
    let ok = 0
    let failed = 0
    for (const row of pending) {
      try {
        if (row.dirty) {
          const saved = await upsertTranslation(currentKeyId.value, row.locale, { value: row.value, format: row.format })
          transRows.value = mapTransRows(saved)
        }
        const updated = await reviewTranslation(currentKeyId.value, row.locale)
        transRows.value = mapTransRows(updated)
        ok++
      } catch (e) {
        failed++
      }
    }
    if (ok > 0) getList()
    if (failed > 0) ElMessage.warning(`一键审校完成：成功 ${ok} 条，失败 ${failed} 条`)
    else ElMessage.success(`一键审校完成：已审校 ${ok} 条译文`)
  } finally {
    reviewingAll.value = false
  }
}

function handleDeprecate(row) {
  ElMessageBox.confirm(`确定废弃词条 ${row.fullKey} 吗？`, '提示', { type: 'warning' }).then(async () => {
    await deprecateKey(row.id)
    ElMessage.success('已废弃')
    getList()
  }).catch(() => {})
}

function handleSelectionChange(rows) {
  selectedIds.value = (rows || []).map(row => row.id)
}

function showBatchErrors(title, errors) {
  if (!errors || !errors.length) return
  const text = errors.slice(0, 10).join('\n') + (errors.length > 10 ? `\n...共 ${errors.length} 条` : '')
  ElMessageBox.alert(text, title, { type: 'warning' }).catch(() => {})
}

async function handleExport(format) {
  try {
    const res = await exportKeys({ namespace: queryParams.value.namespace || undefined, format })
    const blob = res.data instanceof Blob ? res.data : new Blob([res.data])
    let filename = `i18n-keys-${format === 'json' ? 'export.json' : 'export.csv'}`
    const disposition = (res.headers && (res.headers['content-disposition'] || res.headers['Content-Disposition'])) || ''
    const match = /filename\*?=(?:UTF-8''|")?([^";]+)/i.exec(disposition)
    if (match && match[1]) filename = decodeURIComponent(match[1].replace(/"/g, ''))
    saveAs(blob, filename)
  } catch (e) {
    // 错误已由拦截器提示
  }
}

async function handleExportConstants(format) {
  try {
    const res = await exportKeyConstants({ namespace: queryParams.value.namespace || undefined, format })
    const blob = res.data instanceof Blob ? res.data : new Blob([res.data])
    const filename = format === 'java' ? 'I18nKeys.java' : (format === 'json' ? 'i18n-keys-constants.json' : 'i18nKeys.ts')
    saveAs(blob, filename)
  } catch (e) {
    // 错误已由拦截器提示
  }
}

async function handleImport({ file }) {
  try {
    const r = await importKeys(file, importOverwrite.value)
    const msg = `导入完成：共 ${r.total}，新增 ${r.created}，更新 ${r.updated}，跳过 ${r.skipped}，失败 ${r.failed}`
    if (r.errors && r.errors.length) {
      ElMessage.warning(msg)
      showBatchErrors('导入失败明细', r.errors)
    } else {
      ElMessage.success(msg)
    }
    await getList()
  } catch (e) {
    // 错误已由拦截器提示
  }
}

function handleBatchReview() {
  if (!selectedIds.value.length) return
  const defaultLocale = locales.value.some(l => l.localeTag === 'en-US')
    ? 'en-US' : ((locales.value[0] && locales.value[0].localeTag) || 'en-US')
  ElMessageBox.prompt('请输入要批量审校的语言（如 en-US）', '批量审校', {
    inputValue: defaultLocale,
    inputValidator: value => (value && value.trim() ? true : '请输入语言')
  }).then(async ({ value }) => {
    const r = await batchReviewTranslations(selectedIds.value, value.trim())
    ElMessage.success(`审校完成：成功 ${r.success}，失败 ${r.failed}`)
    showBatchErrors('审校失败明细', r.errors)
    getList()
  }).catch(() => {})
}

function handleBatchDeprecate() {
  if (!selectedIds.value.length) return
  ElMessageBox.confirm(`确定废弃选中的 ${selectedIds.value.length} 个词条吗？`, '批量废弃', { type: 'warning' })
    .then(async () => {
      const r = await batchDeprecateKeys(selectedIds.value)
      ElMessage.success(`废弃完成：成功 ${r.success}，失败 ${r.failed}`)
      showBatchErrors('废弃失败明细', r.errors)
      getList()
    }).catch(() => {})
}

function handleCopyTranslations() {
  if (!selectedIds.value.length) return
  ElMessageBox.prompt('源语言（如 zh-CN）', '复制译文 1/2', {
    inputValue: 'zh-CN',
    inputValidator: value => (value && value.trim() ? true : '请输入源语言')
  }).then(({ value: fromLocale }) => {
    ElMessageBox.prompt('目标语言（如 en-US）', '复制译文 2/2', {
      inputValue: 'en-US',
      inputValidator: value => (value && value.trim() ? true : '请输入目标语言')
    }).then(async ({ value: toLocale }) => {
      const r = await copyTranslations(selectedIds.value, fromLocale.trim(), toLocale.trim())
      ElMessage.success(`复制完成：成功 ${r.success}，失败 ${r.failed}`)
      showBatchErrors('复制失败明细', r.errors)
      getList()
    }).catch(() => {})
  }).catch(() => {})
}

function clearFocusKeys() {
  focusKeySet.value = []
  focusLocale.value = ''
  getList()
}

onMounted(async () => {
  await loadMeta()
  const rawFocus = route.query.focusKeys ? String(route.query.focusKeys) : ''
  const focusKeys = rawFocus.split(',').map(s => s.trim()).filter(Boolean)
  const singleFocus = route.query.focusKey ? String(route.query.focusKey) : ''
  if (singleFocus && !focusKeys.includes(singleFocus)) focusKeys.push(singleFocus)
  if (route.query.namespace) queryParams.value.namespace = String(route.query.namespace)
  if (route.query.locale) focusLocale.value = String(route.query.locale)
  if (focusKeys.length) {
    focusKeySet.value = focusKeys
    queryParams.value.keyPrefix = ''
  } else if (route.query.keyPrefix) {
    queryParams.value.keyPrefix = String(route.query.keyPrefix)
  }
  await getList()
  if (route.query.action === 'add') {
    handleAdd({
      namespace: route.query.namespace ? String(route.query.namespace) : '',
      module: route.query.module ? String(route.query.module) : '',
      name: route.query.name ? String(route.query.name) : ''
    })
  } else if (singleFocus || focusKeys.length === 1) {
    const target = list.value.find(k => k.fullKey === (singleFocus || focusKeys[0]))
    if (target) openTranslations(target)
  }
})
</script>

<style scoped>
.trans-summary {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
  cursor: default;
}
.trans-total {
  color: #909399;
  font-size: 12px;
  margin-left: 2px;
}
.trans-pop-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  max-height: 260px;
  overflow-y: auto;
}
.trans-empty {
  color: #c0c4cc;
  font-size: 12px;
}
.trans-toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}
.trans-toolbar-tip {
  color: #909399;
  font-size: 12px;
}
</style>
