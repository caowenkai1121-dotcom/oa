<template>
  <div class="online-users-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>在线用户</h2>
        <p>实时监控当前在线用户状态</p>
      </div>
      <div class="header-actions">
        <el-button type="danger" :disabled="selectedUsers.length === 0" @click="handleBatchForceLogout">
          <el-icon><SwitchButton /></el-icon>强制下线 ({{ selectedUsers.length }})
        </el-button>
        <el-button @click="getList">
          <el-icon><Refresh /></el-icon>刷新
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card online">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.onlineCount }}</div>
              <div class="stat-label">在线人数</div>
            </div>
          </div>
          <div class="stat-pulse"></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67c23a;">
              <el-icon :size="28"><Monitor /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pcCount }}</div>
              <div class="stat-label">PC端在线</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c;">
              <el-icon :size="28"><Iphone /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.mobileCount }}</div>
              <div class="stat-label">移动端在线</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #909399;">
              <el-icon :size="28"><Timer /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.avgOnlineTime }}min</div>
              <div class="stat-label">平均在线时长</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true">
        <el-form-item label="用户名">
          <el-input v-model="queryParams.username" placeholder="请输入用户名" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="queryParams.deptId" placeholder="全部" clearable filterable style="width: 150px">
            <el-option v-for="dept in deptOptions" :key="dept.id" :label="dept.deptName" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="登录时间">
          <el-date-picker
            v-model="queryParams.loginTimeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 360px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 用户列表 -->
    <el-card class="list-card">
      <el-table
        ref="tableRef"
        :data="tableData"
        v-loading="loading"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="28" :src="row.avatar">{{ row.realName?.charAt(0) }}</el-avatar>
              <span>{{ row.realName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column prop="ipAddress" label="IP地址" width="140" />
        <el-table-column prop="location" label="登录地点" width="120">
          <template #default="{ row }">
            <span>{{ row.location || '未知' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="browser" label="浏览器" width="120">
          <template #default="{ row }">
            <el-tooltip :content="row.browser">
              <span class="browser-info">{{ row.browser?.split(' ')[0] }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="os" label="操作系统" width="100">
          <template #default="{ row }">
            <el-tooltip :content="row.os">
              <span class="os-info">{{ row.os?.split(' ')[0] }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="deviceType" label="终端类型" width="90">
          <template #default="{ row }">
            <el-tag :type="row.deviceType === 'mobile' ? 'warning' : 'success'" size="small">
              {{ row.deviceType === 'mobile' ? '移动端' : 'PC端' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="loginTime" label="登录时间" width="160" sortable />
        <el-table-column prop="onlineDuration" label="在线时长" width="100">
          <template #default="{ row }">
            {{ formatDuration(row.onlineDuration) }}
          </template>
        </el-table-column>
        <el-table-column prop="statusText" label="状态" width="80">
          <template #default="{ row }">
            <el-tag type="success" effect="dark">
              <el-icon class="online-dot"><CircleCheck /></el-icon>在线
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button type="danger" link @click="handleForceLogout(row)">下线</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next"
        @size-change="getList"
        @current-change="getList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 用户详情对话框 -->
    <el-dialog v-model="detailVisible" title="在线用户详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ detail.username }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ detail.realName }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ detail.deptName }}</el-descriptions-item>
        <el-descriptions-item label="岗位">{{ detail.positionName }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ detail.ipAddress }}</el-descriptions-item>
        <el-descriptions-item label="登录地点">{{ detail.location || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="浏览器" :span="2">{{ detail.browser }}</el-descriptions-item>
        <el-descriptions-item label="操作系统" :span="2">{{ detail.os }}</el-descriptions-item>
        <el-descriptions-item label="终端类型">{{ detail.deviceType === 'mobile' ? '移动端' : 'PC端' }}</el-descriptions-item>
        <el-descriptions-item label="终端信息">{{ detail.deviceInfo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="登录时间">{{ detail.loginTime }}</el-descriptions-item>
        <el-descriptions-item label="在线时长">{{ formatDuration(detail.onlineDuration) }}</el-descriptions-item>
        <el-descriptions-item label="Token过期时间" :span="2">{{ detail.tokenExpireTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="danger" @click="handleForceLogout(detail); detailVisible = false;">强制下线</el-button>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Monitor, Iphone, Timer, Refresh, SwitchButton, CircleCheck } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { getDeptList } from '@/api/dept'

const loading = ref(false)
const tableRef = ref(null)
const detailVisible = ref(false)
const detail = ref({})
const selectedUsers = ref([])
const deptOptions = ref([])

const statistics = reactive({
  onlineCount: 0,
  pcCount: 0,
  mobileCount: 0,
  avgOnlineTime: 0
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  deptId: null,
  loginTimeRange: null
})

const tableData = ref([])
const total = ref(0)

// 格式化时长
const formatDuration = (minutes) => {
  if (!minutes) return '-'
  if (minutes < 60) return `${minutes}分钟`
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await request({ url: '/monitor/online/statistics', method: 'get' })
    if (res.data) {
      Object.assign(statistics, res.data)
    }
  } catch (e) {
    console.error(e)
  }
}

// 加载列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.loginTimeRange && params.loginTimeRange.length === 2) {
      params.loginStartTime = params.loginTimeRange[0]
      params.loginEndTime = params.loginTimeRange[1]
      delete params.loginTimeRange
    }

    const res = await request({ url: '/monitor/online/list', method: 'get', params })
    // 后端返回的是 data 数组，不是 data.records
    tableData.value = res.data || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

// 加载部门
const loadDepts = async () => {
  try {
    const res = await getDeptList()
    deptOptions.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleReset = () => {
  queryParams.username = ''
  queryParams.deptId = null
  queryParams.loginTimeRange = null
  queryParams.pageNum = 1
  getList()
}

const handleSelectionChange = (selection) => {
  selectedUsers.value = selection
}

const handleView = (row) => {
  detail.value = row
  detailVisible.value = true
}

// 强制下线
const handleForceLogout = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要强制用户"${row.realName}"下线吗？`, '提示', { type: 'warning' })
    await request({ url: `/monitor/online/force-logout/${row.id}`, method: 'post' })
    ElMessage.success('已强制下线')
    getList()
    loadStatistics()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

// 批量强制下线
const handleBatchForceLogout = async () => {
  try {
    await ElMessageBox.confirm(`确定要强制选中的 ${selectedUsers.value.length} 个用户下线吗？`, '提示', { type: 'warning' })
    const ids = selectedUsers.value.map(u => u.id)
    await request({ url: '/monitor/online/force-logout-batch', method: 'post', data: ids })
    ElMessage.success('已批量强制下线')
    getList()
    loadStatistics()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

let refreshTimer = null

onMounted(() => {
  loadDepts()
  getList()
  loadStatistics()

  // 每30秒自动刷新
  refreshTimer = setInterval(() => {
    loadStatistics()
  }, 30000)
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style scoped>
.online-users-page {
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
  position: relative;
  overflow: hidden;
}

.stat-card.online {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.stat-card.online .stat-label,
.stat-card.online .stat-value {
  color: #fff;
}

.stat-card .stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-card .stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-card .stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-card .stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-pulse {
  position: absolute;
  top: 15px;
  right: 15px;
  width: 12px;
  height: 12px;
  background: #67c23a;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(103, 194, 58, 0.7);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(103, 194, 58, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(103, 194, 58, 0);
  }
}

.search-card,
.list-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.browser-info,
.os-info {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: inline-block;
  max-width: 80px;
}

.online-dot {
  animation: blink 1s infinite;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}
</style>
