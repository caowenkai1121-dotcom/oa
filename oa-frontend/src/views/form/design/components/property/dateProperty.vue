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
      <el-form-item label="日期格式">
        <el-select v-model="localConfig.format" @change="handleChange">
          <el-option label="年-月-日" value="YYYY-MM-DD" />
          <el-option label="年/月/日" value="YYYY/MM/DD" />
          <el-option label="年-月-日 时:分" value="YYYY-MM-DD HH:mm" />
        </el-select>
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

const props = defineProps({ config: { type: Object, default: () => ({}) } })
const emit = defineEmits(['update'])
const localConfig = ref({})

watch(() => props.config, (val) => {
  localConfig.value = { ...val }
}, { immediate: true, deep: true })

const handleChange = () => emit('update', { ...localConfig.value })
</script>
