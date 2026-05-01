<template>
  <div class="component-preview">
    <div class="preview-label">{{ config.label }}</div>
    <div class="signature-box">
      <el-icon :size="24"><Edit /></el-icon>
      <span>点击签名</span>
    </div>
    <span v-if="config.required" class="required-mark">*</span>
  </div>
</template>

<script setup>
import { Edit } from '@element-plus/icons-vue'

const props = defineProps({
  config: { type: Object, default: () => ({}) },
  preview: { type: Boolean, default: false }
})
</script>

<style scoped>
.component-preview { position: relative; }
.preview-label { font-size: 14px; margin-bottom: 8px; color: #303133; }
.signature-box {
  width: 100%;
  height: 120px;
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
}
.required-mark { position: absolute; left: -10px; top: 0; color: #f56c6c; }
</style>
