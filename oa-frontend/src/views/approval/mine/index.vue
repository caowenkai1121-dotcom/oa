<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="申请标题" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable>
            <el-option label="审批中" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
            <el-option label="已撤回" :value="4" />
            <el-option label="已退回" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="title" label="申请标题" min-width="200" />
      <el-table-column prop="businessTypeText" label="类型" width="100">
        <template #default="{ row }">
          <el-tag>{{ row.businessTypeText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="statusText" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="urgentLevelText" label="紧急程度" width="100">
        <template #default="{ row }">
          <el-tag :type="getUrgentType(row.urgentLevel)">{{ row.urgentLevelText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="当前审批人" width="150">
        <template #default="{ row }">
          <span v-if="row.currentApprovers?.length && row.status === 1">
            {{ row.currentApprovers.map(a => a.userName).join('、') }}
          </span>
          <span v-else-if="row.status === 2">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="submitTime" label="提交时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">查看</el-button>
          <el-button v-if="row.status === 1" type="warning" link @click="handleWithdraw(row)">撤回</el-button>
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
      @size-change="getList"
      @current-change="getList"
      style="margin-top: 20px; justify-content: flex-end;"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMineList, withdrawApproval } from '@/api/approval'

const router = useRouter()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: null
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: 'info', 5: 'warning' }
  return map[status] || 'info'
}

const getUrgentType = (level) => {
  const map = { 1: 'info', 2: 'warning', 3: 'danger' }
  return map[level] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getMineList(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.status = null
  handleSearch()
}

const handleView = (row) => {
  router.push({ path: '/approval/detail', query: { recordId: row.recordId } })
}

const handleWithdraw = async (row) => {
  try {
    await ElMessageBox.confirm('确定要撤回此申请吗？', '提示', {
      type: 'warning'
    })
    await withdrawApproval(row.recordId)
    ElMessage.success('撤回成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => {
  getList()
})
</script>
