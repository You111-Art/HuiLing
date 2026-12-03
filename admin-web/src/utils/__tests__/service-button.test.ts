import { describe, expect, it } from 'vitest'
import { buttonSaveRequest } from '../service-button'

const draft = {
  id: 12, deleted: 0, unavailable: true,
  section: '便民导航', name: ' 客运中心 ', image: '/service-icons/passenger-transport.png',
  targetType: 'mini' as const, appId: ' wx1234567890abcdef ', path: ' '
}

describe('button save API contract', () => {
  it('includes an edited priority, including zero, for builtin and custom buttons', () => {
    for (const entry of [draft, { ...draft, id: undefined }, { ...draft, builtinKey: '交通出行:客运停车' }]) {
      expect(buttonSaveRequest({ ...entry, priority: 0 }).data.priority).toBe(0)
    }
  })
  it('saves and clears the policy banner background using the existing policy button', () => {
    for (const backgroundImage of ['buttons/policy.jpg', '']) {
      const result = buttonSaveRequest({ ...draft, section: '智慧政务', builtinKey: '政务服务:智慧政策', backgroundImage })
      expect(result.data).toMatchObject({ section: '政策速递', builtinKey: '政务服务:智慧政策', backgroundImage })
    }
  })
  it('saves new and edited core modules in the existing 功能模块 section', () => {
    for (const id of [undefined, 12]) {
      const result = buttonSaveRequest({ ...draft, id, section: '核心模块' })
      expect(result.data.section).toBe('功能模块')
      expect(result.method).toBe(id ? 'PUT' : 'POST')
    }
  })
  it('upserts a configured builtin without sending UI or database metadata', () => {
    const result = buttonSaveRequest({ ...draft, builtinKey: '交通出行:客运停车' })
    expect(result).toEqual({
      url: '/admin/mini-program-buttons', method: 'POST',
      data: { builtinKey: '交通出行:客运停车', section: '便民导航', name: '客运中心',
        image: draft.image, targetType: 'mini', appId: 'wx1234567890abcdef', path: '' }
    })
  })
  it('uses the ID only in the URL when saving an existing custom button', () => {
    const result = buttonSaveRequest(draft)
    expect(result.url).toBe('/admin/mini-program-buttons/12')
    expect(result.method).toBe('PUT')
    expect(Object.keys(result.data).sort()).toEqual(['appId', 'image', 'name', 'path', 'section', 'targetType'])
  })
  it('posts new custom buttons with an empty mini-program home path', () => {
    const result = buttonSaveRequest({ ...draft, id: undefined })
    expect(result.method).toBe('POST')
    expect(result.url).toBe('/admin/mini-program-buttons')
    expect(result.data.path).toBe('')
  })
})
