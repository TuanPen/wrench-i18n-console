<template>
  <div class="app-container">
    <el-form :inline="true">
      <el-form-item>
        <el-button type="primary" v-hasPermi="['i18n:scope:edit']" @click="handleAdd">新增作用域</el-button>
        <el-button @click="getList">刷新</el-button>
      </el-form-item>
      <el-form-item>
        <span class="tip">每个作用域拥有独立的发布版本、生效指针与应急总闸；数据面配置 wrench.i18n.sidecar.release-scope 绑定对应作用域。</span>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="作用域" prop="scope" width="160" />
      <el-table-column label="名称" prop="name" min-width="160" />
      <el-table-column label="默认语言" prop="defaultLocale" width="110" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="说明" prop="description" min-width="220" show-overflow-tooltip />
      <el-table-column label="更新人" prop="updatedBy" width="110" />
      <el-table-column label="更新时间" prop="updateTime" width="180" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" v-hasPermi="['i18n:scope:edit']" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" v-hasPermi="['i18n:scope:edit']"
                     :disabled="row.scope === 'default'" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="open" :title="isEdit ? '编辑作用域' : '新增作用域'" width="520px" append-to-body>
      <el-form label-width="100px">
        <el-form-item label="作用域标识">
          <el-input v-model="form.scope" :disabled="isEdit" placeholder="小写字母开头：brand-a / tenant-x" />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="如：品牌 A" />
        </el-form-item>
        <el-form-item label="默认语言">
          <el-input v-model="form.defaultLocale" placeholder="zh-CN" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" :disabled="form.scope === 'default'" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="I18nScope">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listScopes, saveScope, deleteScope } from '@/api/i18n'

const loading = ref(false)
const submitting = ref(false)
const open = ref(false)
const isEdit = ref(false)
const list = ref([])
const form = ref({})

async function getList() {
  loading.value = true
  try {
    list.value = (await listScopes()) || []
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  form.value = { scope: '', name: '', defaultLocale: 'zh-CN', description: '', enabled: true }
  open.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.value = { ...row }
  open.value = true
}

async function submit() {
  if (!form.value.scope || !form.value.scope.trim()) {
    ElMessage.warning('请填写作用域标识')
    return
  }
  submitting.value = true
  try {
    await saveScope({
      scope: form.value.scope.trim(),
      name: form.value.name || '',
      defaultLocale: form.value.defaultLocale || 'zh-CN',
      description: form.value.description || '',
      enabled: form.value.enabled !== false
    })
    ElMessage.success('保存成功')
    open.value = false
    await getList()
  } finally {
    submitting.value = false
  }
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除作用域 ${row.scope} 吗？已发布内容和指针不会被删除，但不可再发布/回滚到该作用域。`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteScope(row.scope)
      ElMessage.success('已删除')
      await getList()
    }).catch(() => {})
}

onMounted(getList)
</script>

<style scoped>
.tip { color: #909399; font-size: 12px; }
</style>
