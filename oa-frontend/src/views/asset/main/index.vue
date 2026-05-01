<template>
  <div class="page-container">
    <!-- 搜索和操作栏 -->
    <div class="table-bar">
      <el-form :inline="true">
        <el-form-item>
          <el-input v-model="queryParams.keyword" placeholder="资产编码/名称/品牌/型号" clearable style="width: 200px;" @keyup.enter="getList" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="queryParams.assetType" placeholder="资产类型" clearable style="width: 120px;" @change="getList">
            <el-option label="办公设备" :value="1" />
            <el-option label="办公家具" :value="2" />
            <el-option label="电子设备" :value="3" />
            <el-option label="车辆" :value="4" />
            <el-option label="其他" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 100px;" @change="getList">
            <el-option label="闲置" :value="0" />
            <el-option label="在用" :value="1" />
            <el-option label="维修中" :value="2" />
            <el-option label="报废" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
        </el-form-item>
      </el-form>
      <div>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增
        </el-button>
        <el-button type="success" @click="handleExport">
          <el-icon><Download /></el-icon>导出
        </el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="assetCode" label="资产编码" width="120" />
      <el-table-column prop="assetName" label="资产名称" min-width="150" />
      <el-table-column prop="assetTypeName" label="资产类型" width="100" />
      <el-table-column prop="brand" label="品牌" width="100" />
      <el-table-column prop="model" label="型号" width="120" />
      <el-table-column prop="purchasePrice" label="购置价格" width="100">
        <template #default="{ row }">
          <span v-if="row.purchasePrice">¥{{ row.purchasePrice }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="statusText" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="使用人" width="100" />
      <el-table-column prop="location" label="存放位置" width="150" />
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">查看</el-button>
          <el-button type="warning" link @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.status === 0" type="success" link @click="handleReceive(row)">领用</el-button>
          <el-button v-if="row.status === 1" type="info" link @click="handleReturn(row)">归还</el-button>
          <el-button v-if="row.status !== 3" type="warning" link @click="handleRepair(row)">维修</el-button>
          <el-button v-if="row.status !== 3" type="danger" link @click="handleScrap(row)">报废</el-button>
          <el-button v-if="row.status !== 1" type="danger" link @click="handleDelete(row)">删除</el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑资产' : '新增资产'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="资产编码" prop="assetCode">
              <el-input v-model="form.assetCode" placeholder="请输入资产编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="资产名称" prop="assetName">
              <el-input v-model="form.assetName" placeholder="请输入资产名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="资产类型" prop="assetType">
              <el-select v-model="form.assetType" style="width: 100%">
                <el-option label="办公设备" :value="1" />
                <el-option label="办公家具" :value="2" />
                <el-option label="电子设备" :value="3" />
                <el-option label="车辆" :value="4" />
                <el-option label="其他" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="闲置" :value="0" />
                <el-option label="在用" :value="1" />
                <el-option label="维修中" :value="2" />
                <el-option label="报废" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="品牌">
              <el-input v-model="form.brand" placeholder="请输入品牌" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号">
              <el-input v-model="form.model" placeholder="请输入型号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="规格">
              <el-input v-model="form.specification" placeholder="请输入规格" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位">
              <el-input v-model="form.unit" placeholder="请输入单位" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="购置日期">
              <el-date-picker v-model="form.purchaseDate" type="date" placeholder="请选择" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购置价格">
              <el-input-number v-model="form.purchasePrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商">
              <el-input v-model="form.supplier" placeholder="请输入供应商" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保修期(月)">
              <el-input-number v-model="form.warrantyPeriod" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="使用人">
              <el-input v-model="form.userName" placeholder="请输入使用人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="存放位置">
              <el-input v-model="form.location" placeholder="请输入存放位置" />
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="资产详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="资产编码">{{ currentAsset.assetCode }}</el-descriptions-item>
        <el-descriptions-item label="资产名称">{{ currentAsset.assetName }}</el-descriptions-item>
        <el-descriptions-item label="资产类型">{{ currentAsset.assetTypeName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentAsset.status)">{{ currentAsset.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="品牌">{{ currentAsset.brand || '-' }}</el-descriptions-item>
        <el-descriptions-item label="型号">{{ currentAsset.model || '-' }}</el-descriptions-item>
        <el-descriptions-item label="规格">{{ currentAsset.specification || '-' }}</el-descriptions-item>
        <el-descriptions-item label="单位">{{ currentAsset.unit || '-' }}</el-descriptions-item>
        <el-descriptions-item label="购置日期">{{ currentAsset.purchaseDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="购置价格">
          <span v-if="currentAsset.purchasePrice">¥{{ currentAsset.purchasePrice }}</span>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="供应商">{{ currentAsset.supplier || '-' }}</el-descriptions-item>
        <el-descriptions-item label="保修期">{{ currentAsset.warrantyPeriod ? currentAsset.warrantyPeriod + '个月' : '-' }}</el-descriptions-item>
        <el-descriptions-item label="使用人">{{ currentAsset.userName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="存放位置">{{ currentAsset.location || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentAsset.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 操作对话框 -->
    <el-dialog v-model="operationDialogVisible" :title="operationTitle" width="500px">
      <el-form ref="operationFormRef" :model="operationForm" :rules="operationRules" label-width="100px">
        <el-form-item label="资产信息">
          <span>{{ operationForm.assetCode }} - {{ operationForm.assetName }}</span>
        </el-form-item>
        <el-form-item v-if="operationType === 1" label="领用人" prop="toUserId">
          <el-select v-model="operationForm.toUserId" placeholder="请选择领用人" style="width: 100%">
            <el-option v-for="user in userList" :key="user.id" :label="user.realName" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="operationType === 3" label="维修费用">
          <el-input-number v-model="operationForm.cost" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="原因" prop="reason">
          <el-input v-model="operationForm.reason" type="textarea" rows="3" placeholder="请输入原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="operationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleOperationSubmit" :loading="loading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download } from '@element-plus/icons-vue'
import { getAssetPage, createAsset, updateAsset, deleteAsset, exportAsset, receiveAsset, returnAsset, repairAsset, scrapAsset } from '@/api/asset'
import { getUserList } from '@/api/user'
import dayjs from 'dayjs'

const loading = ref(false)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const operationDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const operationFormRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  assetType: null,
  status: null,
  keyword: ''
})

const tableData = ref([])
const total = ref(0)
const currentAsset = ref({})
const userList = ref([])
const operationType = ref(1)
const operationTitle = ref('')

const form = reactive({
  id: null,
  assetCode: '',
  assetName: '',
  assetType: 1,
  brand: '',
  model: '',
  specification: '',
  unit: '',
  purchaseDate: null,
  purchasePrice: 0,
  supplier: '',
  warrantyPeriod: 0,
  status: 0,
  deptId: null,
  deptName: '',
  userId: null,
  userName: '',
  location: '',
  remark: ''
})

const operationForm = reactive({
  assetId: null,
  assetCode: '',
  assetName: '',
  toUserId: null,
  reason: '',
  cost: 0
})

const rules = {
  assetCode: [{ required: true, message: '请输入资产编码', trigger: 'blur' }],
  assetName: [{ required: true, message: '请输入资产名称', trigger: 'blur' }],
  assetType: [{ required: true, message: '请选择资产类型', trigger: 'change' }]
}

const operationRules = {
  toUserId: [{ required: true, message: '请选择领用人', trigger: 'change' }],
  reason: [{ required: true, message: '请输入原因', trigger: 'blur' }]
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'warning', 3: 'danger' }
  return map[status] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getAssetPage(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const getUserListData = async () => {
  try {
    const res = await getUserList()
    userList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    assetCode: '',
    assetName: '',
    assetType: 1,
    brand: '',
    model: '',
    specification: '',
    unit: '',
    purchaseDate: null,
    purchasePrice: 0,
    supplier: '',
    warrantyPeriod: 0,
    status: 0,
    deptId: null,
    deptName: '',
    userId: null,
    userName: '',
    location: '',
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    assetCode: row.assetCode,
    assetName: row.assetName,
    assetType: row.assetType,
    brand: row.brand,
    model: row.model,
    specification: row.specification,
    unit: row.unit,
    purchaseDate: row.purchaseDate,
    purchasePrice: row.purchasePrice,
    supplier: row.supplier,
    warrantyPeriod: row.warrantyPeriod,
    status: row.status,
    deptId: row.deptId,
    deptName: row.deptName,
    userId: row.userId,
    userName: row.userName,
    location: row.location,
    remark: row.remark
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  currentAsset.value = row
  detailDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此资产吗？', '提示', { type: 'warning' })
    await deleteAsset(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleExport = async () => {
  try {
    const res = await exportAsset(queryParams)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = '资产列表.xlsx'
    link.click()
    URL.revokeObjectURL(link.href)
  } catch (e) {
    console.error(e)
  }
}

const handleReceive = (row) => {
  operationType.value = 1
  operationTitle.value = '资产领用'
  Object.assign(operationForm, {
    assetId: row.id,
    assetCode: row.assetCode,
    assetName: row.assetName,
    toUserId: null,
    reason: ''
  })
  operationDialogVisible.value = true
}

const handleReturn = (row) => {
  operationType.value = 2
  operationTitle.value = '资产归还'
  Object.assign(operationForm, {
    assetId: row.id,
    assetCode: row.assetCode,
    assetName: row.assetName,
    reason: ''
  })
  operationDialogVisible.value = true
}

const handleRepair = (row) => {
  operationType.value = 3
  operationTitle.value = '资产维修'
  Object.assign(operationForm, {
    assetId: row.id,
    assetCode: row.assetCode,
    assetName: row.assetName,
    reason: '',
    cost: 0
  })
  operationDialogVisible.value = true
}

const handleScrap = (row) => {
  operationType.value = 4
  operationTitle.value = '资产报废'
  Object.assign(operationForm, {
    assetId: row.id,
    assetCode: row.assetCode,
    assetName: row.assetName,
    reason: ''
  })
  operationDialogVisible.value = true
}

const handleOperationSubmit = async () => {
  if (!operationFormRef.value) return
  const valid = await operationFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    let api
    switch (operationType.value) {
      case 1:
        api = receiveAsset
        break
      case 2:
        api = returnAsset
        break
      case 3:
        api = repairAsset
        break
      case 4:
        api = scrapAsset
        break
    }
    await api(operationForm)
    ElMessage.success('操作成功')
    operationDialogVisible.value = false
    getList()
  } finally {
    loading.value = false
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
      purchaseDate: form.purchaseDate ? dayjs(form.purchaseDate).format('YYYY-MM-DD') : null
    }

    if (isEdit.value) {
      await updateAsset(data)
    } else {
      await createAsset(data)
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
  getUserListData()
})
</script>
