// application-detail.js
const http = require('../../../../utils/request.js');

Page({
  data: {
    loading: true,
    applicationId: null,
    application: null,

    // 状态配置
    statusConfig: {
      PENDING:   { text: '待回复',   color: '#f39c12', bg: '#fff8e6', icon: '⏳' },
      VIEWED:    { text: '已查看',   color: '#3498db', bg: '#e8f4fd', icon: '👁' },
      INTERVIEW: { text: '面试邀请', color: '#27ae60', bg: '#e8f8f0', icon: '📅' },
      ACCEPTED:  { text: '已录用',   color: '#1296db', bg: '#e6f4ff', icon: '🎉' },
      REJECTED:  { text: '未通过',   color: '#e74c3c', bg: '#fdecea', icon: '❌' },
      WITHDRAWN: { text: '已撤回',   color: '#95a5a6', bg: '#f5f5f5', icon: '↩️' }
    },

    // 撤回确认弹窗
    showWithdrawModal: false
  },

  onLoad(options) {
    const id = options.id;
    if (!id) {
      wx.showToast({ title: '参数错误', icon: 'error' });
      setTimeout(() => wx.navigateBack(), 1500);
      return;
    }
    this.setData({ applicationId: id });
    this.loadDetail(id);
  },

  onShow() {
    if (this.data.applicationId) {
      this.loadDetail(this.data.applicationId);
    }
  },

  // 加载申请详情
  loadDetail(id) {
    this.setData({ loading: true });

    http.get(`/recruitment/applications/${id}`)
      .then(response => {
        const raw = response && response.data ? response.data : response;
        if (!raw || !raw.id) throw new Error('数据为空');

        const cfg = this.data.statusConfig[raw.status] || this.data.statusConfig.PENDING;
        const application = {
          ...raw,
          statusText:  cfg.text,
          statusColor: cfg.color,
          statusBg:    cfg.bg,
          statusIcon:  cfg.icon,
          applyTimeFormatted: this._formatDateTime(raw.createdAt),
          interviewTimeFormatted: raw.interviewTime ? this._formatDateTime(raw.interviewTime) : '',
          hasResume: !!raw.resumeFileName,
          resumeFileSizeText: this._formatFileSize(raw.resumeFileSize),
          canWithdraw: raw.status === 'PENDING' || raw.status === 'VIEWED'
        };

        this.setData({ application, loading: false });
      })
      .catch(err => {
        console.error('加载申请详情失败:', err);
        this.setData({ loading: false });
        wx.showToast({ title: '加载失败', icon: 'none' });
      });
  },

  // 查看对应职位详情
  viewJobDetail() {
    const { application } = this.data;
    if (!application) return;
    wx.navigateTo({
      url: `/pages/services/recruitment/job-detail?jobId=${application.jobId}`
    });
  },

  // 显示撤回确认弹窗
  showWithdrawConfirm() {
    this.setData({ showWithdrawModal: true });
  },

  hideWithdrawModal() {
    this.setData({ showWithdrawModal: false });
  },

  // 确认撤回
  confirmWithdraw() {
    this.setData({ showWithdrawModal: false });
    const { applicationId } = this.data;

    wx.showLoading({ title: '撤回中...' });

    http.put(`/recruitment/applications/${applicationId}/withdraw`)
      .then(() => {
        wx.hideLoading();
        wx.showToast({ title: '已撤回', icon: 'success' });
        // 刷新详情
        this.loadDetail(applicationId);
        // 通知列表页刷新
        wx.setStorageSync('recruitment_need_refresh', true);
      })
      .catch(err => {
        wx.hideLoading();
        console.error('撤回失败:', err);
        wx.showToast({ title: err.message || '撤回失败', icon: 'none' });
      });
  },

  // 返回
  goBack() {
    wx.navigateBack({ delta: 1 });
  },

  // 格式化日期时间
  _formatDateTime(str) {
    if (!str) return '';
    const d = new Date(str);
    if (isNaN(d.getTime())) return str;
    const pad = n => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
  },

  // 格式化文件大小
  _formatFileSize(bytes) {
    if (!bytes || bytes <= 0) return '';
    if (bytes >= 1048576) {
      return (bytes / 1048576).toFixed(1) + ' MB';
    }
    return Math.ceil(bytes / 1024) + ' KB';
  }
});
