// 首页区块顺序与管理分组。小程序、后端 /home/mini-program-buttons 的 sectionOrder 与管理端必须保持一致。
export const homeSectionTitles = {
  search: '顶部搜索栏', carousel: '轮播图', modules: '快捷服务', ads: '广告位',
  quick: '便民导航', policy: '政策速递'
} as const

export type HomeSection = keyof typeof homeSectionTitles

export const defaultSectionOrder: HomeSection[] = [
  'search', 'carousel', 'modules', 'ads', 'quick', 'policy'
]

export const coreSection = '核心模块'

export const managementGroups: Record<HomeSection, string[]> = {
  search: [], carousel: [], modules: [coreSection], ads: ['首页广告位'],
  quick: ['快捷服务', '其他功能'], policy: ['智慧政务']
}

const isHomeSection = (value: unknown): value is HomeSection =>
  typeof value === 'string' && Object.prototype.hasOwnProperty.call(homeSectionTitles, value)

// 旧版后端只返回 7 个区块，缺少 quick；顺序不完整或非法时两端都退回本地默认顺序。
export function resolveSectionOrder(order?: unknown): HomeSection[] {
  if (!Array.isArray(order)) return [...defaultSectionOrder]
  const visible = order.filter(section => section !== 'news')
  if (visible[0] !== 'search' || visible[1] !== 'carousel') return [...defaultSectionOrder]
  const sections = visible.filter(isHomeSection)
  const valid = visible.length === defaultSectionOrder.length && sections.length === visible.length && defaultSectionOrder.every(section => sections.includes(section))
  return valid ? sections : [...defaultSectionOrder]
}
