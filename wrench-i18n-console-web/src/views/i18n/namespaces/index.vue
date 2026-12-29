<template>
  <div class="app-container">
    <el-form :inline="true" :model="queryParams">
      <el-form-item>
        <el-button type="primary" v-hasPermi="['i18n:namespace:edit']" @click="handleAdd">新增命名空间</el-button>
        <el-button @click="getList">刷新</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="命名空间" prop="namespace" width="180" />
      <el-table-column label="渠道" prop="appChannel" width="120" />
      <el-table-column label="缺词策略" prop="missingPolicy" width="160" />
      <el-table-column label="启用" prop="enabled" width="90">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="允许内嵌标记" prop="embeddedMarkerEnabled" width="130">
        <template #default="{ row }">{{ row.embeddedMarkerEnabled ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column label="说明" prop="description" min-width="200" show-overflow-tooltip />
      <el-table-column label="更新时间" prop="updateTime" width="180" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" v-hasPermi="['i18n:namespace:edit']" @click="handleEdit(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="open" :title="formTitle" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="命名空间" prop="namespace">
          <el-input v-model="form.namespace" :disabled="isEdit" placeholder="如 order" />
        </el-form-item>
        <el-form-item label="渠道" prop="appChannel">
          <el-input v-model="form.appChannel" placeholder="如 web / api" />
        </el-form-item>
        <el-form-item label="缺词策略" prop="missingPolicy">
          <el-select v-model="form.missingPolicy" style="width: 100%">
            <el-option label="回退默认语言 DEFAULT_LOCALE" value="DEFAULT_LOCALE" />
            <el-option label="返回空串 EMPTY" value="EMPTY" />
            <el-option label="返回可读 key READABLE_KEY" value="READABLE_KEY" />
          </el-select>
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" />
        </el-form-item>
        <el-form-item label="允许内嵌标记">
          <el-switch v-model="form.embeddedMarkerEnabled" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="I18nNamespace">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listNamespaces, createNamespace, saveNamespace } from '@/api/i18n'

const loading = ref(false)
const submitting = ref(false)
const open = ref(false)
const isEdit = ref(false)
const formTitle = ref('')
const list = ref([])
const formRef = ref()
const queryParams = ref({})

const form = ref({})
const rules = {
  namespace: [{ required: true, message: '请输入命名空间', trigger: 'blur' }]
}

async function getList() {
  loading.value = true
  try {
    list.value = (await listNamespaces()) || []
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.value = { namespace: '', appChannel: 'api', missingPolicy: 'DEFAULT_LOCALE', enabled: true, embeddedMarkerEnabled: false, description: '' }
  if (formRef.value) formRef.value.clearValidate()
}

function handleAdd() {
  resetForm()
  isEdit.value = false
  formTitle.value = '新增命名空间'
  open.value = true
}

function handleEdit(row) {
  form.value = { ...row }
  isEdit.value = true
  formTitle.value = '编辑命名空间'
  open.value = true
}

function submitForm() {
  formRef.value.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      if (isEdit.value) {
        await saveNamespace(form.value)
      } else {
        await createNamespace(form.value)
      }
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
