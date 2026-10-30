// recruitment.js
const http = require('../../../utils/request.js');

Page({
  data: {
    activeTab: 0, // 0: 热门职位, 1: 兼职工作, 2: 我的投递
    loading: false,
    searchKeyword: '',

    // 职位列表
    hotJobs: [],
    partTimeJobs: [],

    // 分页
    hotJobsPage: 0,
    hotJobsHasMore: true,
    partTimeJobsPage: 0,
    partTimeJobsHasMore: true,

    // 我的投递
    myApplications: [],
    deliveryStats: {
      total: 0,
      pending: 0,
      interview: 0,
      success: 0
    }
  },

  onLoad() {
    this.loadHotJobs(true);
  },

  onShow() {
    // 切换到"我的投递"时刷新；或从详情页返回时刷新
    const needRefresh = wx.getStorageSync('recruitment_need_refresh');
    if (needRefresh) {
      wx.removeStorageSync('recruitment_need_refresh');
      if (this.data.activeTab === 2) {
        this.loadMyApplications();
      }
    } else if (this.data.activeTab === 2) {
      this.loadMyApplications();
    }
  },

  onPullDownRefresh() {
    this.refreshCurrentTab().then(() => {
      wx.stopPullDownRefresh();
    });
  },

  onReachBottom() {
    if (this.data.activeTab === 0 && this.data.hotJobsHasMore && !this.data.loading) {
      this.loadHotJobs(false);
    } else if (this.data.activeTab === 1 && this.data.partTimeJobsHasMore && !this.data.loading) {
      this.loadPartTimeJobs(false);
    }
  },

  // 刷新当前标签页
  refreshCurrentTab() {
    const tab = this.data.activeTab;
    if (tab === 0) return this.loadHotJobs(true);
    if (tab === 1) return this.loadPartTimeJobs(true);
    if (tab === 2) return this.loadMyApplications();
    return Promise.resolve();
  },

  // 加载全职热门职位（FULL_TIME）
  loadHotJobs(reset) {
    if (this.data.loading) return Promise.resolve();

    const page = reset ? 0 : this.data.hotJobsPage;
    this.setData({ loading: true });

    const keyword = this.data.searchKeyword.trim();
    const params = { page, size: 10, jobType: 'FULL_TIME', status: 'ACTIVE', sortBy: 'publishTime', sortDir: 'desc' };
    if (keyword) params.keyword = keyword;

    return http.get('/recruitment/jobs', params)
      .then(response => {
        const list = this._extractList(response);
        const formatted = list.map(job => this._formatJob(job));
        const hasMore = list.length === 10;

        this.setData({
          hotJobs: reset ? formatted : [...this.data.hotJobs, ...formatted],
          hotJobsPage: page + 1,
          hotJobsHasMore: hasMore,
          loading: false
        });
      })
      .catch(err => {
        console.error('加载热门职位失败:', err);
        this.setData({ loading: false });
        wx.showToast({ title: '加载失败，请重试', icon: 'none' });
      });
  },

  // 加载兼职工作（PART_TIME）
  loadPartTimeJobs(reset) {
    if (this.data.loading) return Promise.resolve();

    const page = reset ? 0 : this.data.partTimeJobsPage;
    this.setData({ loading: true });

    const keyword = this.data.searchKeyword.trim();
    const params = { page, size: 10, jobType: 'PART_TIME', status: 'ACTIVE', sortBy: 'publishTime', sortDir: 'desc' };
    if (keyword) params.keyword = keyword;

    return http.get('/recruitment/jobs', params)
      .then(response => {
        const list = this._extractList(response);
        const formatted = list.map(job => this._formatJob(job));
        const hasMore = list.length === 10;

        this.setData({
          partTimeJobs: reset ? formatted : [...this.data.partTimeJobs, ...formatted],
          partTimeJobsPage: page + 1,
          partTimeJobsHasMore: hasMore,
          loading: false
        });
      })
      .catch(err => {
        console.error('加载兼职工作失败:', err);
        this.setData({ loading: false });
        wx.showToast({ title: '加载失败，请重试', icon: 'none' });
      });
  },

  // 加载我的投递记录（从后端 API，需要登录）
  loadMyApplications() {
    const token = wx.getStorageSync('token');
    if (!token) {
      this.setData({
        myApplications: [],
        deliveryStats: { total: 0, pending: 0, interview: 0, success: 0 },
        loading: false
      });
      return Promise.resolve();
    }

    this.setData({ loading: true });

    // 并行请求列表和统计
    return Promise.all([
      http.get('/recruitment/applications/my', { page: 0, size: 50 }),
      http.get('/recruitment/applications/stats')
    ])
      .then(([listRes, statsRes]) => {
        // 处理列表
        const list = this._extractList(listRes);
        const formatted = list.map(a => this._formatApplication(a));

        // 处理统计
        const raw = (statsRes && statsRes.data) ? statsRes.data : (statsRes || {});
        const stats = {
          total:     Number(raw.total     || 0),
          pending:   Number(raw.pending   || 0),
          interview: Number(raw.interview || 0),
          success:   Number(raw.accepted  || 0)
        };

        this.setData({ myApplications: formatted, deliveryStats: stats, loading: false });
      })
      .catch(err => {
        console.error('加载投递记录失败:', err);
        this.setData({ loading: false });
        wx.showToast({ title: '加载失败，请重试', icon: 'none' });
      });
  },

  // 格式化投递记录
  _formatApplication(a) {
    const statusMap = {
      PENDING:   { text: '待回复',   cls: 'pending'   },
      VIEWED:    { text: '已查看',   cls: 'viewed'    },
      INTERVIEW: { text: '面试邀请', cls: 'interview' },
      ACCEPTED:  { text: '已录用',   cls: 'success'   },
      REJECTED:  { text: '未通过',   cls: 'rejected'  },
      WITHDRAWN: { text: '已撤回',   cls: 'withdrawn' }
    };
    const cfg = statusMap[a.status] || statusMap.PENDING;
    return {
      id:          a.id,
      jobId:       a.jobId,
      jobTitle:    a.jobTitle || '',
      company:     a.company  || '',
      applyTime:   this._formatTime(a.createdAt),
      status:      cfg.cls,
      statusText:  cfg.text,
      statusRaw:   a.status
    };
  },

  // 从 API 响应中提取列表数组（兼容多种结构）
  _extractList(response) {
    if (!response) return [];
    if (Array.isArray(response)) return response;
    if (response.content && Array.isArray(response.content)) return response.content;
    if (response.data) {
      if (Array.isArray(response.data)) return response.data;
      if (response.data.content && Array.isArray(response.data.content)) return response.data.content;
    }
    return [];
  },

  // 将后端职位数据格式化为前端展示格式
  _formatJob(job) {
    return {
      id: job.id,
      title: job.title || '',
      company: job.company || '',
      salary: job.salaryRange || '面议',
      location: job.location || '',
      experience: job.experience || '不限',
      education: job.education || '不限',
      tags: this._parseTags(job),
      publishTime: this._formatTime(job.publishTime || job.createdAt),
      urgent: job.urgent === true,
      verified: job.verified === true,
      jobType: job.jobType,
      workTime: job.workTime || '',
      category: job.category || ''
    };
  },

  // 解析标签：优先用 requirements，其次 benefits，最后 category
  _parseTags(job) {
    if (job.requirements && Array.isArray(job.requirements) && job.requirements.length > 0) {
      return job.requirements.slice(0, 3);
    }
    if (job.benefits && Array.isArray(job.benefits) && job.benefits.length > 0) {
      return job.benefits.slice(0, 3);
    }
    return job.category ? [job.category] : [];
  },

  // 格式化发布时间为"X天前"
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
    const d = date;
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  },

  // 返回上一页
  goBack() {
    wx.navigateBack({ delta: 1 });
  },

  // 切换标签页
  switchTab(e) {
    const index = parseInt(e.currentTarget.dataset.index);
    this.setData({ activeTab: index });

    if (index === 0 && this.data.hotJobs.length === 0) {
      this.loadHotJobs(true);
    } else if (index === 1 && this.data.partTimeJobs.length === 0) {
      this.loadPartTimeJobs(true);
    } else if (index === 2) {
      this.loadMyApplications();
    }
  },

  // 搜索输入
  onSearchInput(e) {
    this.setData({ searchKeyword: e.detail.value });
  },

  // 搜索确认（回车或点击搜索）
  onSearchConfirm() {
    this.loadHotJobs(true);
    if (this.data.activeTab === 1) {
      this.loadPartTimeJobs(true);
    }
  },

  // 发布职位
  publishJob() {
    wx.navigateTo({
      url: './publish-job/publish-job',
      fail: () => {
        wx.showToast({ title: '功能开发中', icon: 'none' });
      }
    });
  },

  // 切换到兼职标签
  searchPartTimeJob() {
    this.setData({ activeTab: 1 });
    if (this.data.partTimeJobs.length === 0) {
      this.loadPartTimeJobs(true);
    }
  },

  // 职位点击 → 跳转详情
  onJobClick(e) {
    const job = e.currentTarget.dataset.job;
    wx.navigateTo({
      url: `./job-detail?jobId=${job.id}`,
      fail: () => {
        wx.showToast({ title: '页面跳转失败', icon: 'none' });
      }
    });
  },

  // 投递记录点击 → 跳转投递详情
  onApplicationClick(e) {
    const app = e.currentTarget.dataset.app;
    wx.navigateTo({
      url: `./application-detail/application-detail?id=${app.id}`
    });
  },

  // 页面分享
  onShareAppMessage() {
    return {
      title: '招聘服务 - 智慧城市便民服务',
      path: '/pages/services/recruitment/recruitment'
    };
  }
});
