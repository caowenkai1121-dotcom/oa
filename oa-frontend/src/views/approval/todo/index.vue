<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="申请标题" clearable @keyup.enter="handleSearch" />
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
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="deptName" label="申请部门" width="120" />
      <el-table-column prop="businessTypeText" label="类型" width="100">
        <template #default="{ row }">
          <el-tag>{{ row.businessTypeText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="urgentLevelText" label="紧急程度" width="100">
        <template #default="{ row }">
          <el-tag :type="getUrgentType(row.urgentLevel)">{{ row.urgentLevelText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="submitTime" label="提交时间" width="180" />
      <el-table-column label="当前审批人" width="150">
        <template #default="{ row }">
          <span v-if="row.currentApprovers?.length">
            {{ row.currentApprovers.map(a => a.userName).join('、') }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">查看</el-button>
          <el-button type="success" link @click="handleApprove(row)">审批</el-button>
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
import { getTodoList } from '@/api/approval'

const router = useRouter()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)

const getUrgentType = (level) => {
  const map = { 1: 'info', 2: 'warning', 3: 'danger' }
  return map[level] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getTodoList(queryParams)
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
  handleSearch()
}

const handleView = (row) => {
  router.push({ path: '/approval/detail', query: { recordId: row.recordId } })
}

const handleApprove = (row) => {
  router.push({ path: '/approval/detail', query: { recordId: row.recordId } })
}

onMounted(() => {
  getList()
})
</script>
