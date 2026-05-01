<template>
  <div class="page-container">
    <!-- 搜索和操作栏 -->
    <div class="table-bar">
      <el-form :inline="true">
        <el-form-item>
          <el-select v-model="queryParams.businessType" placeholder="类型" clearable style="width: 100px;" @change="getList">
            <el-option label="收入" :value="1" />
            <el-option label="支出" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-input v-model="queryParams.category" placeholder="分类" clearable style="width: 120px;" @change="getList" />
        </el-form-item>
        <el-form-item>
          <el-date-picker v-model="dateRange" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" style="width: 240px;" @change="handleDateChange" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增记录
      </el-button>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card shadow="hover" style="text-align: center;">
          <div style="color: #67c23a; font-size: 28px; font-weight: bold;">¥{{ formatMoney(statistics.totalIncome) }}</div>
          <div style="color: #909399; margin-top: 5px;">总收入</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" style="text-align: center;">
          <div style="color: #f56c6c; font-size: 28px; font-weight: bold;">¥{{ formatMoney(statistics.totalExpense) }}</div>
          <div style="color: #909399; margin-top: 5px;">总支出</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" style="text-align: center;">
          <div :style="{ color: statistics.balance >= 0 ? '#409eff' : '#f56c6c', fontSize: '28px', fontWeight: 'bold' }">
            ¥{{ formatMoney(statistics.balance) }}
          </div>
          <div style="color: #909399; margin-top: 5px;">净收入</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe show-summary :summary-method="getSummaries">
      <el-table-column prop="businessDate" label="日期" width="120" />
      <el-table-column prop="businessTypeText" label="类型" width="80">
        <template #default="{ row }">
          <el-tag :type="row.businessType === 1 ? 'success' : 'danger'" size="small">
            {{ row.businessTypeText }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="summary" label="摘要" min-width="200" />
      <el-table-column prop="amount" label="金额" width="120">
        <template #default="{ row }">
          <span :style="{ color: row.businessType === 1 ? '#67c23a' : '#f56c6c', fontWeight: 'bold' }">
            {{ row.businessType === 1 ? '+' : '-' }}{{ formatMoney(row.amount) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="counterparty" label="对方单位" width="150" />
      <el-table-column prop="refNo" label="关联单号" width="150" />
      <el-table-column prop="createByName" label="录入人" width="100" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑台账' : '新增台账'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="业务日期" prop="businessDate">
              <el-date-picker v-model="form.businessDate" type="date" placeholder="请选择" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="业务类型" prop="businessType">
              <el-select v-model="form.businessType" style="width: 100%">
                <el-option label="收入" :value="1" />
                <el-option label="支出" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类">
              <el-input v-model="form.category" placeholder="如：办公费、差旅费等" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="金额" prop="amount">
              <el-input-number v-model="form.amount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="form.summary" placeholder="请输入摘要说明" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="对方单位">
              <el-input v-model="form.counterparty" placeholder="收款/付款方" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联单号">
              <el-input v-model="form.refNo" placeholder="关联单据号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" rows="2" placeholder="请输入备注" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getLedgerPage, createLedger, updateLedger, deleteLedger, getLedgerStatistics } from '@/api/ledger'
import dayjs from 'dayjs'

const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  businessType: null,
  category: null,
  startDate: null,
  endDate: null
})

const dateRange = ref([])

const tableData = ref([])
const total = ref(0)
const statistics = ref({
  totalIncome: 0,
  totalExpense: 0,
  balance: 0
})

const form = reactive({
  id: null,
  businessDate: null,
  businessType: 1,
  category: '',
  summary: '',
  amount: 0,
  counterparty: '',
  refNo: '',
  remark: ''
})

const rules = {
  businessDate: [{ required: true, message: '请选择业务日期', trigger: 'change' }],
  businessType: [{ required: true, message: '请选择业务类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }]
}

const formatMoney = (val) => {
  if (val == null) return '0.00'
  return Number(val).toFixed(2)
}

const getSummaries = ({ columns, data }) => {
  const sums = []
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计'
      return
    }
    if (column.property === 'amount') {
      const income = data.filter(r => r.businessType === 1).reduce((sum, r) => sum + Number(r.amount), 0)
      const expense = data.filter(r => r.businessType === 2).reduce((sum, r) => sum + Number(r.amount), 0)
      sums[index] = `收入: ${formatMoney(income)} / 支出: ${formatMoney(expense)}`
    } else {
      sums[index] = ''
    }
  })
  return sums
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getLedgerPage(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const getStatistics = async () => {
  try {
    const res = await getLedgerStatistics({
      startDate: queryParams.startDate,
      endDate: queryParams.endDate
    })
    statistics.value = res.data || { totalIncome: 0, totalExpense: 0, balance: 0 }
  } catch (e) {
    console.error(e)
  }
}

const handleDateChange = () => {
  if (dateRange.value && dateRange.value.length === 2) {
    queryParams.startDate = dayjs(dateRange.value[0]).format('YYYY-MM-DD')
    queryParams.endDate = dayjs(dateRange.value[1]).format('YYYY-MM-DD')
  } else {
    queryParams.startDate = null
    queryParams.endDate = null
  }
  getList()
  getStatistics()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    businessDate: new Date(),
    businessType: 1,
    category: '',
    summary: '',
    amount: 0,
    counterparty: '',
    refNo: '',
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    businessDate: row.businessDate,
    businessType: row.businessType,
    category: row.category,
    summary: row.summary,
    amount: row.amount,
    counterparty: row.counterparty,
    refNo: row.refNo,
    remark: row.remark
  })
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此记录吗？', '提示', { type: 'warning' })
    await deleteLedger(row.id)
    ElMessage.success('删除成功')
    getList()
    getStatistics()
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
      businessDate: form.businessDate ? dayjs(form.businessDate).format('YYYY-MM-DD') : null
    }

    if (isEdit.value) {
      await updateLedger(data)
    } else {
      await createLedger(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    getList()
    getStatistics()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getList()
  getStatistics()
})
</script>
