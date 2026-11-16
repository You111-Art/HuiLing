import { createApp, nextTick } from 'vue'
import Antd from 'ant-design-vue'
import { afterEach, expect, it, vi } from 'vitest'
import HelpCenter from '../HelpCenter.vue'
import { request } from '@/api/request'
vi.mock('@/api/request', () => ({ request: vi.fn() }))
const flush = async () => { await new Promise(resolve => setTimeout(resolve, 30)); await nextTick() }
let app: ReturnType<typeof createApp>
afterEach(() => { app?.unmount(); document.body.innerHTML = ''; vi.clearAllMocks() })
it('saves entered content on button click, preserves failed edits and allows retry', async () => {
  Object.defineProperty(window, 'matchMedia', { writable: true, value: vi.fn().mockImplementation(() => ({ matches: false, addListener() {}, removeListener() {} })) })
  vi.mocked(request).mockResolvedValueOnce([])
  const host = document.createElement('div'); document.body.appendChild(host)
  app = createApp(HelpCenter); app.use(Antd); app.mount(host)
  await flush()
  expect(host.querySelector('textarea')).toBeNull()
  Array.from(host.querySelectorAll('button')).find(b => b.textContent?.includes('新增帮助'))!.click()
  await nextTick()
  const title = host.querySelector('input')!
  title.value = '帮助中心'
  title.dispatchEvent(new Event('input', { bubbles: true }))
  const textarea = host.querySelector('textarea')!
  textarea.value = '打开招商服务\n点击政策分类'
  textarea.dispatchEvent(new Event('input', { bubbles: true }))
  await nextTick()
  const button = Array.from(host.querySelectorAll('button')).find(b => b.textContent?.replace(/\s/g, '').includes('保存'))!
  vi.mocked(request).mockRejectedValueOnce(new Error('网络暂时不可用'))
  button.click(); await flush()
  expect(request).toHaveBeenLastCalledWith({ url: '/admin/help-center/articles', method: 'POST', data: { title: '帮助中心', content: '打开招商服务\n点击政策分类' } })
  expect(host.textContent).toContain('保存失败，编辑内容已保留')
  expect(textarea.value).toBe('打开招商服务\n点击政策分类')
  vi.mocked(request).mockResolvedValueOnce(null).mockResolvedValueOnce([{ id: 2, title: '帮助中心', content: '打开招商服务\n点击政策分类' }])
  button.click(); await flush()
  expect(host.querySelector('textarea')).toBeNull()
  expect(host.textContent).toContain('全部帮助信息')
  expect(host.textContent).toContain('打开招商服务')
  expect(host.textContent).not.toContain('保存失败，编辑内容已保留')
})
