<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="table-bar">
      <el-form :inline="true">
        <el-form-item label="员工姓名">
          <el-input v-model="queryParams.keyword" placeholder="请输入员工姓名/工号" clearable @keyup.enter="getList" />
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
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 100px;">
            <el-option label="在职" :value="1" />
            <el-option label="离职" :value="2" />
            <el-option label="休假" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="入职时间">
          <el-date-picker
            v-model="queryParams.entryDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="table-actions">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新建员工
        </el-button>
        <el-upload
          ref="uploadRef"
          :show-file-list="false"
          :before-upload="handleImport"
          accept=".xlsx,.xls"
          style="display: inline-block; margin-left: 10px;"
        >
          <el-button type="success">
            <el-icon><Upload /></el-icon>导入
          </el-button>
        </el-upload>
        <el-button @click="handleExport" style="margin-left: 10px;">
          <el-icon><Download /></el-icon>导出
        </el-button>
        <el-button @click="handleDownloadTemplate" style="margin-left: 10px;">
          <el-icon><Document /></el-icon>下载模板
        </el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe @sort-change="handleSortChange">
      <el-table-column prop="employeeNo" label="工号" width="100" sortable="custom" />
      <el-table-column prop="realName" label="姓名" width="100">
        <template #default="{ row }">
          <div class="user-info">
            <el-avatar :size="32" :src="row.avatar">
              {{ row.realName?.charAt(0) }}
            </el-avatar>
            <el-link type="primary" @click="handleDetail(row)">{{ row.realName }}</el-link>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="deptName" label="部门" width="120" />
      <el-table-column prop="positionName" label="岗位" width="100" />
      <el-table-column label="性别" width="60">
        <template #default="{ row }">
          {{ row.gender === 1 ? '男' : (row.gender === 2 ? '女' : '未知') }}
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="120" />
      <el-table-column prop="email" label="邮箱" min-width="150" />
      <el-table-column prop="entryDate" label="入职日期" width="120" sortable="custom">
        <template #default="{ row }">
          {{ formatDate(row.entryDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="userTypeName" label="用户类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getUserTypeStyle(row.userType)">{{ row.userTypeName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="statusText" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="primary" link @click="handleDetail(row)">档案</el-button>
          <el-button type="primary" link @click="handleContract(row)">合同</el-button>
          <el-button type="primary" link @click="handleResetPassword(row)">重置密码</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新建/编辑员工对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑员工' : '新建员工'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工号" prop="username">
              <el-input v-model="form.username" placeholder="请输入工号" :disabled="isEdit">
                <template #prepend>EMP</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="realName">
              <el-input v-model="form.realName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="部门" prop="deptId">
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
            <el-form-item label="岗位">
              <el-input v-model="form.positionName" placeholder="请输入岗位" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号">
                <template #prepend>+86</template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职日期">
              <el-date-picker v-model="form.entryDate" type="date" placeholder="请选择入职日期" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="员工状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="在职" :value="1" />
                <el-option label="离职" :value="2" />
                <el-option label="休假" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户类型">
              <el-select v-model="form.userType" style="width: 100%">
                <el-option label="普通员工" :value="1" />
                <el-option label="部门经理" :value="2" />
                <el-option label="管理员" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号">
              <el-input v-model="form.idCard" placeholder="请输入身份证号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker v-model="form.birthDate" type="date" placeholder="请选择出生日期" style="width: 100%" />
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
        <el-form-item label="家庭住址">
          <el-input v-model="form.address" placeholder="请输入家庭住址" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 员工档案详情抽屉 -->
    <el-drawer v-model="detailVisible" title="员工档案详情" size="60%" :destroy-on-close="true">
      <employee-detail v-if="detailVisible" :user-id="currentUserId" />
    </el-drawer>

    <!-- 合同管理对话框 -->
    <el-dialog v-model="contractVisible" title="合同管理" width="900px" :destroy-on-close="true">
      <contract-manage v-if="contractVisible" :user-id="currentUserId" :user-name="currentUserName" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Plus, Upload, Document } from '@element-plus/icons-vue'
import { getUserPage, addUser, updateUser, deleteUser, resetPassword, exportUsers } from '@/api/user'
import { getDeptList } from '@/api/dept'
import EmployeeDetail from './detail.vue'
import ContractManage from '../contract/index.vue'
import { formatDate } from '@/utils/format'
import dayjs from 'dayjs'
import * as XLSX from 'xlsx'

const loading = ref(false)
const detailVisible = ref(false)
const contractVisible = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentUserId = ref(null)
const currentUserName = ref('')
const formRef = ref(null)
const uploadRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  deptId: null,
  deptIds: [],
  status: null,
  entryDateRange: null
})

const tableData = ref([])
const total = ref(0)
const deptOptions = ref([])
const deptTree = computed(() => buildTree(deptOptions.value))

const form = reactive({
  id: null,
  username: '',
  realName: '',
  deptId: null,
  deptIds: [],
  positionName: '',
  gender: 1,
  phone: '',
  email: '',
  entryDate: null,
  status: 1,
  userType: 1,
  idCard: '',
  birthDate: null,
  bankName: '',
  bankAccount: '',
  address: '',
  remark: ''
})

const rules = {
  username: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  deptId: [{ required: true, message: '请选择部门', trigger: 'change' }]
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

// 获取用户类型样式
const getUserTypeStyle = (type) => {
  const map = { 1: '', 2: 'warning', 3: 'danger' }
  return map[type] || ''
}

const getStatusType = (status) => {
  const map = { 1: 'success', 2: 'danger', 3: 'warning' }
  return map[status] || 'info'
}

const handleDeptChange = (val) => {
  queryParams.deptId = val && val.length > 0 ? val[val.length - 1] : null
}

const handleFormDeptChange = (val) => {
  form.deptId = val && val.length > 0 ? val[val.length - 1] : null
}

const handleSortChange = ({ prop, order }) => {
  // 排序处理
  getList()
}

const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.entryDateRange && params.entryDateRange.length === 2) {
      params.entryStartDate = params.entryDateRange[0]
      params.entryEndDate = params.entryDateRange[1]
      delete params.entryDateRange
    }
    delete params.deptIds

    const res = await getUserPage(params)
    tableData.value = res.data || []
    total.value = res.total || 0

    // 设置状态和类型文本
    const statusMap = { 1: '在职', 2: '离职', 3: '休假' }
    const userTypeMap = { 1: '普通员工', 2: '部门经理', 3: '管理员' }
    tableData.value.forEach(item => {
      item.statusText = statusMap[item.status] || '未知'
      item.userTypeName = userTypeMap[item.userType] || '未知'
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

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.deptId = null
  queryParams.deptIds = []
  queryParams.status = null
  queryParams.entryDateRange = null
  getList()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    username: '',
    realName: '',
    deptId: null,
    deptIds: [],
    positionName: '',
    gender: 1,
    phone: '',
    email: '',
    entryDate: null,
    status: 1,
    userType: 1,
    idCard: '',
    birthDate: null,
    bankName: '',
    bankAccount: '',
    address: '',
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  const deptIds = row.deptId ? findDeptPath(deptOptions.value, row.deptId) : []
  Object.assign(form, {
    id: row.id,
    username: row.username,
    realName: row.realName,
    deptId: row.deptId,
    deptIds,
    positionName: row.positionName,
    gender: row.gender || 1,
    phone: row.phone,
    email: row.email,
    entryDate: row.entryDate,
    status: row.status || 1,
    userType: row.userType || 1,
    idCard: row.idCard,
    birthDate: row.birthDate,
    bankName: row.bankName,
    bankAccount: row.bankAccount,
    address: row.address,
    remark: row.remark
  })
  dialogVisible.value = true
}

// 查找部门路径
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
    await ElMessageBox.confirm('确定要删除该员工吗？', '提示', { type: 'warning' })
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleResetPassword = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要重置员工"${row.realName}"的密码为123456吗？`, '提示', { type: 'warning' })
    await resetPassword(row.id)
    ElMessage.success('密码已重置为123456')
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = {
      ...form,
      username: form.username.startsWith('EMP') ? form.username : `EMP${form.username}`,
      entryDate: form.entryDate ? dayjs(form.entryDate).format('YYYY-MM-DD') : null,
      birthDate: form.birthDate ? dayjs(form.birthDate).format('YYYY-MM-DD') : null
    }
    delete data.deptIds

    if (isEdit.value) {
      await updateUser(data)
      ElMessage.success('更新成功')
    } else {
      await addUser(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    getList()
  } finally {
    loading.value = false
  }
}

const handleDetail = (row) => {
  currentUserId.value = row.id
  detailVisible.value = true
}

const handleContract = (row) => {
  currentUserId.value = row.id
  currentUserName.value = row.realName
  contractVisible.value = true
}

// 导出员工
const handleExport = async () => {
  try {
    ElMessage.info('正在导出，请稍候...')

    // 准备导出数据
    const exportData = tableData.value.map(item => ({
      '工号': item.username,
      '姓名': item.realName,
      '部门': item.deptName,
      '岗位': item.positionName,
      '性别': item.gender === 1 ? '男' : (item.gender === 2 ? '女' : '未知'),
      '手机号': item.phone,
      '邮箱': item.email,
      '入职日期': item.entryDate,
      '状态': item.statusText,
      '用户类型': item.userTypeName
    }))

    // 创建工作簿
    const ws = XLSX.utils.json_to_sheet(exportData)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '员工列表')

    // 导出文件
    const fileName = `员工列表_${dayjs().format('YYYYMMDDHHmmss')}.xlsx`
    XLSX.writeFile(wb, fileName)

    ElMessage.success('导出成功')
  } catch (e) {
    console.error(e)
    ElMessage.error('导出失败')
  }
}

// 下载导入模板
const handleDownloadTemplate = () => {
  const templateData = [
    {
      '工号': 'EMP001',
      '姓名': '张三',
      '部门': '技术部',
      '岗位': '软件工程师',
      '性别': '男',
      '手机号': '13800138000',
      '邮箱': 'zhangsan@example.com',
      '入职日期': '2024-01-01',
      '用户类型': '普通员工',
      '身份证号': '',
      '开户银行': '',
      '银行账号': '',
      '家庭住址': ''
    }
  ]

  const ws = XLSX.utils.json_to_sheet(templateData)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '员工导入模板')
  XLSX.writeFile(wb, '员工导入模板.xlsx')
  ElMessage.success('模板下载成功')
}

// 导入员工
const handleImport = async (file) => {
  try {
    const data = await file.arrayBuffer()
    const workbook = XLSX.read(data)
    const worksheet = workbook.Sheets[workbook.SheetNames[0]]
    const jsonData = XLSX.utils.sheet_to_json(worksheet)

    if (jsonData.length === 0) {
      ElMessage.warning('Excel文件中没有数据')
      return false
    }

    // 处理导入数据
    let successCount = 0
    let failCount = 0

    for (const row of jsonData) {
      try {
        const dept = deptOptions.value.find(d => d.deptName === row['部门'])
        const userData = {
          username: row['工号'],
          realName: row['姓名'],
          deptId: dept?.id,
          positionName: row['岗位'],
          gender: row['性别'] === '男' ? 1 : (row['性别'] === '女' ? 2 : 0),
          phone: row['手机号'],
          email: row['邮箱'],
          entryDate: row['入职日期'],
          userType: row['用户类型'] === '管理员' ? 3 : (row['用户类型'] === '部门经理' ? 2 : 1),
          status: 1,
          idCard: row['身份证号'],
          bankName: row['开户银行'],
          bankAccount: row['银行账号'],
          address: row['家庭住址']
        }
        await addUser(userData)
        successCount++
      } catch (e) {
        failCount++
        console.error(`导入失败: ${row['姓名']}`, e)
      }
    }

    ElMessage.success(`导入完成：成功 ${successCount} 条，失败 ${failCount} 条`)
    getList()
  } catch (e) {
    console.error(e)
    ElMessage.error('导入失败，请检查文件格式')
  }

  return false // 阻止默认上传行为
}

onMounted(() => {
  getList()
  loadDepts()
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

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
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
