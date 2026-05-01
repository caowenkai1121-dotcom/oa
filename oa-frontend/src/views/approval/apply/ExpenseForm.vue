<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="apply-form">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="报销类型" prop="expenseType">
          <el-select v-model="form.expenseType" style="width: 100%">
            <el-option v-for="item in expenseTypes" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="紧急程度">
          <el-radio-group v-model="form.urgentLevel">
            <el-radio :label="1">普通</el-radio>
            <el-radio :label="2">紧急</el-radio>
            <el-radio :label="3">非常紧急</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="报销金额" prop="amount">
          <el-input-number v-model="form.amount" :min="0" :precision="2" style="width: 100%" />
          <span class="form-tip">元</span>
        </el-form-item>
      </el-col>
    </el-row>

    <el-form-item label="报销事由" prop="reason">
      <el-input v-model="form.reason" type="textarea" :rows="4" placeholder="请输入报销事由" />
    </el-form-item>

    <el-form-item label="附件">
      <el-upload
        :action="uploadUrl"
        :headers="uploadHeaders"
        :on-success="handleUploadSuccess"
        :file-list="fileList"
        :limit="10"
        list-type="picture-card"
      >
        <el-icon><Plus /></el-icon>
        <template #tip>
          <div class="el-upload__tip">支持上传发票、凭证等，最多10个文件</div>
        </template>
      </el-upload>
    </el-form-item>

    <el-form-item>
      <el-button @click="handleCancel">取消</el-button>
      <el-button @click="handleSubmit(false)">保存草稿</el-button>
      <el-button type="primary" @click="handleSubmit(true)">提交申请</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { getFlowByBusinessType } from '@/api/approval'
import { useUserStore } from '@/stores/user'

const emit = defineEmits(['submit', 'cancel'])

const userStore = useUserStore()
const formRef = ref(null)
const fileList = ref([])

const form = reactive({
  flowId: null,
  expenseType: 1,
  amount: 0,
  reason: '',
  attachments: [],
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

const uploadUrl = computed(() => '/api/file/upload')
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const loadFlow = async () => {
  try {
    const res = await getFlowByBusinessType('EXPENSE')
    form.flowId = res.data?.id
  } catch (e) {
    console.error(e)
  }
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.attachments.push(response.data?.id)
  }
}

const handleCancel = () => {
  emit('cancel')
}

const handleSubmit = async (submitNow) => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  const data = {
    ...form,
    submitNow,
    title: `${expenseTypes.find(t => t.value === form.expenseType)?.label || '报销'}申请 - ¥${form.amount}`,
    businessType: 'EXPENSE',
    attachments: form.attachments.join(',')
  }
  emit('submit', data)
}

loadFlow()
</script>

<style scoped>
.apply-form {
  max-width: 800px;
}

.form-tip {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}
</style>
