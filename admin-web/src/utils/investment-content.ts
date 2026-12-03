import dayjs from 'dayjs'
import type { SupplementBlock } from '@/api/news'

interface ArticleContent {
  content: string
  supplement?: SupplementBlock[]
  publishDate?: string | null
  originalUrl?: string | null
}

export function articleRequest(article: ArticleContent & { category: string; title: string; source: string }) {
  return {
    category: article.category,
    title: article.title.trim(),
    supplement: article.supplement,
    source: article.source.trim(),
    content: article.content.replace(/^信息核对日期[：:][^\r\n]*(?:\r?\n)?/gm, '').trim(),
    publishDate: article.publishDate || null,
    originalUrl: (article.originalUrl || '').trim()
  }
}

export function splitArticleContent(article: ArticleContent) {
  let publishDate = article.publishDate || null
  let originalUrl = article.originalUrl || ''
  const paragraphs = article.content.replace(/\r\n/g, '\n')
    .replace(/^信息核对日期[：:][^\n]*(?:\n)?/gm, '').split(/\n\s*\n/)
  const content = paragraphs.filter(paragraph => {
    const text = paragraph.trim()
    const date = text.match(/^(?:发布日期|发布时间|报道时间)[：:]\s*(\d{4})[年/-](\d{1,2})[月/-](\d{1,2})日?$/)
    if (date && !publishDate) {
      const candidate = `${date[1]}-${date[2].padStart(2, '0')}-${date[3].padStart(2, '0')}`
      if (dayjs(candidate).format('YYYY-MM-DD') === candidate) {
        publishDate = candidate
        return false
      }
    }
    const link = text.match(/^(?:原文链接|来源链接|官方入口)[：:]?\s*(https?:\/\/[^\s]+)$/)
    if (link && (!originalUrl || originalUrl === link[1])) {
      originalUrl = link[1]
      return false
    }
    return true
  }).join('\n\n').trim()
  return { content, publishDate, originalUrl }
}
