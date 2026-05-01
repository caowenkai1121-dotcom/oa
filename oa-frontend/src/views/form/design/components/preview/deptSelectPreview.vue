<template>
  <div class="component-preview">
    <div class="preview-label">{{ config.label }}</div>
    <el-tree-select
      v-model="localValue"
      :data="deptTree"
      :placeholder="config.placeholder || '请选择部门'"
      :disabled="config.readonly"
      check-strictly
      style="width: 100%"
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
const deptTree = ref([]) // 实际使用时从API获取

watch(() => props.config.defaultValue, (val) => {
  localValue.value = val || ''
}, { immediate: true })
</script>

<style scoped>
.component-preview { position: relative; }
.preview-label { font-size: 14px; margin-bottom: 8px; color: #303133; }
.required-mark { position: absolute; left: -10px; top: 0; color: #f56c6c; }
</style>
