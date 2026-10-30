// town-culture.js - 乡镇风采页面逻辑
const config = require('../../../utils/config.js');

Page({
  data: {
    // 当前标签页
    currentTab: 0,
    
    // 搜索关键词
    searchKeyword: '',
    
    // 轮播图数据 - 使用后端本地图片
    carouselImages: [
      {
        id: 1,
        url: '', // 将在initData中设置
        title: '农业丰收景象',
        filename: 'crop.jpg'
      },
      {
        id: 2,
        url: '', // 将在initData中设置
        title: '现代体育设施',
        filename: 'gym.jpg'
      },
      {
        id: 3,
        url: '', // 将在initData中设置
        title: '美丽湖光山色',
        filename: 'lake.jpg'
      },
      {
        id: 4,
        url: '', // 将在initData中设置
        title: '璀璨夜景',
        filename: 'night.jpg'
      },
      {
        id: 5,
        url: '', // 将在initData中设置
        title: '城市广场',
        filename: 'square.jpg'
      },
      {
        id: 6,
        url: '', // 将在initData中设置
        title: '古韵寺庙',
        filename: 'temple.jpg'
      }
    ],
    
    // 当前轮播图索引
    currentCarouselIndex: 0,
    
    // 乡镇数据
    townsList: [
      {
        id: 1,
        name: '桃花镇',
        shortDesc: '桃花文化旅游小镇',
        description: '以桃花文化闻名的美丽乡镇，春季桃花盛开，吸引众多游客前来观赏。镇内有桃花园、桃花酒庄、民俗文化村等特色景点。',
        image: '', // 将在initData中设置
        area: 85.6,
        population: 3.2,
        industry: '旅游业',
        features: ['桃花节', '民俗文化', '生态旅游'],
        attractions: ['桃花园', '桃花酒庄', '民俗文化村'],
        specialties: ['桃花酒', '桃花糕', '桃花蜜']
      },
      {
        id: 2,
        name: '古韵镇',
        shortDesc: '历史文化名镇',
        description: '保存完好的古建筑群，传承千年文化底蕴，是重要的历史文化遗产。古镇内有明清古街、传统手工艺作坊、古戏台等。',
        image: '', // 将在initData中设置
        area: 92.3,
        population: 2.8,
        industry: '文化产业',
        features: ['古建筑', '非遗传承', '文化旅游'],
        attractions: ['明清古街', '古戏台', '文庙'],
        specialties: ['手工竹编', '传统糕点', '古法酿酒']
      },
      {
        id: 3,
        name: '绿水镇',
        shortDesc: '生态农业示范镇',
        description: '山清水秀的生态小镇，发展绿色农业和乡村旅游，环境优美。拥有有机茶园、生态农场、森林公园等自然景观。',
        image: '', // 将在initData中设置
        area: 76.8,
        population: 4.1,
        industry: '农业',
        features: ['生态农业', '有机种植', '森林旅游'],
        attractions: ['有机茶园', '森林公园', '生态农场'],
        specialties: ['有机茶叶', '山野菜', '蜂蜜']
      }
    ],
    
    // 景点数据
    attractionsList: [
      {
        id: 1,
        name: '桃花园',
        shortDesc: '春季赏花胜地',
        description: '占地500亩的桃花园，每年春季桃花盛开，粉红色的花海吸引无数游客。园内设有观景台、休闲步道、摄影基地等设施。',
        image: '', // 将在initData中设置
        location: '桃花镇',
        type: '自然景观',
        rating: 4.8,
        openTime: '08:00-18:00',
        ticket: '免费',
        features: ['赏花', '摄影', '休闲'],
        bestSeason: '春季（3-4月）'
      },
      {
        id: 2,
        name: '明清古街',
        shortDesc: '历史文化街区',
        description: '保存完好的明清古建筑群，青石板路、古色古香的店铺、传统手工艺作坊，展现了古镇的历史风貌。',
        image: '', // 将在initData中设置
        location: '古韵镇',
        type: '历史文化',
        rating: 4.7,
        openTime: '全天开放',
        ticket: '20元',
        features: ['古建筑', '文化体验', '购物'],
        bestSeason: '四季皆宜'
      },
      {
        id: 3,
        name: '有机茶园',
        shortDesc: '生态茶文化体验',
        description: '高山有机茶园，云雾缭绕，环境优美。游客可以体验采茶、制茶过程，品尝正宗的高山茶。',
        image: '', // 将在initData中设置
        location: '绿水镇',
        type: '农业观光',
        rating: 4.6,
        openTime: '07:00-17:00',
        ticket: '30元（含茶艺体验）',
        features: ['采茶体验', '茶艺表演', '品茶'],
        bestSeason: '春秋两季'
      },
      {
        id: 4,
        name: '森林公园',
        shortDesc: '天然氧吧',
        description: '原始森林保护区，空气清新，负氧离子含量高。有登山步道、观景台、野生动物观察点等。',
        image: '', // 将在initData中设置
        location: '绿水镇',
        type: '自然景观',
        rating: 4.9,
        openTime: '06:00-19:00',
        ticket: '25元',
        features: ['登山', '观景', '生态观察'],
        bestSeason: '夏秋两季'
      }
    ],
    
    // 特产数据
    specialtiesList: [
      {
        id: 1,
        name: '桃花酒',
        shortDesc: '桃花镇特色果酒',
        description: '采用优质桃花和当地山泉水酿制，口感清香甘甜，具有美容养颜的功效。每年桃花盛开时节限量酿制。',
        image: '', // 将在initData中设置
        origin: '桃花镇',
        category: '酒类',
        price: '88元/瓶',
        features: ['天然酿制', '限量生产', '美容养颜'],
        season: '春季限定',
        certification: ['有机认证', '地理标志']
      },
      {
        id: 2,
        name: '手工竹编',
        shortDesc: '古韵镇传统工艺品',
        description: '采用当地优质竹材，运用传统编织工艺制作。产品包括竹篮、竹席、装饰品等，工艺精美，实用性强。',
        image: '', // 将在initData中设置
        origin: '古韵镇',
        category: '工艺品',
        price: '50-200元',
        features: ['纯手工制作', '环保材料', '传统工艺'],
        season: '四季供应',
        certification: ['非遗工艺', '手工认证']
      },
      {
        id: 3,
        name: '有机茶叶',
        shortDesc: '绿水镇高山茶',
        description: '生长在海拔800米以上的高山茶园，云雾缭绕，茶叶品质优良。采用有机种植，无农药残留，口感清香回甘。',
        image: '', // 将在initData中设置
        origin: '绿水镇',
        category: '茶叶',
        price: '120-300元/斤',
        features: ['有机种植', '高山云雾', '清香回甘'],
        season: '春茶最佳',
        certification: ['有机认证', '绿色食品']
      },
      {
        id: 4,
        name: '野生蜂蜜',
        shortDesc: '绿水镇天然蜂蜜',
        description: '来自深山野生蜂群，蜜源丰富，包含多种野花精华。纯天然无添加，营养价值高，具有润肺止咳的功效。',
        image: '', // 将在initData中设置
        origin: '绿水镇',
        category: '农产品',
        price: '80元/斤',
        features: ['野生采集', '纯天然', '营养丰富'],
        season: '秋季采收',
        certification: ['天然认证', '质量检测']
      },
      {
        id: 5,
        name: '传统糕点',
        shortDesc: '古韵镇老字号',
        description: '传承百年的制作工艺，选用优质面粉和天然配料。口味多样，包括桂花糕、绿豆糕、芝麻糕等，香甜可口。',
        image: '', // 将在initData中设置
        origin: '古韵镇',
        category: '食品',
        price: '25-50元/盒',
        features: ['百年工艺', '天然配料', '口味丰富'],
        season: '四季供应',
        certification: ['老字号', '食品安全']
      }
    ],
    
    // 当前显示的数据
    currentData: [],
    
    // 搜索结果
    searchResults: []
  },

  // 页面生命周期
  onLoad(options) {
    this.initData();
    this.loadDataFromAPI();
  },

  // 获取后端图片URL
  getBackendImageUrl(imagePath = '/images/towns/countryside.jpg') {
    // 通过API路径访问图片资源
    const apiImageUrl = `${config.baseURL}${imagePath}`;
    
    console.log('图片URL (API路径):', apiImageUrl);
    
    return apiImageUrl;
  },

  onShow() {
    // 页面显示时刷新数据
    this.loadDataFromAPI();
  },

  // 轮播图改变事件
  onCarouselChange(e) {
    this.setData({
      currentCarouselIndex: e.detail.current
    });
  },

  // 初始化数据
  initData() {
    // 设置轮播图的图片URL
    this.data.carouselImages.forEach(carousel => {
      carousel.url = this.getBackendImageUrl(`/images/towns/${carousel.filename}`);
    });
    
    // 只初始化轮播图，不覆盖其他数据的图片
    // 其他数据的图片将在API加载时设置
    this.setData({
      carouselImages: this.data.carouselImages,
      currentData: this.getCurrentTabData()
    });
  },

  // 从API加载数据
  loadDataFromAPI() {
    console.log('开始从API加载乡镇风采数据');
    
    const http = require('../../../utils/request.js');
    
    // 并行加载所有数据
    Promise.all([
      this.loadBannersFromAPI(),
      this.loadTownsFromAPI(),
      this.loadAttractionsFromAPI(),
      this.loadSpecialtiesFromAPI()
    ]).then(() => {
      console.log('所有乡镇风采数据加载完成');
      // 更新当前显示的数据
      this.setData({
        currentData: this.getCurrentTabData()
      });
    }).catch(error => {
      console.error('加载乡镇风采数据失败:', error);
      wx.showToast({
        title: '数据加载失败',
        icon: 'none'
      });
    });
  },

  // 加载轮播图数据
  loadBannersFromAPI() {
    const http = require('../../../utils/request.js');
    
    return http.get('/town-culture/banners/active')
      .then(response => {
        console.log('获取轮播图数据成功:', response);
        
        if (response && Array.isArray(response)) {
          // 转换数据格式以适配前端
          const bannersData = response.map(banner => ({
            id: banner.id,
            title: banner.title,
            subtitle: banner.subtitle,
            image: banner.image || '/images/banner/default.jpg',
            type: banner.linkType ? banner.linkType.toLowerCase() : 'none',
            targetId: banner.targetId || 1,
            description: banner.description,
            backgroundColor: banner.backgroundColor,
            textColor: banner.textColor,
            position: banner.position ? banner.position.toLowerCase() : 'center'
          }));
          
          this.setData({
            bannerList: bannersData
          });
        }
      })
      .catch(error => {
        console.error('获取轮播图数据失败:', error);
        // 保留原有的模拟数据作为备用
      });
  },

  // 加载乡镇数据
  loadTownsFromAPI() {
    const http = require('../../../utils/request.js');
    
    return http.get('/town-culture/towns')
      .then(response => {
        console.log('获取乡镇数据成功:', response);
        
        if (response && Array.isArray(response)) {
          // 转换数据格式以适配前端，统一使用countryside.jpg图片
          const townsData = response.map(town => ({
            id: town.id,
            name: town.name,
            shortDesc: town.shortDesc,
            description: town.description,
            image: town.image ? this.getBackendImageUrl(town.image) : this.getBackendImageUrl('/images/towns/countryside.jpg'), // 使用后端返回的图片路径
            area: town.area,
            population: town.population,
            industry: town.industry,
            features: town.features || [],
            attractions: town.attractions || [],
            specialties: town.specialties || [],
            location: town.location,
            coordinates: town.coordinates,
            contactPhone: town.contactPhone,
            contactAddress: town.contactAddress
          }));
          
          this.setData({
            townsList: townsData
          });
        }
      })
      .catch(error => {
        console.error('获取乡镇数据失败:', error);
        // 为静态数据设置默认图片作为备用
        const defaultImageUrl = this.getBackendImageUrl('/images/towns/countryside.jpg');
        this.data.townsList.forEach(town => {
          if (!town.image) {
            town.image = defaultImageUrl;
          }
        });
        this.setData({
          townsList: this.data.townsList
        });
      });
  },

  // 加载景点数据
  loadAttractionsFromAPI() {
    const http = require('../../../utils/request.js');
    
    return http.get('/town-culture/attractions')
      .then(response => {
        console.log('获取景点数据成功:', response);
        
        if (response && Array.isArray(response)) {
          // 转换数据格式以适配前端，统一使用countryside.jpg图片
          const attractionsData = response.map(attraction => ({
            id: attraction.id,
            name: attraction.name,
            shortDesc: attraction.shortDesc,
            description: attraction.description,
            image: attraction.image ? this.getBackendImageUrl(attraction.image) : this.getBackendImageUrl('/images/towns/countryside.jpg'), // 使用后端返回的图片路径
            location: attraction.location,
            type: attraction.type,
            rating: attraction.rating,
            openTime: attraction.openTime,
            ticket: attraction.ticket,
            features: attraction.features || [],
            bestSeason: attraction.bestSeason,
            townName: attraction.townName || '未知乡镇'
          }));
          
          this.setData({
            attractionsList: attractionsData
          });
        }
      })
      .catch(error => {
        console.error('获取景点数据失败:', error);
        // 为静态数据设置默认图片作为备用
        const defaultImageUrl = this.getBackendImageUrl('/images/towns/countryside.jpg');
        this.data.attractionsList.forEach(attraction => {
          if (!attraction.image) {
            attraction.image = defaultImageUrl;
          }
        });
        this.setData({
          attractionsList: this.data.attractionsList
        });
      });
  },

  // 加载特产数据
  loadSpecialtiesFromAPI() {
    const http = require('../../../utils/request.js');
    
    return http.get('/town-culture/specialties')
      .then(response => {
        console.log('获取特产数据成功:', response);
        
        if (response && Array.isArray(response)) {
          // 转换数据格式以适配前端，统一使用countryside.jpg图片
          const specialtiesData = response.map(specialty => ({
            id: specialty.id,
            name: specialty.name,
            shortDesc: specialty.shortDesc,
            description: specialty.description,
            image: specialty.image ? this.getBackendImageUrl(specialty.image) : this.getBackendImageUrl('/images/towns/countryside.jpg'), // 使用后端返回的图片路径
            origin: specialty.origin,
            category: specialty.category,
            price: specialty.price,
            features: specialty.features || [],
            season: specialty.season,
            certification: specialty.certification || [],
            townName: specialty.townName || '未知乡镇'
          }));
          
          this.setData({
            specialtiesList: specialtiesData
          });
        }
      })
      .catch(error => {
        console.error('获取特产数据失败:', error);
        // 为静态数据设置默认图片作为备用
        const defaultImageUrl = this.getBackendImageUrl('/images/towns/countryside.jpg');
        this.data.specialtiesList.forEach(specialty => {
          if (!specialty.image) {
            specialty.image = defaultImageUrl;
          }
        });
        this.setData({
          specialtiesList: this.data.specialtiesList
        });
      });
  },

  // 获取当前标签页数据
  getCurrentTabData() {
    switch (this.data.currentTab) {
      case 0:
        return this.data.townsList;
      case 1:
        return this.data.attractionsList;
      case 2:
        return this.data.specialtiesList;
      default:
        return [];
    }
  },

  // 切换标签页
  switchTab(e) {
    const currentTab = parseInt(e.currentTarget.dataset.tab);
    this.setData({
      currentTab: currentTab,
      searchKeyword: ''
    }, () => {
      // 在setData回调中获取新的数据，确保currentTab已更新
      this.setData({
        currentData: this.getCurrentTabData()
      });
    });
  },

  // 搜索输入
  onSearchInput(e) {
    this.setData({
      searchKeyword: e.detail.value
    });
    this.performSearch();
  },

  // 执行搜索
  performSearch() {
    const keyword = this.data.searchKeyword.trim();
    if (!keyword) {
      this.setData({
        currentData: this.getCurrentTabData()
      });
      return;
    }

    console.log('执行搜索，关键词:', keyword);
    const http = require('../../../utils/request.js');
    
    // 调用后端搜索API
    http.get(`/town-culture/search?keyword=${encodeURIComponent(keyword)}`)
      .then(response => {
        console.log('搜索API响应:', response);
        
        if (response) {
          // 合并所有搜索结果
          const allResults = [];
          
          // 添加乡镇结果
          if (response.towns && Array.isArray(response.towns)) {
            response.towns.forEach(town => {
              allResults.push({
                ...town,
                type: 'town',
                image: town.image ? this.getBackendImageUrl(town.image) : this.getBackendImageUrl('/images/towns/countryside.jpg')
              });
            });
          }
          
          // 添加景点结果
          if (response.attractions && Array.isArray(response.attractions)) {
            response.attractions.forEach(attraction => {
              allResults.push({
                ...attraction,
                type: 'attraction',
                image: attraction.image ? this.getBackendImageUrl(attraction.image) : this.getBackendImageUrl('/images/towns/countryside.jpg')
              });
            });
          }
          
          // 添加特产结果
          if (response.specialties && Array.isArray(response.specialties)) {
            response.specialties.forEach(specialty => {
              allResults.push({
                ...specialty,
                type: 'specialty',
                image: specialty.image ? this.getBackendImageUrl(specialty.image) : this.getBackendImageUrl('/images/towns/countryside.jpg')
              });
            });
          }
          
          this.setData({
            currentData: allResults,
            searchResults: allResults
          });
          
          console.log('搜索结果处理完成，共', allResults.length, '条');
        }
      })
      .catch(error => {
        console.error('搜索失败:', error);
        
        // 降级到本地搜索
        const allData = this.getCurrentTabData();
        const filtered = allData.filter(item => {
          return item.name.includes(keyword) || 
                 item.description.includes(keyword) ||
                 (item.shortDesc && item.shortDesc.includes(keyword)) ||
                 (item.features && item.features.some(feature => feature.includes(keyword))) ||
                 (item.origin && item.origin.includes(keyword)) ||
                 (item.location && item.location.includes(keyword)) ||
                 (item.industry && item.industry.includes(keyword)) ||
                 (item.category && item.category.includes(keyword));
        });
        
        this.setData({
          currentData: filtered
        });
        
        wx.showToast({
          title: '搜索功能暂时不可用',
          icon: 'none'
        });
      });
  },

  // 轮播图点击
  onBannerTap(e) {
    const banner = e.currentTarget.dataset.banner;
    
    // 统计轮播图点击次数
    this.incrementBannerClickCount(banner.id);
    
    switch (banner.type) {
      case 'town':
        wx.navigateTo({
          url: `/pages/town-detail/town-detail?id=${banner.targetId}`
        });
        break;
      case 'attraction':
        wx.navigateTo({
          url: `/pages/attraction-detail/attraction-detail?id=${banner.targetId}`
        });
        break;
      case 'specialty':
        wx.navigateTo({
          url: `/pages/specialty-detail/specialty-detail?id=${banner.targetId}`
        });
        break;
      case 'external':
        if (banner.externalUrl) {
          wx.navigateTo({
            url: `/pages/webview/webview?url=${encodeURIComponent(banner.externalUrl)}`
          });
        }
        break;
      default:
        console.log('轮播图点击:', banner);
        break;
    }
  },

  // 增加轮播图点击次数
  incrementBannerClickCount(bannerId) {
    if (!bannerId) return;
    
    const http = require('../../../utils/request.js');
    
    http.post(`/town-culture/banners/${bannerId}/click`)
      .then(response => {
        console.log('轮播图点击统计成功:', response);
      })
      .catch(error => {
        console.error('轮播图点击统计失败:', error);
        // 统计失败不影响用户体验，静默处理
      });
  },

  // 查看详情
  viewDetail(e) {
    const item = e.currentTarget.dataset.item;
    const { currentTab } = this.data;
    
    switch (currentTab) {
      case 0: // 乡镇
        wx.navigateTo({
          url: `/pages/town-detail/town-detail?id=${item.id}`
        });
        break;
      case 1: // 景点
        wx.navigateTo({
          url: `/pages/attraction-detail/attraction-detail?id=${item.id}`
        });
        break;
      case 2: // 特产
        wx.navigateTo({
          url: `/pages/specialty-detail/specialty-detail?id=${item.id}`
        });
        break;
    }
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
    wx.navigateBack({
      delta: 1
    });
  },

  // 页面分享
  onShareAppMessage() {
    return {
      title: '乡镇风采 - 发现美丽乡村',
      path: '/pages/services/town-culture/town-culture'
    };
  }
});