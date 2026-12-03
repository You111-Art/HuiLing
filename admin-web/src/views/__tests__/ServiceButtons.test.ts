import { createApp } from 'vue'
import Antd from 'ant-design-vue'
import { expect, it, vi } from 'vitest'
import { request } from '@/api/request'
import ServiceButtons from '../ServiceButtons.vue'

vi.mock('@/api/request', () => ({ request: vi.fn() }))

it('可单独调整未配置 AppID 的内置按钮，保存后按优先级重排', async () => {
  vi.stubGlobal('matchMedia', () => ({ matches: false, addListener() {}, removeListener() {} }))
  const config = { buttons: [], otherSectionHidden: false }
  const key = '功能模块:惠民服务'
  vi.mocked(request)
    .mockResolvedValueOnce(config).mockResolvedValueOnce([])
    .mockResolvedValueOnce('优先级已保存')
    .mockResolvedValueOnce({ ...config, buttonPriorities: { [key]: 0 } }).mockResolvedValueOnce([])
  const host = document.body.appendChild(document.createElement('div'))
  const app = createApp(ServiceButtons).use(Antd)
  app.component('RouterLink', { template: '<a><slot /></a>' })
  try {
    app.mount(host)
    const edit = () => host.querySelector<HTMLButtonElement>('button[aria-label="调整惠民服务的优先级"]')
    await vi.waitFor(() => expect(edit()?.textContent?.trim()).toBe('100'))
    edit()!.click()
    await vi.waitFor(() => expect(document.querySelector('.ant-modal input')).not.toBeNull())
    const input = document.querySelector<HTMLInputElement>('.ant-modal input')!
    input.value = '0'
    input.dispatchEvent(new Event('input', { bubbles: true }))
    input.dispatchEvent(new Event('blur'))
    document.querySelector<HTMLButtonElement>('.ant-modal-footer .ant-btn-primary')!.click()
    await vi.waitFor(() => expect(request).toHaveBeenCalledWith({
      url: '/admin/mini-program-buttons/priority', method: 'PUT', data: { builtinKey: key, priority: 0 }
    }))
    await vi.waitFor(() => expect(host.querySelector('tr[data-row-key]')?.getAttribute('data-row-key')).toBe(key))
  } finally {
    app.unmount()
    host.remove()
    vi.unstubAllGlobals()
  }
})
