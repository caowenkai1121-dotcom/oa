<template>
  <div class="page-container">
    <!-- 标签页 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="我的薪资" name="my" />
      <el-tab-pane label="薪资管理" name="manage" v-if="isAdmin" />
    </el-tabs>

    <!-- 搜索栏 -->
    <div class="table-bar">
      <el-form :inline="true">
        <el-form-item label="年份">
          <el-select v-model="queryParams.year" style="width: 100px;">
            <el-option v-for="y in yearOptions" :key="y" :label="y" :value="y" />
          </el-select>
        </el-form-item>
        <el-form-item label="月份">
          <el-select v-model="queryParams.month" clearable placeholder="全部" style="width: 100px;">
            <el-option v-for="m in 12" :key="m" :label="`${m}月`" :value="m" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="activeTab === 'manage'">
          <el-select v-model="queryParams.userId" clearable filterable placeholder="选择员工" style="width: 150px;">
            <el-option v-for="u in userOptions" :key="u.id" :label="u.realName" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
        </el-form-item>
      </el-form>
      <div v-if="activeTab === 'manage'">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增薪资
        </el-button>
        <el-button type="success" @click="handleBatchPublish">批量发放</el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column v-if="activeTab === 'manage'" prop="userName" label="员工姓名" width="100" />
      <el-table-column v-if="activeTab === 'manage'" prop="deptName" label="部门" width="120" />
      <el-table-column label="月份" width="100">
        <template #default="{ row }">{{ row.year }}年{{ row.month }}月</template>
      </el-table-column>
      <el-table-column prop="baseSalary" label="基本工资" width="100">
        <template #default="{ row }">{{ formatMoney(row.baseSalary) }}</template>
      </el-table-column>
      <el-table-column prop="performanceSalary" label="绩效工资" width="100">
        <template #default="{ row }">{{ formatMoney(row.performanceSalary) }}</template>
      </el-table-column>
      <el-table-column prop="overtimePay" label="加班费" width="100">
        <template #default="{ row }">{{ formatMoney(row.overtimePay) }}</template>
      </el-table-column>
      <el-table-column prop="bonus" label="奖金" width="100">
        <template #default="{ row }">{{ formatMoney(row.bonus) }}</template>
      </el-table-column>
      <el-table-column prop="allowance" label="补贴" width="100">
        <template #default="{ row }">{{ formatMoney(row.allowance) }}</template>
      </el-table-column>
      <el-table-column prop="socialInsurance" label="社保" width="100">
        <template #default="{ row }">
          <span style="color: red;">-{{ formatMoney(row.socialInsurance) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="housingFund" label="公积金" width="100">
        <template #default="{ row }">
          <span style="color: red;">-{{ formatMoney(row.housingFund) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="incomeTax" label="个税" width="100">
        <template #default="{ row }">
          <span style="color: red;">-{{ formatMoney(row.incomeTax) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="actualSalary" label="实发工资" width="120" fixed="right">
        <template #default="{ row }">
          <span style="color: #409eff; font-weight: bold;">{{ formatMoney(row.actualSalary) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="statusText" label="状态" width="80" fixed="right">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'warning'">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="activeTab === 'manage'" label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.status === 0" type="success" link @click="handlePublish(row)">发放</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑薪资' : '新增薪资'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="员工" prop="userId">
              <el-select v-model="form.userId" filterable placeholder="请选择" :disabled="isEdit" style="width: 100%">
                <el-option v-for="u in userOptions" :key="u.id" :label="u.realName" :value="u.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="年份" prop="year">
              <el-select v-model="form.year" :disabled="isEdit" style="width: 100%">
                <el-option v-for="y in yearOptions" :key="y" :label="y" :value="y" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="月份" prop="month">
              <el-select v-model="form.month" :disabled="isEdit" style="width: 100%">
                <el-option v-for="m in 12" :key="m" :label="`${m}月`" :value="m" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">收入项</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="基本工资">
              <el-input-number v-model="form.baseSalary" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="绩效工资">
              <el-input-number v-model="form.performanceSalary" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="加班费">
              <el-input-number v-model="form.overtimePay" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="奖金">
              <el-input-number v-model="form.bonus" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="补贴">
              <el-input-number v-model="form.allowance" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">扣除项</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="社保">
              <el-input-number v-model="form.socialInsurance" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公积金">
              <el-input-number v-model="form.housingFund" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="个税">
              <el-input-number v-model="form.incomeTax" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="其他扣款">
              <el-input-number v-model="form.otherDeduct" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import {
  getMySalary, getSalaryPage, createSalary, updateSalary, deleteSalary, publishSalary, batchPublishSalary
} from '@/api/salary'
import { getUserPage } from '@/api/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const activeTab = ref('my')
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const currentYear = new Date().getFullYear()
const yearOptions = [currentYear, currentYear - 1, currentYear - 2]

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  year: currentYear,
  month: null,
  userId: null
})

const tableData = ref([])
const total = ref(0)
const userOptions = ref([])

const form = reactive({
  id: null,
  userId: null,
  year: currentYear,
  month: new Date().getMonth() + 1,
  baseSalary: 0,
  performanceSalary: 0,
  overtimePay: 0,
  bonus: 0,
  allowance: 0,
  socialInsurance: 0,
  housingFund: 0,
  incomeTax: 0,
  otherDeduct: 0,
  remark: ''
})

const rules = {
  userId: [{ required: true, message: '请选择员工', trigger: 'change' }],
  year: [{ required: true, message: '请选择年份', trigger: 'change' }],
  month: [{ required: true, message: '请选择月份', trigger: 'change' }]
}

const formatMoney = (val) => {
  if (val == null) return '0.00'
  return Number(val).toFixed(2)
}

const getList = async () => {
  loading.value = true
  try {
    let res
    if (activeTab.value === 'my') {
      res = await getMySalary(queryParams)
    } else {
      res = await getSalaryPage(queryParams)
    }
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const loadUsers = async () => {
  try {
    const res = await getUserPage({ pageNum: 1, pageSize: 1000 })
    userOptions.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleTabChange = () => {
  queryParams.pageNum = 1
  getList()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    userId: null,
    year: currentYear,
    month: new Date().getMonth() + 1,
    baseSalary: 0,
    performanceSalary: 0,
    overtimePay: 0,
    bonus: 0,
    allowance: 0,
    socialInsurance: 0,
    housingFund: 0,
    incomeTax: 0,
    otherDeduct: 0,
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    userId: row.userId,
    year: row.year,
    month: row.month,
    baseSalary: row.baseSalary,
    performanceSalary: row.performanceSalary,
    overtimePay: row.overtimePay,
    bonus: row.bonus,
    allowance: row.allowance,
    socialInsurance: row.socialInsurance,
    housingFund: row.housingFund,
    incomeTax: row.incomeTax,
    otherDeduct: row.otherDeduct,
    remark: row.remark
  })
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此薪资记录吗？', '提示', { type: 'warning' })
    await deleteSalary(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm('确定要发放此薪资吗？', '提示', { type: 'warning' })
    await publishSalary(row.id)
    ElMessage.success('发放成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleBatchPublish = async () => {
  if (!queryParams.year || !queryParams.month) {
    ElMessage.warning('请选择年份和月份')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要批量发放${queryParams.year}年${queryParams.month}月的薪资吗？`, '提示', { type: 'warning' })
    await batchPublishSalary(queryParams.year, queryParams.month)
    ElMessage.success('批量发放成功')
    getList()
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
    if (isEdit.value) {
      await updateSalary(form)
    } else {
      await createSalary(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    getList()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getList()
  loadUsers()
})
</script>
