<template>
  <div class="approval-action">
    <el-form :model="form" label-position="top">
      <el-form-item label="审批意见">
        <el-input
          v-model="form.opinion"
          type="textarea"
          :rows="3"
          placeholder="请输入审批意见（选填）"
        />
      </el-form-item>
    </el-form>

    <div class="action-buttons">
      <el-button type="success" @click="handleAction(1)" :loading="loading">
        <el-icon><Check /></el-icon> 同意
      </el-button>
      <el-button type="danger" @click="handleAction(2)" :loading="loading">
        <el-icon><Close /></el-icon> 拒绝
      </el-button>
      <el-button type="warning" @click="showBackDialog = true" :loading="loading">
        <el-icon><Back /></el-icon> 退回
      </el-button>
      <el-button type="primary" @click="showDelegateDialog = true" :loading="loading">
        <el-icon><Right /></el-icon> 转交
      </el-button>
      <el-button @click="showAddSignerDialog = true" :loading="loading">
        <el-icon><Plus /></el-icon> 加签
      </el-button>
    </div>

    <!-- 退回对话框 -->
    <el-dialog v-model="showBackDialog" title="退回申请" width="400px">
      <el-form-item label="退回到">
        <el-select v-model="form.backNodeId" placeholder="选择退回节点" style="width: 100%">
          <el-option label="发起人" :value="null" />
          <el-option v-for="node in backNodes" :key="node.nodeId" :label="node.nodeName" :value="node.nodeId" />
        </el-select>
      </el-form-item>
      <template #footer>
        <el-button @click="showBackDialog = false">取消</el-button>
        <el-button type="warning" @click="handleAction(3)">确认退回</el-button>
      </template>
    </el-dialog>

    <!-- 转交对话框 -->
    <el-dialog v-model="showDelegateDialog" title="转交审批" width="400px">
      <el-form-item label="转交给">
        <el-select v-model="form.delegateUserId" placeholder="选择转交目标用户" filterable style="width: 100%">
          <el-option v-for="user in userList" :key="user.id" :label="user.realName" :value="user.id" />
        </el-select>
      </el-form-item>
      <template #footer>
        <el-button @click="showDelegateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAction(4)">确认转交</el-button>
      </template>
    </el-dialog>

    <!-- 加签对话框 -->
    <el-dialog v-model="showAddSignerDialog" title="加签" width="400px">
      <el-form-item label="加签人员">
        <el-select v-model="form.addUserIds" placeholder="选择加签人员" multiple filterable style="width: 100%">
          <el-option v-for="user in userList" :key="user.id" :label="user.realName" :value="user.id" />
        </el-select>
      </el-form-item>
      <template #footer>
        <el-button @click="showAddSignerDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAction(5)">确认加签</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, defineProps, defineEmits } from 'vue'
import { ElMessage } from 'element-plus'
import { Check, Close, Back, Right, Plus } from '@element-plus/icons-vue'
import { executeAction } from '@/api/approval'

const props = defineProps({
  taskId: {
    type: Number,
    required: true
  },
  userList: {
    type: Array,
    default: () => []
  },
  backNodes: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['success'])

const loading = ref(false)
const showBackDialog = ref(false)
const showDelegateDialog = ref(false)
const showAddSignerDialog = ref(false)

const form = reactive({
  opinion: '',
  backNodeId: null,
  delegateUserId: null,
  addUserIds: []
})

const handleAction = async (action) => {
  if (action === 4 && !form.delegateUserId) {
    ElMessage.warning('请选择转交目标用户')
    return
  }
  if (action === 5 && (!form.addUserIds || form.addUserIds.length === 0)) {
    ElMessage.warning('请选择加签人员')
    return
  }

  loading.value = true
  try {
    await executeAction({
      taskId: props.taskId,
      action,
      opinion: form.opinion,
      backNodeId: form.backNodeId,
      delegateUserId: form.delegateUserId,
      addUserIds: form.addUserIds
    })
    ElMessage.success('操作成功')
    showBackDialog.value = false
    showDelegateDialog.value = false
    showAddSignerDialog.value = false
    emit('success')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 15px;
}
</style>
