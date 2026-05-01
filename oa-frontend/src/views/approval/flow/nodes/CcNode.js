import { RectNode, RectNodeModel } from '@logicflow/core'

class CcNodeModel extends RectNodeModel {
  initNodeData(data) {
    super.initNodeData(data)
    this.width = 180
    this.height = 60
    this.radius = 8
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
    style.fontSize = 14
    style.color = '#E65100'
    style.overflowMode = 'autoWrap'
    style.lineHeight = 1.5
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
}

export default {
  type: 'cc',
  view: RectNode,
  model: CcNodeModel
}
