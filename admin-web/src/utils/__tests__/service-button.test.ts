import { describe, expect, it } from 'vitest'
import { buttonSaveRequest } from '../service-button'

const draft = {
  id: 12, deleted: 0, unavailable: true,
  section: '便民导航', name: ' 客运中心 ', image: '/service-icons/passenger-transport.png',
  targetType: 'mini' as const, appId: ' wx1234567890abcdef ', path: ' '
}

describe('button save API contract', () => {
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
