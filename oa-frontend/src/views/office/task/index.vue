<template>
  <div class="page-container">
    <!-- 视图切换 -->
    <div class="view-bar">
      <el-radio-group v-model="viewMode" size="small">
        <el-radio-button label="table">列表视图</el-radio-button>
        <el-radio-button label="board">看板视图</el-radio-button>
      </el-radio-group>
      <el-button type="primary" @click="handleAdd" style="margin-left: 20px;">
        <el-icon><Plus /></el-icon>创建任务
      </el-button>
    </div>

    <!-- 列表视图 -->
    <template v-if="viewMode === 'table'">
      <!-- 标签页 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="我负责的" name="assigned" />
        <el-tab-pane label="我创建的" name="created" />
        <el-tab-pane label="我参与的" name="participated" />
      </el-tabs>

      <!-- 搜索和操作栏 -->
      <div class="table-bar">
        <el-select v-model="queryParams.status" placeholder="状态筛选" clearable style="width: 120px;" @change="getList">
          <el-option label="待开始" :value="0" />
          <el-option label="进行中" :value="1" />
          <el-option label="已完成" :value="2" />
          <el-option label="已取消" :value="3" />
        </el-select>
      </div>

      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="title" label="任务标题" min-width="200" />
        <el-table-column prop="priorityText" label="优先级" width="80">
          <template #default="{ row }">
            <el-tag :type="getPriorityType(row.priority)">{{ row.priorityText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="progress" label="进度" width="150">
          <template #default="{ row }">
            <el-progress :percentage="row.progress" :status="row.progress >= 100 ? 'success' : ''" />
          </template>
        </el-table-column>
        <el-table-column prop="assigneeName" label="负责人" width="100" />
        <el-table-column prop="dueDate" label="截止日期" width="120">
          <template #default="{ row }">
            <span :class="{ 'overdue': isOverdue(row) }">{{ row.dueDate }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status !== 2" type="success" link @click="handleComplete(row)">完成</el-button>
            <el-button v-if="row.status === 0" type="warning" link @click="handleStart(row)">开始</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="getList"
        @current-change="getList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </template>

    <!-- 看板视图 -->
    <template v-else>
      <div class="board-container" v-loading="loading">
        <div class="board-column" v-for="column in boardColumns" :key="column.status">
          <div class="column-header" :style="{ background: column.color }">
            <span class="column-title">{{ column.title }}</span>
            <span class="column-count">{{ getTasksByStatus(column.status).length }}</span>
          </div>
          <div class="column-body">
            <div
              v-for="task in getTasksByStatus(column.status)"
              :key="task.id"
              class="task-card"
              @click="handleEdit(task)"
            >
              <div class="task-header">
                <span class="task-title">{{ task.title }}</span>
                <el-tag :type="getPriorityType(task.priority)" size="small">{{ task.priorityText }}</el-tag>
              </div>
              <div class="task-progress">
                <el-progress :percentage="task.progress" :stroke-width="6" />
              </div>
              <div class="task-footer">
                <div class="task-assignee">
                  <el-avatar :size="24">{{ task.assigneeName?.charAt(0) }}</el-avatar>
                  <span>{{ task.assigneeName }}</span>
                </div>
                <div class="task-due" :class="{ overdue: isOverdue(task) }">
                  <el-icon><Clock /></el-icon>
                  {{ task.dueDate || '无截止日期' }}
                </div>
              </div>
            </div>
            <div v-if="getTasksByStatus(column.status).length === 0" class="empty-column">
              暂无任务
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- 创建/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑任务' : '创建任务'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="任务标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入任务标题" />
        </el-form-item>
        <el-form-item label="负责人" prop="assigneeId">
          <el-select v-model="form.assigneeId" placeholder="请选择负责人" filterable style="width: 100%">
            <el-option v-for="user in userOptions" :key="user.id" :label="user.realName" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="参与人">
          <el-select v-model="form.participantIdList" multiple placeholder="请选择参与人" filterable style="width: 100%">
            <el-option v-for="user in userOptions" :key="user.id" :label="user.realName" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-radio-group v-model="form.priority">
            <el-radio :label="1">低</el-radio>
            <el-radio :label="2">中</el-radio>
            <el-radio :label="3">高</el-radio>
            <el-radio :label="4">紧急</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="form.startDate" type="date" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="截止日期">
          <el-date-picker v-model="form.dueDate" type="date" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="任务描述">
          <el-input v-model="form.content" type="textarea" rows="3" placeholder="请输入任务描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 进度更新对话框 -->
    <el-dialog v-model="progressDialogVisible" title="更新进度" width="400px">
      <el-slider v-model="progressValue" :min="0" :max="100" show-input />
      <template #footer>
        <el-button @click="progressDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProgress">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Clock } from '@element-plus/icons-vue'
import {
  createTask, updateTask, deleteTask,
  getMyCreatedTask, getMyAssignedTask, getMyParticipatedTask,
  updateTaskStatus, updateTaskProgress
} from '@/api/task'
import { getUserPage } from '@/api/user'
import dayjs from 'dayjs'
import { formatDateTime } from '@/utils/format'

const viewMode = ref('table')
const activeTab = ref('assigned')
const loading = ref(false)
const dialogVisible = ref(false)
const progressDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentTask = ref(null)
const progressValue = ref(0)
const allTasks = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 100, // 看板需要更多数据
  status: null
})

const tableData = ref([])
const total = ref(0)
const userOptions = ref([])

// 看板列配置
const boardColumns = [
  { title: '待开始', status: 0, color: '#909399' },
  { title: '进行中', status: 1, color: '#409eff' },
  { title: '已完成', status: 2, color: '#67c23a' },
  { title: '已取消', status: 3, color: '#f56c6c' }
]

// 根据状态获取任务列表
const getTasksByStatus = (status) => {
  return allTasks.value.filter(task => task.status === status)
}

const form = reactive({
  id: null,
  title: '',
  content: '',
  assigneeId: null,
  participantIdList: [],
  priority: 2,
  startDate: null,
  dueDate: null
})

const rules = {
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  assigneeId: [{ required: true, message: '请选择负责人', trigger: 'change' }]
}

const getPriorityType = (priority) => {
  const map = { 1: 'info', 2: '', 3: 'warning', 4: 'danger' }
  return map[priority] || ''
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: '', 2: 'success', 3: 'danger' }
  return map[status] || 'info'
}

const isOverdue = (row) => {
  if (row.status === 2 || !row.dueDate) return false
  return dayjs(row.dueDate).isBefore(dayjs(), 'day')
}

const getList = async () => {
  loading.value = true
  try {
    let res
    switch (activeTab.value) {
      case 'created':
        res = await getMyCreatedTask(queryParams)
        break
      case 'assigned':
        res = await getMyAssignedTask(queryParams)
        break
      case 'participated':
        res = await getMyParticipatedTask(queryParams)
        break
    }
    tableData.value = res.data?.records || []
    allTasks.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const loadUsers = async () => {
  try {
    const res = await getUserPage({ pageNum: 1, pageSize: 1000 })
    userOptions.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleTabChange = () => {
  queryParams.pageNum = 1
  getList()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    title: '',
    content: '',
    assigneeId: null,
    participantIdList: [],
    priority: 2,
    startDate: null,
    dueDate: null
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    title: row.title,
    content: row.content,
    assigneeId: row.assigneeId,
    participantIdList: row.participantIds ? row.participantIds.split(',').map(Number) : [],
    priority: row.priority,
    startDate: row.startDate,
    dueDate: row.dueDate
  })
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此任务吗？', '提示', { type: 'warning' })
    await deleteTask(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleStart = async (row) => {
  try {
    await updateTaskStatus(row.id, 1)
    ElMessage.success('任务已开始')
    getList()
  } catch (e) {
    console.error(e)
  }
}

const handleComplete = async (row) => {
  currentTask.value = row
  progressValue.value = row.progress || 100
  progressDialogVisible.value = true
}

const submitProgress = async () => {
  try {
    await updateTaskProgress(currentTask.value.id, progressValue.value)
    ElMessage.success('进度已更新')
    progressDialogVisible.value = false
    getList()
  } catch (e) {
    console.error(e)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = {
      ...form,
      participantIds: form.participantIdList.join(','),
      startDate: form.startDate ? dayjs(form.startDate).format('YYYY-MM-DD') : null,
      dueDate: form.dueDate ? dayjs(form.dueDate).format('YYYY-MM-DD') : null
    }

    if (isEdit.value) {
      await updateTask(data)
    } else {
      await createTask(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    getList()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getList()
  loadUsers()
})
</script>

<style scoped>
.overdue {
  color: #f56c6c;
}

.view-bar {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.board-container {
  display: flex;
  gap: 20px;
  min-height: 600px;
  padding: 10px 0;
}

.board-column {
  flex: 1;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
}

.column-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  border-radius: 8px 8px 0 0;
  color: #fff;
}

.column-title {
  font-weight: 500;
}

.column-count {
  background: rgba(255, 255, 255, 0.3);
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
}

.column-body {
  flex: 1;
  padding: 10px;
  overflow-y: auto;
}

.task-card {
  background: #fff;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.task-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.task-title {
  font-weight: 500;
  color: #303133;
  flex: 1;
  margin-right: 8px;
  line-height: 1.4;
}

.task-progress {
  margin-bottom: 10px;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.task-assignee {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #606266;
}

.task-due {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.task-due.overdue {
  color: #f56c6c;
}

.empty-column {
  text-align: center;
  color: #909399;
  padding: 20px;
  font-size: 13px;
}
</style>
