import { createApp, nextTick } from 'vue'
import Antd from 'ant-design-vue'
import { expect, it, vi } from 'vitest'
import ArticleSupplement from '../ArticleSupplement.vue'
import { imageApi } from '@/api/image'

it('保留原图，追加文字和上传图片，并支持移除已有内容', async () => {
  vi.stubGlobal('matchMedia', () => ({ matches: false, addListener() {}, removeListener() {} }))
  const initial = [{ type: 'image' as const, value: '/images/news/old.jpg' }]
  const change = vi.fn()
  const busy = vi.fn()
  const upload = vi.spyOn(imageApi, 'upload').mockResolvedValue({
    relativePath: '/images/news/new.jpg', url: '/images/news/new.jpg', originalName: 'new.jpg', size: 3
  })
  const host = document.createElement('div')
  const app = createApp(ArticleSupplement, { initial, category: 'news', onChange: change, onUploading: busy }).use(Antd)
  const click = (label: string) => Array.from(host.querySelectorAll('button'))
    .find(b => b.textContent?.replace(/\s/g, '') === label)!.click()
  try {
    app.mount(host)
    click('添加文字')
    await nextTick()
    const input = host.querySelector('textarea')!
    input.value = '第一段\n第二段'
    input.dispatchEvent(new Event('input', { bubbles: true }))
    click('添加图片')
    await nextTick()
    const picker = host.querySelector<HTMLInputElement>('input[type=file]')!
    Object.defineProperty(picker, 'files', { value: [new File(['img'], 'new.jpg', { type: 'image/jpeg' })] })
    picker.dispatchEvent(new Event('change', { bubbles: true }))
    const added = [{ type: 'text', value: input.value }, { type: 'image', value: '/images/news/new.jpg' }]
    await vi.waitFor(() => expect(change).toHaveBeenLastCalledWith([...initial, ...added]))
    expect(busy.mock.calls).toEqual([[true], [false]])
    click('移除')
    expect(change).toHaveBeenLastCalledWith(added)
    expect(initial).toHaveLength(1)
  } finally {
    app.unmount()
    upload.mockRestore()
    vi.unstubAllGlobals()
  }
})
