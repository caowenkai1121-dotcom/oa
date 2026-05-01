<template>
  <div class="design-page">
    <FormDesigner ref="designerRef" @save="handleSave" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import FormDesigner from './components/FormDesigner.vue'
import { getTemplateDetail, createTemplate, updateTemplate } from '@/api/formTemplate'

const route = useRoute()
const router = useRouter()
const designerRef = ref(null)
const templateId = ref(null)
const templateData = ref(null)

onMounted(async () => {
  templateId.value = route.query.id
  if (templateId.value) {
    // 编辑模式，加载表单数据
    const { data } = await getTemplateDetail(templateId.value)
    templateData.value = data
    if (data && data.formConfig) {
      const formData = JSON.parse(data.formConfig)
      designerRef.value.loadFormData(formData)
    }
  }
})

const handleSave = async (formData) => {
  const submitData = {
    id: templateId.value,
    categoryId: templateData.value?.categoryId,
    formName: formData.formName,
    formConfig: JSON.stringify(formData.components),
    formType: templateData.value?.formType || 1
  }

  if (templateId.value) {
    await updateTemplate(submitData)
    ElMessage.success('保存成功')
  } else {
    // 新建模式，需要先设置分类等基本信息
    ElMessage.info('请先完善表单基本信息')
    router.push({ path: '/form/template' })
  }
}
</script>

<style scoped>
.design-page {
  height: calc(100vh - 100px);
  overflow: hidden;
}
</style>
