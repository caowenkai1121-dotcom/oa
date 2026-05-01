import { DiamondNode, DiamondNodeModel } from '@logicflow/core'

class ConditionNodeModel extends DiamondNodeModel {
  initNodeData(data) {
    super.initNodeData(data)
    // DiamondNodeModel 使用 rx 和 ry 来定义大小，width 和 height 是计算属性
    this.rx = 70  // 半宽
    this.ry = 50  // 半高
  }

  getNodeStyle() {
    const style = super.getNodeStyle()
    style.fill = '#FFF3E0'
    style.stroke = '#FF9800'
    style.strokeWidth = 2
    return style
  }

  getTextStyle() {
    const style = super.getTextStyle()
    style.fontSize = 12
    style.color = '#E65100'
    style.overflowMode = 'autoWrap'
    style.lineHeight = 1.4
    return style
  }

  getAnchorStyle(anchorInfo) {
    return {
      stroke: '#FF9800',
      fill: '#fff',
      r: 4,
      hover: {
        fill: '#FF9800',
        fillOpacity: 0.5,
        stroke: '#FF9800',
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

  // 获取默认的锚点数量（条件分支需要多个输出锚点）
  getDefaultAnchor() {
    const { x, y, width, height } = this
    return [
      { x: x, y: y - height / 2, id: 'top' },           // 上方锚点
      { x: x, y: y + height / 2, id: 'bottom' },        // 下方锚点（默认出口）
      { x: x - width / 2, y: y, id: 'left' },           // 左侧锚点（分支1）
      { x: x + width / 2, y: y, id: 'right' }           // 右侧锚点（分支2）
    ]
  }
}

export default {
  type: 'condition',
  view: DiamondNode,
  model: ConditionNodeModel
}
