<template>
  <div class="approval-detail">
    <el-card v-loading="loading">
      <!-- 基本信息 -->
      <template #header>
        <div class="card-header">
          <span class="title">{{ detail.title }}</span>
          <div class="header-actions">
            <div class="header-tags">
              <el-tag :type="getUrgentType(detail.urgentLevel)">{{ detail.urgentLevelText }}</el-tag>
              <el-tag :type="getStatusType(detail.status)">{{ detail.statusText }}</el-tag>
            </div>
            <!-- 催办按钮 -->
            <el-button v-if="canUrge" type="warning" size="small" @click="handleUrge">
              <el-icon><Bell /></el-icon>催办
            </el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请类型">{{ detail.businessTypeText }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detail.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="申请部门">{{ detail.deptName }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDateTime(detail.submitTime) }}</el-descriptions-item>
        <el-descriptions-item label="申请内容" :span="2">{{ detail.content }}</el-descriptions-item>
      </el-descriptions>

      <!-- 表单数据 -->
      <div v-if="formData" class="form-data">
        <h4>申请详情</h4>
        <el-descriptions :column="2" border>
          <el-descriptions-item
            v-for="(value, key) in parsedFormData"
            :key="key"
            :label="getFieldLabel(key)"
          >
            {{ formatFieldValue(key, value) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 流程图展示 -->
      <div v-if="flowConfig" class="diagram-section">
        <h4>流程图</h4>
        <FlowDiagram
          :flowConfig="flowConfig"
          :currentNodeIds="currentNodeIds"
          :completedNodeIds="completedNodeIds"
        />
      </div>

      <!-- 流程时间线 -->
      <div class="timeline-section">
        <h4>审批流程</h4>
        <ApprovalTimeline :timeline="detail.timeline" />
      </div>

      <!-- 审批操作区 -->
      <div v-if="detail.canApprove" class="action-section">
        <el-divider />
        <h4>审批操作</h4>
        <ApprovalAction
          :taskId="detail.currentTaskId"
          :userList="userList"
          :backNodes="backNodes"
          @success="loadDetail"
        />
      </div>

      <!-- 撤回按钮 -->
      <div v-if="canWithdraw" class="withdraw-section">
        <el-divider />
        <el-popconfirm title="确定要撤回此申请吗？" @confirm="handleWithdraw">
          <template #reference>
            <el-button type="warning">撤回申请</el-button>
          </template>
        </el-popconfirm>
      </div>
    </el-card>

    <!-- 催办对话框 -->
    <el-dialog v-model="urgeDialogVisible" title="发送催办提醒" width="450px">
      <el-form :model="urgeForm" label-width="80px">
        <el-form-item label="催办对象">
          <el-select v-model="urgeForm.targetUsers" multiple placeholder="请选择催办对象" style="width: 100%">
            <el-option
              v-for="user in currentApprovers"
              :key="user.userId"
              :label="user.userName"
              :value="user.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="催办方式">
          <el-checkbox-group v-model="urgeForm.channels">
            <el-checkbox label="system">系统消息</el-checkbox>
            <el-checkbox label="email">邮件通知</el-checkbox>
            <el-checkbox label="sms">短信通知</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="催办内容">
          <el-input v-model="urgeForm.message" type="textarea" rows="3" placeholder="请输入催办内容（选填）" />
        </el-form-item>
      </el-form>
      <div class="urge-tips">
        <el-icon><Warning /></el-icon>
        <span>催办将在发送后24小时内有效，请避免频繁催办</span>
      </div>
      <template #footer>
        <el-button @click="urgeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmUrge" :loading="urgeLoading">发送催办</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Bell, Warning } from '@element-plus/icons-vue'
import ApprovalTimeline from '@/components/approval/ApprovalTimeline.vue'
import ApprovalAction from '@/components/approval/ApprovalAction.vue'
import FlowDiagram from '@/components/approval/FlowDiagram.vue'
import { getApprovalDetail, withdrawApproval, sendReminder } from '@/api/approval'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const detail = ref({})
const userList = ref([])

// 催办相关
const urgeDialogVisible = ref(false)
const urgeLoading = ref(false)
const urgeForm = reactive({
  targetUsers: [],
  channels: ['system'],
  message: ''
})

// 解析表单数据
const formData = computed(() => detail.value.formData)
const parsedFormData = computed(() => {
  if (!formData.value) return {}
  try {
    return JSON.parse(formData.value)
  } catch {
    return {}
  }
})

// 是否可以撤回
const canWithdraw = computed(() => {
  return detail.value.applicantId === userStore.userId &&
         detail.value.status === 1
})

// 是否可以催办
const canUrge = computed(() => {
  return detail.value.applicantId === userStore.userId &&
         detail.value.status === 1 &&
         detail.value.currentApprovers?.length > 0
})

// 当前审批人列表
const currentApprovers = computed(() => detail.value.currentApprovers || [])

// 流程配置
const flowConfig = computed(() => detail.value.flowConfig)

// 当前节点ID列表
const currentNodeIds = computed(() => {
  if (!detail.value.timeline) return []
  return detail.value.timeline
    .filter(node => node.nodeStatus === 1)
    .map(node => node.nodeId)
})

// 已完成节点ID列表
const completedNodeIds = computed(() => {
  if (!detail.value.timeline) return []
  return detail.value.timeline
    .filter(node => node.nodeStatus === 2)
    .map(node => node.nodeId)
})

// 可退回的节点
const backNodes = computed(() => {
  if (!detail.value.timeline) return []
  return detail.value.timeline.filter(node => node.nodeStatus === 2)
})

// 字段标签映射
const fieldLabels = {
  leaveType: '请假类型',
  startDate: '开始时间',
  endDate: '结束时间',
  duration: '时长',
  reason: '原因',
  overtimeType: '加班类型',
  startTime: '开始时间',
  endTime: '结束时间',
  compensateType: '补偿方式',
  destination: '目的地',
  budget: '预算',
  companions: '随行人员',
  expenseType: '报销类型',
  amount: '金额'
}

// 类型值映射
const typeValues = {
  leaveType: { 1: '事假', 2: '病假', 3: '年假', 4: '婚假', 5: '产假', 6: '陪产假', 7: '丧假', 8: '其他' },
  overtimeType: { 1: '工作日加班', 2: '周末加班', 3: '节假日加班' },
  compensateType: { 1: '调休', 2: '加班费' },
  expenseType: { 1: '差旅费', 2: '交通费', 3: '餐饮费', 4: '办公费', 5: '其他' }
}

const getFieldLabel = (key) => fieldLabels[key] || key

const formatFieldValue = (key, value) => {
  if (typeValues[key] && typeValues[key][value]) {
    return typeValues[key][value]
  }
  return value
}

const getUrgentType = (level) => {
  const map = { 1: 'info', 2: 'warning', 3: 'danger' }
  return map[level] || 'info'
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: 'info', 5: 'warning' }
  return map[status] || 'info'
}

const loadDetail = async () => {
  const recordId = route.params.id || route.query.recordId
  if (!recordId) return

  loading.value = true
  try {
    const res = await getApprovalDetail(recordId)
    detail.value = res.data
  } finally {
    loading.value = false
  }
}

const handleWithdraw = async () => {
  try {
    await withdrawApproval(detail.value.id)
    ElMessage.success('撤回成功')
    router.push('/approval/mine')
  } catch (e) {
    console.error(e)
  }
}

// 打开催办对话框
const handleUrge = () => {
  urgeForm.targetUsers = currentApprovers.value.map(u => u.userId)
  urgeForm.channels = ['system']
  urgeForm.message = `您有一条"${detail.value.title}"待审批，请尽快处理。`
  urgeDialogVisible.value = true
}

// 发送催办
const confirmUrge = async () => {
  if (urgeForm.targetUsers.length === 0) {
    ElMessage.warning('请选择催办对象')
    return
  }

  urgeLoading.value = true
  try {
    await sendReminder(detail.value.id, {
      targetUsers: urgeForm.targetUsers,
      channels: urgeForm.channels,
      message: urgeForm.message
    })
    ElMessage.success('催办提醒已发送')
    urgeDialogVisible.value = false
  } finally {
    urgeLoading.value = false
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.approval-detail {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header .title {
  font-size: 18px;
  font-weight: bold;
}

.header-tags {
  display: flex;
  gap: 8px;
}

.form-data,
.diagram-section,
.timeline-section,
.action-section,
.withdraw-section {
  margin-top: 20px;
}

h4 {
  margin-bottom: 15px;
  padding-left: 10px;
  border-left: 3px solid #409eff;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.urge-tips {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px;
  background: #fdf6ec;
  border-radius: 4px;
  font-size: 13px;
  color: #e6a23c;
}
</style>
