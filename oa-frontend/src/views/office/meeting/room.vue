<template>
  <div class="page-container">
    <!-- 操作栏 -->
    <div class="table-bar">
      <el-form :inline="true">
        <el-form-item label="会议室">
          <el-select v-model="queryParams.roomId" placeholder="全部" clearable style="width: 150px;">
            <el-option v-for="room in roomOptions" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="queryParams.date" type="date" placeholder="选择日期" style="width: 150px;" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
        </el-form-item>
      </el-form>
      <div>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>预约会议室
        </el-button>
      </div>
    </div>

    <!-- 日历视图 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <template #header>
            <span>会议室列表</span>
          </template>
          <div class="room-list">
            <div
              v-for="room in roomOptions"
              :key="room.id"
              class="room-item"
              :class="{ active: selectedRoomId === room.id }"
              @click="handleSelectRoom(room)"
            >
              <div class="room-name">{{ room.roomName }}</div>
              <div class="room-info">
                <el-icon><Location /></el-icon>
                {{ room.location }}
                <el-icon style="margin-left: 10px;"><User /></el-icon>
                {{ room.capacity }}人
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="18">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>{{ selectedRoomName || '会议室预约' }}</span>
              <span v-if="queryParams.date">{{ formatDate(queryParams.date) }}</span>
            </div>
          </template>
          <!-- 时间轴视图 -->
          <div class="time-slots">
            <div class="time-header">
              <div class="time-label"></div>
              <div class="time-columns">
                <div v-for="hour in 12" :key="hour" class="time-column">
                  {{ hour + 7 }}:00
                </div>
              </div>
            </div>
            <div class="time-body">
              <div v-for="booking in bookingList" :key="booking.id" class="booking-item" :style="getBookingStyle(booking)">
                <div class="booking-title">{{ booking.title }}</div>
                <div class="booking-time">{{ formatTime(booking.startTime) }} - {{ formatTime(booking.endTime) }}</div>
                <div class="booking-user">{{ booking.userName }}</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 预约对话框 -->
    <el-dialog v-model="dialogVisible" title="预约会议室" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="会议室" prop="roomId">
          <el-select v-model="form.roomId" placeholder="请选择会议室" style="width: 100%">
            <el-option v-for="room in roomOptions" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="会议主题" prop="title">
          <el-input v-model="form.title" placeholder="请输入会议主题" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="请选择开始时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="请选择结束时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="参会人数">
          <el-input-number v-model="form.attendeeCount" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">提交预约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Location, User } from '@element-plus/icons-vue'
import { getRoomList, getBookingList, createBooking } from '@/api/meetingRoom'
import dayjs from 'dayjs'

const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)

const queryParams = reactive({
  roomId: null,
  date: dayjs().format('YYYY-MM-DD')
})

const roomOptions = ref([])
const bookingList = ref([])
const selectedRoomId = ref(null)

const form = reactive({
  roomId: null,
  title: '',
  startTime: null,
  endTime: null,
  attendeeCount: 1,
  remark: ''
})

const rules = {
  roomId: [{ required: true, message: '请选择会议室', trigger: 'change' }],
  title: [{ required: true, message: '请输入会议主题', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const selectedRoomName = computed(() => {
  const room = roomOptions.value.find(r => r.id === selectedRoomId.value)
  return room ? room.roomName : ''
})

const formatDate = (date) => {
  if (!date) return ''
  // 处理数组格式
  if (Array.isArray(date)) {
    const [year, month = 1, day = 1] = date
    return `${year}年${month}月${day}日`
  }
  return dayjs(date).format('YYYY年MM月DD日')
}

const formatTime = (datetime) => {
  if (!datetime) return ''
  // 处理数组格式
  if (Array.isArray(datetime)) {
    const [year, month = 1, day = 1, hour = 0, minute = 0] = datetime
    const date = new Date(year, month - 1, day, hour, minute)
    return dayjs(date).format('HH:mm')
  }
  return dayjs(datetime).format('HH:mm')
}

const getBookingStyle = (booking) => {
  const start = dayjs(booking.startTime)
  const end = dayjs(booking.endTime)
  const startHour = start.hour() + start.minute() / 60
  const endHour = end.hour() + end.minute() / 60
  const left = (startHour - 8) / 12 * 100
  const width = (endHour - startHour) / 12 * 100
  return {
    left: `${Math.max(0, left)}%`,
    width: `${Math.min(100 - left, width)}%`
  }
}

const loadRooms = async () => {
  try {
    const res = await getRoomList()
    roomOptions.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const getList = async () => {
  loading.value = true
  try {
    const params = {}
    if (selectedRoomId.value) {
      params.roomId = selectedRoomId.value
    }
    if (queryParams.date) {
      params.date = dayjs(queryParams.date).format('YYYY-MM-DD')
    }
    const res = await getBookingList(params)
    bookingList.value = res.data || []
  } finally {
    loading.value = false
  }
}

const handleSelectRoom = (room) => {
  selectedRoomId.value = room.id
  queryParams.roomId = room.id
  getList()
}

const handleAdd = () => {
  Object.assign(form, {
    roomId: selectedRoomId.value || null,
    title: '',
    startTime: queryParams.date ? dayjs(queryParams.date).hour(9).minute(0).toDate() : null,
    endTime: queryParams.date ? dayjs(queryParams.date).hour(10).minute(0).toDate() : null,
    attendeeCount: 1,
    remark: ''
  })
  dialogVisible.value = true
}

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
    const res = await createBooking(data)
    if (res.code === 200) {
      ElMessage.success('预约成功')
      dialogVisible.value = false
      getList()
    } else {
      ElMessage.error(res.message || '预约失败')
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadRooms()
  getList()
})
</script>

<style scoped>
.room-list {
  max-height: calc(100vh - 250px);
  overflow-y: auto;
}

.room-item {
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.room-item:hover {
  border-color: #409eff;
}

.room-item.active {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.room-name {
  font-weight: bold;
  margin-bottom: 5px;
}

.room-info {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.time-slots {
  position: relative;
  min-height: 200px;
}

.time-header {
  display: flex;
  margin-bottom: 10px;
}

.time-label {
  width: 60px;
}

.time-columns {
  flex: 1;
  display: flex;
  border-bottom: 1px solid #e4e7ed;
}

.time-column {
  flex: 1;
  text-align: center;
  font-size: 12px;
  color: #909399;
}

.time-body {
  position: relative;
  height: 100px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background: #f5f7fa;
}

.booking-item {
  position: absolute;
  top: 10px;
  height: 80px;
  background: #409eff;
  color: white;
  padding: 5px 10px;
  border-radius: 4px;
  overflow: hidden;
}

.booking-title {
  font-weight: bold;
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.booking-time {
  font-size: 11px;
  margin-top: 3px;
}

.booking-user {
  font-size: 11px;
  margin-top: 3px;
}
</style>
