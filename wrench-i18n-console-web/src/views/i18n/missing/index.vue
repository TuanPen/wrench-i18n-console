<template>
  <div class="app-container">
    <el-form :inline="true" :model="queryParams">
      <el-form-item label="命名空间">
        <el-input v-model="queryParams.namespace" clearable placeholder="全部" style="width: 180px" @keyup.enter="getList" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="getList">查询</el-button>
        <el-button @click="getList">刷新</el-button>
      </el-form-item>
    </el-form>

    <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px"
              title="数据来自数据面定时上报的转换缺失统计；缺失 key 返回给调用方的是可读 key，可在此按次数排序后到词条页补录并发布。" />

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="命名空间" prop="namespace" width="140" />
      <el-table-column label="缺失 Key" prop="key" min-width="240" show-overflow-tooltip />
      <el-table-column label="请求语言" prop="locale" width="110" />
      <el-table-column label="累计次数" prop="missingCount" width="110" sortable />
      <el-table-column label="首次出现" prop="firstSeen" width="180" />
      <el-table-column label="最近出现" prop="lastSeen" width="180" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" v-hasPermi="['i18n:key:edit']" @click="handleAddKey(row)">补录词条</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && !list.length" description="暂无缺失词条数据" />
  </div>
</template>

<script setup name="I18nMissing">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listMissingKeys } from '@/api/i18n'

const router = useRouter()

const loading = ref(false)
const list = ref([])
const queryParams = ref({ namespace: '' })

async function getList() {
  loading.value = true
  try {
    list.value = (await listMissingKeys({
      namespace: queryParams.value.namespace || undefined,
      limit: 200
    })) || []
  } finally {
    loading.value = false
  }
}

function handleAddKey(row) {
  const namespace = row.namespace || ''
  const fullKey = row.key || ''
  let rest = fullKey.startsWith(namespace + '.') ? fullKey.slice(namespace.length + 1) : fullKey
  const dot = rest.indexOf('.')
  const module = dot > 0 ? rest.slice(0, dot) : ''
  const name = dot > 0 ? rest.slice(dot + 1) : rest
  router.push({ path: '/i18n/keys', query: { action: 'add', namespace, module, name } })
}

onMounted(getList)
</script>
