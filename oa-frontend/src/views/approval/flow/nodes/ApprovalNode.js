import { RectNode, RectNodeModel } from '@logicflow/core'

class ApprovalNodeModel extends RectNodeModel {
  initNodeData(data) {
    super.initNodeData(data)
    this.width = 180
    this.height = 60
    this.radius = 8
  }

  getNodeStyle() {
    const style = super.getNodeStyle()
    style.fill = '#E3F2FD'
    style.stroke = '#2196F3'
    style.strokeWidth = 2
    return style
  }

  getTextStyle() {
    const style = super.getTextStyle()
    style.fontSize = 14
    style.color = '#1976D2'
    // 确保文字自动换行
    style.overflowMode = 'autoWrap'
    style.lineHeight = 1.5
    return style
  }

  getAnchorStyle(anchorInfo) {
    return {
      stroke: '#2196F3',
      fill: '#fff',
      r: 4,
      hover: {
        fill: '#2196F3',
        fillOpacity: 0.5,
        stroke: '#2196F3',
        r: 6
      }
    }
  }

  // 重写 getData 方法，确保保存时文字位置始终与节点位置一致
  getData() {
    const data = super.getData()
    // 强制文字位置与节点中心对齐
    if (data.text && typeof data.text === 'object') {
      data.text.x = this.x
      data.text.y = this.y
    }
    return data
  }
}

export default {
  type: 'approval',
  view: RectNode,
  model: ApprovalNodeModel
}
