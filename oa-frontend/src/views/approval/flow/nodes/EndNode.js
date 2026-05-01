import { CircleNode, CircleNodeModel } from '@logicflow/core'

class EndNodeModel extends CircleNodeModel {
  initNodeData(data) {
    super.initNodeData(data)
    this.r = 30
  }

  getNodeStyle() {
    const style = super.getNodeStyle()
    style.fill = '#ECEFF1'
    style.stroke = '#607D8B'
    style.strokeWidth = 2
    return style
  }

  getTextStyle() {
    const style = super.getTextStyle()
    style.fontSize = 12
    style.color = '#455A64'
    return style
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
  type: 'end',
  view: CircleNode,
  model: EndNodeModel
}
