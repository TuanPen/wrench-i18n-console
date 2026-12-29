<template>
  <div class="app-container">
    <el-form :inline="true">
      <el-form-item>
        <el-button type="primary" v-hasPermi="['i18n:locale:edit']" @click="handleAdd">新增语言</el-button>
        <el-button @click="getList">刷新</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="语言标签" prop="localeTag" width="140" />
      <el-table-column label="显示名" prop="displayName" width="140" />
      <el-table-column label="说明" prop="remark" min-width="150" show-overflow-tooltip />
      <el-table-column label="别名" prop="aliasCodes" min-width="160" show-overflow-tooltip />
      <el-table-column label="回退" prop="fallback" width="120" />
      <el-table-column label="方向" prop="direction" width="90" />
      <el-table-column label="启用" width="90">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="排序" prop="sort" width="80" />
      <el-table-column label="更新时间" prop="updateTime" width="180" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" v-hasPermi="['i18n:locale:edit']" @click="handleEdit(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="open" :title="isEdit ? '编辑语言' : '新增语言'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="语言标签" prop="localeTag">
          <el-input v-model="form.localeTag" :disabled="isEdit" placeholder="BCP 47，如 zh-CN / en-US" />
        </el-form-item>
        <el-form-item label="显示名">
          <el-input v-model="form.displayName" placeholder="如 简体中文 / English" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.remark" maxlength="255" placeholder="中文说明，如 日语 / 繁体中文（台湾）" />
        </el-form-item>
        <el-form-item label="别名">
          <el-input v-model="form.aliasCodes" placeholder="逗号分隔，如 CN,zh-Hans-CN" />
        </el-form-item>
        <el-form-item label="回退语言">
          <el-select v-model="form.fallback" clearable  style="width: 100%">
            <el-option v-for="item in list" :key="item.localeTag" :label="localeLabel(item)" :value="item.localeTag" />
          </el-select>
        </el-form-item>
        <el-form-item label="文字方向">
          <el-radio-group v-model="form.direction">
            <el-radio label="ltr">ltr</el-radio>
            <el-radio label="rtl">rtl</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="I18nLocale">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listLocales, saveLocale } from '@/api/i18n'

const loading = ref(false)
const submitting = ref(false)
const open = ref(false)
const isEdit = ref(false)
const list = ref([])
const formRef = ref()
const form = ref({})

// 回退下拉展示「标签 · 说明」，未维护说明时退回显示名
function localeLabel(item) {
  if (!item) return ''
  const note = item.remark || item.displayName
  return note ? `${item.localeTag} · ${note}` : item.localeTag || ''
}
const rules = {
  localeTag: [{ required: true, message: '请输入语言标签', trigger: 'blur' }]
}

async function getList() {
  loading.value = true
  try {
    list.value = (await listLocales()) || []
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  form.value = { localeTag: '', aliasCodes: '', fallback: '', direction: 'ltr', enabled: true, displayName: '', remark: '', sort: list.value.length + 1 }
  isEdit.value = false
  open.value = true
  if (formRef.value) formRef.value.clearValidate()
}

function handleEdit(row) {
  form.value = { ...row }
  isEdit.value = true
  open.value = true
  if (formRef.value) formRef.value.clearValidate()
}

function submitForm() {
  formRef.value.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      await saveLocale(form.value)
      ElMessage.success('保存成功')
      open.value = false
      getList()
    } finally {
      submitting.value = false
    }
  })
}

onMounted(getList)
</script>
