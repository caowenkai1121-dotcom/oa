<template>
  <div class="approval-timeline">
    <div v-for="(node, index) in timeline" :key="node.nodeId" class="timeline-item">
      <div class="timeline-left">
        <div class="timeline-icon" :class="getNodeStatusClass(node.nodeStatus)">
          <el-icon v-if="node.nodeStatus === 2"><Check /></el-icon>
          <el-icon v-else-if="node.nodeStatus === 1"><Loading /></el-icon>
          <span v-else>{{ index + 1 }}</span>
        </div>
        <div v-if="index < timeline.length - 1" class="timeline-line" :class="{ active: node.nodeStatus === 2 }"></div>
      </div>
      <div class="timeline-content">
        <div class="node-header">
          <span class="node-name">{{ node.nodeName }}</span>
          <el-tag :type="getNodeStatusType(node.nodeStatus)" size="small">
            {{ node.nodeStatusText }}
          </el-tag>
          <el-tag v-if="node.nodeMode && node.nodeMode !== 1" type="info" size="small">
            {{ node.nodeModeText }}
          </el-tag>
        </div>
        <div class="node-approvers">
          <div v-for="approver in node.approvers" :key="approver.userId" class="approver-item">
            <div class="approver-avatar">
              <el-avatar :size="32">{{ approver.userName?.charAt(0) }}</el-avatar>
            </div>
            <div class="approver-info">
              <div class="approver-name">
                {{ approver.userName }}
                <el-tag v-if="approver.delegateFromName" type="warning" size="small">
                  代 {{ approver.delegateFromName }}
                </el-tag>
              </div>
              <div class="approver-status">
                <span :class="getTaskStatusClass(approver.taskStatus)">
                  {{ approver.taskStatusText }}
                </span>
                <span v-if="approver.actionText" class="action-text">
                  - {{ approver.actionText }}
                </span>
                <span v-if="approver.opinion" class="opinion-text">
                  "{{ approver.opinion }}"
                </span>
              </div>
              <div v-if="approver.finishTime" class="approver-time">
                {{ formatDateTime(approver.finishTime) }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Check, Loading } from '@element-plus/icons-vue'
import { formatDateTime } from '@/utils/format'

defineProps({
  timeline: {
    type: Array,
    default: () => []
  }
})

const getNodeStatusClass = (status) => {
  switch (status) {
    case 2: return 'completed'
    case 1: return 'processing'
    default: return 'pending'
  }
}

const getNodeStatusType = (status) => {
  switch (status) {
    case 2: return 'success'
    case 1: return 'warning'
    default: return 'info'
  }
}

const getTaskStatusClass = (status) => {
  switch (status) {
    case 1: return 'status-done'
    case 2: return 'status-delegate'
    case 3: return 'status-cancel'
    default: return 'status-pending'
  }
}
</script>

<style scoped>
.approval-timeline {
  padding: 10px 0;
}

.timeline-item {
  display: flex;
  padding-bottom: 20px;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-left {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 15px;
}

.timeline-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
}

.timeline-icon.pending {
  background: #e4e7ed;
  color: #909399;
}

.timeline-icon.processing {
  background: #e6a23c;
  color: #fff;
}

.timeline-icon.completed {
  background: #67c23a;
  color: #fff;
}

.timeline-line {
  width: 2px;
  flex: 1;
  margin-top: 5px;
  background: #e4e7ed;
}

.timeline-line.active {
  background: #67c23a;
}

.timeline-content {
  flex: 1;
}

.node-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.node-name {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.node-approvers {
  padding-left: 10px;
}

.approver-item {
  display: flex;
  align-items: flex-start;
  padding: 8px 0;
  border-bottom: 1px solid #f2f6fc;
}

.approver-item:last-child {
  border-bottom: none;
}

.approver-info {
  margin-left: 10px;
}

.approver-name {
  font-size: 14px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 5px;
}

.approver-status {
  font-size: 12px;
  color: #909399;
  margin-top: 3px;
}

.status-done {
  color: #67c23a;
}

.status-pending {
  color: #e6a23c;
}

.status-delegate {
  color: #409eff;
}

.status-cancel {
  color: #909399;
}

.action-text {
  color: #409eff;
}

.opinion-text {
  color: #606266;
  font-style: italic;
}

.approver-time {
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 3px;
}
</style>
