<template>
  <div class="page-container">
    <el-row :gutter="20">
      <!-- 日历区域 -->
      <el-col :span="18">
        <el-card>
          <div class="calendar-toolbar">
            <el-button-group>
              <el-button @click="handlePrevMonth"><el-icon><ArrowLeft /></el-icon></el-button>
              <el-button @click="handleToday">今天</el-button>
              <el-button @click="handleNextMonth"><el-icon><ArrowRight /></el-icon></el-button>
            </el-button-group>
            <span class="current-month">{{ currentMonthText }}</span>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>新增日程
            </el-button>
          </div>
          <el-calendar v-model="currentDate">
            <template #date-cell="{ data }">
              <div class="calendar-cell" @click="handleDateClick(data)">
                <div class="date-number">{{ data.day.split('-')[2] }}</div>
                <div class="schedule-dots">
                  <div
                    v-for="(schedule, index) in getSchedulesByDate(data.day)"
                    :key="index"
                    class="schedule-dot"
                    :style="{ background: schedule.color || '#409eff' }"
                    :title="schedule.title"
                  ></div>
                </div>
              </div>
            </template>
          </el-calendar>
        </el-card>
      </el-col>

      <!-- 日程列表 -->
      <el-col :span="6">
        <el-card>
          <template #header>
            <span>{{ selectedDateText }} 日程</span>
          </template>
          <div v-if="daySchedules.length === 0" class="empty-tip">
            暂无日程安排
          </div>
          <div v-else class="schedule-list">
            <div
              v-for="item in daySchedules"
              :key="item.id"
              class="schedule-item"
              :style="{ borderLeftColor: item.color || '#409eff' }"
            >
              <div class="schedule-title">{{ item.title }}</div>
              <div class="schedule-time">
                {{ formatTime(item.startTime) }}
                <span v-if="item.endTime"> - {{ formatTime(item.endTime) }}</span>
              </div>
              <div v-if="item.location" class="schedule-location">
                <el-icon><Location /></el-icon> {{ item.location }}
              </div>
              <div class="schedule-actions">
                <el-button type="primary" link size="small" @click="handleEdit(item)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDelete(item)">删除</el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑日程' : '新增日程'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="日程标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入日程标题" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="请选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="请选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="全天">
          <el-switch v-model="form.allDay" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="form.location" placeholder="请输入地点" />
        </el-form-item>
        <el-form-item label="颜色标记">
          <el-color-picker v-model="form.color" :predefine="predefineColors" />
        </el-form-item>
        <el-form-item label="重复">
          <el-select v-model="form.repeatType" style="width: 100%">
            <el-option label="不重复" :value="0" />
            <el-option label="每天" :value="1" />
            <el-option label="每周" :value="2" />
            <el-option label="每月" :value="3" />
            <el-option label="每年" :value="4" />
            <el-option label="自定义" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.repeatType > 0" label="重复结束">
          <el-date-picker
            v-model="form.repeatEnd"
            type="date"
            placeholder="不设置结束日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="提醒">
          <el-select v-model="form.reminder" style="width: 100%">
            <el-option label="不提醒" :value="0" />
            <el-option label="提前5分钟" :value="1" />
            <el-option label="提前15分钟" :value="2" />
            <el-option label="提前30分钟" :value="3" />
            <el-option label="提前1小时" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" rows="3" placeholder="请输入日程内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, ArrowRight, Plus, Location } from '@element-plus/icons-vue'
import { createSchedule, updateSchedule, deleteSchedule, getScheduleByRange } from '@/api/schedule'
import dayjs from 'dayjs'

const currentDate = ref(new Date())
const selectedDate = ref(dayjs().format('YYYY-MM-DD'))
const scheduleMap = ref({})
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  title: '',
  content: '',
  startTime: null,
  endTime: null,
  allDay: 0,
  reminder: 0,
  location: '',
  color: '#409eff',
  isPublic: 0,
  repeatType: 0,
  repeatEnd: null
})

const rules = {
  title: [{ required: true, message: '请输入日程标题', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }]
}

const predefineColors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']

// 当前月份文本
const currentMonthText = computed(() => {
  return dayjs(currentDate.value).format('YYYY年MM月')
})

// 选中日期文本
const selectedDateText = computed(() => {
  return dayjs(selectedDate.value).format('MM月DD日')
})

// 当天的日程
const daySchedules = computed(() => {
  return scheduleMap.value[selectedDate.value] || []
})

// 获取指定日期的日程
const getSchedulesByDate = (dateStr) => {
  return scheduleMap.value[dateStr] || []
}

// 格式化时间
const formatTime = (datetime) => {
  if (!datetime) return ''
  // 处理数组格式 [year, month, day, hour, minute, second]
  if (Array.isArray(datetime)) {
    const [year, month = 1, day = 1, hour = 0, minute = 0, second = 0] = datetime
    const date = new Date(year, month - 1, day, hour, minute, second)
    return dayjs(date).format('HH:mm')
  }
  return dayjs(datetime).format('HH:mm')
}

// 加载日程数据
const loadSchedules = async () => {
  const start = dayjs(currentDate.value).startOf('month').startOf('week')
  const end = dayjs(currentDate.value).endOf('month').endOf('week')

  try {
    const res = await getScheduleByRange(
      start.format('YYYY-MM-DDTHH:mm:ss'),
      end.format('YYYY-MM-DDTHH:mm:ss')
    )

    // 按日期分组
    const map = {}
    ;(res.data || []).forEach(schedule => {
      const date = dayjs(schedule.startTime).format('YYYY-MM-DD')
      if (!map[date]) map[date] = []
      map[date].push(schedule)

      // 如果跨天，也添加到结束日期
      if (schedule.endTime) {
        const endDate = dayjs(schedule.endTime).format('YYYY-MM-DD')
        if (endDate !== date) {
          if (!map[endDate]) map[endDate] = []
          map[endDate].push(schedule)
        }
      }
    })
    scheduleMap.value = map
  } catch (error) {
    console.error(error)
  }
}

// 上一月
const handlePrevMonth = () => {
  currentDate.value = dayjs(currentDate.value).subtract(1, 'month').toDate()
}

// 下一月
const handleNextMonth = () => {
  currentDate.value = dayjs(currentDate.value).add(1, 'month').toDate()
}

// 今天
const handleToday = () => {
  currentDate.value = new Date()
  selectedDate.value = dayjs().format('YYYY-MM-DD')
}

// 点击日期
const handleDateClick = (data) => {
  selectedDate.value = data.day
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    title: '',
    content: '',
    startTime: dayjs(selectedDate.value + ' 09:00').toDate(),
    endTime: dayjs(selectedDate.value + ' 10:00').toDate(),
    allDay: 0,
    reminder: 0,
    location: '',
    color: '#409eff',
    isPublic: 0,
    repeatType: 0,
    repeatEnd: null
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    title: row.title,
    content: row.content,
    startTime: row.startTime,
    endTime: row.endTime,
    allDay: row.allDay,
    reminder: row.reminder,
    location: row.location,
    color: row.color || '#409eff',
    isPublic: row.isPublic,
    repeatType: row.repeatType || 0,
    repeatEnd: row.repeatEnd
  })
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此日程吗？', '提示', { type: 'warning' })
    await deleteSchedule(row.id)
    ElMessage.success('删除成功')
    loadSchedules()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = {
      ...form,
      startTime: form.startTime ? dayjs(form.startTime).format('YYYY-MM-DDTHH:mm:ss') : null,
      endTime: form.endTime ? dayjs(form.endTime).format('YYYY-MM-DDTHH:mm:ss') : null
    }

    if (isEdit.value) {
      await updateSchedule(data)
    } else {
      await createSchedule(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadSchedules()
  } finally {
    loading.value = false
  }
}

// 监听月份变化重新加载数据
watch(currentDate, () => {
  loadSchedules()
})

onMounted(() => {
  loadSchedules()
})
</script>

<style scoped>
.calendar-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.current-month {
  font-size: 18px;
  font-weight: bold;
}

.calendar-cell {
  min-height: 60px;
  padding: 5px;
  cursor: pointer;
}

.date-number {
  font-size: 14px;
  margin-bottom: 5px;
}

.schedule-dots {
  display: flex;
  flex-wrap: wrap;
  gap: 2px;
}

.schedule-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.empty-tip {
  text-align: center;
  color: #909399;
  padding: 20px 0;
}

.schedule-list {
  max-height: calc(100vh - 300px);
  overflow-y: auto;
}

.schedule-item {
  padding: 10px 15px;
  border-left: 3px solid #409eff;
  background: #f5f7fa;
  margin-bottom: 10px;
  border-radius: 0 4px 4px 0;
}

.schedule-title {
  font-weight: 500;
  margin-bottom: 5px;
}

.schedule-time {
  font-size: 12px;
  color: #909399;
}

.schedule-location {
  font-size: 12px;
  color: #909399;
  margin-top: 3px;
  display: flex;
  align-items: center;
  gap: 3px;
}

.schedule-actions {
  margin-top: 8px;
  text-align: right;
}
</style>
