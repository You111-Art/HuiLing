// venue-booking.js - 三馆预约页面逻辑
const venueBookingService = require('../../../services/venueBookingService.js')

Page({
  data: {
    // 当前标签页
    currentTab: 0,
    
    // 搜索关键词
    searchKeyword: '',
    
    // 日期相关
    today: '',
    maxDate: '',
    selectedDate: '',
    
    // 场馆选择
    selectedVenueIndex: -1,
    venueNames: [],
    
    // 预约弹窗
    showBookingModal: false,
    selectedVenue: null,
    // 详情弹窗
    showDetailModal: false,
    currentDetail: null,
    
    // 预约表单
    bookingForm: {
      date: '',
      timeSlot: '',
      peopleCount: 1,
      phone: '',
      purpose: ''
    },
    
    // 时间段
    timeSlots: [
      { value: '09:00-11:00', label: '上午 09:00-11:00', available: true },
      { value: '14:00-16:00', label: '下午 14:00-16:00', available: true },
      { value: '16:00-18:00', label: '下午 16:00-18:00', available: true },
      { value: '19:00-21:00', label: '晚上 19:00-21:00', available: false }
    ],
    
    // 场馆列表 - 三馆（图书馆、博物馆、文化馆）
    venues: [
      {
        id: 1,
        name: '市图书馆',
        description: '现代化综合性图书馆，提供图书借阅、数字阅读、学术研究等服务',
        image: '/images/venues/library.jpg',
        openTime: '周一至周日 08:00-22:00',
        capacity: 1200,
        status: 'open',
        statusText: '正常开放',
        type: 'library',
        facilities: ['自习室', '会议室', '电子阅览室', '多媒体室'],
        address: '甘肃省定西市安定区永定西路123号',
        phone: '0931-1234567'
      },
      {
        id: 2,
        name: '市博物馆',
        description: '展示本地历史文化和自然遗产，传承城市文明',
        image: '/images/venues/museum.jpg',
        openTime: '周二至周日 09:00-17:00（周一闭馆）',
        capacity: 800,
        status: 'open',
        statusText: '正常开放',
        type: 'museum',
        facilities: ['历史文物展厅', '自然科学展厅', '临时展厅', '多功能报告厅'],
        address: '甘肃省定西市安定区中华路456号',
        phone: '0931-2345678'
      },
      {
        id: 3,
        name: '市文化馆',
        description: '公共文化服务中心，提供文艺培训、演出活动、群众文化服务',
        image: '/images/venues/cultural-center.jpg',
        openTime: '周一至周日 08:30-21:30',
        capacity: 600,
        status: 'open',
        statusText: '正常开放',
        type: 'cultural',
        facilities: ['舞蹈排练厅', '音乐培训室', '美术创作室', '多功能演出厅'],
        address: '甘肃省定西市安定区解放路789号',
        phone: '0931-3456789'
      }
    ],
    
    
    // 预约记录
    bookingsList: [
      // 注释掉虚拟数据，使用真实预约数据
      // {
      //   id: 1,
      //   bookingNumber: 'BK202403150001',
      //   venueName: '市图书馆',
      //   venueId: 1,
      //   bookingDate: '2024-03-20',
      //   timeSlot: '09:00-11:00',
      //   peopleCount: 2,
      //   phone: '138****5678',
      //   purpose: '学习讨论',
      //   status: 'confirmed',
      //   statusText: '已确认',
      //   createTime: '2024-03-15 10:30:00'
      // },
      // {
      //   id: 2,
      //   bookingNumber: 'BK202403140002',
      //   venueName: '市博物馆',
      //   venueId: 2,
      //   bookingDate: '2024-03-18',
      //   timeSlot: '14:00-16:00',
      //   peopleCount: 5,
      //   phone: '139****1234',
      //   purpose: '参观学习',
      //   status: 'pending',
      //   statusText: '待确认',
      //   createTime: '2024-03-14 16:20:00'
      // }
    ]
  },

  onLoad(options) {
    this.initData();
    this.initDates();
  },

  onShow() {
    // 页面显示时刷新数据，确保状态最新
    this.initData();
  },

  // 初始化数据
  initData() {
    const venueNames = this.data.venues.map(venue => venue.name);
    this.setData({ venueNames });
    // 从后端加载我的预约
    this.loadMyBookings();
  },

  // 从后端加载当前用户的预约记录
  loadMyBookings() {
    venueBookingService.getMyBookings({ page: 0, size: 50 })
      .then(res => {
        // res 已被 http.js 解包，是 ApiResponse.data，即 Page 对象
        const rawData = res && res.data ? res.data : res
        const list = (rawData && rawData.content) ? rawData.content : (Array.isArray(rawData) ? rawData : [])
        const bookingsList = list.map(item => ({
          id: item.id,
          bookingNumber: item.bookingNumber,
          venueName: item.venueName,
          bookingDate: item.bookingDate,
          timeSlot: item.timeSlot,
          peopleCount: item.peopleCount,
          phone: item.phone,
          purpose: item.purpose,
          status: item.status,
          statusText: item.statusText,
          createdAt: item.createdAt
        }))
        this.setData({ bookingsList })
      })
      .catch(err => {
        console.error('加载我的预约失败:', err)
        // 降级：读本地缓存
        try {
          const saved = wx.getStorageSync('venue_bookings') || []
          this.setData({ bookingsList: saved })
        } catch (e) {
          this.setData({ bookingsList: [] })
        }
      })
  },

  // 初始化日期
  initDates() {
    const today = new Date();
    const maxDate = new Date();
    maxDate.setDate(today.getDate() + 30); // 最多可预约30天后
    
    this.setData({
      today: this.formatDate(today),
      maxDate: this.formatDate(maxDate)
    });
  },

  // 格式化日期
  formatDate(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  },

  // 保存预约数据到本地存储
  saveBookingsToStorage(bookingsList) {
    try {
      wx.setStorageSync('venue_bookings', bookingsList);
      console.log('预约数据已保存到本地存储');
    } catch (error) {
      console.error('保存预约数据失败:', error);
      wx.showToast({
        title: '数据保存失败',
        icon: 'none',
        duration: 2000
      });
    }
  },

  // 清除本地存储的预约数据（可用于调试）
  clearBookingsStorage() {
    try {
      wx.removeStorageSync('venue_bookings');
      console.log('本地预约数据已清除');
      this.setData({
        bookingsList: [],
        filteredBookings: []
      });
    } catch (error) {
      console.error('清除本地数据失败:', error);
    }
  },

  // 切换标签页
  switchTab(e) {
    const index = parseInt(e.currentTarget.dataset.index);
      this.setData({
        currentTab: index
      });
  },

  // 搜索输入
  onSearchInput(e) {
    const keyword = e.detail.value;
    this.setData({
      searchKeyword: keyword
    });
  },

  // 日期选择
  onDateChange(e) {
    this.setData({
      selectedDate: e.detail.value
    });
  },

  // 场馆选择
  onVenueChange(e) {
    this.setData({
      selectedVenueIndex: e.detail.value
    });
  },

  // 快速预约
  quickBooking() {
    const { selectedDate, selectedVenueIndex, venues } = this.data;
    
    if (!selectedDate) {
      wx.showToast({
        title: '请选择预约日期',
        icon: 'none'
      });
      return;
    }
    
    if (selectedVenueIndex < 0) {
      wx.showToast({
        title: '请选择预约场馆',
        icon: 'none'
      });
      return;
    }
    
    const selectedVenue = venues[selectedVenueIndex];
    this.setData({
      selectedVenue,
      showBookingModal: true,
      'bookingForm.date': selectedDate
    });
  },

  // 查看场馆详情
  viewVenueDetail(e) {
    const venue = e.currentTarget.dataset.venue;
    wx.navigateTo({
      url: `./venue-detail/venue-detail?venueId=${venue.id}`
    });
  },

  // 预约场馆
  bookVenue(e) {
    const venue = e.currentTarget.dataset.venue;
    
    if (venue.status !== 'open') {
      wx.showToast({
        title: '该场馆暂不可预约',
        icon: 'none'
      });
      return;
    }
    
    this.setData({
      selectedVenue: venue,
      showBookingModal: true
    });
  },

  // 显示/隐藏预约弹窗
  hideBookingModal() {
    this.setData({
      showBookingModal: false,
      selectedVenue: null,
      bookingForm: {
        date: '',
        timeSlot: '',
        peopleCount: 1,
        phone: '',
        purpose: ''
      }
    });
  },

  // 预约表单输入
  onBookingDateChange(e) {
    this.setData({
      'bookingForm.date': e.detail.value
    });
  },

  selectTimeSlot(e) {
    const slot = e.currentTarget.dataset.slot;
    if (!slot.available) return;
    
    this.setData({
      'bookingForm.timeSlot': slot.value
    });
  },

  changePeopleCount(e) {
    const type = e.currentTarget.dataset.type;
    let count = this.data.bookingForm.peopleCount;
    
    if (type === 'plus') {
      count++;
    } else if (type === 'minus' && count > 1) {
      count--;
    }
    
    this.setData({
      'bookingForm.peopleCount': count
    });
  },

  onPhoneInput(e) {
    this.setData({
      'bookingForm.phone': e.detail.value
    });
  },

  onPurposeInput(e) {
    this.setData({
      'bookingForm.purpose': e.detail.value
    });
  },

  // 确认预约
  async confirmBooking() {
    const { bookingForm, selectedVenue } = this.data;
    
    // 检查是否选择了场馆
    if (!selectedVenue) {
      wx.showToast({
        title: '请选择预约场馆',
        icon: 'none'
      });
      return;
    }
    
    if (!bookingForm.date) {
      wx.showToast({
        title: '请选择预约日期',
        icon: 'none'
      });
      return;
    }
    
    if (!bookingForm.timeSlot) {
      wx.showToast({
        title: '请选择时间段',
        icon: 'none'
      });
      return;
    }
    
    if (!bookingForm.phone) {
      wx.showToast({
        title: '请输入联系电话',
        icon: 'none'
      });
      return;
    }

    // 验证手机号格式
    const phoneRegex = /^1[3-9]\d{9}$/;
    if (!phoneRegex.test(bookingForm.phone)) {
      wx.showToast({
        title: '请输入正确的手机号',
        icon: 'none'
      });
      return;
    }
    
    // 提交预约到后端
    wx.showLoading({
      title: '提交中...'
    });
    
    try {
      const bookingData = {
        venueName: selectedVenue.name,
        bookingDate: bookingForm.date,
        timeSlot: bookingForm.timeSlot,
        phone: bookingForm.phone,
        peopleCount: bookingForm.peopleCount,
        purpose: bookingForm.purpose
      };

      console.log('提交预约数据:', bookingData);
      
      const response = await venueBookingService.createBooking(bookingData);
      
      wx.hideLoading();
      
      if (response.success) {
        wx.showToast({
          title: '预约成功',
          icon: 'success'
        });

        // 关闭弹窗，从后端刷新我的预约列表
        this.hideBookingModal();
        this.loadMyBookings();
        
        this.setData({
          currentTab: 1 // 自动切换到"我的预约"标签页
        });
      } else {
        wx.showToast({
          title: response.message || '预约失败',
          icon: 'none'
        });
      }
    } catch (error) {
      wx.hideLoading();
      console.error('预约失败:', error);
      wx.showToast({
        title: '预约失败，请重试',
        icon: 'none'
      });
    }
  },

  // 格式化日期时间
  formatDateTime(dateTimeString) {
    if (!dateTimeString) return '';
    const date = new Date(dateTimeString);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    const seconds = String(date.getSeconds()).padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  },


  // 取消预约（列表直接取消）
  cancelBooking(e) {
    const booking = e.currentTarget.dataset.booking
    this._doCancelBooking(booking)
  },

  // 内部执行取消
  _doCancelBooking(booking) {
    wx.showModal({
      title: '确认取消',
      content: '确定要取消这个预约吗？',
      confirmColor: '#f5222d',
      success: (res) => {
        if (res.confirm) {
          wx.showLoading({ title: '取消中...', mask: true })
          venueBookingService.cancelBooking(booking.bookingNumber)
            .then(() => {
              wx.hideLoading()
              wx.showToast({ title: '取消成功', icon: 'success' })
              this.setData({ showDetailModal: false })
              this.loadMyBookings()
            })
            .catch(err => {
              wx.hideLoading()
              console.error('取消失败', err)
              wx.showToast({ title: '取消失败，请重试', icon: 'none' })
            })
        }
      }
    })
  },

  // 删除预约记录（仅本地移除，不调用后端）
  deleteBooking(e) {
    const booking = e.currentTarget.dataset.booking
    this._doDeleteBooking(booking)
  },

  _doDeleteBooking(booking) {
    wx.showModal({
      title: '删除记录',
      content: '确定要删除这条预约记录吗？',
      confirmColor: '#f5222d',
      success: (res) => {
        if (res.confirm) {
          // 从列表中移除
          const bookingsList = this.data.bookingsList.filter(
            item => item.bookingNumber !== booking.bookingNumber
          )
          this.setData({ bookingsList, showDetailModal: false })
          wx.showToast({ title: '已删除', icon: 'success' })
        }
      }
    })
  },

  // 查看预约详情（打开弹窗）
  viewBookingDetail(e) {
    const booking = e.currentTarget.dataset.booking
    this.setData({
      showDetailModal: true,
      currentDetail: booking
    })
  },

  // 关闭详情弹窗
  hideDetailModal() {
    this.setData({ showDetailModal: false, currentDetail: null })
  },

  // 从详情弹窗取消预约
  cancelFromDetail() {
    const booking = this.data.currentDetail
    if (booking) this._doCancelBooking(booking)
  },

  // 从详情弹窗删除记录
  deleteFromDetail() {
    const booking = this.data.currentDetail
    if (booking) this._doDeleteBooking(booking)
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.initData();
    setTimeout(() => {
      wx.stopPullDownRefresh();
    }, 1000);
  },

  // 返回上一页
  goBack() {
    wx.navigateBack();
  },

  // 页面分享
  onShareAppMessage() {
    return {
      title: '三馆预约 - 便民服务',
      path: '/pages/services/venue-booking/venue-booking'
    };
  }
});