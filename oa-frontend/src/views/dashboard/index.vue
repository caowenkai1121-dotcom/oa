<template>
  <div class="dashboard">
    <!-- 欢迎信息 -->
    <el-card class="welcome-card" shadow="never">
      <div class="welcome-content">
        <div class="welcome-text">
          <h2>您好，{{ userStore.realName }}！</h2>
          <p>今天是{{ currentDate }}，祝您工作愉快！</p>
        </div>
        <div class="weather">
          <el-icon size="40"><Sunny /></el-icon>
          <span>晴 · 25℃</span>
        </div>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <div class="dashboard-stats">
      <el-card shadow="hover" class="stat-card-item">
        <div class="stat-content">
          <div class="stat-icon" style="background: #409eff;">
            <el-icon size="30"><EditPen /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.todoCount }}</div>
            <div class="stat-label">待办事项</div>
          </div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card-item">
        <div class="stat-content">
          <div class="stat-icon" style="background: #67c23a;">
            <el-icon size="30"><List /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.taskCount }}</div>
            <div class="stat-label">进行中任务</div>
          </div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card-item">
        <div class="stat-content">
          <div class="stat-icon" style="background: #e6a23c;">
            <el-icon size="30"><ChatDotRound /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.meetingCount }}</div>
            <div class="stat-label">今日会议</div>
          </div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card-item">
        <div class="stat-content">
          <div class="stat-icon" style="background: #f56c6c;">
            <el-icon size="30"><Message /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.messageCount }}</div>
            <div class="stat-label">未读消息</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 内容区域 -->
    <el-row :gutter="20">
      <!-- 待办事项 -->
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>我的待办</span>
              <el-button type="primary" link @click="goApproval">查看更多</el-button>
            </div>
          </template>
          <div class="todo-list">
            <div v-for="item in todoList" :key="item.id" class="todo-item">
              <div class="todo-content">
                <div class="todo-title">
                  <el-tag :type="getUrgentType(item.urgentLevel)" size="small">
                    {{ getUrgentText(item.urgentLevel) }}
                  </el-tag>
                  {{ item.title }}
                </div>
                <div class="todo-meta">
                  <span>{{ item.applicantName }}</span>
                  <span>{{ formatDateTime(item.createTime) }}</span>
                </div>
              </div>
              <el-button type="primary" size="small" @click="handleApproval(item)">处理</el-button>
            </div>
            <el-empty v-if="todoList.length === 0" description="暂无待办事项" />
          </div>
        </el-card>
      </el-col>

      <!-- 快捷入口 -->
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>快捷入口</span>
          </template>
          <div class="quick-entry">
            <div class="entry-item" @click="goPage('/approval/leave')">
              <el-icon size="30" color="#409eff"><Calendar /></el-icon>
              <span>请假申请</span>
            </div>
            <div class="entry-item" @click="goPage('/approval/overtime')">
              <el-icon size="30" color="#67c23a"><Clock /></el-icon>
              <span>加班申请</span>
            </div>
            <div class="entry-item" @click="goPage('/approval/travel')">
              <el-icon size="30" color="#e6a23c"><Location /></el-icon>
              <span>出差申请</span>
            </div>
            <div class="entry-item" @click="goPage('/approval/expense')">
              <el-icon size="30" color="#f56c6c"><Money /></el-icon>
              <span>报销申请</span>
            </div>
            <div class="entry-item" @click="goPage('/office/schedule')">
              <el-icon size="30" color="#909399"><Calendar /></el-icon>
              <span>日程管理</span>
            </div>
            <div class="entry-item" @click="goPage('/office/task')">
              <el-icon size="30" color="#409eff"><List /></el-icon>
              <span>任务管理</span>
            </div>
            <div class="entry-item" @click="goPage('/office/meeting')">
              <el-icon size="30" color="#67c23a"><ChatDotRound /></el-icon>
              <span>会议管理</span>
            </div>
            <div class="entry-item" @click="goPage('/hr/attendance')">
              <el-icon size="30" color="#e6a23c"><Clock /></el-icon>
              <span>考勤打卡</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 公告通知 -->
    <el-card shadow="never" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>公告通知</span>
          <el-button type="primary" link @click="goDocument">查看更多</el-button>
        </div>
      </template>
      <el-table :data="noticeList" style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="300">
          <template #default="{ row }">
            <el-link type="primary" @click="viewNotice(row)">{{ row.title }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="docTypeName" label="类型" width="120" />
        <el-table-column prop="deptName" label="发布部门" width="150" />
        <el-table-column prop="publishTime" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.publishTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getTodoList } from '@/api/approval'
import { getTodayStatus, getAttendanceStatistics } from '@/api/attendance'
import { formatDateTime } from '@/utils/format'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

// 当前日期
const currentDate = computed(() => {
  return dayjs().format('YYYY年MM月DD日 dddd')
})

// 统计数据
const stats = reactive({
  todoCount: 0,
  taskCount: 0,
  meetingCount: 0,
  messageCount: 0
})

// 待办列表
const todoList = ref([])

// 公告列表
const noticeList = ref([])

// 加载统计数据
const loadStats = async () => {
  try {
    // 获取待办数量
    const todoRes = await getTodoList({ pageNum: 1, pageSize: 1 })
    stats.todoCount = todoRes.data?.total || 0
  } catch (e) {
    console.error(e)
  }
}

// 加载待办列表
const loadTodoList = async () => {
  try {
    const res = await getTodoList({ pageNum: 1, pageSize: 5 })
    todoList.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

// 获取紧急程度类型
const getUrgentType = (level) => {
  const map = { 1: 'info', 2: 'warning', 3: 'danger' }
  return map[level] || 'info'
}

// 获取紧急程度文本
const getUrgentText = (level) => {
  const map = { 1: '普通', 2: '紧急', 3: '非常紧急' }
  return map[level] || '普通'
}

// 跳转页面
const goPage = (path) => {
  router.push(path)
}

// 跳转审批
const goApproval = () => {
  router.push('/approval/todo')
}

// 跳转公文
const goDocument = () => {
  router.push('/document/view')
}

// 处理审批
const handleApproval = (item) => {
  router.push('/approval/todo')
}

// 查看公告
const viewNotice = (row) => {
  router.push('/document/view')
}

onMounted(() => {
  loadStats()
  loadTodoList()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .welcome-card {
    margin-bottom: 20px;

    .welcome-content {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .welcome-text {
        h2 {
          margin: 0 0 10px;
          font-size: 24px;
        }

        p {
          margin: 0;
          color: #909399;
        }
      }

      .weather {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: 18px;
        color: #606266;
      }
    }
  }

  .dashboard-stats {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 20px;

    @media (max-width: 1200px) {
      grid-template-columns: repeat(2, 1fr);
    }

    .stat-card-item {
      .stat-content {
        display: flex;
        align-items: center;
        padding: 10px;

        .stat-icon {
          width: 60px;
          height: 60px;
          border-radius: 10px;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #fff;
        }

        .stat-info {
          margin-left: 20px;

          .stat-value {
            font-size: 28px;
            font-weight: bold;
            color: #303133;
          }

          .stat-label {
            font-size: 14px;
            color: #909399;
            margin-top: 5px;
          }
        }
      }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .todo-list {
    .todo-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px solid #ebeef5;

      &:last-child {
        border-bottom: none;
      }

      .todo-content {
        flex: 1;

        .todo-title {
          font-weight: 500;
          margin-bottom: 5px;
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .todo-meta {
          font-size: 12px;
          color: #909399;

          span {
            margin-right: 15px;
          }
        }
      }
    }
  }

  .quick-entry {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;

    .entry-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 20px;
      cursor: pointer;
      border-radius: 8px;
      transition: all 0.3s;

      &:hover {
        background-color: #f5f7fa;
      }

      span {
        margin-top: 10px;
        font-size: 14px;
        color: #606266;
      }
    }
  }
}
</style>
