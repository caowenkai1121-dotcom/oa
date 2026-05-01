<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="table-bar">
      <el-form :inline="true">
        <el-form-item label="申请人">
          <el-input v-model="queryParams.keyword" placeholder="姓名/部门" clearable @keyup.enter="getList" />
        </el-form-item>
        <el-form-item label="部门">
          <el-cascader
            v-model="queryParams.deptIds"
            :options="deptTree"
            :props="{ checkStrictly: true, value: 'id', label: 'deptName', children: 'children' }"
            placeholder="全部"
            clearable
            style="width: 200px"
            @change="handleDeptChange"
          />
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
          <el-icon><Plus /></el-icon>申请转正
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
      <el-table-column prop="entryDate" label="入职日期" width="110">
        <template #default="{ row }">
          {{ formatDate(row.entryDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="probationEndDate" label="试用期结束" width="110">
        <template #default="{ row }">
          {{ formatDate(row.probationEndDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="regularDate" label="申请转正日期" width="120">
        <template #default="{ row }">
          {{ formatDate(row.regularDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="leaderScore" label="领导评分" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.leaderScore" :type="getScoreType(row.leaderScore)">{{ row.leaderScore }}分</el-tag>
          <span v-else>-</span>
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

    <!-- 新建/编辑转正申请对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑转正申请' : '申请转正'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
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
            <el-form-item label="入职日期">
              <el-input :value="formatDate(userStore.userInfo?.entryDate)" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="试用期结束日期">
              <el-input :value="formatDate(form.probationEndDate)" disabled />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="申请转正日期" prop="regularDate">
              <el-date-picker v-model="form.regularDate" type="date" placeholder="请选择转正日期" style="width: 100%" />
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
        <el-form-item label="试用期工作总结" prop="workSummary">
          <el-input v-model="form.workSummary" type="textarea" rows="3" placeholder="请输入试用期工作总结" />
        </el-form-item>
        <el-form-item label="工作成果">
          <el-input v-model="form.achievements" type="textarea" rows="3" placeholder="请输入工作成果" />
        </el-form-item>
        <el-form-item label="自我评价">
          <el-input v-model="form.selfEvaluation" type="textarea" rows="2" placeholder="请输入自我评价" />
        </el-form-item>
        <el-form-item label="改进方向">
          <el-input v-model="form.improvements" type="textarea" rows="2" placeholder="请输入改进方向" />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            v-model:file-list="fileList"
            action="#"
            :auto-upload="false"
            :limit="5"
          >
            <el-button type="primary">上传附件</el-button>
          </el-upload>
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
    <el-drawer v-model="detailVisible" title="转正申请详情" size="60%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请人">{{ detail.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ detail.deptName }}</el-descriptions-item>
        <el-descriptions-item label="岗位">{{ detail.positionName }}</el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ detail.entryDate }}</el-descriptions-item>
        <el-descriptions-item label="试用期开始">{{ detail.probationStartDate }}</el-descriptions-item>
        <el-descriptions-item label="试用期结束">{{ detail.probationEndDate }}</el-descriptions-item>
        <el-descriptions-item label="申请转正日期">{{ detail.regularDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detail.status)">{{ detail.statusText }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">申请内容</el-divider>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="试用期工作总结">{{ detail.workSummary }}</el-descriptions-item>
        <el-descriptions-item label="工作成果">{{ detail.achievements }}</el-descriptions-item>
        <el-descriptions-item label="自我评价">{{ detail.selfEvaluation }}</el-descriptions-item>
        <el-descriptions-item label="改进方向">{{ detail.improvements }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">领导评价</el-divider>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="评价人">{{ detail.leaderName }}</el-descriptions-item>
        <el-descriptions-item label="评分">
          <el-tag v-if="detail.leaderScore" :type="getScoreType(detail.leaderScore)">{{ detail.leaderScore }}分</el-tag>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="评价">{{ detail.leaderEvaluation }}</el-descriptions-item>
        <el-descriptions-item label="意见">{{ detail.leaderOpinion }}</el-descriptions-item>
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
import { getRegularList, getRegularDetail, submitRegular, updateRegular, deleteRegular } from '@/api/hr/transfer'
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
const fileList = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  deptId: null,
  deptIds: [],
  status: null
})

const tableData = ref([])
const total = ref(0)
const deptOptions = ref([])
const flowList = ref([])
const deptTree = computed(() => buildTree(deptOptions.value))

const form = reactive({
  id: null,
  regularDate: null,
  workSummary: '',
  achievements: '',
  selfEvaluation: '',
  improvements: '',
  attachment: '',
  flowId: null,
  submitNow: false,
  probationEndDate: null
})

const detail = ref({})

const rules = {
  regularDate: [{ required: true, message: '请选择转正日期', trigger: 'change' }],
  workSummary: [{ required: true, message: '请输入试用期工作总结', trigger: 'blur' }]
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

const getScoreType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 70) return ''
  if (score >= 60) return 'warning'
  return 'danger'
}

const handleDeptChange = (val) => {
  queryParams.deptId = val && val.length > 0 ? val[val.length - 1] : null
}

const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    delete params.deptIds

    const res = await getRegularList(params)
    // 后端返回 IPage 分页对象，数据在 records 字段
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0

    const statusMap = { 0: '待提交', 1: '审批中', 2: '已通过', 3: '已拒绝', 4: '已撤回', 5: '已退回' }
    tableData.value.forEach(item => {
      item.statusText = statusMap[item.status] || '未知'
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
    const res = await getFlowByBusinessType('HR_REGULAR')
    flowList.value = res.data ? [res.data] : []
    if (flowList.value.length > 0) {
      form.flowId = flowList.value[0].id
    }
  } catch (e) {
    console.error(e)
  }
}

// 计算试用期结束日期
const calcProbationEndDate = () => {
  const entryDate = userStore.userInfo?.entryDate
  if (entryDate) {
    const entry = dayjs(entryDate)
    const probationMonths = userStore.userInfo?.probationMonths || 3
    form.probationEndDate = entry.add(probationMonths, 'month').format('YYYY-MM-DD')
  }
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.deptId = null
  queryParams.deptIds = []
  queryParams.status = null
  getList()
}

const handleAdd = () => {
  isEdit.value = false
  calcProbationEndDate()
  Object.assign(form, {
    id: null,
    regularDate: null,
    workSummary: '',
    achievements: '',
    selfEvaluation: '',
    improvements: '',
    attachment: '',
    flowId: flowList.value.length > 0 ? flowList.value[0].id : null,
    submitNow: false
  })
  fileList.value = []
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  try {
    const res = await getRegularDetail(row.id)
    const data = res.data
    Object.assign(form, {
      id: data.id,
      regularDate: data.regularDate,
      workSummary: data.workSummary,
      achievements: data.achievements,
      selfEvaluation: data.selfEvaluation,
      improvements: data.improvements,
      attachment: data.attachment,
      flowId: data.flowId,
      submitNow: false,
      probationEndDate: data.probationEndDate
    })
    dialogVisible.value = true
  } catch (e) {
    console.error(e)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该转正申请吗？', '提示', { type: 'warning' })
    await deleteRegular(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm('确定要提交该转正申请吗？', '提示', { type: 'warning' })
    await updateRegular({ id: row.id, submitNow: true })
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
      regularDate: form.regularDate ? dayjs(form.regularDate).format('YYYY-MM-DD') : null
    }

    if (isEdit.value) {
      await updateRegular(data)
      ElMessage.success('更新成功')
    } else {
      await submitRegular(data)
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
    const res = await getRegularDetail(row.id)
    detail.value = res.data || {}
    const statusMap = { 0: '待提交', 1: '审批中', 2: '已通过', 3: '已拒绝', 4: '已撤回', 5: '已退回' }
    detail.value.statusText = statusMap[detail.value.status] || '未知'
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
    '入职日期': item.entryDate,
    '试用期结束': item.probationEndDate,
    '申请转正日期': item.regularDate,
    '领导评分': item.leaderScore,
    '状态': item.statusText,
    '创建时间': item.createTime
  }))

  const ws = XLSX.utils.json_to_sheet(exportData)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '转正申请')
  XLSX.writeFile(wb, `转正申请列表_${dayjs().format('YYYYMMDDHHmmss')}.xlsx`)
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
