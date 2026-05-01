<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams" ref="queryFormRef">
        <el-form-item label="发票号码">
          <el-input v-model="queryParams.invoiceNo" placeholder="请输入发票号码" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="发票代码">
          <el-input v-model="queryParams.invoiceCode" placeholder="请输入发票代码" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="发票类型">
          <el-select v-model="queryParams.invoiceType" placeholder="全部" clearable style="width: 150px">
            <el-option label="增值税专用发票" :value="1" />
            <el-option label="增值税普通发票" :value="2" />
            <el-option label="电子发票" :value="3" />
            <el-option label="机动车发票" :value="4" />
            <el-option label="火车票" :value="5" />
            <el-option label="出租车票" :value="6" />
            <el-option label="定额发票" :value="7" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="待审核" :value="0" />
            <el-option label="已审核" :value="1" />
            <el-option label="已归档" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="开票日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="销方名称">
          <el-input v-model="queryParams.sellerName" placeholder="请输入销方名称" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="购方名称">
          <el-input v-model="queryParams.buyerName" placeholder="请输入购方名称" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="金额范围">
          <el-input v-model="queryParams.minAmount" placeholder="最小" style="width: 100px" />
          <span style="margin: 0 5px">-</span>
          <el-input v-model="queryParams.maxAmount" placeholder="最大" style="width: 100px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 操作栏 -->
    <div class="table-bar">
      <div class="left">
        <el-button type="primary" @click="handleUpload">
          <el-icon><Upload /></el-icon>上传发票
        </el-button>
        <el-button type="success" @click="handleAdd">
          <el-icon><Plus /></el-icon>手动录入
        </el-button>
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          <el-icon><Delete /></el-icon>批量删除
        </el-button>
        <el-button type="warning" @click="handleExport">
          <el-icon><Download /></el-icon>导出
        </el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table
      :data="tableData"
      v-loading="loading"
      border
      stripe
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="50" />
      <el-table-column prop="invoiceNo" label="发票号码" width="180" show-overflow-tooltip />
      <el-table-column prop="invoiceCode" label="发票代码" width="150" show-overflow-tooltip />
      <el-table-column prop="invoiceTypeName" label="发票类型" width="120" />
      <el-table-column prop="invoiceTitle" label="发票抬头" min-width="180" show-overflow-tooltip />
      <el-table-column prop="totalAmount" label="价税合计" width="120" align="right">
        <template #default="{ row }">
          <span style="color: #409eff; font-weight: bold;">¥{{ row.totalAmount || row.amount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="100" align="right">
        <template #default="{ row }">
          ¥{{ row.amount }}
        </template>
      </el-table-column>
      <el-table-column prop="taxAmount" label="税额" width="100" align="right">
        <template #default="{ row }">
          ¥{{ row.taxAmount || '0.00' }}
        </template>
      </el-table-column>
      <el-table-column prop="invoiceDate" label="开票日期" width="110" />
      <el-table-column prop="sellerName" label="销方名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="ocrStatusText" label="OCR状态" width="90">
        <template #default="{ row }">
          <el-tag :type="getOcrStatusType(row.ocrStatus)" size="small">{{ row.ocrStatusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="statusText" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="uploadByName" label="上传人" width="90" />
      <el-table-column prop="createTime" label="上传时间" width="160">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">查看</el-button>
          <el-button v-if="row.status === 0" type="warning" link @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.status === 0 && isAdmin" type="success" link @click="handleAudit(row, 1)">审核</el-button>
          <el-button v-if="row.status === 0" type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="getList"
      @current-change="getList"
      style="margin-top: 20px; justify-content: flex-end;"
    />

    <!-- 上传发票对话框 -->
    <el-dialog v-model="uploadDialogVisible" title="上传发票" width="600px" :close-on-click-modal="false">
      <div class="upload-area">
        <el-upload
          ref="uploadRef"
          drag
          :auto-upload="false"
          :limit="1"
          accept=".pdf,.png,.jpg,.jpeg"
          :on-change="handleFileChange"
          :on-exceed="handleExceed"
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="el-upload__text">
            拖拽文件到此处，或<em>点击上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              支持 PDF、PNG、JPG 格式的发票文件，文件大小不超过 50MB
            </div>
          </template>
        </el-upload>
      </div>

      <!-- OCR识别结果 -->
      <div v-if="ocrLoading" class="ocr-loading">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>正在识别发票信息...</span>
      </div>

      <div v-if="ocrResult" class="ocr-result">
        <el-divider content-position="left">
          <el-icon><Document /></el-icon>
          识别结果
          <el-tag v-if="ocrResult.success" type="success" size="small">识别成功</el-tag>
          <el-tag v-else type="danger" size="small">识别失败</el-tag>
        </el-divider>

        <el-form v-if="ocrResult.success" :model="ocrForm" label-width="100px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="发票号码">
                <el-input v-model="ocrForm.invoiceNo" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="发票代码">
                <el-input v-model="ocrForm.invoiceCode" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="发票类型">
                <el-select v-model="ocrForm.invoiceType" style="width: 100%">
                  <el-option label="增值税专用发票" :value="1" />
                  <el-option label="增值税普通发票" :value="2" />
                  <el-option label="电子发票" :value="3" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="开票日期">
                <el-date-picker v-model="ocrForm.invoiceDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="金额（不含税）">
                <el-input-number v-model="ocrForm.amount" :min="0" :precision="2" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="税额">
                <el-input-number v-model="ocrForm.taxAmount" :min="0" :precision="2" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="价税合计">
                <el-input-number v-model="ocrForm.totalAmount" :min="0" :precision="2" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="发票抬头">
                <el-input v-model="ocrForm.invoiceTitle" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="销方名称">
                <el-input v-model="ocrForm.sellerName" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="销方税号">
                <el-input v-model="ocrForm.sellerTaxNo" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="购方名称">
                <el-input v-model="ocrForm.buyerName" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="购方税号">
                <el-input v-model="ocrForm.buyerTaxNo" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>

        <el-alert v-else :title="ocrResult.errorMessage" type="error" show-icon :closable="false" />
      </div>

      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button v-if="ocrResult && ocrResult.success" type="primary" @click="handleOcrSubmit" :loading="submitLoading">
          确认保存
        </el-button>
      </template>
    </el-dialog>

    <!-- 手动录入/编辑对话框 -->
    <el-dialog v-model="formDialogVisible" :title="isEdit ? '编辑发票' : '手动录入发票'" width="700px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发票号码" prop="invoiceNo">
              <el-input v-model="form.invoiceNo" placeholder="请输入发票号码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发票代码" prop="invoiceCode">
              <el-input v-model="form.invoiceCode" placeholder="请输入发票代码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发票类型" prop="invoiceType">
              <el-select v-model="form.invoiceType" style="width: 100%">
                <el-option label="增值税专用发票" :value="1" />
                <el-option label="增值税普通发票" :value="2" />
                <el-option label="电子发票" :value="3" />
                <el-option label="机动车发票" :value="4" />
                <el-option label="火车票" :value="5" />
                <el-option label="出租车票" :value="6" />
                <el-option label="定额发票" :value="7" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发票抬头" prop="invoiceTitle">
              <el-input v-model="form.invoiceTitle" placeholder="请输入发票抬头" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="金额" prop="amount">
              <el-input-number v-model="form.amount" :min="0" :precision="2" style="width: 100%" placeholder="不含税金额" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="税额">
              <el-input-number v-model="form.taxAmount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="价税合计">
              <el-input-number v-model="form.totalAmount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开票日期" prop="invoiceDate">
              <el-date-picker v-model="form.invoiceDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择开票日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="校验码">
              <el-input v-model="form.checkCode" placeholder="请输入校验码" />
            </el-form-item>
          </el-col>
          <el-divider content-position="left">销方信息</el-divider>
          <el-col :span="12">
            <el-form-item label="销方名称">
              <el-input v-model="form.sellerName" placeholder="请输入销方名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="销方税号">
              <el-input v-model="form.sellerTaxNo" placeholder="请输入销方税号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="销方地址电话">
              <el-input v-model="form.sellerAddress" placeholder="请输入销方地址电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="销方开户行">
              <el-input v-model="form.sellerBank" placeholder="请输入销方开户行及账号" />
            </el-form-item>
          </el-col>
          <el-divider content-position="left">购方信息</el-divider>
          <el-col :span="12">
            <el-form-item label="购方名称">
              <el-input v-model="form.buyerName" placeholder="请输入购方名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购方税号">
              <el-input v-model="form.buyerTaxNo" placeholder="请输入购方税号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购方地址电话">
              <el-input v-model="form.buyerAddress" placeholder="请输入购方地址电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购方开户行">
              <el-input v-model="form.buyerBank" placeholder="请输入购方开户行及账号" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="formDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="发票详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="发票号码">{{ currentInvoice.invoiceNo }}</el-descriptions-item>
        <el-descriptions-item label="发票代码">{{ currentInvoice.invoiceCode }}</el-descriptions-item>
        <el-descriptions-item label="发票类型">{{ currentInvoice.invoiceTypeName }}</el-descriptions-item>
        <el-descriptions-item label="发票抬头">{{ currentInvoice.invoiceTitle }}</el-descriptions-item>
        <el-descriptions-item label="金额（不含税）">
          <span style="color: #409eff; font-weight: bold;">¥{{ currentInvoice.amount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="税额">¥{{ currentInvoice.taxAmount || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="价税合计">
          <span style="color: #f56c6c; font-weight: bold;">¥{{ currentInvoice.totalAmount || currentInvoice.amount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="开票日期">{{ currentInvoice.invoiceDate }}</el-descriptions-item>
        <el-descriptions-item label="校验码">{{ currentInvoice.checkCode }}</el-descriptions-item>
        <el-descriptions-item label="OCR状态">
          <el-tag :type="getOcrStatusType(currentInvoice.ocrStatus)" size="small">{{ currentInvoice.ocrStatusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentInvoice.status)">{{ currentInvoice.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="上传人">{{ currentInvoice.uploadByName }}</el-descriptions-item>
        <el-descriptions-item label="上传时间">{{ formatDateTime(currentInvoice.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="审核人">{{ currentInvoice.auditByName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ formatDateTime(currentInvoice.auditTime) }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">销方信息</el-divider>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="销方名称">{{ currentInvoice.sellerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="销方税号">{{ currentInvoice.sellerTaxNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="销方地址电话">{{ currentInvoice.sellerAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="销方开户行">{{ currentInvoice.sellerBank || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">购方信息</el-divider>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="购方名称">{{ currentInvoice.buyerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="购方税号">{{ currentInvoice.buyerTaxNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="购方地址电话">{{ currentInvoice.buyerAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="购方开户行">{{ currentInvoice.buyerBank || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider v-if="currentInvoice.remark || currentInvoice.auditRemark" content-position="left">其他信息</el-divider>
      <el-descriptions v-if="currentInvoice.remark || currentInvoice.auditRemark" :column="1" border>
        <el-descriptions-item v-if="currentInvoice.remark" label="备注">{{ currentInvoice.remark }}</el-descriptions-item>
        <el-descriptions-item v-if="currentInvoice.auditRemark" label="审核意见">{{ currentInvoice.auditRemark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Upload, Plus, Delete, Download, UploadFilled, Loading, Document } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import {
  getInvoicePage,
  uploadInvoice,
  ocrInvoice,
  saveInvoice,
  updateInvoice,
  deleteInvoice,
  batchDeleteInvoice,
  auditInvoice,
  exportInvoice
} from '@/api/invoice'
import { formatDateTime } from '@/utils/format'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const loading = ref(false)
const submitLoading = ref(false)
const ocrLoading = ref(false)
const uploadDialogVisible = ref(false)
const formDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const uploadRef = ref(null)
const queryFormRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  invoiceNo: '',
  invoiceCode: '',
  status: null,
  invoiceType: null,
  sellerName: '',
  buyerName: '',
  startDate: '',
  endDate: '',
  minAmount: '',
  maxAmount: ''
})

const dateRange = ref([])

// 监听日期范围变化
watch(dateRange, (val) => {
  if (val && val.length === 2) {
    queryParams.startDate = val[0]
    queryParams.endDate = val[1]
  } else {
    queryParams.startDate = ''
    queryParams.endDate = ''
  }
})

const tableData = ref([])
const total = ref(0)
const selectedIds = ref([])
const currentInvoice = ref({})

// OCR识别结果
const ocrResult = ref(null)
const currentFile = ref(null)
const ocrFilePath = ref('') // OCR识别后的文件路径

// OCR表单
const ocrForm = reactive({
  invoiceNo: '',
  invoiceCode: '',
  invoiceType: 2,
  invoiceTitle: '',
  amount: 0,
  taxAmount: 0,
  totalAmount: 0,
  invoiceDate: '',
  sellerName: '',
  sellerTaxNo: '',
  sellerAddress: '',
  sellerBank: '',
  buyerName: '',
  buyerTaxNo: '',
  buyerAddress: '',
  buyerBank: ''
})

// 表单数据
const form = reactive({
  id: null,
  invoiceNo: '',
  invoiceCode: '',
  invoiceType: 2,
  invoiceTitle: '',
  amount: 0,
  taxAmount: 0,
  totalAmount: 0,
  invoiceDate: '',
  sellerName: '',
  sellerTaxNo: '',
  sellerAddress: '',
  sellerBank: '',
  buyerName: '',
  buyerTaxNo: '',
  buyerAddress: '',
  buyerBank: '',
  checkCode: '',
  province: '',
  city: '',
  remark: ''
})

const rules = {
  invoiceNo: [{ required: true, message: '请输入发票号码', trigger: 'blur' }],
  invoiceType: [{ required: true, message: '请选择发票类型', trigger: 'change' }],
  invoiceTitle: [{ required: true, message: '请输入发票抬头', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  invoiceDate: [{ required: true, message: '请选择开票日期', trigger: 'change' }]
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'info' }
  return map[status] || 'warning'
}

const getOcrStatusType = (ocrStatus) => {
  const map = { 0: 'info', 1: 'success', 2: 'danger' }
  return map[ocrStatus] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getInvoicePage(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

const handleReset = () => {
  queryFormRef.value?.resetFields()
  dateRange.value = []
  Object.assign(queryParams, {
    pageNum: 1,
    pageSize: 10,
    invoiceNo: '',
    invoiceCode: '',
    status: null,
    invoiceType: null,
    sellerName: '',
    buyerName: '',
    startDate: '',
    endDate: '',
    minAmount: '',
    maxAmount: ''
  })
  getList()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

// 上传发票
const handleUpload = () => {
  ocrResult.value = null
  currentFile.value = null
  ocrFilePath.value = ''
  Object.assign(ocrForm, {
    invoiceNo: '',
    invoiceCode: '',
    invoiceType: 2,
    invoiceTitle: '',
    amount: 0,
    taxAmount: 0,
    totalAmount: 0,
    invoiceDate: '',
    sellerName: '',
    sellerTaxNo: '',
    sellerAddress: '',
    sellerBank: '',
    buyerName: '',
    buyerTaxNo: '',
    buyerAddress: '',
    buyerBank: ''
  })
  uploadDialogVisible.value = true
}

// 文件选择变化
const handleFileChange = async (uploadFile) => {
  currentFile.value = uploadFile.raw
  ocrLoading.value = true
  ocrResult.value = null
  ocrFilePath.value = ''

  try {
    const res = await ocrInvoice(uploadFile.raw)
    ocrResult.value = res.data

    if (res.data && res.data.success) {
      // 保存文件路径
      ocrFilePath.value = res.data.filePath || ''
      // 填充OCR表单
      Object.assign(ocrForm, {
        invoiceNo: res.data.invoiceNo || '',
        invoiceCode: res.data.invoiceCode || '',
        invoiceType: res.data.invoiceType || 2,
        invoiceTitle: res.data.invoiceTitle || res.data.buyerName || '',
        amount: res.data.amount || 0,
        taxAmount: res.data.taxAmount || 0,
        totalAmount: res.data.totalAmount || 0,
        invoiceDate: res.data.invoiceDateStr || res.data.invoiceDate || '',
        sellerName: res.data.sellerName || '',
        sellerTaxNo: res.data.sellerTaxNo || '',
        sellerAddress: res.data.sellerAddress || '',
        sellerBank: res.data.sellerBank || '',
        buyerName: res.data.buyerName || '',
        buyerTaxNo: res.data.buyerTaxNo || '',
        buyerAddress: res.data.buyerAddress || '',
        buyerBank: res.data.buyerBank || ''
      })
    }
  } catch (error) {
    console.error('OCR识别失败', error)
    ocrResult.value = {
      success: false,
      errorMessage: 'OCR识别失败，请稍后重试'
    }
  } finally {
    ocrLoading.value = false
  }
}

const handleExceed = () => {
  ElMessage.warning('一次只能上传一个文件')
}

// 提交OCR识别结果
const handleOcrSubmit = async () => {
  submitLoading.value = true
  try {
    // 调用save接口保存发票数据，传入用户确认后的ocrForm数据
    const saveData = {
      ...ocrForm,
      filePath: ocrFilePath.value
    }
    const res = await saveInvoice(saveData)
    if (res.data) {
      ElMessage.success('发票保存成功')
      uploadDialogVisible.value = false
      getList()
    }
  } catch (error) {
    console.error('保存失败', error)
    ElMessage.error('保存失败')
  } finally {
    submitLoading.value = false
  }
}

// 手动录入
const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    invoiceNo: '',
    invoiceCode: '',
    invoiceType: 2,
    invoiceTitle: '',
    amount: 0,
    taxAmount: 0,
    totalAmount: 0,
    invoiceDate: '',
    sellerName: '',
    sellerTaxNo: '',
    sellerAddress: '',
    sellerBank: '',
    buyerName: '',
    buyerTaxNo: '',
    buyerAddress: '',
    buyerBank: '',
    checkCode: '',
    province: '',
    city: '',
    remark: ''
  })
  formDialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    invoiceNo: row.invoiceNo,
    invoiceCode: row.invoiceCode,
    invoiceType: row.invoiceType,
    invoiceTitle: row.invoiceTitle,
    amount: row.amount,
    taxAmount: row.taxAmount,
    totalAmount: row.totalAmount,
    invoiceDate: row.invoiceDate,
    sellerName: row.sellerName,
    sellerTaxNo: row.sellerTaxNo,
    sellerAddress: row.sellerAddress,
    sellerBank: row.sellerBank,
    buyerName: row.buyerName,
    buyerTaxNo: row.buyerTaxNo,
    buyerAddress: row.buyerAddress,
    buyerBank: row.buyerBank,
    checkCode: row.checkCode,
    province: row.province,
    city: row.city,
    remark: row.remark
  })
  formDialogVisible.value = true
}

const handleView = (row) => {
  currentInvoice.value = row
  detailDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此发票吗？', '提示', { type: 'warning' })
    await deleteInvoice(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条发票吗？`, '提示', { type: 'warning' })
    await batchDeleteInvoice(selectedIds.value)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleAudit = async (row, status) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入审核意见（可选）', '审核', {
      confirmButtonText: status === 1 ? '通过' : '驳回',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入审核意见'
    })
    await auditInvoice(row.id, status, value || '')
    ElMessage.success('审核成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateInvoice(form)
    } else {
      await saveInvoice(form)
    }
    ElMessage.success('保存成功')
    formDialogVisible.value = false
    getList()
  } finally {
    submitLoading.value = false
  }
}

const handleExport = async () => {
  try {
    const res = await exportInvoice(queryParams)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `发票列表_${new Date().toISOString().slice(0, 10)}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
  } catch (error) {
    console.error('导出失败', error)
    ElMessage.error('导出失败')
  }
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.search-bar {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 15px;
}

.table-bar {
  background: #fff;
  padding: 15px 20px;
  border-radius: 4px;
  margin-bottom: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-bar .left {
  display: flex;
  gap: 10px;
}

.upload-area {
  padding: 20px;
  text-align: center;
}

.ocr-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 20px;
  color: #409eff;
}

.ocr-result {
  margin-top: 20px;
}
</style>
