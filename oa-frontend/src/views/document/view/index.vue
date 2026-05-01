<template>
  <div class="page-container">
    <el-form :inline="true">
      <el-form-item label="关键词">
        <el-input v-model="queryParams.keyword" placeholder="公文标题" clearable style="width: 200px;" />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="queryParams.docType" placeholder="全部" clearable style="width: 120px;">
          <el-option label="通知" :value="1" />
          <el-option label="公告" :value="2" />
          <el-option label="请示" :value="3" />
          <el-option label="报告" :value="4" />
          <el-option label="批复" :value="5" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="getList">搜索</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="title" label="公文标题" min-width="300">
        <template #default="{ row }">
          <el-link type="primary" @click="handleView(row)">
            <el-tag v-if="row.isRead === 0" type="danger" size="small" style="margin-right: 5px;">新</el-tag>
            {{ row.title }}
          </el-link>
        </template>
      </el-table-column>
      <el-table-column prop="docTypeText" label="类型" width="100">
        <template #default="{ row }">
          <el-tag size="small">{{ row.docTypeText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="deptName" label="发布部门" width="120" />
      <el-table-column prop="urgentLevelText" label="紧急程度" width="100">
        <template #default="{ row }">
          <el-tag :type="getUrgentType(row.urgentLevel)" size="small">{{ row.urgentLevelText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publishTime" label="发布时间" width="180" />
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
    <el-dialog v-model="detailDialogVisible" title="公文详情" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="公文编号">{{ currentDoc.docNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="公文类型">{{ currentDoc.docTypeText }}</el-descriptions-item>
        <el-descriptions-item label="公文标题" :span="2">{{ currentDoc.title }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">
          <el-tag :type="getUrgentType(currentDoc.urgentLevel)" size="small">{{ currentDoc.urgentLevelText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentDoc.status)" size="small">{{ currentDoc.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="拟稿人">{{ currentDoc.authorName }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ currentDoc.publishTime }}</el-descriptions-item>
        <el-descriptions-item label="公文内容" :span="2">
          <div style="white-space: pre-wrap;">{{ currentDoc.content }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPublishedDocuments, markDocumentAsRead } from '@/api/document'

const loading = ref(false)
const detailDialogVisible = ref(false)
const currentDoc = ref({})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  docType: null
})

const tableData = ref([])
const total = ref(0)

const getUrgentType = (level) => {
  const map = { 1: 'info', 2: 'warning', 3: 'danger' }
  return map[level] || 'info'
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'warning', 3: 'success', 4: '' }
  return map[status] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getPublishedDocuments(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleView = async (row) => {
  currentDoc.value = row
  detailDialogVisible.value = true
  if (row.isRead === 0) {
    try {
      await markDocumentAsRead(row.id)
      row.isRead = 1
    } catch (e) {
      console.error(e)
    }
  }
}

onMounted(() => {
  getList()
})
</script>
