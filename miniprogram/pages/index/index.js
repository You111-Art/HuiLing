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
const config = require('../../utils/config.js')

const miniProgramLinks = require('../../utils/mini-program-links')

Component({
  data: {
    builtinButtons: {},
    customButtons: {},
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



  lifetimes: {
    attached() {
      this.loadData()
      this.loadHomeBanners() // 加载首页轮播图
      this.initAllServices()
    }
  },

  methods: {
    onShow() { miniProgramLinks.refresh()
      miniProgramLinks.loadButtons(this)
    },
    onAppButtonTap() { /* 原生按钮处理启动，阻止事件冒泡到服务项。 */ },
    onLaunchAppError: miniProgramLinks.showAppUnavailable,
    onCustomButtonTap: miniProgramLinks.openButton,
    // 获取后端图片URL
    getBackendImageUrl(imagePath) {
      if (!imagePath) return ''
      // 如果已经是完整URL，直接返回
      if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
        return imagePath
      }
      // 使用专门的图片控制器路径，绕过JWT拦截器
      // 将 /images/banners/xxx.jpg 转换为 http://localhost:8080/api/images/banners/xxx.jpg
      return `${config.baseURL}${imagePath}`
    },

    // 加载首页轮播图数据
    async loadHomeBanners() {
      try {
        console.log('开始加载首页轮播图数据')
        
        const http = require('../../utils/request.js')
        const response = await http.get('/home/banners')
        
        console.log('首页轮播图API响应:', response)
        
        if (response && Array.isArray(response)) {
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
          linkUrl: '/pages/services/services'
        },
        {
          id: 2,
          title: '便民服务大厅',
          url: this.getBackendImageUrl('/images/banners/gym.jpg'),
          linkUrl: '/pages/services/services'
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
          linkUrl: '/pages/services/services'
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
          if (carousel.linkUrl.includes('services/services')) {
            // 服务页面使用switchTab
            wx.switchTab({
              url: carousel.linkUrl,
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
      this.setData({ allServices })
    },

    // 加载数据
    loadData() {
      // 重新加载轮播图数据
      this.loadHomeBanners()
      console.log('加载首页数据')
    },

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
      const results = this.data.allServices.filter(service => {
        const button = this.data.builtinButtons[builtinKeys[service.id]]
        return !button || !button.deleted
      }).map(service => {
        const button = this.data.builtinButtons[builtinKeys[service.id]]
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
    onPullDownRefresh() {
      this.setData({
        refresherTriggered: true
      })
      
      // 模拟刷新数据
      setTimeout(() => {
        this.loadData()
        this.setData({
          refresherTriggered: false
        })
        wx.showToast({
          title: '刷新成功',
          icon: 'success'
        })
      }, 1500)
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
        url: '/pages/services/services'
      })
    },

    // 跳转到便民服务
    goToConvenience() {
      wx.switchTab({
        url: '/pages/services/services?section=convenience'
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