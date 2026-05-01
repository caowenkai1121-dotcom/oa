<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="apply-form">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="加班类型" prop="overtimeType">
          <el-select v-model="form.overtimeType" style="width: 100%">
            <el-option v-for="item in overtimeTypes" :key="item.value" :label="item.label" :value="item.value" />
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
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="请选择开始时间" style="width: 100%" />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="请选择结束时间" style="width: 100%" />
        </el-form-item>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="加班时长">
          <el-input-number v-model="form.duration" :min="0.5" :step="0.5" style="width: 100%" />
          <span class="form-tip">小时</span>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="补偿方式">
          <el-radio-group v-model="form.compensateType">
            <el-radio v-for="item in compensateTypes" :key="item.value" :label="item.value">{{ item.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-col>
    </el-row>

    <el-form-item label="加班原因" prop="reason">
      <el-input v-model="form.reason" type="textarea" :rows="4" placeholder="请输入加班原因" />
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
import { getFlowByBusinessType } from '@/api/approval'
import { useUserStore } from '@/stores/user'

const emit = defineEmits(['submit', 'cancel'])

const userStore = useUserStore()
const formRef = ref(null)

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

// 自动计算时长
watch([() => form.startTime, () => form.endTime], ([start, end]) => {
  if (start && end) {
    const diff = new Date(end) - new Date(start)
    const hours = Math.ceil(diff / (1000 * 60 * 60))
    form.duration = hours > 0 ? hours : 1
  }
})

const loadFlow = async () => {
  try {
    const res = await getFlowByBusinessType('OVERTIME')
    form.flowId = res.data?.id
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
    title: `${overtimeTypes.find(t => t.value === form.overtimeType)?.label || '加班'}申请`,
    businessType: 'OVERTIME'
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
