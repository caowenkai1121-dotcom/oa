<template>
  <div class="apply-page">
    <!-- 申请类型选择 -->
    <el-card class="type-card">
      <template #header>
        <div class="card-header">
          <span>选择申请类型</span>
        </div>
      </template>
      <div class="type-grid" v-loading="loading">
        <div
          v-for="flow in enabledFlows"
          :key="flow.id"
          class="type-item"
          :class="{ active: currentFlowId === flow.id }"
          @click="selectFlow(flow)"
        >
          <div class="type-icon" :style="{ background: getFlowColor(flow.typeId) }">
            <el-icon :size="32"><component :is="getFlowIcon(flow.typeId)" /></el-icon>
          </div>
          <div class="type-name">{{ flow.flowName }}</div>
          <div class="type-desc">{{ flow.description || '暂无描述' }}</div>
        </div>
      </div>
      <el-empty v-if="enabledFlows.length === 0 && !loading" description="暂无可用的审批流程" />
    </el-card>

    <!-- 申请表单 -->
    <el-card v-if="currentFlowId" class="form-card">
      <template #header>
        <div class="card-header">
          <span>{{ currentFlowName }}申请</span>
        </div>
      </template>

      <!-- 请假申请 -->
      <LeaveForm v-if="currentTypeId === 1" @submit="handleSubmit" @cancel="currentFlowId = null" />
      <!-- 加班申请 -->
      <OvertimeForm v-else-if="currentTypeId === 2" @submit="handleSubmit" @cancel="currentFlowId = null" />
      <!-- 出差申请 -->
      <TravelForm v-else-if="currentTypeId === 3" @submit="handleSubmit" @cancel="currentFlowId = null" />
      <!-- 报销申请 -->
      <ExpenseForm v-else-if="currentTypeId === 4" @submit="handleSubmit" @cancel="currentFlowId = null" />
      <!-- 默认表单 -->
      <GenericForm v-else :flow-id="currentFlowId" :type-id="currentTypeId" @submit="handleSubmit" @cancel="currentFlowId = null" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Calendar, Clock, Location, Money, Document } from '@element-plus/icons-vue'
import LeaveForm from './LeaveForm.vue'
import OvertimeForm from './OvertimeForm.vue'
import TravelForm from './TravelForm.vue'
import ExpenseForm from './ExpenseForm.vue'
import GenericForm from './GenericForm.vue'
import { getFlowList, submitLeave, submitOvertime, submitTravel, submitExpense } from '@/api/approval'

const loading = ref(false)
const enabledFlows = ref([])
const currentFlowId = ref(null)
const currentTypeId = ref(null)

const currentFlowName = computed(() => {
  const flow = enabledFlows.value.find(f => f.id === currentFlowId.value)
  return flow ? flow.flowName : ''
})

// 获取流程颜色
const getFlowColor = (typeId) => {
  const colors = [
    '#409EFF',
    '#E6A23C',
    '#67C23A',
    '#F56C6C',
    '#909399'
  ]
  return colors[(typeId - 1) % colors.length] || colors[0]
}

// 获取流程图标
const getFlowIcon = (typeId) => {
  const icons = [Calendar, Clock, Location, Money, Document]
  return icons[(typeId - 1) % icons.length] || Document
}

// 获取已启用的流程列表
const getEnabledFlows = async () => {
  loading.value = true
  try {
    const res = await getFlowList({ status: 1, pageNum: 1, pageSize: 100 })
    enabledFlows.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const selectFlow = (flow) => {
  currentFlowId.value = flow.id
  currentTypeId.value = flow.typeId
}

const handleSubmit = async (data) => {
  try {
    switch (currentTypeId.value) {
      case 1:
        await submitLeave(data)
        break
      case 2:
        await submitOvertime(data)
        break
      case 3:
        await submitTravel(data)
        break
      case 4:
        await submitExpense(data)
        break
      default:
        // 其他类型使用通用提交
        ElMessage.info('该类型申请正在开发中')
        return
    }
    ElMessage.success('提交成功')
    currentFlowId.value = null
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  getEnabledFlows()
})
</script>

<style scoped>
.apply-page {
  padding: 20px;
}

.type-card {
  margin-bottom: 20px;
}

.card-header {
  font-size: 16px;
  font-weight: 500;
}

.type-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.type-item {
  padding: 20px;
  border: 2px solid #e4e7ed;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
}

.type-item:hover {
  border-color: #409EFF;
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.type-item.active {
  border-color: #409EFF;
  background: #f0f7ff;
}

.type-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 12px;
  color: #fff;
}

.type-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 6px;
}

.type-desc {
  font-size: 12px;
  color: #909399;
}

.form-card {
  max-width: 800px;
  margin: 0 auto;
}

@media (max-width: 1200px) {
  .type-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .type-grid {
    grid-template-columns: 1fr;
  }
}
</style>
