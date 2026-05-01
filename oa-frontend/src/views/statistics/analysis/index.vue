<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header><span>审批趋势</span></template>
          <div ref="chartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header><span>审批状态分布</span></template>
          <div ref="pieChartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header><span>考勤统计</span></template>
          <el-table :data="attendanceStats" border size="small" v-loading="loading">
            <el-table-column prop="deptName" label="部门" />
            <el-table-column prop="total" label="应到" width="80" />
            <el-table-column prop="actual" label="实到" width="80" />
            <el-table-column prop="late" label="迟到" width="80" />
            <el-table-column prop="absent" label="旷工" width="80" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span>任务统计</span></template>
          <el-table :data="taskStats" border size="small" v-loading="loading">
            <el-table-column prop="deptName" label="部门" />
            <el-table-column prop="total" label="任务总数" width="80" />
            <el-table-column prop="completed" label="已完成" width="80" />
            <el-table-column prop="ongoing" label="进行中" width="80" />
            <el-table-column prop="overdue" label="已逾期" width="80" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import { getApprovalStats, getApprovalTrend, getAttendanceStats, getTaskStats } from '@/api/statistics'

const chartRef = ref(null)
const pieChartRef = ref(null)
const loading = ref(false)

const attendanceStats = ref([])
const taskStats = ref([])

let chart = null
let pieChart = null

const loadData = async () => {
  loading.value = true
  try {
    // 加载审批统计
    const approvalRes = await getApprovalStats()
    const approvalData = approvalRes.data || {}

    // 更新饼图
    if (pieChart) {
      pieChart.setOption({
        series: [{
          data: [
            { value: approvalData.approved || 0, name: '已通过' },
            { value: approvalData.rejected || 0, name: '已拒绝' },
            { value: approvalData.pending || 0, name: '审批中' }
          ]
        }]
      })
    }

    // 加载审批趋势
    const trendRes = await getApprovalTrend()
    const trendData = trendRes.data || []

    if (chart) {
      const weeks = trendData.map(item => item.week)
      chart.setOption({
        xAxis: { data: weeks },
        series: [
          { name: '请假', data: trendData.map(item => item.leave || 0) },
          { name: '加班', data: trendData.map(item => item.overtime || 0) },
          { name: '出差', data: trendData.map(item => item.travel || 0) },
          { name: '报销', data: trendData.map(item => item.expense || 0) }
        ]
      })
    }

    // 加载考勤统计
    const attendanceRes = await getAttendanceStats()
    attendanceStats.value = attendanceRes.data || []

    // 加载任务统计
    const taskRes = await getTaskStats()
    taskStats.value = taskRes.data || []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  // 初始化柱状图
  chart = echarts.init(chartRef.value)
  chart.setOption({
    title: { text: '本月审批趋势' },
    tooltip: { trigger: 'axis' },
    legend: { data: ['请假', '加班', '出差', '报销'] },
    xAxis: { type: 'category', data: [] },
    yAxis: { type: 'value' },
    series: [
      { name: '请假', type: 'bar', data: [] },
      { name: '加班', type: 'bar', data: [] },
      { name: '出差', type: 'bar', data: [] },
      { name: '报销', type: 'bar', data: [] }
    ]
  })

  // 初始化饼图
  pieChart = echarts.init(pieChartRef.value)
  pieChart.setOption({
    title: { text: '审批状态分布', left: 'center' },
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: '60%',
      data: []
    }]
  })

  // 加载数据
  loadData()
})
</script>
