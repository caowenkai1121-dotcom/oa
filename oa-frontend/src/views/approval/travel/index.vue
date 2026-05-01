<template>
  <div class="page-container">
    <div class="table-bar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>发起出差申请
      </el-button>
    </div>
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="destination" label="目的地" width="150" />
      <el-table-column label="出差时间" min-width="200">
        <template #default="{ row }">
          {{ formatDate(row.startDate) }} 至 {{ formatDate(row.endDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="duration" label="天数" width="80" />
      <el-table-column prop="reason" label="事由" min-width="200" show-overflow-tooltip />
      <el-table-column prop="budget" label="预算" width="100">
        <template #default="{ row }">
          ¥{{ row.budget }}
        </template>
      </el-table-column>
      <el-table-column prop="statusText" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText || ['待审批', '审批中', '已通过', '已拒绝', '已撤回'][row.status] }}</el-tag>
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

    <el-dialog v-model="dialogVisible" title="出差申请" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="目的地" prop="destination">
          <el-input v-model="form.destination" placeholder="请输入目的地" />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="form.endDate" type="date" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="出差天数">
          <el-input-number v-model="form.duration" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="出差事由" prop="reason">
          <el-input v-model="form.reason" type="textarea" rows="3" placeholder="请输入出差事由" />
        </el-form-item>
        <el-form-item label="费用预算">
          <el-input-number v-model="form.budget" :min="0" :precision="2" style="width: 100%" />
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
        <el-button type="primary" @click="handleSubmit" :loading="loading">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTravelList, submitTravel, deleteTravel, getFlowByBusinessType } from '@/api/approval'
import { formatDateTime, formatDate } from '@/utils/format'

const router = useRouter()

const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const form = reactive({
  flowId: null,
  destination: '',
  startDate: null,
  endDate: null,
  duration: 1,
  reason: '',
  budget: 0,
  urgentLevel: 1
})

const rules = {
  destination: [{ required: true, message: '请输入目的地', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  reason: [{ required: true, message: '请输入出差事由', trigger: 'blur' }]
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: 'info' }
  return map[status] || 'info'
}

// 自动计算天数
watch([() => form.startDate, () => form.endDate], ([start, end]) => {
  if (start && end) {
    const diff = new Date(end) - new Date(start)
    const days = Math.ceil(diff / (1000 * 60 * 60 * 24)) + 1
    form.duration = days > 0 ? days : 1
  }
})

const getList = async () => {
  loading.value = true
  try {
    const res = await getTravelList(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const loadFlow = async () => {
  try {
    const res = await getFlowByBusinessType('TRAVEL')
    form.flowId = res.data?.id
  } catch (e) {
    console.error(e)
  }
}

const handleAdd = () => {
  Object.assign(form, {
    flowId: null,
    destination: '',
    startDate: null,
    endDate: null,
    duration: 1,
    reason: '',
    budget: 0,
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
    await deleteTravel(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await submitTravel({ ...form, submitNow: true })
    ElMessage.success('提交成功')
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
