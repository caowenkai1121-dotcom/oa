<template>
  <div class="property-form">
    <el-form :model="localConfig" label-width="80px" size="small">
      <el-form-item label="标签名称">
        <el-input v-model="localConfig.label" @change="handleChange" />
      </el-form-item>
      <el-form-item label="字段名">
        <el-input v-model="localConfig.fieldName" placeholder="请输入字段名" @change="handleChange" />
      </el-form-item>
      <el-form-item label="列配置">
        <div class="columns-editor">
          <div v-for="(col, index) in localConfig.columns" :key="index" class="column-item">
            <el-input v-model="col.label" placeholder="列名" size="small" @change="handleChange" />
            <el-input v-model="col.fieldName" placeholder="字段名" size="small" @change="handleChange" />
            <el-select v-model="col.type" size="small" @change="handleChange">
              <el-option label="文本" value="input" />
              <el-option label="数字" value="number" />
              <el-option label="日期" value="date" />
              <el-option label="选择" value="select" />
            </el-select>
            <el-button type="danger" size="small" @click="removeColumn(index)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
          <el-button size="small" @click="addColumn">添加列</el-button>
        </div>
      </el-form-item>
      <el-form-item label="是否必填">
        <el-switch v-model="localConfig.required" @change="handleChange" />
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Delete } from '@element-plus/icons-vue'

const props = defineProps({ config: { type: Object, default: () => ({}) } })
const emit = defineEmits(['update'])
const localConfig = ref({})

watch(() => props.config, (val) => {
  localConfig.value = { ...val }
  if (!localConfig.value.columns) localConfig.value.columns = []
}, { immediate: true, deep: true })

const handleChange = () => emit('update', { ...localConfig.value })

const addColumn = () => {
  localConfig.value.columns.push({ label: '', fieldName: '', type: 'input' })
  handleChange()
}

const removeColumn = (index) => {
  localConfig.value.columns.splice(index, 1)
  handleChange()
}
</script>

<style scoped>
.columns-editor { width: 100%; }
.column-item { display: flex; gap: 8px; margin-bottom: 8px; }
.column-item .el-input, .column-item .el-select { width: 100px; }
</style>
