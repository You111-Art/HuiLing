// card-wallet.js
Page({
  data: {
    cards: [
      {
        id: 1,
        name: '电子社保卡',
        desc: '中华人民共和国社会保障卡',
        icon: '/images/social-security.png',
        status: 'active',
        statusText: '已激活',
        details: [
          { label: '姓名', value: '张三' },
          { label: '卡号', value: '****1234' },
          { label: '发卡地', value: '甘肃省兰州市' }
        ]
      },
      {
        id: 2,
        name: '电子驾驶证',
        desc: '中华人民共和国机动车驾驶证',
        icon: '/images/driving-license.png',
        status: 'active',
        statusText: '已激活',
        details: [
          { label: '姓名', value: '张三' },
          { label: '证号', value: '****5678' },
          { label: '准驾车型', value: 'C1' }
        ]
      },
      {
        id: 3,
        name: '电子身份证',
        desc: '中华人民共和国居民身份证',
        icon: '/images/id-card.png',
        status: 'pending',
        statusText: '待激活',
        details: [
          { label: '姓名', value: '张三' },
          { label: '证号', value: '****9012' },
          { label: '签发机关', value: '兰州市公安局' }
        ]
      }
    ],
    
    addOptions: [
      {
        type: 'health',
        name: '健康码',
        desc: '疫情防控健康状态证明',
        icon: '/images/health-code.png'
      },
      {
        type: 'student',
        name: '学生证',
        desc: '在校学生身份证明',
        icon: '/images/student-card.png'
      },
      {
        type: 'work',
        name: '工作证',
        desc: '在职人员身份证明',
        icon: '/images/work-card.png'
      },
      {
        type: 'other',
        name: '其他证照',
        desc: '更多电子证照',
        icon: '/images/other-card.png'
      }
    ],
    
    helpItems: [
      {
        icon: '🔒',
        title: '安全保障',
        desc: '采用国家级安全技术，确保证照信息安全可靠'
      },
      {
        icon: '📱',
        title: '便民服务',
        desc: '支持线上线下场景使用，享受便民服务'
      },
      {
        icon: '⚡',
        title: '快速验证',
        desc: '扫码即可快速验证证照真伪和有效性'
      },
      {
        icon: '🌐',
        title: '全国通用',
        desc: '在全国范围内具有同等法律效力'
      }
    ]
  },

  onLoad(options) {
    // 设置导航栏
    wx.setNavigationBarTitle({
      title: '我的卡包'
    })
    
    // 检查登录状态
    this.checkLoginStatus()
  },

  // 检查登录状态
  checkLoginStatus() {
    const userInfo = wx.getStorageSync('userInfo')
    if (!userInfo) {
      wx.showModal({
        title: '提示',
        content: '请先登录后查看卡包',
        confirmText: '去登录',
        success: (res) => {
          if (res.confirm) {
            wx.navigateBack({
              delta: 1
            })
          }
        }
      })
    }
  },

  // 返回上一页
  goBack() {
    wx.navigateBack({
      delta: 1
    })
  },

  // 查看卡片详情
  viewCard(e) {
    const card = e.currentTarget.dataset.card
    
    if (card.status === 'pending') {
      wx.showModal({
        title: '证照未激活',
        content: `您的${card.name}尚未激活，是否前往激活？`,
        confirmText: '去激活',
        success: (res) => {
          if (res.confirm) {
            this.activateCard(card)
          }
        }
      })
      return
    }
    
    // 显示卡片详情
    wx.showModal({
      title: card.name,
      content: `${card.desc}\n\n${card.details.map(item => `${item.label}：${item.value}`).join('\n')}`,
      showCancel: false,
      confirmText: '知道了'
    })
  },

  // 激活卡片
  activateCard(card) {
    wx.showLoading({
      title: '激活中...'
    })
    
    // 模拟激活过程
    setTimeout(() => {
      wx.hideLoading()
      
      // 更新卡片状态
      const cards = this.data.cards
      const cardIndex = cards.findIndex(item => item.id === card.id)
      if (cardIndex !== -1) {
        cards[cardIndex].status = 'active'
        cards[cardIndex].statusText = '已激活'
        
        this.setData({
          cards: cards
        })
      }
      
      wx.showToast({
        title: '激活成功',
        icon: 'success'
      })
    }, 2000)
  },

  // 添加证照
  addCard(e) {
    const type = e.currentTarget.dataset.type
    
    wx.showModal({
      title: '添加证照',
      content: '此功能正在开发中，敬请期待',
      showCancel: false,
      confirmText: '知道了'
    })
  }
})