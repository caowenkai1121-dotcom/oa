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
      <el-form-item label="默认值">
        <el-input v-model="localConfig.defaultValue" @change="handleChange" />
      </el-form-item>
      <el-form-item label="是否必填">
        <el-switch v-model="localConfig.required" @change="handleChange" />
      </el-form-item>
      <el-form-item label="是否只读">
        <el-switch v-model="localConfig.readonly" @change="handleChange" />
      </el-form-item>
      <el-form-item label="是否隐藏">
        <el-switch v-model="localConfig.hidden" @change="handleChange" />
      </el-form-item>
      <el-form-item label="最大长度">
        <el-input-number v-model="localConfig.maxLength" :min="0" @change="handleChange" />
      </el-form-item>
      <el-form-item label="校验规则">
        <el-select v-model="localConfig.validation" placeholder="请选择" @change="handleChange">
          <el-option label="无" value="" />
          <el-option label="手机号" value="mobile" />
          <el-option label="邮箱" value="email" />
          <el-option label="身份证号" value="idcard" />
          <el-option label="自定义正则" value="custom" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="localConfig.validation === 'custom'" label="正则表达式">
        <el-input v-model="localConfig.pattern" @change="handleChange" />
      </el-form-item>
      <el-form-item label="栅格宽度">
        <el-slider v-model="localConfig.span" :min="6" :max="24" :step="6" show-stops @change="handleChange" />
        <span class="span-tip">{{ localConfig.span }}/24</span>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  config: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['update'])

const localConfig = ref({})

watch(() => props.config, (val) => {
  localConfig.value = { ...val }
}, { immediate: true, deep: true })

const handleChange = () => {
  emit('update', { ...localConfig.value })
}
</script>

<style scoped>
.property-form {
  padding: 0;
}

.span-tip {
  font-size: 12px;
  color: #909399;
  margin-left: 8px;
}
</style>
