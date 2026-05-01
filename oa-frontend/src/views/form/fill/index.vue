<template>
  <div class="fill-page">
    <div class="page-header">
      <h3>表单填报</h3>
    </div>

    <!-- 表单选择 -->
    <el-card class="form-select-card" v-if="!selectedForm">
      <template #header>
        <span>选择要填写的表单</span>
      </template>
      <div class="form-list">
        <div v-for="form in formList" :key="form.id" class="form-item" @click="selectForm(form)">
          <el-icon :size="32"><Document /></el-icon>
          <span>{{ form.formName }}</span>
        </div>
      </div>
    </el-card>

    <!-- 表单填写区域 -->
    <el-card v-else class="form-fill-card">
      <template #header>
        <div class="card-header">
          <span>{{ selectedForm.formName }}</span>
          <el-button size="small" @click="selectedForm = null">返回</el-button>
        </div>
      </template>

      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="120px">
        <el-row :gutter="20">
          <el-col v-for="comp in formComponents" :key="comp.id" :span="comp.span || 24">
            <el-form-item :label="comp.label" :prop="comp.fieldName" :required="comp.required">
              <!-- 根据组件类型渲染表单项 -->
              <component
                :is="getComponent(comp.type)"
                v-model="formData[comp.fieldName]"
                :config="comp"
                :placeholder="comp.placeholder"
                :disabled="comp.readonly"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div class="form-actions">
        <el-button @click="saveDraftHandler">保存草稿</el-button>
        <el-button type="primary" @click="submitFormHandler">提交</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document } from '@element-plus/icons-vue'
import { getCanSubmitForms, getTemplateDetail } from '@/api/formTemplate'
import { saveDraft, submitForm as submitFormApi } from '@/api/formInstance'

const formList = ref([])
const selectedForm = ref(null)
const formComponents = ref([])
const formRef = ref(null)
const formData = reactive({})
const formRules = reactive({})

const getComponent = (type) => {
  const componentMap = {
    input: 'el-input',
    textarea: 'el-input',
    number: 'el-input-number',
    money: 'el-input-number',
    select: 'el-select',
    radio: 'el-radio-group',
    checkbox: 'el-checkbox-group',
    date: 'el-date-picker',
    dateRange: 'el-date-picker',
    time: 'el-time-picker',
    imageUpload: 'el-upload',
    fileUpload: 'el-upload'
  }
  return componentMap[type] || 'el-input'
}

const loadFormList = async () => {
  const { data } = await getCanSubmitForms()
  formList.value = data || []
}

const selectForm = async (form) => {
  selectedForm.value = form
  const { data } = await getTemplateDetail(form.id)
  if (data && data.formConfig) {
    formComponents.value = JSON.parse(data.formConfig)
    // 初始化表单数据和校验规则
    formComponents.value.forEach(comp => {
      // 根据组件类型设置默认值
      if (comp.type === 'number' || comp.type === 'money') {
        formData[comp.fieldName] = comp.defaultValue ? Number(comp.defaultValue) : 0
      } else {
        formData[comp.fieldName] = comp.defaultValue || ''
      }
      if (comp.required) {
        formRules[comp.fieldName] = [{ required: true, message: `${comp.label}不能为空`, trigger: 'change' }]
      }
    })
  }
}

const saveDraftHandler = async () => {
  const submitData = {
    templateId: selectedForm.value.id,
    formData: JSON.stringify(formData),
    operateType: 1
  }
  await saveDraft(submitData)
  ElMessage.success('草稿保存成功')
}

const submitFormHandler = async () => {
  await formRef.value.validate()
  await ElMessageBox.confirm('确定要提交该表单吗？', '提示', { type: 'warning' })

  const submitData = {
    templateId: selectedForm.value.id,
    formData: JSON.stringify(formData),
    operateType: 2
  }
  await submitFormApi(submitData)
  ElMessage.success('提交成功')

  // 重置表单
  selectedForm.value = null
  formComponents.value = []
  Object.keys(formData).forEach(key => delete formData[key])
}

onMounted(() => {
  loadFormList()
})
</script>

<style scoped>
.fill-page {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.form-select-card {
  max-width: 800px;
  margin: 0 auto;
}

.form-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 16px;
}

.form-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.form-item:hover {
  border-color: #409eff;
  color: #409eff;
}

.form-item span {
  margin-top: 8px;
}

.form-fill-card {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}
</style>
