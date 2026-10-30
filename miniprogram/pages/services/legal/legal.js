// legal.js
Page({
  data: {
    statusBarHeight: 20,
    navBarHeight: 64,
    searchText: '',
    selectedCategory: 'all',
    selectedCategoryName: '全部文章',
    searchResults: {
      articles: [],
      hotArticles: [],
      tips: [],
      hasResults: false,
      keyword: ''
    },
    
    // 知识分类
    knowledgeCategories: [
      { id: 'all', name: '全部' },
      { id: 'marriage', name: '婚姻家庭' },
      { id: 'labor', name: '劳动纠纷' },
      { id: 'contract', name: '合同纠纷' },
      { id: 'traffic', name: '交通事故' },
      { id: 'property', name: '房产纠纷' },
      { id: 'debt', name: '债权债务' },
      { id: 'criminal', name: '刑事辩护' },
      { id: 'consumer', name: '消费维权' }
    ],
    
    // 热门文章
    hotArticles: [
      {
        id: 1,
        title: '劳动合同解除的法定情形及补偿标准详解',
        category: '劳动纠纷',
        readCount: 15800
      },
      {
        id: 2,
        title: '交通事故责任认定及赔偿标准完整指南',
        category: '交通事故',
        readCount: 12600
      },
      {
        id: 3,
        title: '房屋买卖合同纠纷的预防与处理',
        category: '房产纠纷',
        readCount: 11200
      },
      {
        id: 4,
        title: '婚姻财产分割的法律原则与实务操作',
        category: '婚姻家庭',
        readCount: 9800
      },
      {
        id: 5,
        title: '消费者权益保护法的适用范围与维权途径',
        category: '消费维权',
        readCount: 8500
      }
    ],
    
    // 知识文章
    knowledgeArticles: [
      {
        id: 1,
        title: '劳动合同解除的法定情形及补偿标准详解',
        summary: '全面解读《劳动合同法》中关于合同解除的各种情形，包括用人单位解除、劳动者解除、协商解除等，以及相应的经济补偿标准和计算方法...',
        category: '劳动纠纷',
        categoryId: 'labor',
        readCount: 15800,
        publishTime: '2024-01-15'
      },
      {
        id: 2,
        title: '交通事故责任认定及赔偿标准完整指南',
        summary: '详细介绍交通事故责任认定的法律依据、认定程序、各类损失的赔偿标准，包括人身损害、财产损失、精神损害等的计算方法...',
        category: '交通事故',
        categoryId: 'traffic',
        readCount: 12600,
        publishTime: '2024-01-12'
      },
      {
        id: 3,
        title: '房屋买卖合同纠纷的预防与处理',
        summary: '分析房屋买卖过程中常见的法律风险，包括合同条款设计、产权转移、违约责任等，提供实用的预防措施和纠纷处理建议...',
        category: '房产纠纷',
        categoryId: 'property',
        readCount: 11200,
        publishTime: '2024-01-10'
      },
      {
        id: 4,
        title: '婚姻财产分割的法律原则与实务操作',
        summary: '深入解析《民法典》婚姻家庭编中关于财产分割的相关规定，结合司法实践案例，详细说明夫妻共同财产的认定和分割原则...',
        category: '婚姻家庭',
        categoryId: 'marriage',
        readCount: 9800,
        publishTime: '2024-01-08'
      },
      {
        id: 5,
        title: '消费者权益保护法的适用范围与维权途径',
        summary: '全面介绍《消费者权益保护法》的适用范围、消费者的基本权利、经营者的义务，以及消费纠纷的解决途径和维权方法...',
        category: '消费维权',
        categoryId: 'consumer',
        readCount: 8500,
        publishTime: '2024-01-05'
      },
      {
        id: 6,
        title: '合同违约责任的承担方式与损害赔偿',
        summary: '详细解读《民法典》合同编中关于违约责任的规定，包括违约责任的构成要件、承担方式、损害赔偿的计算标准等...',
        category: '合同纠纷',
        categoryId: 'contract',
        readCount: 7800,
        publishTime: '2024-01-03'
      },
      {
        id: 7,
        title: '刑事案件中的辩护权行使与程序保障',
        summary: '介绍刑事诉讼中被告人的辩护权利、律师辩护的作用、刑事诉讼程序的基本保障，帮助公众了解刑事司法制度...',
        category: '刑事辩护',
        categoryId: 'criminal',
        readCount: 6900,
        publishTime: '2024-01-01'
      },
      {
        id: 8,
        title: '债权债务关系的法律特征与风险防范',
        summary: '分析债权债务关系的法律特征、债权的实现方式、债务的履行规则，以及债权债务纠纷的预防和处理策略...',
        category: '债权债务',
        categoryId: 'debt',
        readCount: 6200,
        publishTime: '2023-12-28'
      },
      {
        id: 9,
        title: '工伤认定标准与工伤保险待遇申请指南',
        summary: '详细说明工伤认定的法定标准、申请程序、所需材料，以及工伤保险待遇的种类、标准和申请流程...',
        category: '劳动纠纷',
        categoryId: 'labor',
        readCount: 5800,
        publishTime: '2023-12-25'
      },
      {
        id: 10,
        title: '离婚诉讼中子女抚养权的判决标准',
        summary: '解析法院在离婚案件中判决子女抚养权的考虑因素，包括子女的最佳利益原则、父母的抚养能力、子女的意愿等...',
        category: '婚姻家庭',
        categoryId: 'marriage',
        readCount: 5400,
        publishTime: '2023-12-22'
      }
    ],
    
    // 法律常识提示
    legalTips: [
      {
        id: 1,
        title: '签订合同前要仔细阅读条款',
        description: '在签订任何合同前，务必仔细阅读所有条款，特别注意违约责任、争议解决方式等重要内容。'
      },
      {
        id: 2,
        title: '保留重要证据材料',
        description: '在日常生活中要注意保留相关证据，如合同、发票、聊天记录等，这些都可能成为维权的重要依据。'
      },
      {
        id: 3,
        title: '了解诉讼时效规定',
        description: '不同类型的法律纠纷有不同的诉讼时效，超过时效可能丧失胜诉权，要及时维权。'
      },
      {
        id: 4,
        title: '遇到纠纷先协商解决',
        description: '发生纠纷时，可以先尝试协商解决，这样既节省时间成本，也有利于维护双方关系。'
      },
      {
        id: 5,
        title: '必要时寻求专业法律帮助',
        description: '遇到复杂的法律问题时，建议及时咨询专业律师，获得专业的法律建议和帮助。'
      }
    ],
    
    // 过滤后的文章列表
    filteredArticles: []
  },

  onLoad(options) {
    // 获取状态栏高度和胶囊按钮位置
    const systemInfo = wx.getSystemInfoSync()
    const statusBarHeight = systemInfo.statusBarHeight || 20
    const capsuleRect = wx.getMenuButtonBoundingClientRect()
    const navBarHeight = statusBarHeight + (capsuleRect.bottom - statusBarHeight) + (capsuleRect.top - statusBarHeight)
    this.setData({ statusBarHeight, navBarHeight })

    // 初始化过滤文章
    this.filterArticles()
  },

  onShow() {
    // 页面显示时刷新数据
  },

  // 搜索输入
  onSearchInput(e) {
    this.setData({
      searchText: e.detail.value
    })
    
    // 实时搜索
    this.searchArticles()
  },

  // 搜索文章
  searchArticles() {
    const { searchText, knowledgeArticles, hotArticles, legalTips } = this.data
    
    if (!searchText.trim()) {
      this.filterArticles()
      this.setData({
        searchResults: {
          articles: [],
          hotArticles: [],
          tips: [],
          hasResults: false
        }
      })
      return
    }
    
    const keyword = searchText.trim().toLowerCase()
    
    // 搜索知识文章
    const filteredArticles = knowledgeArticles.filter(article => 
      article.title.toLowerCase().includes(keyword) || 
      article.summary.toLowerCase().includes(keyword) ||
      article.category.toLowerCase().includes(keyword)
    )
    
    // 搜索热门文章
    const filteredHotArticles = hotArticles.filter(article =>
      article.title.toLowerCase().includes(keyword) ||
      article.category.toLowerCase().includes(keyword)
    )
    
    // 搜索法律常识
    const filteredTips = legalTips.filter(tip =>
      tip.title.toLowerCase().includes(keyword) ||
      tip.description.toLowerCase().includes(keyword)
    )
    
    // 合并去重文章结果
    const allArticles = [...filteredArticles]
    filteredHotArticles.forEach(hotArticle => {
      if (!allArticles.find(article => article.id === hotArticle.id)) {
        // 将热门文章格式转换为完整文章格式
        const fullArticle = knowledgeArticles.find(article => article.id === hotArticle.id)
        if (fullArticle) {
          allArticles.push(fullArticle)
        }
      }
    })
    
    const hasResults = allArticles.length > 0 || filteredTips.length > 0
    
    this.setData({
      filteredArticles: allArticles,
      searchResults: {
        articles: allArticles,
        hotArticles: filteredHotArticles,
        tips: filteredTips,
        hasResults: hasResults,
        keyword: searchText
      }
    })
  },

  // 返回上一页
  goBack() {
    wx.navigateBack()
  },

  // 选择知识分类
  selectCategory(e) {
    const id = e.currentTarget.dataset.id
    const category = this.data.knowledgeCategories.find(cat => cat.id === id)
    
    if (id === 'all') {
      // 如果是全部分类，则筛选显示
      this.setData({
        selectedCategory: id,
        selectedCategoryName: category ? category.name : '全部文章'
      })
      this.filterArticles()
    } else {
      // 如果是具体分类，跳转到分类详情页
      wx.navigateTo({
        url: `/pages/services/legal/category-detail/category-detail?categoryId=${id}`
      })
    }
  },

  // 根据分类筛选文章
  filterArticles() {
    const { selectedCategory, knowledgeArticles, searchText } = this.data
    
    let filtered = knowledgeArticles
    
    // 按分类筛选
    if (selectedCategory !== 'all') {
      filtered = filtered.filter(article => article.categoryId === selectedCategory)
    }
    
    // 按搜索关键词筛选
    if (searchText.trim()) {
      filtered = filtered.filter(article => 
        article.title.includes(searchText) || 
        article.summary.includes(searchText) ||
        article.category.includes(searchText)
      )
    }
    
    this.setData({
      filteredArticles: filtered
    })
  },

  // 查看文章详情
  viewArticle(e) {
    const id = e.currentTarget.dataset.id
    
    wx.navigateTo({
      url: `/pages/services/legal/article-detail/article-detail?id=${id}`
    })
  },

  // 分享页面
  onShareAppMessage() {
    return {
      title: '法律知识普及 - 学法懂法维权',
      path: '/pages/services/legal/legal',
      imageUrl: '/images/share-legal.jpg'
    }
  },

  // 分享到朋友圈
  onShareTimeline() {
    return {
      title: '法律知识普及 - 学法懂法维权',
      imageUrl: '/images/share-legal.jpg'
    }
  }
})