<template>
  <div class="page-container">
    <el-card style="text-align: center; padding: 40px;">
      <el-icon size="60" color="#409eff"><Clock /></el-icon>
      <h2 style="margin: 20px 0;">考勤打卡</h2>
      <div style="font-size: 48px; margin: 20px 0;">{{ currentTime }}</div>
      <el-row :gutter="40" justify="center">
        <el-col :span="8">
          <el-card shadow="hover">
            <div>上班打卡</div>
            <div style="font-size: 24px; margin: 10px 0;">{{ todayStatus.clockInTime || '--:--' }}</div>
            <el-button type="primary" @click="handleClockIn" :disabled="todayStatus.hasClockIn" :loading="loading">
              打卡
            </el-button>
            <div v-if="todayStatus.clockInStatus" style="margin-top: 10px;">
              <el-tag :type="getStatusType(todayStatus.clockInStatus)" size="small">
                {{ todayStatus.clockInStatusText }}
              </el-tag>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
            <div>下班打卡</div>
            <div style="font-size: 24px; margin: 10px 0;">{{ todayStatus.clockOutTime || '--:--' }}</div>
            <el-button type="success" @click="handleClockOut" :disabled="!todayStatus.hasClockIn || todayStatus.hasClockOut" :loading="loading">
              打卡
            </el-button>
            <div v-if="todayStatus.clockOutStatus" style="margin-top: 10px;">
              <el-tag :type="getStatusType(todayStatus.clockOutStatus)" size="small">
                {{ todayStatus.clockOutStatusText }}
              </el-tag>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 考勤统计 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>本月考勤统计</span>
          <el-date-picker
            v-model="selectedMonth"
            type="month"
            placeholder="选择月份"
            format="YYYY年MM月"
            value-format="YYYY-MM"
            @change="loadStatistics"
          />
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-statistic title="正常天数" :value="statistics.normalDays || 0">
            <template #suffix>天</template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="迟到天数" :value="statistics.lateDays || 0">
            <template #suffix>天</template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="早退天数" :value="statistics.earlyDays || 0">
            <template #suffix>天</template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="旷工天数" :value="statistics.absentDays || 0">
            <template #suffix>天</template>
          </el-statistic>
        </el-col>
      </el-row>
    </el-card>

    <!-- 考勤记录 -->
    <el-card style="margin-top: 20px;">
      <template #header><span>考勤记录</span></template>
      <el-table :data="attendanceList" v-loading="listLoading" border stripe>
        <el-table-column prop="attendanceDate" label="日期" width="120" />
        <el-table-column prop="clockIn" label="上班时间" width="100">
          <template #default="{ row }">
            {{ row.clockIn ? formatTime(row.clockIn) : '--:--' }}
          </template>
        </el-table-column>
        <el-table-column prop="clockInStatusText" label="上班状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.clockInStatus)" size="small">
              {{ row.clockInStatusText || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="clockOut" label="下班时间" width="100">
          <template #default="{ row }">
            {{ row.clockOut ? formatTime(row.clockOut) : '--:--' }}
          </template>
        </el-table-column>
        <el-table-column prop="clockOutStatusText" label="下班状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.clockOutStatus)" size="small">
              {{ row.clockOutStatusText || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="workHours" label="工作时长" width="100">
          <template #default="{ row }">
            {{ row.workHours ? row.workHours + 'h' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="overtimeHours" label="加班时长" width="100">
          <template #default="{ row }">
            {{ row.overtimeHours ? row.overtimeHours + 'h' : '-' }}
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
        @size-change="loadList"
        @current-change="loadList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { clockIn, clockOut, getTodayStatus, getAttendanceList, getAttendanceStatistics } from '@/api/attendance'
import dayjs from 'dayjs'

const currentTime = ref('')
const loading = ref(false)
const listLoading = ref(false)

const todayStatus = reactive({
  hasClockIn: false,
  hasClockOut: false,
  clockInTime: null,
  clockOutTime: null,
  clockInStatus: null,
  clockInStatusText: null,
  clockOutStatus: null,
  clockOutStatusText: null
})

const statistics = reactive({
  normalDays: 0,
  lateDays: 0,
  earlyDays: 0,
  absentDays: 0
})

const selectedMonth = ref(dayjs().format('YYYY-MM'))

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const attendanceList = ref([])
const total = ref(0)

let timer = null

const updateTime = () => {
  currentTime.value = new Date().toLocaleTimeString()
}

const formatTime = (datetime) => {
  if (!datetime) return '--:--'
  return dayjs(parseDateTime(datetime)).format('HH:mm')
}

const getStatusType = (status) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger' }
  return map[status] || 'info'
}

// 解析日期数据（后端返回数组格式如 [2026,4,1,2,36,31]）
const parseDateTime = (datetime) => {
  if (!datetime) return null
  if (Array.isArray(datetime)) {
    const [year, month, day, hour = 0, minute = 0, second = 0] = datetime
    return new Date(year, month - 1, day, hour, minute, second)
  }
  return new Date(datetime)
}

// 加载今日考勤状态
const loadTodayStatus = async () => {
  try {
    const res = await getTodayStatus()
    if (res.data) {
      todayStatus.hasClockIn = res.data.hasClockIn
      todayStatus.hasClockOut = res.data.hasClockOut
      todayStatus.clockInTime = res.data.clockIn ? dayjs(parseDateTime(res.data.clockIn)).format('HH:mm:ss') : null
      todayStatus.clockOutTime = res.data.clockOut ? dayjs(parseDateTime(res.data.clockOut)).format('HH:mm:ss') : null
      todayStatus.clockInStatus = res.data.clockInStatus
      todayStatus.clockInStatusText = res.data.clockInStatusText
      todayStatus.clockOutStatus = res.data.clockOutStatus
      todayStatus.clockOutStatusText = res.data.clockOutStatusText
    }
  } catch (error) {
    console.error(error)
  }
}

// 上班打卡
const handleClockIn = async () => {
  loading.value = true
  try {
    await clockIn()
    ElMessage.success('上班打卡成功')
    loadTodayStatus()
    loadList()
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 下班打卡
const handleClockOut = async () => {
  loading.value = true
  try {
    await clockOut()
    ElMessage.success('下班打卡成功')
    loadTodayStatus()
    loadList()
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 加载考勤统计
const loadStatistics = async () => {
  if (!selectedMonth.value) return
  const [year, month] = selectedMonth.value.split('-').map(Number)
  try {
    const res = await getAttendanceStatistics({ year, month })
    if (res.data) {
      statistics.normalDays = res.data.normalDays
      statistics.lateDays = res.data.lateDays
      statistics.earlyDays = res.data.earlyDays
      statistics.absentDays = res.data.absentDays
    }
  } catch (error) {
    console.error(error)
  }
}

// 加载考勤记录
const loadList = async () => {
  listLoading.value = true
  try {
    const res = await getAttendanceList(queryParams)
    attendanceList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    listLoading.value = false
  }
}

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  loadTodayStatus()
  loadStatistics()
  loadList()
})

onUnmounted(() => {
  clearInterval(timer)
})
</script>
