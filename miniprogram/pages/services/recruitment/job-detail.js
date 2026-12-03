// job-detail.js
const http = require('../../../utils/request.js');

const { loginDialog, requireLogin } = require('../../../utils/service-login')

Page({
  ...loginDialog,
  data: {
    loading: true,
    hasUserInfo: false,
    userInfo: {},
    job: null,
    jobId: null,
    hasApplied: false,
    showApplyModal: false,
    applyForm: {
      name: '',
      phone: '',
      email: '',
      introduction: '',
      resumeFile: null
    },
    canSubmit: false
  },

  onLoad(options) {
    const jobId = options.id || options.jobId;

    if (!jobId) {
      wx.showToast({ title: '职位信息不存在', icon: 'error' });
      setTimeout(() => wx.navigateBack(), 1500);
      return;
    }

    this.setData({ jobId });
    this.checkLoginStatus();
    this.loadJobDetail(jobId);
    this.checkApplicationStatus(jobId);
  },

  onShow() {
    this.checkLoginStatus();
    if (this.data.jobId) {
      this.checkApplicationStatus(this.data.jobId);
    }
  },

  // 检查登录状态
  checkLoginStatus() {
    const userInfo = wx.getStorageSync('userInfo');
    this.setData({
      userInfo: userInfo || {},
      hasUserInfo: !!userInfo
    });
  },

  // 检查是否已投递（已登录才查询后端）
  checkApplicationStatus(jobId) {
    const token = wx.getStorageSync('token');
    if (!token) {
      // 未登录，直接标记为未投递
      this.setData({ hasApplied: false });
      return;
    }

    return http.get('/recruitment/applications/my', { page: 0, size: 100 })
      .then(response => {
        const list = this._extractList(response);
        const hasApplied = list.some(a => String(a.jobId) === String(jobId) &&
          a.status !== 'WITHDRAWN');
        this.setData({ hasApplied });
      })
      .catch(() => {
        // 查询失败不影响主流程
        this.setData({ hasApplied: false });
      });
  },

  // 从响应中提取列表
  _extractList(response) {
    if (!response) return [];
    if (Array.isArray(response)) return response;
    if (response.content) return response.content;
    if (response.data) {
      if (Array.isArray(response.data)) return response.data;
      if (response.data.content) return response.data.content;
    }
    return [];
  },

  // 从后端加载职位详情
  loadJobDetail(id) {
    this.setData({ loading: true });

    // 先调用浏览量统计（不阻塞主流程）
    http.post(`/recruitment/jobs/${id}/apply`).catch(() => {});

    http.get(`/recruitment/jobs/${id}`)
      .then(response => {
        const raw = response && response.data ? response.data : response;
        if (!raw || !raw.id) {
          throw new Error('职位数据为空');
        }
        this.setData({
          job: this._formatJobDetail(raw),
          loading: false
        });
      })
      .catch(err => {
        console.error('加载职位详情失败:', err);
        this.setData({ loading: false });
        wx.showToast({ title: '加载失败，请稍后再试', icon: 'none' });
        setTimeout(() => wx.navigateBack(), 2000);
      });
  },

  // 格式化职位详情数据
  _formatJobDetail(job) {
    return {
      id: job.id,
      title: job.title || '',
      company: job.company || '',
      companyLogo: job.companyLogo || '/images/company/default.png',
      salary: job.salaryRange || '面议',
      location: job.location || '',
      experience: job.experience || '不限',
      education: job.education || '不限',
      jobType: this._mapJobType(job.jobType),
      category: job.category || '',
      publishTime: this._formatTime(job.publishTime || job.createdAt),
      description: job.description || '暂无详细描述',
      requirements: Array.isArray(job.requirements) ? job.requirements : [],
      benefits: Array.isArray(job.benefits) ? job.benefits : [],
      contactPerson: job.contactPerson || '',
      contactPhone: job.contactPhone || '',
      contactEmail: job.contactEmail || '',
      urgent: job.urgent === true,
      verified: job.verified === true,
      viewCount: job.viewCount || 0,
      applyCount: job.applyCount || 0,
      workTime: job.workTime || ''
    };
  },

  // 映射后端枚举到中文
  _mapJobType(type) {
    const map = { FULL_TIME: '全职', PART_TIME: '兼职', INTERNSHIP: '实习', CONTRACT: '合同工' };
    return map[type] || '全职';
  },

  // 格式化时间
  _formatTime(timeStr) {
    if (!timeStr) return '';
    const date = new Date(timeStr);
    if (isNaN(date.getTime())) return timeStr;
    const diff = Date.now() - date.getTime();
    const minutes = Math.floor(diff / 60000);
    const hours = Math.floor(diff / 3600000);
    const days = Math.floor(diff / 86400000);
    if (minutes < 1) return '刚刚';
    if (minutes < 60) return `${minutes}分钟前`;
    if (hours < 24) return `${hours}小时前`;
    if (days < 7) return `${days}天前`;
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
  },

  // 返回上一页
  goBack() {
    wx.navigateBack({
      delta: 1,
      fail: () => wx.redirectTo({ url: '/pages/services/recruitment/recruitment' })
    });
  },

  // 拨打联系电话
  callPhone() {
    const phone = this.data.job && this.data.job.contactPhone;
    if (!phone) {
      wx.showToast({ title: '暂无联系电话', icon: 'none' });
      return;
    }
    wx.makePhoneCall({
      phoneNumber: phone,
      fail: () => wx.showToast({ title: '拨打电话失败', icon: 'none' })
    });
  },

  // 复制邮箱
  sendEmail() {
    const email = this.data.job && this.data.job.contactEmail;
    if (!email) {
      wx.showToast({ title: '暂无联系邮箱', icon: 'none' });
      return;
    }
    wx.setClipboardData({
      data: email,
      success: () => wx.showToast({ title: '邮箱已复制', icon: 'success' })
    });
  },

  // 投递简历
  applyJob() {
    if (!requireLogin(this, async () => {
      this.checkLoginStatus();
      await this.checkApplicationStatus(this.data.jobId);
      if (wx.getStorageSync('token')) this.applyJob();
    })) return;

    if (this.data.hasApplied) {
      wx.showToast({ title: '您已投递过该职位', icon: 'none' });
      return;
    }

    this.initApplyForm();
    this.setData({ showApplyModal: true });
  },

  // 初始化申请表单
  initApplyForm() {
    const u = this.data.userInfo;
    this.setData({
      applyForm: {
        name: u.realName || u.nickName || '',
        phone: u.phone || '',
        email: u.email || '',
        introduction: '',
        resumeFile: null
      },
      canSubmit: false
    });
  },

  // 隐藏申请弹窗
  hideApplyModal() {
    this.setData({
      showApplyModal: false,
      applyForm: { name: '', phone: '', email: '', introduction: '', resumeFile: null },
      canSubmit: false
    });
  },

  // 表单输入
  onNameInput(e) { this.setData({ 'applyForm.name': e.detail.value }); this.checkCanSubmit(); },
  onPhoneInput(e) { this.setData({ 'applyForm.phone': e.detail.value }); this.checkCanSubmit(); },
  onEmailInput(e) { this.setData({ 'applyForm.email': e.detail.value }); this.checkCanSubmit(); },
  onIntroductionInput(e) { this.setData({ 'applyForm.introduction': e.detail.value }); },

  // 检查是否可提交
  checkCanSubmit() {
    const { name, phone, email, resumeFile } = this.data.applyForm;
    this.setData({ canSubmit: !!(name.trim() && phone.trim() && email.trim() && resumeFile) });
  },

  // 选择简历文件
  chooseResume() {
    wx.chooseMessageFile({
      count: 1,
      type: 'file',
      extension: ['pdf', 'doc', 'docx'],
      success: res => {
        const file = res.tempFiles[0];
        if (file.size > 10 * 1024 * 1024) {
          wx.showToast({ title: '文件大小不能超过10MB', icon: 'none' });
          return;
        }
        const ext = file.name.split('.').pop().toLowerCase();
        if (!['pdf', 'doc', 'docx'].includes(ext)) {
          wx.showToast({ title: '仅支持PDF、DOC、DOCX格式', icon: 'none' });
          return;
        }
        const formatSize = s => s < 1024 ? s + 'B' : s < 1048576 ? (s / 1024).toFixed(1) + 'KB' : (s / 1048576).toFixed(1) + 'MB';
        this.setData({ 'applyForm.resumeFile': { path: file.path, name: file.name, size: formatSize(file.size) } });
        this.checkCanSubmit();
      },
      fail: () => wx.showToast({ title: '选择文件失败', icon: 'none' })
    });
  },

  // 移除简历
  removeResume() {
    this.setData({ 'applyForm.resumeFile': null });
    this.checkCanSubmit();
  },

  // 提交申请 → multipart/form-data 上传到后端
  submitApplication() {
    if (!this.data.canSubmit) return;

    const { applyForm, job } = this.data;

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(applyForm.email)) {
      wx.showToast({ title: '请输入正确的邮箱地址', icon: 'none' });
      return;
    }
    if (!/^1[3-9]\d{9}$/.test(applyForm.phone)) {
      wx.showToast({ title: '请输入正确的手机号', icon: 'none' });
      return;
    }

    wx.showLoading({ title: '提交中...' });

    // 获取 token 和 baseURL（路径相对 job-detail.js 所在目录）
    const token = wx.getStorageSync('token') || '';
    const baseURL = require('../../../utils/config.js').baseURL;

    // 使用 wx.uploadFile 上传 multipart/form-data（含简历文件）
    wx.uploadFile({
      url: `${baseURL}/recruitment/applications`,
      filePath: applyForm.resumeFile ? applyForm.resumeFile.path : '',
      name: 'resumeFile',
      formData: {
        jobId:          String(job.id),
        applicantName:  applyForm.name,
        applicantPhone: applyForm.phone,
        applicantEmail: applyForm.email || '',
        introduction:   applyForm.introduction || ''
      },
      header: {
        Authorization: token ? `Bearer ${token}` : ''
      },
      success: res => {
        wx.hideLoading();
        try {
          const data = JSON.parse(res.data);
          if (data.success) {
            wx.showToast({ title: '投递成功', icon: 'success' });
            this.setData({ hasApplied: true, showApplyModal: false });
            // 通知列表页刷新
            wx.setStorageSync('recruitment_need_refresh', true);
          } else {
            wx.showToast({ title: data.error || '投递失败', icon: 'none' });
          }
        } catch (e) {
          wx.showToast({ title: '投递失败，请重试', icon: 'none' });
        }
      },
      fail: err => {
        wx.hideLoading();
        console.error('投递失败:', err);
        wx.showToast({ title: '网络错误，请重试', icon: 'none' });
      }
    });
  },

  // 页面分享
  onShareAppMessage() {
    const job = this.data.job;
    return {
      title: job ? `${job.title} - ${job.company}` : '招聘职位详情',
      path: `/pages/services/recruitment/job-detail?jobId=${this.data.jobId}`
    };
  }
});
