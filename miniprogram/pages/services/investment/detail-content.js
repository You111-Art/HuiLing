const types = {
  '招商政策': { theme: 'policy', title: '政策内容' },
  '涉企事项': { theme: 'service', title: '事项介绍' },
  '营商环境': { theme: 'environment', title: '信息概况' },
  '人才招商': { theme: 'talent', title: '人才项目信息' }
}

// Preserve historical plain text while recognizing explicitly labeled sections.
function formatDetail(row) {
  const type = types[row.category] || { theme: 'policy', title: '详细内容' }
  const sections = []
  const metadata = []
  const links = []
  if (row.publishDate) metadata.push({ label: '发布日期', value: row.publishDate })
  if (/^https?:\/\//.test(row.originalUrl || '')) {
    const host = row.originalUrl.match(/^https?:\/\/([^/]+)/)
    links.push({ url: row.originalUrl, host: host ? host[1] : row.originalUrl, label: '原文来源' })
  }
  const paragraphs = String(row.content || '').replace(/\r\n/g, '\n')
    .replace(/^(?:信息核对日期|发布日期|发布时间|报道时间)[：:][^\n]*(?:\n)?/gm, '').split(/\n\s*\n/)
  const labels = /^(查询方式|办理流程|办理条件|申请条件|申请材料|所需材料|办理时限|办理地点|联系方式|适用对象|支持措施|申报方式|申报时间|政策解读|岗位要求|招聘岗位|人才待遇|报名方式|报名时间|项目介绍|合作方向)[：:]\s*([\s\S]*)$/
  paragraphs.forEach(paragraph => {
    let text = paragraph.trim()
    if (!text) return
    const date = text.match(/^(有效期)[：:]\s*([^\n]+)$/)
    if (date) {
      metadata.push({ label: date[1], value: date[2] })
      return
    }
    text = text.replace(/https?:\/\/[^\s<>]+/g, url => {
      if (!links.some(link => link.url === url)) {
        const host = url.match(/^https?:\/\/([^/]+)/)
        links.push({ url, host: host ? host[1] : url, label: /官方入口/.test(paragraph) ? '官方服务入口' : '原文来源' })
      }
      return ''
    }).replace(/^(原文链接|官方入口|来源链接)[：:]?\s*$/gm, '').trim()
    if (!text) return
    const labeled = text.match(labels)
    const heading = labeled ? labeled[1] : (/^本条为/.test(text) ? '信息说明' : type.title)
    const body = labeled ? labeled[2] : text
    const previous = sections[sections.length - 1]
    if (previous && previous.heading === heading) previous.body += '\n\n' + body
    else sections.push({ heading, body })
  })
  return { ...row, theme: type.theme, sections, metadata, links }
}
module.exports = formatDetail
