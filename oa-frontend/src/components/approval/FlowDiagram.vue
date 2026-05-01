<template>
  <div class="flow-diagram">
    <div ref="canvasRef" class="canvas"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import LogicFlow from '@logicflow/core'
import '@logicflow/core/dist/index.css'

import { customNodes } from '@/views/approval/flow/nodes'

const props = defineProps({
  // 流程配置JSON
  flowConfig: {
    type: String,
    default: ''
  },
  // 当前节点ID列表（用于高亮）
  currentNodeIds: {
    type: Array,
    default: () => []
  },
  // 已完成节点ID列表
  completedNodeIds: {
    type: Array,
    default: () => []
  }
})

const canvasRef = ref(null)
let lf = null

// 初始化LogicFlow
const initLogicFlow = () => {
  if (!canvasRef.value) {
    console.error('Canvas container not found')
    return
  }

  lf = new LogicFlow({
    container: canvasRef.value,
    grid: false,
    isSilentMode: true, // 只读模式
    stopScrollGraph: true,
    stopZoomGraph: true,
    style: {
      edgeText: {
        overflowMode: 'autoWrap'
      }
    }
  })

  // 注册自定义节点
  customNodes.forEach(node => {
    lf.register(node)
  })

  // 设置默认边样式
  lf.setDefaultEdgeType('polyline')

  // 渲染流程图
  renderFlow()
}

// 渲染流程图
const renderFlow = () => {
  if (!props.flowConfig || !lf) return

  try {
    const graphData = JSON.parse(props.flowConfig)

    // 设置节点样式（根据状态）
    graphData.nodes = graphData.nodes.map(node => {
      const isCompleted = props.completedNodeIds.includes(node.id)
      const isCurrent = props.currentNodeIds.includes(node.id)

      let nodeStyle = {}
      if (isCurrent) {
        nodeStyle = {
          fill: '#FFF3E0',
          stroke: '#FF9800',
          strokeWidth: 3
        }
      } else if (isCompleted) {
        nodeStyle = {
          fill: '#E8F5E9',
          stroke: '#4CAF50',
          strokeWidth: 2
        }
      }

      return {
        ...node,
        properties: {
          ...node.properties,
          style: nodeStyle
        }
      }
    })

    lf.render(graphData)
    lf.fitView(20)
  } catch (e) {
    console.error('渲染流程图失败:', e)
  }
}

// 监听flowConfig变化
watch(() => props.flowConfig, () => {
  if (lf) {
    renderFlow()
  }
})

onMounted(async () => {
  await nextTick()
  initLogicFlow()
})

onUnmounted(() => {
  if (lf) {
    lf.destroy()
  }
})
</script>

<style scoped>
.flow-diagram {
  background: #f5f7fa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}

.canvas {
  width: 100%;
  height: 300px;
}
</style>
