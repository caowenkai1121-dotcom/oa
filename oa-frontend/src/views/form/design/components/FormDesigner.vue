<template>
  <div class="form-designer">
    <!-- 左侧组件面板 -->
    <div class="component-panel">
      <div class="panel-title">表单组件</div>
      <div class="component-groups">
        <div v-for="group in componentGroups" :key="group.name" class="component-group">
          <div class="group-title">{{ group.name }}</div>
          <div class="component-list">
            <div
              v-for="comp in group.components"
              :key="comp.type"
              class="component-item"
              draggable="true"
              @dragstart="onDragStart($event, comp)"
            >
              <el-icon :size="20"><component :is="comp.icon" /></el-icon>
              <span>{{ comp.label }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 中间设计画布 -->
    <div class="canvas-panel">
      <div class="canvas-header">
        <el-input
          v-model="formName"
          placeholder="请输入表单名称"
          class="form-name-input"
        />
        <div class="canvas-actions">
          <el-button @click="previewForm">预览</el-button>
          <el-button type="primary" @click="saveForm">保存</el-button>
        </div>
      </div>
      <div
        class="canvas-body"
        @dragover.prevent
        @drop="onDrop"
      >
        <div v-if="formComponents.length === 0" class="empty-tip">
          <el-icon :size="48"><DocumentAdd /></el-icon>
          <p>从左侧拖拽组件到此处</p>
        </div>
        <div v-else class="form-container">
          <div
            v-for="(comp, index) in formComponents"
            :key="comp.id"
            class="form-component"
            :class="{ active: selectedComponent === comp.id }"
            @click="selectComponent(comp)"
          >
            <!-- 动态渲染组件预览 -->
            <component
              :is="getComponentPreview(comp.type)"
              :config="comp"
              :preview="true"
            />
            <!-- 组件操作按钮 -->
            <div class="component-actions" v-if="selectedComponent === comp.id">
              <el-button size="small" @click.stop="moveUpComponent(index)" :disabled="index === 0">
                <el-icon><Top /></el-icon>
              </el-button>
              <el-button size="small" @click.stop="moveDownComponent(index)" :disabled="index === formComponents.length - 1">
                <el-icon><Bottom /></el-icon>
              </el-button>
              <el-button size="small" type="danger" @click.stop="removeComponent(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧属性面板 -->
    <div class="property-panel">
      <div class="panel-title">属性配置</div>
      <div v-if="selectedComponent" class="property-content">
        <component
          :is="getPropertyPanel(currentComponent.type)"
          :config="currentComponent"
          @update="updateComponent"
        />
      </div>
      <div v-else class="empty-property">
        <p>请选择组件进行配置</p>
      </div>
    </div>

    <!-- 预览对话框 -->
    <el-dialog v-model="previewVisible" title="表单预览" width="800px" destroy-on-close>
      <FormPreview :components="formComponents" :form-config="formConfig" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, defineAsyncComponent } from 'vue'
import { ElMessage } from 'element-plus'
import {
  DocumentAdd, Top, Bottom, Delete,
  Edit, Document, Calendar, Money,
  Select, Checked, CircleCheck, Picture,
  Upload, Stamp, User, OfficeBuilding,
  Grid
} from '@element-plus/icons-vue'
import FormPreview from './FormPreview.vue'

// 组件分组配置
const componentGroups = [
  {
    name: '基础组件',
    components: [
      { type: 'input', label: '单行文本', icon: 'Edit' },
      { type: 'textarea', label: '多行文本', icon: 'Document' },
      { type: 'number', label: '数字', icon: 'Money' },
      { type: 'money', label: '金额', icon: 'Money' }
    ]
  },
  {
    name: '选择组件',
    components: [
      { type: 'select', label: '下拉选择', icon: 'Select' },
      { type: 'radio', label: '单选框', icon: 'CircleCheck' },
      { type: 'checkbox', label: '多选框', icon: 'Checked' }
    ]
  },
  {
    name: '日期时间',
    components: [
      { type: 'date', label: '日期', icon: 'Calendar' },
      { type: 'dateRange', label: '日期区间', icon: 'Calendar' },
      { type: 'time', label: '时间', icon: 'Calendar' }
    ]
  },
  {
    name: '上传组件',
    components: [
      { type: 'imageUpload', label: '图片上传', icon: 'Picture' },
      { type: 'fileUpload', label: '附件上传', icon: 'Upload' }
    ]
  },
  {
    name: '特殊组件',
    components: [
      { type: 'signature', label: '手写签名', icon: 'Stamp' },
      { type: 'deptSelect', label: '部门选择', icon: 'OfficeBuilding' },
      { type: 'userSelect', label: '人员选择', icon: 'User' },
      { type: 'subForm', label: '子表单', icon: 'Grid' }
    ]
  }
]

// 表单数据
const formName = ref('')
const formComponents = ref([])
const selectedComponent = ref(null)
const previewVisible = ref(false)
const formConfig = ref({})

// 当前选中组件
const currentComponent = computed(() => {
  return formComponents.value.find(c => c.id === selectedComponent.value)
})

// 生成唯一ID
const generateId = () => {
  return 'comp_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)
}

// 拖拽开始
const onDragStart = (event, comp) => {
  event.dataTransfer.setData('componentType', JSON.stringify(comp))
}

// 拖拽放置
const onDrop = (event) => {
  const compData = event.dataTransfer.getData('componentType')
  if (compData) {
    const comp = JSON.parse(compData)
    const newComponent = createComponent(comp.type)
    formComponents.value.push(newComponent)
    selectedComponent.value = newComponent.id
  }
}

// 创建组件
const createComponent = (type) => {
  const base = {
    id: generateId(),
    type,
    label: getDefaultLabel(type),
    fieldName: '',
    placeholder: '',
    required: false,
    readonly: false,
    hidden: false,
    defaultValue: '',
    span: 24,
    props: {}
  }

  // 根据类型添加特定属性
  switch (type) {
    case 'select':
    case 'radio':
    case 'checkbox':
      base.options = [
        { label: '选项1', value: '1' },
        { label: '选项2', value: '2' }
      ]
      break
    case 'number':
      base.min = 0
      base.max = 999999
      base.precision = 0
      break
    case 'money':
      base.precision = 2
      break
    case 'date':
      base.format = 'YYYY-MM-DD'
      break
    case 'subForm':
      base.columns = []
      break
  }

  return base
}

// 获取默认标签
const getDefaultLabel = (type) => {
  const labels = {
    input: '单行文本',
    textarea: '多行文本',
    number: '数字',
    money: '金额',
    select: '下拉选择',
    radio: '单选框',
    checkbox: '多选框',
    date: '日期',
    dateRange: '日期区间',
    time: '时间',
    imageUpload: '图片上传',
    fileUpload: '附件上传',
    signature: '手写签名',
    deptSelect: '部门选择',
    userSelect: '人员选择',
    subForm: '子表单'
  }
  return labels[type] || '未知组件'
}

// 选择组件
const selectComponent = (comp) => {
  selectedComponent.value = comp.id
}

// 更新组件
const updateComponent = (config) => {
  const index = formComponents.value.findIndex(c => c.id === selectedComponent.value)
  if (index !== -1) {
    formComponents.value[index] = { ...formComponents.value[index], ...config }
  }
}

// 移动组件
const moveUpComponent = (index) => {
  if (index > 0) {
    const temp = formComponents.value[index]
    formComponents.value[index] = formComponents.value[index - 1]
    formComponents.value[index - 1] = temp
  }
}

const moveDownComponent = (index) => {
  if (index < formComponents.value.length - 1) {
    const temp = formComponents.value[index]
    formComponents.value[index] = formComponents.value[index + 1]
    formComponents.value[index + 1] = temp
  }
}

// 删除组件
const removeComponent = (index) => {
  formComponents.value.splice(index, 1)
  selectedComponent.value = null
}

// 预览表单
const previewForm = () => {
  previewVisible.value = true
}

// 保存表单
const emit = defineEmits(['save'])
const saveForm = () => {
  if (!formName.value) {
    ElMessage.warning('请输入表单名称')
    return
  }
  if (formComponents.value.length === 0) {
    ElMessage.warning('请添加至少一个组件')
    return
  }

  // 检查必填字段名
  const hasEmptyFieldName = formComponents.value.some(c => !c.fieldName)
  if (hasEmptyFieldName) {
    ElMessage.warning('请为所有组件设置字段名')
    return
  }

  emit('save', {
    formName: formName.value,
    components: formComponents.value,
    formConfig: formConfig.value
  })
}

// 获取组件预览
const previewComponents = {
  input: defineAsyncComponent(() => import('./preview/inputPreview.vue')),
  textarea: defineAsyncComponent(() => import('./preview/textareaPreview.vue')),
  number: defineAsyncComponent(() => import('./preview/numberPreview.vue')),
  money: defineAsyncComponent(() => import('./preview/moneyPreview.vue')),
  select: defineAsyncComponent(() => import('./preview/selectPreview.vue')),
  radio: defineAsyncComponent(() => import('./preview/radioPreview.vue')),
  checkbox: defineAsyncComponent(() => import('./preview/checkboxPreview.vue')),
  date: defineAsyncComponent(() => import('./preview/datePreview.vue')),
  dateRange: defineAsyncComponent(() => import('./preview/dateRangePreview.vue')),
  time: defineAsyncComponent(() => import('./preview/timePreview.vue')),
  imageUpload: defineAsyncComponent(() => import('./preview/imageUploadPreview.vue')),
  fileUpload: defineAsyncComponent(() => import('./preview/fileUploadPreview.vue')),
  signature: defineAsyncComponent(() => import('./preview/signaturePreview.vue')),
  deptSelect: defineAsyncComponent(() => import('./preview/deptSelectPreview.vue')),
  userSelect: defineAsyncComponent(() => import('./preview/userSelectPreview.vue')),
  subForm: defineAsyncComponent(() => import('./preview/subFormPreview.vue'))
}

const getComponentPreview = (type) => {
  return previewComponents[type] || previewComponents.input
}

// 获取属性面板 - 注意：preview和property目录不存在，这些组件需要创建
// 暂时使用简单的属性配置组件
const propertyComponents = {
  input: defineAsyncComponent(() => import('./property/inputProperty.vue')),
  textarea: defineAsyncComponent(() => import('./property/textareaProperty.vue')),
  number: defineAsyncComponent(() => import('./property/numberProperty.vue')),
  money: defineAsyncComponent(() => import('./property/moneyProperty.vue')),
  select: defineAsyncComponent(() => import('./property/selectProperty.vue')),
  radio: defineAsyncComponent(() => import('./property/radioProperty.vue')),
  checkbox: defineAsyncComponent(() => import('./property/checkboxProperty.vue')),
  date: defineAsyncComponent(() => import('./property/dateProperty.vue')),
  dateRange: defineAsyncComponent(() => import('./property/dateProperty.vue')),
  time: defineAsyncComponent(() => import('./property/dateProperty.vue')),
  imageUpload: defineAsyncComponent(() => import('./property/imageUploadProperty.vue')),
  fileUpload: defineAsyncComponent(() => import('./property/fileUploadProperty.vue')),
  signature: defineAsyncComponent(() => import('./property/signatureProperty.vue')),
  deptSelect: defineAsyncComponent(() => import('./property/deptSelectProperty.vue')),
  userSelect: defineAsyncComponent(() => import('./property/userSelectProperty.vue')),
  subForm: defineAsyncComponent(() => import('./property/subFormProperty.vue'))
}

const getPropertyPanel = (type) => {
  return propertyComponents[type] || propertyComponents.input
}

// 加载表单数据（编辑模式）
const loadFormData = (data) => {
  formName.value = data.formName || ''
  formComponents.value = data.components || []
  formConfig.value = data.formConfig || {}
}

// 暴露方法
defineExpose({
  loadFormData
})
</script>

<style scoped>
.form-designer {
  display: flex;
  height: calc(100vh - 120px);
  background: #f5f7fa;
}

.component-panel {
  width: 260px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
}

.panel-title {
  padding: 16px;
  font-weight: 600;
  border-bottom: 1px solid #e4e7ed;
}

.component-groups {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.component-group {
  margin-bottom: 16px;
}

.group-title {
  font-size: 12px;
  color: #909399;
  padding: 8px;
}

.component-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.component-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 8px;
  background: #f5f7fa;
  border-radius: 4px;
  cursor: grab;
  transition: all 0.3s;
}

.component-item:hover {
  background: #e6f0ff;
  color: #409eff;
}

.component-item span {
  font-size: 12px;
  margin-top: 4px;
}

.canvas-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
  margin: 16px;
  border-radius: 4px;
  overflow: hidden;
}

.canvas-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
}

.form-name-input {
  width: 300px;
}

.canvas-body {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
}

.empty-tip {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.form-container {
  min-height: 400px;
  border: 1px dashed #dcdfe6;
  padding: 16px;
}

.form-component {
  position: relative;
  padding: 8px;
  margin-bottom: 8px;
  border: 1px solid transparent;
  border-radius: 4px;
  cursor: pointer;
}

.form-component:hover {
  border-color: #c0c4cc;
}

.form-component.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.component-actions {
  position: absolute;
  top: 0;
  right: 0;
  display: flex;
  gap: 4px;
  transform: translateY(-50%);
}

.property-panel {
  width: 320px;
  background: #fff;
  border-left: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
}

.property-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.empty-property {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
}
</style>
