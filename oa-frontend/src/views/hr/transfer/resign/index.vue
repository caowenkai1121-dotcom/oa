<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="table-bar">
      <el-form :inline="true">
        <el-form-item label="申请人">
          <el-input v-model="queryParams.keyword" placeholder="姓名/部门" clearable @keyup.enter="getList" />
        </el-form-item>
        <el-form-item label="离职类型">
          <el-select v-model="queryParams.resignType" placeholder="全部" clearable style="width: 140px;">
            <el-option label="主动离职" :value="1" />
            <el-option label="被动离职" :value="2" />
            <el-option label="合同到期" :value="3" />
            <el-option label="试用期不通过" :value="4" />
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
            <el-option label="已离职" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="table-actions">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>申请离职
        </el-button>
        <el-button @click="handleExport" style="margin-left: 10px;">
          <el-icon><Download /></el-icon>导出
        </el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="deptName" label="部门" width="120" />
      <el-table-column prop="positionName" label="岗位" width="100" />
      <el-table-column label="离职类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getResignTypeStyle(row.resignType)">{{ row.resignTypeText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="expectedLeaveDate" label="期望离职日期" width="120">
        <template #default="{ row }">
          {{ formatDate(row.expectedLeaveDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="actualLeaveDate" label="实际离职日期" width="120">
        <template #default="{ row }">
          {{ formatDate(row.actualLeaveDate) }}
        </template>
      </el-table-column>
      <el-table-column label="交接状态" width="90">
        <template #default="{ row }">
          <el-tag :type="getHandoverStatusType(row.handoverStatus)">{{ row.handoverStatusText }}</el-tag>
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

    <!-- 新建/编辑离职申请对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑离职申请' : '申请离职'" width="800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="申请人">
              <el-input :value="userStore.userInfo?.realName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部门">
              <el-input :value="userStore.userInfo?.deptName" disabled />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="岗位">
              <el-input :value="userStore.userInfo?.positionName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职日期">
              <el-input :value="formatDate(userStore.userInfo?.entryDate)" disabled />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="离职类型" prop="resignType">
              <el-select v-model="form.resignType" placeholder="请选择离职类型" style="width: 100%">
                <el-option label="主动离职" :value="1" />
                <el-option label="被动离职" :value="2" />
                <el-option label="合同到期" :value="3" />
                <el-option label="试用期不通过" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望离职日期" prop="expectedLeaveDate">
              <el-date-picker v-model="form.expectedLeaveDate" type="date" placeholder="请选择期望离职日期" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="审批流程">
              <el-select v-model="form.flowId" placeholder="请选择审批流程" style="width: 100%">
                <el-option v-for="item in flowList" :key="item.id" :label="item.flowName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="离职原因" prop="resignReason">
          <el-input v-model="form.resignReason" type="textarea" rows="3" placeholder="请输入离职原因" />
        </el-form-item>
        <el-form-item label="工作交接说明">
          <el-input v-model="form.workHandover" type="textarea" rows="2" placeholder="请输入工作交接说明" />
        </el-form-item>

        <!-- 交接清单 -->
        <el-divider content-position="left">交接清单</el-divider>
        <div v-for="(item, index) in form.handoverItems" :key="index" style="margin-bottom: 10px;">
          <el-row :gutter="10">
            <el-col :span="6">
              <el-select v-model="item.itemType" placeholder="交接类型">
                <el-option label="工作事项" :value="1" />
                <el-option label="文档资料" :value="2" />
                <el-option label="资产设备" :value="3" />
                <el-option label="账号权限" :value="4" />
                <el-option label="钥匙门禁" :value="5" />
                <el-option label="其他" :value="6" />
              </el-select>
            </el-col>
            <el-col :span="6">
              <el-input v-model="item.itemName" placeholder="交接项名称" />
            </el-col>
            <el-col :span="6">
              <el-input v-model="item.itemContent" placeholder="交接内容" />
            </el-col>
            <el-col :span="4">
              <el-select v-model="item.receiverId" placeholder="接收人" clearable filterable>
                <el-option v-for="user in userOptions" :key="user.id" :label="user.realName" :value="user.id" />
              </el-select>
            </el-col>
            <el-col :span="2">
              <el-button type="danger" link @click="form.handoverItems.splice(index, 1)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </el-col>
          </el-row>
        </div>
        <el-button type="primary" link @click="addHandoverItem">
          <el-icon><Plus /></el-icon>添加交接项
        </el-button>

        <el-form-item label="立即提交" style="margin-top: 20px;">
          <el-switch v-model="form.submitNow" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitForm" :loading="loading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="离职申请详情" size="70%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请人">{{ detail.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ detail.deptName }}</el-descriptions-item>
        <el-descriptions-item label="岗位">{{ detail.positionName }}</el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ detail.entryDate }}</el-descriptions-item>
        <el-descriptions-item label="离职类型">
          <el-tag :type="getResignTypeStyle(detail.resignType)">{{ detail.resignTypeText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="期望离职日期">{{ detail.expectedLeaveDate }}</el-descriptions-item>
        <el-descriptions-item label="实际离职日期">{{ detail.actualLeaveDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detail.status)">{{ detail.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="离职原因" :span="2">{{ detail.resignReason }}</el-descriptions-item>
        <el-descriptions-item label="工作交接说明" :span="2">{{ detail.workHandover }}</el-descriptions-item>
      </el-descriptions>

      <!-- 交接清单 -->
      <el-divider content-position="left">交接清单</el-divider>
      <el-table :data="detail.handoverItems" border stripe size="small">
        <el-table-column label="交接类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.itemTypeText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="itemName" label="交接项名称" width="150" />
        <el-table-column prop="itemContent" label="交接内容" min-width="200" />
        <el-table-column prop="receiverName" label="接收人" width="100" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <!-- 领导审批 -->
      <el-divider content-position="left">直属领导审批</el-divider>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="审批人">{{ detail.leaderName }}</el-descriptions-item>
        <el-descriptions-item label="审批时间">{{ detail.leaderTime }}</el-descriptions-item>
        <el-descriptions-item label="意见" :span="2">{{ detail.leaderOpinion }}</el-descriptions-item>
      </el-descriptions>

      <!-- 交接确认 -->
      <el-divider content-position="left">工作交接确认</el-divider>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="交接状态">
          <el-tag :type="getHandoverStatusType(detail.handoverStatus)">{{ detail.handoverStatusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="确认人">{{ detail.handoverConfirmName }}</el-descriptions-item>
        <el-descriptions-item label="确认时间">{{ detail.handoverConfirmTime }}</el-descriptions-item>
      </el-descriptions>

      <!-- 财务确认 -->
      <el-divider content-position="left">财务确认</el-divider>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="确认状态">
          <el-tag :type="detail.financeStatus === 1 ? 'success' : 'info'">{{ detail.financeStatusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="确认人">{{ detail.financeName }}</el-descriptions-item>
        <el-descriptions-item label="确认时间">{{ detail.financeTime }}</el-descriptions-item>
        <el-descriptions-item label="意见" :span="3">{{ detail.financeOpinion }}</el-descriptions-item>
      </el-descriptions>

      <!-- 人事确认 -->
      <el-divider content-position="left">人事确认</el-divider>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="确认人">{{ detail.hrName }}</el-descriptions-item>
        <el-descriptions-item label="确认时间">{{ detail.hrTime }}</el-descriptions-item>
        <el-descriptions-item label="意见" :span="2">{{ detail.hrOpinion }}</el-descriptions-item>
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
import { Plus, Download, Delete } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getResignList, getResignDetail, submitResign, updateResign, deleteResign } from '@/api/hr/transfer'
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
const userOptions = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  resignType: null,
  status: null
})

const tableData = ref([])
const total = ref(0)
const deptOptions = ref([])
const flowList = ref([])
const deptTree = computed(() => buildTree(deptOptions.value))

const form = reactive({
  id: null,
  resignType: null,
  expectedLeaveDate: null,
  resignReason: '',
  workHandover: '',
  flowId: null,
  handoverItems: [],
  submitNow: false
})

const detail = ref({})

const rules = {
  resignType: [{ required: true, message: '请选择离职类型', trigger: 'change' }],
  expectedLeaveDate: [{ required: true, message: '请选择期望离职日期', trigger: 'change' }],
  resignReason: [{ required: true, message: '请输入离职原因', trigger: 'blur' }]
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
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: 'info', 5: 'warning', 6: 'danger' }
  return map[status] || 'info'
}

const getResignTypeStyle = (type) => {
  const map = { 1: '', 2: 'warning', 3: 'info', 4: 'danger' }
  return map[type] || ''
}

const getHandoverStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success' }
  return map[status] || 'info'
}

const addHandoverItem = () => {
  form.handoverItems.push({
    itemType: null,
    itemName: '',
    itemContent: '',
    receiverId: null,
    remark: ''
  })
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getResignList(queryParams)
    // 后端返回 IPage 分页对象，数据在 records 字段
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0

    const statusMap = { 0: '待提交', 1: '审批中', 2: '已通过', 3: '已拒绝', 4: '已撤回', 5: '已退回', 6: '已离职' }
    const typeMap = { 1: '主动离职', 2: '被动离职', 3: '合同到期', 4: '试用期不通过' }
    const handoverMap = { 0: '未开始', 1: '进行中', 2: '已完成' }
    tableData.value.forEach(item => {
      item.statusText = statusMap[item.status] || '未知'
      item.resignTypeText = typeMap[item.resignType] || '未知'
      item.handoverStatusText = handoverMap[item.handoverStatus] || '未知'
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
    const res = await getFlowByBusinessType('HR_RESIGN')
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
  queryParams.resignType = null
  queryParams.status = null
  getList()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    resignType: null,
    expectedLeaveDate: null,
    resignReason: '',
    workHandover: '',
    flowId: flowList.value.length > 0 ? flowList.value[0].id : null,
    handoverItems: [],
    submitNow: false
  })
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  try {
    const res = await getResignDetail(row.id)
    const data = res.data
    Object.assign(form, {
      id: data.id,
      resignType: data.resignType,
      expectedLeaveDate: data.expectedLeaveDate,
      resignReason: data.resignReason,
      workHandover: data.workHandover,
      flowId: data.flowId,
      handoverItems: data.handoverItems || [],
      submitNow: false
    })
    dialogVisible.value = true
  } catch (e) {
    console.error(e)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该离职申请吗？', '提示', { type: 'warning' })
    await deleteResign(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm('确定要提交该离职申请吗？', '提示', { type: 'warning' })
    await updateResign({ id: row.id, submitNow: true })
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
      expectedLeaveDate: form.expectedLeaveDate ? dayjs(form.expectedLeaveDate).format('YYYY-MM-DD') : null
    }

    if (isEdit.value) {
      await updateResign(data)
      ElMessage.success('更新成功')
    } else {
      await submitResign(data)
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
    const res = await getResignDetail(row.id)
    detail.value = res.data || {}
    const statusMap = { 0: '待提交', 1: '审批中', 2: '已通过', 3: '已拒绝', 4: '已撤回', 5: '已退回', 6: '已离职' }
    const typeMap = { 1: '主动离职', 2: '被动离职', 3: '合同到期', 4: '试用期不通过' }
    const handoverMap = { 0: '未开始', 1: '进行中', 2: '已完成' }
    const itemTypeMap = { 1: '工作事项', 2: '文档资料', 3: '资产设备', 4: '账号权限', 5: '钥匙门禁', 6: '其他' }

    detail.value.statusText = statusMap[detail.value.status] || '未知'
    detail.value.resignTypeText = typeMap[detail.value.resignType] || '未知'
    detail.value.handoverStatusText = handoverMap[detail.value.handoverStatus] || '未知'
    detail.value.financeStatusText = detail.value.financeStatus === 1 ? '已确认' : '未确认'

    if (detail.value.handoverItems) {
      detail.value.handoverItems.forEach(item => {
        item.itemTypeText = itemTypeMap[item.itemType] || '未知'
        item.statusText = item.status === 0 ? '待交接' : '已交接'
      })
    }
    detailVisible.value = true
  } catch (e) {
    console.error(e)
  }
}

const handleExport = () => {
  const exportData = tableData.value.map(item => ({
    '申请人': item.applicantName,
    '部门': item.deptName,
    '岗位': item.positionName,
    '离职类型': item.resignTypeText,
    '期望离职日期': item.expectedLeaveDate,
    '实际离职日期': item.actualLeaveDate,
    '交接状态': item.handoverStatusText,
    '状态': item.statusText,
    '创建时间': item.createTime
  }))

  const ws = XLSX.utils.json_to_sheet(exportData)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '离职申请')
  XLSX.writeFile(wb, `离职申请列表_${dayjs().format('YYYYMMDDHHmmss')}.xlsx`)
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
