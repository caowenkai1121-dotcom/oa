<template>
  <div class="flow-manage-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>流程管理</h2>
        <p>配置和管理审批流程，支持可视化流程设计</p>
      </div>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>新建流程
      </el-button>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.total }}</div>
              <div class="stat-label">总流程数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);">
              <el-icon :size="28"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.enabled }}</div>
              <div class="stat-label">已启用</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fc4a1a 0%, #f7b733 100%);">
              <el-icon :size="28"><EditPen /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.draft }}</div>
              <div class="stat-label">草稿</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="28"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.types }}</div>
              <div class="stat-label">审批类型</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="流程名称" clearable @keyup.enter="handleSearch" style="width: 200px" />
        </el-form-item>
        <el-form-item label="审批类型">
          <el-select v-model="queryParams.typeId" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="t in typeList" :key="t.id" :label="t.typeName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 流程卡片列表 -->
    <div class="flow-list" v-loading="loading">
      <el-row :gutter="20">
        <el-col :span="8" v-for="flow in tableData" :key="flow.id">
          <el-card class="flow-card" shadow="hover" @click="handleDesign(flow)">
            <div class="flow-header">
              <div class="flow-icon" :style="{ background: getFlowColor(flow.typeId) }">
                <el-icon :size="24"><component :is="getFlowIcon(flow.typeId)" /></el-icon>
              </div>
              <div class="flow-info">
                <div class="flow-name">{{ flow.flowName }}</div>
                <div class="flow-type">
                  <el-tag size="small" :type="flow.status === 1 ? 'success' : 'info'">
                    {{ flow.status === 1 ? '已启用' : '已禁用' }}
                  </el-tag>
                  <el-tag size="small" type="info">v{{ flow.version }}</el-tag>
                </div>
              </div>
              <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, flow)" @click.stop>
                <el-icon class="more-icon" @click.stop><MoreFilled /></el-icon>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="design">
                      <el-icon><Edit /></el-icon>设计流程
                    </el-dropdown-item>
                    <el-dropdown-item command="edit">
                      <el-icon><Setting /></el-icon>编辑信息
                    </el-dropdown-item>
                    <el-dropdown-item command="copy">
                      <el-icon><CopyDocument /></el-icon>复制流程
                    </el-dropdown-item>
                    <el-dropdown-item command="delete" divided>
                      <el-icon><Delete /></el-icon>删除流程
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
            <div class="flow-desc">{{ flow.description || '暂无描述' }}</div>
            <div class="flow-footer">
              <span class="flow-time">
                <el-icon><Clock /></el-icon>
                {{ formatDateTime(flow.createTime) }}
              </span>
              <el-switch
                v-model="flow.status"
                :active-value="1"
                :inactive-value="0"
                @click.stop
                @change="handleStatusChange(flow)"
              />
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无流程数据" />
    </div>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :total="total"
      :page-sizes="[9, 18, 36]"
      layout="total, sizes, prev, pager, next"
      @size-change="getList"
      @current-change="getList"
      style="margin-top: 20px; justify-content: flex-end;"
    />

    <!-- 流程编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑流程' : '新建流程'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="流程名称" prop="flowName">
          <el-input v-model="form.flowName" placeholder="请输入流程名称" />
        </el-form-item>
        <el-form-item label="审批类型" prop="typeId">
          <el-select v-model="form.typeId" placeholder="请选择" style="width: 100%">
            <el-option v-for="t in typeList" :key="t.id" :label="t.typeName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Setting, Delete, CopyDocument, Clock, Document, CircleCheck, EditPen, User, MoreFilled, Calendar, Money, Location } from '@element-plus/icons-vue'
import { getFlowList, createFlow, updateFlow, deleteFlow, updateFlowStatus, getEnabledTypes } from '@/api/approval'
import { formatDateTime } from '@/utils/format'

const router = useRouter()

const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)
const isEdit = ref(false)
const typeList = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 9,
  keyword: '',
  typeId: null,
  status: null
})

const tableData = ref([])
const total = ref(0)

const form = reactive({
  id: null,
  flowName: '',
  typeId: null,
  description: '',
  status: 1,
  nodes: []
})

const rules = {
  flowName: [{ required: true, message: '请输入流程名称', trigger: 'blur' }],
  typeId: [{ required: true, message: '请选择审批类型', trigger: 'change' }]
}

// 统计数据
const statistics = computed(() => ({
  total: total.value,
  enabled: tableData.value.filter(f => f.status === 1).length,
  draft: tableData.value.filter(f => f.status === 0).length,
  types: typeList.value.length
}))

const getTypeName = (typeId) => {
  const type = typeList.value.find(t => t.id === typeId)
  return type ? type.typeName : '-'
}

// 获取流程颜色
const getFlowColor = (typeId) => {
  const colors = [
    'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)',
    'linear-gradient(135deg, #fc4a1a 0%, #f7b733 100%)',
    'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  ]
  return colors[typeId % colors.length]
}

// 获取流程图标
const getFlowIcon = (typeId) => {
  const icons = [Calendar, Clock, Location, Money, Document]
  return icons[typeId % icons.length]
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getFlowList(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const getTypeList = async () => {
  try {
    const res = await getEnabledTypes()
    typeList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.typeId = null
  queryParams.status = null
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, flowName: '', typeId: null, description: '', status: 1 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    flowName: row.flowName,
    typeId: row.typeId,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
}

const handleDesign = (row) => {
  router.push({ path: '/approval/flow/design', query: { id: row.id, typeId: row.typeId } })
}

// 处理下拉菜单命令
const handleCommand = (command, row) => {
  switch (command) {
    case 'design':
      handleDesign(row)
      break
    case 'edit':
      handleEdit(row)
      break
    case 'copy':
      handleCopy(row)
      break
    case 'delete':
      handleDelete(row)
      break
  }
}

const handleCopy = async (row) => {
  try {
    await ElMessageBox.confirm('确定要复制此流程吗？', '提示', { type: 'info' })
    const newFlow = {
      ...row,
      id: null,
      flowName: `${row.flowName} (副本)`,
      status: 0
    }
    await createFlow(newFlow)
    ElMessage.success('复制成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此流程吗？', '提示', { type: 'warning' })
    await deleteFlow(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleStatusChange = async (row) => {
  try {
    await updateFlowStatus(row.id, row.status)
    ElMessage.success('状态更新成功')
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    if (isEdit.value) {
      await updateFlow(form)
    } else {
      await createFlow(form)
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
  getTypeList()
})
</script>

<style scoped>
.flow-manage-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-info h2 {
  margin: 0;
  font-size: 22px;
  color: #303133;
}

.header-info p {
  margin: 5px 0 0;
  font-size: 14px;
  color: #909399;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.search-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.flow-list {
  min-height: 300px;
}

.flow-card {
  border-radius: 12px;
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.flow-card:hover {
  transform: translateY(-5px);
}

.flow-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.flow-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.flow-info {
  flex: 1;
  min-width: 0;
}

.flow-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.flow-type {
  display: flex;
  gap: 6px;
  margin-top: 6px;
}

.more-icon {
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background 0.3s;
}

.more-icon:hover {
  background: #f0f0f0;
}

.flow-desc {
  margin-top: 15px;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.flow-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.flow-time {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #909399;
}

.flow-header .el-dropdown {
  position: relative;
  z-index: 10;
}

.flow-card {
  position: relative;
  overflow: visible;
}

.flow-card :deep(.el-dropdown-menu) {
  z-index: 9999 !important;
}
</style>
