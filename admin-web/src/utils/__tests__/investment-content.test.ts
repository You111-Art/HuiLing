import { describe, expect, it } from 'vitest'
import { articleRequest, splitArticleContent } from '../investment-content'

describe('investment article editing', () => {
  it('sends only writable fields for an existing record', () => {
    const record = {
      id: 4, version: 3, status: 'PUBLISHED', created_by: 0, reason: '已审核',
      category: '涉企事项', title: ' 标题 ', source: ' 来源 ',
      content: '信息核对日期：2026年11月13日\n\n正文',
      publishDate: '2026-11-12', originalUrl: ' https://example.com/article '
    }
    expect(articleRequest(record)).toEqual({
      category: '涉企事项', title: '标题', source: '来源', content: '正文',
      publishDate: '2026-11-12', originalUrl: 'https://example.com/article'
    })
  })

  it('keeps the selected date and removes the historical verification date', () => {
    expect(splitArticleContent({
      content: '信息核对日期：2026年11月13日\n\n正文\n\n官方入口\nhttps://example.com',
      publishDate: '2026-11-12'
    })).toEqual({ content: '正文', publishDate: '2026-11-12', originalUrl: 'https://example.com' })
  })

  it('allows clearing optional fields without restoring a verification date', () => {
    expect(articleRequest({ category: '招商政策', title: '标题', source: '来源', content: '正文', publishDate: null, originalUrl: '' }))
      .toEqual({ category: '招商政策', title: '标题', source: '来源', content: '正文', publishDate: null, originalUrl: '' })
  })
})
