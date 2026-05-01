<template>
  <div class="page-container">
    <!-- 标签页 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="我参与的" name="my" />
      <el-tab-pane label="培训管理" name="manage" v-if="isAdmin" />
    </el-tabs>

    <!-- 操作栏 -->
    <div class="table-bar">
      <el-select v-model="queryParams.status" placeholder="状态筛选" clearable style="width: 120px;" @change="getList">
        <el-option label="待开始" :value="0" />
        <el-option label="进行中" :value="1" />
        <el-option label="已结束" :value="2" />
        <el-option label="已取消" :value="3" />
      </el-select>
      <el-button v-if="activeTab === 'manage'" type="primary" @click="handleAdd" style="margin-left: 20px;">
        <el-icon><Plus /></el-icon>新增培训
      </el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="title" label="培训主题" min-width="200" />
      <el-table-column prop="lecturer" label="讲师" width="100" />
      <el-table-column prop="location" label="地点" width="150" />
      <el-table-column label="时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.startTime) }}<br/>
          至 {{ formatDateTime(row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="statusText" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">详情</el-button>
          <el-button v-if="activeTab === 'my' && row.status === 1" type="success" link @click="handleSign(row)">签到</el-button>
          <el-button v-if="activeTab === 'manage' && row.status === 0" type="warning" link @click="handleStart(row)">开始</el-button>
          <el-button v-if="activeTab === 'manage' && row.status === 1" type="success" link @click="handleEnd(row)">结束</el-button>
          <el-button v-if="activeTab === 'manage'" type="danger" link @click="handleDelete(row)">删除</el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑培训' : '新增培训'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="培训主题" prop="title">
          <el-input v-model="form.title" placeholder="请输入培训主题" />
        </el-form-item>
        <el-form-item label="讲师" prop="lecturer">
          <el-input v-model="form.lecturer" placeholder="请输入讲师姓名" />
        </el-form-item>
        <el-form-item label="培训地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入培训地点" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="参训人员">
          <el-select v-model="form.participantIds" multiple filterable placeholder="请选择参训人员" style="width: 100%">
            <el-option v-for="user in userOptions" :key="user.id" :label="user.realName" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="培训内容">
          <el-input v-model="form.content" type="textarea" rows="4" placeholder="请输入培训内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="培训详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="培训主题" :span="2">{{ currentTraining.title }}</el-descriptions-item>
        <el-descriptions-item label="讲师">{{ currentTraining.lecturer }}</el-descriptions-item>
        <el-descriptions-item label="地点">{{ currentTraining.location }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatDateTime(currentTraining.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ formatDateTime(currentTraining.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentTraining.status)">{{ currentTraining.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="培训内容" :span="2">{{ currentTraining.content }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">参训人员</el-divider>
      <el-table :data="currentTraining.participants || []" size="small">
        <el-table-column prop="userName" label="姓名" />
        <el-table-column prop="signStatusText" label="签到状态">
          <template #default="{ row }">
            <el-tag :type="row.signStatus === 1 ? 'success' : 'info'" size="small">{{ row.signStatusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="signTime" label="签到时间">
          <template #default="{ row }">{{ formatDateTime(row.signTime) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import {
  getTrainingPage, getMyTraining, createTraining, updateTraining, deleteTraining, signTraining, updateTrainingStatus
} from '@/api/training'
import { getUserPage } from '@/api/user'
import dayjs from 'dayjs'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const activeTab = ref('my')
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
const userOptions = ref([])
const currentTraining = ref({})

const form = reactive({
  id: null,
  title: '',
  content: '',
  lecturer: '',
  location: '',
  startTime: null,
  endTime: null,
  participantIds: []
})

const rules = {
  title: [{ required: true, message: '请输入培训主题', trigger: 'blur' }],
  lecturer: [{ required: true, message: '请输入讲师姓名', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const formatDateTime = (datetime) => {
  if (!datetime) return ''
  // 处理数组格式 [year, month, day, hour, minute, second]
  if (Array.isArray(datetime)) {
    const [year, month = 1, day = 1, hour = 0, minute = 0, second = 0] = datetime
    const date = new Date(year, month - 1, day, hour, minute, second)
    return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
  }
  return dayjs(datetime).format('YYYY-MM-DD HH:mm:ss')
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'primary', 2: 'success', 3: 'danger' }
  return map[status] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    let res
    if (activeTab.value === 'manage') {
      res = await getTrainingPage(queryParams)
    } else {
      res = await getMyTraining(queryParams)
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
    title: '',
    content: '',
    lecturer: '',
    location: '',
    startTime: null,
    endTime: null,
    participantIds: []
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  currentTraining.value = row
  detailDialogVisible.value = true
}

const handleSign = async (row) => {
  try {
    await signTraining(row.id)
    ElMessage.success('签到成功')
    getList()
  } catch (e) {
    console.error(e)
  }
}

const handleStart = async (row) => {
  try {
    await updateTrainingStatus(row.id, 1)
    ElMessage.success('培训已开始')
    getList()
  } catch (e) {
    console.error(e)
  }
}

const handleEnd = async (row) => {
  try {
    await updateTrainingStatus(row.id, 2)
    ElMessage.success('培训已结束')
    getList()
  } catch (e) {
    console.error(e)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此培训吗？', '提示', { type: 'warning' })
    await deleteTraining(row.id)
    ElMessage.success('删除成功')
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
    const data = {
      ...form,
      startTime: form.startTime ? dayjs(form.startTime).format('YYYY-MM-DDTHH:mm:ss') : null,
      endTime: form.endTime ? dayjs(form.endTime).format('YYYY-MM-DDTHH:mm:ss') : null
    }

    if (isEdit.value) {
      await updateTraining(data)
    } else {
      await createTraining(data)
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
