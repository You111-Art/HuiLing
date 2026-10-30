// category-detail.js
Page({
  data: {
    categoryId: '',
    categoryInfo: {},
    categoryArticles: [],
    
    // 分类详细信息数据库
    categoriesDatabase: {
      marriage: {
        id: 'marriage',
        name: '婚姻家庭',
        description: '婚姻关系、家庭财产、子女抚养等法律问题',
        introduction: '婚姻家庭法是调整婚姻关系和家庭关系的法律规范的总称。主要包括结婚、离婚、夫妻关系、父母子女关系、收养关系、监护关系等方面的法律规定。《民法典》婚姻家庭编是我国婚姻家庭关系的基本法律依据。',
        keyPoints: [
          '婚姻自由原则：包括结婚自由和离婚自由',
          '夫妻地位平等：在家庭中地位平等，权利义务平等',
          '保护妇女、儿童和老人的合法权益',
          '计划生育原则：夫妻双方都有实行计划生育的义务'
        ],
        faqs: [
          {
            question: '什么情况下可以申请离婚？',
            answer: '夫妻感情确已破裂，调解无效的，应当准予离婚。具体包括：重婚或与他人同居、实施家庭暴力或虐待遗弃家庭成员、有赌博吸毒等恶习屡教不改、因感情不和分居满二年、其他导致夫妻感情破裂的情形。',
            expanded: false
          },
          {
            question: '夫妻共同财产包括哪些？',
            answer: '夫妻在婚姻关系存续期间所得的工资奖金、生产经营投资收益、知识产权收益、继承或受赠的财产（遗嘱或赠与合同中确定只归一方的除外）等，为夫妻共同财产。',
            expanded: false
          },
          {
            question: '子女抚养权如何确定？',
            answer: '离婚后，不满两周岁的子女，以由母亲直接抚养为原则。已满两周岁的子女，父母双方对抚养问题协议不成的，由法院根据双方的具体情况，按照最有利于未成年子女的原则判决。',
            expanded: false
          }
        ],
        laws: [
          {
            title: '《民法典》婚姻家庭编',
            articles: [
              {
                number: '1041',
                content: '婚姻家庭受国家保护。实行婚姻自由、一夫一妻、男女平等的婚姻制度。保护妇女、未成年人、老年人、残疾人的合法权益。'
              },
              {
                number: '1062',
                content: '夫妻在婚姻关系存续期间所得的下列财产，为夫妻的共同财产，归夫妻共同所有：（一）工资、奖金、劳务报酬；（二）生产、经营、投资的收益；（三）知识产权的收益；（四）继承或者受赠的财产，但是本法第一千零六十三条第三项规定的除外；（五）其他应当归共同所有的财产。'
              }
            ]
          }
        ]
      },
      labor: {
        id: 'labor',
        name: '劳动纠纷',
        description: '劳动合同、工资待遇、工伤赔偿等劳动关系问题',
        introduction: '劳动法是调整劳动关系以及与劳动关系密切联系的社会关系的法律规范总称。主要包括《劳动法》、《劳动合同法》、《工伤保险条例》等法律法规。保护劳动者合法权益，规范用人单位用工行为。',
        keyPoints: [
          '劳动合同必须依法签订，明确双方权利义务',
          '用人单位不得无故解除劳动合同',
          '劳动者享有获得劳动报酬、休息休假的权利',
          '发生工伤应及时申请工伤认定和劳动能力鉴定'
        ],
        faqs: [
          {
            question: '用人单位不签劳动合同怎么办？',
            answer: '用人单位自用工之日起超过一个月不满一年未与劳动者订立书面劳动合同的，应当向劳动者每月支付二倍的工资。超过一年的，视为已订立无固定期限劳动合同。',
            expanded: false
          },
          {
            question: '什么情况下可以获得经济补偿？',
            answer: '用人单位违法解除劳动合同、经济性裁员、合同到期不续签（除用人单位维持或提高条件续签被拒绝）等情况下，劳动者可以获得经济补偿。',
            expanded: false
          },
          {
            question: '加班费如何计算？',
            answer: '工作日加班按不低于150%支付，休息日加班按不低于200%支付，法定节假日加班按不低于300%支付。计算基数为劳动者正常工作时间工资。',
            expanded: false
          }
        ],
        laws: [
          {
            title: '《劳动合同法》',
            articles: [
              {
                number: '10',
                content: '建立劳动关系，应当订立书面劳动合同。已建立劳动关系，未同时订立书面劳动合同的，应当自用工之日起一个月内订立书面劳动合同。'
              },
              {
                number: '47',
                content: '经济补偿按劳动者在本单位工作的年限，每满一年支付一个月工资的标准向劳动者支付。六个月以上不满一年的，按一年计算；不满六个月的，向劳动者支付半个月工资的经济补偿。'
              }
            ]
          }
        ]
      },
      contract: {
        id: 'contract',
        name: '合同纠纷',
        description: '合同签订、履行、违约责任等合同法律问题',
        introduction: '合同法是调整平等主体之间合同关系的法律规范。《民法典》合同编是我国合同关系的基本法律依据。合同是民事主体之间设立、变更、终止民事法律关系的协议。',
        keyPoints: [
          '合同应当具备当事人、标的、数量、质量、价款等主要条款',
          '合同成立后具有法律约束力，当事人应当按约履行',
          '违约方应当承担继续履行、采取补救措施或赔偿损失等违约责任',
          '合同可以通过协商、调解、仲裁、诉讼等方式解决争议'
        ],
        faqs: [
          {
            question: '口头合同有效吗？',
            answer: '口头合同原则上有效，但法律规定应当采用书面形式的合同除外（如房屋买卖、借款等）。为避免纠纷，建议重要合同采用书面形式。',
            expanded: false
          },
          {
            question: '合同违约金过高怎么办？',
            answer: '约定的违约金低于造成的损失的，可以请求增加；约定的违约金过分高于造成的损失的，可以请求适当减少。一般以不超过实际损失的30%为宜。',
            expanded: false
          },
          {
            question: '什么情况下合同无效？',
            answer: '无民事行为能力人签订的合同、违反法律强制性规定的合同、违背公序良俗的合同、恶意串通损害他人利益的合同等均为无效合同。',
            expanded: false
          }
        ],
        laws: [
          {
            title: '《民法典》合同编',
            articles: [
              {
                number: '465',
                content: '依法成立的合同，受法律保护。依法成立的合同，仅对当事人具有法律约束力，但是法律另有规定的除外。'
              },
              {
                number: '577',
                content: '当事人一方不履行合同义务或者履行合同义务不符合约定的，应当承担继续履行、采取补救措施或者赔偿损失等违约责任。'
              }
            ]
          }
        ]
      },
      traffic: {
        id: 'traffic',
        name: '交通事故',
        description: '交通事故责任认定、赔偿标准、保险理赔等问题',
        introduction: '道路交通安全法是规范道路交通秩序，预防和减少交通事故，保护人身安全，保护公民、法人和其他组织财产安全及其他合法权益的法律。交通事故处理涉及责任认定、损害赔偿、保险理赔等多个环节。',
        keyPoints: [
          '发生交通事故应立即停车、保护现场、及时报警',
          '交通事故责任由公安机关交通管理部门认定',
          '机动车发生交通事故造成损害的，先由保险公司赔偿',
          '赔偿项目包括医疗费、误工费、护理费、死亡赔偿金等'
        ],
        faqs: [
          {
            question: '发生交通事故后应该怎么处理？',
            answer: '立即停车，开启危险报警闪光灯，在车后设置警告标志；保护现场，抢救伤员；立即报警，等待交警处理；通知保险公司；收集证据材料。',
            expanded: false
          },
          {
            question: '对交通事故责任认定不服怎么办？',
            answer: '当事人对道路交通事故认定有异议的，可以自道路交通事故认定书送达之日起三日内，向上一级公安机关交通管理部门提出书面复核申请。',
            expanded: false
          },
          {
            question: '交通事故赔偿标准如何确定？',
            answer: '赔偿标准按照受诉法院所在地上一年度城镇居民人均可支配收入或农村居民人均纯收入标准计算。具体项目包括医疗费、误工费、护理费、交通费、住院伙食补助费、营养费、残疾赔偿金、死亡赔偿金等。',
            expanded: false
          }
        ],
        laws: [
          {
            title: '《道路交通安全法》',
            articles: [
              {
                number: '76',
                content: '机动车发生交通事故造成人身伤亡、财产损失的，由保险公司在机动车第三者责任强制保险责任限额范围内予以赔偿；不足的部分，按照规定承担赔偿责任。'
              }
            ]
          }
        ]
      },
      property: {
        id: 'property',
        name: '房产纠纷',
        description: '房屋买卖、租赁、产权登记等房地产法律问题',
        introduction: '房地产法律关系涉及房屋买卖、租赁、抵押、继承等多个方面。主要法律依据包括《民法典》物权编、合同编，《城市房地产管理法》等。房产交易应当遵循合法、公平、诚实信用的原则。',
        keyPoints: [
          '房屋买卖应当签订书面合同并办理产权过户登记',
          '房屋租赁期限不得超过二十年，超过部分无效',
          '房屋抵押应当办理抵押登记，未登记不得对抗善意第三人',
          '房产继承应当办理继承手续和产权变更登记'
        ],
        faqs: [
          {
            question: '买房后发现房屋有质量问题怎么办？',
            answer: '可以要求出卖人承担修理、更换、重作、退货、减少价款或者赔偿损失等违约责任。严重影响正常居住使用的，可以请求解除合同并要求赔偿损失。',
            expanded: false
          },
          {
            question: '租房合同到期后不搬走怎么办？',
            answer: '租赁期间届满，承租人继续使用租赁物，出租人没有提出异议的，原租赁合同继续有效，但租赁期限为不定期。出租人可以随时解除合同，但应当在合理期限之前通知承租人。',
            expanded: false
          },
          {
            question: '房屋被拆迁如何获得补偿？',
            answer: '拆迁补偿包括房屋价值补偿、搬迁费、临时安置费等。补偿标准不得低于房屋征收决定公告之日被征收房屋类似房地产的市场价格。',
            expanded: false
          }
        ],
        laws: [
          {
            title: '《民法典》物权编',
            articles: [
              {
                number: '209',
                content: '不动产物权的设立、变更、转让和消灭，经依法登记，发生效力；未经登记，不发生效力，但是法律另有规定的除外。'
              }
            ]
          }
        ]
      },
      debt: {
        id: 'debt',
        name: '债权债务',
        description: '借贷关系、担保责任、债务追讨等债权债务问题',
        introduction: '债权债务关系是指债权人有权要求债务人为或不为一定行为的法律关系。主要包括合同之债、侵权之债、不当得利之债、无因管理之债等。债权债务关系受《民法典》合同编、侵权责任编等调整。',
        keyPoints: [
          '借款合同应当约定借款种类、币种、用途、数额、利率、期限和还款方式',
          '借款利率不得违反国家有关规定，超过部分无效',
          '保证分为一般保证和连带责任保证',
          '债务人不履行债务的，债权人可以通过诉讼等方式实现债权'
        ],
        faqs: [
          {
            question: '民间借贷利率上限是多少？',
            answer: '民间借贷利率的司法保护上限为一年期贷款市场报价利率（LPR）的4倍。超过此标准的，超过部分的利息不予保护。',
            expanded: false
          },
          {
            question: '借条和欠条有什么区别？',
            answer: '借条证明借贷关系，欠条证明欠款关系。借条的诉讼时效从还款期限届满次日起算，欠条的诉讼时效从出具欠条次日起算。',
            expanded: false
          },
          {
            question: '债务人无力偿还债务怎么办？',
            answer: '债权人可以与债务人协商延期或分期还款；可以要求保证人承担保证责任；可以申请法院强制执行债务人的财产；债务人符合条件的可以申请破产。',
            expanded: false
          }
        ],
        laws: [
          {
            title: '《民法典》合同编',
            articles: [
              {
                number: '667',
                content: '借款合同是借款人向贷款人借款，到期返还借款并支付利息的合同。'
              }
            ]
          }
        ]
      },
      criminal: {
        id: 'criminal',
        name: '刑事辩护',
        description: '刑事案件辩护、量刑标准、刑事程序等问题',
        introduction: '刑法是规定犯罪和刑罚的法律。刑事诉讼法是规范刑事诉讼程序的法律。刑事辩护是指犯罪嫌疑人、被告人及其辩护人对指控进行反驳、申辩，以维护犯罪嫌疑人、被告人合法权益的诉讼活动。',
        keyPoints: [
          '犯罪嫌疑人、被告人有权获得辩护',
          '辩护律师可以同在押的犯罪嫌疑人、被告人会见和通信',
          '刑事案件分为侦查、起诉、审判三个阶段',
          '量刑应当以事实为根据，以法律为准绳'
        ],
        faqs: [
          {
            question: '什么时候可以委托辩护律师？',
            answer: '犯罪嫌疑人自被侦查机关第一次讯问或者采取强制措施之日起，有权委托辩护人；在侦查期间，只能委托律师作为辩护人。',
            expanded: false
          },
          {
            question: '刑事案件的审理期限是多长？',
            answer: '人民法院审理公诉案件，应当在受理后二个月以内宣判，至迟不得超过三个月。可能判处死刑的案件或者附带民事诉讼的案件，可以延长三个月。',
            expanded: false
          },
          {
            question: '什么情况下可以取保候审？',
            answer: '可能判处管制、拘役或者独立适用附加刑的；可能判处有期徒刑以上刑罚，采取取保候审不致发生社会危险性的；患有严重疾病、生活不能自理的；怀孕或者正在哺乳自己婴儿的妇女等。',
            expanded: false
          }
        ],
        laws: [
          {
            title: '《刑事诉讼法》',
            articles: [
              {
                number: '34',
                content: '犯罪嫌疑人自被侦查机关第一次讯问或者采取强制措施之日起，有权委托辩护人；在侦查期间，只能委托律师作为辩护人。'
              }
            ]
          }
        ]
      },
      consumer: {
        id: 'consumer',
        name: '消费维权',
        description: '消费者权益保护、产品质量、服务纠纷等问题',
        introduction: '消费者权益保护法是保护消费者的合法权益，维护社会经济秩序，促进社会主义市场经济健康发展的法律。消费者在购买、使用商品和接受服务时享有人身、财产安全不受损害的权利等九项基本权利。',
        keyPoints: [
          '消费者享有安全保障权、知情权、自主选择权等九项基本权利',
          '经营者应当保证其提供的商品或者服务符合保障人身、财产安全的要求',
          '网络购物享有七天无理由退货权利',
          '消费者协会是保护消费者合法权益的社会组织'
        ],
        faqs: [
          {
            question: '网购商品不满意可以退货吗？',
            answer: '经营者采用网络、电视、电话、邮购等方式销售商品，消费者有权自收到商品之日起七日内退货，且无需说明理由。但鲜活易腐、定制商品等除外。',
            expanded: false
          },
          {
            question: '买到假货如何维权？',
            answer: '可以要求经营者退货并承担相应的损失；经营者明知商品有缺陷仍然销售的，应当承担惩罚性赔偿责任，赔偿金额为消费者购买商品价款的三倍。',
            expanded: false
          },
          {
            question: '消费纠纷有哪些解决途径？',
            answer: '与经营者协商和解；请求消费者协会调解；向有关行政部门投诉；根据仲裁协议提请仲裁；向人民法院提起诉讼。',
            expanded: false
          }
        ],
        laws: [
          {
            title: '《消费者权益保护法》',
            articles: [
              {
                number: '25',
                content: '经营者采用网络、电视、电话、邮购等方式销售商品，消费者有权自收到商品之日起七日内退货，且无需说明理由。'
              }
            ]
          }
        ]
      }
    }
  },

  onLoad(options) {
    const categoryId = options.categoryId || 'marriage'
    this.setData({
      categoryId: categoryId
    })
    this.loadCategoryInfo(categoryId)
    this.loadCategoryArticles(categoryId)
  },

  // 加载分类信息
  loadCategoryInfo(categoryId) {
    const categoryInfo = this.data.categoriesDatabase[categoryId]
    if (categoryInfo) {
      this.setData({
        categoryInfo: categoryInfo
      })
    } else {
      wx.showToast({
        title: '分类不存在',
        icon: 'none'
      })
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
    }
  },

  // 加载分类文章
  loadCategoryArticles(categoryId) {
    // 这里应该从文章数据库中筛选出对应分类的文章
    // 为了演示，我们使用模拟数据
    const mockArticles = [
      {
        id: 1,
        title: '劳动合同解除的法定情形及补偿标准详解',
        summary: '全面解读《劳动合同法》中关于合同解除的各种情形，包括用人单位解除、劳动者解除、协商解除等，以及相应的经济补偿标准和计算方法...',
        category: '劳动纠纷',
        categoryId: 'labor',
        readCount: 15800,
        publishTime: '2024-01-15',
        tags: ['劳动合同', '经济补偿', '解除']
      },
      {
        id: 2,
        title: '交通事故责任认定及赔偿标准完整指南',
        summary: '详细介绍交通事故责任认定的法律依据、认定程序、各类损失的赔偿标准，包括人身损害、财产损失、精神损害等的计算方法...',
        category: '交通事故',
        categoryId: 'traffic',
        readCount: 12600,
        publishTime: '2024-01-12',
        tags: ['责任认定', '赔偿标准', '保险理赔']
      }
    ]

    // 筛选当前分类的文章
    const categoryArticles = mockArticles.filter(article => article.categoryId === categoryId)

    this.setData({
      categoryArticles: categoryArticles
    })
  },

  // 切换FAQ展开状态
  toggleFaq(e) {
    const index = e.currentTarget.dataset.index
    const { categoryInfo } = this.data
    
    categoryInfo.faqs[index].expanded = !categoryInfo.faqs[index].expanded
    
    this.setData({
      categoryInfo: categoryInfo
    })
  },

  // 查看文章详情
  viewArticle(e) {
    const articleId = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/services/legal/article-detail/article-detail?id=${articleId}`
    })
  },

  // 分享页面
  onShareAppMessage() {
    const { categoryInfo } = this.data
    return {
      title: `${categoryInfo.name} - 法律知识详解`,
      path: `/pages/services/legal/category-detail/category-detail?categoryId=${categoryInfo.id}`,
      imageUrl: '/images/share-legal-category.jpg'
    }
  },

  // 分享到朋友圈
  onShareTimeline() {
    const { categoryInfo } = this.data
    return {
      title: `${categoryInfo.name} - 法律知识详解`,
      imageUrl: '/images/share-legal-category.jpg'
    }
  }
})
