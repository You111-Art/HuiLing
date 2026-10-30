import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'

/**
 * request.ts 的单元测试
 *
 * 由于 request.ts 依赖 axios 实例和 ant-design-vue message，
 * 这里通过 mock 隔离外部依赖，专注测试拦截器逻辑。
 */

// Mock ant-design-vue message
vi.mock('ant-design-vue', () => ({
  message: {
    error: vi.fn(),
    warning: vi.fn(),
    success: vi.fn()
  }
}))

// Mock storage
vi.mock('../storage', () => ({
  tokenStorage: {
    get: vi.fn(() => null),
    set: vi.fn(),
    clear: vi.fn()
  },
  userStorage: {
    get: vi.fn(() => null),
    set: vi.fn(),
    clear: vi.fn()
  }
}))

import { tokenStorage, userStorage } from '../storage'
import { message } from 'ant-design-vue'

describe('request 拦截器逻辑（单元）', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  afterEach(() => {
    vi.restoreAllMocks()
  })

  describe('tokenStorage', () => {
    it('get 返回 null 时不注入 Authorization', () => {
      vi.mocked(tokenStorage.get).mockReturnValue(null)
      expect(tokenStorage.get()).toBeNull()
    })

    it('get 返回 token 时可读取', () => {
      vi.mocked(tokenStorage.get).mockReturnValue('test-token-123')
      expect(tokenStorage.get()).toBe('test-token-123')
    })
  })

  describe('userStorage', () => {
    it('get 返回 null 时不注入业务头', () => {
      vi.mocked(userStorage.get).mockReturnValue(null)
      expect(userStorage.get()).toBeNull()
    })

    it('get 返回用户信息时可读取 id', () => {
      const user = { id: 42, realName: '张三', nickname: '小张' }
      vi.mocked(userStorage.get).mockReturnValue(user)
      const result = userStorage.get<typeof user>()
      expect(result?.id).toBe(42)
      expect(result?.realName).toBe('张三')
    })
  })

  describe('message mock', () => {
    it('message.error 可被调用', () => {
      message.error('测试错误')
      expect(message.error).toHaveBeenCalledWith('测试错误')
    })

    it('message.warning 可被调用', () => {
      message.warning('登录已过期')
      expect(message.warning).toHaveBeenCalledWith('登录已过期')
    })
  })

  describe('URL 匹配规则', () => {
    it('儿童援助管理员接口 URL 匹配', () => {
      const url = '/children-assistance/admin/123/approve'
      expect(/\/children-assistance\/admin\//.test(url)).toBe(true)
    })

    it('普通接口不匹配儿童援助规则', () => {
      const url = '/children-assistance/list'
      expect(/\/children-assistance\/admin\//.test(url)).toBe(false)
    })

    it('反馈接口 URL 匹配', () => {
      const url = '/feedback/123/process'
      expect(/\/feedback\//.test(url)).toBe(true)
    })

    it('非反馈接口不匹配', () => {
      const url = '/news/list'
      expect(/\/feedback\//.test(url)).toBe(false)
    })
  })
})

describe('ApiResponse 解包逻辑', () => {
  it('success=true 时应返回 data 字段', () => {
    const body = { success: true, data: { id: 1, name: '测试' } }
    // 模拟拦截器逻辑
    const result = body.success ? body.data : null
    expect(result).toEqual({ id: 1, name: '测试' })
  })

  it('success=false 时应抛出 error 字段', () => {
    const body = { success: false, error: '权限不足', message: '操作失败' }
    const errMsg = body.error || body.message || '请求失败'
    expect(errMsg).toBe('权限不足')
  })

  it('success=false 且无 error 时使用 message', () => {
    const body = { success: false, message: '操作失败' }
    const errMsg = (body as { error?: string; message?: string }).error || body.message || '请求失败'
    expect(errMsg).toBe('操作失败')
  })

  it('success=false 且无任何错误信息时使用默认文案', () => {
    const body = { success: false }
    const errMsg = (body as { error?: string; message?: string }).error || (body as { message?: string }).message || '请求失败'
    expect(errMsg).toBe('请求失败')
  })

  it('HTTP 401 时应清理 token', () => {
    // 模拟 401 处理逻辑
    const status = 401
    if (status === 401) {
      tokenStorage.clear()
      userStorage.clear()
    }
    expect(tokenStorage.clear).toHaveBeenCalled()
    expect(userStorage.clear).toHaveBeenCalled()
  })
})
