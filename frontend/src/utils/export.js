/**
 * 将数据导出为CSV文件（兼容Excel打开中文）
 * @param {Array} data - 数据数组
 * @param {Array} columns - 列定义 [{key, label}]
 * @param {String} filename - 文件名
 */
export function exportCSV(data, columns, filename = 'export') {
  // BOM头：让Excel正确识别UTF-8中文
  const BOM = '\uFEFF'
  const header = columns.map(c => c.label).join(',')
  const rows = data.map(row =>
    columns.map(c => {
      let val = row[c.key]
      if (val === null || val === undefined) val = ''
      // 转为字符串并处理逗号和换行
      val = String(val).replace(/"/g, '""')
      if (val.includes(',') || val.includes('\n') || val.includes('"')) {
        val = `"${val}"`
      }
      return val
    }).join(',')
  )
  const csv = BOM + header + '\n' + rows.join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `${filename}_${new Date().toISOString().slice(0, 10)}.csv`
  link.click()
  URL.revokeObjectURL(url)
}
