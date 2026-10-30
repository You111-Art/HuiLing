// news.js
const http = require('../../utils/request.js');

Component({
  data: {
    // 分类列表（第一项固定为"全部"）
    categories: ['全部'],
    currentCategory: 0,
    searchKeyword: '',

    // 新闻列表
    newsList: [],
    loading: false,
    page: 0,
    hasMore: true
  },

  lifetimes: {
    attached() {
      this.loadCategories();
      this.loadNews(true);
    }
  },

  pageLifetimes: {
    show() {
      // 从详情页返回时不重复加载
    }
  },

  methods: {
    // ===== 加载分类 =====
    loadCategories() {
      http.get('/news/categories')
        .then(res => {
          const list = Array.isArray(res) ? res : (res && res.data ? res.data : []);
          this.setData({ categories: ['全部', ...list] });
        })
        .catch(err => {
          console.error('加载分类失败:', err);
          // 保留默认分类
        });
    },

    // ===== 加载新闻列表 =====
    loadNews(reset) {
      if (this.data.loading) return;

      const page = reset ? 0 : this.data.page;
      this.setData({ loading: true });

      const category = this.data.categories[this.data.currentCategory];
      const keyword = this.data.searchKeyword.trim();

      const params = {
        page,
        size: 10,
        status: 'PUBLISHED',
        sortBy: 'publishTime',
        sortDir: 'desc'
      };
      if (category && category !== '全部') params.category = category;
      if (keyword) params.keyword = keyword;

      http.get('/news', params)
        .then(res => {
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
      const index = e.currentTarget.dataset.index;
      if (index === this.data.currentCategory) return;
      this.setData({ currentCategory: index, searchKeyword: '' });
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
    onPullDownRefresh() {
      this.loadNews(true);
      setTimeout(() => wx.stopPullDownRefresh(), 1500);
    },

    // ===== 触底加载更多 =====
    onLoadMore() {
      if (!this.data.hasMore || this.data.loading) return;
      this.loadNews(false);
    }
  }
});
