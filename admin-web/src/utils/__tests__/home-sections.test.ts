import { describe, expect, it } from 'vitest'
import { defaultSectionOrder, homeSectionTitles, managementGroups, resolveSectionOrder } from '../home-sections'

describe('home section order', () => {
  it('separates 便民导航 from 快捷服务 and places the ad slot directly above 快捷服务', () => {
    expect(defaultSectionOrder).toEqual(['search', 'carousel', 'modules', 'ads', 'quick', 'life', 'policy', 'news'])
    expect(defaultSectionOrder.indexOf('modules')).toBeLessThan(defaultSectionOrder.indexOf('ads'))
    expect(defaultSectionOrder.indexOf('ads')).toBe(defaultSectionOrder.indexOf('quick') - 1)
    expect(defaultSectionOrder.map(section => homeSectionTitles[section]).join('、'))
      .toBe('顶部搜索栏、轮播图、便民导航、广告位、快捷服务、生活信息、政策速递、今日安定')
  })

  it('manages 快捷服务 in its own group and keeps 其他服务 inside it', () => {
    expect(managementGroups.modules).toEqual(['六大核心模块'])
    expect(managementGroups.ads).toEqual(['首页广告位'])
    expect(managementGroups.quick).toEqual(['快捷服务', '其他功能'])
    expect(defaultSectionOrder.flatMap(section => managementGroups[section])).toEqual([
      '六大核心模块', '首页广告位', '快捷服务', '其他功能', '生活信息', '政策速递', '今日安定'
    ])
  })

  it('accepts a complete backend order and falls back for legacy or invalid orders', () => {
    const reordered = ['search', 'carousel', 'modules', 'ads', 'quick', 'life', 'news', 'policy']
    expect(resolveSectionOrder(reordered)).toEqual(reordered)
    expect(resolveSectionOrder(['search', 'carousel', 'modules', 'ads', 'life', 'policy', 'news'])).toEqual(defaultSectionOrder)
    expect(resolveSectionOrder(['search', 'carousel', 'ads', 'quick'])).toEqual(defaultSectionOrder)
    expect(resolveSectionOrder(['carousel', 'search', 'modules', 'ads', 'quick', 'life', 'policy', 'news'])).toEqual(defaultSectionOrder)
    expect(resolveSectionOrder(['search', 'carousel', 'modules', 'ads', 'quick', 'life', 'policy', 'unknown'])).toEqual(defaultSectionOrder)
    expect(resolveSectionOrder(undefined)).toEqual(defaultSectionOrder)
  })
})
