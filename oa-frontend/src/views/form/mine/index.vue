<template>
  <div class="page-container">
    <div class="page-header">
      <h3>我发起的表单</h3>
    </div>

    <!-- 搜索区域 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" placeholder="标题/单号" clearable />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" placeholder="请选择" clearable>
          <el-option label="草稿" :value="0" />
          <el-option label="待审批" :value="1" />
          <el-option label="审批中" :value="2" />
          <el-option label="已通过" :value="3" />
          <el-option label="已拒绝" :value="4" />
          <el-option label="已撤回" :value="5" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :data="tableData" border v-loading="loading">
      <el-table-column prop="formNo" label="表单单号" width="160" />
      <el-table-column prop="title" label="表单标题" min-width="200" />
      <el-table-column prop="templateName" label="表单类型" width="120" />
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isUrgent" label="紧急" width="80" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.isUrgent" type="danger" size="small">急</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="160">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="handleView(row)">查看</el-button>
          <el-button size="small" type="primary" link @click="handleEdit(row)" v-if="row.status === 0">编辑</el-button>
          <el-button size="small" type="primary" link @click="handleWithdraw(row)" v-if="row.status === 1 || row.status === 2">撤回</el-button>
          <el-button size="small" type="danger" link @click="handleDelete(row)" v-if="row.status === 0">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="loadData"
      @current-change="loadData"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyForms, withdrawForm, deleteInstance } from '@/api/formInstance'
import { formatDateTime } from '@/utils/format'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: null
})

const loadData = async () => {
  loading.value = true
  try {
    const { data } = await getMyForms(queryParams)
    tableData.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.status = null
  handleSearch()
}

const handleView = (row) => {
  router.push({ path: '/form/detail', query: { id: row.id } })
}

const handleEdit = (row) => {
  router.push({ path: '/form/fill', query: { id: row.id } })
}

const handleWithdraw = async (row) => {
  await ElMessageBox.confirm('确定要撤回该表单吗？', '提示', { type: 'warning' })
  await withdrawForm(row.id)
  ElMessage.success('撤回成功')
  loadData()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该表单吗？', '提示', { type: 'warning' })
  await deleteInstance(row.id)
  ElMessage.success('删除成功')
  loadData()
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

.search-form {
  margin-bottom: 20px;
}

.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
