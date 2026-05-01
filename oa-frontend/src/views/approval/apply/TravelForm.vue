<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="apply-form">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="目的地" prop="destination">
          <el-input v-model="form.destination" placeholder="请输入目的地" />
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
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" placeholder="请选择开始日期" style="width: 100%" />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="form.endDate" type="date" placeholder="请选择结束日期" style="width: 100%" />
        </el-form-item>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="出差天数">
          <el-input-number v-model="form.duration" :min="1" style="width: 100%" />
          <span class="form-tip">天</span>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="费用预算">
          <el-input-number v-model="form.budget" :min="0" :precision="2" style="width: 100%" />
          <span class="form-tip">元</span>
        </el-form-item>
      </el-col>
    </el-row>

    <el-form-item label="出差事由" prop="reason">
      <el-input v-model="form.reason" type="textarea" :rows="4" placeholder="请输入出差事由" />
    </el-form-item>

    <el-form-item label="随行人员">
      <el-select v-model="form.companions" multiple filterable placeholder="选择随行人员" style="width: 100%">
        <el-option v-for="user in userOptions" :key="user.id" :label="user.realName" :value="user.id" />
      </el-select>
    </el-form-item>

    <el-form-item>
      <el-button @click="handleCancel">取消</el-button>
      <el-button @click="handleSubmit(false)">保存草稿</el-button>
      <el-button type="primary" @click="handleSubmit(true)">提交申请</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { getFlowByBusinessType } from '@/api/approval'
import { getUserPage } from '@/api/user'

const emit = defineEmits(['submit', 'cancel'])

const formRef = ref(null)
const userOptions = ref([])

const form = reactive({
  flowId: null,
  destination: '',
  startDate: null,
  endDate: null,
  duration: 1,
  reason: '',
  budget: 0,
  companions: [],
  urgentLevel: 1
})

const rules = {
  destination: [{ required: true, message: '请输入目的地', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  reason: [{ required: true, message: '请输入出差事由', trigger: 'blur' }]
}

// 自动计算天数
watch([() => form.startDate, () => form.endDate], ([start, end]) => {
  if (start && end) {
    const diff = new Date(end) - new Date(start)
    const days = Math.ceil(diff / (1000 * 60 * 60 * 24)) + 1
    form.duration = days > 0 ? days : 1
  }
})

const loadFlow = async () => {
  try {
    const res = await getFlowByBusinessType('TRAVEL')
    form.flowId = res.data?.id
  } catch (e) {
    console.error(e)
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
    title: `出差申请 - ${form.destination}`,
    businessType: 'TRAVEL'
  }
  emit('submit', data)
}

onMounted(() => {
  loadFlow()
  loadUsers()
})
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
