import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { request } from '@/api/request'
import { useTodoStore } from '@/store/todos'

vi.mock('@/api/request', () => ({ request: vi.fn() }))
const fetchTodos = vi.mocked(request)

describe('管理端待办', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    fetchTodos.mockReset()
  })

  it('显示反馈数量和待处理入口，并区分统计失败与零条', async () => {
    fetchTodos.mockResolvedValue({
      counts: {
        feedback: 2, children: 0, elderly: 0, venue: 0, housekeeping: 1, recruitment: 0,
        insurance: 0, investmentConsultations: 3, investmentArticles: 1, industryDispatch: null
      },
      feedbackStatuses: { PENDING: 2, RESOLVED: 5 }
    })
    const todos = useTodoStore()
    await todos.refresh()

    expect(todos.pendingItems.map(item => item.key)).toEqual([
      'investmentConsultations', 'feedback', 'housekeeping', 'investmentArticles'
    ])
    expect(todos.items.find(item => item.key === 'feedback')).toMatchObject({
      count: 2, path: '/feedback', query: { tab: 'pending' }
    })
    expect(todos.items.find(item => item.key === 'children')?.count).toBe(0)
    expect(todos.items.find(item => item.key === 'industryDispatch')?.count).toBeNull()
    expect(todos.items.some(item => item.key === 'adminAccounts')).toBe(false)
    expect(todos.partial).toBe(true)
  })

  it('解决反馈后的统计不会被之前的轮询回包覆盖', async () => {
    let finishPoll!: (value: unknown) => void
    fetchTodos.mockReturnValueOnce(new Promise(resolve => { finishPoll = resolve }))
    fetchTodos.mockResolvedValueOnce({
      counts: { feedback: 0, adminAccounts: 1 },
      feedbackStatuses: { RESOLVED: 1 }
    })
    const todos = useTodoStore()
    const poll = todos.refresh()
    await todos.refresh()
    expect(fetchTodos).toHaveBeenCalledTimes(1)

    await todos.refresh(true)
    finishPoll({ counts: { feedback: 1 }, feedbackStatuses: { PENDING: 1 } })
    await poll

    expect(todos.pendingItems.map(item => item.key)).toEqual(['adminAccounts'])
    expect(todos.feedbackStatuses).toEqual({ RESOLVED: 1 })
  })
})
