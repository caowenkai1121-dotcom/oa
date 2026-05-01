<template>
  <div class="component-preview">
    <div class="preview-label">{{ config.label }}</div>
    <el-input-number
      v-model="localValue"
      :placeholder="config.placeholder || '请输入金额'"
      :precision="config.precision || 2"
      :disabled="config.readonly"
      style="width: 100%"
    >
      <template #prefix>¥</template>
    </el-input-number>
    <span v-if="config.required" class="required-mark">*</span>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  config: { type: Object, default: () => ({}) },
  preview: { type: Boolean, default: false }
})

const localValue = ref(0)

watch(() => props.config.defaultValue, (val) => {
  localValue.value = val || 0
}, { immediate: true })
</script>

<style scoped>
.component-preview { position: relative; }
.preview-label { font-size: 14px; margin-bottom: 8px; color: #303133; }
.required-mark { position: absolute; left: -10px; top: 0; color: #f56c6c; }
</style>
