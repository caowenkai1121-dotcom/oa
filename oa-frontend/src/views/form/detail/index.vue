<template>
  <div class="detail-page">
    <div class="page-header">
      <el-button @click="goBack">返回</el-button>
      <h3>表单详情</h3>
      <div class="header-actions">
        <el-button @click="handlePrint">打印</el-button>
        <el-button type="primary" @click="handleExport" v-if="canExport">导出</el-button>
      </div>
    </div>

    <el-row :gutter="20">
      <!-- 左侧表单内容 -->
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>{{ detail.title }}</span>
              <el-tag :type="getStatusType(detail.status)">{{ getStatusName(detail.status) }}</el-tag>
            </div>
          </template>

          <!-- 基本信息 -->
          <el-descriptions :column="2" border class="basic-info">
            <el-descriptions-item label="表单单号">{{ detail.formNo }}</el-descriptions-item>
            <el-descriptions-item label="申请人">{{ detail.applicantName }}</el-descriptions-item>
            <el-descriptions-item label="所属部门">{{ detail.deptName }}</el-descriptions-item>
            <el-descriptions-item label="申请时间">{{ formatDateTime(detail.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="是否紧急">
              <el-tag :type="detail.isUrgent ? 'danger' : 'info'">
                {{ detail.isUrgent ? '紧急' : '普通' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="当前状态">
              <el-tag :type="getStatusType(detail.status)">{{ getStatusName(detail.status) }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>

          <!-- 表单数据 -->
          <div class="form-data" v-if="formComponents.length > 0">
            <el-divider>表单内容</el-divider>
            <el-form label-width="120px">
              <el-row :gutter="20">
                <el-col v-for="comp in formComponents" :key="comp.id" :span="comp.span || 24">
                  <el-form-item :label="comp.label">
                    <span>{{ getFieldValue(comp) }}</span>
                  </el-form-item>
                </el-col>
              </el-row>
            </el-form>
          </div>

          <!-- 附件 -->
          <div class="attachments" v-if="detail.attachments && detail.attachments.length > 0">
            <el-divider>附件</el-divider>
            <el-table :data="detail.attachments" size="small">
              <el-table-column prop="fileName" label="文件名" />
              <el-table-column prop="fileSize" label="大小" width="120">
                <template #default="{ row }">{{ formatFileSize(row.fileSize) }}</template>
              </el-table-column>
              <el-table-column label="操作" width="120">
                <template #default="{ row }">
                  <el-button size="small" type="primary" link @click="downloadFile(row)">下载</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧审批信息 -->
      <el-col :span="8">
        <!-- 审批进度 -->
        <el-card class="approval-card">
          <template #header>审批进度</template>
          <el-timeline>
            <el-timeline-item
              v-for="(log, index) in detail.logs"
              :key="index"
              :type="getLogType(log.operateType)"
              :timestamp="formatDateTime(log.createTime)"
            >
              <p><strong>{{ log.operatorName }}</strong> {{ log.operateTypeName }}</p>
              <p v-if="log.operateDesc">{{ log.operateDesc }}</p>
            </el-timeline-item>
          </el-timeline>
        </el-card>

        <!-- 操作按钮 -->
        <el-card class="action-card" v-if="canOperate">
          <template #header>操作</template>
          <div class="action-buttons">
            <el-button type="primary" @click="handleWithdraw" v-if="canWithdraw">撤回</el-button>
            <el-button type="primary" @click="handleApprove" v-if="canApprove">审批通过</el-button>
            <el-button type="danger" @click="handleReject" v-if="canApprove">审批拒绝</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getInstanceDetail, withdrawForm } from '@/api/formInstance'
import { formatDateTime } from '@/utils/format'

const route = useRoute()
const router = useRouter()

const detail = ref({
  id: null,
  title: '',
  formNo: '',
  applicantName: '',
  deptName: '',
  status: 0,
  isUrgent: false,
  createTime: '',
  formData: '{}',
  attachments: [],
  logs: []
})

const formComponents = ref([])
const formData = ref({})

const loadDetail = async () => {
  const id = route.query.id
  if (!id) return

  const { data } = await getInstanceDetail(id)
  detail.value = data || {}

  // 解析表单配置和数据
  if (data.formConfig) {
    formComponents.value = JSON.parse(data.formConfig)
  }
  if (data.formData) {
    formData.value = JSON.parse(data.formData)
  }
}

const getFieldValue = (comp) => {
  const value = formData.value[comp.fieldName]
  if (value === null || value === undefined) return '-'

  // 处理不同类型的显示
  if (comp.type === 'select' || comp.type === 'radio') {
    const option = comp.options?.find(o => o.value === value)
    return option?.label || value
  }

  if (comp.type === 'checkbox') {
    if (Array.isArray(value)) {
      return value.map(v => {
        const option = comp.options?.find(o => o.value === v)
        return option?.label || v
      }).join(', ')
    }
    return value
  }

  return value
}

const getStatusType = (status) => {
  return { 0: 'info', 1: 'warning', 2: 'warning', 3: 'success', 4: 'danger', 5: 'info' }[status] || 'info'
}

const getStatusName = (status) => {
  return { 0: '草稿', 1: '待审批', 2: '审批中', 3: '已通过', 4: '已拒绝', 5: '已撤回' }[status] || '未知'
}

const getLogType = (operateType) => {
  return { 1: 'primary', 3: 'success', 4: 'warning', 5: 'success' }[operateType] || 'primary'
}

const formatFileSize = (size) => {
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  return (size / 1024 / 1024).toFixed(2) + ' MB'
}

const canExport = computed(() => [3, 4].includes(detail.value.status))
const canWithdraw = computed(() => [1, 2].includes(detail.value.status))
const canApprove = computed(() => detail.value.status === 1 || detail.value.status === 2)
const canOperate = computed(() => canWithdraw.value || canApprove.value)

const goBack = () => {
  router.back()
}

const handlePrint = () => {
  window.print()
}

const handleExport = () => {
  // TODO: 导出逻辑
  ElMessage.info('导出功能开发中')
}

const handleWithdraw = async () => {
  await ElMessageBox.confirm('确定要撤回该表单吗？', '提示', { type: 'warning' })
  await withdrawForm(detail.value.id)
  ElMessage.success('撤回成功')
  loadDetail()
}

const handleApprove = async () => {
  await ElMessageBox.confirm('确定审批通过吗？', '提示', { type: 'warning' })
  // TODO: 调用审批接口
  ElMessage.success('审批成功')
  loadDetail()
}

const handleReject = async () => {
  const { value } = await ElMessageBox.prompt('请输入拒绝原因', '审批拒绝', {
    inputPattern: /\S+/,
    inputErrorMessage: '请输入拒绝原因'
  })
  // TODO: 调用审批接口
  ElMessage.success('已拒绝')
  loadDetail()
}

const downloadFile = (row) => {
  window.open(row.filePath, '_blank')
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.detail-page {
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.page-header h3 {
  flex: 1;
  margin: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.basic-info {
  margin-bottom: 20px;
}

.approval-card,
.action-card {
  margin-bottom: 20px;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
</style>
