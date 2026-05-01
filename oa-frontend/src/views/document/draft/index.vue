<template>
  <div class="page-container">
    <!-- 标签页 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="我的草稿" name="drafts" />
      <el-tab-pane label="待审核" name="pending" />
    </el-tabs>

    <!-- 操作栏 -->
    <div class="table-bar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>起草公文
      </el-button>
      <el-select v-model="queryParams.status" placeholder="状态筛选" clearable style="margin-left: 20px; width: 120px;" @change="getList">
        <el-option label="草稿" :value="0" />
        <el-option label="待审核" :value="1" />
        <el-option label="审核中" :value="2" />
        <el-option label="已发布" :value="3" />
        <el-option label="已归档" :value="4" />
      </el-select>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="title" label="公文标题" min-width="300">
        <template #default="{ row }">
          <el-link type="primary" @click="handleView(row)">{{ row.title }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="docTypeText" label="类型" width="100">
        <template #default="{ row }">
          <el-tag>{{ row.docTypeText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="urgentLevelText" label="紧急程度" width="100">
        <template #default="{ row }">
          <el-tag :type="getUrgentType(row.urgentLevel)">{{ row.urgentLevelText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="statusText" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.status === 0" type="success" link @click="handleSubmit(row)">提交</el-button>
          <el-button v-if="activeTab === 'pending'" type="success" link @click="handlePublish(row)">发布</el-button>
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

    <!-- 起草/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公文' : '起草公文'" width="800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="公文标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公文标题" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="公文类型" prop="docType">
              <el-select v-model="form.docType" style="width: 100%">
                <el-option label="通知" :value="1" />
                <el-option label="公告" :value="2" />
                <el-option label="请示" :value="3" />
                <el-option label="报告" :value="4" />
                <el-option label="批复" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="紧急程度">
              <el-radio-group v-model="form.urgentLevel">
                <el-radio :label="1">普通</el-radio>
                <el-radio :label="2">紧急</el-radio>
                <el-radio :label="3">特急</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="发布范围">
          <el-radio-group v-model="form.scopeType">
            <el-radio :label="1">全公司</el-radio>
            <el-radio :label="2">指定部门</el-radio>
            <el-radio :label="3">指定人员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="公文内容" prop="content">
          <el-input v-model="form.content" type="textarea" rows="10" placeholder="请输入公文内容" />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload action="#" :auto-upload="false">
            <el-button type="primary">上传附件</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button @click="handleSubmitDraft">保存草稿</el-button>
        <el-button type="primary" @click="handleSubmitForm" :loading="loading">提交审核</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="公文详情" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="公文编号">{{ currentDoc.docNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="公文类型">{{ currentDoc.docTypeText }}</el-descriptions-item>
        <el-descriptions-item label="公文标题" :span="2">{{ currentDoc.title }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">{{ currentDoc.urgentLevelText }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ currentDoc.statusText }}</el-descriptions-item>
        <el-descriptions-item label="拟稿人">{{ currentDoc.authorName }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentDoc.createTime }}</el-descriptions-item>
        <el-descriptions-item label="公文内容" :span="2">
          <div v-html="currentDoc.content?.replace(/\n/g, '<br/>')"></div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  createDocument, updateDocument, deleteDocument, submitDocument, publishDocument,
  getMyDrafts, getPendingDocuments
} from '@/api/document'
import { formatDateTime } from '@/utils/format'

const activeTab = ref('drafts')
const loading = ref(false)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: null
})

const tableData = ref([])
const total = ref(0)
const currentDoc = ref({})

const form = reactive({
  id: null,
  title: '',
  docType: 1,
  urgentLevel: 1,
  content: '',
  scopeType: 1
})

const rules = {
  title: [{ required: true, message: '请输入公文标题', trigger: 'blur' }],
  docType: [{ required: true, message: '请选择公文类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入公文内容', trigger: 'blur' }]
}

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
    let res
    if (activeTab.value === 'pending') {
      res = await getPendingDocuments(queryParams)
    } else {
      res = await getMyDrafts(queryParams)
    }
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  queryParams.pageNum = 1
  queryParams.status = null
  getList()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    title: '',
    docType: 1,
    urgentLevel: 1,
    content: '',
    scopeType: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    title: row.title,
    docType: row.docType,
    urgentLevel: row.urgentLevel,
    content: row.content,
    scopeType: row.scopeType
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  currentDoc.value = row
  detailDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此公文吗？', '提示', { type: 'warning' })
    await deleteDocument(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm('确定要提交审核吗？', '提示', { type: 'info' })
    await submitDocument(row.id)
    ElMessage.success('已提交审核')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm('确定要发布此公文吗？', '提示', { type: 'info' })
    await publishDocument(row.id)
    ElMessage.success('发布成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleSubmitDraft = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    if (isEdit.value) {
      await updateDocument(form)
    } else {
      await createDocument(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    getList()
  } finally {
    loading.value = false
  }
}

const handleSubmitForm = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    let docId = form.id
    if (isEdit.value) {
      await updateDocument(form)
    } else {
      const res = await createDocument(form)
      docId = res.data?.id
    }
    if (docId) {
      await submitDocument(docId)
    }
    ElMessage.success('提交成功')
    dialogVisible.value = false
    getList()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getList()
})
</script>
