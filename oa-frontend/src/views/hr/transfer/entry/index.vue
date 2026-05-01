<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="table-bar">
      <el-form :inline="true">
        <el-form-item label="申请人">
          <el-input v-model="queryParams.keyword" placeholder="姓名/手机号" clearable @keyup.enter="getList" />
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
          <el-icon><Plus /></el-icon>新建入职
        </el-button>
        <el-button @click="handleExport" style="margin-left: 10px;">
          <el-icon><Download /></el-icon>导出
        </el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column label="性别" width="60">
        <template #default="{ row }">
          {{ row.gender === 1 ? '男' : (row.gender === 2 ? '女' : '未知') }}
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="120" />
      <el-table-column prop="deptName" label="入职部门" width="120" />
      <el-table-column prop="positionName" label="入职岗位" width="100" />
      <el-table-column prop="entryDate" label="入职日期" width="110">
        <template #default="{ row }">
          {{ formatDate(row.entryDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="probationMonths" label="试用期(月)" width="90" />
      <el-table-column prop="education" label="学历" width="80" />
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

    <!-- 新建/编辑入职申请对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑入职申请' : '新建入职申请'" width="800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-divider content-position="left">基本信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="applicantName">
              <el-input v-model="form.applicantName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker v-model="form.birthDate" type="date" placeholder="请选择出生日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身份证号">
              <el-input v-model="form.idCard" placeholder="请输入身份证号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">入职信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入职部门" prop="deptId">
              <el-cascader
                v-model="form.deptIds"
                :options="deptTree"
                :props="{ checkStrictly: true, value: 'id', label: 'deptName', children: 'children' }"
                placeholder="请选择部门"
                style="width: 100%"
                @change="handleFormDeptChange"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职岗位" prop="positionName">
              <el-input v-model="form.positionName" placeholder="请输入岗位" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入职日期" prop="entryDate">
              <el-date-picker v-model="form.entryDate" type="date" placeholder="请选择入职日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="试用期(月)">
              <el-input-number v-model="form.probationMonths" :min="0" :max="12" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="薪资">
              <el-input v-model="form.salary" placeholder="请输入薪资" />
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

        <el-divider content-position="left">学历信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学历">
              <el-select v-model="form.education" placeholder="请选择学历" style="width: 100%">
                <el-option label="高中" value="高中" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毕业院校">
              <el-input v-model="form.school" placeholder="请输入毕业院校" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专业">
              <el-input v-model="form.major" placeholder="请输入专业" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作年限">
              <el-input-number v-model="form.workYears" :min="0" :max="50" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">其他信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="紧急联系人">
              <el-input v-model="form.emergencyContact" placeholder="请输入紧急联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="紧急联系电话">
              <el-input v-model="form.emergencyPhone" placeholder="请输入紧急联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开户银行">
              <el-input v-model="form.bankName" placeholder="请输入开户银行" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="银行账号">
              <el-input v-model="form.bankAccount" placeholder="请输入银行账号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="居住地址">
          <el-input v-model="form.address" placeholder="请输入居住地址" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" rows="2" placeholder="请输入备注" />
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
    <el-drawer v-model="detailVisible" title="入职申请详情" size="60%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请人">{{ detail.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ detail.gender === 1 ? '男' : (detail.gender === 2 ? '女' : '未知') }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ detail.birthDate }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ detail.idCard }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detail.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ detail.email }}</el-descriptions-item>
        <el-descriptions-item label="入职部门">{{ detail.deptName }}</el-descriptions-item>
        <el-descriptions-item label="入职岗位">{{ detail.positionName }}</el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ detail.entryDate }}</el-descriptions-item>
        <el-descriptions-item label="试用期">{{ detail.probationMonths }}个月</el-descriptions-item>
        <el-descriptions-item label="薪资">{{ detail.salary }}</el-descriptions-item>
        <el-descriptions-item label="学历">{{ detail.education }}</el-descriptions-item>
        <el-descriptions-item label="毕业院校">{{ detail.school }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ detail.major }}</el-descriptions-item>
        <el-descriptions-item label="工作年限">{{ detail.workYears }}年</el-descriptions-item>
        <el-descriptions-item label="紧急联系人">{{ detail.emergencyContact }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系电话">{{ detail.emergencyPhone }}</el-descriptions-item>
        <el-descriptions-item label="开户银行">{{ detail.bankName }}</el-descriptions-item>
        <el-descriptions-item label="银行账号">{{ detail.bankAccount }}</el-descriptions-item>
        <el-descriptions-item label="居住地址" :span="2">{{ detail.address }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detail.status)">{{ detail.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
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
import { getEntryList, getEntryDetail, submitEntry, updateEntry, deleteEntry } from '@/api/hr/transfer'
import { getDeptList } from '@/api/dept'
import { getFlowByBusinessType } from '@/api/approval'
import ApprovalTimeline from '@/components/approval/ApprovalTimeline.vue'
import { formatDate } from '@/utils/format'
import dayjs from 'dayjs'
import * as XLSX from 'xlsx'

const loading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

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
  applicantName: '',
  gender: 1,
  birthDate: null,
  idCard: '',
  phone: '',
  email: '',
  deptId: null,
  deptIds: [],
  positionName: '',
  entryDate: null,
  probationMonths: 3,
  salary: '',
  education: '',
  school: '',
  major: '',
  workYears: 0,
  emergencyContact: '',
  emergencyPhone: '',
  address: '',
  bankName: '',
  bankAccount: '',
  remark: '',
  flowId: null,
  submitNow: false
})

const detail = ref({})

const rules = {
  applicantName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  deptId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  positionName: [{ required: true, message: '请输入岗位', trigger: 'blur' }],
  entryDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }]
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

const handleDeptChange = (val) => {
  queryParams.deptId = val && val.length > 0 ? val[val.length - 1] : null
}

const handleFormDeptChange = (val) => {
  form.deptId = val && val.length > 0 ? val[val.length - 1] : null
}

const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    delete params.deptIds

    const res = await getEntryList(params)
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
    const res = await getFlowByBusinessType('HR_ENTRY')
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
  queryParams.deptId = null
  queryParams.deptIds = []
  queryParams.status = null
  getList()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    applicantName: '',
    gender: 1,
    birthDate: null,
    idCard: '',
    phone: '',
    email: '',
    deptId: null,
    deptIds: [],
    positionName: '',
    entryDate: null,
    probationMonths: 3,
    salary: '',
    education: '',
    school: '',
    major: '',
    workYears: 0,
    emergencyContact: '',
    emergencyPhone: '',
    address: '',
    bankName: '',
    bankAccount: '',
    remark: '',
    flowId: flowList.value.length > 0 ? flowList.value[0].id : null,
    submitNow: false
  })
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  try {
    const res = await getEntryDetail(row.id)
    const data = res.data
    const deptIds = data.deptId ? findDeptPath(deptOptions.value, data.deptId) : []
    Object.assign(form, {
      id: data.id,
      applicantName: data.applicantName,
      gender: data.gender || 1,
      birthDate: data.birthDate,
      idCard: data.idCard,
      phone: data.phone,
      email: data.email,
      deptId: data.deptId,
      deptIds,
      positionName: data.positionName,
      entryDate: data.entryDate,
      probationMonths: data.probationMonths || 3,
      salary: data.salary,
      education: data.education,
      school: data.school,
      major: data.major,
      workYears: data.workYears || 0,
      emergencyContact: data.emergencyContact,
      emergencyPhone: data.emergencyPhone,
      address: data.address,
      bankName: data.bankName,
      bankAccount: data.bankAccount,
      remark: data.remark,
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
    await ElMessageBox.confirm('确定要删除该入职申请吗？', '提示', { type: 'warning' })
    await deleteEntry(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm('确定要提交该入职申请吗？', '提示', { type: 'warning' })
    await updateEntry({ id: row.id, submitNow: true })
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
      entryDate: form.entryDate ? dayjs(form.entryDate).format('YYYY-MM-DD') : null,
      birthDate: form.birthDate ? dayjs(form.birthDate).format('YYYY-MM-DD') : null
    }
    delete data.deptIds

    if (isEdit.value) {
      await updateEntry(data)
      ElMessage.success('更新成功')
    } else {
      await submitEntry(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    getList()
  } finally {
    loading.value = false
  }
}

const handleDetail = async (row) => {
  try {
    const res = await getEntryDetail(row.id)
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
    '性别': item.gender === 1 ? '男' : (item.gender === 2 ? '女' : '未知'),
    '手机号': item.phone,
    '入职部门': item.deptName,
    '入职岗位': item.positionName,
    '入职日期': item.entryDate,
    '试用期(月)': item.probationMonths,
    '学历': item.education,
    '状态': item.statusText,
    '创建时间': item.createTime
  }))

  const ws = XLSX.utils.json_to_sheet(exportData)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '入职申请')
  XLSX.writeFile(wb, `入职申请列表_${dayjs().format('YYYYMMDDHHmmss')}.xlsx`)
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
