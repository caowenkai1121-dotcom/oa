<template>
  <div class="operation-log-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>操作日志</h2>
        <p>记录用户操作行为，便于审计追踪</p>
      </div>
      <div class="header-actions">
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>导出
        </el-button>
        <el-button @click="handleClear">
          <el-icon><Delete /></el-icon>清空日志
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.todayCount }}</div>
              <div class="stat-label">今日操作</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);">
              <el-icon :size="28"><SuccessFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.successCount }}</div>
              <div class="stat-label">成功次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fc4a1a 0%, #f7b733 100%);">
              <el-icon :size="28"><CircleCloseFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.failCount }}</div>
              <div class="stat-label">失败次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="28"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.activeUsers }}</div>
              <div class="stat-label">活跃用户</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true">
        <el-form-item label="操作模块">
          <el-select v-model="queryParams.module" placeholder="全部" clearable style="width: 140px">
            <el-option label="用户管理" value="user" />
            <el-option label="角色管理" value="role" />
            <el-option label="部门管理" value="dept" />
            <el-option label="审批流程" value="approval" />
            <el-option label="人事管理" value="hr" />
            <el-option label="系统设置" value="system" />
            <el-option label="登录登出" value="login" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="queryParams.operationType" placeholder="全部" clearable style="width: 120px">
            <el-option label="新增" value="add" />
            <el-option label="修改" value="update" />
            <el-option label="删除" value="delete" />
            <el-option label="查询" value="query" />
            <el-option label="导出" value="export" />
            <el-option label="登录" value="login" />
            <el-option label="登出" value="logout" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 100px">
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="queryParams.operator" placeholder="用户名" clearable style="width: 120px" />
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="queryParams.timeRange"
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

    <!-- 日志列表 -->
    <el-card class="list-card">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="moduleText" label="操作模块" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.moduleText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operationTypeText" label="操作类型" width="90">
          <template #default="{ row }">
            <el-tag :type="getOperationType(row.operationType)" size="small">
              {{ row.operationTypeText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="操作描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column prop="ipAddress" label="IP地址" width="130" />
        <el-table-column prop="location" label="操作地点" width="100">
          <template #default="{ row }">
            {{ row.location || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="statusText" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="耗时" width="80">
          <template #default="{ row }">
            {{ row.duration ? row.duration + 'ms' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="160" sortable>
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[20, 50, 100, 200]"
        layout="total, sizes, prev, pager, next"
        @size-change="getList"
        @current-change="getList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="操作日志详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="操作模块">{{ detail.moduleText }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ detail.operationTypeText }}</el-descriptions-item>
        <el-descriptions-item label="操作描述" :span="2">{{ detail.title }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ detail.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="操作账号">{{ detail.operatorUsername }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ detail.ipAddress }}</el-descriptions-item>
        <el-descriptions-item label="操作地点">{{ detail.location || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="浏览器">{{ detail.browser || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作系统">{{ detail.os || '-' }}</el-descriptions-item>
        <el-descriptions-item label="请求方式">{{ detail.requestMethod }}</el-descriptions-item>
        <el-descriptions-item label="请求URL" :span="2">{{ detail.requestUrl }}</el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <el-input v-model="detail.requestParams" type="textarea" rows="3" readonly />
        </el-descriptions-item>
        <el-descriptions-item label="响应结果" :span="2">
          <el-input v-model="detail.responseResult" type="textarea" rows="3" readonly />
        </el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.statusText }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ detail.duration ? detail.duration + 'ms' : '-' }}</el-descriptions-item>
        <el-descriptions-item v-if="detail.errorMsg" label="错误信息" :span="2">
          <span style="color: #f56c6c;">{{ detail.errorMsg }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="操作时间" :span="2">{{ formatDateTime(detail.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Delete, Document, SuccessFilled, CircleCloseFilled, User } from '@element-plus/icons-vue'
import request from '@/utils/request'
import dayjs from 'dayjs'
import * as XLSX from 'xlsx'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const detailVisible = ref(false)
const detail = ref({})

const statistics = reactive({
  todayCount: 0,
  successCount: 0,
  failCount: 0,
  activeUsers: 0
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 20,
  module: '',
  operationType: '',
  status: null,
  operator: '',
  timeRange: null
})

const tableData = ref([])
const total = ref(0)

const getOperationType = (type) => {
  const map = {
    add: 'success',
    update: 'warning',
    delete: 'danger',
    query: 'info',
    export: 'info',
    login: 'primary',
    logout: 'info'
  }
  return map[type] || 'info'
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await request({ url: '/monitor/log/statistics', method: 'get' })
    console.log('统计接口响应:', res)
    if (res.data) {
      Object.assign(statistics, res.data)
    }
  } catch (e) {
    // 静默处理统计接口失败，不影响列表展示
    console.warn('统计接口加载失败:', e.message)
  }
}

// 加载列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.timeRange && params.timeRange.length === 2) {
      params.startTime = params.timeRange[0]
      params.endTime = params.timeRange[1]
      delete params.timeRange
    }

    const res = await request({ url: '/monitor/log/list', method: 'get', params })
    // 后端返回的是 data 数组，不是 data.records
    tableData.value = res.data || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryParams.module = ''
  queryParams.operationType = ''
  queryParams.status = null
  queryParams.operator = ''
  queryParams.timeRange = null
  queryParams.pageNum = 1
  getList()
}

const handleDetail = (row) => {
  detail.value = row
  detailVisible.value = true
}

// 导出
const handleExport = () => {
  const exportData = tableData.value.map(item => ({
    '操作模块': item.moduleText,
    '操作类型': item.operationTypeText,
    '操作描述': item.title,
    '操作人': item.operatorName,
    'IP地址': item.ipAddress,
    '操作地点': item.location || '-',
    '状态': item.statusText,
    '耗时(ms)': item.duration || '-',
    '操作时间': item.createTime
  }))

  const ws = XLSX.utils.json_to_sheet(exportData)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '操作日志')

  const fileName = `操作日志_${dayjs().format('YYYYMMDDHHmmss')}.xlsx`
  XLSX.writeFile(wb, fileName)
  ElMessage.success('导出成功')
}

// 清空日志
const handleClear = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有操作日志吗？此操作不可恢复！', '警告', { type: 'warning' })
    await request({ url: '/monitor/log/clear', method: 'delete' })
    ElMessage.success('清空成功')
    getList()
    loadStatistics()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => {
  loadStatistics()
  getList()
})
</script>

<style scoped>
.operation-log-page {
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

.search-card,
.list-card {
  margin-bottom: 20px;
  border-radius: 12px;
}
</style>
