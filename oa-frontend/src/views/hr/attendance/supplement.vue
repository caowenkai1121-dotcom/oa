<template>
  <div class="attendance-supplement">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>考勤补卡</h2>
        <p>申请补卡、处理异常考勤记录</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon :size="28"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.total }}</div>
              <div class="stat-label">补卡申请</div>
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
              <div class="stat-value">{{ statistics.approved }}</div>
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
              <div class="stat-value">{{ statistics.rejected }}</div>
              <div class="stat-label">已拒绝</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="28"><Timer /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pending }}</div>
              <div class="stat-label">待审批</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 操作栏 -->
    <el-card class="action-card">
      <div class="action-bar">
        <el-form :inline="true">
          <el-form-item label="申请时间">
            <el-date-picker
              v-model="queryParams.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 260px"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
              <el-option label="待审批" :value="0" />
              <el-option label="已通过" :value="1" />
              <el-option label="已拒绝" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="getList">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>申请补卡
        </el-button>
      </div>
    </el-card>

    <!-- 补卡列表 -->
    <el-card class="list-card">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="attendanceDate" label="缺卡日期" width="120" />
        <el-table-column prop="typeText" label="补卡类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'primary' : 'success'" size="small">
              {{ row.typeText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="supplementTime" label="补卡时间" width="100">
          <template #default="{ row }">
            {{ row.supplementTime || '--:--' }}
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="补卡原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="approveName" label="审批人" width="100" />
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="danger" link @click="handleCancel(row)">撤销</el-button>
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="getList"
        @current-change="getList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 申请补卡对话框 -->
    <el-dialog v-model="dialogVisible" title="申请补卡" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="缺卡日期" prop="attendanceDate">
          <el-date-picker
            v-model="form.attendanceDate"
            type="date"
            placeholder="请选择日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledDate"
          />
        </el-form-item>
        <el-form-item label="补卡类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :label="1">上班补卡</el-radio>
            <el-radio :label="2">下班补卡</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="补卡时间" prop="supplementTime">
          <el-time-select
            v-model="form.supplementTime"
            :start="form.type === 1 ? '06:00' : '12:00'"
            :step="15"
            :end="form.type === 1 ? '12:00' : '23:00'"
            placeholder="请选择时间"
          />
        </el-form-item>
        <el-form-item label="补卡原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" rows="3" placeholder="请输入补卡原因" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            v-model:file-list="form.attachments"
            action="#"
            :auto-upload="false"
            :limit="3"
            accept=".jpg,.jpeg,.png,.pdf"
          >
            <el-button size="small">上传附件</el-button>
            <template #tip>
              <div class="upload-tip">支持jpg/png/pdf格式，最多3个文件</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="补卡详情" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="缺卡日期">{{ detail.attendanceDate }}</el-descriptions-item>
        <el-descriptions-item label="补卡类型">{{ detail.typeText }}</el-descriptions-item>
        <el-descriptions-item label="补卡时间">{{ detail.supplementTime }}</el-descriptions-item>
        <el-descriptions-item label="补卡原因">{{ detail.reason }}</el-descriptions-item>
        <el-descriptions-item label="审批人">{{ detail.approveName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detail.status)">{{ detail.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item v-if="detail.approveOpinion" label="审批意见">{{ detail.approveOpinion }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Clock, CircleCheck, CircleClose, Timer } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { formatDateTime } from '@/utils/format'

// 统计数据
const statistics = reactive({
  total: 0,
  approved: 0,
  rejected: 0,
  pending: 0
})

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  dateRange: null,
  status: null
})

const tableData = ref([])
const total = ref(0)
const detail = ref({})

const form = reactive({
  attendanceDate: '',
  type: 1,
  supplementTime: '',
  reason: '',
  attachments: []
})

const rules = {
  attendanceDate: [{ required: true, message: '请选择缺卡日期', trigger: 'change' }],
  type: [{ required: true, message: '请选择补卡类型', trigger: 'change' }],
  supplementTime: [{ required: true, message: '请选择补卡时间', trigger: 'change' }],
  reason: [{ required: true, message: '请输入补卡原因', trigger: 'blur' }]
}

// 禁用未来日期
const disabledDate = (date) => {
  return date > new Date()
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await request({ url: '/attendance/supplement/statistics', method: 'get' })
    if (res.data) {
      Object.assign(statistics, res.data)
    }
  } catch (e) {
    console.error(e)
  }
}

// 加载列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.dateRange && params.dateRange.length === 2) {
      params.startDate = params.dateRange[0]
      params.endDate = params.dateRange[1]
      delete params.dateRange
    }
    const res = await request({ url: '/attendance/supplement/list', method: 'get', params })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryParams.dateRange = null
  queryParams.status = null
  queryParams.pageNum = 1
  getList()
}

const handleAdd = () => {
  Object.assign(form, {
    attendanceDate: '',
    type: 1,
    supplementTime: '',
    reason: '',
    attachments: []
  })
  dialogVisible.value = true
}

const handleDetail = (row) => {
  detail.value = row
  detailVisible.value = true
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要撤销此补卡申请吗？', '提示', { type: 'warning' })
    await request({ url: `/attendance/supplement/${row.id}`, method: 'delete' })
    ElMessage.success('撤销成功')
    getList()
    loadStatistics()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await request({ url: '/attendance/supplement', method: 'post', data: form })
    ElMessage.success('申请提交成功')
    dialogVisible.value = false
    getList()
    loadStatistics()
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadStatistics()
  getList()
})
</script>

<style scoped>
.attendance-supplement {
  padding: 20px;
}

.page-header {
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

.action-card,
.list-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>
