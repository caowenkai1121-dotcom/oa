<template>
  <div class="page-container">
    <div class="table-bar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>发起请假申请
      </el-button>
    </div>

    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="leaveTypeText" label="请假类型" width="100">
        <template #default="{ row }">
          <el-tag>{{ row.leaveTypeText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="请假时间" min-width="200">
        <template #default="{ row }">
          {{ formatDateTime(row.startDate) }} 至 {{ formatDateTime(row.endDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="duration" label="天数" width="80" />
      <el-table-column prop="statusText" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">查看</el-button>
          <el-button v-if="row.status === 0" type="danger" link @click="handleDelete(row)">删除</el-button>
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
      @size-change="getList"
      @current-change="getList"
      style="margin-top: 20px; justify-content: flex-end;"
    />

    <!-- 申请对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑请假申请' : '发起请假申请'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="请假类型" prop="leaveType">
          <el-select v-model="form.leaveType" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in leaveTypes" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="startDate">
          <el-date-picker v-model="form.startDate" type="datetime" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endDate">
          <el-date-picker v-model="form.endDate" type="datetime" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="请假天数">
          <el-input-number v-model="form.duration" :min="0.5" :step="0.5" style="width: 100%" />
        </el-form-item>
        <el-form-item label="请假原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" rows="3" placeholder="请输入请假原因" />
        </el-form-item>
        <el-form-item label="紧急程度">
          <el-radio-group v-model="form.urgentLevel">
            <el-radio :label="1">普通</el-radio>
            <el-radio :label="2">紧急</el-radio>
            <el-radio :label="3">非常紧急</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button @click="handleSubmit(false)">保存草稿</el-button>
        <el-button type="primary" @click="handleSubmit(true)">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getLeaveList, getLeaveDetail, submitLeave, updateLeave, deleteLeave } from '@/api/approval'
import { getFlowByBusinessType } from '@/api/approval'
import { formatDateTime } from '@/utils/format'

const router = useRouter()

const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)
const isEdit = ref(false)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const tableData = ref([])
const total = ref(0)

const form = reactive({
  id: null,
  flowId: null,
  leaveType: null,
  startDate: null,
  endDate: null,
  duration: 1,
  reason: '',
  urgentLevel: 1
})

const rules = {
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  reason: [{ required: true, message: '请输入请假原因', trigger: 'blur' }]
}

const leaveTypes = [
  { value: 1, label: '事假' },
  { value: 2, label: '病假' },
  { value: 3, label: '年假' },
  { value: 4, label: '婚假' },
  { value: 5, label: '产假' },
  { value: 6, label: '陪产假' },
  { value: 7, label: '丧假' },
  { value: 8, label: '其他' }
]

// 自动计算时长
watch([() => form.startDate, () => form.endDate], ([start, end]) => {
  if (start && end) {
    const diff = new Date(end) - new Date(start)
    const days = Math.ceil(diff / (1000 * 60 * 60 * 24)) + 1
    form.duration = days > 0 ? days : 1
  }
})

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: 'info', 5: 'warning' }
  return map[status] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getLeaveList(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const loadFlow = async () => {
  try {
    const res = await getFlowByBusinessType('LEAVE')
    form.flowId = res.data?.id
  } catch (e) {
    console.error(e)
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    leaveType: null,
    startDate: null,
    endDate: null,
    duration: 1,
    reason: '',
    urgentLevel: 1
  })
  loadFlow()
  dialogVisible.value = true
}

const handleView = (row) => {
  if (row.recordId) {
    router.push({ path: '/approval/detail', query: { recordId: row.recordId } })
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此申请吗？', '提示', { type: 'warning' })
    await deleteLeave(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmit = async (submitNow) => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = { ...form, submitNow }
    if (isEdit.value) {
      await updateLeave(data)
    } else {
      await submitLeave(data)
    }
    ElMessage.success(submitNow ? '提交成功' : '保存成功')
    dialogVisible.value = false
    getList()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getList()
})
</script>
