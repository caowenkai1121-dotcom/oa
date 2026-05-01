<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="table-bar">
      <el-form :inline="true">
        <el-form-item>
          <el-input v-model="queryParams.assetId" placeholder="资产ID" clearable style="width: 100px;" @keyup.enter="getList" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="queryParams.operationType" placeholder="操作类型" clearable style="width: 120px;" @change="getList">
            <el-option label="领用" :value="1" />
            <el-option label="归还" :value="2" />
            <el-option label="维修" :value="3" />
            <el-option label="报废" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="assetCode" label="资产编码" width="120" />
      <el-table-column prop="assetName" label="资产名称" min-width="150" />
      <el-table-column prop="operationTypeName" label="操作类型" width="80">
        <template #default="{ row }">
          <el-tag :type="getOperationTypeColor(row.operationType)">{{ row.operationTypeName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="operatorName" label="操作人" width="100" />
      <el-table-column prop="fromUserName" label="原使用人" width="100">
        <template #default="{ row }">
          {{ row.fromUserName || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="toUserName" label="新使用人" width="100">
        <template #default="{ row }">
          {{ row.toUserName || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="cost" label="费用" width="100">
        <template #default="{ row }">
          <span v-if="row.cost">¥{{ row.cost }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="reason" label="原因" min-width="150" show-overflow-tooltip />
      <el-table-column prop="statusText" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'warning'">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="操作时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">详情</el-button>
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="操作记录详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="资产编码">{{ currentRecord.assetCode }}</el-descriptions-item>
        <el-descriptions-item label="资产名称">{{ currentRecord.assetName }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">
          <el-tag :type="getOperationTypeColor(currentRecord.operationType)">{{ currentRecord.operationTypeName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentRecord.status === 1 ? 'success' : 'warning'">{{ currentRecord.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="操作人">{{ currentRecord.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ formatDateTime(currentRecord.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="原使用人">{{ currentRecord.fromUserName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="新使用人">{{ currentRecord.toUserName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="费用">
          <span v-if="currentRecord.cost">¥{{ currentRecord.cost }}</span>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="原因">{{ currentRecord.reason || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2">{{ currentRecord.result || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRecordPage } from '@/api/asset'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const detailDialogVisible = ref(false)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  assetId: null,
  operationType: null
})

const tableData = ref([])
const total = ref(0)
const currentRecord = ref({})

const getOperationTypeColor = (type) => {
  const map = { 1: 'success', 2: 'info', 3: 'warning', 4: 'danger' }
  return map[type] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getRecordPage(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleView = (row) => {
  currentRecord.value = row
  detailDialogVisible.value = true
}

onMounted(() => {
  getList()
})
</script>
