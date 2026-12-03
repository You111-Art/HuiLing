import { createApp, nextTick } from 'vue'
import Antd from 'ant-design-vue'
import { expect, it, vi } from 'vitest'
import NewsList from '../news/NewsList.vue'
import { newsApi } from '@/api/news'

it('新增资讯从小程序配置选择分类，显示标签并按文章分类保存', async () => {
  vi.stubGlobal('matchMedia', () => ({ matches: false, addListener() {}, removeListener() {} }))
  vi.spyOn(newsApi, 'pageSettings').mockResolvedValue({
    automatic: false, categories: [{ source: '社区', label: '社区动态' }], bannerImage: ''
  })
  vi.spyOn(newsApi, 'categories').mockResolvedValue(['已移除分类'])
  vi.spyOn(newsApi, 'adminList').mockResolvedValue({
    content: [], totalElements: 0, totalPages: 0, size: 10, number: 0, first: true, last: true
  })
  const create = vi.spyOn(newsApi, 'create').mockResolvedValue({ id: 1, title: '周末活动', status: 'DRAFT' })
  const host = document.body.appendChild(document.createElement('div'))
  const app = createApp(NewsList).use(Antd)
  const button = (root: ParentNode, text: string) => Array.from(root.querySelectorAll('button'))
    .find(b => b.textContent?.replace(/\s+/g, '') === text)!
  try {
    app.mount(host)
    button(host, '新增').click()
    await nextTick()
    const modal = document.querySelector('.ant-modal')!
    for (const [selector, value] of [['#form_item_title', '周末活动'], ['#form_item_content', '活动正文']]) {
      const input = modal.querySelector<HTMLInputElement | HTMLTextAreaElement>(selector)!
      input.value = value
      input.dispatchEvent(new Event('input', { bubbles: true }))
    }
    const confirm = modal.querySelector<HTMLButtonElement>('.ant-modal-footer .ant-btn-primary')!
    confirm.click()
    await vi.waitFor(() => expect(modal.textContent).toContain('请选择已有分类'))
    expect(create).not.toHaveBeenCalled()
    modal.querySelector('.ant-select-selector')!.dispatchEvent(new MouseEvent('mousedown', { bubbles: true }))
    await nextTick()
    const options = Array.from(document.querySelectorAll<HTMLElement>('.ant-select-item-option'))
    expect(options.map(option => option.textContent)).toEqual(['社区动态'])
    options[0].click()
    await nextTick()
    confirm.click()
    await vi.waitFor(() => expect(create).toHaveBeenCalledWith(expect.objectContaining({ category: '社区' }), false))
  } finally {
    app.unmount()
    host.remove()
    vi.restoreAllMocks()
    vi.unstubAllGlobals()
  }
})
