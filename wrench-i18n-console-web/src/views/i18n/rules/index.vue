<template>
  <div class="app-container">
    <el-form :inline="true">
      <el-form-item>
        <el-button type="primary" @click="handleAdd">新增规则</el-button>
        <el-button @click="load">刷新</el-button>
        <el-button type="success" :loading="saving" @click="saveAll">保存全部规则</el-button>
      </el-form-item>
      <el-form-item>
        <span class="tip">列表顺序即优先级，越靠前越先生效；保存后需要发布才会下发到数据面。</span>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rules" border>
      <el-table-column label="顺序" width="70">
        <template #default="{ $index }">{{ $index + 1 }}</template>
      </el-table-column>
      <el-table-column label="规则名" prop="name" min-width="150" />
      <el-table-column label="路由" min-width="180">
        <template #default="{ row }">{{ (row.condition && row.condition.routePatterns || []).join(', ') || '*' }}</template>
      </el-table-column>
      <el-table-column label="内容类型" width="150">
        <template #default="{ row }">{{ (row.condition && row.condition.contentTypes || []).join(', ') || '-' }}</template>
      </el-table-column>
      <el-table-column label="模式" width="130">
        <template #default="{ row }">{{ row.action && row.action.mode }}</template>
      </el-table-column>
      <el-table-column label="命名空间" width="150">
        <template #default="{ row }">{{ (row.action && row.action.namespaces || []).join(', ') || '-' }}</template>
      </el-table-column>
      <el-table-column label="启用" width="90">
        <template #default="{ row }">
          <el-switch v-model="row.enabled" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row, $index }">
          <el-button link type="primary" @click="handleEdit(row, $index)">编辑</el-button>
          <el-button link :disabled="$index === 0" @click="move($index, -1)">上移</el-button>
          <el-button link :disabled="$index === rules.length - 1" @click="move($index, 1)">下移</el-button>
          <el-button link type="danger" @click="rules.splice($index, 1)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="open" :title="editIndex >= 0 ? '编辑规则' : '新增规则'" width="900px" append-to-body>
      <el-form :model="form" label-width="110px">
        <el-row :gutter="12">
          <el-col :span="10">
            <el-form-item label="规则名" required>
              <el-input v-model="form.name" placeholder="如 order-api" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="启用">
              <el-switch v-model="form.enabled" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="备注">
              <el-input v-model="form.remark" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">匹配条件</el-divider>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="路由模式">
              <el-input v-model="form.routePatternsText" placeholder="Ant 模式，逗号分隔，如 /api/order/**" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="内容类型">
              <el-input v-model="form.contentTypesText" placeholder="逗号分隔，如 application/json" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="状态码">
              <el-input v-model="form.statusCodesText" placeholder="逗号分隔，如 200,400" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="租户 / 渠道">
              <el-input v-model="form.tenantsText" placeholder="租户，逗号分隔" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="渠道">
              <el-input v-model="form.channelsText" placeholder="如 web,app" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="灰度百分比">
              <el-input-number v-model="form.grayPercent" :min="0" :max="100" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="需含标记">
              <el-switch v-model="form.markerRequired" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">动作</el-divider>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="模式">
              <el-select v-model="form.mode" style="width: 100%">
                <el-option label="TRANSLATE" value="TRANSLATE" />
                <el-option label="MAPPING_ONLY" value="MAPPING_ONLY" />
                <el-option label="SKIP" value="SKIP" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="命名空间">
              <el-select v-model="form.namespaces" multiple filterable allow-create style="width: 100%">
                <el-option v-for="ns in namespaces" :key="ns.namespace" :label="ns.namespace" :value="ns.namespace" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="缺词策略">
              <el-select v-model="form.missingPolicy" clearable style="width: 100%">
                <el-option label="DEFAULT_LOCALE" value="DEFAULT_LOCALE" />
                <el-option label="EMPTY" value="EMPTY" />
                <el-option label="READABLE_KEY" value="READABLE_KEY" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="映射集">
          <el-select v-model="form.mappingSetIds" multiple clearable style="width: 100%">
            <el-option v-for="m in mappingSets" :key="m.id" :label="m.id" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="字段映射">
          <div style="width: 100%">
            <div v-for="(fm, i) in form.fieldMappings" :key="i" style="display: flex; gap: 8px; margin-bottom: 6px">
              <el-input v-model="fm.selector" placeholder="字段路径，如 data.status" />
              <el-select v-model="fm.mappingSetId" placeholder="映射集" style="width: 240px">
                <el-option v-for="m in mappingSets" :key="m.id" :label="m.id" :value="m.id" />
              </el-select>
              <el-button link type="danger" @click="form.fieldMappings.splice(i, 1)">移除</el-button>
            </div>
            <el-button size="small" @click="form.fieldMappings.push({ selector: '', mappingSetId: '' })">+ 添加字段映射</el-button>
          </div>
        </el-form-item>
        <el-form-item label="字段格式化">
          <div style="width: 100%">
            <div v-for="(ff, i) in form.fieldFormats" :key="i" style="display: flex; gap: 8px; margin-bottom: 6px">
              <el-input v-model="ff.selector" placeholder="字段路径，如 data.createdAt" />
              <el-input v-model="ff.formatKey" placeholder="格式键，如 date.medium" style="width: 200px" />
              <el-input v-model="ff.timezone" placeholder="时区，可空" style="width: 160px" />
              <el-button link type="danger" @click="form.fieldFormats.splice(i, 1)">移除</el-button>
            </div>
            <el-button size="small" @click="form.fieldFormats.push({ selector: '', formatKey: '', timezone: '' })">+ 添加字段格式化</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="confirmRule">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="I18nRule">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { loadRules, saveRules, listNamespaces, listMappingSets } from '@/api/i18n'

const SCOPE = 'default'
const loading = ref(false)
const saving = ref(false)
const open = ref(false)
const editIndex = ref(-1)
const rules = ref([])
const namespaces = ref([])
const mappingSets = ref([])
const form = ref({})

function splitCsv(text) {
  return String(text || '').split(',').map(s => s.trim()).filter(Boolean)
}

function joinCsv(arr) {
  return (arr || []).join(',')
}

function toEditForm(rule) {
  const c = rule.condition || {}
  const a = rule.action || {}
  return {
    name: rule.name || '',
    enabled: rule.enabled !== false,
    remark: rule.remark || '',
    routePatternsText: joinCsv(c.routePatterns),
    contentTypesText: joinCsv(c.contentTypes),
    statusCodesText: joinCsv(c.statusCodes),
    tenantsText: joinCsv(c.tenants),
    channelsText: joinCsv(c.channels),
    grayPercent: c.grayPercent === undefined || c.grayPercent === null ? 100 : c.grayPercent,
    markerRequired: !!c.markerRequired,
    minBodyBytes: c.minBodyBytes,
    maxBodyBytes: c.maxBodyBytes,
    mode: a.mode || 'TRANSLATE',
    namespaces: a.namespaces || [],
    mappingSetIds: a.mappingSetIds || [],
    missingPolicy: a.missingPolicy || '',
    fieldMappings: (a.fieldMappings || []).map(x => ({ ...x })),
    fieldFormats: (a.fieldFormats || []).map(x => ({ ...x }))
  }
}

function fromEditForm(f) {
  const condition = {}
  const routePatterns = splitCsv(f.routePatternsText)
  const contentTypes = splitCsv(f.contentTypesText)
  const statusCodes = splitCsv(f.statusCodesText).map(Number).filter(n => !Number.isNaN(n))
  const tenants = splitCsv(f.tenantsText)
  const channels = splitCsv(f.channelsText)
  if (routePatterns.length) condition.routePatterns = routePatterns
  if (contentTypes.length) condition.contentTypes = contentTypes
  if (statusCodes.length) condition.statusCodes = statusCodes
  if (tenants.length) condition.tenants = tenants
  if (channels.length) condition.channels = channels
  if (f.grayPercent !== undefined && f.grayPercent !== null && f.grayPercent !== 100) condition.grayPercent = f.grayPercent
  if (f.markerRequired) condition.markerRequired = true
  if (f.minBodyBytes) condition.minBodyBytes = f.minBodyBytes
  if (f.maxBodyBytes) condition.maxBodyBytes = f.maxBodyBytes
  const action = { mode: f.mode }
  if (f.namespaces && f.namespaces.length) action.namespaces = f.namespaces
  if (f.mappingSetIds && f.mappingSetIds.length) action.mappingSetIds = f.mappingSetIds
  if (f.missingPolicy) action.missingPolicy = f.missingPolicy
  const fieldMappings = (f.fieldMappings || []).filter(x => x.selector && x.mappingSetId)
  const fieldFormats = (f.fieldFormats || []).filter(x => x.selector && x.formatKey)
  if (fieldMappings.length) action.fieldMappings = fieldMappings
  if (fieldFormats.length) action.fieldFormats = fieldFormats.map(x => {
    const item = { selector: x.selector, formatKey: x.formatKey }
    if (x.timezone) item.timezone = x.timezone
    return item
  })
  return { name: f.name, enabled: f.enabled, remark: f.remark, condition, action }
}

async function load() {
  loading.value = true
  try {
    const res = await loadRules(SCOPE)
    rules.value = (res && res.rules) || []
  } finally {
    loading.value = false
  }
}

async function loadMeta() {
  try {
    const [ns, ms] = await Promise.all([listNamespaces(), listMappingSets()])
    namespaces.value = ns || []
    mappingSets.value = ms || []
  } catch (e) { /* ignore */ }
}

function handleAdd() {
  editIndex.value = -1
  form.value = toEditForm({ enabled: true, condition: { contentTypes: ['application/json'] }, action: { mode: 'TRANSLATE' } })
  open.value = true
}

function handleEdit(row, index) {
  editIndex.value = index
  form.value = toEditForm(row)
  open.value = true
}

function confirmRule() {
  if (!form.value.name) {
    ElMessage.warning('请填写规则名')
    return
  }
  const rule = fromEditForm(form.value)
  if (editIndex.value >= 0) {
    const id = rules.value[editIndex.value].id
    rules.value.splice(editIndex.value, 1, { id, ...rule })
  } else {
    rules.value.push(rule)
  }
  open.value = false
}

function move(index, delta) {
  const target = index + delta
  if (target < 0 || target >= rules.value.length) return
  const arr = rules.value
  const tmp = arr[index]
  arr.splice(index, 1)
  arr.splice(target, 0, tmp)
}

async function saveAll() {
  saving.value = true
  try {
    const payload = { scope: SCOPE, rules: rules.value }
    await saveRules(payload)
    ElMessage.success('保存成功，发布后生效')
    load()
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadMeta()
  load()
})
</script>

<style scoped>
.tip { color: #909399; font-size: 12px; }
</style>
