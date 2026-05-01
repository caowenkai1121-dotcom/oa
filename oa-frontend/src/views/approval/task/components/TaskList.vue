<template>
  <div class="task-list">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="申请标题/申请人" clearable @keyup.enter="handleSearch" style="width: 200px" />
        </el-form-item>
        <el-form-item label="类型" v-if="type !== 'cc'">
          <el-select v-model="queryParams.businessType" placeholder="全部类型" clearable style="width: 150px">
            <el-option label="请假" value="LEAVE" />
            <el-option label="加班" value="OVERTIME" />
            <el-option label="出差" value="TRAVEL" />
            <el-option label="报销" value="EXPENSE" />
          </el-select>
        </el-form-item>
        <el-form-item label="紧急程度" v-if="type === 'todo'">
          <el-select v-model="queryParams.urgentLevel" placeholder="全部" clearable style="width: 120px">
            <el-option label="普通" :value="1" />
            <el-option label="紧急" :value="2" />
            <el-option label="非常紧急" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" v-if="type === 'mine'">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="待审批" :value="0" />
            <el-option label="审批中" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
            <el-option label="已撤回" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <el-table
      ref="tableRef"
      :data="tableData"
      v-loading="loading"
      border
      stripe
      @selection-change="handleSelectionChange"
      @sort-change="handleSortChange"
    >
      <el-table-column v-if="selectable" type="selection" width="50" align="center" />
      <el-table-column prop="title" label="申请标题" min-width="200" sortable="custom">
        <template #default="{ row }">
          <div class="title-cell">
            <span class="title-text" @click="$emit('view', row)">{{ row.title }}</span>
            <el-tag v-if="row.urgentLevel >= 2" :type="row.urgentLevel === 3 ? 'danger' : 'warning'" size="small" effect="dark">
              {{ row.urgentLevel === 3 ? '非常紧急' : '紧急' }}
            </el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="deptName" label="申请部门" width="120" />
      <el-table-column prop="businessTypeText" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getBusinessTypeTag(row.businessType)">
            {{ row.businessTypeText }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="currentNodeName" label="当前节点" width="120" v-if="type !== 'done'">
        <template #default="{ row }">
          <el-tooltip v-if="row.currentNodeName" :content="row.currentNodeName" placement="top">
            <span class="node-name">{{ row.currentNodeName }}</span>
          </el-tooltip>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="当前审批人" width="150" v-if="type === 'todo'">
        <template #default="{ row }">
          <div v-if="row.currentApprovers?.length" class="approver-cell">
            <el-avatar
              v-for="(a, index) in row.currentApprovers.slice(0, 2)"
              :key="a.userId"
              :size="24"
              :style="{ marginLeft: index > 0 ? '-8px' : '0' }"
            >
              {{ a.userName?.charAt(0) }}
            </el-avatar>
            <span v-if="row.currentApprovers.length > 2" class="more-count">
              +{{ row.currentApprovers.length - 2 }}
            </span>
          </div>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="statusText" label="状态" width="100" sortable="custom">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)" effect="plain">
            {{ row.statusText }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="submitTime" label="提交时间" width="160" sortable="custom">
        <template #default="{ row }">
          <div class="time-cell">
            <el-icon><Clock /></el-icon>
            <span>{{ formatDateTime(row.submitTime) }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="$emit('view', row)">
            <el-icon><View /></el-icon>查看
          </el-button>
          <el-button v-if="row.canApprove && type === 'todo'" type="success" link @click="handleQuickApprove(row, 1)">
            <el-icon><Check /></el-icon>同意
          </el-button>
          <el-button v-if="row.canApprove && type === 'todo'" type="danger" link @click="handleQuickApprove(row, 2)">
            <el-icon><Close /></el-icon>拒绝
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getList"
        @current-change="getList"
      />
    </div>

    <!-- 快速审批对话框 -->
    <el-dialog v-model="quickApproveVisible" :title="quickAction === 1 ? '快速同意' : '快速拒绝'" width="400px">
      <el-form :model="quickForm">
        <el-form-item label="审批意见">
          <el-input
            v-model="quickForm.opinion"
            type="textarea"
            :rows="3"
            :placeholder="quickAction === 1 ? '同意原因（选填）' : '拒绝原因（选填）'"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="quickApproveVisible = false">取消</el-button>
        <el-button :type="quickAction === 1 ? 'success' : 'danger'" @click="confirmQuickApprove" :loading="quickLoading">
          确认{{ quickAction === 1 ? '同意' : '拒绝' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Clock, View, Check, Close } from '@element-plus/icons-vue'
import { getTodoList, getDoneList, getMineList, getCcList, executeAction } from '@/api/approval'
import { formatDateTime } from '@/utils/format'

const props = defineProps({
  type: {
    type: String,
    default: 'todo'
  },
  selectable: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['view', 'selection-change'])

const tableRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  businessType: '',
  status: null,
  urgentLevel: null,
  dateRange: null,
  orderBy: '',
  orderDirection: ''
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)

const quickApproveVisible = ref(false)
const quickLoading = ref(false)
const quickAction = ref(1)
const quickForm = reactive({
  taskId: null,
  opinion: ''
})

const getBusinessTypeTag = (type) => {
  const map = {
    'LEAVE': 'primary',
    'OVERTIME': 'warning',
    'TRAVEL': 'success',
    'EXPENSE': 'danger'
  }
  return map[type] || 'info'
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: 'info', 5: 'warning' }
  return map[status] || 'info'
}

const handleSelectionChange = (selection) => {
  emit('selection-change', selection)
}

const handleSortChange = ({ prop, order }) => {
  if (order) {
    queryParams.orderBy = prop
    queryParams.orderDirection = order === 'ascending' ? 'asc' : 'desc'
  } else {
    queryParams.orderBy = ''
    queryParams.orderDirection = ''
  }
  getList()
}

const handleQuickApprove = (row, action) => {
  // 使用 taskId 字段（后端返回的任务ID）
  quickForm.taskId = row.taskId
  quickForm.opinion = ''
  quickAction.value = action
  quickApproveVisible.value = true
}

const confirmQuickApprove = async () => {
  quickLoading.value = true
  try {
    await executeAction({
      taskId: quickForm.taskId,
      action: quickAction.value,
      opinion: quickForm.opinion
    })
    ElMessage.success(quickAction.value === 1 ? '已同意' : '已拒绝')
    quickApproveVisible.value = false
    getList()
  } catch (e) {
    console.error(e)
  } finally {
    quickLoading.value = false
  }
}

const getList = async () => {
  loading.value = true
  try {
    let res
    const params = { ...queryParams }

    // 处理时间范围
    if (params.dateRange && params.dateRange.length === 2) {
      params.startDate = params.dateRange[0]
      params.endDate = params.dateRange[1]
      delete params.dateRange
    }

    switch (props.type) {
      case 'todo':
        res = await getTodoList(params)
        break
      case 'done':
        res = await getDoneList(params)
        break
      case 'mine':
        res = await getMineList(params)
        break
      case 'cc':
        res = getCcList ? await getCcList(params) : { data: { records: [], total: 0 } }
        break
      default:
        res = { data: { records: [], total: 0 } }
    }

    // 兼容不同的数据格式
    const records = res.data?.records || res.data || []
    tableData.value = records.map(item => ({
      ...item,
      // 确保 taskId 存在，用于审批操作
      taskId: item.taskId || item.id,
      // 确保记录ID存在
      recordId: item.recordId,
      // 设置当前节点名称
      currentNodeName: item.nodeName || item.currentNodeName,
      // 待办任务都可以审批
      canApprove: props.type === 'todo' && item.taskStatus === 0
    }))
    total.value = res.data?.total || res.total || 0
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
  queryParams.businessType = ''
  queryParams.status = null
  queryParams.urgentLevel = null
  queryParams.dateRange = null
  queryParams.orderBy = ''
  queryParams.orderDirection = ''
  handleSearch()
}

watch(() => props.type, () => {
  handleReset()
})

onMounted(() => {
  getList()
})

defineExpose({
  refresh: getList
})
</script>

<style scoped>
.task-list {
  min-height: 400px;
}

.search-bar {
  margin-bottom: 15px;
}

.title-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-text {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
  color: #409eff;
}

.title-text:hover {
  text-decoration: underline;
}

.node-name {
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: inline-block;
}

.approver-cell {
  display: flex;
  align-items: center;
}

.more-count {
  margin-left: 5px;
  font-size: 12px;
  color: #909399;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #606266;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-table__row) {
  cursor: default;
}

:deep(.el-table__row:hover .title-text) {
  color: #66b1ff;
}
</style>
