<template>
  <div class="agent-setting-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>审批代理</h2>
        <p>设置代理人后，您的审批任务将自动转交给代理人处理</p>
      </div>
    </div>

    <!-- 当前代理设置 -->
    <el-card class="setting-card">
      <template #header>
        <div class="card-header">
          <span>当前代理设置</span>
          <el-button v-if="!currentAgent.userId" type="primary" @click="handleSetAgent">
            <el-icon><Plus /></el-icon>设置代理人
          </el-button>
          <el-button v-else type="danger" @click="handleCancelAgent">取消代理</el-button>
        </div>
      </template>

      <div v-if="currentAgent.userId" class="agent-info">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="代理人">
            <div class="user-info">
              <el-avatar :size="32">{{ currentAgent.userName?.charAt(0) }}</el-avatar>
              <span>{{ currentAgent.userName }}</span>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="代理时间">
            {{ currentAgent.startDate }} 至 {{ currentAgent.endDate || '无限期' }}
          </el-descriptions-item>
          <el-descriptions-item label="代理范围">
            <el-tag v-if="currentAgent.scope === 'all'">全部审批</el-tag>
            <el-tag v-else type="warning">指定类型</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="代理原因" :span="3">
            {{ currentAgent.reason || '无' }}
          </el-descriptions-item>
          <el-descriptions-item label="设置时间" :span="3">
            {{ formatDateTime(currentAgent.createTime) }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="agent-stats">
          <el-statistic title="已代理审批数" :value="currentAgent.proxyCount || 0">
            <template #suffix>次</template>
          </el-statistic>
        </div>
      </div>

      <el-empty v-else description="暂未设置代理人">
        <el-button type="primary" @click="handleSetAgent">立即设置</el-button>
      </el-empty>
    </el-card>

    <!-- 代理记录 -->
    <el-card class="records-card">
      <template #header>
        <div class="card-header">
          <span>代理记录</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 260px"
            @change="loadRecords"
          />
        </div>
      </template>

      <el-table :data="recordList" v-loading="loading" border stripe>
        <el-table-column prop="title" label="审批标题" min-width="200">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.title }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="businessTypeText" label="审批类型" width="100" />
        <el-table-column prop="originalApproverName" label="原审批人" width="100" />
        <el-table-column prop="proxyApproverName" label="代理审批人" width="100" />
        <el-table-column prop="actionText" label="审批结果" width="100">
          <template #default="{ row }">
            <el-tag :type="row.action === 1 ? 'success' : 'danger'">
              {{ row.actionText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="proxyTime" label="代理时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.proxyTime) }}
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadRecords"
        @current-change="loadRecords"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 设置代理对话框 -->
    <el-dialog v-model="dialogVisible" title="设置审批代理人" width="550px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="代理人" prop="userId">
          <el-select v-model="form.userId" filterable placeholder="请选择代理人" style="width: 100%">
            <el-option v-for="user in userOptions" :key="user.id" :label="user.realName" :value="user.id">
              <div style="display: flex; align-items: center; gap: 10px;">
                <el-avatar :size="24">{{ user.realName?.charAt(0) }}</el-avatar>
                <span>{{ user.realName }}</span>
                <span style="color: #909399; font-size: 12px;">{{ user.deptName }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="代理时间">
          <el-row :gutter="10" style="width: 100%">
            <el-col :span="11">
              <el-date-picker
                v-model="form.startDate"
                type="date"
                placeholder="开始日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-col>
            <el-col :span="2" style="text-align: center;">至</el-col>
            <el-col :span="11">
              <el-date-picker
                v-model="form.endDate"
                type="date"
                placeholder="结束日期(可选)"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-col>
          </el-row>
          <div class="form-tip">不设置结束日期表示长期代理</div>
        </el-form-item>
        <el-form-item label="代理范围">
          <el-radio-group v-model="form.scope">
            <el-radio label="all">全部审批</el-radio>
            <el-radio label="specified">指定类型</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.scope === 'specified'" label="审批类型">
          <el-select v-model="form.typeIds" multiple placeholder="请选择审批类型" style="width: 100%">
            <el-option v-for="t in typeOptions" :key="t.id" :label="t.typeName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="代理原因">
          <el-input v-model="form.reason" type="textarea" rows="2" placeholder="请输入代理原因（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getAgentSetting, setAgent, cancelAgent, getAgentRecords } from '@/api/approval'
import { getUserPage } from '@/api/user'
import { getEnabledTypes } from '@/api/approval'
import { formatDateTime } from '@/utils/format'

const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)

const currentAgent = reactive({
  userId: null,
  userName: '',
  startDate: '',
  endDate: '',
  scope: 'all',
  reason: '',
  createTime: '',
  proxyCount: 0
})

const dateRange = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})
const recordList = ref([])
const total = ref(0)

const userOptions = ref([])
const typeOptions = ref([])

const form = reactive({
  userId: null,
  startDate: '',
  endDate: '',
  scope: 'all',
  typeIds: [],
  reason: ''
})

const rules = {
  userId: [{ required: true, message: '请选择代理人', trigger: 'change' }]
}

const loadAgentSetting = async () => {
  try {
    const res = await getAgentSetting()
    if (res.data) {
      Object.assign(currentAgent, res.data)
    }
  } catch (e) {
    console.error(e)
  }
}

const loadRecords = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getAgentRecords(params)
    recordList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const loadUsers = async () => {
  try {
    const res = await getUserPage({ pageNum: 1, pageSize: 1000 })
    userOptions.value = res.data?.records || res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadTypes = async () => {
  try {
    const res = await getEnabledTypes()
    typeOptions.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleSetAgent = () => {
  Object.assign(form, {
    userId: null,
    startDate: '',
    endDate: '',
    scope: 'all',
    typeIds: [],
    reason: ''
  })
  dialogVisible.value = true
}

const handleCancelAgent = async () => {
  try {
    await ElMessageBox.confirm('确定要取消审批代理设置吗？取消后代理人将不再处理您的审批任务。', '提示', { type: 'warning' })
    await cancelAgent()
    ElMessage.success('已取消代理设置')
    currentAgent.userId = null
    loadRecords()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleView = (row) => {
  router.push({ path: '/approval/detail', query: { recordId: row.recordId } })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await setAgent(form)
    ElMessage.success('代理设置成功')
    dialogVisible.value = false
    loadAgentSetting()
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadAgentSetting()
  loadRecords()
  loadUsers()
  loadTypes()
})
</script>

<style scoped>
.agent-setting-page {
  padding: 20px;
}

.page-header {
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

.setting-card,
.records-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.agent-info {
  padding: 10px 0;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.agent-stats {
  margin-top: 20px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  text-align: center;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>
