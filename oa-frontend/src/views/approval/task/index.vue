<template>
  <div class="approval-center">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>审批中心</h2>
        <p>统一管理您的所有审批事项</p>
      </div>
      <div class="header-actions">
        <el-button v-if="activeTab === 'todo' && selectedRows.length > 0" type="success" @click="handleBatchApprove">
          <el-icon><Check /></el-icon>批量审批 ({{ selectedRows.length }})
        </el-button>
        <el-button type="primary" @click="goApply">
          <el-icon><Plus /></el-icon>发起申请
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" :class="{ active: activeTab === 'todo' }" @click="switchTab('todo')">
          <div class="stat-content">
            <div class="stat-icon todo-icon">
              <el-icon :size="28"><EditPen /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.todo }}</div>
              <div class="stat-label">待办任务</div>
            </div>
          </div>
          <div v-if="statistics.urgentTodo > 0" class="stat-badge">
            <el-badge :value="statistics.urgentTodo" type="danger">
              <span class="badge-text">紧急</span>
            </el-badge>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" :class="{ active: activeTab === 'done' }" @click="switchTab('done')">
          <div class="stat-content">
            <div class="stat-icon done-icon">
              <el-icon :size="28"><Finished /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.done }}</div>
              <div class="stat-label">已办任务</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" :class="{ active: activeTab === 'mine' }" @click="switchTab('mine')">
          <div class="stat-content">
            <div class="stat-icon mine-icon">
              <el-icon :size="28"><Promotion /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.mine }}</div>
              <div class="stat-label">我发起的</div>
            </div>
          </div>
          <div v-if="statistics.pendingMine > 0" class="stat-badge">
            <el-badge :value="statistics.pendingMine" type="warning">
              <span class="badge-text">审批中</span>
            </el-badge>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" :class="{ active: activeTab === 'cc' }" @click="switchTab('cc')">
          <div class="stat-content">
            <div class="stat-icon cc-icon">
              <el-icon :size="28"><Message /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.cc }}</div>
              <div class="stat-label">抄送我的</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Tab切换 -->
    <el-card class="content-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="待办任务" name="todo">
          <TaskList ref="todoRef" type="todo" :selectable="true" @view="handleView" @selection-change="handleSelectionChange" />
        </el-tab-pane>
        <el-tab-pane label="已办任务" name="done">
          <TaskList ref="doneRef" type="done" @view="handleView" />
        </el-tab-pane>
        <el-tab-pane label="我发起的" name="mine">
          <TaskList ref="mineRef" type="mine" @view="handleView" />
        </el-tab-pane>
        <el-tab-pane label="抄送我的" name="cc">
          <TaskList ref="ccRef" type="cc" @view="handleView" />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 批量审批对话框 -->
    <el-dialog v-model="batchDialogVisible" title="批量审批" width="500px">
      <div class="batch-info">
        <el-alert type="info" :closable="false">
          <template #title>
            已选择 <strong>{{ selectedRows.length }}</strong> 条待办事项
          </template>
        </el-alert>
        <div class="selected-list">
          <div v-for="item in selectedRows.slice(0, 5)" :key="item.id" class="selected-item">
            <el-tag size="small">{{ item.businessTypeText }}</el-tag>
            <span class="item-title">{{ item.title }}</span>
          </div>
          <div v-if="selectedRows.length > 5" class="more-items">
            还有 {{ selectedRows.length - 5 }} 条...
          </div>
        </div>
      </div>
      <el-form :model="batchForm" class="batch-form">
        <el-form-item label="审批意见">
          <el-input
            v-model="batchForm.opinion"
            type="textarea"
            :rows="3"
            placeholder="请输入审批意见（选填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleBatchAction(2)">
          <el-icon><Close /></el-icon>批量拒绝
        </el-button>
        <el-button type="success" @click="handleBatchAction(1)" :loading="batchLoading">
          <el-icon><Check /></el-icon>批量同意
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onActivated } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, EditPen, Finished, Promotion, Message, Check, Close } from '@element-plus/icons-vue'
import TaskList from './components/TaskList.vue'
import { getTodoList, getDoneList, getMineList, getCcList, executeAction } from '@/api/approval'

const router = useRouter()

const activeTab = ref('todo')
const todoRef = ref(null)
const doneRef = ref(null)
const mineRef = ref(null)
const ccRef = ref(null)
const selectedRows = ref([])
const batchDialogVisible = ref(false)
const batchLoading = ref(false)

const batchForm = reactive({
  opinion: ''
})

const statistics = reactive({
  todo: 0,
  done: 0,
  mine: 0,
  cc: 0,
  urgentTodo: 0,
  pendingMine: 0
})

const switchTab = (tab) => {
  activeTab.value = tab
  selectedRows.value = []
}

const handleTabChange = (tab) => {
  selectedRows.value = []
  loadStatistics()
}

const goApply = () => {
  router.push('/approval/apply')
}

const handleView = (row) => {
  router.push({ path: '/approval/detail', query: { recordId: row.recordId || row.id } })
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const handleBatchApprove = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要审批的任务')
    return
  }
  batchForm.opinion = ''
  batchDialogVisible.value = true
}

const handleBatchAction = async (action) => {
  const actionText = action === 1 ? '同意' : '拒绝'

  try {
    await ElMessageBox.confirm(
      `确定要批量${actionText}这 ${selectedRows.value.length} 条申请吗？`,
      '批量审批确认',
      { type: 'warning' }
    )
  } catch {
    return
  }

  batchLoading.value = true
  try {
    // 并行执行所有审批操作
    const promises = selectedRows.value.map(item =>
      executeAction({
        taskId: item.taskId || item.id,
        action,
        opinion: batchForm.opinion
      }).catch(err => {
        console.error(`审批失败: ${item.title}`, err)
        return null
      })
    )

    const results = await Promise.all(promises)
    const successCount = results.filter(r => r !== null).length
    const failCount = results.length - successCount

    if (failCount === 0) {
      ElMessage.success(`批量${actionText}成功，共处理 ${successCount} 条`)
    } else {
      ElMessage.warning(`${actionText}完成，成功 ${successCount} 条，失败 ${failCount} 条`)
    }

    batchDialogVisible.value = false
    selectedRows.value = []

    // 刷新列表和统计
    todoRef.value?.refresh()
    loadStatistics()
  } catch (e) {
    console.error(e)
  } finally {
    batchLoading.value = false
  }
}

const loadStatistics = async () => {
  try {
    const [todoRes, doneRes, mineRes, ccRes] = await Promise.all([
      getTodoList({ pageNum: 1, pageSize: 1 }).catch(() => ({ data: { total: 0 } })),
      getDoneList({ pageNum: 1, pageSize: 1 }).catch(() => ({ data: { total: 0 } })),
      getMineList({ pageNum: 1, pageSize: 1 }).catch(() => ({ data: { total: 0 } })),
      getCcList ? getCcList({ pageNum: 1, pageSize: 1 }).catch(() => ({ data: { total: 0 } })) : Promise.resolve({ data: { total: 0 } })
    ])

    statistics.todo = todoRes.data?.total || 0
    statistics.done = doneRes.data?.total || 0
    statistics.mine = mineRes.data?.total || 0
    statistics.cc = ccRes.data?.total || 0

    // 获取紧急待办数量
    const urgentRes = await getTodoList({ pageNum: 1, pageSize: 1, urgentLevel: 3 }).catch(() => ({ data: { total: 0 } }))
    statistics.urgentTodo = urgentRes.data?.total || 0

    // 获取审批中的申请数量
    const pendingRes = await getMineList({ pageNum: 1, pageSize: 1, status: 1 }).catch(() => ({ data: { total: 0 } }))
    statistics.pendingMine = pendingRes.data?.total || 0
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
}

onMounted(() => {
  loadStatistics()
})

// 页面激活时刷新数据
onActivated(() => {
  loadStatistics()
  if (activeTab.value === 'todo' && todoRef.value) {
    todoRef.value.refresh()
  }
})
</script>

<style scoped>
.approval-center {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-info h2 {
  margin: 0;
  font-size: 22px;
  color: #303133;
}

.header-info p {
  margin: 5px 0 0;
  font-size: 14px;
  color: #909399;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
  position: relative;
  overflow: visible;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-card.active {
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.todo-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.done-icon {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.mine-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.cc-icon {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-badge {
  position: absolute;
  top: -8px;
  right: -8px;
}

.badge-text {
  font-size: 12px;
  padding: 2px 6px;
}

.content-card {
  border-radius: 12px;
}

.content-card :deep(.el-card__body) {
  padding: 0;
}

.content-card :deep(.el-tabs__header) {
  margin: 0;
  padding: 0 20px;
  background: #f5f7fa;
}

.content-card :deep(.el-tabs__content) {
  padding: 20px;
}

/* 批量审批对话框 */
.batch-info {
  margin-bottom: 20px;
}

.selected-list {
  margin-top: 15px;
  max-height: 200px;
  overflow-y: auto;
}

.selected-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  border-bottom: 1px solid #ebeef5;
}

.selected-item:last-child {
  border-bottom: none;
}

.item-title {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 14px;
}

.more-items {
  text-align: center;
  color: #909399;
  font-size: 13px;
  padding: 10px 0;
}

.batch-form {
  margin-top: 20px;
}
</style>
