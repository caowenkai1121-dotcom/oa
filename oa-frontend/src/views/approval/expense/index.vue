<template>
  <div class="page-container">
    <div class="table-bar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>发起报销申请
      </el-button>
    </div>
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="expenseTypeText" label="报销类型" width="120">
        <template #default="{ row }">
          <el-tag>{{ row.expenseTypeText || expenseTypes.find(t => t.value === row.expenseType)?.label }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="120">
        <template #default="{ row }">
          ¥{{ row.amount }}
        </template>
      </el-table-column>
      <el-table-column prop="reason" label="事由" min-width="200" show-overflow-tooltip />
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

    <el-dialog v-model="dialogVisible" title="报销申请" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="报销类型" prop="expenseType">
          <el-select v-model="form.expenseType" style="width: 100%">
            <el-option v-for="item in expenseTypes" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="报销金额" prop="amount">
          <el-input-number v-model="form.amount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="报销事由" prop="reason">
          <el-input v-model="form.reason" type="textarea" rows="3" placeholder="请输入报销事由" />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload action="#" :auto-upload="false">
            <el-button type="primary">上传凭证</el-button>
          </el-upload>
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
import { getExpenseList, submitExpense, deleteExpense, getFlowByBusinessType } from '@/api/approval'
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
  expenseType: 1,
  amount: 0,
  reason: '',
  attachments: '',
  urgentLevel: 1
})

const rules = {
  expenseType: [{ required: true, message: '请选择报销类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入报销金额', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入报销事由', trigger: 'blur' }]
}

const expenseTypes = [
  { value: 1, label: '差旅费' },
  { value: 2, label: '交通费' },
  { value: 3, label: '餐饮费' },
  { value: 4, label: '办公费' },
  { value: 5, label: '其他' }
]

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: 'info' }
  return map[status] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getExpenseList(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const loadFlow = async () => {
  try {
    const res = await getFlowByBusinessType('EXPENSE')
    form.flowId = res.data?.id
  } catch (e) {
    console.error(e)
  }
}

const handleAdd = () => {
  Object.assign(form, {
    flowId: null,
    expenseType: 1,
    amount: 0,
    reason: '',
    attachments: '',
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
    await deleteExpense(row.id)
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
    await submitExpense({ ...form, submitNow: true })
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
