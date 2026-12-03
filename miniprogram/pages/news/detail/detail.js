// detail.js
const http = require('../../../utils/request.js');

Page({
  data: {
    newsDetail: null,
    relatedNews: [],
    loading: true,
    newsId: null
  },

  onLoad(options) {
    const { id } = options;
    if (!id) {
      wx.showToast({ title: '参数错误', icon: 'none' });
      setTimeout(() => wx.navigateBack(), 1500);
      return;
    }
    this.setData({ newsId: id });
    this.loadNewsDetail(id);
  },

  // ===== 加载新闻详情 =====
  loadNewsDetail(id) {
    wx.showLoading({ title: '加载中...' });

    http.get(`/news/${id}`)
      .then(res => {
        const raw = res && res.data ? res.data : res;
        if (!raw || !raw.id) throw new Error('数据为空');

        const detail = {
          id: raw.id,
          title: raw.title || '',
          category: raw.category === '政策速递' ? '政策公告' : raw.category || '',
          summary: raw.summary || '',
          content: raw.content || '',
          supplement: raw.supplement || [],
          source: raw.source || '',
          views: raw.viewCount || 0,
          isTop: raw.important === true,
          time: this._formatTime(raw.publishTime || raw.createdAt)
        };

        this.setData({ newsDetail: detail, loading: false });
        wx.hideLoading();

        // 加载同分类相关新闻
        this.loadRelatedNews(raw.category, raw.id);
      })
      .catch(err => {
        wx.hideLoading();
        console.error('加载新闻详情失败:', err);
        wx.showToast({ title: '新闻不存在', icon: 'none' });
        setTimeout(() => wx.navigateBack(), 1500);
      });
  },

  // ===== 加载相关新闻 =====
  loadRelatedNews(category, currentId) {
    if (!category) return;

    http.get('/news', { category, status: 'PUBLISHED', page: 0, size: 4, sortBy: 'publishTime', sortDir: 'desc' })
      .then(res => {
        const raw = res && res.data ? res.data : res;
        const list = raw && raw.content ? raw.content : (Array.isArray(raw) ? raw : []);
        // 排除当前新闻
        const related = list
          .filter(n => String(n.id) !== String(currentId))
          .slice(0, 3)
          .map(n => ({ id: n.id, title: n.title }));
        this.setData({ relatedNews: related });
      })
      .catch(() => {});
  },

  // ===== 相关新闻点击 =====
  onRelatedTap(e) {
    const id = e.currentTarget.dataset.id;
    wx.redirectTo({
      url: `/pages/news/detail/detail?id=${id}`
    });
  },

  // ===== 返回 =====
  goBack() {
    wx.navigateBack();
  },

  // ===== 分享 =====
  onShareAppMessage() {
    const { newsDetail } = this.data;
    return {
      title: newsDetail ? newsDetail.title : '安定区智慧城市',
      path: `/pages/news/detail/detail?id=${this.data.newsId}`
    };
  },

  onShareTimeline() {
    const { newsDetail } = this.data;
    return { title: newsDetail ? newsDetail.title : '安定区智慧城市' };
  },

  // ===== 工具方法 =====
  _formatTime(str) {
    if (!str) return '';
    const d = new Date(str);
    if (isNaN(d.getTime())) return str;
    const pad = n => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
  }
});
