import dayjs from 'dayjs'

export function formatDateTime(value?: string | number | null, fmt = 'YYYY-MM-DD HH:mm:ss') {
  if (!value) return '-'
  const d = dayjs(value)
  return d.isValid() ? d.format(fmt) : '-'
}

export function formatDate(value?: string | number | null) {
  return formatDateTime(value, 'YYYY-MM-DD')
}

/**
 * 将后端返回的相对/完整图片路径转换为可访问地址。
 *
 * 数据库中图片路径有两种格式，统一处理：
 *   - 旧格式：/images/banners/crop.jpg
 *   - 新格式（上传后）：/images/banners/2026-05/xxx.jpg
 *   - 完整 URL：http://... → 原样返回
 *   - base64 data URL → 原样返回
 */
export function buildImageUrl(path?: string | null): string {
  if (!path) return ''
  if (/^https?:\/\//i.test(path)) return path
  if (path.startsWith('/service-icons/')) return path
  if (path.startsWith('data:')) return path
  const base = (import.meta.env.VITE_API_BASE || '/api').replace(/\/$/, '')
  const cleanPath = path.replace(/^\//, '')
  // 路径已含 images/ 前缀（新旧格式均如此），直接拼接
  return `${base}/${cleanPath}`
}
