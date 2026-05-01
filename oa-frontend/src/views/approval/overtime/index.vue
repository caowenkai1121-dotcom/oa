<template>
  <div class="page-container">
    <div class="table-bar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>发起加班申请
      </el-button>
    </div>
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="overtimeTypeText" label="加班类型" width="120">
        <template #default="{ row }">
          <el-tag>{{ row.overtimeTypeText || overtimeTypes.find(t => t.value === row.overtimeType)?.label }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="加班时间" min-width="200">
        <template #default="{ row }">
          {{ formatDateTime(row.startTime) }} 至 {{ formatDateTime(row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="duration" label="时长(小时)" width="100" />
      <el-table-column prop="reason" label="加班原因" min-width="200" show-overflow-tooltip />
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

    <el-dialog v-model="dialogVisible" title="加班申请" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="加班类型" prop="overtimeType">
          <el-select v-model="form.overtimeType" style="width: 100%">
            <el-option v-for="item in overtimeTypes" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="加班时长">
          <el-input-number v-model="form.duration" :min="0.5" :step="0.5" style="width: 100%" />
        </el-form-item>
        <el-form-item label="加班原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" rows="3" placeholder="请输入加班原因" />
        </el-form-item>
        <el-form-item label="补偿方式">
          <el-radio-group v-model="form.compensateType">
            <el-radio v-for="item in compensateTypes" :key="item.value" :label="item.value">{{ item.label }}</el-radio>
          </el-radio-group>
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
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOvertimeList, submitOvertime, deleteOvertime, getFlowByBusinessType } from '@/api/approval'
import { formatDateTime } from '@/utils/format'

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
  overtimeType: 1,
  startTime: null,
  endTime: null,
  duration: 1,
  reason: '',
  compensateType: 1,
  urgentLevel: 1
})

const rules = {
  overtimeType: [{ required: true, message: '请选择加班类型', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  reason: [{ required: true, message: '请输入加班原因', trigger: 'blur' }]
}

const overtimeTypes = [
  { value: 1, label: '工作日加班' },
  { value: 2, label: '周末加班' },
  { value: 3, label: '节假日加班' }
]

const compensateTypes = [
  { value: 1, label: '调休' },
  { value: 2, label: '加班费' }
]

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: 'info' }
  return map[status] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getOvertimeList(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const loadFlow = async () => {
  try {
    const res = await getFlowByBusinessType('OVERTIME')
    form.flowId = res.data?.id
  } catch (e) {
    console.error(e)
  }
}

const handleAdd = () => {
  Object.assign(form, {
    flowId: null,
    overtimeType: 1,
    startTime: null,
    endTime: null,
    duration: 1,
    reason: '',
    compensateType: 1,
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
    await deleteOvertime(row.id)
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
    await submitOvertime({ ...form, submitNow: true })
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
