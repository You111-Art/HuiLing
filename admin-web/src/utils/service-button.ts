import { coreSection } from './home-sections'

interface ButtonDraft {
  priority?: number
  id?: number
  builtinKey?: string
  section: string
  backgroundImage?: string
  description?: string
  name: string
  image: string
  targetType: 'internal' | 'mini' | 'web' | 'app' | 'unavailable'
  appId: string
  path: string
}

// Only send fields accepted by the backend Button DTO. IDs belong in the URL.
export function buttonSaveRequest(draft: ButtonDraft) {
  const editingCustom = draft.id && !draft.builtinKey
  return {
    url: '/admin/mini-program-buttons' + (editingCustom ? '/' + draft.id : ''),
    method: editingCustom ? 'PUT' as const : 'POST' as const,
    data: {
      ...(draft.priority != null ? { priority: draft.priority } : {}),
      ...(draft.builtinKey ? { builtinKey: draft.builtinKey } : {}),
      section: draft.section === coreSection ? '功能模块' : draft.section === '智慧政务' ? '政策速递' : draft.section,
      name: draft.name.trim(),
      ...(draft.description != null ? { description: draft.description.trim() } : {}),
      image: draft.image,
      ...([coreSection, '智慧政务'].includes(draft.section) && draft.backgroundImage != null ? { backgroundImage: draft.backgroundImage } : {}),
      targetType: draft.targetType,
      appId: draft.appId.trim(),
      path: draft.path.trim()
    }
  }
}
