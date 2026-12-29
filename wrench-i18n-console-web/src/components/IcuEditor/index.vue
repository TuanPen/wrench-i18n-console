<template>
  <div class="icu-field">
    <el-input
      :model-value="modelValue"
      type="textarea"
      :autosize="{ minRows: 1, maxRows: 4 }"
      size="small"
      :placeholder="placeholder"
      :class="{ 'icu-invalid': !!inlineError }"
      @update:model-value="onInput"
    />
    <div class="icu-status">
      <span v-if="inlineError" class="icu-error" :title="inlineError">{{ inlineError }}</span>
      <template v-else-if="!trimmed">
        <span class="icu-muted">未填写模板</span>
      </template>
      <template v-else>
        <el-tag size="small" type="success" effect="plain">ICU 语法正确</el-tag>
        <span class="icu-sig">签名：{{ parsed.signature || '无参数' }}</span>
      </template>
      <el-button link type="primary" size="small" @click="openDialog">ICU 编辑器</el-button>
    </div>
  </div>

  <el-dialog v-model="dialogOpen" title="ICU 模板编辑器" width="900px" append-to-body>
    <div class="icu-editor">
      <div class="icu-editor-main">
        <div class="icu-toolbar">
          <span class="icu-toolbar-label">插入片段</span>
          <el-button size="small" @click="insert('{name}')">文本</el-button>
          <el-button size="small" @click="insert('{n, number}')">数字</el-button>
          <el-button size="small" @click="insert('{d, date}')">日期</el-button>
          <el-button size="small" @click="insert('{t, time}')">时间</el-button>
          <el-button size="small" @click="insert('{n, plural, one {# 项} other {# 项}}')">复数</el-button>
          <el-button size="small" @click="insert('{n, selectordinal, one {#st} two {#nd} few {#rd} other {#th}}')">序数</el-button>
          <el-button size="small" @click="insert('{g, select, male {他} female {她} other {TA}}')">选择</el-button>
        </div>
        <el-input
          ref="draftInputRef"
          v-model="draft"
          class="icu-code"
          type="textarea"
          :rows="7"
          :placeholder="placeholder"
        />
        <div class="icu-editor-meta">
          <span>转义使用 <code>\{</code> <code>\}</code> <code>\\</code>；plural / select / selectordinal 必须包含 other 分支</span>
          <span :class="{ 'icu-over': draft.length > ICU_MAX_LENGTH }">{{ draft.length }}/{{ ICU_MAX_LENGTH }}</span>
        </div>
        <el-alert v-if="dialogErrors.length" type="error" :closable="false" show-icon title="模板校验未通过" style="margin-top: 10px">
          <div v-for="(err, i) in dialogErrors" :key="i" class="icu-dialog-error">{{ err }}</div>
        </el-alert>
        <el-alert
          v-else
          type="success"
          :closable="false"
          show-icon
          :title="`语法正确 · 参数签名：${draftParsed.signature || '无参数'}`"
          style="margin-top: 10px"
        />
      </div>

      <div class="icu-editor-side">
        <div class="icu-side-title">参数与预览</div>
        <div v-if="!draftParsed.args.length" class="icu-muted">当前模板没有占位符参数</div>
        <div v-else class="icu-args">
          <div v-for="arg in draftParsed.args" :key="arg.name" class="icu-arg">
            <span class="icu-arg-name">{{ arg.name }}<em>{{ kindLabel(arg.kind) }}</em></span>
            <el-select
              v-if="arg.kind === 'SELECT'"
              v-model="previewArgs[arg.name]"
              size="small"
              style="width: 100%"
            >
              <el-option v-for="s in arg.selectors" :key="s" :label="s" :value="s" />
            </el-select>
            <el-input
              v-else
              v-model="previewArgs[arg.name]"
              size="small"
              :placeholder="previewPlaceholder(arg.kind)"
            />
          </div>
        </div>
        <div class="icu-preview">
          <div class="icu-preview-label">渲染预览（{{ locale || 'zh-CN' }}）</div>
          <div v-if="previewResult.error" class="icu-error">{{ previewResult.error }}</div>
          <div v-else class="icu-preview-text">{{ previewResult.text }}</div>
        </div>
        <div class="icu-tips">
          <div>· 参数名：[A-Za-z_][A-Za-z0-9_]{0,31}</div>
          <div>· 同一 key 各语言参数签名需一致（如 n:PLURAL）</div>
          <div>· 复数分支内 # 会替换为当前复数值</div>
        </div>
      </div>
    </div>
    <template #footer>
      <el-button @click="dialogOpen = false">取消</el-button>
      <el-button type="primary" :disabled="dialogErrors.length > 0" @click="applyDraft">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch, nextTick } from 'vue'
import { parseIcuTemplate, renderIcuPreview, defaultPreviewValue, kindLabel, ICU_MAX_LENGTH } from '@/utils/icuTemplate'

const props = defineProps({
  modelValue: { type: String, default: '' },
  locale: { type: String, default: '' },
  maxLength: { type: Number, default: 0 },
  expectedSignature: { type: String, default: null },
  expectedLocale: { type: String, default: '' },
  placeholder: { type: String, default: 'ICU 模板，例如 {n, plural, one {# 项} other {# 项}}' }
})
const emit = defineEmits(['update:modelValue'])

const dialogOpen = ref(false)
const draft = ref('')
const draftInputRef = ref()
const previewArgs = reactive({})
const previewKinds = reactive({})

const parsed = computed(() => parseIcuTemplate(props.modelValue || ''))
const trimmed = computed(() => String(props.modelValue || '').trim())

const inlineError = computed(() => {
  const val = String(props.modelValue || '')
  if (!val.trim()) return ''
  if (props.maxLength > 0 && val.length > props.maxLength) {
    return `译文长度 ${val.length} 超过词条最大长度 ${props.maxLength}`
  }
  if (!parsed.value.valid) {
    const e = parsed.value.error || {}
    return `语法错误（位置 ${e.index != null ? e.index : 0}）：${e.message || '模板格式不正确'}`
  }
  if (props.expectedSignature !== null && parsed.value.signature !== props.expectedSignature) {
    const cur = parsed.value.signature || '无参数'
    const exp = props.expectedSignature || '无参数'
    return `参数签名与其他语言不一致：当前 ${cur}，${props.expectedLocale || '其他语言'} 为 ${exp}`
  }
  return ''
})

const draftParsed = computed(() => parseIcuTemplate(draft.value || ''))

const dialogErrors = computed(() => {
  const errs = []
  const val = draft.value || ''
  if (!val.trim()) {
    errs.push('模板不能为空')
    return errs
  }
  if (val.length > ICU_MAX_LENGTH) {
    errs.push(`模板长度 ${val.length} 超过 ${ICU_MAX_LENGTH} 字符`)
  } else if (!draftParsed.value.valid) {
    const e = draftParsed.value.error || {}
    errs.push(`位置 ${e.index != null ? e.index : 0}：${e.message || '模板格式不正确'}`)
  }
  if (props.maxLength > 0 && val.length > props.maxLength) {
    errs.push(`译文长度 ${val.length} 超过词条最大长度 ${props.maxLength}`)
  }
  if (draftParsed.value.valid && props.expectedSignature !== null && draftParsed.value.signature !== props.expectedSignature) {
    const cur = draftParsed.value.signature || '无参数'
    const exp = props.expectedSignature || '无参数'
    errs.push(`参数签名与其他语言不一致：当前 ${cur}，${props.expectedLocale || '其他语言'} 为 ${exp}`)
  }
  return errs
})

const previewResult = computed(() => renderIcuPreview(draftParsed.value, previewArgs, props.locale || 'zh-CN'))

watch(() => draftParsed.value.args, args => {
  for (const arg of args || []) {
    const prevKind = previewKinds[arg.name]
    if (prevKind !== arg.kind) {
      previewKinds[arg.name] = arg.kind
      previewArgs[arg.name] = defaultPreviewValue(arg)
    } else if (arg.kind === 'SELECT' && !(arg.selectors || []).includes(previewArgs[arg.name])) {
      previewArgs[arg.name] = defaultPreviewValue(arg)
    }
  }
}, { immediate: true, deep: false })

function onInput(val) {
  emit('update:modelValue', val)
}

function openDialog() {
  draft.value = props.modelValue || ''
  dialogOpen.value = true
}

function insert(snippet) {
  const ta = draftInputRef.value && draftInputRef.value.$el ? draftInputRef.value.$el.querySelector('textarea') : null
  const cur = draft.value || ''
  const start = ta && ta.selectionStart != null ? ta.selectionStart : cur.length
  const end = ta && ta.selectionEnd != null ? ta.selectionEnd : cur.length
  draft.value = cur.slice(0, start) + snippet + cur.slice(end)
  nextTick(() => {
    if (ta) {
      ta.focus()
      const pos = start + snippet.length
      ta.setSelectionRange(pos, pos)
    }
  })
}

function applyDraft() {
  if (dialogErrors.value.length) return
  emit('update:modelValue', draft.value)
  dialogOpen.value = false
}

function previewPlaceholder(kind) {
  if (kind === 'NUMBER' || kind === 'PLURAL' || kind === 'SELECT_ORDINAL') return '输入数字，如 3'
  if (kind === 'DATE' || kind === 'TIME') return '如 2026-12-22T09:30:00'
  return '输入示例值'
}
</script>

<style scoped>
.icu-field { width: 100%; }
.icu-status { display: flex; flex-wrap: wrap; align-items: center; gap: 6px; margin-top: 4px; line-height: 1.4; }
.icu-error { color: #f56c6c; font-size: 12px; flex: 1 1 100%; word-break: break-word; }
.icu-sig { color: #606266; font-size: 12px; font-family: Consolas, Menlo, monospace; }
.icu-muted { color: #909399; font-size: 12px; }
.icu-invalid :deep(.el-textarea__inner) { box-shadow: 0 0 0 1px #f56c6c inset; }

.icu-editor { display: grid; grid-template-columns: 1.15fr 0.85fr; gap: 18px; align-items: start; }
.icu-toolbar { display: flex; flex-wrap: wrap; align-items: center; gap: 6px; margin-bottom: 8px; }
.icu-toolbar-label { font-size: 12px; color: #909399; margin-right: 2px; }
.icu-toolbar :deep(.el-button + .el-button) { margin-left: 0; }
.icu-code :deep(.el-textarea__inner) {
  font-family: Consolas, Menlo, "Courier New", monospace;
  font-size: 13px;
  line-height: 1.6;
}
.icu-editor-meta { display: flex; justify-content: space-between; gap: 12px; margin-top: 6px; font-size: 12px; color: #909399; }
.icu-editor-meta code { background: #f4f4f5; padding: 0 4px; border-radius: 3px; }
.icu-over { color: #f56c6c; font-weight: 600; }
.icu-dialog-error { font-size: 12px; line-height: 1.6; }

.icu-side-title { font-size: 13px; font-weight: 600; color: #303133; margin-bottom: 8px; }
.icu-args { display: flex; flex-direction: column; gap: 8px; }
.icu-arg { display: flex; flex-direction: column; gap: 3px; }
.icu-arg-name { font-size: 12px; color: #606266; font-family: Consolas, Menlo, monospace; }
.icu-arg-name em { font-style: normal; color: #909399; margin-left: 6px; font-family: inherit; }
.icu-preview { margin-top: 12px; padding: 10px 12px; border: 1px solid #e4e7ed; border-radius: 6px; background: #fafafa; min-height: 64px; }
.icu-preview-label { font-size: 12px; color: #909399; margin-bottom: 4px; }
.icu-preview-text { font-size: 14px; color: #303133; word-break: break-word; white-space: pre-wrap; }
.icu-tips { margin-top: 12px; font-size: 12px; color: #909399; line-height: 1.7; }

@media (max-width: 760px) {
  .icu-editor { grid-template-columns: 1fr; }
}
</style>
