<template>
  <div class="monitor-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>流程监控</h2>
        <p>监控流程实例运行状态，分析流程效率</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon :size="28"><Timer /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.running }}</div>
              <div class="stat-label">运行中</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);">
              <el-icon :size="28"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.completed }}</div>
              <div class="stat-label">已完成</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fc4a1a 0%, #f7b733 100%);">
              <el-icon :size="28"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.timeout }}</div>
              <div class="stat-label">超时任务</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="28"><DataAnalysis /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.avgTime }}</div>
              <div class="stat-label">平均耗时(小时)</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="流程名称">
          <el-input v-model="queryParams.processName" placeholder="流程名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="发起人">
          <el-input v-model="queryParams.applicantName" placeholder="发起人" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="运行中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已终止" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 流程实例列表 -->
    <el-card class="table-card">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="processDefinitionName" label="流程名称" min-width="150" />
        <el-table-column prop="businessKey" label="业务编号" width="120" />
        <el-table-column prop="startUserName" label="发起人" width="100" />
        <el-table-column prop="title" label="申请标题" min-width="180" />
        <el-table-column label="当前节点" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1">{{ row.currentNodeName || '进行中' }}</el-tag>
            <el-tag v-else type="info">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="发起时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="耗时" width="100">
          <template #default="{ row }">
            {{ formatDuration(row.duration) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button type="info" link @click="handleDiagram(row)">流程图</el-button>
            <el-button v-if="row.status === 1" type="warning" link @click="handleTerminate(row)">终止</el-button>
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
    </el-card>

    <!-- 流程图对话框 -->
    <el-dialog v-model="diagramVisible" title="流程图" width="80%" top="5vh">
      <div class="diagram-container">
        <img v-if="diagramUrl" :src="diagramUrl" alt="流程图" style="max-width: 100%;" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Timer, CircleCheck, Warning, DataAnalysis } from '@element-plus/icons-vue'
import { getProcessInstanceList, getProcessDiagramUrl, deleteProcessInstance } from '@/api/flowable'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const diagramVisible = ref(false)
const diagramUrl = ref('')

const statistics = reactive({
  running: 0,
  completed: 0,
  timeout: 0,
  avgTime: 0
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  processName: '',
  applicantName: '',
  status: null,
  dateRange: null
})

const tableData = ref([])
const total = ref(0)

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return map[status] || 'info'
}

const formatDuration = (ms) => {
  if (!ms) return '-'
  const hours = Math.floor(ms / (1000 * 60 * 60))
  const minutes = Math.floor((ms % (1000 * 60 * 60)) / (1000 * 60))
  if (hours > 0) {
    return `${hours}小时${minutes}分钟`
  }
  return `${minutes}分钟`
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getProcessInstanceList()
    tableData.value = (res.data || []).map(item => ({
      ...item,
      statusText: item.status === 0 ? '待提交' : item.status === 1 ? '运行中' : item.status === 2 ? '已完成' : '已终止',
      duration: item.startTime ? Date.now() - new Date(item.startTime).getTime() : 0
    }))
    total.value = tableData.value.length

    // 计算统计数据
    statistics.running = tableData.value.filter(t => t.status === 1).length
    statistics.completed = tableData.value.filter(t => t.status === 2).length
    statistics.timeout = 0 // 需要后端支持
    statistics.avgTime = '-' // 需要后端支持
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const handleReset = () => {
  queryParams.processName = ''
  queryParams.applicantName = ''
  queryParams.status = null
  queryParams.dateRange = null
  handleSearch()
}

const handleView = (row) => {
  ElMessage.info('详情功能开发中')
}

const handleDiagram = (row) => {
  diagramUrl.value = getProcessDiagramUrl(row.id) + '?t=' + Date.now()
  diagramVisible.value = true
}

const handleTerminate = async (row) => {
  try {
    await ElMessageBox.confirm('确定要终止此流程吗？', '警告', { type: 'warning' })
    await deleteProcessInstance(row.id, '管理员终止')
    ElMessage.success('终止成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.monitor-page {
  padding: 20px;
}

.page-header {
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

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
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

.search-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.table-card {
  border-radius: 12px;
}

.diagram-container {
  text-align: center;
  min-height: 400px;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
}
</style>
