<template>
  <div class="component-preview">
    <div class="preview-label">{{ config.label }}</div>
    <el-input
      v-model="localValue"
      type="textarea"
      :rows="config.rows || 3"
      :placeholder="config.placeholder || '请输入'"
      :disabled="config.readonly"
    />
    <span v-if="config.required" class="required-mark">*</span>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  config: { type: Object, default: () => ({}) },
  preview: { type: Boolean, default: false }
})

const localValue = ref('')

watch(() => props.config.defaultValue, (val) => {
  localValue.value = val || ''
}, { immediate: true })
</script>

<style scoped>
.component-preview { position: relative; }
.preview-label { font-size: 14px; margin-bottom: 8px; color: #303133; }
.required-mark { position: absolute; left: -10px; top: 0; color: #f56c6c; }
</style>
