<template>
  <div class="employee-detail">
    <el-tabs v-model="activeTab">
      <!-- 基本信息 -->
      <el-tab-pane label="基本信息" name="basic">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="工号">{{ employee.employeeNo }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ employee.realName }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ employee.gender === 1 ? '男' : (employee.gender === 2 ? '女' : '未知') }}</el-descriptions-item>
          <el-descriptions-item label="出生日期">{{ employee.birthDate }}</el-descriptions-item>
          <el-descriptions-item label="身份证号">{{ employee.idCard }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ employee.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ employee.email }}</el-descriptions-item>
          <el-descriptions-item label="部门">{{ employee.deptName }}</el-descriptions-item>
          <el-descriptions-item label="岗位">{{ employee.positionName }}</el-descriptions-item>
          <el-descriptions-item label="入职日期">{{ employee.entryDate }}</el-descriptions-item>
          <el-descriptions-item label="员工状态">
            <el-tag :type="getStatusType(employee.status)">{{ employee.statusText }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="离职日期">{{ employee.leaveDate }}</el-descriptions-item>
          <el-descriptions-item label="家庭住址" :span="3">{{ employee.address }}</el-descriptions-item>
        </el-descriptions>
      </el-tab-pane>

      <!-- 教育经历 -->
      <el-tab-pane label="教育经历" name="education">
        <div class="tab-header">
          <el-button type="primary" size="small" @click="handleAddEducation">
            <el-icon><Plus /></el-icon>添加
          </el-button>
        </div>
        <el-table :data="educationList" border stripe>
          <el-table-column prop="school" label="学校" min-width="150" />
          <el-table-column prop="major" label="专业" width="120" />
          <el-table-column prop="education" label="学历" width="80" />
          <el-table-column prop="degree" label="学位" width="80" />
          <el-table-column label="时间" width="120">
            <template #default="{ row }">
              {{ row.startDate }} ~ {{ row.endDate || '至今' }}
            </template>
          </el-table-column>
          <el-table-column label="最高学历" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.isHighest" type="success" size="small">是</el-tag>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleEditEducation(row)">编辑</el-button>
              <el-button type="danger" link size="small" @click="handleDeleteEducation(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 工作经历 -->
      <el-tab-pane label="工作经历" name="workHistory">
        <div class="tab-header">
          <el-button type="primary" size="small" @click="handleAddWorkHistory">
            <el-icon><Plus /></el-icon>添加
          </el-button>
        </div>
        <el-table :data="workHistoryList" border stripe>
          <el-table-column prop="company" label="公司" min-width="150" />
          <el-table-column prop="department" label="部门" width="100" />
          <el-table-column prop="position" label="职位" width="100" />
          <el-table-column label="时间" width="120">
            <template #default="{ row }">
              {{ row.startDate }} ~ {{ row.endDate || '至今' }}
            </template>
          </el-table-column>
          <el-table-column prop="workContent" label="工作内容" min-width="200" />
          <el-table-column prop="leaveReason" label="离职原因" width="100" />
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleEditWorkHistory(row)">编辑</el-button>
              <el-button type="danger" link size="small" @click="handleDeleteWorkHistory(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 家庭成员 -->
      <el-tab-pane label="家庭成员" name="family">
        <div class="tab-header">
          <el-button type="primary" size="small" @click="handleAddFamily">
            <el-icon><Plus /></el-icon>添加
          </el-button>
        </div>
        <el-table :data="familyList" border stripe>
          <el-table-column prop="name" label="姓名" width="100" />
          <el-table-column prop="relationship" label="关系" width="80" />
          <el-table-column label="性别" width="60">
            <template #default="{ row }">
              {{ row.gender === 1 ? '男' : (row.gender === 2 ? '女' : '未知') }}
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="电话" width="120" />
          <el-table-column prop="workUnit" label="工作单位" min-width="150" />
          <el-table-column prop="position" label="职位" width="100" />
          <el-table-column label="紧急联系人" width="90">
            <template #default="{ row }">
              <el-tag v-if="row.isEmergency" type="danger" size="small">是</el-tag>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleEditFamily(row)">编辑</el-button>
              <el-button type="danger" link size="small" @click="handleDeleteFamily(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 证件管理 -->
      <el-tab-pane label="证件管理" name="certificate">
        <div class="tab-header">
          <el-button type="primary" size="small" @click="handleAddCertificate">
            <el-icon><Plus /></el-icon>添加
          </el-button>
        </div>
        <el-table :data="certificateList" border stripe>
          <el-table-column prop="certificateType" label="证件类型" width="100" />
          <el-table-column prop="certificateName" label="证件名称" min-width="150" />
          <el-table-column prop="certificateNo" label="证件编号" width="150" />
          <el-table-column prop="issueDate" label="发证日期" width="100" />
          <el-table-column prop="expireDate" label="有效期至" width="100">
            <template #default="{ row }">
              <span :style="{ color: isExpiring(row.expireDate) ? 'red' : '' }">
                {{ row.expireDate || '长期有效' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="issueOrg" label="发证机关" width="150" />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="getCertificateStatusType(row.status)">{{ getCertificateStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleEditCertificate(row)">编辑</el-button>
              <el-button type="danger" link size="small" @click="handleDeleteCertificate(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 银行账户 -->
      <el-tab-pane label="银行账户" name="bank">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="开户银行">{{ employee.bankName }}</el-descriptions-item>
          <el-descriptions-item label="银行账号">{{ employee.bankAccount }}</el-descriptions-item>
        </el-descriptions>
      </el-tab-pane>
    </el-tabs>

    <!-- 教育经历对话框 -->
    <el-dialog v-model="educationDialogVisible" :title="educationForm.id ? '编辑教育经历' : '添加教育经历'" width="500px">
      <el-form ref="educationFormRef" :model="educationForm" :rules="educationRules" label-width="100px">
        <el-form-item label="学校" prop="school">
          <el-input v-model="educationForm.school" placeholder="请输入学校名称" />
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="educationForm.major" placeholder="请输入专业" />
        </el-form-item>
        <el-form-item label="学历" prop="education">
          <el-select v-model="educationForm.education" style="width: 100%">
            <el-option label="高中" value="高中" />
            <el-option label="大专" value="大专" />
            <el-option label="本科" value="本科" />
            <el-option label="硕士" value="硕士" />
            <el-option label="博士" value="博士" />
          </el-select>
        </el-form-item>
        <el-form-item label="学位">
          <el-input v-model="educationForm.degree" placeholder="请输入学位" />
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="educationForm.startDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="educationForm.endDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="证书编号">
          <el-input v-model="educationForm.certificateNo" placeholder="请输入证书编号" />
        </el-form-item>
        <el-form-item label="最高学历">
          <el-switch v-model="educationForm.isHighest" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="educationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEducation">保存</el-button>
      </template>
    </el-dialog>

    <!-- 工作经历对话框 -->
    <el-dialog v-model="workHistoryDialogVisible" :title="workHistoryForm.id ? '编辑工作经历' : '添加工作经历'" width="600px">
      <el-form ref="workHistoryFormRef" :model="workHistoryForm" :rules="workHistoryRules" label-width="100px">
        <el-form-item label="公司" prop="company">
          <el-input v-model="workHistoryForm.company" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="部门">
          <el-input v-model="workHistoryForm.department" placeholder="请输入部门" />
        </el-form-item>
        <el-form-item label="职位">
          <el-input v-model="workHistoryForm.position" placeholder="请输入职位" />
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="workHistoryForm.startDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="workHistoryForm.endDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="工作内容">
          <el-input v-model="workHistoryForm.workContent" type="textarea" rows="3" placeholder="请输入工作内容" />
        </el-form-item>
        <el-form-item label="离职原因">
          <el-input v-model="workHistoryForm.leaveReason" placeholder="请输入离职原因" />
        </el-form-item>
        <el-form-item label="证明人">
          <el-input v-model="workHistoryForm.witness" placeholder="请输入证明人姓名" />
        </el-form-item>
        <el-form-item label="证明人电话">
          <el-input v-model="workHistoryForm.witnessPhone" placeholder="请输入证明人电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="workHistoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveWorkHistory">保存</el-button>
      </template>
    </el-dialog>

    <!-- 家庭成员对话框 -->
    <el-dialog v-model="familyDialogVisible" :title="familyForm.id ? '编辑家庭成员' : '添加家庭成员'" width="500px">
      <el-form ref="familyFormRef" :model="familyForm" :rules="familyRules" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="familyForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="关系" prop="relationship">
          <el-select v-model="familyForm.relationship" style="width: 100%">
            <el-option label="配偶" value="配偶" />
            <el-option label="子女" value="子女" />
            <el-option label="父亲" value="父亲" />
            <el-option label="母亲" value="母亲" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="familyForm.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker v-model="familyForm.birthDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="familyForm.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="工作单位">
          <el-input v-model="familyForm.workUnit" placeholder="请输入工作单位" />
        </el-form-item>
        <el-form-item label="职位">
          <el-input v-model="familyForm.position" placeholder="请输入职位" />
        </el-form-item>
        <el-form-item label="紧急联系人">
          <el-switch v-model="familyForm.isEmergency" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="familyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveFamily">保存</el-button>
      </template>
    </el-dialog>

    <!-- 证件对话框 -->
    <el-dialog v-model="certificateDialogVisible" :title="certificateForm.id ? '编辑证件' : '添加证件'" width="500px">
      <el-form ref="certificateFormRef" :model="certificateForm" :rules="certificateRules" label-width="100px">
        <el-form-item label="证件类型" prop="certificateType">
          <el-select v-model="certificateForm.certificateType" style="width: 100%">
            <el-option label="身份证" value="身份证" />
            <el-option label="护照" value="护照" />
            <el-option label="驾驶证" value="驾驶证" />
            <el-option label="学历证书" value="学历证书" />
            <el-option label="学位证书" value="学位证书" />
            <el-option label="职业资格证书" value="职业资格证书" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="证件名称" prop="certificateName">
          <el-input v-model="certificateForm.certificateName" placeholder="请输入证件名称" />
        </el-form-item>
        <el-form-item label="证件编号">
          <el-input v-model="certificateForm.certificateNo" placeholder="请输入证件编号" />
        </el-form-item>
        <el-form-item label="发证日期">
          <el-date-picker v-model="certificateForm.issueDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="有效期至">
          <el-date-picker v-model="certificateForm.expireDate" type="date" style="width: 100%" placeholder="留空表示长期有效" />
        </el-form-item>
        <el-form-item label="发证机关">
          <el-input v-model="certificateForm.issueOrg" placeholder="请输入发证机关" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="certificateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveCertificate">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getEducationList, createEducation, updateEducation, deleteEducation,
  getWorkHistoryList, createWorkHistory, updateWorkHistory, deleteWorkHistory,
  getFamilyList, createFamily, updateFamily, deleteFamily,
  getCertificateList, createCertificate, updateCertificate, deleteCertificate
} from '@/api/employee'
import { getUserInfo } from '@/api/user'

const props = defineProps({
  userId: {
    type: Number,
    required: true
  }
})

const activeTab = ref('basic')
const employee = ref({})

// 列表数据
const educationList = ref([])
const workHistoryList = ref([])
const familyList = ref([])
const certificateList = ref([])

// 对话框
const educationDialogVisible = ref(false)
const workHistoryDialogVisible = ref(false)
const familyDialogVisible = ref(false)
const certificateDialogVisible = ref(false)

// 表单引用
const educationFormRef = ref(null)
const workHistoryFormRef = ref(null)
const familyFormRef = ref(null)
const certificateFormRef = ref(null)

// 表单数据
const educationForm = reactive({
  id: null,
  userId: props.userId,
  school: '',
  major: '',
  education: '',
  degree: '',
  startDate: null,
  endDate: null,
  certificateNo: '',
  isHighest: 0
})

const workHistoryForm = reactive({
  id: null,
  userId: props.userId,
  company: '',
  department: '',
  position: '',
  startDate: null,
  endDate: null,
  workContent: '',
  leaveReason: '',
  witness: '',
  witnessPhone: ''
})

const familyForm = reactive({
  id: null,
  userId: props.userId,
  name: '',
  relationship: '',
  gender: 1,
  birthDate: null,
  phone: '',
  workUnit: '',
  position: '',
  isEmergency: 0
})

const certificateForm = reactive({
  id: null,
  userId: props.userId,
  certificateType: '',
  certificateName: '',
  certificateNo: '',
  issueDate: null,
  expireDate: null,
  issueOrg: ''
})

// 验证规则
const educationRules = {
  school: [{ required: true, message: '请输入学校名称', trigger: 'blur' }],
  education: [{ required: true, message: '请选择学历', trigger: 'change' }]
}

const workHistoryRules = {
  company: [{ required: true, message: '请输入公司名称', trigger: 'blur' }]
}

const familyRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  relationship: [{ required: true, message: '请选择关系', trigger: 'change' }]
}

const certificateRules = {
  certificateType: [{ required: true, message: '请选择证件类型', trigger: 'change' }],
  certificateName: [{ required: true, message: '请输入证件名称', trigger: 'blur' }]
}

// 工具方法
const getStatusType = (status) => {
  const map = { 1: 'success', 2: 'danger', 3: 'warning' }
  return map[status] || 'info'
}

const isExpiring = (expireDate) => {
  if (!expireDate) return false
  const expire = new Date(expireDate)
  const now = new Date()
  const diff = (expire - now) / (1000 * 60 * 60 * 24)
  return diff <= 30
}

const getCertificateStatusType = (status) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger' }
  return map[status] || 'info'
}

const getCertificateStatusText = (status) => {
  const map = { 1: '有效', 2: '即将过期', 3: '已过期' }
  return map[status] || '未知'
}

// 加载数据
const loadEmployee = async () => {
  try {
    const res = await getUserInfo(props.userId)
    employee.value = res.data || {}
    const statusMap = { 1: '在职', 2: '离职', 3: '休假' }
    employee.value.statusText = statusMap[employee.value.status] || '未知'
  } catch (e) {
    console.error(e)
  }
}

const loadEducationList = async () => {
  try {
    const res = await getEducationList(props.userId)
    educationList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadWorkHistoryList = async () => {
  try {
    const res = await getWorkHistoryList(props.userId)
    workHistoryList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadFamilyList = async () => {
  try {
    const res = await getFamilyList(props.userId)
    familyList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadCertificateList = async () => {
  try {
    const res = await getCertificateList(props.userId)
    certificateList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

// 教育经历操作
const handleAddEducation = () => {
  Object.assign(educationForm, {
    id: null,
    userId: props.userId,
    school: '',
    major: '',
    education: '',
    degree: '',
    startDate: null,
    endDate: null,
    certificateNo: '',
    isHighest: 0
  })
  educationDialogVisible.value = true
}

const handleEditEducation = (row) => {
  Object.assign(educationForm, row)
  educationDialogVisible.value = true
}

const handleDeleteEducation = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此教育经历吗？', '提示', { type: 'warning' })
    await deleteEducation(row.id)
    ElMessage.success('删除成功')
    loadEducationList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSaveEducation = async () => {
  if (!educationFormRef.value) return
  const valid = await educationFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    if (educationForm.id) {
      await updateEducation(educationForm)
    } else {
      await createEducation(educationForm)
    }
    ElMessage.success('保存成功')
    educationDialogVisible.value = false
    loadEducationList()
  } catch (e) {
    console.error(e)
  }
}

// 工作经历操作
const handleAddWorkHistory = () => {
  Object.assign(workHistoryForm, {
    id: null,
    userId: props.userId,
    company: '',
    department: '',
    position: '',
    startDate: null,
    endDate: null,
    workContent: '',
    leaveReason: '',
    witness: '',
    witnessPhone: ''
  })
  workHistoryDialogVisible.value = true
}

const handleEditWorkHistory = (row) => {
  Object.assign(workHistoryForm, row)
  workHistoryDialogVisible.value = true
}

const handleDeleteWorkHistory = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此工作经历吗？', '提示', { type: 'warning' })
    await deleteWorkHistory(row.id)
    ElMessage.success('删除成功')
    loadWorkHistoryList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSaveWorkHistory = async () => {
  if (!workHistoryFormRef.value) return
  const valid = await workHistoryFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    if (workHistoryForm.id) {
      await updateWorkHistory(workHistoryForm)
    } else {
      await createWorkHistory(workHistoryForm)
    }
    ElMessage.success('保存成功')
    workHistoryDialogVisible.value = false
    loadWorkHistoryList()
  } catch (e) {
    console.error(e)
  }
}

// 家庭成员操作
const handleAddFamily = () => {
  Object.assign(familyForm, {
    id: null,
    userId: props.userId,
    name: '',
    relationship: '',
    gender: 1,
    birthDate: null,
    phone: '',
    workUnit: '',
    position: '',
    isEmergency: 0
  })
  familyDialogVisible.value = true
}

const handleEditFamily = (row) => {
  Object.assign(familyForm, row)
  familyDialogVisible.value = true
}

const handleDeleteFamily = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此家庭成员吗？', '提示', { type: 'warning' })
    await deleteFamily(row.id)
    ElMessage.success('删除成功')
    loadFamilyList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSaveFamily = async () => {
  if (!familyFormRef.value) return
  const valid = await familyFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    if (familyForm.id) {
      await updateFamily(familyForm)
    } else {
      await createFamily(familyForm)
    }
    ElMessage.success('保存成功')
    familyDialogVisible.value = false
    loadFamilyList()
  } catch (e) {
    console.error(e)
  }
}

// 证件操作
const handleAddCertificate = () => {
  Object.assign(certificateForm, {
    id: null,
    userId: props.userId,
    certificateType: '',
    certificateName: '',
    certificateNo: '',
    issueDate: null,
    expireDate: null,
    issueOrg: ''
  })
  certificateDialogVisible.value = true
}

const handleEditCertificate = (row) => {
  Object.assign(certificateForm, row)
  certificateDialogVisible.value = true
}

const handleDeleteCertificate = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此证件吗？', '提示', { type: 'warning' })
    await deleteCertificate(row.id)
    ElMessage.success('删除成功')
    loadCertificateList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSaveCertificate = async () => {
  if (!certificateFormRef.value) return
  const valid = await certificateFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    if (certificateForm.id) {
      await updateCertificate(certificateForm)
    } else {
      await createCertificate(certificateForm)
    }
    ElMessage.success('保存成功')
    certificateDialogVisible.value = false
    loadCertificateList()
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadEmployee()
  loadEducationList()
  loadWorkHistoryList()
  loadFamilyList()
  loadCertificateList()
})
</script>

<style scoped>
.employee-detail {
  padding: 0 20px;
}

.tab-header {
  margin-bottom: 15px;
  text-align: right;
}
</style>
