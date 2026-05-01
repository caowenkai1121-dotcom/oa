<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="table-bar">
      <el-form :inline="true">
        <el-form-item label="申请人">
          <el-input v-model="queryParams.keyword" placeholder="姓名/部门" clearable @keyup.enter="getList" />
        </el-form-item>
        <el-form-item label="调动类型">
          <el-select v-model="queryParams.transferType" placeholder="全部" clearable style="width: 140px;">
            <el-option label="部门调动" :value="1" />
            <el-option label="岗位调动" :value="2" />
            <el-option label="部门+岗位调动" :value="3" />
            <el-option label="晋升" :value="4" />
            <el-option label="降职" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px;">
            <el-option label="待提交" :value="0" />
            <el-option label="审批中" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
            <el-option label="已撤回" :value="4" />
            <el-option label="已退回" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="table-actions">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>申请调动
        </el-button>
        <el-button @click="handleExport" style="margin-left: 10px;">
          <el-icon><Download /></el-icon>导出
        </el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column label="调动类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getTransferTypeStyle(row.transferType)">{{ row.transferTypeText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="originalDeptName" label="原部门" width="120" />
      <el-table-column prop="originalPositionName" label="原岗位" width="100" />
      <el-table-column prop="targetDeptName" label="目标部门" width="120" />
      <el-table-column prop="targetPositionName" label="目标岗位" width="100" />
      <el-table-column prop="effectiveDate" label="生效日期" width="110">
        <template #default="{ row }">
          {{ formatDate(row.effectiveDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="statusText" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
          <el-button v-if="row.status === 0 || row.status === 5" type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.status === 0" type="primary" link @click="handleSubmit(row)">提交</el-button>
          <el-button v-if="row.status === 0" type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next"
      @size-change="getList"
      @current-change="getList"
      style="margin-top: 20px; justify-content: flex-end;"
    />

    <!-- 新建/编辑调动申请对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑调动申请' : '申请调动'" width="800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-divider content-position="left">原岗位信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="申请人">
              <el-input :value="userStore.userInfo?.realName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="调动类型" prop="transferType">
              <el-select v-model="form.transferType" placeholder="请选择调动类型" style="width: 100%">
                <el-option label="部门调动" :value="1" />
                <el-option label="岗位调动" :value="2" />
                <el-option label="部门+岗位调动" :value="3" />
                <el-option label="晋升" :value="4" />
                <el-option label="降职" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="原部门">
              <el-input :value="userStore.userInfo?.deptName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原岗位">
              <el-input :value="userStore.userInfo?.positionName" disabled />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">目标岗位信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="目标部门" prop="targetDeptId">
              <el-cascader
                v-model="form.targetDeptIds"
                :options="deptTree"
                :props="{ checkStrictly: true, value: 'id', label: 'deptName', children: 'children' }"
                placeholder="请选择目标部门"
                style="width: 100%"
                @change="handleTargetDeptChange"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="目标岗位" prop="targetPositionName">
              <el-input v-model="form.targetPositionName" placeholder="请输入目标岗位" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="生效日期" prop="effectiveDate">
              <el-date-picker v-model="form.effectiveDate" type="date" placeholder="请选择生效日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="审批流程">
              <el-select v-model="form.flowId" placeholder="请选择审批流程" style="width: 100%">
                <el-option v-for="item in flowList" :key="item.id" :label="item.flowName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="原薪资">
              <el-input v-model="form.originalSalary" placeholder="请输入原薪资" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="目标薪资">
              <el-input v-model="form.targetSalary" placeholder="请输入目标薪资" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="调动原因" prop="transferReason">
          <el-input v-model="form.transferReason" type="textarea" rows="3" placeholder="请输入调动原因" />
        </el-form-item>
        <el-form-item label="工作交接说明">
          <el-input v-model="form.workHandover" type="textarea" rows="2" placeholder="请输入工作交接说明" />
        </el-form-item>
        <el-form-item label="立即提交">
          <el-switch v-model="form.submitNow" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitForm" :loading="loading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="调动申请详情" size="60%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请人">{{ detail.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="调动类型">
          <el-tag :type="getTransferTypeStyle(detail.transferType)">{{ detail.transferTypeText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="原部门">{{ detail.originalDeptName }}</el-descriptions-item>
        <el-descriptions-item label="原岗位">{{ detail.originalPositionName }}</el-descriptions-item>
        <el-descriptions-item label="目标部门">{{ detail.targetDeptName }}</el-descriptions-item>
        <el-descriptions-item label="目标岗位">{{ detail.targetPositionName }}</el-descriptions-item>
        <el-descriptions-item label="原薪资">{{ detail.originalSalary }}</el-descriptions-item>
        <el-descriptions-item label="目标薪资">{{ detail.targetSalary }}</el-descriptions-item>
        <el-descriptions-item label="生效日期">{{ detail.effectiveDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detail.status)">{{ detail.statusText }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">申请详情</el-divider>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="调动原因">{{ detail.transferReason }}</el-descriptions-item>
        <el-descriptions-item label="工作交接说明">{{ detail.workHandover }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">原部门审批</el-divider>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="审批人">{{ detail.originalDeptLeaderName }}</el-descriptions-item>
        <el-descriptions-item label="意见">{{ detail.originalDeptOpinion }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">目标部门审批</el-divider>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="审批人">{{ detail.targetDeptLeaderName }}</el-descriptions-item>
        <el-descriptions-item label="意见">{{ detail.targetDeptOpinion }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">人事确认</el-divider>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="确认人">{{ detail.hrName }}</el-descriptions-item>
        <el-descriptions-item label="意见">{{ detail.hrOpinion }}</el-descriptions-item>
      </el-descriptions>

      <!-- 审批记录 -->
      <div v-if="detail.recordId" style="margin-top: 20px;">
        <el-divider content-position="left">审批记录</el-divider>
        <approval-timeline :record-id="detail.recordId" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getTransferList, getTransferDetail, submitTransfer, updateTransfer, deleteTransfer } from '@/api/hr/transfer'
import { getDeptList } from '@/api/dept'
import { getFlowByBusinessType } from '@/api/approval'
import ApprovalTimeline from '@/components/approval/ApprovalTimeline.vue'
import { formatDate } from '@/utils/format'
import dayjs from 'dayjs'
import * as XLSX from 'xlsx'

const userStore = useUserStore()
const loading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  transferType: null,
  status: null
})

const tableData = ref([])
const total = ref(0)
const deptOptions = ref([])
const flowList = ref([])
const deptTree = computed(() => buildTree(deptOptions.value))

const form = reactive({
  id: null,
  transferType: null,
  targetDeptId: null,
  targetDeptIds: [],
  targetPositionName: '',
  effectiveDate: null,
  originalSalary: '',
  targetSalary: '',
  transferReason: '',
  workHandover: '',
  flowId: null,
  submitNow: false
})

const detail = ref({})

const rules = {
  transferType: [{ required: true, message: '请选择调动类型', trigger: 'change' }],
  targetDeptId: [{ required: true, message: '请选择目标部门', trigger: 'change' }],
  targetPositionName: [{ required: true, message: '请输入目标岗位', trigger: 'blur' }],
  effectiveDate: [{ required: true, message: '请选择生效日期', trigger: 'change' }],
  transferReason: [{ required: true, message: '请输入调动原因', trigger: 'blur' }]
}

// 构建部门树
const buildTree = (list) => {
  if (!list || list.length === 0) return []
  const map = {}
  const roots = []

  list.forEach(item => {
    map[item.id] = { ...item, children: [] }
  })

  list.forEach(item => {
    const parent = map[item.parentId]
    if (parent && item.id !== item.parentId) {
      parent.children.push(map[item.id])
    } else {
      roots.push(map[item.id])
    }
  })

  return roots
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: 'info', 5: 'warning' }
  return map[status] || 'info'
}

const getTransferTypeStyle = (type) => {
  const map = { 1: '', 2: 'warning', 3: 'info', 4: 'success', 5: 'danger' }
  return map[type] || ''
}

const handleTargetDeptChange = (val) => {
  form.targetDeptId = val && val.length > 0 ? val[val.length - 1] : null
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getTransferList(queryParams)
    // 后端返回 IPage 分页对象，数据在 records 字段
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0

    const statusMap = { 0: '待提交', 1: '审批中', 2: '已通过', 3: '已拒绝', 4: '已撤回', 5: '已退回' }
    const typeMap = { 1: '部门调动', 2: '岗位调动', 3: '部门+岗位调动', 4: '晋升', 5: '降职' }
    tableData.value.forEach(item => {
      item.statusText = statusMap[item.status] || '未知'
      item.transferTypeText = typeMap[item.transferType] || '未知'
    })
  } finally {
    loading.value = false
  }
}

const loadDepts = async () => {
  try {
    const res = await getDeptList()
    deptOptions.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadFlow = async () => {
  try {
    const res = await getFlowByBusinessType('HR_TRANSFER')
    flowList.value = res.data ? [res.data] : []
    if (flowList.value.length > 0) {
      form.flowId = flowList.value[0].id
    }
  } catch (e) {
    console.error(e)
  }
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.transferType = null
  queryParams.status = null
  getList()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    transferType: null,
    targetDeptId: null,
    targetDeptIds: [],
    targetPositionName: '',
    effectiveDate: null,
    originalSalary: '',
    targetSalary: '',
    transferReason: '',
    workHandover: '',
    flowId: flowList.value.length > 0 ? flowList.value[0].id : null,
    submitNow: false
  })
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  try {
    const res = await getTransferDetail(row.id)
    const data = res.data
    const targetDeptIds = data.targetDeptId ? findDeptPath(deptOptions.value, data.targetDeptId) : []
    Object.assign(form, {
      id: data.id,
      transferType: data.transferType,
      targetDeptId: data.targetDeptId,
      targetDeptIds,
      targetPositionName: data.targetPositionName,
      effectiveDate: data.effectiveDate,
      originalSalary: data.originalSalary,
      targetSalary: data.targetSalary,
      transferReason: data.transferReason,
      workHandover: data.workHandover,
      flowId: data.flowId,
      submitNow: false
    })
    dialogVisible.value = true
  } catch (e) {
    console.error(e)
  }
}

const findDeptPath = (list, targetId, path = []) => {
  for (const item of list) {
    const newPath = [...path, item.id]
    if (item.id === targetId) {
      return newPath
    }
    if (item.children && item.children.length > 0) {
      const result = findDeptPath(item.children, targetId, newPath)
      if (result) return result
    }
  }
  return null
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该调动申请吗？', '提示', { type: 'warning' })
    await deleteTransfer(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm('确定要提交该调动申请吗？', '提示', { type: 'warning' })
    await updateTransfer({ id: row.id, submitNow: true })
    ElMessage.success('提交成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmitForm = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = {
      ...form,
      effectiveDate: form.effectiveDate ? dayjs(form.effectiveDate).format('YYYY-MM-DD') : null
    }
    delete data.targetDeptIds

    if (isEdit.value) {
      await updateTransfer(data)
      ElMessage.success('更新成功')
    } else {
      await submitTransfer(data)
      ElMessage.success('申请成功')
    }
    dialogVisible.value = false
    getList()
  } finally {
    loading.value = false
  }
}

const handleDetail = async (row) => {
  try {
    const res = await getTransferDetail(row.id)
    detail.value = res.data || {}
    const statusMap = { 0: '待提交', 1: '审批中', 2: '已通过', 3: '已拒绝', 4: '已撤回', 5: '已退回' }
    const typeMap = { 1: '部门调动', 2: '岗位调动', 3: '部门+岗位调动', 4: '晋升', 5: '降职' }
    detail.value.statusText = statusMap[detail.value.status] || '未知'
    detail.value.transferTypeText = typeMap[detail.value.transferType] || '未知'
    detailVisible.value = true
  } catch (e) {
    console.error(e)
  }
}

const handleExport = () => {
  const exportData = tableData.value.map(item => ({
    '申请人': item.applicantName,
    '调动类型': item.transferTypeText,
    '原部门': item.originalDeptName,
    '原岗位': item.originalPositionName,
    '目标部门': item.targetDeptName,
    '目标岗位': item.targetPositionName,
    '生效日期': item.effectiveDate,
    '状态': item.statusText,
    '创建时间': item.createTime
  }))

  const ws = XLSX.utils.json_to_sheet(exportData)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '调动申请')
  XLSX.writeFile(wb, `调动申请列表_${dayjs().format('YYYYMMDDHHmmss')}.xlsx`)
  ElMessage.success('导出成功')
}

onMounted(() => {
  getList()
  loadDepts()
  loadFlow()
})
</script>

<style scoped>
.table-bar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.table-actions {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

@media (max-width: 1200px) {
  .table-bar {
    flex-direction: column;
  }

  .table-actions {
    margin-top: 10px;
  }
}
</style>
