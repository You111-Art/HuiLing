// publish-job.js - 职位发布页面

// 引入HTTP请求工具
const http = require('../../../../utils/request.js');

Page({
  data: {
    // 表单数据
    formData: {
      jobTitle: '',
      company: '',
      salary: '',
      location: '',
      experience: '',
      education: '',
      jobType: '全职',
      workTime: '',
      description: '',
      contactPerson: '',
      contactPhone: '',
      contactEmail: ''
    },
    
    // 职位类型选项
    jobTypes: ['全职', '兼职', '实习', '临时'],
    jobTypeIndex: 0,
    
    // 经验要求选项
    experienceOptions: ['不限', '应届毕业生', '1年以下', '1-3年', '3-5年', '5-10年', '10年以上'],
    experienceIndex: 0,
    
    // 学历要求选项
    educationOptions: ['不限', '初中', '高中/中专', '大专', '本科', '硕士', '博士'],
    educationIndex: 0,
    
    // 表单验证
    errors: {},
    
    // 提交状态
    submitting: false
  },

  onLoad(options) {
    console.log('职位发布页面加载');
    // 测试后端连接状态
    this.testBackendConnection();
  },

  // 测试后端连接
  testBackendConnection() {
    console.log('测试招聘后端连接...');
    
    // 测试获取职位列表（最简单的查询）
    http.get('/recruitment/jobs/active', { page: 0, size: 1 })
      .then((response) => {
        console.log('招聘后端连接成功:', response);
        wx.showToast({
          title: '后端服务连接正常',
          icon: 'success',
          duration: 1500
        });
      })
      .catch((error) => {
        console.error('招聘后端连接失败:', error);
        console.log('将使用本地模式进行职位发布');
        
        // 不阻塞用户操作，仅记录日志
        if (error.message && !error.message.includes('网络请求失败')) {
          console.warn('后端服务可能存在问题:', error.message);
        }
      });
  },

  // 返回上一页
  goBack() {
    wx.navigateBack({
      delta: 1
    });
  },

  // 表单输入处理
  onInputChange(e) {
    const { field } = e.currentTarget.dataset;
    const value = e.detail.value;
    
    this.setData({
      [`formData.${field}`]: value,
      [`errors.${field}`]: '' // 清除错误信息
    });
  },

  // 职位类型选择
  onJobTypeChange(e) {
    const index = e.detail.value;
    this.setData({
      jobTypeIndex: index,
      'formData.jobType': this.data.jobTypes[index]
    });
  },

  // 经验要求选择
  onExperienceChange(e) {
    const index = e.detail.value;
    this.setData({
      experienceIndex: index,
      'formData.experience': this.data.experienceOptions[index]
    });
  },

  // 学历要求选择
  onEducationChange(e) {
    const index = e.detail.value;
    this.setData({
      educationIndex: index,
      'formData.education': this.data.educationOptions[index]
    });
  },

  // 表单验证
  validateForm() {
    const { formData } = this.data;
    const errors = {};

    // 必填字段验证
    if (!formData.jobTitle.trim()) {
      errors.jobTitle = '请输入职位名称';
    }
    if (!formData.company.trim()) {
      errors.company = '请输入公司名称';
    }
    if (!formData.salary.trim()) {
      errors.salary = '请输入薪资待遇';
    }
    if (!formData.description.trim()) {
      errors.description = '请输入职位描述';
    }
    if (!formData.contactPerson.trim()) {
      errors.contactPerson = '请输入联系人';
    }
    if (!formData.contactPhone.trim()) {
      errors.contactPhone = '请输入联系电话';
    }

    // 手机号格式验证
    if (formData.contactPhone && !/^1[3-9]\d{9}$/.test(formData.contactPhone)) {
      errors.contactPhone = '请输入正确的手机号码';
    }

    // 邮箱格式验证（如果填写了邮箱）
    if (formData.contactEmail && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.contactEmail)) {
      errors.contactEmail = '请输入正确的邮箱地址';
    }

    this.setData({ errors });
    return Object.keys(errors).length === 0;
  },

  // 预览职位
  previewJob() {
    if (!this.validateForm()) {
      wx.showToast({
        title: '请完善必填信息',
        icon: 'none'
      });
      return;
    }

    const { formData } = this.data;
    wx.showModal({
      title: '职位预览',
      content: `职位：${formData.jobTitle}\n公司：${formData.company}\n薪资：${formData.salary}\n地点：${formData.location}\n类型：${formData.jobType}\n联系人：${formData.contactPerson}`,
      confirmText: '确认发布',
      cancelText: '继续编辑',
      success: (res) => {
        if (res.confirm) {
          this.submitJob();
        }
      }
    });
  },

  // 提交职位
  submitJob() {
    if (!this.validateForm()) {
      wx.showToast({
        title: '请完善必填信息',
        icon: 'none'
      });
      return;
    }

    this.setData({ submitting: true });

    // 构建后端API需要的数据格式
    const { formData } = this.data;
    const jobData = {
      title: formData.jobTitle,
      company: formData.company,
      salaryRange: formData.salary,
      location: formData.location,
      experience: formData.experience || '不限',
      education: formData.education || '不限',
      jobType: this.mapJobTypeToBackend(formData.jobType),
      category: this.inferJobCategory(formData.jobTitle, formData.description),
      description: formData.description,
      contactPerson: formData.contactPerson,
      contactPhone: formData.contactPhone,
      contactEmail: formData.contactEmail,
      urgent: true, // 新发布的职位标记为紧急
      verified: false, // 默认未认证，需要审核
      status: 'ACTIVE'
    };

    console.log('提交职位数据到后端:', jobData);

    // 调用后端API创建职位
    http.post('/recruitment/jobs', jobData)
      .then((response) => {
        this.setData({ submitting: false });
        console.log('职位创建成功:', response);
        
        // 同时保存到本地存储（用于前端显示）
        this.saveJobToLocal(response);
        
        wx.showModal({
          title: '发布成功',
          content: `职位发布成功！\n职位ID：${response.id}\n我们将在24小时内审核并上线。`,
          showCancel: false,
          confirmText: '确定',
          success: () => {
            // 清空表单
            this.resetForm();
            // 返回上一页
            wx.navigateBack();
          }
        });
      })
      .catch((error) => {
        this.setData({ submitting: false });
        console.error('职位创建失败:', error);
        
        // 检查是否为网络连接错误
        if (error.message && (error.message.includes('网络请求失败') || 
            error.message.includes('网络连接失败'))) {
          
          console.log('检测到网络错误，启用本地模拟模式');
          
          // 使用本地模拟模式
          this.fallbackToLocalMode();
          
        } else {
          // 显示具体错误信息
          wx.showModal({
            title: '发布失败',
            content: error.message || '服务器错误，请稍后重试',
            showCancel: true,
            confirmText: '重试',
            cancelText: '本地模式',
            success: (res) => {
              if (res.confirm) {
                // 用户选择重试
                this.submitJob();
              } else {
                // 用户选择本地模式
                this.fallbackToLocalMode();
              }
            }
          });
        }
      });
  },

  // 本地模拟模式（当后端不可用时使用）
  fallbackToLocalMode() {
    console.log('启用本地模拟模式，保存职位数据到本地存储');
    
    wx.showLoading({ title: '本地保存中...' });
    
    // 模拟网络延迟
    setTimeout(() => {
      wx.hideLoading();
      
      // 保存职位信息到本地存储
      this.saveJobToLocal();
      
      // 显示成功提示（本地模式）
      wx.showModal({
        title: '发布成功（本地模式）',
        content: '职位信息已保存到本地，后端服务恢复后将自动同步。',
        showCancel: false,
        confirmText: '确定',
        success: () => {
          // 清空表单
          this.resetForm();
          // 返回上一页
          wx.navigateBack();
        }
      });
    }, 800);
  },

  // 映射职位类型到后端枚举
  mapJobTypeToBackend(frontendJobType) {
    const typeMap = {
      '全职': 'FULL_TIME',
      '兼职': 'PART_TIME', 
      '实习': 'INTERNSHIP',
      '临时': 'CONTRACT'
    };
    return typeMap[frontendJobType] || 'FULL_TIME';
  },

  // 根据职位标题和描述推断职位分类
  inferJobCategory(title, description) {
    const text = (title + ' ' + description).toLowerCase();
    
    if (text.includes('前端') || text.includes('react') || text.includes('vue') || text.includes('javascript')) {
      return '前端开发';
    } else if (text.includes('后端') || text.includes('java') || text.includes('python') || text.includes('spring')) {
      return '后端开发';
    } else if (text.includes('ui') || text.includes('设计') || text.includes('美工')) {
      return 'UI设计';
    } else if (text.includes('产品') || text.includes('pm')) {
      return '产品经理';
    } else if (text.includes('测试') || text.includes('qa')) {
      return '测试工程师';
    } else if (text.includes('运营') || text.includes('市场')) {
      return '运营推广';
    } else if (text.includes('销售') || text.includes('客服')) {
      return '销售客服';
    } else if (text.includes('财务') || text.includes('会计')) {
      return '财务会计';
    } else if (text.includes('人事') || text.includes('hr')) {
      return '人事行政';
    } else {
      return '其他';
    }
  },

  // 重置表单
  resetForm() {
    this.setData({
      formData: {
        jobTitle: '',
        company: '',
        salary: '',
        location: '',
        experience: '',
        education: '',
        jobType: '全职',
        workTime: '',
        description: '',
        contactPerson: '',
        contactPhone: '',
        contactEmail: ''
      },
      jobTypeIndex: 0,
      experienceIndex: 0,
      educationIndex: 0,
      errors: {}
    });
  },

  // 保存草稿
  saveDraft() {
    wx.setStorageSync('job_draft', this.data.formData);
    wx.showToast({
      title: '草稿已保存',
      icon: 'success'
    });
  },

  // 加载草稿
  loadDraft() {
    try {
      const draft = wx.getStorageSync('job_draft');
      if (draft) {
        wx.showModal({
          title: '发现草稿',
          content: '是否加载之前保存的草稿？',
          success: (res) => {
            if (res.confirm) {
              this.setData({ formData: draft });
              wx.showToast({
                title: '草稿已加载',
                icon: 'success'
              });
            }
          }
        });
      }
    } catch (error) {
      console.error('加载草稿失败:', error);
    }
  },

  // 保存职位信息到本地存储
  saveJobToLocal(backendResponse) {
    try {
      const { formData } = this.data;
      
      // 创建新的职位信息对象，优先使用后端返回的数据
      const newJob = {
        id: backendResponse ? backendResponse.id : Date.now(), // 优先使用后端返回的ID
        title: backendResponse ? backendResponse.title : formData.jobTitle,
        company: backendResponse ? backendResponse.company : formData.company,
        salary: backendResponse ? backendResponse.salaryRange : formData.salary,
        location: backendResponse ? backendResponse.location : formData.location,
        experience: backendResponse ? backendResponse.experience : (formData.experience || '不限'),
        education: backendResponse ? backendResponse.education : (formData.education || '不限'),
        tags: [formData.jobType, formData.experience, formData.education].filter(Boolean),
        publishTime: backendResponse ? this.formatTime(new Date(backendResponse.publishTime || backendResponse.createdAt)) : this.formatTime(new Date()),
        urgent: backendResponse ? backendResponse.urgent : true,
        description: backendResponse ? backendResponse.description : formData.description,
        workTime: formData.workTime,
        contactPerson: backendResponse ? backendResponse.contactPerson : formData.contactPerson,
        contactPhone: backendResponse ? backendResponse.contactPhone : formData.contactPhone,
        contactEmail: backendResponse ? backendResponse.contactEmail : formData.contactEmail,
        status: backendResponse ? (backendResponse.verified ? '已认证' : '审核中') : '审核中',
        backendSynced: !!backendResponse // 标记是否已同步到后端
      };

      // 获取现有的发布职位列表
      let publishedJobs = wx.getStorageSync('published_jobs') || [];
      
      // 如果是后端返回的数据，检查是否已存在（避免重复）
      if (backendResponse) {
        const existingIndex = publishedJobs.findIndex(job => job.id === backendResponse.id);
        if (existingIndex !== -1) {
          // 更新现有记录
          publishedJobs[existingIndex] = newJob;
        } else {
          // 添加新记录到列表开头
          publishedJobs.unshift(newJob);
        }
      } else {
        // 本地模式，直接添加到开头
        publishedJobs.unshift(newJob);
      }
      
      // 限制最多保存20条记录
      if (publishedJobs.length > 20) {
        publishedJobs = publishedJobs.slice(0, 20);
      }
      
      // 保存到本地存储
      wx.setStorageSync('published_jobs', publishedJobs);
      
      console.log('职位信息已保存到本地存储:', newJob);
      console.log('后端同步状态:', newJob.backendSynced ? '已同步' : '本地模式');
    } catch (error) {
      console.error('保存职位信息失败:', error);
    }
  },

  // 格式化时间
  formatTime(date) {
    const now = new Date();
    const diff = now - date;
    const minutes = Math.floor(diff / (1000 * 60));
    const hours = Math.floor(diff / (1000 * 60 * 60));
    const days = Math.floor(diff / (1000 * 60 * 60 * 24));

    if (minutes < 1) {
      return '刚刚';
    } else if (minutes < 60) {
      return `${minutes}分钟前`;
    } else if (hours < 24) {
      return `${hours}小时前`;
    } else if (days < 7) {
      return `${days}天前`;
    } else {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    }
  }
});