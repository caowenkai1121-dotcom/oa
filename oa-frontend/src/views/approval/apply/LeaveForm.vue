<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="apply-form">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="请假类型" prop="leaveType">
          <el-select v-model="form.leaveType" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in leaveTypes" :key="item.value" :label="item.label" :value="item.value" />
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
        <el-form-item label="开始时间" prop="startDate">
          <el-date-picker v-model="form.startDate" type="datetime" placeholder="请选择开始时间" style="width: 100%" />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="结束时间" prop="endDate">
          <el-date-picker v-model="form.endDate" type="datetime" placeholder="请选择结束时间" style="width: 100%" />
        </el-form-item>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="请假天数">
          <el-input-number v-model="form.duration" :min="0.5" :step="0.5" style="width: 100%" />
        </el-form-item>
      </el-col>
    </el-row>

    <el-form-item label="请假原因" prop="reason">
      <el-input v-model="form.reason" type="textarea" :rows="4" placeholder="请输入请假原因" />
    </el-form-item>

    <el-form-item label="附件">
      <el-upload
        :action="uploadUrl"
        :headers="uploadHeaders"
        :on-success="handleUploadSuccess"
        :file-list="fileList"
        :limit="5"
      >
        <el-button type="primary">上传附件</el-button>
        <template #tip>
          <div class="el-upload__tip">支持上传图片、文档等，最多5个文件</div>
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
import { ref, reactive, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { submitLeave } from '@/api/approval'
import { getFlowByBusinessType } from '@/api/approval'
import { useUserStore } from '@/stores/user'

const emit = defineEmits(['submit', 'cancel'])

const userStore = useUserStore()
const formRef = ref(null)
const fileList = ref([])

const form = reactive({
  flowId: null,
  leaveType: null,
  startDate: null,
  endDate: null,
  duration: 1,
  reason: '',
  urgentLevel: 1,
  attachments: []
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

const uploadUrl = computed(() => '/api/file/upload')
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

// 自动计算时长
watch([() => form.startDate, () => form.endDate], ([start, end]) => {
  if (start && end) {
    const diff = new Date(end) - new Date(start)
    const days = Math.ceil(diff / (1000 * 60 * 60 * 24)) + 1
    form.duration = days > 0 ? days : 1
  }
})

const loadFlow = async () => {
  try {
    const res = await getFlowByBusinessType('LEAVE')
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
    title: `${leaveTypes.find(t => t.value === form.leaveType)?.label || '请假'}申请`,
    businessType: 'LEAVE'
  }
  emit('submit', data)
}

loadFlow()
</script>

<style scoped>
.apply-form {
  max-width: 800px;
}
</style>
