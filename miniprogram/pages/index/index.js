// index.js
const builtinKeys = {
  "bus": "交通出行:实时公交",
  "navigation": "交通出行:出行导航",
  "express": "民生服务:菜鸟速递",
  "traffic12123": "交通出行:交管12123",
  "recruitment": "民生服务:招聘服务",
  "town-culture": "文化教育:乡镇风采",
  "anti-fraud": "政务服务:反诈宣传",
  "gansu-app": "政务服务:甘快办",
  "children-vaccine": "便民服务:儿童帮扶",
  "elderly-care": "便民服务:养老服务",
  "housekeeping": "便民服务:家政服务",
  "legal": "便民服务:法律咨询"
}
const app = getApp()
const { formatTime } = require('../../utils/util')
const { imageUrl, onImageError } = require('../../utils/image.js')

const miniProgramLinks = require('../../utils/mini-program-links')

Component({
  data: {
    services: [
      { category: '便民服务', items: [] },
      {
        category: '政务服务',
        description: '法律咨询/反诈宣传/日常办对',
        items: [
          { name: '招商服务', icon: '/images/news-active.png', url: '/pages/services/investment/investment', desc: '招商政策、在线咨询与涉企事项' },
          { name: '政府通讯录', icon: '/images/daily-affairs.png', url: '/pages/services/directory/directory', desc: '部门及办事窗口电话查询' },
          { name: '智慧政策', icon: '/images/news-active.png', url: '/pages/services/smart-policy/smart-policy', desc: '惠民政策、惠企政策与政策速递' },
          { name: '法律咨询', icon: '/images/legal.png', url: '/pages/services/legal/legal', desc: '律师咨询和法律咨询' },
          { name: '反诈宣传', icon: '/images/anti-fraud.png', url: '/pages/services/anti-fraud/anti-fraud', desc: '反欺诈宣传和防骗(高频/低频/活动中频)' },
          { name: '甘快办', icon: '/images/daily-affairs.png', desc: '甘肃省政务服务网', miniProgram: true, appId: 'wx0c420300ea704fe7' }
        ]
      },
      // 111
      {
        category: '交通出行',
        description: '实时公交/出行导航/客运停车',
        items: [
          { name: '实时公交', icon: '/images/bus-realtime.png', url: '/pages/services/bus-realtime/bus-realtime', desc: '显示公交信息', miniProgram: true, appId: 'wxb9e506ed4f66afc4' },
          { name: '找充电桩', icon: '/images/navigation.png', desc: '进入腾讯地图查找附近充电桩', miniProgram: true, appId: 'wx7643d5f831302ab0' },
          { name: '出行导航', icon: '/images/navigation.png', desc: '腾讯地图', miniProgram: true, appId: 'wx7643d5f831302ab0' },
          { name: '客运停车', icon: '/images/passenger-transport.png', url: '/pages/services/passenger-transport/passenger-transport', desc: '联合客运下车站点信息(高频/低频/活动中频)' },
          { name: '交管12123', icon: '/images/traffic-12123.png', desc: '交通违法查询处理', miniProgram: true, appId: 'wx49a80525eebd2583' },
        ]
      },
      {
        category: '民生服务',
        description: '信用服务/家政服务/养老服务/快递服务/招聘服务',
        items: [
          // { name: '信用服务', icon: '/images/credit.png', url: '/pages/services/credit/credit', desc: '个人信用的查询' },
          { name: '产业发展', icon: '/images/township.png', url: '/pages/services/industry/industry', desc: '供需、农技、农机与企业品牌' },
          { name: '家政服务', icon: '/images/housekeeping.png', url: '/pages/services/housekeeping/housekeeping', desc: '家政外接(联系方式、工作时间等)' },
          { name: '养老服务', icon: '/images/elderly-care.png', url: '/pages/services/elderly-care/elderly-care', desc: '养老政策' },
          { name: '菜鸟速递', icon: '/images/express.png', url: '/pages/services/express/express', desc: '快递查询和快递站点查询', miniProgram: true, appId: 'wx99007df82e840301' },
          { name: '儿童帮扶', icon: '/images/children-vaccine.png', url: '/pages/services/children-vaccine/children-vaccine', desc: '在线预约: 工作日预约和疫苗相关信息' },
          { name: '招聘服务', icon: '/images/recruitment.png', url: '/pages/services/recruitment/recruitment', desc: '求职信息和招聘信息', miniProgram: true, appId: 'wxebef735baa48c8fb' },
          // { name: '保险服务', icon: '/images/insurance.png', url: '/pages/services/insurance/insurance', desc: '求职信息和招聘信息' },
        ]
      },
      {
        category: '文化教育',
        description: '学区划分/乡镇风采/三馆预约',
        items: [
          { name: '学区划分', icon: '/images/school-district.png', url: '/pages/services/school-district/school-district', desc: '学区划分区域图' },
          { name: '乡镇风采', icon: '/images/township.png', url: '/pages/services/town-culture/town-culture', desc: '乡镇风采介绍和传统乡镇信息' },
          { name: '三馆预约', icon: '/images/venue-booking.png', url: '/pages/services/venue-booking/venue-booking', desc: '三馆预约系列和场馆信息(营业时间、预约类型)' }
        ]
      }
    ],
    builtinButtons: {},
    customButtons: {},
    homeConvenienceButtons: [],
    refresherTriggered: false,
    searchKeyword: '',
    showSearchResults: false,
    searchResults: [],
    // 轮播图数据 - 将从后端加载
    carouselImages: [],
    currentCarouselIndex: 0,
    // 所有服务数据用于搜索
    allServices: [],
    // 服务类型映射
    serviceMap: {
      'bus': { name: '实时公交', url: '/pages/services/bus-realtime/bus-realtime', miniProgram: true, appId: 'wxb9e506ed4f66afc4' },
      'navigation': { name: '出行导航', miniProgram: true, appId: 'wx7643d5f831302ab0' },
      'express': { name: '菜鸟速递', url: '/pages/services/express/express', miniProgram: true, appId: 'wx99007df82e840301' },
      'traffic12123': { name: '交管12123', miniProgram: true, appId: 'wx49a80525eebd2583' },
      'recruitment': { name: '招聘服务', url: '/pages/services/recruitment/recruitment', miniProgram: true, appId: 'wxebef735baa48c8fb' },
      'town-culture': { name: '乡镇风采', url: '/pages/services/town-culture/town-culture' },
      'anti-fraud': { name: '反诈宣传', url: '/pages/services/anti-fraud/anti-fraud' },
      'gansu-app': { name: '甘快办', miniProgram: true, appId: 'wx0c420300ea704fe7' }
    },
    // 便民服务映射
    convenienceMap: {
      'children-vaccine': { name: '儿童帮扶', url: '/pages/services/children-vaccine/children-vaccine' },
      'elderly-care': { name: '养老服务', url: '/pages/services/elderly-care/elderly-care' },
      'housekeeping': { name: '家政服务', url: '/pages/services/housekeeping/housekeeping' },
      'legal': { name: '法律咨询', url: '/pages/services/legal/legal' }
    }
  },



  observers: {
    'allServices, builtinButtons, customButtons': function () {
      this.buildHomeSections()
    }
  },

  lifetimes: {
    attached() {
      this.loadHomeBanners() // 加载首页轮播图
      this.initAllServices()
    }
  },

  methods: {
    buildHomeSections() {
      const titles = ['智慧政策', '产业发展', '招商服务', '其他功能', '生活信息', '今日安定']
      const sections = titles.map((title, i) => ({title, tone: 'tone-' + i, items: []}))
      const navigationNames = ['甘快办', '菜鸟速递', '公交查询', '找充电桩', '出行导航', '客运中心', '交管12123']
      const aliases = { '实时公交': '公交查询', '客运停车': '客运中心' }
      const navigation = { title: '便民导航', tone: 'navigation-section', items: [] }
      const seen = new Set()
      this.data.allServices.forEach(service => {
        const button = this.data.builtinButtons[service.builtinKey || builtinKeys[service.id]]
        if ((button && button.deleted) || seen.has(service.name)) return
        seen.add(service.name)
        const i = ['家政服务', '养老服务', '儿童帮扶'].includes(service.name) ? 4 : service.name === '乡镇风采' ? 5 : ['智慧政策', '政府通讯录'].includes(service.name) ? 0 : service.name === '产业发展' ? 1 : service.name === '招商服务' ? 2 : 3
        const name = aliases[service.name] || service.name
        const target = navigationNames.includes(name) ? navigation : sections[i]
        target.items.push({...service, sourceName: service.name, button, name: service.name === '智慧政策' ? '政策速递' : (aliases[service.name] || (button ? button.name : service.name)), icon: button ? button.imageUrl : service.icon})
      })
      Object.keys(this.data.customButtons).forEach(section => {
        if (section === '首页广告位') return
        const i = titles.indexOf(section)
        this.data.customButtons[section].forEach(button => {
          if (button.deleted) return
          const name = aliases[button.name] || button.name
          const target = navigationNames.includes(name) || section === '便民导航' ? navigation : sections[i < 0 ? 3 : i]
          const entry = {id: 'custom-' + button.id, name, icon: button.imageUrl, button}
          const existing = target === navigation ? target.items.findIndex(item => item.name === name) : -1
          if (existing >= 0) target.items[existing] = entry
          else target.items.push(entry)
        })
      })
      sections[0].items.sort((a, b) => Number(b.sourceName === '智慧政策') - Number(a.sourceName === '智慧政策'))
      navigation.items.sort((a, b) => navigationNames.indexOf(a.name) - navigationNames.indexOf(b.name))
      this.setData({homeSections: [navigation, sections[4], sections[5], ...sections.slice(0, 4)]})
    },
    onShow() { miniProgramLinks.refresh()
      miniProgramLinks.loadButtons(this)
    },
    onAppButtonTap() { /* 原生按钮处理启动，阻止事件冒泡到服务项。 */ },
    onLaunchAppError: miniProgramLinks.showAppUnavailable,
    onCustomButtonTap: miniProgramLinks.openButton,
    // 获取后端图片URL
    onCategoryServiceTap(e) {
      const { url, external, miniProgram, appId, name } = e.currentTarget.dataset

      // 特殊处理：暂未开通的功能
      if (name === '信用服务' || name === '学区划分' || name === '客运停车') {
        wx.showModal({
          title: '功能提示',
          content: '该功能暂未开通，敬请期待！',
          showCancel: false,
          confirmText: '我知道了'
        })
        return
      }

      if (miniProgram && appId) {
        // 跳转到其他小程序
        wx.navigateToMiniProgram({
          appId: appId,
          path: miniProgramLinks.pathFor(appId), // 默认跳转到首页
          success: () => {
            console.log(`成功跳转到${name}小程序`)
          },
          fail: (err) => {
            console.error('跳转小程序失败:', err)
            wx.showModal({
              title: '提示',
              content: `无法打开${name}小程序，请确保已安装该应用`,
              showCancel: false,
              confirmText: '知道了'
            })
          }
        })
      } else if (url) {
        if (external) {
          // 外部链接，使用web-view打开
          wx.navigateTo({
            url: `/pages/webview/webview?url=${encodeURIComponent(url)}&title=甘快办`
          })
        } else {
          // 内部页面跳转
          wx.navigateTo({
            url: url
          })
        }
      } else {
        wx.showToast({
          title: '功能开发中',
          icon: 'none'
        })
      }
    },
    getBackendImageUrl: imageUrl,
    onImageError,

    // 加载首页轮播图数据
    async loadHomeBanners() {
      try {
        console.log('开始加载首页轮播图数据')

        const http = require('../../utils/request.js')
        const response = await http.get('/home/banners')

        console.log('首页轮播图API响应:', response)

        if (Array.isArray(response) && response.length) {
          // 转换数据格式并设置图片URL
          const carouselImages = response.map(banner => ({
            id: banner.id,
            title: banner.title,
            url: this.getBackendImageUrl(banner.image),
            linkUrl: banner.linkUrl || banner.link_url // 支持两种字段名
          }))

          this.setData({
            carouselImages: carouselImages
          })

          console.log('首页轮播图加载成功，共', carouselImages.length, '张')
        } else {
          console.warn('首页轮播图数据格式不正确:', response)
          this.setFallbackCarouselImages()
        }
      } catch (error) {
        console.error('加载首页轮播图失败:', error)
        this.setFallbackCarouselImages()
      }
    },

    // 设置备用轮播图数据
    setFallbackCarouselImages() {
      console.log('使用备用轮播图数据')
      const fallbackImages = [
        {
          id: 1,
          title: '智慧城市服务平台',
          url: this.getBackendImageUrl('/images/banners/crop.jpg'),
          linkUrl: '/pages/index/index'
        },
        {
          id: 2,
          title: '便民服务大厅',
          url: this.getBackendImageUrl('/images/banners/gym.jpg'),
          linkUrl: '/pages/index/index'
        },
        {
          id: 3,
          title: '美丽乡村风光',
          url: this.getBackendImageUrl('/images/banners/lake.jpg'),
          linkUrl: '/pages/services/town-culture/town-culture'
        },
        {
          id: 4,
          title: '数字化政务服务',
          url: this.getBackendImageUrl('/images/banners/night.jpg'),
          linkUrl: '/pages/index/index'
        },
        {
          id: 5,
          title: '绿色生态发展',
          url: this.getBackendImageUrl('/images/banners/square.jpg'),
          linkUrl: '/pages/services/town-culture/town-culture'
        },
        {
          id: 6,
          title: '传统文化传承',
          url: this.getBackendImageUrl('/images/banners/temple.jpg'),
          linkUrl: '/pages/services/town-culture/town-culture'
        }
      ]

      this.setData({
        carouselImages: fallbackImages
      })
    },

    // 轮播图点击处理
    onCarouselTap(e) {
      const index = e.currentTarget.dataset.index
      const carousel = this.data.carouselImages[index]

      if (carousel && carousel.linkUrl) {
        console.log('轮播图点击跳转:', carousel.linkUrl)

        // 判断是否是外部链接
        if (carousel.linkUrl.startsWith('http://') || carousel.linkUrl.startsWith('https://')) {
          // 外部链接，使用web-view打开
          wx.navigateTo({
            url: `/pages/webview/webview?url=${encodeURIComponent(carousel.linkUrl)}&title=${carousel.title}`
          })
        } else if (carousel.linkUrl.startsWith('/pages/')) {
          // 内部页面跳转
          if (['/pages/index/index', '/pages/services/services', '/pages/news/news', '/pages/profile/profile'].includes(carousel.linkUrl.split('?')[0])) {
            // 服务页面使用switchTab
            wx.switchTab({
              url: carousel.linkUrl.replace('/pages/services/services', '/pages/index/index').split('?')[0],
              fail: () => {
                wx.navigateTo({
                  url: carousel.linkUrl,
                  fail: () => {
                    wx.showToast({
                      title: '页面跳转失败',
                      icon: 'none'
                    })
                  }
                })
              }
            })
          } else {
            // 其他页面使用navigateTo
            wx.navigateTo({
              url: carousel.linkUrl,
              fail: () => {
                wx.showToast({
                  title: '页面跳转失败',
                  icon: 'none'
                })
              }
            })
          }
        }
      }
    },

    // 初始化所有服务数据
    initAllServices() {
      const allServices = [
        // 主要服务
        { id: 'bus', name: '实时公交', icon: '/images/bus-realtime.png', desc: '实时查看公交到站信息', ...this.data.serviceMap.bus },
        { id: 'navigation', name: '出行导航', icon: '/images/navigation.png', desc: '智能路线规划导航', ...this.data.serviceMap.navigation },
        { id: 'express', name: '菜鸟速递', icon: '/images/express.png', desc: '快递查询和寄件服务', ...this.data.serviceMap.express },
        { id: 'traffic12123', name: '交管12123', icon: '/images/traffic-12123.png', desc: '交通违法查询处理', ...this.data.serviceMap['traffic12123'] },
        { id: 'recruitment', name: '招聘服务', icon: '/images/recruitment.png', desc: '求职招聘信息发布', ...this.data.serviceMap.recruitment },
        { id: 'town-culture', name: '乡镇风采', icon: '/images/township.png', desc: '乡镇文化风采展示', ...this.data.serviceMap['town-culture'] },
        { id: 'anti-fraud', name: '反诈宣传', icon: '/images/anti-fraud.png', desc: '防范电信网络诈骗', ...this.data.serviceMap['anti-fraud'] },
        { id: 'gansu-app', name: '甘快办', icon: '/images/daily-affairs.png', desc: '甘肃省政务服务', ...this.data.serviceMap['gansu-app'] },
        // 便民服务
        { id: 'children-vaccine', name: '儿童帮扶', icon: '/images/children-vaccine.png', desc: '儿童疫苗预约接种', ...this.data.convenienceMap['children-vaccine'] },
        { id: 'elderly-care', name: '养老服务', icon: '/images/elderly-care.png', desc: '养老政策咨询服务', ...this.data.convenienceMap['elderly-care'] },
        { id: 'housekeeping', name: '家政服务', icon: '/images/housekeeping.png', desc: '专业家政保洁服务', ...this.data.convenienceMap.housekeeping },
        { id: 'legal', name: '法律咨询', icon: '/images/legal.png', desc: '专业法律咨询服务', ...this.data.convenienceMap.legal }
      ]
      this.setData({ allServices: [...allServices, ...this.data.services.flatMap(group => group.items.map(item => ({ ...item, id: group.category + ':' + item.name, builtinKey: group.category + ':' + item.name, categoryService: true })))] })
    },

    // 加载数据
    // 搜索输入处理
    onSearchInput(e) {
      const keyword = e.detail.value
      this.setData({ searchKeyword: keyword })

      if (keyword.trim()) {
        this.performSearch(keyword)
        this.setData({ showSearchResults: true })
      } else {
        this.setData({
          showSearchResults: false,
          searchResults: []
        })
      }
    },

    // 搜索确认
    onSearchConfirm(e) {
      const keyword = e.detail.value
      if (keyword.trim()) {
        this.performSearch(keyword)
        this.setData({ showSearchResults: true })
      }
    },

    // 执行搜索
    performSearch(keyword) {
      const customServices = Object.keys(this.data.customButtons).filter(section => section !== '首页广告位').flatMap(section =>
        this.data.customButtons[section].map(button => ({ id: 'custom-' + button.id, name: button.name, icon: button.imageUrl, button })))
      const results = [...this.data.allServices, ...customServices].filter(service => {
        const button = this.data.builtinButtons[service.builtinKey || builtinKeys[service.id]]
        return !button || !button.deleted
      }).map(service => {
        const button = this.data.builtinButtons[service.builtinKey || builtinKeys[service.id]]
        return button ? { ...service, name: button.name, icon: button.imageUrl, button } : service
      }).filter(service => {
        return service.name.includes(keyword) ||
               (service.desc && service.desc.includes(keyword))
      })
      this.setData({ searchResults: results })
    },

    // 关闭搜索
    onCloseSearch() {
      this.setData({
        showSearchResults: false,
        searchKeyword: '',
        searchResults: []
      })
    },

    // 搜索结果点击
    onSearchResultTap(e) {
      const item = e.currentTarget.dataset.item
      if (item.button) return miniProgramLinks.openButton({ currentTarget: { dataset: { button: item.button } } })
      if (item.categoryService) return this.onCategoryServiceTap({ currentTarget: { dataset: { ...item, name: item.sourceName || item.name } } })
      const { url, external, miniProgram, appId, name } = item

      if (miniProgram && appId) {
        // 跳转到其他小程序
        wx.navigateToMiniProgram({
          appId: appId,
          path: miniProgramLinks.pathFor(appId),
          success: () => {
            console.log(`成功跳转到${name}小程序`)
          },
          fail: (err) => {
            console.error('跳转小程序失败:', err)
            wx.showModal({
              title: '提示',
              content: `无法打开${name}小程序，请确保已安装该应用`,
              showCancel: false,
              confirmText: '知道了'
            })
          }
        })
      } else if (url) {
        if (external) {
          // 外部链接
          wx.navigateTo({
            url: `/pages/webview/webview?url=${encodeURIComponent(url)}&title=${name}`
          })
        } else {
          // 内部页面跳转
          wx.navigateTo({
            url: url,
            fail: () => {
              wx.showToast({
                title: '功能开发中',
                icon: 'none'
              })
            }
          })
        }
      } else {
        wx.showToast({
          title: '功能开发中',
          icon: 'none'
        })
      }

      // 关闭搜索结果
      this.onCloseSearch()
    },

    // 下拉刷新
    async onPullDownRefresh() {
      if (this.data.refresherTriggered) return
      this.setData({ refresherTriggered: true })
      try {
        miniProgramLinks.refresh()
        const [loaded] = await Promise.all([miniProgramLinks.loadButtons(this), this.loadHomeBanners()])
        wx.showToast({ title: loaded ? '刷新成功' : '服务按钮加载失败，请重试', icon: loaded ? 'success' : 'none' })
      } finally {
        this.setData({ refresherTriggered: false })
      }
    },

    // 滚动到底部
    onScrollToLower() {
      console.log('滚动到底部')
    },


    // 扫一扫功能
    onScanTap() {
      wx.scanCode({
        success: (res) => {
          console.log('扫码结果:', res)
          // 处理扫码结果
          wx.showToast({
            title: '扫码成功',
            icon: 'success'
          })
        },
        fail: (err) => {
          wx.showToast({
            title: '扫码失败',
            icon: 'none'
          })
        }
      })
    },

    // 服务点击处理
    onServiceTap(e) {
      const type = e.currentTarget.dataset.type
      const service = this.data.serviceMap[type]

      if (!service) {
        wx.showToast({
          title: '功能开发中',
          icon: 'none'
        })
        return
      }

      const { url, external, miniProgram, appId, name } = service

      if (miniProgram && appId) {
        // 跳转到其他小程序
        wx.navigateToMiniProgram({
          appId: appId,
          path: miniProgramLinks.pathFor(appId), // 默认跳转到首页
          success: () => {
            console.log(`成功跳转到${name}小程序`)
          },
          fail: (err) => {
            console.error('跳转小程序失败:', err)
            wx.showModal({
              title: '提示',
              content: `无法打开${name}小程序，请确保已安装该应用`,
              showCancel: false,
              confirmText: '知道了'
            })
          }
        })
      } else if (url) {
        if (external) {
          // 外部链接，使用web-view打开
          wx.navigateTo({
            url: `/pages/webview/webview?url=${encodeURIComponent(url)}&title=${name}`
          })
        } else {
          // 内部页面跳转
          wx.navigateTo({
            url: url,
            fail: () => {
              wx.showToast({
                title: '功能开发中',
                icon: 'none'
              })
            }
          })
        }
      } else {
        wx.showToast({
          title: '功能开发中',
          icon: 'none'
        })
      }
    },

    // 便民服务点击处理
    onConvenienceService(e) {
      const type = e.currentTarget.dataset.type
      const service = this.data.convenienceMap[type]

      if (service && service.url) {
        wx.navigateTo({
          url: service.url,
          fail: () => {
            wx.showToast({
              title: '功能开发中',
              icon: 'none'
            })
          }
        })
      } else {
        wx.showToast({
          title: '功能开发中',
          icon: 'none'
        })
      }
    },

    // 公告横幅点击
    onAnnouncementTap() {
      // 直接跳转到外部网站
      wx.navigateTo({
        url: `/pages/webview/webview?url=${encodeURIComponent('http://www.adsdic.com/')}&title=凤城人力资源有限责任公司`,
        fail: () => {
          wx.showToast({
            title: '页面跳转失败',
            icon: 'none'
          })
        }
      })
    },

    // 跳转到城市服务
    goToServices() {
      wx.switchTab({
        url: '/pages/index/index'
      })
    },

    // 跳转到便民服务
    goToConvenience() {
      wx.switchTab({
        url: '/pages/index/index'
      })
    },

    // 跳转到新闻页面
    goToNews() {
      wx.switchTab({
        url: '/pages/news/news'
      })
    },

    // 轮播图切换处理
    onCarouselChange(e) {
      const current = e.detail.current
      this.setData({
        currentCarouselIndex: current
      })
    }
  }
})
