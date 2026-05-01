<template>
  <div class="contract-manage">
    <!-- 操作栏 -->
    <div class="table-bar">
      <el-button type="primary" size="small" @click="handleAdd">
        <el-icon><Plus /></el-icon>添加合同
      </el-button>
    </div>

    <!-- 合同列表 -->
    <el-table :data="contractList" v-loading="loading" border stripe>
      <el-table-column prop="contractNo" label="合同编号" width="120" />
      <el-table-column label="合同类型" width="120">
        <template #default="{ row }">
          {{ getContractTypeText(row.contractType) }}
        </template>
      </el-table-column>
      <el-table-column label="合同期限" min-width="200">
        <template #default="{ row }">
          {{ row.startDate }} ~ {{ row.endDate || '无固定期限' }}
        </template>
      </el-table-column>
      <el-table-column prop="signDate" label="签订日期" width="100" />
      <el-table-column label="试用期" width="100">
        <template #default="{ row }">
          {{ row.probationMonths ? `${row.probationMonths}个月` : '无' }}
        </template>
      </el-table-column>
      <el-table-column label="合同状态" width="80">
        <template #default="{ row }">
          <el-tag :type="getContractStatusType(row.contractStatus)">
            {{ getContractStatusText(row.contractStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.contractStatus === 1" type="warning" link size="small" @click="handleTerminate(row)">解除</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑合同' : '添加合同'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="合同编号">
          <el-input v-model="form.contractNo" placeholder="系统自动生成" disabled />
        </el-form-item>
        <el-form-item label="合同类型" prop="contractType">
          <el-select v-model="form.contractType" style="width: 100%">
            <el-option label="固定期限" :value="1" />
            <el-option label="无固定期限" :value="2" />
            <el-option label="以完成一定工作为期限" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" v-if="form.contractType !== 2">
          <el-date-picker v-model="form.endDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="签订日期" prop="signDate">
          <el-date-picker v-model="form.signDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="试用期(月)">
          <el-input-number v-model="form.probationMonths" :min="0" :max="6" style="width: 100%" />
        </el-form-item>
        <el-form-item label="合同附件">
          <el-upload
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
          >
            <el-button size="small">上传附件</el-button>
          </el-upload>
          <div v-if="form.attachment" class="file-link">
            <el-link type="primary" @click="handleDownload">{{ form.attachment }}</el-link>
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 解除合同对话框 -->
    <el-dialog v-model="terminateDialogVisible" title="解除合同" width="500px">
      <el-form :model="terminateForm" label-width="100px">
        <el-form-item label="解除日期">
          <el-date-picker v-model="terminateForm.terminateDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="解除原因">
          <el-input v-model="terminateForm.terminateReason" type="textarea" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="terminateDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleConfirmTerminate">确认解除</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getContractList, createContract, updateContract, deleteContract } from '@/api/employee'

const props = defineProps({
  userId: {
    type: Number,
    required: true
  },
  userName: {
    type: String,
    default: ''
  }
})

const loading = ref(false)
const dialogVisible = ref(false)
const terminateDialogVisible = ref(false)
const contractList = ref([])
const formRef = ref(null)

const form = reactive({
  id: null,
  userId: props.userId,
  contractNo: '',
  contractType: 1,
  startDate: null,
  endDate: null,
  signDate: null,
  probationMonths: 0,
  attachment: '',
  remark: ''
})

const terminateForm = reactive({
  id: null,
  terminateDate: null,
  terminateReason: ''
})

const rules = {
  contractType: [{ required: true, message: '请选择合同类型', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  signDate: [{ required: true, message: '请选择签订日期', trigger: 'change' }]
}

// 工具方法
const getContractTypeText = (type) => {
  const map = { 1: '固定期限', 2: '无固定期限', 3: '以完成一定工作为期限' }
  return map[type] || '未知'
}

const getContractStatusType = (status) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger' }
  return map[status] || 'info'
}

const getContractStatusText = (status) => {
  const map = { 1: '生效中', 2: '已到期', 3: '已解除' }
  return map[status] || '未知'
}

// 加载合同列表
const loadList = async () => {
  loading.value = true
  try {
    const res = await getContractList({ userId: props.userId })
    contractList.value = res.data || []
  } finally {
    loading.value = false
  }
}

// 添加合同
const handleAdd = () => {
  Object.assign(form, {
    id: null,
    userId: props.userId,
    contractNo: '',
    contractType: 1,
    startDate: null,
    endDate: null,
    signDate: null,
    probationMonths: 0,
    attachment: '',
    remark: ''
  })
  dialogVisible.value = true
}

// 编辑合同
const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

// 删除合同
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此合同吗？', '提示', { type: 'warning' })
    await deleteContract(row.id)
    ElMessage.success('删除成功')
    loadList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

// 解除合同
const handleTerminate = (row) => {
  terminateForm.id = row.id
  terminateForm.terminateDate = null
  terminateForm.terminateReason = ''
  terminateDialogVisible.value = true
}

// 确认解除
const handleConfirmTerminate = async () => {
  try {
    await updateContract({
      id: terminateForm.id,
      contractStatus: 3,
      terminateDate: terminateForm.terminateDate,
      terminateReason: terminateForm.terminateReason
    })
    ElMessage.success('合同已解除')
    terminateDialogVisible.value = false
    loadList()
  } catch (e) {
    console.error(e)
  }
}

// 上传成功
const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.attachment = res.data.fileName
    ElMessage.success('上传成功')
  }
}

// 下载附件
const handleDownload = () => {
  ElMessage.info('下载功能开发中')
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    if (form.id) {
      await updateContract(form)
    } else {
      await createContract(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadList()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadList()
})
</script>

<style scoped>
.contract-manage {
  padding: 10px 0;
}

.table-bar {
  margin-bottom: 15px;
}

.file-link {
  margin-top: 10px;
}
</style>
