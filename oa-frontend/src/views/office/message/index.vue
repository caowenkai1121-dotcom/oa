<template>
  <div class="page-container">
    <!-- 标签页 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="全部消息" name="all" />
      <el-tab-pane label="未读消息" name="unread" />
      <el-tab-pane label="已读消息" name="read" />
    </el-tabs>

    <!-- 操作栏 -->
    <div class="table-bar">
      <el-select v-model="queryParams.msgType" placeholder="消息类型" clearable style="width: 120px;" @change="getList">
        <el-option label="系统消息" :value="1" />
        <el-option label="审批提醒" :value="2" />
        <el-option label="会议提醒" :value="3" />
        <el-option label="任务提醒" :value="4" />
        <el-option label="公文提醒" :value="5" />
      </el-select>
      <el-button type="primary" @click="handleMarkAllRead" style="margin-left: 20px;">全部已读</el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe @row-click="handleRead">
      <el-table-column width="60">
        <template #default="{ row }">
          <el-badge v-if="row.isRead === 0" is-dot />
        </template>
      </el-table-column>
      <el-table-column prop="title" label="消息标题" min-width="200">
        <template #default="{ row }">
          <span :style="{ fontWeight: row.isRead === 0 ? 'bold' : 'normal' }">{{ row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="msgTypeText" label="类型" width="100">
        <template #default="{ row }">
          <el-tag size="small" :type="getMsgTypeStyle(row.msgType)">{{ row.msgTypeText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="senderName" label="发送人" width="100" />
      <el-table-column prop="createTime" label="时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button type="danger" link @click.stop="handleDelete(row)">删除</el-button>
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

    <!-- 消息详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="消息详情" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="消息标题">{{ currentMessage.title }}</el-descriptions-item>
        <el-descriptions-item label="消息类型">
          <el-tag size="small" :type="getMsgTypeStyle(currentMessage.msgType)">{{ currentMessage.msgTypeText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发送人">{{ currentMessage.senderName }}</el-descriptions-item>
        <el-descriptions-item label="发送时间">{{ formatDateTime(currentMessage.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="消息内容">{{ currentMessage.content }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyMessages, markAsRead, markAllAsRead, deleteMessage } from '@/api/message'
import { formatDateTime } from '@/utils/format'

const activeTab = ref('all')
const loading = ref(false)
const detailDialogVisible = ref(false)
const currentMessage = ref({})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  isRead: null,
  msgType: null
})

const tableData = ref([])
const total = ref(0)

const getMsgTypeStyle = (msgType) => {
  const map = { 1: 'info', 2: 'warning', 3: 'primary', 4: 'success', 5: 'danger' }
  return map[msgType] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getMyMessages(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  queryParams.pageNum = 1
  if (activeTab.value === 'unread') {
    queryParams.isRead = 0
  } else if (activeTab.value === 'read') {
    queryParams.isRead = 1
  } else {
    queryParams.isRead = null
  }
  getList()
}

const handleRead = async (row) => {
  currentMessage.value = row
  detailDialogVisible.value = true
  if (row.isRead === 0) {
    try {
      await markAsRead(row.id)
      row.isRead = 1
    } catch (e) {
      console.error(e)
    }
  }
}

const handleMarkAllRead = async () => {
  try {
    await ElMessageBox.confirm('确定要将所有消息标记为已读吗？', '提示', { type: 'warning' })
    await markAllAsRead()
    ElMessage.success('已全部标记为已读')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此消息吗？', '提示', { type: 'warning' })
    await deleteMessage(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => {
  getList()
})
</script>
