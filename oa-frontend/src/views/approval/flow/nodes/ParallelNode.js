import { RectNode, RectNodeModel } from '@logicflow/core'

class ParallelNodeModel extends RectNodeModel {
  initNodeData(data) {
    super.initNodeData(data)
    this.width = 100
    this.height = 80
    this.radius = 0
  }

  getNodeStyle() {
    const style = super.getNodeStyle()
    style.fill = '#E8F5E9'
    style.stroke = '#4CAF50'
    style.strokeWidth = 3
    return style
  }

  getTextStyle() {
    const style = super.getTextStyle()
    style.fontSize = 12
    style.color = '#2E7D32'
    style.overflowMode = 'autoWrap'
    style.lineHeight = 1.4
    return style
  }

  getAnchorStyle(anchorInfo) {
    return {
      stroke: '#4CAF50',
      fill: '#fff',
      r: 4,
      hover: {
        fill: '#4CAF50',
        fillOpacity: 0.5,
        stroke: '#4CAF50',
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

  // 并行网关需要多个锚点
  getDefaultAnchor() {
    const { x, y, width, height } = this
    return [
      { x: x, y: y - height / 2, id: 'top' },
      { x: x, y: y + height / 2, id: 'bottom' },
      { x: x - width / 2, y: y, id: 'left' },
      { x: x + width / 2, y: y, id: 'right' }
    ]
  }
}

export default {
  type: 'parallel',
  view: RectNode,
  model: ParallelNodeModel
}
