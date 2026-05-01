<template>
  <div class="page-container">
    <div class="page-header">
      <h3>抄送我的表单</h3>
    </div>

    <el-table :data="tableData" border v-loading="loading">
      <el-table-column prop="formNo" label="表单单号" width="160" />
      <el-table-column prop="title" label="表单标题" min-width="200" />
      <el-table-column prop="templateName" label="表单类型" width="120" />
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="抄送时间" width="160">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="handleView(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="loadData"
      @current-change="loadData"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCcForms } from '@/api/formInstance'
import { formatDateTime } from '@/utils/format'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const { data } = await getCcForms(queryParams)
    tableData.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const handleView = (row) => {
  router.push({ path: '/form/detail', query: { id: row.id } })
}

const getStatusType = (status) => {
  return { 0: 'info', 1: 'warning', 2: 'warning', 3: 'success', 4: 'danger', 5: 'info' }[status] || 'info'
}

const getStatusName = (status) => {
  return { 0: '草稿', 1: '待审批', 2: '审批中', 3: '已通过', 4: '已拒绝', 5: '已撤回' }[status] || '未知'
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
