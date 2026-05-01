<template>
  <div class="page-container">
    <div class="page-header">
      <h3>表单数据查询</h3>
    </div>

    <!-- 搜索区域 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="表单类型">
        <el-select v-model="queryParams.templateId" placeholder="请选择表单类型" clearable>
          <el-option v-for="t in templateList" :key="t.id" :label="t.formName" :value="t.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" placeholder="标题/单号/申请人" clearable />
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
      <el-form-item label="申请时间">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="success" @click="handleExport">导出</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :data="tableData" border v-loading="loading" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="formNo" label="表单单号" width="160" />
      <el-table-column prop="title" label="表单标题" min-width="200" />
      <el-table-column prop="templateName" label="表单类型" width="120" />
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="deptName" label="申请部门" width="120" />
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="160">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="handleView(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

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
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getInstancePage, exportFormData } from '@/api/formInstance'
import { getCanSubmitForms } from '@/api/formTemplate'
import { formatDateTime } from '@/utils/format'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const templateList = ref([])
const selectedIds = ref([])
const dateRange = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  templateId: null,
  keyword: '',
  status: null,
  startTime: '',
  endTime: ''
})

watch(dateRange, (val) => {
  if (val && val.length === 2) {
    queryParams.startTime = val[0]
    queryParams.endTime = val[1]
  } else {
    queryParams.startTime = ''
    queryParams.endTime = ''
  }
})

const loadData = async () => {
  loading.value = true
  try {
    const { data } = await getInstancePage(queryParams)
    tableData.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const loadTemplates = async () => {
  const { data } = await getCanSubmitForms()
  templateList.value = data || []
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.templateId = null
  queryParams.keyword = ''
  queryParams.status = null
  dateRange.value = []
  handleSearch()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleView = (row) => {
  router.push({ path: '/form/detail', query: { id: row.id } })
}

const handleExport = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要导出的数据')
    return
  }
  const res = await exportFormData(selectedIds.value)
  const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = '表单数据.xlsx'
  link.click()
  window.URL.revokeObjectURL(url)
}

const getStatusType = (status) => {
  return { 0: 'info', 1: 'warning', 2: 'warning', 3: 'success', 4: 'danger', 5: 'info' }[status] || 'info'
}

const getStatusName = (status) => {
  return { 0: '草稿', 1: '待审批', 2: '审批中', 3: '已通过', 4: '已拒绝', 5: '已撤回' }[status] || '未知'
}

onMounted(() => {
  loadData()
  loadTemplates()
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
