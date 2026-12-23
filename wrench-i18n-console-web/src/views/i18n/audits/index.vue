<template>
  <div class="app-container">
    <el-form :inline="true">
      <el-form-item label="条数">
        <el-select v-model="limit" style="width: 120px" @change="getList">
          <el-option :value="50" label="最近 50 条" />
          <el-option :value="100" label="最近 100 条" />
          <el-option :value="200" label="最近 200 条" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="getList">刷新</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="80" />
      <el-table-column label="时间" prop="createTime" width="180" />
      <el-table-column label="对象类型" prop="targetType" width="120" />
      <el-table-column label="对象" prop="targetId" width="140" />
      <el-table-column label="动作" prop="action" width="180" />
      <el-table-column label="操作人" prop="operator" width="120" />
      <el-table-column label="链路 ID" prop="traceId" width="160" show-overflow-tooltip />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="detailOpen" title="审计详情" width="720px" append-to-body>
      <el-form label-width="90px">
        <el-form-item label="动作">{{ detail.action }}</el-form-item>
        <el-form-item label="对象">{{ detail.targetType }} / {{ detail.targetId }}</el-form-item>
        <el-form-item label="变更前">
          <pre class="json-box">{{ pretty(detail.beforeJson) }}</pre>
        </el-form-item>
        <el-form-item label="变更后">
          <pre class="json-box">{{ pretty(detail.afterJson) }}</pre>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup name="I18nAudit">
import { ref, onMounted } from 'vue'
import { listAudits } from '@/api/i18n'

const loading = ref(false)
const limit = ref(100)
const list = ref([])
const detailOpen = ref(false)
const detail = ref({})

function pretty(text) {
  if (!text) return '-'
  try {
    return JSON.stringify(JSON.parse(text), null, 2)
  } catch (e) {
    return text
  }
}

async function getList() {
  loading.value = true
  try {
    list.value = (await listAudits(limit.value)) || []
  } finally {
    loading.value = false
  }
}

function showDetail(row) {
  detail.value = row
  detailOpen.value = true
}

onMounted(getList)
</script>

<style scoped>
.json-box { background: #f5f7fa; padding: 8px; border-radius: 4px; max-height: 240px; overflow: auto; font-size: 12px; margin: 0; width: 100%; }
</style>
