import { describe, it, expect } from 'vitest'
import { formatDateTime, formatDate, buildImageUrl } from '../format'

describe('formatDateTime', () => {
  it('有效日期字符串返回格式化结果', () => {
    expect(formatDateTime('2024-03-15T10:30:00')).toBe('2024-03-15 10:30:00')
  })

  it('null 返回 -', () => {
    expect(formatDateTime(null)).toBe('-')
  })

  it('undefined 返回 -', () => {
    expect(formatDateTime(undefined)).toBe('-')
  })

  it('空字符串返回 -', () => {
    expect(formatDateTime('')).toBe('-')
  })

  it('无效日期字符串返回 -', () => {
    expect(formatDateTime('not-a-date')).toBe('-')
  })

  it('支持自定义格式', () => {
    expect(formatDateTime('2024-03-15T10:30:00', 'YYYY/MM/DD')).toBe('2024/03/15')
  })

  it('时间戳（数字）正常格式化', () => {
    // 2024-01-01 00:00:00 UTC+8 的时间戳
    const ts = new Date('2024-01-01T00:00:00+08:00').getTime()
    const result = formatDateTime(ts)
    expect(result).toMatch(/^2024-01-01/)
  })
})

describe('formatDate', () => {
  it('只返回日期部分', () => {
    expect(formatDate('2024-06-20T15:45:00')).toBe('2024-06-20')
  })

  it('null 返回 -', () => {
    expect(formatDate(null)).toBe('-')
  })
})

describe('buildImageUrl', () => {
  it('空值返回空字符串', () => {
    expect(buildImageUrl(null)).toBe('')
    expect(buildImageUrl(undefined)).toBe('')
    expect(buildImageUrl('')).toBe('')
  })

  it('完整 http URL 原样返回', () => {
    expect(buildImageUrl('http://example.com/img.jpg')).toBe('http://example.com/img.jpg')
  })

  it('完整 https URL 原样返回', () => {
    expect(buildImageUrl('https://cdn.example.com/img.png')).toBe('https://cdn.example.com/img.png')
  })

  it('base64 data URL 原样返回', () => {
    expect(buildImageUrl('data:image/png;base64,abc')).toBe('data:image/png;base64,abc')
  })

  it('旧格式路径 /images/banners/crop.jpg 正确拼接', () => {
    const result = buildImageUrl('/images/banners/crop.jpg')
    expect(result).toContain('/images/banners/crop.jpg')
    expect(result).not.toContain('/images/images/')
  })

  it('新格式路径 /images/banners/2026-05/xxx.jpg 正确拼接', () => {
    const result = buildImageUrl('/images/banners/2026-05/abc123.jpg')
    expect(result).toContain('/images/banners/2026-05/abc123.jpg')
    expect(result).not.toContain('/images/images/')
  })

  it('不含前导斜杠的路径也能正确处理', () => {
    const result = buildImageUrl('images/banners/lake.jpg')
    expect(result).toContain('/images/banners/lake.jpg')
    expect(result).not.toContain('/images/images/')
  })
})
