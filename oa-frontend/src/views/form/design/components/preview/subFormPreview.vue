<template>
  <div class="component-preview sub-form">
    <div class="preview-label">
      {{ config.label }}
      <el-button type="primary" size="small" style="float: right">添加行</el-button>
    </div>
    <el-table :data="tableData" border size="small">
      <el-table-column v-for="col in config.columns" :key="col.fieldName" :prop="col.fieldName" :label="col.label" />
      <el-table-column label="操作" width="100">
        <template #default>
          <el-button type="danger" size="small">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <span v-if="config.required" class="required-mark">*</span>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  config: { type: Object, default: () => ({}) },
  preview: { type: Boolean, default: false }
})

const tableData = ref([])
</script>

<style scoped>
.component-preview { position: relative; }
.preview-label { font-size: 14px; margin-bottom: 8px; color: #303133; }
.required-mark { position: absolute; left: -10px; top: 0; color: #f56c6c; }
.sub-form { margin-bottom: 16px; }
</style>
