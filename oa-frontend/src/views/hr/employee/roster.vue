<template>
  <div class="employee-roster">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>员工花名册</h2>
        <p>查看和导出员工花名册报表</p>
      </div>
      <div class="header-actions">
        <el-button @click="handlePrint">
          <el-icon><Printer /></el-icon>打印
        </el-button>
        <el-button type="primary" @click="handleExport">
          <el-icon><Download /></el-icon>导出Excel
        </el-button>
      </div>
    </div>

    <!-- 查询条件 -->
    <el-card class="search-card">
      <el-form :inline="true">
        <el-form-item label="部门">
          <el-cascader
            v-model="queryParams.deptIds"
            :options="deptTree"
            :props="{ checkStrictly: true, value: 'id', label: 'deptName', children: 'children' }"
            placeholder="全部部门"
            clearable
            style="width: 200px"
            @change="handleDeptChange"
          />
        </el-form-item>
        <el-form-item label="员工状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 100px">
            <el-option label="在职" :value="1" />
            <el-option label="离职" :value="2" />
            <el-option label="休假" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="员工类型">
          <el-select v-model="queryParams.userType" placeholder="全部" clearable style="width: 120px">
            <el-option label="普通员工" :value="1" />
            <el-option label="部门经理" :value="2" />
            <el-option label="管理员" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="入职时间">
          <el-date-picker
            v-model="queryParams.entryDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 260px"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计概览 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-item">
          <div class="stat-label">总人数</div>
          <div class="stat-value">{{ statistics.total }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-item">
          <div class="stat-label">在职人数</div>
          <div class="stat-value success">{{ statistics.onJob }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-item">
          <div class="stat-label">本月新入职</div>
          <div class="stat-value primary">{{ statistics.newJoin }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-item">
          <div class="stat-label">本月离职</div>
          <div class="stat-value danger">{{ statistics.resigned }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- 部门统计图表 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>部门人数分布</span>
          </template>
          <div ref="deptChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>年龄分布</span>
          </template>
          <div ref="ageChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 花名册表格 -->
    <el-card class="roster-card">
      <el-table
        ref="tableRef"
        :data="tableData"
        v-loading="loading"
        border
        stripe
        show-summary
        :summary-method="getSummary"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="username" label="工号" width="100" />
        <el-table-column prop="realName" label="姓名" width="80" />
        <el-table-column prop="genderText" label="性别" width="60" align="center" />
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column prop="positionName" label="岗位" width="100" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="150" show-overflow-tooltip />
        <el-table-column prop="idCard" label="身份证号" width="150" />
        <el-table-column prop="birthDate" label="出生日期" width="100" />
        <el-table-column prop="age" label="年龄" width="60" align="center" />
        <el-table-column prop="education" label="学历" width="80" />
        <el-table-column prop="entryDate" label="入职日期" width="100" />
        <el-table-column prop="workYears" label="工龄" width="80">
          <template #default="{ row }">
            {{ row.workYears ? row.workYears + '年' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="userTypeText" label="员工类型" width="100" />
        <el-table-column prop="statusText" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ row.statusText }}</el-tag>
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
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Printer, Download } from '@element-plus/icons-vue'
import { getUserPage } from '@/api/user'
import { getDeptList } from '@/api/dept'
import { formatDate } from '@/utils/format'
import dayjs from 'dayjs'
import * as XLSX from 'xlsx'
import * as echarts from 'echarts'

const loading = ref(false)
const tableRef = ref(null)
const deptChartRef = ref(null)
const ageChartRef = ref(null)
let deptChart = null
let ageChart = null

const queryParams = reactive({
  pageNum: 1,
  pageSize: 20,
  deptId: null,
  deptIds: [],
  status: null,
  userType: null,
  entryDateRange: null
})

const tableData = ref([])
const total = ref(0)
const deptOptions = ref([])
const deptTree = computed(() => buildTree(deptOptions.value))

const statistics = reactive({
  total: 0,
  onJob: 0,
  newJoin: 0,
  resigned: 0
})

// 构建部门树
const buildTree = (list) => {
  if (!list || list.length === 0) return []
  const map = {}
  const roots = []

  list.forEach(item => {
    map[item.id] = { ...item, children: [] }
  })

  list.forEach(item => {
    const parent = map[item.parentId]
    if (parent && item.id !== item.parentId) {
      parent.children.push(map[item.id])
    } else {
      roots.push(map[item.id])
    }
  })

  return roots
}

const handleDeptChange = (val) => {
  queryParams.deptId = val && val.length > 0 ? val[val.length - 1] : null
}

const getStatusType = (status) => {
  const map = { 1: 'success', 2: 'danger', 3: 'warning' }
  return map[status] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.entryDateRange && params.entryDateRange.length === 2) {
      params.entryStartDate = params.entryDateRange[0]
      params.entryEndDate = params.entryDateRange[1]
      delete params.entryDateRange
    }
    delete params.deptIds

    const res = await getUserPage(params)
    const records = res.data || []

    // 处理数据
    const genderMap = { 1: '男', 2: '女' }
    const statusMap = { 1: '在职', 2: '离职', 3: '休假' }
    const userTypeMap = { 1: '普通员工', 2: '部门经理', 3: '管理员' }

    tableData.value = records.map(item => {
      const entryDate = item.entryDate ? dayjs(item.entryDate) : null
      const birthDate = item.birthDate ? dayjs(item.birthDate) : null
      const today = dayjs()

      return {
        ...item,
        genderText: genderMap[item.gender] || '未知',
        statusText: statusMap[item.status] || '未知',
        userTypeText: userTypeMap[item.userType] || '未知',
        age: birthDate ? today.diff(birthDate, 'year') : null,
        workYears: entryDate ? today.diff(entryDate, 'year') : null
      }
    })

    total.value = res.total || 0

    // 更新统计
    updateStatistics()
  } finally {
    loading.value = false
  }
}

const updateStatistics = () => {
  statistics.total = total.value
  statistics.onJob = tableData.value.filter(item => item.status === 1).length

  const currentMonth = dayjs().format('YYYY-MM')
  statistics.newJoin = tableData.value.filter(item =>
    item.entryDate && item.entryDate.startsWith(currentMonth)
  ).length
}

const loadDepts = async () => {
  try {
    const res = await getDeptList()
    deptOptions.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleReset = () => {
  queryParams.deptId = null
  queryParams.deptIds = []
  queryParams.status = null
  queryParams.userType = null
  queryParams.entryDateRange = null
  queryParams.pageNum = 1
  getList()
}

// 表格合计
const getSummary = ({ columns, data }) => {
  const sums = []
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计'
      return
    }
    if (column.property === 'realName') {
      sums[index] = `${data.length} 人`
      return
    }
    sums[index] = ''
  })
  return sums
}

// 初始化部门图表
const initDeptChart = () => {
  if (!deptChartRef.value) return

  deptChart = echarts.init(deptChartRef.value)

  // 统计部门人数
  const deptCount = {}
  tableData.value.forEach(item => {
    const dept = item.deptName || '未分配'
    deptCount[dept] = (deptCount[dept] || 0) + 1
  })

  const chartData = Object.entries(deptCount).map(([name, value]) => ({ name, value }))

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}人 ({d}%)'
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
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        data: chartData
      }
    ]
  }

  deptChart.setOption(option)
}

// 初始化年龄图表
const initAgeChart = () => {
  if (!ageChartRef.value) return

  ageChart = echarts.init(ageChartRef.value)

  // 统计年龄段
  const ageRanges = {
    '25岁以下': 0,
    '25-30岁': 0,
    '31-35岁': 0,
    '36-40岁': 0,
    '41-50岁': 0,
    '50岁以上': 0
  }

  tableData.value.forEach(item => {
    const age = item.age
    if (age === null) return
    if (age < 25) ageRanges['25岁以下']++
    else if (age <= 30) ageRanges['25-30岁']++
    else if (age <= 35) ageRanges['31-35岁']++
    else if (age <= 40) ageRanges['36-40岁']++
    else if (age <= 50) ageRanges['41-50岁']++
    else ageRanges['50岁以上']++
  })

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: Object.keys(ageRanges),
      axisLabel: {
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      name: '人数'
    },
    series: [
      {
        type: 'bar',
        data: Object.values(ageRanges),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      }
    ]
  }

  ageChart.setOption(option)
}

// 打印
const handlePrint = () => {
  window.print()
}

// 导出Excel
const handleExport = () => {
  const exportData = tableData.value.map(item => ({
    '工号': item.username,
    '姓名': item.realName,
    '性别': item.genderText,
    '部门': item.deptName,
    '岗位': item.positionName,
    '手机号': item.phone,
    '邮箱': item.email,
    '身份证号': item.idCard,
    '出生日期': item.birthDate,
    '年龄': item.age,
    '入职日期': item.entryDate,
    '工龄': item.workYears ? item.workYears + '年' : '-',
    '员工类型': item.userTypeText,
    '状态': item.statusText
  }))

  const ws = XLSX.utils.json_to_sheet(exportData)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '员工花名册')

  const fileName = `员工花名册_${dayjs().format('YYYYMMDDHHmmss')}.xlsx`
  XLSX.writeFile(wb, fileName)

  ElMessage.success('导出成功')
}

const handleResize = () => {
  deptChart?.resize()
  ageChart?.resize()
}

onMounted(async () => {
  await loadDepts()
  await getList()
  initDeptChart()
  initAgeChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  deptChart?.dispose()
  ageChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.employee-roster {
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

.search-card,
.roster-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-item {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}

.stat-value.success {
  color: #67c23a;
}

.stat-value.primary {
  color: #409eff;
}

.stat-value.danger {
  color: #f56c6c;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 12px;
}

.chart-container {
  height: 280px;
}

@media print {
  .page-header,
  .search-card,
  .el-pagination {
    display: none !important;
  }
}
</style>
