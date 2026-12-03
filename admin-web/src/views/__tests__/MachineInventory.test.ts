import { createApp } from 'vue'
import Antd from 'ant-design-vue'
import { expect, it, vi } from 'vitest'
import { request } from '@/api/request'
import MachineInventory from '../MachineInventory.vue'

vi.mock('@/api/request', () => ({ request: vi.fn() }))

it('确认删除农机后提交该记录的版本，并从台账移除', async () => {
  vi.stubGlobal('matchMedia', () => ({ matches: false, addListener() {}, removeListener() {} }))
  const machine = { id: 8, name: '收割机', organization: '镇合作社', serviceArea: '东村', mainTasks: '秋收', availability: '空闲', version: 3 }
  vi.mocked(request).mockResolvedValueOnce([machine]).mockResolvedValueOnce('已保存').mockResolvedValueOnce([])
  const host = document.body.appendChild(document.createElement('div'))
  const app = createApp(MachineInventory).use(Antd)
  try {
    app.mount(host)
    await vi.waitFor(() => expect(host.textContent).toContain('收割机'))
    const remove = host.querySelector<HTMLButtonElement>('tr[data-row-key="8"] button.ant-btn-dangerous')!
    remove.click()
    await vi.waitFor(() => expect(document.querySelector('.ant-popover')?.textContent).toContain('确认从农机台账删除「收割机」'))
    expect(request).toHaveBeenCalledTimes(1)
    const confirm = Array.from(document.querySelectorAll<HTMLButtonElement>('.ant-popover button'))
      .find(button => button.textContent?.replace(/\s/g, '') === '删除')
    expect(confirm).toBeDefined()
    confirm!.click()
    await vi.waitFor(() => expect(host.querySelector('tr[data-row-key="8"]')).toBeNull())
    expect(request).toHaveBeenCalledWith({ url: '/admin/industry/machines/8', method: 'DELETE', params: { version: 3 } })
  } finally {
    app.unmount()
    host.remove()
    vi.unstubAllGlobals()
  }
})
