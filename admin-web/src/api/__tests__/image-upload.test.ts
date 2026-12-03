import { afterEach, expect, it, vi } from 'vitest'
import { imageApi } from '../image'
import { request } from '../request'

vi.mock('../request', () => ({ request: vi.fn() }))

afterEach(() => {
  vi.restoreAllMocks()
  vi.unstubAllGlobals()
  vi.clearAllMocks()
})

it.each([
  { encodedBytes: 100, width: 1600, height: 800 },
  { encodedBytes: 300, width: 2400, height: 1200 }
])('reports the dimensions of the file sent when encoding yields $encodedBytes bytes', async ({ encodedBytes, width, height }) => {
  vi.stubGlobal('Image', class {
    naturalWidth = 2400
    naturalHeight = 1200
    async decode() {}
  })
  vi.stubGlobal('URL', { createObjectURL: () => 'blob:test', revokeObjectURL: vi.fn() })
  vi.spyOn(HTMLCanvasElement.prototype, 'getContext').mockReturnValue({ drawImage: vi.fn() } as unknown as CanvasRenderingContext2D)
  vi.spyOn(HTMLCanvasElement.prototype, 'toBlob').mockImplementation(function (this: HTMLCanvasElement, callback, type) {
    expect([this.width, this.height]).toEqual([1600, 800])
    callback(new Blob([new Uint8Array(encodedBytes)], { type }))
  })
  const prepared = vi.fn()
  const original = new File([new Uint8Array(200)], 'banner.png', { type: 'image/png' })
  await imageApi.upload(original, 'profile', prepared)

  expect(prepared).toHaveBeenCalledWith({ originalWidth: 2400, originalHeight: 1200, width, height })
  const body: FormData = vi.mocked(request).mock.calls[0][0].data
  const file = body.get('file') as File
  expect(file.size).toBe(Math.min(original.size, encodedBytes))
  expect(file.type).toBe(encodedBytes < original.size ? 'image/webp' : 'image/png')
})

it.each(['policy-covers', 'news-covers'])('uploads a size-limited JPEG for %s even when the large source has fewer bytes', async category => {
  vi.stubGlobal('Image', class {
    naturalWidth = 2400
    naturalHeight = 1800
    async decode() {}
  })
  vi.stubGlobal('URL', { createObjectURL: () => 'blob:test', revokeObjectURL: vi.fn() })
  vi.spyOn(HTMLCanvasElement.prototype, 'getContext').mockReturnValue({
    drawImage: vi.fn(), fillRect: vi.fn()
  } as unknown as CanvasRenderingContext2D)
  const sizes: number[][] = []
  vi.spyOn(HTMLCanvasElement.prototype, 'toBlob').mockImplementation(function (this: HTMLCanvasElement, callback, type) {
    sizes.push([this.width, this.height])
    callback(new Blob([new Uint8Array(sizes.length === 1 ? 160 * 1024 : 100 * 1024)], { type }))
  })
  await imageApi.upload(new File(['test'], 'cover.png', { type: 'image/png' }), category)
  const body: FormData = vi.mocked(request).mock.calls[0][0].data
  const file = body.get('file') as File
  expect(sizes).toEqual([[640, 480], [480, 360]])
  expect([file.name, file.type, file.size]).toEqual(['cover.jpg', 'image/jpeg', 100 * 1024])
})
