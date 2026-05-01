<template>
  <div class="property-form">
    <el-form :model="localConfig" label-width="80px" size="small">
      <el-form-item label="标签名称">
        <el-input v-model="localConfig.label" @change="handleChange" />
      </el-form-item>
      <el-form-item label="字段名">
        <el-input v-model="localConfig.fieldName" placeholder="请输入字段名" @change="handleChange" />
      </el-form-item>
      <el-form-item label="占位提示">
        <el-input v-model="localConfig.placeholder" @change="handleChange" />
      </el-form-item>
      <el-form-item label="选项配置">
        <div class="options-editor">
          <div v-for="(opt, index) in localConfig.options" :key="index" class="option-item">
            <el-input v-model="opt.label" placeholder="选项名称" size="small" @change="handleChange" />
            <el-input v-model="opt.value" placeholder="选项值" size="small" @change="handleChange" />
            <el-button type="danger" size="small" @click="removeOption(index)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
          <el-button size="small" @click="addOption">添加选项</el-button>
        </div>
      </el-form-item>
      <el-form-item label="是否必填">
        <el-switch v-model="localConfig.required" @change="handleChange" />
      </el-form-item>
      <el-form-item label="是否只读">
        <el-switch v-model="localConfig.readonly" @change="handleChange" />
      </el-form-item>
      <el-form-item label="栅格宽度">
        <el-slider v-model="localConfig.span" :min="6" :max="24" :step="6" show-stops @change="handleChange" />
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Delete } from '@element-plus/icons-vue'

const props = defineProps({
  config: { type: Object, default: () => ({}) }
})

const emit = defineEmits(['update'])
const localConfig = ref({})

watch(() => props.config, (val) => {
  localConfig.value = { ...val }
  if (!localConfig.value.options) {
    localConfig.value.options = []
  }
}, { immediate: true, deep: true })

const handleChange = () => {
  emit('update', { ...localConfig.value })
}

const addOption = () => {
  localConfig.value.options.push({ label: '', value: '' })
  handleChange()
}

const removeOption = (index) => {
  localConfig.value.options.splice(index, 1)
  handleChange()
}
</script>

<style scoped>
.options-editor {
  width: 100%;
}

.option-item {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.option-item .el-input {
  flex: 1;
}
</style>
