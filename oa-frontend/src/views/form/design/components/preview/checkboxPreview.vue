<template>
  <div class="component-preview">
    <div class="preview-label">{{ config.label }}</div>
    <el-checkbox-group v-model="localValue" :disabled="config.readonly">
      <el-checkbox v-for="opt in config.options" :key="opt.value" :label="opt.value">{{ opt.label }}</el-checkbox>
    </el-checkbox-group>
    <span v-if="config.required" class="required-mark">*</span>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  config: { type: Object, default: () => ({}) },
  preview: { type: Boolean, default: false }
})

const localValue = ref([])

watch(() => props.config.defaultValue, (val) => {
  localValue.value = val || []
}, { immediate: true })
</script>

<style scoped>
.component-preview { position: relative; }
.preview-label { font-size: 14px; margin-bottom: 8px; color: #303133; }
.required-mark { position: absolute; left: -10px; top: 0; color: #f56c6c; }
</style>
