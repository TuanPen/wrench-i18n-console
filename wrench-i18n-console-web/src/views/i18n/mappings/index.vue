<template>
  <div class="app-container">
    <el-form :inline="true">
      <el-form-item>
        <el-button type="primary" @click="handleAdd">新增映射集</el-button>
        <el-button @click="getList">刷新</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="160" />
      <el-table-column label="命名空间" prop="namespace" width="130" />
      <el-table-column label="整值匹配" width="100">
        <template #default="{ row }">{{ row.matchWholeValue ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column label="启用" width="90">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="条目数" width="90">
        <template #default="{ row }">{{ (row.entries || []).length }}</template>
      </el-table-column>
      <el-table-column label="说明" prop="description" min-width="200" show-overflow-tooltip />
      <el-table-column label="更新时间" prop="updateTime" width="170" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="open" :title="isEdit ? '编辑映射集' : '新增映射集'" width="820px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="映射集 ID" prop="id">
              <el-input v-model="form.id" :disabled="isEdit" placeholder="如 order-status" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="命名空间" prop="namespace">
              <el-select v-model="form.namespace" filterable allow-create style="width: 100%">
                <el-option v-for="ns in namespaces" :key="ns.namespace" :label="ns.namespace" :value="ns.namespace" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="整值匹配">
              <el-switch v-model="form.matchWholeValue" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="启用">
              <el-switch v-model="form.enabled" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="说明">
              <el-input v-model="form.description" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">映射条目（源值精确匹配）</el-divider>
        <el-table :data="form.entries" size="small" border>
          <el-table-column label="源值" width="220">
            <template #default="{ row }"><el-input v-model="row.sourceValue" size="small" /></template>
          </el-table-column>
          <el-table-column label="语言" width="160">
            <template #default="{ row }">
              <el-select v-model="row.locale" size="small" filterable allow-create style="width: 100%">
                <el-option v-for="l in locales" :key="l.localeTag" :label="localeLabel(l.localeTag)" :value="l.localeTag" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="目标译文" min-width="220">
            <template #default="{ row }"><el-input v-model="row.targetValue" size="small" /></template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ $index }">
              <el-button link type="danger" size="small" @click="form.entries.splice($index, 1)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-button style="margin-top: 8px" size="small" @click="form.entries.push({ sourceValue: '', locale: '', targetValue: '' })">+ 添加条目</el-button>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="I18nMapping">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listMappingSets, saveMappingSet, deleteMappingSet, listNamespaces, listLocales } from '@/api/i18n'

const loading = ref(false)
const submitting = ref(false)
const open = ref(false)
const isEdit = ref(false)
const list = ref([])
const namespaces = ref([])
const locales = ref([])
const formRef = ref()
const form = ref({ entries: [] })

// 下拉统一展示「标签 · 说明」，未维护说明时退回显示名，再退回标签
function localeLabel(tag) {
  if (!tag) return ''
  const item = locales.value.find(l => l.localeTag === tag)
  const note = item && (item.remark || item.displayName)
  return note ? `${tag} · ${note}` : tag
}
const rules = {
  id: [{ required: true, message: '请输入映射集 ID', trigger: 'blur' }],
  namespace: [{ required: true, message: '请选择命名空间', trigger: 'change' }]
}

async function getList() {
  loading.value = true
  try {
    list.value = (await listMappingSets()) || []
  } finally {
    loading.value = false
  }
}

async function loadMeta() {
  try {
    const [ns, lc] = await Promise.all([listNamespaces(), listLocales()])
    namespaces.value = ns || []
    locales.value = lc || []
  } catch (e) { /* ignore */ }
}

function handleAdd() {
  isEdit.value = false
  form.value = { id: '', namespace: '', matchWholeValue: false, enabled: true, description: '', entries: [] }
  open.value = true
  if (formRef.value) formRef.value.clearValidate()
}

function handleEdit(row) {
  isEdit.value = true
  form.value = {
    id: row.id,
    namespace: row.namespace,
    matchWholeValue: !!row.matchWholeValue,
    enabled: !!row.enabled,
    description: row.description,
    entries: (row.entries || []).map(e => ({ ...e }))
  }
  open.value = true
  if (formRef.value) formRef.value.clearValidate()
}

function submitForm() {
  formRef.value.validate(async valid => {
    if (!valid) return
    const payload = {
      ...form.value,
      entries: (form.value.entries || []).filter(e => e.sourceValue && e.locale && e.targetValue !== undefined && e.targetValue !== '')
    }
    submitting.value = true
    try {
      await saveMappingSet(payload)
      ElMessage.success('保存成功')
      open.value = false
      getList()
    } finally {
      submitting.value = false
    }
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除映射集 ${row.id} 吗？`, '提示', { type: 'warning' }).then(async () => {
    await deleteMappingSet(row.id)
    ElMessage.success('已删除')
    getList()
  }).catch(() => {})
}

onMounted(() => {
  loadMeta()
  getList()
})
</script>
