<template>
  <div class="page-container">
    <div class="page-header">
      <h3>表单统计</h3>
    </div>

    <!-- 概览卡片 -->
    <el-row :gutter="20" class="overview-cards">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value">{{ overview.totalCount || 0 }}</div>
            <div class="stat-label">总提交数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value text-success">{{ overview.passedCount || 0 }}</div>
            <div class="stat-label">已通过</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value text-danger">{{ overview.rejectedCount || 0 }}</div>
            <div class="stat-label">已拒绝</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value text-warning">{{ overview.pendingCount || 0 }}</div>
            <div class="stat-label">待审批</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>各表单提交统计</template>
          <div ref="chartBar" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>部门提交统计</template>
          <div ref="chartPie" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>表单统计数据</span>
          <el-select v-model="selectedTemplate" placeholder="选择表单" clearable @change="loadStatistics">
            <el-option v-for="t in templateList" :key="t.id" :label="t.formName" :value="t.id" />
          </el-select>
        </div>
      </template>
      <el-table :data="tableData" border>
        <el-table-column prop="templateName" label="表单名称" />
        <el-table-column prop="totalCount" label="总提交数" width="100" align="center" />
        <el-table-column prop="draftCount" label="草稿" width="80" align="center" />
        <el-table-column prop="pendingCount" label="待审批" width="80" align="center" />
        <el-table-column prop="approvingCount" label="审批中" width="80" align="center" />
        <el-table-column prop="passedCount" label="已通过" width="80" align="center" />
        <el-table-column prop="rejectedCount" label="已拒绝" width="80" align="center" />
        <el-table-column prop="withdrawnCount" label="已撤回" width="80" align="center" />
        <el-table-column prop="todayCount" label="今日新增" width="80" align="center" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getStatistics, getTemplateStatistics, getDeptStatistics } from '@/api/formStatistics'
import { getCanSubmitForms } from '@/api/formTemplate'

const chartBar = ref(null)
const chartPie = ref(null)
let barChart = null
let pieChart = null

const overview = ref({})
const tableData = ref([])
const templateList = ref([])
const selectedTemplate = ref(null)

const loadOverview = async () => {
  const { data } = await getStatistics(selectedTemplate.value)
  overview.value = data || {}
}

const loadTableData = async () => {
  const { data } = await getTemplateStatistics()
  tableData.value = data || []
}

const loadTemplates = async () => {
  const { data } = await getCanSubmitForms()
  templateList.value = data || []
}

const loadStatistics = () => {
  loadOverview()
}

const initCharts = () => {
  // 柱状图
  barChart = echarts.init(chartBar.value)
  barChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: [] },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: [] }]
  })

  // 饼图
  pieChart = echarts.init(chartPie.value)
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie',
      radius: '50%',
      data: []
    }]
  })
}

const resizeCharts = () => {
  barChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  loadOverview()
  loadTableData()
  loadTemplates()
  initCharts()
  window.addEventListener('resize', resizeCharts)
})

onUnmounted(() => {
  window.removeEventListener('resize', resizeCharts)
  barChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.overview-cards {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
  padding: 20px 0;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  margin-top: 10px;
  color: #909399;
}

.text-success { color: #67c23a; }
.text-danger { color: #f56c6c; }
.text-warning { color: #e6a23c; }

.table-card {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
