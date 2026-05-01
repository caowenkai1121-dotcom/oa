<template>
  <div class="form-preview">
    <el-form :model="formData" label-width="120px">
      <el-row :gutter="20">
        <el-col v-for="comp in components" :key="comp.id" :span="comp.span || 24">
          <el-form-item :label="comp.label" :required="comp.required">
            <component
              :is="getComponent(comp.type)"
              v-model="formData[comp.fieldName]"
              :config="comp"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
  </div>
</template>

<script setup>
import { ref, defineAsyncComponent } from 'vue'

const props = defineProps({
  components: { type: Array, default: () => [] },
  formConfig: { type: Object, default: () => ({}) }
})

const formData = ref({})

const getComponent = (type) => {
  const components = {
    input: 'el-input',
    textarea: 'el-input',
    number: 'el-input-number',
    money: 'el-input-number',
    select: 'el-select',
    radio: 'el-radio-group',
    checkbox: 'el-checkbox-group',
    date: 'el-date-picker',
    dateRange: 'el-date-picker',
    time: 'el-time-picker'
  }
  return components[type] || 'el-input'
}
</script>

<style scoped>
.form-preview {
  padding: 20px;
}
</style>
