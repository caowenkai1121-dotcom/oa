<template>
  <div class="flow-designer">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>返回
        </el-button>
        <el-input
          v-model="flowName"
          placeholder="流程名称"
          style="width: 200px; margin-left: 15px"
          size="small"
        />
      </div>
      <div class="toolbar-center">
        <el-button-group>
          <el-button size="small" @click="handleUndo" title="撤销">
            <el-icon><RefreshLeft /></el-icon>
          </el-button>
          <el-button size="small" @click="handleRedo" title="重做">
            <el-icon><RefreshRight /></el-icon>
          </el-button>
          <el-button size="small" @click="handleZoomIn" title="放大">
            <el-icon><ZoomIn /></el-icon>
          </el-button>
          <el-button size="small" @click="handleZoomOut" title="缩小">
            <el-icon><ZoomOut /></el-icon>
          </el-button>
          <el-button size="small" @click="handleResetZoom" title="适应画布">
            <el-icon><FullScreen /></el-icon>
          </el-button>
        </el-button-group>
      </div>
      <div class="toolbar-right">
        <el-button @click="handlePreview">预览</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </div>
    </div>

    <div class="design-container">
      <!-- 左侧节点面板 -->
      <div class="node-panel">
        <div class="panel-title">节点类型</div>
        <div class="node-list">
          <div
            class="node-item"
            v-for="node in nodeTypes"
            :key="node.type"
            draggable="true"
            @dragstart="handleDragStart($event, node)"
          >
            <div class="node-icon" :style="{ background: node.color }">
              <el-icon><component :is="node.icon" /></el-icon>
            </div>
            <span class="node-text">{{ node.label }}</span>
          </div>
        </div>
      </div>

      <!-- 中间画布 -->
      <div class="canvas-wrapper">
        <div ref="canvasRef" class="canvas" @drop="handleDrop" @dragover.prevent></div>
      </div>

      <!-- 右侧配置面板 -->
      <div v-if="selectedNode" class="config-panel">
        <div class="panel-header">
          <span>节点配置</span>
          <div class="panel-header-actions">
            <el-button
              v-if="canDeleteNode"
              type="danger"
              link
              @click="handleDeleteNode"
            >
              <el-icon><Delete /></el-icon>删除
            </el-button>
            <el-button type="primary" link @click="selectedNode = null">关闭</el-button>
          </div>
        </div>
        <div class="panel-body">
          <el-form :model="nodeConfig" label-width="80px" size="small">
            <el-form-item label="节点名称">
              <el-input v-model="nodeConfig.textValue" placeholder="请输入节点名称" @change="updateNodeName" />
            </el-form-item>

            <template v-if="nodeConfig.type === 'approval'">
              <el-form-item label="审批方式">
                <el-select v-model="nodeConfig.properties.nodeMode" style="width: 100%" @change="updateNodeProperties">
                  <el-option label="单人审批" :value="1" />
                  <el-option label="会签（所有人同意）" :value="2" />
                  <el-option label="或签（任意一人同意）" :value="3" />
                  <el-option label="依次审批" :value="4" />
                </el-select>
              </el-form-item>
              <el-form-item label="审批人类型">
                <el-select v-model="nodeConfig.properties.approverType" style="width: 100%" @change="updateNodeProperties">
                  <el-option label="指定人员" :value="1" />
                  <el-option label="部门负责人" :value="2" />
                  <el-option label="角色" :value="3" />
                </el-select>
              </el-form-item>
              <el-form-item label="审批人" v-if="nodeConfig.properties.approverType === 1">
                <el-select
                  v-model="nodeConfig.properties.approverIds"
                  multiple
                  filterable
                  placeholder="选择审批人"
                  style="width: 100%"
                  @change="updateNodeProperties"
                >
                  <el-option
                    v-for="user in userList"
                    :key="user.id"
                    :label="user.realName"
                    :value="user.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="超时时间">
                <el-input-number v-model="nodeConfig.properties.timeoutHours" :min="0" style="width: 100%" @change="updateNodeProperties" />
                <span class="form-tip">小时（0表示不超时）</span>
              </el-form-item>
            </template>

            <template v-if="nodeConfig.type === 'cc'">
              <el-form-item label="抄送人">
                <el-select
                  v-model="nodeConfig.properties.approverIds"
                  multiple
                  filterable
                  placeholder="选择抄送人"
                  style="width: 100%"
                  @change="updateNodeProperties"
                >
                  <el-option
                    v-for="user in userList"
                    :key="user.id"
                    :label="user.realName"
                    :value="user.id"
                  />
                </el-select>
              </el-form-item>
            </template>

            <template v-if="nodeConfig.type === 'condition'">
              <el-form-item label="条件名称">
                <el-input v-model="nodeConfig.textValue" placeholder="条件名称" @change="updateNodeName" />
              </el-form-item>
              <el-form-item label="条件表达式">
                <el-input
                  v-model="nodeConfig.properties.conditionExpr"
                  type="textarea"
                  :rows="4"
                  placeholder="格式: 节点ID:条件表达式&#10;例如: node_1:duration>3;node_2:duration<=3"
                  @change="updateNodeProperties"
                />
                <div class="condition-tips">
                  <p><strong>格式说明：</strong></p>
                  <p>节点ID:条件表达式;节点ID:条件表达式</p>
                  <p><strong>支持的变量：</strong></p>
                  <p>• duration: 请假时长(天)</p>
                  <p>• amount: 金额</p>
                  <p>• deptId: 部门ID</p>
                  <p><strong>支持的运算符：</strong></p>
                  <p>• >, <, >=, <=, =, !=</p>
                  <p><strong>注意：</strong>节点ID需要填写后续审批节点的ID</p>
                </div>
              </el-form-item>
            </template>

            <template v-if="nodeConfig.type === 'parallel'">
              <el-form-item label="汇聚方式">
                <el-select v-model="nodeConfig.properties.joinType" style="width: 100%" @change="updateNodeProperties">
                  <el-option label="全部完成汇聚" :value="1" />
                  <el-option label="任一完成汇聚" :value="2" />
                </el-select>
              </el-form-item>
            </template>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, RefreshLeft, RefreshRight, ZoomIn, ZoomOut, FullScreen, User, Message, CircleCheck, Share, Grid, Delete } from '@element-plus/icons-vue'
import LogicFlow from '@logicflow/core'
import '@logicflow/core/dist/index.css'
import '@logicflow/extension/lib/index.css'

import { customNodes } from './nodes'
import { getFlowDetail, createFlow, updateFlow } from '@/api/approval'
import { getUserList } from '@/api/user'

const route = useRoute()
const router = useRouter()

const canvasRef = ref(null)
const saving = ref(false)
const flowId = ref(null)
const flowName = ref('')
const userList = ref([])
const selectedNode = ref(null)
const nodeConfig = ref({ properties: {} })
const canDeleteNode = ref(false)

let lf = null

// 节点类型配置
const nodeTypes = [
  { type: 'start', label: '开始节点', icon: 'CircleCheck', color: '#4CAF50', draggable: false },
  { type: 'approval', label: '审批节点', icon: 'User', color: '#2196F3', draggable: true },
  { type: 'cc', label: '抄送节点', icon: 'Message', color: '#FF9800', draggable: true },
  { type: 'condition', label: '条件分支', icon: 'Share', color: '#FF9800', draggable: true },
  { type: 'parallel', label: '并行网关', icon: 'Grid', color: '#4CAF50', draggable: true },
  { type: 'end', label: '结束节点', icon: 'CircleCheck', color: '#607D8B', draggable: false }
]

// 初始化LogicFlow
const initLogicFlow = () => {
  if (!canvasRef.value) {
    console.error('Canvas container not found')
    return
  }

  lf = new LogicFlow({
    container: canvasRef.value,
    grid: true,
    keyboard: {
      enabled: true
    },
    style: {
      edgeText: {
        overflowMode: 'autoWrap'
      }
    },
    // 允许节点文字可编辑
    nodeTextDraggable: false,
    edgeTextDraggable: false
  })

  // 调试：暴露到全局
  window.__LF__ = lf

  // 注册自定义节点
  customNodes.forEach(node => {
    lf.register(node)
  })

  // 设置默认边样式
  lf.setDefaultEdgeType('polyline')

  // 监听节点点击事件
  lf.on('node:click', ({ data }) => {
    if (data.type !== 'start' && data.type !== 'end') {
      selectedNode.value = data
      canDeleteNode.value = true // 允许删除非开始/结束节点
      nodeConfig.value = {
        ...data,
        textValue: data.text?.value || data.text || '',
        properties: {
          nodeMode: data.properties?.nodeMode || 1,
          approverType: data.properties?.approverType || 1,
          approverIds: data.properties?.approverIds || [],
          timeoutHours: data.properties?.timeoutHours || 0,
          conditionExpr: data.properties?.conditionExpr || '',
          joinType: data.properties?.joinType || 1
        }
      }
    } else {
      // 点击开始或结束节点时，不允许删除
      selectedNode.value = data
      canDeleteNode.value = false
      nodeConfig.value = {
        ...data,
        textValue: data.text?.value || data.text || '',
        properties: data.properties || {}
      }
    }
  })

  // 监听节点拖拽事件，更新选中节点的数据
  lf.on('node:dnd-add', ({ data }) => {
    // 节点拖拽后更新配置
    if (selectedNode.value && selectedNode.value.id === data.id) {
      selectedNode.value = data
    }
  })

  // 监听节点移动事件 - 更新选中节点数据
  lf.on('node:drag', ({ data }) => {
    // 实时更新选中节点位置
    if (selectedNode.value && selectedNode.value.id === data.id) {
      selectedNode.value = data
    }
    // 注意：LogicFlow 默认会将文字绑定到节点中心，不需要手动设置位置
    // 如果文字位置出现问题，可以在节点模型中检查 textDraggable 设置
  })

  // 监听节点添加事件 - 不需要特殊处理，LogicFlow 自动管理文字位置
  lf.on('node:add', ({ data }) => {
    // LogicFlow 会自动将文字绑定到节点中心
  })

  // 监听画布点击事件
  lf.on('blank:click', () => {
    selectedNode.value = null
    canDeleteNode.value = false
  })

  // 监听键盘删除事件
  lf.on('node:delete', ({ data }) => {
    // 如果删除的是当前选中的节点，清空选中状态
    if (selectedNode.value && selectedNode.value.id === data.id) {
      selectedNode.value = null
      canDeleteNode.value = false
    }
  })

  // 初始化默认节点
  const flowData = {
    nodes: [
      { id: 'start', type: 'start', x: 300, y: 80, text: '发起人' },
      { id: 'end', type: 'end', x: 300, y: 500, text: '结束' }
    ],
    edges: []
  }

  lf.render(flowData)
}

// 拖拽开始
const handleDragStart = (e, node) => {
  if (!node.draggable) {
    ElMessage.warning('开始和结束节点已默认创建')
    return
  }
  e.dataTransfer.setData('nodeType', node.type)
}

// 拖拽放置
const handleDrop = (e) => {
  const nodeType = e.dataTransfer.getData('nodeType')
  if (!nodeType) return

  // 获取画布坐标 - getPointByClient 接收 { x, y } 对象参数
  const point = lf.graphModel.getPointByClient({ x: e.clientX, y: e.clientY })
  const { x, y } = point.canvasOverlayPosition

  const nodeNames = {
    approval: '审批节点',
    cc: '抄送节点',
    condition: '条件分支',
    parallel: '并行网关'
  }

  const nodeProperties = {
    approval: {
      nodeMode: 1,
      approverType: 1,
      approverIds: [],
      timeoutHours: 0
    },
    cc: {
      approverIds: []
    },
    condition: {
      conditionExpr: ''
    },
    parallel: {
      joinType: 1
    }
  }

  // 添加节点，文字作为字符串（LogicFlow会自动将其绑定到节点中心）
  lf.addNode({
    type: nodeType,
    x,
    y,
    text: nodeNames[nodeType],
    properties: nodeProperties[nodeType] || {}
  })
}

// 更新节点名称
const updateNodeName = () => {
  if (!selectedNode.value || !lf) return

  const nodeId = selectedNode.value.id
  const newText = nodeConfig.value.textValue

  // 使用正确的 LogicFlow API 更新节点文字
  lf.updateText(nodeId, newText)
  // 更新选中节点数据
  selectedNode.value = {
    ...selectedNode.value,
    text: newText
  }
}

// 更新节点属性
const updateNodeProperties = () => {
  if (!selectedNode.value || !lf) return

  const properties = { ...nodeConfig.value.properties }
  lf.setProperties(selectedNode.value.id, properties)

  // 同步更新 selectedNode.value 以确保数据一致性
  selectedNode.value = {
    ...selectedNode.value,
    properties: properties
  }
}

// 删除节点
const handleDeleteNode = async () => {
  if (!selectedNode.value || !canDeleteNode.value || !lf) return

  const nodeId = selectedNode.value.id
  const nodeName = nodeConfig.value.textValue || '该节点'

  try {
    await ElMessageBox.confirm(
      `确定要删除节点"${nodeName}"吗？删除后将同时删除与该节点相连的所有连线。`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    // 使用 LogicFlow API 删除节点
    lf.deleteNode(nodeId)

    // 清空选中状态
    selectedNode.value = null
    canDeleteNode.value = false

    ElMessage.success('节点已删除')
  } catch (e) {
    // 用户取消删除
    if (e !== 'cancel') {
      console.error('删除节点失败:', e)
    }
  }
}

// 撤销
const handleUndo = () => {
  lf.undo()
}

// 重做
const handleRedo = () => {
  lf.redo()
}

// 放大
const handleZoomIn = () => {
  lf.zoom(true)
}

// 缩小
const handleZoomOut = () => {
  lf.zoom(false)
}

// 适应画布
const handleResetZoom = () => {
  lf.resetZoom()
  lf.fitView()
}

// 预览
const handlePreview = () => {
  const data = lf.getGraphData()
  console.log('流程数据:', data)
  ElMessage.info('预览功能开发中，请查看控制台输出的流程数据')
}

// 保存
const handleSave = async () => {
  if (!flowName.value) {
    ElMessage.warning('请输入流程名称')
    return
  }

  const graphData = lf.getGraphData()

  // 验证流程 - 需要有开始和结束节点
  const hasStart = graphData.nodes.some(n => n.type === 'start')
  const hasEnd = graphData.nodes.some(n => n.type === 'end')

  if (!hasStart || !hasEnd) {
    ElMessage.warning('流程必须包含开始节点和结束节点')
    return
  }

  // 检查是否有审批节点
  const approvalNodes = graphData.nodes.filter(n => n.type === 'approval' || n.type === 'cc')
  if (approvalNodes.length === 0) {
    ElMessage.warning('请至少添加一个审批节点或抄送节点')
    return
  }

  // 验证节点配置
  for (const node of graphData.nodes) {
    if (node.type === 'approval') {
      const approverIds = node.properties?.approverIds || []
      const approverType = node.properties?.approverType || 1
      if (approverType === 1 && approverIds.length === 0) {
        ElMessage.warning(`审批节点"${node.text?.value || node.text || ''}"未配置审批人`)
        return
      }
    }
    if (node.type === 'cc') {
      const approverIds = node.properties?.approverIds || []
      if (approverIds.length === 0) {
        ElMessage.warning(`抄送节点"${node.text?.value || node.text || ''}"未配置抄送人`)
        return
      }
    }
  }

  saving.value = true
  try {
    // 转换节点数据 - 包含所有节点类型
    const nodes = graphData.nodes
      .filter(n => n.type !== 'start' && n.type !== 'end')
      .map((n, index) => {
        const nodeData = {
          id: n.id,
          name: n.text?.value || n.text || '节点',
          nodeType: n.type === 'cc' ? 2 : (n.type === 'condition' ? 3 : (n.type === 'parallel' ? 4 : 1)),
          nodeMode: n.properties?.nodeMode || 1,
          approverType: n.properties?.approverType || 1,
          approverIds: n.properties?.approverIds || [],
          timeoutHours: n.properties?.timeoutHours || 0,
          conditionExpr: n.properties?.conditionExpr || '',
          joinType: n.properties?.joinType || 1,
          sort: index + 1,
          x: n.x,
          y: n.y
        }
        return nodeData
      })

    const data = {
      id: flowId.value,
      flowName: flowName.value,
      typeId: route.query.typeId || 1,
      flowConfig: JSON.stringify(graphData),
      nodes
    }

    if (flowId.value) {
      await updateFlow(data)
    } else {
      const res = await createFlow(data)
      flowId.value = res.data
    }

    ElMessage.success('保存成功')
    handleBack()
  } finally {
    saving.value = false
  }
}

// 返回
const handleBack = () => {
  router.push('/approval/flow')
}

// 加载流程
const loadFlow = async () => {
  if (!route.query.id) return

  try {
    const res = await getFlowDetail(route.query.id)
    const data = res.data
    flowId.value = data.flow?.id
    flowName.value = data.flow?.flowName

    if (data.flow?.flowConfig) {
      const graphData = JSON.parse(data.flow.flowConfig)
      // 修复：确保加载时文字位置与节点位置同步
      if (graphData.nodes) {
        graphData.nodes.forEach(node => {
          if (node.text && typeof node.text === 'object') {
            // 强制文字位置与节点中心对齐
            node.text.x = node.x
            node.text.y = node.y
          }
        })
      }
      lf.render(graphData)
    } else if (data.nodes?.length) {
      // 兼容旧数据
      const graphData = {
        nodes: [
          { id: 'start', type: 'start', x: 300, y: 80, text: '发起人' }
        ],
        edges: []
      }

      let lastY = 80
      data.nodes.forEach((n, index) => {
        lastY += 100
        graphData.nodes.push({
          id: `node_${index}`,
          type: n.nodeType === 2 ? 'cc' : 'approval',
          x: 300,
          y: lastY,
          text: n.nodeName,
          properties: {
            nodeMode: n.nodeMode,
            approverType: n.approverType,
            approverIds: n.approverIds ? JSON.parse(n.approverIds) : [],
            timeoutHours: n.timeoutHours || 0
          }
        })
      })

      graphData.nodes.push({ id: 'end', type: 'end', x: 300, y: lastY + 100, text: '结束' })
      lf.render(graphData)
    }
  } catch (e) {
    console.error(e)
  }
}

// 加载用户列表
const loadUserList = async () => {
  try {
    const res = await getUserList()
    userList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

onMounted(async () => {
  await nextTick()
  initLogicFlow()
  loadFlow()
  loadUserList()
})

onUnmounted(() => {
  if (lf) {
    lf.destroy()
  }
})
</script>

<style scoped>
.flow-designer {
  height: calc(100vh - 100px);
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.toolbar-left,
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.design-container {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.node-panel {
  width: 180px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  padding: 15px;
}

.panel-title {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e4e7ed;
}

.node-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.node-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  cursor: grab;
  transition: all 0.3s;
}

.node-item:hover {
  border-color: #409eff;
  background: #f0f7ff;
}

.node-icon {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.node-text {
  font-size: 13px;
  color: #303133;
}

.canvas-wrapper {
  flex: 1;
  overflow: hidden;
}

.canvas {
  width: 100%;
  height: 100%;
}

.config-panel {
  width: 300px;
  background: #fff;
  border-left: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #e4e7ed;
  font-weight: 500;
}

.panel-header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.panel-body {
  flex: 1;
  padding: 15px;
  overflow-y: auto;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-left: 10px;
}

.condition-tips {
  margin-top: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
  color: #606266;
}

.condition-tips p {
  margin: 0;
  line-height: 1.8;
}
</style>
