// venue-detail.js - 场馆详情页面逻辑
Page({
  data: {
    // 页面状态
    loading: true,
    venueId: '',
    
    // 场馆信息
    venue: {
      id: 1,
      name: '市图书馆',
      type: '图书馆',
      image: '/images/venues/library.jpg',
      description: '现代化综合性图书馆，藏书丰富，环境优雅，是市民学习阅读的理想场所。',
      status: 'open',
      statusText: '正常开放',
      openTime: '周一至周日 08:00-22:00',
      floors: '地上6层，地下1层',
      capacity: '2000人',
      address: '甘肃省定西市安定区永定西路123号',
      phone: '0931-1234567',
      features: [
        { icon: 'icon-book', text: '藏书50万册' },
        { icon: 'icon-wifi', text: '免费WiFi覆盖' },
        { icon: 'icon-coffee', text: '咖啡阅读区' },
        { icon: 'icon-study', text: '自习室预约' }
      ],
      facilities: [
        { icon: 'icon-check', name: '无障碍通道' },
        { icon: 'icon-check', name: '空调系统' },
        { icon: 'icon-check', name: '安全监控' },
        { icon: 'icon-check', name: '消防设施' },
        { icon: 'icon-check', name: '停车场' },
        { icon: 'icon-check', name: '母婴室' }
      ],
      rules: [
        '请携带有效身份证件办理借阅证',
        '保持安静，不得大声喧哗',
        '爱护图书，按时归还',
        '禁止携带食物和饮料进入阅览区',
        '请将手机调至静音模式',
        '遵守图书馆各项规章制度'
      ],
      latitude: 35.5817,
      longitude: 104.6264
    },
    
    // 相关活动
    relatedActivities: []
  },

  onLoad(options) {
    console.log('场馆详情页面加载', options);
    
    // 获取场馆ID
    if (options.venueId) {
      this.setData({
        venueId: options.venueId
      });
      this.loadVenueDetail(options.venueId);
    } else {
      // 默认显示图书馆信息
      this.setData({
        loading: false
      });
    }
  },

  // 加载场馆详情
  loadVenueDetail(venueId) {
    console.log('加载场馆详情', venueId);
    
    // 模拟加载数据
    wx.showLoading({
      title: '加载中...'
    });
    
    setTimeout(() => {
      const venues = {
        '1': {
          id: 1,
          name: '市图书馆',
          type: '图书馆',
          image: '/images/venues/library.jpg',
          description: '现代化综合性图书馆，藏书丰富，环境优雅，是市民学习阅读的理想场所。设有多个专业阅览室、自习室、电子阅览室等。',
          status: 'open',
          statusText: '正常开放',
          openTime: '周一至周日 08:00-22:00',
          floors: '地上6层，地下1层',
          capacity: '2000人',
          address: '甘肃省定西市安定区永定西路123号',
          phone: '0931-1234567',
          features: [
            { icon: 'icon-book', text: '藏书50万册' },
            { icon: 'icon-wifi', text: '免费WiFi覆盖' },
            { icon: 'icon-coffee', text: '咖啡阅读区' },
            { icon: 'icon-study', text: '自习室预约' }
          ],
          facilities: [
            { icon: 'icon-check', name: '无障碍通道' },
            { icon: 'icon-check', name: '空调系统' },
            { icon: 'icon-check', name: '安全监控' },
            { icon: 'icon-check', name: '消防设施' },
            { icon: 'icon-check', name: '停车场' },
            { icon: 'icon-check', name: '母婴室' }
          ],
          rules: [
            '请携带有效身份证件办理借阅证',
            '保持安静，不得大声喧哗',
            '爱护图书，按时归还',
            '禁止携带食物和饮料进入阅览区',
            '请将手机调至静音模式',
            '遵守图书馆各项规章制度'
          ],
          latitude: 35.5817,
          longitude: 104.6264
        },
        '2': {
          id: 2,
          name: '市博物馆',
          type: '博物馆',
          image: '/images/venues/museum.jpg',
          description: '展示本地历史文化的综合性博物馆，馆藏文物丰富，展览精彩纷呈，是了解城市历史文化的重要窗口。',
          status: 'open',
          statusText: '正常开放',
          openTime: '周二至周日 09:00-17:00（周一闭馆）',
          floors: '地上4层',
          capacity: '1500人',
          address: '甘肃省定西市安定区中华路456号',
          phone: '0931-2345678',
          features: [
            { icon: 'icon-history', text: '历史文物展' },
            { icon: 'icon-art', text: '艺术品收藏' },
            { icon: 'icon-guide', text: '专业讲解' },
            { icon: 'icon-vr', text: 'VR体验区' }
          ],
          facilities: [
            { icon: 'icon-check', name: '无障碍通道' },
            { icon: 'icon-check', name: '中央空调' },
            { icon: 'icon-check', name: '安全监控' },
            { icon: 'icon-check', name: '消防设施' },
            { icon: 'icon-check', name: '停车场' },
            { icon: 'icon-check', name: '纪念品店' }
          ],
          rules: [
            '请保持安静，文明参观',
            '禁止触摸展品',
            '禁止使用闪光灯拍照',
            '请跟随参观路线有序参观',
            '爱护公共设施',
            '遵守博物馆参观规定'
          ],
          latitude: 35.5827,
          longitude: 104.6274
        },
        '3': {
          id: 3,
          name: '市文化馆',
          type: '文化馆',
          image: '/images/venues/cultural-center.jpg',
          description: '提供各类文化艺术培训和活动的综合性文化场所，设施完善，活动丰富，是市民文化生活的重要场地。',
          status: 'open',
          statusText: '正常开放',
          openTime: '周一至周日 08:30-21:30',
          floors: '地上5层',
          capacity: '1200人',
          address: '甘肃省定西市安定区解放路789号',
          phone: '0931-3456789',
          features: [
            { icon: 'icon-music', text: '音乐培训' },
            { icon: 'icon-dance', text: '舞蹈教室' },
            { icon: 'icon-art', text: '美术工作室' },
            { icon: 'icon-theater', text: '小剧场演出' }
          ],
          facilities: [
            { icon: 'icon-check', name: '多功能厅' },
            { icon: 'icon-check', name: '排练厅' },
            { icon: 'icon-check', name: '录音棚' },
            { icon: 'icon-check', name: '展览厅' },
            { icon: 'icon-check', name: '停车场' },
            { icon: 'icon-check', name: '休息区' }
          ],
          rules: [
            '请按时参加预约的培训课程',
            '爱护教学设备和器材',
            '保持教室整洁',
            '遵守课堂纪律',
            '禁止在非指定区域吸烟',
            '遵守文化馆各项管理规定'
          ],
          latitude: 35.5837,
          longitude: 104.6284
        }
      };
      
      const venue = venues[venueId] || venues['1'];
      
      // 根据场馆类型设置相关活动
      let relatedActivities = [];
      if (venueId === '1') {
        relatedActivities = [
          {
            id: 1,
            title: '书香满城春季阅读节',
            image: '/images/activities/reading-festival.jpg',
            date: '2024-04-15',
            category: '阅读活动',
            isFree: true
          },
          {
            id: 2,
            title: '少儿国学经典诵读',
            image: '/images/activities/children-reading.jpg',
            date: '2024-04-20',
            category: '培训课程',
            isFree: true
          }
        ];
      } else if (venueId === '2') {
        relatedActivities = [
          {
            id: 3,
            title: '丝路文明历史文化展',
            image: '/images/activities/silk-road-exhibition.jpg',
            date: '2024-04-10',
            category: '展览展示',
            isFree: true
          },
          {
            id: 4,
            title: '文物保护知识讲座',
            image: '/images/activities/heritage-lecture.jpg',
            date: '2024-04-25',
            category: '讲座论坛',
            isFree: true
          }
        ];
      } else if (venueId === '3') {
        relatedActivities = [
          {
            id: 5,
            title: '艺术之春文化艺术节',
            image: '/images/activities/art-festival.jpg',
            date: '2024-04-05',
            category: '文艺演出',
            isFree: false
          },
          {
            id: 6,
            title: '陶艺制作体验活动',
            image: '/images/activities/pottery-workshop.jpg',
            date: '2024-04-22',
            category: '体验活动',
            isFree: false
          }
        ];
      }
      
      wx.hideLoading();
      
      this.setData({
        venue,
        relatedActivities,
        loading: false
      });
    }, 800);
  },

  // 返回上一页
  goBack() {
    wx.navigateBack({
      delta: 1
    });
  },

  // 拨打电话
  makePhoneCall() {
    const { venue } = this.data;
    wx.makePhoneCall({
      phoneNumber: venue.phone,
      success: () => {
        console.log('拨打电话成功');
      },
      fail: (err) => {
        console.error('拨打电话失败', err);
        wx.showToast({
          title: '拨打失败',
          icon: 'none'
        });
      }
    });
  },

  // 立即预约
  bookVenue() {
    const { venue } = this.data;
    
    if (venue.status !== 'open') {
      wx.showToast({
        title: '该场馆暂不可预约',
        icon: 'none'
      });
      return;
    }
    
    // 返回到预约页面并传递场馆信息
    const pages = getCurrentPages();
    const prevPage = pages[pages.length - 2];
    
    if (prevPage && prevPage.route === 'pages/services/venue-booking/venue-booking') {
      prevPage.setData({
        selectedVenueIndex: venue.id - 1,
        showBookingModal: true,
        selectedVenue: venue
      });
    }
    
    wx.navigateBack({
      delta: 1
    });
  },

  // 导航到场馆
  navigateToVenue() {
    const { venue } = this.data;
    
    wx.openLocation({
      latitude: venue.latitude,
      longitude: venue.longitude,
      name: venue.name,
      address: venue.address,
      scale: 18,
      success: () => {
        console.log('打开地图成功');
      },
      fail: (err) => {
        console.error('打开地图失败', err);
        wx.showToast({
          title: '打开地图失败',
          icon: 'none'
        });
      }
    });
  },

  // 查看活动详情
  viewActivityDetail(e) {
    const { activity } = e.currentTarget.dataset;
    console.log('查看活动详情', activity);
    
    wx.showToast({
      title: '活动详情功能开发中',
      icon: 'none'
    });
  },

  // 查看更多活动
  viewMoreActivities() {
    const pages = getCurrentPages();
    const prevPage = pages[pages.length - 2];
    
    if (prevPage && prevPage.route === 'pages/services/venue-booking/venue-booking') {
      prevPage.setData({
        currentTab: 2 // 切换到活动报名标签页
      });
    }
    
    wx.navigateBack({
      delta: 1
    });
  },

  // 页面分享
  onShareAppMessage() {
    const { venue } = this.data;
    return {
      title: `${venue.name} - 智慧城市便民服务`,
      path: `/pages/services/venue-booking/venue-detail/venue-detail?venueId=${venue.id}`,
      imageUrl: venue.image
    };
  }
});