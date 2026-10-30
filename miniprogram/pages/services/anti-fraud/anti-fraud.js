// anti-fraud.js - 反诈宣传页面（API版）
const http = require('../../../utils/request.js');

Page({
  data: {
    searchValue: '',
    activeTab: 0,
    loading: false,

    // 诈骗分类
    fraudCategories: [],
    // 防骗技巧
    fraudTips: [],
    // 诈骗案例
    fraudCases: [],
    filteredCases: [],
    selectedCaseType: '',

    // 分页
    casePage: 0,
    caseHasMore: true,
    caseLoading: false,

    // 筛选类型列表（从分类动态生成）
    caseTypeFilters: []
  },

  onLoad() {
    this.loadCategories();
    this.loadTips();
    this.loadCases(true);
  },

  onPullDownRefresh() {
    Promise.all([
      this.loadCategories(),
      this.loadTips(),
      this.loadCases(true)
    ]).finally(() => {
      wx.stopPullDownRefresh();
    });
  },

  onReachBottom() {
    if (this.data.activeTab === 1 && this.data.caseHasMore && !this.data.caseLoading) {
      this.loadCases(false);
    }
  },

  // ===== 数据加载 =====

  loadCategories() {
    return http.get('/anti-fraud/categories')
      .then(res => {
        const list = this._extractList(res);
        // 生成筛选标签
        const filters = [{ label: '全部案例', value: '' }].concat(
          list.map(c => ({ label: c.name, value: c.name }))
        );
        this.setData({ fraudCategories: list, caseTypeFilters: filters });
      })
      .catch(err => {
        console.error('加载诈骗分类失败:', err);
      });
  },

  loadTips() {
    return http.get('/anti-fraud/tips')
      .then(res => {
        const list = this._extractList(res);
        this.setData({ fraudTips: list });
      })
      .catch(err => {
        console.error('加载防骗技巧失败:', err);
      });
  },

  loadCases(reset) {
    if (this.data.caseLoading) return Promise.resolve();

    const page = reset ? 0 : this.data.casePage;
    this.setData({ caseLoading: true });

    const params = { page, size: 10 };
    if (this.data.selectedCaseType) {
      params.fraudType = this.data.selectedCaseType;
    }

    return http.get('/anti-fraud/cases', params)
      .then(res => {
        const raw = res && res.data ? res.data : res;
        const list = raw && raw.content ? raw.content : (Array.isArray(raw) ? raw : []);
        const hasMore = list.length === 10;

        this.setData({
          fraudCases: reset ? list : [...this.data.fraudCases, ...list],
          filteredCases: reset ? list : [...this.data.filteredCases, ...list],
          casePage: page + 1,
          caseHasMore: hasMore,
          caseLoading: false
        });
      })
      .catch(err => {
        console.error('加载诈骗案例失败:', err);
        this.setData({ caseLoading: false });
      });
  },

  // ===== 搜索 =====

  onSearchInput(e) {
    this.setData({ searchValue: e.detail.value });
    if (!e.detail.value.trim()) {
      // 清空搜索，恢复原始数据
      this.setData({ filteredCases: this.data.fraudCases });
    }
  },

  onSearch() {
    const keyword = this.data.searchValue.trim();
    if (!keyword) {
      wx.showToast({ title: '请输入搜索关键词', icon: 'none' });
      return;
    }

    wx.showLoading({ title: '搜索中...' });
    http.get('/anti-fraud/search', { keyword, page: 0, size: 20 })
      .then(res => {
        wx.hideLoading();
        const raw = res && res.data ? res.data : res;
        const list = raw && raw.content ? raw.content : (Array.isArray(raw) ? raw : []);
        this.setData({ filteredCases: list, activeTab: 1 });
        wx.showToast({ title: `找到 ${list.length} 条结果`, icon: 'none' });
      })
      .catch(() => {
        wx.hideLoading();
        wx.showToast({ title: '搜索失败', icon: 'none' });
      });
  },

  // ===== Tab 切换 =====

  switchTab(e) {
    const index = parseInt(e.currentTarget.dataset.index);
    this.setData({ activeTab: index });
  },

  // ===== 案例筛选 =====

  filterCasesByType(e) {
    const type = e.currentTarget.dataset.type;
    this.setData({ selectedCaseType: type, casePage: 0, caseHasMore: true });
    this.loadCases(true).then(() => {
      wx.showToast({
        title: type ? `筛选：${type}` : '显示全部案例',
        icon: 'none',
        duration: 1000
      });
    });
  },

  // ===== 分类点击 → 切换到案例Tab并筛选 =====

  onCategoryTap(e) {
    const category = e.currentTarget.dataset.category;
    this.setData({
      activeTab: 1,
      selectedCaseType: category.name,
      casePage: 0,
      caseHasMore: true
    });
    this.loadCases(true);
    wx.showToast({ title: `查看${category.name}案例`, icon: 'none', duration: 1000 });
  },

  // ===== 技巧详情弹窗 =====

  viewTipDetail(e) {
    const tip = e.currentTarget.dataset.tip;
    if (!tip) return;

    const detailText = Array.isArray(tip.details) ? tip.details.join('\n') : '';
    const exampleText = Array.isArray(tip.examples) ? tip.examples.join('\n') : '';
    const levelMap = { critical: '极高风险 🔴', high: '高风险 🟠', medium: '中等风险 🟡', low: '低风险 🟢' };

    wx.showModal({
      title: tip.title,
      content: `风险等级：${levelMap[tip.riskLevel] || '未知'}\n\n详细说明：\n${detailText}\n\n常见案例：\n${exampleText}`,
      showCancel: false,
      confirmText: '知道了'
    });
  },

  // ===== 案例详情弹窗 =====

  viewCaseDetail(e) {
    const caseItem = e.currentTarget.dataset.caseItem;
    if (!caseItem) return;

    // 先用本地数据展示弹窗，同时后台拉取完整详情
    this._showCaseModal(caseItem);

    // 如果有 id，拉取完整详情（含 process/prevention）
    if (caseItem.id) {
      http.get(`/anti-fraud/cases/${caseItem.id}`)
        .then(res => {
          const full = res && res.data ? res.data : res;
          if (full && full.id) {
            this._showCaseModal(full);
          }
        })
        .catch(() => {});
    }
  },

  _showCaseModal(c) {
    const process = Array.isArray(c.process) ? c.process.join('\n') : '';
    const prevention = Array.isArray(c.prevention) ? c.prevention.join('\n') : '';
    const content = [
      `案件概述：\n${c.summary || ''}`,
      process ? `\n诈骗过程：\n${process}` : '',
      prevention ? `\n防范措施：\n${prevention}` : '',
      c.warning ? `\n特别提醒：\n${c.warning}` : ''
    ].join('');

    wx.showModal({
      title: c.title,
      content: content,
      showCancel: false,
      confirmText: '知道了'
    });
  },

  // ===== 拨打反诈热线 =====

  onCallHotline() {
    wx.makePhoneCall({ phoneNumber: '96110' });
  },

  // ===== 返回 =====

  goBack() {
    wx.navigateBack();
  },

  // ===== 分享 =====

  onShareAppMessage() {
    return {
      title: '反诈宣传 - 提高防骗意识，保护财产安全',
      path: '/pages/services/anti-fraud/anti-fraud'
    };
  },

  // ===== 工具方法 =====

  _extractList(res) {
    if (!res) return [];
    if (Array.isArray(res)) return res;
    if (res.content && Array.isArray(res.content)) return res.content;
    if (res.data) {
      if (Array.isArray(res.data)) return res.data;
      if (res.data.content) return res.data.content;
    }
    return [];
  }
});
