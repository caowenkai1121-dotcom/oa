<template>
  <div class="page-container">
    <div class="page-header">
      <h3>待我审批的表单</h3>
    </div>

    <!-- 搜索区域 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" placeholder="标题/单号/申请人" clearable />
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
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="deptName" label="申请部门" width="120" />
      <el-table-column prop="isUrgent" label="紧急" width="80" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.isUrgent" type="danger" size="small">急</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="160">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="handleView(row)">查看</el-button>
          <el-button size="small" type="success" @click="handleApprove(row)">审批</el-button>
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

    <!-- 审批对话框 -->
    <el-dialog v-model="approveVisible" title="审批表单" width="600px">
      <el-form :model="approveForm" ref="approveFormRef" label-width="80px">
        <el-form-item label="审批意见">
          <el-radio-group v-model="approveForm.action">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="意见说明">
          <el-input v-model="approveForm.opinion" type="textarea" rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitApprove">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getTodoForms } from '@/api/formInstance'
import { formatDateTime } from '@/utils/format'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const approveVisible = ref(false)
const approveFormRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const approveForm = reactive({
  instanceId: null,
  action: 1,
  opinion: ''
})

const loadData = async () => {
  loading.value = true
  try {
    const { data } = await getTodoForms(queryParams)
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
  handleSearch()
}

const handleView = (row) => {
  router.push({ path: '/form/detail', query: { id: row.id } })
}

const handleApprove = (row) => {
  approveForm.instanceId = row.id
  approveForm.action = 1
  approveForm.opinion = ''
  approveVisible.value = true
}

const handleSubmitApprove = async () => {
  // TODO: 调用审批接口
  ElMessage.success(approveForm.action === 1 ? '审批通过' : '审批拒绝')
  approveVisible.value = false
  loadData()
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
