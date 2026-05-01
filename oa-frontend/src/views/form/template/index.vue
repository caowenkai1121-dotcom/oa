<template>
  <div class="page-container">
    <div class="page-header">
      <h3>表单模板管理</h3>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增模板
      </el-button>
    </div>

    <!-- 搜索区域 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="分类">
        <el-tree-select
          v-model="queryParams.categoryId"
          :data="categoryOptions"
          :props="{ label: 'categoryName', value: 'id' }"
          check-strictly
          clearable
          placeholder="请选择分类"
        />
      </el-form-item>
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" placeholder="表单名称/编码" clearable />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" placeholder="请选择" clearable>
          <el-option label="草稿" :value="0" />
          <el-option label="已发布" :value="1" />
          <el-option label="已停用" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格区域 -->
    <el-table :data="tableData" border v-loading="loading">
      <el-table-column prop="formName" label="表单名称" min-width="150" />
      <el-table-column prop="formCode" label="表单编码" width="120" />
      <el-table-column prop="categoryName" label="所属分类" width="120" />
      <el-table-column prop="formType" label="表单类型" width="100" align="center">
        <template #default="{ row }">
          <el-tag>{{ row.formType === 1 ? '普通表单' : '流程表单' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="flowName" label="关联流程" width="120" />
      <el-table-column prop="version" label="版本" width="80" align="center" />
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="160">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="handleDesign(row)">设计</el-button>
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-dropdown trigger="click">
            <el-button size="small">更多<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handlePublish(row)" v-if="row.status === 0">发布</el-dropdown-item>
                <el-dropdown-item @click="handleDisable(row)" v-if="row.status === 1">停用</el-dropdown-item>
                <el-dropdown-item @click="handleCopy(row)">复制</el-dropdown-item>
                <el-dropdown-item @click="handleDelete(row)" divided>删除</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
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
      @size-change="loadData"
      @current-change="loadData"
    />

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="所属分类" prop="categoryId">
          <el-tree-select
            v-model="form.categoryId"
            :data="categoryOptions"
            :props="{ label: 'categoryName', value: 'id' }"
            placeholder="请选择分类"
          />
        </el-form-item>
        <el-form-item label="表单名称" prop="formName">
          <el-input v-model="form.formName" placeholder="请输入表单名称" />
        </el-form-item>
        <el-form-item label="表单编码">
          <el-input v-model="form.formCode" placeholder="请输入表单编码" />
        </el-form-item>
        <el-form-item label="表单类型">
          <el-radio-group v-model="form.formType">
            <el-radio :label="1">普通表单</el-radio>
            <el-radio :label="2">流程表单</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="关联流程" v-if="form.formType === 2">
          <el-select v-model="form.flowId" placeholder="请选择审批流程">
            <el-option v-for="flow in flowList" :key="flow.id" :label="flow.flowName" :value="flow.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" rows="3" />
        </el-form-item>
        <el-form-item label="提交提示">
          <el-input v-model="form.submitTip" placeholder="提交成功后的提示语" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ArrowDown } from '@element-plus/icons-vue'
import { getTemplatePage, getTemplateDetail, createTemplate, updateTemplate, deleteTemplate, publishTemplate, disableTemplate, copyTemplate } from '@/api/formTemplate'
import { getCategoryTree } from '@/api/formCategory'
import { formatDateTime } from '@/utils/format'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryOptions = ref([])
const flowList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增模板')
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  categoryId: null,
  keyword: '',
  status: null
})

const form = reactive({
  id: null,
  categoryId: null,
  formName: '',
  formCode: '',
  formType: 1,
  flowId: null,
  icon: '',
  description: '',
  submitTip: '',
  sort: 0
})

const rules = {
  categoryId: [{ required: true, message: '请选择所属分类', trigger: 'change' }],
  formName: [{ required: true, message: '请输入表单名称', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const { data } = await getTemplatePage(queryParams)
    tableData.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  const { data } = await getCategoryTree()
  categoryOptions.value = data || []
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.categoryId = null
  queryParams.keyword = ''
  queryParams.status = null
  handleSearch()
}

const handleAdd = () => {
  dialogTitle.value = '新增模板'
  Object.assign(form, {
    id: null,
    categoryId: null,
    formName: '',
    formCode: '',
    formType: 1,
    flowId: null,
    icon: '',
    description: '',
    submitTip: '',
    sort: 0
  })
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  dialogTitle.value = '编辑模板'
  const { data } = await getTemplateDetail(row.id)
  Object.assign(form, data)
  dialogVisible.value = true
}

const handleDesign = (row) => {
  router.push({ path: '/form/design', query: { id: row.id } })
}

const handlePublish = async (row) => {
  await ElMessageBox.confirm('确定要发布该模板吗？', '提示', { type: 'warning' })
  await publishTemplate(row.id)
  ElMessage.success('发布成功')
  loadData()
}

const handleDisable = async (row) => {
  await ElMessageBox.confirm('确定要停用该模板吗？', '提示', { type: 'warning' })
  await disableTemplate(row.id)
  ElMessage.success('已停用')
  loadData()
}

const handleCopy = async (row) => {
  await ElMessageBox.confirm('确定要复制该模板吗？', '提示', { type: 'warning' })
  const { data } = await copyTemplate(row.id)
  ElMessage.success('复制成功')
  loadData()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该模板吗？', '提示', { type: 'warning' })
  await deleteTemplate(row.id)
  ElMessage.success('删除成功')
  loadData()
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (form.id) {
    await updateTemplate(form)
    ElMessage.success('修改成功')
  } else {
    await createTemplate(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const getStatusType = (status) => {
  return { 0: 'info', 1: 'success', 2: 'danger' }[status] || 'info'
}

const getStatusName = (status) => {
  return { 0: '草稿', 1: '已发布', 2: '已停用' }[status] || '未知'
}

onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
