// children-vaccine.js - 儿童帮扶页面
Page({
  data: {
    loading: false,
    showApplicationModal: false,
    
    // 帮扶项目
    programs: [
      {
        id: 'subsidy',
        name: '生活补贴',
        description: '为困难家庭儿童提供生活补贴',
        amount: '500-2000元/月',
        color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
      },
      {
        id: 'medical',
        name: '医疗救助',
        description: '为重大疾病儿童提供医疗费用救助',
        amount: '最高50000元',
        color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
      },
      {
        id: 'education',
        name: '教育资助',
        description: '为困难家庭儿童提供教育费用资助',
        amount: '1000-5000元/年',
        color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
      },
      {
        id: 'nutrition',
        name: '营养改善',
        description: '为营养不良儿童提供营养补助',
        amount: '300-800元/月',
        color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
      }
    ],
    
    // 申请表单
    applicationForm: {
      childName: '',
      age: '',
      guardianName: '',
      phone: '',
      address: '',
      programType: '',
      description: ''
    },
    
    // 程序选择器相关
    programNames: ['生活补贴', '医疗救助', '教育资助', '营养改善'],
    selectedProgramIndex: 0,
    selectedProgramText: '例如：生活补贴、医疗救助、教育资助',
    
    // 最近申请记录
    recentApplications: [
      {
        id: 1,
        programName: '医疗救助',
        submitDate: '2024-01-20',
        status: 'reviewing',
        statusText: '审核中',
        statusIcon: '🏥',
        statusColor: '#00b894',
        statusBg: '#d4f6e8'
      },
      {
        id: 2,
        programName: '生活补贴',
        submitDate: '2024-01-15',
        status: 'approved',
        statusText: '已通过',
        statusIcon: '💰',
        statusColor: '#0984e3',
        statusBg: '#d6eaf8'
      }
    ],
    
    // 政策信息
    policies: [
      {
        id: 1,
        title: '困难儿童生活补贴政策',
        summary: '为低收入家庭儿童提供生活补贴支持',
        category: '生活补贴',
        amount: '500-2000元/月',
        color: '#667eea',
        bgColor: '#f0f4ff',
        borderColor: 'rgba(102, 126, 234, 0.2)',
        tagBg: '#f0f4ff',
        tagColor: '#667eea',
        tagBorder: 'rgba(102, 126, 234, 0.2)'
      },
      {
        id: 2,
        title: '重大疾病医疗救助办法',
        summary: '为患重大疾病儿童提供医疗费用救助',
        category: '医疗救助',
        amount: '最高50000元',
        color: '#f5576c',
        bgColor: '#fff0f1',
        borderColor: 'rgba(245, 87, 108, 0.2)',
        tagBg: '#fff0f1',
        tagColor: '#f5576c',
        tagBorder: 'rgba(245, 87, 108, 0.2)'
      },
      {
        id: 3,
        title: '困难家庭教育资助政策',
        summary: '为困难家庭在校学生提供教育费用支持',
        category: '教育资助',
        amount: '1000-5000元/年',
        color: '#00f2fe',
        bgColor: '#f0fdff',
        borderColor: 'rgba(0, 242, 254, 0.2)',
        tagBg: '#f0fdff',
        tagColor: '#00f2fe',
        tagBorder: 'rgba(0, 242, 254, 0.2)'
      }
    ]
  },

  onLoad() {
    this.loadData()
    this.loadApplicationRecords()
  },

  onShow() {
    // 页面显示时刷新数据
    this.loadApplicationRecords()
  },

  onPullDownRefresh() {
    this.loadData()
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 1000)
  },

  // 加载数据
  loadData() {
    this.setData({ loading: true })
    
    // 模拟API调用
    setTimeout(() => {
      this.setData({ loading: false })
    }, 1000)
  },

  // 加载申请记录
  loadApplicationRecords() {
    const http = require('../../../utils/request.js')
    
    // 先从本地存储加载，提升用户体验
    try {
      const savedRecords = wx.getStorageSync('applicationRecords')
      if (savedRecords && Array.isArray(savedRecords)) {
        this.setData({
          recentApplications: savedRecords
        })
      }
    } catch (error) {
      console.log('本地存储中没有申请记录')
    }
    
    // 从后端API获取最新数据
    http.get('/children-assistance/my-applications?page=0&size=10')
      .then(response => {
        console.log('获取申请记录成功:', response)
        
        if (response && response.content) {
          // 转换后端数据格式为前端格式
          const applications = response.content.map(item => ({
            id: item.id,
            childName: item.childName,
            age: item.childAge || '未填写',
            guardianName: item.guardianName,
            phone: item.guardianPhone,
            address: item.familyAddress || '未填写',
            programName: item.programType,
            description: item.situationDescription || '无',
            submitDate: item.createdAt ? item.createdAt.split('T')[0] : '',
            submitTime: item.createdAt ? new Date(item.createdAt).toLocaleTimeString('zh-CN', { hour12: false }) : '',
            status: item.status.toLowerCase(),
            statusText: item.statusText,
            statusIcon: item.statusIcon,
            statusColor: item.statusColor,
            statusBg: item.statusBg
          }))
          
          this.setData({
            recentApplications: applications
          })
          
          // 更新本地存储
          wx.setStorageSync('applicationRecords', applications)
        }
      })
      .catch(error => {
        console.error('获取申请记录失败:', error)
        // 如果API调用失败，继续使用本地数据，不显示错误提示
      })
  },

  // 显示申请弹窗
  showApplicationModal() {
    this.setData({ 
      showApplicationModal: true,
      // 重置表单
      applicationForm: {
        childName: '',
        age: '',
        guardianName: '',
        phone: '',
        address: '',
        programType: '',
        description: ''
      }
    })
  },

  // 隐藏申请弹窗
  hideApplicationModal() {
    this.setData({ showApplicationModal: false })
  },

  // 表单输入处理
  onInputChange(e) {
    const { field } = e.currentTarget.dataset
    const { value } = e.detail
    this.setData({
      [`applicationForm.${field}`]: value
    })
  },

  // 程序类型选择
  onProgramChange(e) {
    const index = parseInt(e.detail.value)
    this.setData({
      selectedProgramIndex: index,
      selectedProgramText: this.data.programNames[index],
      'applicationForm.programType': this.data.programNames[index]
    })
  },

  // 提交申请
  submitApplication() {
    const form = this.data.applicationForm
    
    // 表单验证
    if (!form.childName.trim()) {
      wx.showToast({ title: '请输入儿童姓名', icon: 'none' })
      return
    }
    if (!form.guardianName.trim()) {
      wx.showToast({ title: '请输入监护人姓名', icon: 'none' })
      return
    }
    if (!form.phone.trim()) {
      wx.showToast({ title: '请输入联系电话', icon: 'none' })
      return
    }
    if (!form.address.trim()) {
      wx.showToast({ title: '请输入家庭住址', icon: 'none' })
      return
    }
    if (!form.programType.trim()) {
      wx.showToast({ title: '请选择帮扶类型', icon: 'none' })
      return
    }
    if (!form.description.trim()) {
      wx.showToast({ title: '请输入情况描述', icon: 'none' })
      return
    }

    // 手机号格式验证
    const phoneReg = /^1[3-9]\d{9}$/
    if (!phoneReg.test(form.phone.trim())) {
      wx.showToast({ title: '请输入正确的手机号', icon: 'none' })
      return
    }

    // 构造请求数据
    const requestData = {
      childName: form.childName.trim(),
      childAge: form.age ? parseInt(form.age) : null,
      guardianName: form.guardianName.trim(),
      guardianPhone: form.phone.trim(),
      familyAddress: form.address.trim(),
      programType: form.programType.trim(),
      situationDescription: form.description.trim()
    }

    console.log('准备提交申请数据:', requestData)
    wx.showLoading({ title: '提交中...' })

    // 调用后端API
    const http = require('../../../utils/request.js')
    
    http.post('/children-assistance/submit', requestData)
      .then(response => {
        wx.hideLoading()
        console.log('申请提交成功:', response)
        
        // 显示成功提示
        wx.showToast({ 
          title: '申请提交成功', 
          icon: 'success',
          duration: 2000
        })
        
        // 关闭弹窗并重置表单
        this.setData({
          showApplicationModal: false,
          applicationForm: {
            childName: '',
            age: '',
            guardianName: '',
            phone: '',
            address: '',
            programType: '',
            description: ''
          },
          selectedProgramText: '例如：生活补贴、医疗救助、教育资助'
        })
        
        // 刷新申请记录列表
        this.loadApplicationRecords()
      })
      .catch(error => {
        wx.hideLoading()
        console.error('申请提交失败:', error)
        
        wx.showToast({
          title: error.message || '申请提交失败，请重试',
          icon: 'none',
          duration: 3000
        })
      })
  },

  // 选择帮扶项目
  selectProgram(e) {
    const program = e.currentTarget.dataset.program
    this.setData({
      selectedProgramText: program.name,
      'applicationForm.programType': program.name
    })
    this.showApplicationModal()
  },


  // 查看申请记录
  viewApplications() {
    wx.navigateTo({
      url: '/pages/services/children-vaccine/application-records/application-records'
    })
  },

  // 查看政策指南
  viewPolicies() {
    // 这里可以跳转到专门的政策页面
    wx.showToast({ title: '功能开发中', icon: 'none' })
  },

  // 查看申请详情
  viewApplicationDetail(e) {
    const application = e.currentTarget.dataset.application
    wx.navigateTo({
      url: `/pages/application-detail/application-detail?id=${application.id}`
    })
  },

  // 查看政策详情
  viewPolicyDetail(e) {
    const policy = e.currentTarget.dataset.policy
    wx.navigateTo({
      url: `/pages/policy-detail/policy-detail?id=${policy.id}`
    })
  },

  // 返回上一页
  goBack() {
    if (getCurrentPages().length > 1) {
      wx.navigateBack()
    } else {
      wx.switchTab({
        url: '/pages/index/index'
      })
    }
  },

  // 阻止事件冒泡
  stopPropagation() {},

  // 页面分享
  onShareAppMessage() {
    return {
      title: '儿童帮扶 - 关爱儿童成长',
      path: '/pages/services/children-vaccine/children-vaccine'
    }
  }
})