<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
    <el-form-item label="申请标题" prop="title">
      <el-input v-model="form.title" placeholder="请输入申请标题" />
    </el-form-item>
    <el-form-item label="申请原因" prop="reason">
      <el-input v-model="form.reason" type="textarea" rows="4" placeholder="请输入申请原因" />
    </el-form-item>
    <el-form-item label="附件">
      <el-upload
        v-model:file-list="fileList"
        action="/api/file/upload"
        :headers="{ Authorization: token }"
        :on-success="handleUploadSuccess"
        :on-remove="handleUploadRemove"
      >
        <el-button type="primary">上传附件</el-button>
        <template #tip>
          <div class="el-upload__tip">支持上传图片、文档等文件</div>
        </template>
      </el-upload>
    </el-form-item>
    <el-form-item>
      <el-button type="primary" @click="handleSubmit" :loading="loading">提交申请</el-button>
      <el-button @click="handleCancel">取消</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  flowId: {
    type: Number,
    required: true
  },
  typeId: {
    type: Number,
    required: true
  }
})

const emit = defineEmits(['submit', 'cancel'])

const formRef = ref(null)
const loading = ref(false)
const fileList = ref([])

const form = reactive({
  title: '',
  reason: '',
  attachments: []
})

const rules = {
  title: [{ required: true, message: '请输入申请标题', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入申请原因', trigger: 'blur' }]
}

const token = localStorage.getItem('token') || ''

const handleUploadSuccess = (response, file) => {
  if (response.code === 200) {
    form.attachments.push(response.data)
  }
}

const handleUploadRemove = (file) => {
  const index = form.attachments.findIndex(a => a === file.response?.data)
  if (index > -1) {
    form.attachments.splice(index, 1)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  emit('submit', {
    flowId: props.flowId,
    typeId: props.typeId,
    title: form.title,
    reason: form.reason,
    attachments: form.attachments
  })
}

const handleCancel = () => {
  emit('cancel')
}
</script>

<style scoped>
</style>
