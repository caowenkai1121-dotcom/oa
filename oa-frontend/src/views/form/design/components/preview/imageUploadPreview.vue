<template>
  <div class="component-preview">
    <div class="preview-label">{{ config.label }}</div>
    <el-upload
      action="#"
      list-type="picture-card"
      :auto-upload="false"
      :disabled="config.readonly"
    >
      <el-icon><Plus /></el-icon>
    </el-upload>
    <span v-if="config.required" class="required-mark">*</span>
  </div>
</template>

<script setup>
import { Plus } from '@element-plus/icons-vue'

const props = defineProps({
  config: { type: Object, default: () => ({}) },
  preview: { type: Boolean, default: false }
})
</script>

<style scoped>
.component-preview { position: relative; }
.preview-label { font-size: 14px; margin-bottom: 8px; color: #303133; }
.required-mark { position: absolute; left: -10px; top: 0; color: #f56c6c; }
</style>
