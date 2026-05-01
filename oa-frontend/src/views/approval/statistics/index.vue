<template>
  <div class="approval-statistics-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>审批统计</h2>
        <p>审批效率、超时情况、部门统计等数据分析</p>
      </div>
      <div class="header-actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 260px"
          @change="loadAllData"
        />
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>导出报表
        </el-button>
      </div>
    </div>

    <!-- 概览统计卡片 -->
    <el-row :gutter="20" class="overview-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.totalCount }}</div>
              <div class="stat-label">总审批数</div>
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
              <div class="stat-value">{{ overview.passedCount }}</div>
              <div class="stat-label">已通过</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fc4a1a 0%, #f7b733 100%);">
              <el-icon :size="28"><CircleClose /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.rejectedCount }}</div>
              <div class="stat-label">已拒绝</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
              <el-icon :size="28"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.timeoutCount }}</div>
              <div class="stat-label">超时审批</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 效率指标 -->
    <el-row :gutter="20" class="efficiency-cards">
      <el-col :span="8">
        <el-card class="efficiency-card">
          <template #header>
            <div class="card-title">
              <el-icon><Timer /></el-icon>
              <span>平均审批时长</span>
            </div>
          </template>
          <div class="efficiency-value">
            <span class="value">{{ overview.avgProcessTime }}</span>
            <span class="unit">小时</span>
          </div>
          <div class="efficiency-trend">
            <span :class="overview.avgProcessTimeTrend > 0 ? 'up' : 'down'">
              <el-icon v-if="overview.avgProcessTimeTrend > 0"><Top /></el-icon>
              <el-icon v-else><Bottom /></el-icon>
              {{ Math.abs(overview.avgProcessTimeTrend) }}%
            </span>
            <span class="trend-label">较上月</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="efficiency-card">
          <template #header>
            <div class="card-title">
              <el-icon><Finished /></el-icon>
              <span>审批通过率</span>
            </div>
          </template>
          <div class="efficiency-value">
            <span class="value">{{ overview.passRate }}</span>
            <span class="unit">%</span>
          </div>
          <div class="progress-wrapper">
            <el-progress :percentage="overview.passRate" :stroke-width="8" :show-text="false" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="efficiency-card">
          <template #header>
            <div class="card-title">
              <el-icon><Clock /></el-icon>
              <span>按时完成率</span>
            </div>
          </template>
          <div class="efficiency-value">
            <span class="value">{{ overview.onTimeRate }}</span>
            <span class="unit">%</span>
          </div>
          <div class="progress-wrapper">
            <el-progress :percentage="overview.onTimeRate" :stroke-width="8" :show-text="false" status="success" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-title">
              <span>审批类型分布</span>
            </div>
          </template>
          <div ref="typeChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-title">
              <span>审批趋势</span>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 部门统计 -->
    <el-card class="dept-statistics">
      <template #header>
        <div class="card-header">
          <span>部门审批统计</span>
          <el-select v-model="selectedDept" clearable placeholder="选择部门" style="width: 200px" @change="loadDeptStatistics">
            <el-option v-for="dept in deptOptions" :key="dept.id" :label="dept.deptName" :value="dept.id" />
          </el-select>
        </div>
      </template>
      <el-table :data="deptStatistics" v-loading="deptLoading" border stripe>
        <el-table-column prop="deptName" label="部门" width="150" />
        <el-table-column prop="totalCount" label="审批总数" width="100" sortable />
        <el-table-column prop="passedCount" label="通过数" width="100" sortable />
        <el-table-column prop="rejectedCount" label="拒绝数" width="100" sortable />
        <el-table-column prop="pendingCount" label="待处理" width="100" sortable />
        <el-table-column label="通过率" width="150">
          <template #default="{ row }">
            <el-progress :percentage="row.passRate" :stroke-width="6" :show-text="true" />
          </template>
        </el-table-column>
        <el-table-column prop="avgProcessTime" label="平均时长(h)" width="120" sortable />
        <el-table-column prop="timeoutCount" label="超时数" width="100" sortable>
          <template #default="{ row }">
            <el-tag v-if="row.timeoutCount > 0" type="danger">{{ row.timeoutCount }}</el-tag>
            <span v-else>0</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 个人效率排名 -->
    <el-card class="rank-card">
      <template #header>
        <div class="card-header">
          <span>审批效率排名 (本月)</span>
          <el-radio-group v-model="rankType" @change="loadPersonalRank">
            <el-radio-button label="count">审批数量</el-radio-button>
            <el-radio-button label="speed">处理速度</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <div class="rank-list">
        <div v-for="(item, index) in personalRank" :key="item.userId" class="rank-item">
          <div class="rank-num" :class="getRankClass(index)">
            {{ index + 1 }}
          </div>
          <div class="rank-user">
            <el-avatar :size="36">{{ item.userName?.charAt(0) }}</el-avatar>
            <div class="user-info">
              <div class="user-name">{{ item.userName }}</div>
              <div class="user-dept">{{ item.deptName }}</div>
            </div>
          </div>
          <div class="rank-stat">
            <template v-if="rankType === 'count'">
              <div class="stat-value">{{ item.approvalCount }}</div>
              <div class="stat-label">审批次数</div>
            </template>
            <template v-else>
              <div class="stat-value">{{ item.avgTime }}</div>
              <div class="stat-label">平均时长(h)</div>
            </template>
          </div>
          <div class="rank-badge" v-if="index < 3">
            <el-icon v-if="index === 0" style="color: #FFD700;"><Trophy /></el-icon>
            <el-icon v-else-if="index === 1" style="color: #C0C0C0;"><Trophy /></el-icon>
            <el-icon v-else style="color: #CD7F32;"><Trophy /></el-icon>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Document, CircleCheck, CircleClose, Warning, Timer, Finished, Clock, Top, Bottom, Trophy } from '@element-plus/icons-vue'
import { getApprovalStatistics, getDeptApprovalStatistics, getPersonalApprovalStatistics } from '@/api/approval'
import { getDeptList } from '@/api/dept'
import * as echarts from 'echarts'

const dateRange = ref(null)
const selectedDept = ref(null)
const rankType = ref('count')
const deptLoading = ref(false)

const overview = reactive({
  totalCount: 0,
  passedCount: 0,
  rejectedCount: 0,
  timeoutCount: 0,
  avgProcessTime: 0,
  avgProcessTimeTrend: 0,
  passRate: 0,
  onTimeRate: 0
})

const deptOptions = ref([])
const deptStatistics = ref([])
const personalRank = ref([])

const typeChartRef = ref(null)
const trendChartRef = ref(null)
let typeChart = null
let trendChart = null

const loadOverview = async () => {
  try {
    const params = {}
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getApprovalStatistics(params)
    if (res.data) {
      Object.assign(overview, res.data)
    }
  } catch (e) {
    console.error(e)
  }
}

const loadDeptStatistics = async () => {
  deptLoading.value = true
  try {
    const params = {}
    if (selectedDept.value) {
      params.deptId = selectedDept.value
    }
    const res = await getDeptApprovalStatistics(params)
    deptStatistics.value = res.data || []
  } finally {
    deptLoading.value = false
  }
}

const loadPersonalRank = async () => {
  try {
    const res = await getPersonalApprovalStatistics({ type: rankType.value })
    personalRank.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadDepts = async () => {
  try {
    const res = await getDeptList()
    deptOptions.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const initTypeChart = () => {
  if (!typeChartRef.value) return

  typeChart = echarts.init(typeChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 20,
      top: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        data: [
          { value: 320, name: '请假审批', itemStyle: { color: '#667eea' } },
          { value: 180, name: '加班审批', itemStyle: { color: '#11998e' } },
          { value: 120, name: '出差审批', itemStyle: { color: '#fc4a1a' } },
          { value: 80, name: '报销审批', itemStyle: { color: '#4facfe' } },
          { value: 50, name: '其他审批', itemStyle: { color: '#f093fb' } }
        ]
      }
    ]
  }
  typeChart.setOption(option)
}

const initTrendChart = () => {
  if (!trendChartRef.value) return

  trendChart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['审批总数', '通过数', '拒绝数'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '12%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '审批总数',
        type: 'line',
        smooth: true,
        data: [120, 132, 101, 134, 90, 230, 210, 182, 191, 234, 290, 330],
        lineStyle: { color: '#667eea' },
        itemStyle: { color: '#667eea' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
            { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
          ])
        }
      },
      {
        name: '通过数',
        type: 'line',
        smooth: true,
        data: [100, 112, 81, 114, 70, 190, 170, 142, 151, 194, 240, 280],
        lineStyle: { color: '#11998e' },
        itemStyle: { color: '#11998e' }
      },
      {
        name: '拒绝数',
        type: 'line',
        smooth: true,
        data: [20, 20, 20, 20, 20, 40, 40, 40, 40, 40, 50, 50],
        lineStyle: { color: '#fc4a1a' },
        itemStyle: { color: '#fc4a1a' }
      }
    ]
  }
  trendChart.setOption(option)
}

const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

const loadAllData = () => {
  loadOverview()
  loadDeptStatistics()
  loadPersonalRank()
}

const getRankClass = (index) => {
  if (index === 0) return 'gold'
  if (index === 1) return 'silver'
  if (index === 2) return 'bronze'
  return ''
}

const handleResize = () => {
  typeChart?.resize()
  trendChart?.resize()
}

onMounted(() => {
  loadDepts()
  loadAllData()
  initTypeChart()
  initTrendChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  typeChart?.dispose()
  trendChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.approval-statistics-page {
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

.overview-cards,
.efficiency-cards,
.chart-row {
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

.efficiency-card {
  border-radius: 12px;
  text-align: center;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.efficiency-value {
  padding: 20px 0;
}

.efficiency-value .value {
  font-size: 36px;
  font-weight: bold;
  color: #303133;
}

.efficiency-value .unit {
  font-size: 16px;
  color: #909399;
  margin-left: 4px;
}

.efficiency-trend {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.efficiency-trend .up {
  color: #f56c6c;
}

.efficiency-trend .down {
  color: #67c23a;
}

.trend-label {
  font-size: 12px;
  color: #909399;
}

.progress-wrapper {
  padding: 0 20px;
}

.chart-card {
  border-radius: 12px;
}

.chart-container {
  height: 300px;
}

.dept-statistics,
.rank-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.rank-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.rank-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  transition: all 0.3s;
}

.rank-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.rank-num {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 14px;
  background: #f5f7fa;
  color: #909399;
}

.rank-num.gold {
  background: linear-gradient(135deg, #FFD700, #FFA500);
  color: #fff;
}

.rank-num.silver {
  background: linear-gradient(135deg, #C0C0C0, #A9A9A9);
  color: #fff;
}

.rank-num.bronze {
  background: linear-gradient(135deg, #CD7F32, #8B4513);
  color: #fff;
}

.rank-user {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
}

.user-info .user-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.user-info .user-dept {
  font-size: 12px;
  color: #909399;
}

.rank-stat {
  text-align: right;
}

.rank-stat .stat-value {
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
}

.rank-stat .stat-label {
  font-size: 12px;
  color: #909399;
}

.rank-badge {
  font-size: 24px;
}

@media (max-width: 1200px) {
  .rank-list {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
