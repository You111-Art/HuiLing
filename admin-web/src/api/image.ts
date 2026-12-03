import { request } from './request'

// ==================== 类型定义 ====================

export interface ImageItem {
  /** 分类目录，如 banners / towns / uploads */
  category: string
  /** 文件名，如 lake.jpg */
  filename: string
  /** 完整访问 URL */
  url: string
  /** 文件扩展名 */
  ext: string
}

/** 后端上传接口返回的结果 */
export interface UploadResult {
  /** 相对路径，如 uploads/2024-01/abc123.jpg */
  relativePath: string
  /** 完整访问 URL */
  url: string
  /** 原始文件名 */
  originalName: string
  /** 文件大小（字节） */
  size: number
}

// ==================== 已知静态图片列表（对应 backend/images 目录） ====================
// 作为后端 GET /admin/images/list 尚未提供时的兜底展示

const KNOWN_IMAGES: Array<{ category: string; filename: string }> = [
  { category: 'banners', filename: 'crop.jpg' },
  { category: 'banners', filename: 'gym.jpg' },
  { category: 'banners', filename: 'lake.jpg' },
  { category: 'banners', filename: 'night.jpg' },
  { category: 'banners', filename: 'square.jpg' },
  { category: 'banners', filename: 'temple.jpg' },
  { category: 'towns', filename: 'countryside.jpg' },
  { category: 'towns', filename: 'crop.jpg' },
  { category: 'towns', filename: 'gym.jpg' },
  { category: 'towns', filename: 'lake.jpg' },
  { category: 'towns', filename: 'night.jpg' },
  { category: 'towns', filename: 'square.jpg' },
  { category: 'towns', filename: 'temple.jpg' }
]

export function buildStaticImageList(apiBase: string): ImageItem[] {
  return KNOWN_IMAGES.map(({ category, filename }) => ({
    category,
    filename,
    url: `${apiBase}/images/${category}/${filename}`,
    ext: filename.split('.').pop()?.toLowerCase() || ''
  }))
}

// ==================== API 封装 ====================

interface ImageDimensions {
  originalWidth: number
  originalHeight: number
  width: number
  height: number
}

async function compressImage(file: File, listCover: boolean, onPrepared?: (dimensions: ImageDimensions) => void): Promise<File> {
  const image = new Image()
  const source = URL.createObjectURL(file)
  try {
    image.src = source
    await image.decode()
    let scale = Math.min(1, (listCover ? 640 : 1600) / Math.max(image.naturalWidth, image.naturalHeight))
    const canvas = document.createElement('canvas')
    const context = canvas.getContext('2d')
    if (!context) throw new Error('无法压缩图片')
    const type = listCover || file.type === 'image/jpeg' ? 'image/jpeg' : 'image/webp'
    let blob: Blob | null
    do {
      canvas.width = Math.max(1, Math.round(image.naturalWidth * scale))
      canvas.height = Math.max(1, Math.round(image.naturalHeight * scale))
      if (listCover) {
        context.fillStyle = '#fff'
        context.fillRect(0, 0, canvas.width, canvas.height)
      }
      context.drawImage(image, 0, 0, canvas.width, canvas.height)
      blob = await new Promise<Blob | null>(resolve => canvas.toBlob(resolve, type, 0.82))
      if (!blob) throw new Error('图片压缩失败')
      scale *= 0.75
    } while (listCover && blob.size > 150 * 1024)
    const useOriginal = !listCover && blob.size >= file.size
    onPrepared?.({
      originalWidth: image.naturalWidth,
      originalHeight: image.naturalHeight,
      width: useOriginal ? image.naturalWidth : canvas.width,
      height: useOriginal ? image.naturalHeight : canvas.height
    })
    if (useOriginal) return file
    const extension = blob.type.split('/')[1].replace('jpeg', 'jpg')
    return new File([blob], file.name.replace(/\.[^.]+$/, '') + '.' + extension, { type: blob.type })
  } finally {
    URL.revokeObjectURL(source)
  }
}

export const imageApi = {
  /**
   * 上传图片
   * 后端接口：POST /admin/upload/image (multipart/form-data)
   * @param file 文件对象
   * @param category 存储分类，如 banners/towns/news/uploads
   */
  async upload(file: File, category = 'uploads', onPrepared?: (dimensions: ImageDimensions) => void) {
    const formData = new FormData()
    const listCover = category === 'policy-covers' || category === 'news-covers'
    formData.append('file', await compressImage(file, listCover, onPrepared))
    return request<UploadResult>({
      url: '/admin/upload/image',
      method: 'POST',
      params: { category },
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 60000 // 上传可能较慢
    })
  },

  /**
   * 删除图片
   * 后端接口：DELETE /admin/upload/image?path=xxx/xxx/xxx.jpg
   * @param relativePath 相对路径（不含 /images/ 前缀）
   */
  delete(relativePath: string) {
    return request<void>({
      url: '/admin/upload/image',
      method: 'DELETE',
      params: { path: relativePath }
    })
  }
}
