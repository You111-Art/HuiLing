// services.js
const miniProgramLinks = require('../../utils/mini-program-links')

Component({
  data: {
    builtinButtons: {},
    customButtons: {},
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
    ]
  },

  lifetimes: {
    attached() {
      // 页面加载时的逻辑
    }
  },



  methods: {
    onShow() {
      miniProgramLinks.refresh()
      miniProgramLinks.loadButtons(this)
      // 获取页面参数
      const pages = getCurrentPages()
      const currentPage = pages[pages.length - 1]
      const options = currentPage.options
      
      if (options.section === 'convenience') {
        // 延迟执行滚动，确保页面渲染完成
        setTimeout(() => {
          this.scrollToConvenience()
        }, 300)
      }
    },
    onAppButtonTap() { /* 原生按钮处理启动，阻止事件冒泡到服务项。 */ },
    onLaunchAppError: miniProgramLinks.showAppUnavailable,
    onCustomButtonTap: miniProgramLinks.openButton,
    // 滚动到便民服务板块
    scrollToConvenience() {
      const query = this.createSelectorQuery()
      query.select('.category-section').boundingClientRect((rect) => {
        if (rect) {
          // 查找民生服务板块的索引
          const services = this.data.services
          let targetIndex = -1
          services.forEach((item, index) => {
            if (item.category === '民生服务') {
              targetIndex = index
            }
          })
          
          if (targetIndex >= 0) {
            // 滚动到民生服务板块
            query.select(`.category-section:nth-child(${targetIndex + 1})`).boundingClientRect((targetRect) => {
              if (targetRect) {
                wx.pageScrollTo({
                  scrollTop: targetRect.top - 100, // 留一些顶部间距
                  duration: 500
                })
              }
            }).exec()
          }
        }
      }).exec()
    },

    onServiceTap(e) {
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
    }
  }
})
