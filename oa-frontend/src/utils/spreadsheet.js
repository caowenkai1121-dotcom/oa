/**
 * x-data-spreadsheet 与 XLSX 之间的数据转换工具
 */
import * as XLSX from 'xlsx'

/**
 * 列号转字母 (0 -> A, 1 -> B, ...)
 */
function colToLetter(col) {
  let letter = ''
  let c = col
  do {
    letter = String.fromCharCode(65 + (c % 26)) + letter
    c = Math.floor(c / 26) - 1
  } while (c >= 0)
  return letter
}

/**
 * 字母转列号 (A -> 0, B -> 1, ...)
 */
function letterToCol(letter) {
  let col = 0
  for (let i = 0; i < letter.length; i++) {
    col = col * 26 + (letter.charCodeAt(i) - 64)
  }
  return col - 1
}

/**
 * 解析 Excel 样式为 x-data-spreadsheet 样式
 */
function parseStyle(cell, styleMap, styleIndexMap) {
  const style = {}

  // 背景色
  if (cell.s && cell.s.fgColor) {
    const rgb = cell.s.fgColor.rgb
    if (rgb) {
      style.bgcolor = `#${rgb.slice(-6)}`
    }
  }

  // 字体样式
  if (cell.s && cell.s.font) {
    const font = cell.s.font
    style.font = {}

    if (font.bold) style.font.bold = true
    if (font.italic) style.font.italic = true
    if (font.name) style.font.name = font.name
    if (font.size) style.font.size = font.size
    if (font.color && font.color.rgb) {
      style.color = `#${font.color.rgb.slice(-6)}`
    }
  }

  // 对齐方式
  if (cell.s && cell.s.alignment) {
    const alignment = cell.s.alignment
    if (alignment.horizontal) style.align = alignment.horizontal
    if (alignment.vertical) style.valign = alignment.vertical
    if (alignment.wrapText) style.textwrap = true
  }

  // 如果没有任何样式，返回 undefined
  if (Object.keys(style).length === 0) {
    return undefined
  }

  // 获取或创建样式索引
  const key = JSON.stringify(style)
  if (styleIndexMap.has(key)) {
    return styleIndexMap.get(key)
  }
  const index = styleMap.length
  styleMap.push(style)
  styleIndexMap.set(key, index)
  return index
}

/**
 * 将 XLSX workbook 转换为 x-data-spreadsheet 格式
 */
export function stox(wb) {
  // 全局样式映射（所有工作表共享）
  const styleMap = []
  const styleIndexMap = new Map()

  const out = []
  wb.SheetNames.forEach(name => {
    const sheet = wb.Sheets[name]
    const rows = {}
    const merges = []

    // 处理合并单元格 - 转换为字符串格式 "A1:B2"
    if (sheet['!merges']) {
      sheet['!merges'].forEach(merge => {
        const startCell = `${colToLetter(merge.s.c)}${merge.s.r + 1}`
        const endCell = `${colToLetter(merge.e.c)}${merge.e.r + 1}`
        merges.push(`${startCell}:${endCell}`)
      })
    }

    // 处理列宽
    const cols = {}
    if (sheet['!cols']) {
      sheet['!cols'].forEach((col, i) => {
        if (col && col.wch) {
          cols[i] = { width: col.wch * 8 }
        }
      })
    }

    // 处理行高
    if (sheet['!rows']) {
      sheet['!rows'].forEach((row, i) => {
        if (row && row.hpt) {
          if (!rows[i]) rows[i] = { cells: {} }
          rows[i].height = row.hpt
        }
      })
    }

    // 遍历所有单元格
    Object.keys(sheet).forEach(key => {
      if (key.startsWith('!')) return

      const cell = sheet[key]
      const match = key.match(/^([A-Z]+)(\d+)$/)
      if (!match) return

      const colLetter = match[1]
      const rowNum = parseInt(match[2]) - 1
      const colNum = letterToCol(colLetter)

      if (!rows[rowNum]) {
        rows[rowNum] = { cells: {} }
      }

      const cellData = {
        text: cell.v !== undefined ? String(cell.v) : ''
      }

      // 解析样式
      const styleIdx = parseStyle(cell, styleMap, styleIndexMap)
      if (styleIdx !== undefined) {
        cellData.style = styleIdx
      }

      rows[rowNum].cells[colNum] = cellData
    })

    // 如果没有数据，创建空行
    if (Object.keys(rows).length === 0) {
      rows[0] = { cells: { 0: { text: '' } } }
    }

    out.push({
      name,
      rows,
      cols,
      merges
    })
  })

  if (out.length === 0) {
    out.push({
      name: 'Sheet1',
      rows: { 0: { cells: { 0: { text: '' } } } },
      merges: []
    })
  }

  // 将样式添加到第一个工作表（x-data-spreadsheet 的约定）
  out[0].styles = styleMap

  return out
}

/**
 * 将 x-data-spreadsheet 格式转换为 XLSX workbook
 */
export function xtos(sdata) {
  const out = XLSX.utils.book_new()

  const sheets = Array.isArray(sdata) ? sdata : (sdata.sheets || [sdata])

  sheets.forEach(xws => {
    // 每个 sheet 可能有自己的 styles
    const styles = xws.styles || sdata.styles || []
    const ws = {}
    const range = { s: { r: 0, c: 0 }, e: { r: 0, c: 0 } }

    if (xws.rows) {
      Object.keys(xws.rows).forEach(R => {
        // 跳过非数字属性（如 'len'）
        if (isNaN(parseInt(R))) return

        const row = xws.rows[R]
        if (row && row.cells) {
          Object.keys(row.cells).forEach(C => {
            const cell = row.cells[C]
            const addr = XLSX.utils.encode_cell({ r: parseInt(R), c: parseInt(C) })

            // 更新范围
            const rNum = parseInt(R)
            const cNum = parseInt(C)
            if (range.s.r > rNum) range.s.r = rNum
            if (range.s.c > cNum) range.s.c = cNum
            if (range.e.r < rNum) range.e.r = rNum
            if (range.e.c < cNum) range.e.c = cNum

            // 设置单元格值
            const xlsxCell = { v: cell.text || '', t: 's' }

            // 应用样式
            if (cell.style !== undefined && styles[cell.style]) {
              const s = styles[cell.style]
              xlsxCell.s = {}

              if (s.bgcolor) {
                xlsxCell.s.fgColor = { rgb: s.bgcolor.replace('#', '') }
              }
              if (s.font) {
                xlsxCell.s.font = {}
                if (s.font.bold) xlsxCell.s.font.bold = true
                if (s.font.italic) xlsxCell.s.font.italic = true
                if (s.font.name) xlsxCell.s.font.name = s.font.name
                if (s.font.size) xlsxCell.s.font.size = s.font.size
              }
              if (s.color) {
                if (!xlsxCell.s.font) xlsxCell.s.font = {}
                xlsxCell.s.font.color = { rgb: s.color.replace('#', '') }
              }
              if (s.align || s.valign) {
                xlsxCell.s.alignment = {}
                if (s.align) xlsxCell.s.alignment.horizontal = s.align
                if (s.valign) xlsxCell.s.alignment.vertical = s.valign
                if (s.textwrap) xlsxCell.s.alignment.wrapText = true
              }
            }

            ws[addr] = xlsxCell
          })
        }
      })
    }

    // 确保至少有一个单元格
    if (range.s.r === 0 && range.s.c === 0 && range.e.r === 0 && range.e.c === 0) {
      ws['A1'] = { v: '', t: 's' }
    }

    ws['!ref'] = XLSX.utils.encode_range(range)

    // 添加合并单元格 - 解析字符串格式 "A1:B2"
    if (xws.merges && xws.merges.length > 0) {
      ws['!merges'] = xws.merges.map(m => {
        if (typeof m === 'string') {
          const parts = m.split(':')
          const start = parts[0].match(/^([A-Z]+)(\d+)$/)
          const end = parts[1]?.match(/^([A-Z]+)(\d+)$/) || start
          return {
            s: { r: parseInt(start[2]) - 1, c: letterToCol(start[1]) },
            e: { r: parseInt(end[2]) - 1, c: letterToCol(end[1]) }
          }
        }
        return m
      })
    }

    XLSX.utils.book_append_sheet(out, ws, xws.name || 'Sheet1')
  })

  return out
}
