// news.js
const http = require('../../utils/request.js');
const { imageUrl, onImageError } = require('../../utils/image');
const allNews = { source: '', label: '全部' };
const reservedCategories = ['全部', '政策公告', '政策速递', '惠民政策', '惠企政策'];
const defaultBanner = '/images/home/news-banner.jpg';

Component({
  data: {
    // 分类列表（第一项固定为"全部"）
    categories: [allNews],
    currentCategory: '',
    bannerImage: defaultBanner,
    searchKeyword: '',

    // 新闻列表
    newsList: [],
    loading: false,
    page: 0,
    hasMore: true
  },

  lifetimes: {
    attached() {
      this.loadNews(true);
    }
  },

  methods: {
    onImageError,
    async onShow() {
      if (await this.loadPageSettings()) this.loadNews(true);
    },

    async loadPageSettings() {
      const version = this.settingsVersion = (this.settingsVersion || 0) + 1;
      let settings;
      try {
        // 旧版后端可能返回 404，或把 page-settings 当作新闻编号并返回 500。
        settings = await http.get('/news/page-settings', {}, { silentHttpStatuses: [404, 500] });
      } catch {
        return false;
      }
      if (version !== this.settingsVersion || !Array.isArray(settings?.categories)) return false;
      const configured = settings.automatic ? [] : settings.categories;
      const categories = [allNews, ...configured.filter(c =>
        c && c.source && c.label && !reservedCategories.includes(c.source.trim()) &&
        !reservedCategories.includes(c.label.trim()))];
      const removed = !categories.some(c => c.source === this.data.currentCategory);
      this.setData({
        categories,
        currentCategory: removed ? '' : this.data.currentCategory,
        bannerImage: settings.bannerImage ? imageUrl(settings.bannerImage) : defaultBanner
      });
      return removed;
    },

    // ===== 加载新闻列表 =====
    loadNews(reset) {
      if (!reset && this.data.loading) return;
      const version = this.newsVersion = (this.newsVersion || 0) + 1;

      const page = reset ? 0 : this.data.page;
      this.setData(reset ? { loading: true, newsList: [], page: 0, hasMore: true } : { loading: true });

      const category = this.data.currentCategory;
      const keyword = this.data.searchKeyword.trim();

      const params = {
        page,
        size: 10,
        status: 'PUBLISHED',
        pinnedFirst: true,
        sortBy: 'publishTime',
        sortDir: 'desc'
      };
      if (category) params.category = category;
      if (keyword) params.keyword = keyword;

      return http.get('/news', params)
        .then(res => {
          if (version !== this.newsVersion) return;
          const raw = res && res.data ? res.data : res;
          const list = raw && raw.content ? raw.content : (Array.isArray(raw) ? raw : []);
          const hasMore = list.length === 10;

          const formatted = list.map(n => this._formatNews(n));

          this.setData({
            newsList: reset ? formatted : [...this.data.newsList, ...formatted],
            page: page + 1,
            hasMore,
            loading: false
          });
        })
        .catch(err => {
          if (version !== this.newsVersion) return;
          console.error('加载新闻失败:', err);
          this.setData({ loading: false });
        });
    },

    // ===== 格式化新闻数据 =====
    _formatNews(n) {
      return {
        id: n.id,
        title: n.title || '',
        summary: n.summary || '',
        image: n.image?.trim() ? imageUrl(n.image) : '',
        category: n.category || '',
        source: n.source || '',
        isTop: n.important === true,
        views: n.viewCount || 0,
        time: this._formatTime(n.publishTime || n.createdAt)
      };
    },

    _formatTime(str) {
      if (!str) return '';
      const d = new Date(str);
      if (isNaN(d.getTime())) return str;
      const pad = n => String(n).padStart(2, '0');
      return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
    },

    // ===== 分类切换 =====
    onCategoryTap(e) {
      const category = e.currentTarget.dataset.source;
      if (category === this.data.currentCategory) return;
      this.setData({ currentCategory: category, searchKeyword: '' });
      this.loadNews(true);
    },

    // ===== 搜索 =====
    onSearch(e) {
      const keyword = e.detail.value;
      this.setData({ searchKeyword: keyword });

      if (!keyword.trim()) {
        // 清空搜索，恢复当前分类数据
        this.loadNews(true);
        return;
      }
      this.loadNews(true);
    },

    // ===== 新闻点击 =====
    onNewsTap(e) {
      const id = e.currentTarget.dataset.id;
      wx.navigateTo({
        url: `/pages/news/detail/detail?id=${id}`
      });
    },

    // ===== 下拉刷新 =====
    async onPullDownRefresh() {
      try {
        await this.loadPageSettings();
        await this.loadNews(true);
      } finally {
        wx.stopPullDownRefresh();
      }
    },

    // ===== 触底加载更多 =====
    onLoadMore() {
      if (!this.data.hasMore || this.data.loading) return;
      this.loadNews(false);
    }
  }
});
