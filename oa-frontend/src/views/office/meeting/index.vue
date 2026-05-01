<template>
  <div class="meeting-page">
    <!-- 标签页 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane name="attending">
        <template #label>
          <span><el-icon><User /></el-icon> 我参与的</span>
        </template>
      </el-tab-pane>
      <el-tab-pane name="organized">
        <template #label>
          <span><el-icon><UserFilled /></el-icon> 我组织的</span>
        </template>
      </el-tab-pane>
      <el-tab-pane name="external">
        <template #label>
          <span><el-icon><Link /></el-icon> 外部会议</span>
        </template>
      </el-tab-pane>
    </el-tabs>

    <!-- 操作栏 -->
    <div class="action-bar">
      <div class="action-left">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>发起会议
        </el-button>
        <el-button @click="handleCreateExternal" v-if="activeTab === 'external'">
          <el-icon><Link /></el-icon>创建外部会议链接
        </el-button>
      </div>
      <div class="action-right">
        <el-select v-model="queryParams.status" placeholder="状态筛选" clearable style="width: 120px;" @change="getList">
          <el-option label="待开始" :value="0" />
          <el-option label="进行中" :value="1" />
          <el-option label="已结束" :value="2" />
          <el-option label="已取消" :value="3" />
        </el-select>
        <el-date-picker
          v-model="queryParams.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 260px; margin-left: 10px;"
          @change="getList"
        />
      </div>
    </div>

    <!-- 会议卡片列表 -->
    <div class="meeting-list" v-loading="loading">
      <el-row :gutter="20">
        <el-col :span="8" v-for="meeting in tableData" :key="meeting.id">
          <el-card class="meeting-card" shadow="hover" @click="handleView(meeting)">
            <div class="meeting-header">
              <div class="meeting-status" :class="getStatusClass(meeting.status)">
                {{ meeting.statusText }}
              </div>
              <div class="meeting-type">
                <el-tag v-if="meeting.isOnline" type="success" size="small">线上会议</el-tag>
                <el-tag v-else type="info" size="small">线下会议</el-tag>
              </div>
            </div>
            <div class="meeting-title">{{ meeting.title }}</div>
            <div class="meeting-info">
              <div class="info-item">
                <el-icon><Location /></el-icon>
                <span>{{ meeting.location || (meeting.isOnline ? '线上会议' : '待定') }}</span>
              </div>
              <div class="info-item">
                <el-icon><Clock /></el-icon>
                <span>{{ formatDateTime(meeting.startTime) }}</span>
              </div>
              <div class="info-item">
                <el-icon><Timer /></el-icon>
                <span>{{ formatDuration(meeting.startTime, meeting.endTime) }}</span>
              </div>
            </div>
            <div class="meeting-attendees">
              <el-avatar
                v-for="(a, index) in (meeting.attendees || []).slice(0, 5)"
                :key="a.id"
                :size="28"
                :style="{ marginLeft: index > 0 ? '-8px' : '0' }"
              >
                {{ a.userName?.charAt(0) }}
              </el-avatar>
              <el-avatar v-if="meeting.attendees?.length > 5" :size="28" style="margin-left: -8px;">
                +{{ meeting.attendees.length - 5 }}
              </el-avatar>
              <span class="attendee-count">{{ meeting.attendees?.length || 0 }}人参会</span>
            </div>
            <div class="meeting-actions" @click.stop>
              <el-button v-if="meeting.status === 1 && meeting.isOnline" type="primary" size="small" @click="handleJoinOnline(meeting)">
                <el-icon><VideoCamera /></el-icon>加入会议
              </el-button>
              <el-button v-if="activeTab === 'attending' && meeting.status === 0" type="success" size="small" @click="handleConfirm(meeting, 1)">
                确认参加
              </el-button>
              <el-button v-if="activeTab === 'attending' && meeting.status === 0" type="danger" size="small" @click="handleConfirm(meeting, 2)">
                拒绝
              </el-button>
              <el-button v-if="activeTab === 'organized'" type="warning" size="small" @click="handleEdit(meeting)">
                编辑
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无会议数据" />
    </div>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :total="total"
      :page-sizes="[9, 18, 27]"
      layout="total, sizes, prev, pager, next"
      @size-change="getList"
      @current-change="getList"
      style="margin-top: 20px; justify-content: flex-end;"
    />

    <!-- 创建/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑会议' : '发起会议'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="会议主题" prop="title">
          <el-input v-model="form.title" placeholder="请输入会议主题" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="请选择开始时间" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="请选择结束时间" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="会议形式">
          <el-radio-group v-model="form.isOnline">
            <el-radio :label="0">线下会议</el-radio>
            <el-radio :label="1">线上会议</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="会议地点" prop="location" v-if="form.isOnline === 0">
          <el-input v-model="form.location" placeholder="请输入会议地点">
            <template #append>
              <el-button @click="handleSelectRoom">选择会议室</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="会议平台" v-if="form.isOnline === 1">
          <el-select v-model="form.platform" placeholder="请选择会议平台" style="width: 100%">
            <el-option label="腾讯会议" value="tencent" />
            <el-option label="钉钉会议" value="dingtalk" />
            <el-option label="Zoom" value="zoom" />
            <el-option label="飞书会议" value="feishu" />
          </el-select>
        </el-form-item>
        <el-form-item label="参会人员" prop="attendeeIds">
          <el-select v-model="form.attendeeIds" multiple filterable placeholder="请选择参会人员" style="width: 100%">
            <el-option v-for="user in userOptions" :key="user.id" :label="user.realName" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="外部参会人">
          <el-input v-model="form.externalAttendees" placeholder="输入外部参会人邮箱，多个用逗号分隔" />
        </el-form-item>
        <el-form-item label="是否必须">
          <el-switch v-model="form.isRequired" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="会议议程">
          <el-input v-model="form.content" type="textarea" rows="4" placeholder="请输入会议议程" />
        </el-form-item>
        <el-form-item label="提醒设置">
          <el-checkbox-group v-model="form.reminders">
            <el-checkbox label="15">提前15分钟</el-checkbox>
            <el-checkbox label="30">提前30分钟</el-checkbox>
            <el-checkbox label="60">提前1小时</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="会议详情" width="800px">
      <div class="meeting-detail">
        <div class="detail-header">
          <h3>{{ currentMeeting.title }}</h3>
          <div class="detail-tags">
            <el-tag :type="getStatusType(currentMeeting.status)">{{ currentMeeting.statusText }}</el-tag>
            <el-tag v-if="currentMeeting.isOnline" type="success">线上会议</el-tag>
          </div>
        </div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="会议地点">{{ currentMeeting.location || '线上会议' }}</el-descriptions-item>
          <el-descriptions-item label="组织者">{{ currentMeeting.organizerName }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatDateTime(currentMeeting.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatDateTime(currentMeeting.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="会议议程" :span="2">{{ currentMeeting.content || '无' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 线上会议信息 -->
        <div v-if="currentMeeting.isOnline && currentMeeting.meetingLink" class="online-meeting-info">
          <h4>线上会议信息</h4>
          <div class="meeting-link">
            <span>会议链接：</span>
            <el-link type="primary" :href="currentMeeting.meetingLink" target="_blank">
              {{ currentMeeting.meetingLink }}
            </el-link>
            <el-button size="small" @click="copyMeetingLink(currentMeeting.meetingLink)">复制</el-button>
          </div>
          <div v-if="currentMeeting.meetingCode" class="meeting-code">
            <span>会议号：</span>
            <span>{{ currentMeeting.meetingCode }}</span>
          </div>
        </div>

        <!-- 参会人员列表 -->
        <div class="attendees-section">
          <h4>参会人员 ({{ currentMeeting.attendees?.length || 0 }}人)</h4>
          <el-table :data="currentMeeting.attendees || []" size="small">
            <el-table-column prop="userName" label="姓名" width="120" />
            <el-table-column prop="deptName" label="部门" />
            <el-table-column prop="statusText" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : (row.status === 2 ? 'danger' : 'info')" size="small">
                  {{ row.statusText }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="isRequired" label="必须参加" width="100">
              <template #default="{ row }">
                {{ row.isRequired === 1 ? '是' : '否' }}
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 会议纪要 -->
        <div v-if="currentMeeting.minutes" class="minutes-section">
          <h4>会议纪要</h4>
          <div class="minutes-content">{{ currentMeeting.minutes }}</div>
        </div>
      </div>
      <template #footer>
        <el-button v-if="currentMeeting.status === 1 && currentMeeting.isOnline" type="primary" @click="handleJoinOnline(currentMeeting)">
          <el-icon><VideoCamera /></el-icon>加入会议
        </el-button>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 创建外部会议链接对话框 -->
    <el-dialog v-model="externalDialogVisible" title="创建外部会议链接" width="500px">
      <el-form :model="externalForm" label-width="100px">
        <el-form-item label="会议平台">
          <el-select v-model="externalForm.platform" style="width: 100%">
            <el-option label="腾讯会议" value="tencent" />
            <el-option label="钉钉会议" value="dingtalk" />
            <el-option label="Zoom" value="zoom" />
          </el-select>
        </el-form-item>
        <el-form-item label="会议主题">
          <el-input v-model="externalForm.title" placeholder="请输入会议主题" />
        </el-form-item>
        <el-form-item label="会议时间">
          <el-date-picker v-model="externalForm.startTime" type="datetime" placeholder="请选择会议时间" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="externalDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleGenerateExternalLink">生成会议链接</el-button>
      </template>
    </el-dialog>

    <!-- 选择会议室对话框 -->
    <el-dialog v-model="roomSelectVisible" title="选择会议室" width="600px">
      <div class="room-select-list">
        <div
          v-for="room in roomOptions"
          :key="room.id"
          class="room-select-item"
          :class="{ selected: form.roomId === room.id }"
          @click="handleRoomSelect(room)"
        >
          <div class="room-name">{{ room.roomName }}</div>
          <div class="room-info">
            <span><el-icon><Location /></el-icon> {{ room.location }}</span>
            <span style="margin-left: 15px;"><el-icon><User /></el-icon> 容纳{{ room.capacity }}人</span>
          </div>
          <div class="room-facilities" v-if="room.facilities">
            <el-tag v-for="f in room.facilities.split(',')" :key="f" size="small" style="margin-right: 5px;">{{ f }}</el-tag>
          </div>
        </div>
      </div>
      <el-empty v-if="roomOptions.length === 0" description="暂无可用会议室" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, User, UserFilled, Link, Location, Clock, Timer, VideoCamera } from '@element-plus/icons-vue'
import {
  createMeeting, updateMeeting, getMyOrganizedMeetings, getMyAttendingMeetings,
  confirmAttendance
} from '@/api/meeting'
import { getUserPage } from '@/api/user'
import { getRoomList } from '@/api/meetingRoom'
import dayjs from 'dayjs'

const activeTab = ref('attending')
const loading = ref(false)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const externalDialogVisible = ref(false)
const roomSelectVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 9,
  status: null,
  dateRange: null
})

const tableData = ref([])
const total = ref(0)
const userOptions = ref([])
const roomOptions = ref([])
const currentMeeting = ref({})

const form = reactive({
  id: null,
  title: '',
  location: '',
  roomId: null,
  startTime: null,
  endTime: null,
  attendeeIds: [],
  isRequired: 1,
  isOnline: 0,
  platform: 'tencent',
  externalAttendees: '',
  content: '',
  reminders: ['15']
})

const externalForm = reactive({
  platform: 'tencent',
  title: '',
  startTime: null
})

const rules = {
  title: [{ required: true, message: '请输入会议主题', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const formatDateTime = (datetime) => {
  if (!datetime) return ''
  // 处理数组格式 [year, month, day, hour, minute]
  if (Array.isArray(datetime)) {
    const [year, month = 1, day = 1, hour = 0, minute = 0] = datetime
    const date = new Date(year, month - 1, day, hour, minute)
    return dayjs(date).format('MM-DD HH:mm')
  }
  return dayjs(datetime).format('MM-DD HH:mm')
}

const formatDuration = (start, end) => {
  if (!start || !end) return ''

  // 处理数组格式
  let startDate, endDate
  if (Array.isArray(start)) {
    const [year, month = 1, day = 1, hour = 0, minute = 0] = start
    startDate = dayjs(new Date(year, month - 1, day, hour, minute))
  } else {
    startDate = dayjs(start)
  }

  if (Array.isArray(end)) {
    const [year, month = 1, day = 1, hour = 0, minute = 0] = end
    endDate = dayjs(new Date(year, month - 1, day, hour, minute))
  } else {
    endDate = dayjs(end)
  }

  const diff = endDate.diff(startDate, 'minute')
  if (diff < 60) return `${diff}分钟`
  const hours = Math.floor(diff / 60)
  const mins = diff % 60
  return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return map[status] || 'info'
}

const getStatusClass = (status) => {
  const map = { 0: 'pending', 1: 'ongoing', 2: 'ended', 3: 'cancelled' }
  return map[status] || ''
}

const getList = async () => {
  loading.value = true
  try {
    let res
    if (activeTab.value === 'organized') {
      res = await getMyOrganizedMeetings(queryParams)
    } else if (activeTab.value === 'external') {
      res = await getMyOrganizedMeetings({ ...queryParams, isOnline: true })
    } else {
      res = await getMyAttendingMeetings(queryParams)
    }
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const loadUsers = async () => {
  try {
    const res = await getUserPage({ pageNum: 1, pageSize: 1000 })
    userOptions.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

const handleTabChange = () => {
  queryParams.pageNum = 1
  getList()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    title: '',
    location: '',
    roomId: null,
    startTime: null,
    endTime: null,
    attendeeIds: [],
    isRequired: 1,
    isOnline: 0,
    platform: 'tencent',
    externalAttendees: '',
    content: '',
    reminders: ['15']
  })
  dialogVisible.value = true
}

const handleCreateExternal = () => {
  externalDialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    title: row.title,
    location: row.location,
    roomId: row.roomId || null,
    startTime: row.startTime,
    endTime: row.endTime,
    attendeeIds: row.attendees?.map(a => a.userId) || [],
    isRequired: 1,
    isOnline: row.isOnline || 0,
    platform: row.platform || 'tencent',
    externalAttendees: row.externalAttendees || '',
    content: row.content,
    reminders: ['15']
  })
  dialogVisible.value = true
}

const handleView = async (row) => {
  currentMeeting.value = row
  detailDialogVisible.value = true
}

const handleConfirm = async (row, status) => {
  try {
    await confirmAttendance(row.id, status)
    ElMessage.success(status === 1 ? '已确认参加' : '已拒绝')
    getList()
  } catch (e) {
    console.error(e)
  }
}

const handleJoinOnline = (meeting) => {
  if (meeting.meetingLink) {
    window.open(meeting.meetingLink, '_blank')
  } else {
    ElMessage.warning('暂无会议链接')
  }
}

const handleSelectRoom = async () => {
  // 加载会议室列表
  try {
    const res = await getRoomList()
    roomOptions.value = res.data || []

    if (roomOptions.value.length === 0) {
      ElMessage.warning('暂无可用会议室，请先添加会议室')
      return
    }

    roomSelectVisible.value = true
  } catch (e) {
    console.error(e)
    ElMessage.error('加载会议室列表失败')
  }
}

const handleRoomSelect = (room) => {
  form.location = room.roomName
  form.roomId = room.id
  roomSelectVisible.value = false
  ElMessage.success(`已选择: ${room.roomName}`)
}

const copyMeetingLink = (link) => {
  navigator.clipboard.writeText(link)
  ElMessage.success('会议链接已复制')
}

const handleGenerateExternalLink = async () => {
  if (!externalForm.title || !externalForm.startTime) {
    ElMessage.warning('请填写完整信息')
    return
  }
  // 模拟生成会议链接
  const meetingCode = Math.random().toString(36).substring(2, 12).toUpperCase()
  const meetingLink = `https://meeting.example.com/join/${meetingCode}`

  // 创建会议
  try {
    await createMeeting({
      title: externalForm.title,
      startTime: externalForm.startTime,
      endTime: dayjs(externalForm.startTime).add(1, 'hour').toDate(),
      isOnline: 1,
      platform: externalForm.platform,
      meetingLink,
      meetingCode,
      attendeeIds: []
    })
    ElMessage.success('外部会议链接已生成')
    externalDialogVisible.value = false
    getList()
  } catch (e) {
    console.error(e)
  }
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
      // 线上会议的会议链接、会议号等由后端腾讯会议服务生成
    }

    if (isEdit.value) {
      await updateMeeting(data)
    } else {
      await createMeeting(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    getList()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getList()
  loadUsers()
})
</script>

<style scoped>
.meeting-page {
  padding: 20px;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.action-left,
.action-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.meeting-list {
  min-height: 400px;
}

.meeting-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 12px;
}

.meeting-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.meeting-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.meeting-status {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.meeting-status.pending {
  background: #e6f7ff;
  color: #1890ff;
}

.meeting-status.ongoing {
  background: #fff7e6;
  color: #fa8c16;
}

.meeting-status.ended {
  background: #f6ffed;
  color: #52c41a;
}

.meeting-status.cancelled {
  background: #fff1f0;
  color: #ff4d4f;
}

.meeting-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  line-height: 1.4;
}

.meeting-info {
  margin-bottom: 15px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #606266;
  margin-bottom: 6px;
}

.meeting-attendees {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}

.attendee-count {
  margin-left: 10px;
  font-size: 12px;
  color: #909399;
}

.meeting-actions {
  display: flex;
  gap: 8px;
}

.meeting-detail .detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.meeting-detail .detail-header h3 {
  margin: 0;
  font-size: 20px;
}

.detail-tags {
  display: flex;
  gap: 8px;
}

.online-meeting-info {
  margin-top: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.online-meeting-info h4 {
  margin: 0 0 10px;
  font-size: 14px;
  color: #303133;
}

.meeting-link,
.meeting-code {
  margin-bottom: 8px;
  font-size: 13px;
}

.attendees-section,
.minutes-section {
  margin-top: 20px;
}

.attendees-section h4,
.minutes-section h4 {
  margin: 0 0 10px;
  font-size: 14px;
  color: #303133;
}

.minutes-content {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  line-height: 1.6;
}

.room-select-list {
  max-height: 400px;
  overflow-y: auto;
}

.room-select-item {
  padding: 15px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.room-select-item:hover {
  border-color: #409eff;
  background-color: #f5f7fa;
}

.room-select-item.selected {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.room-select-item .room-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.room-select-item .room-info {
  font-size: 13px;
  color: #606266;
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.room-select-item .room-info span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.room-select-item .room-facilities {
  margin-top: 8px;
}
</style>
