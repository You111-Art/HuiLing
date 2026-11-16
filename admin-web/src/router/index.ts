import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/store/user'

const BasicLayout = () => import('@/layouts/BasicLayout.vue')

export const adminMenuRoutes: RouteRecordRaw[] = [
  { path: '/help-center', name: 'HelpCenter', component: () => import('@/views/HelpCenter.vue'), meta: { title: '帮助中心', group: '运营管理' } },
  { path: '/investment', name: 'Investment', component: () => import('@/views/Investment.vue'), meta: { title: '招商服务', group: '政务服务' } },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/dashboard/Dashboard.vue'),
    meta: { title: '仪表盘', icon: 'DashboardOutlined' }
  },
  {
    path: '/mini-program-links',
    name: 'MiniProgramLinks',
    component: () => import('@/views/MiniProgramLinks.vue'),
    meta: { title: '小程序跳转配置', group: '运营管理' }
  },
  {
    path: '/admin-accounts',
    name: 'AdminAccountList',
    component: () => import('@/views/admin-account/AdminAccountList.vue'),
    meta: { title: '管理员账号', icon: 'TeamOutlined', group: '运营管理' }
  },
  {
    path: '/users',
    name: 'UserList',
    component: () => import('@/views/user/UserList.vue'),
    meta: { title: '用户管理', icon: 'UserOutlined' }
  },
  {
    path: '/home-banners',
    name: 'HomeBannerList',
    component: () => import('@/views/home-banner/HomeBannerList.vue'),
    meta: { title: '首页轮播图', icon: 'PictureOutlined' }
  },
  {
    path: '/industry',
    name: 'Industry',
    component: () => import('@/views/Industry.vue'),
    meta: { title: '产业发展', group: '乡镇文化' }
  },
  {
    path: '/government-directory',
    name: 'GovernmentDirectory',
    component: () => import('@/views/GovernmentDirectory.vue'),
    meta: { title: '政府通讯录', group: '政务服务' }
  },
  {
    path: '/policies',
    name: 'Policies',
    component: () => import('@/views/news/NewsList.vue'),
    props: { policyMode: true },
    meta: { title: '智慧政务', icon: 'ReadOutlined' }
  },
  {
    path: '/news',
    name: 'NewsList',
    component: () => import('@/views/news/NewsList.vue'),
    meta: { title: '新闻资讯', icon: 'ReadOutlined' }
  },
  {
    path: '/town-culture/towns',
    name: 'TownList',
    component: () => import('@/views/town-culture/TownList.vue'),
    meta: { title: '乡镇管理', icon: 'EnvironmentOutlined', group: '乡镇文化' }
  },
  {
    path: '/town-culture/attractions',
    name: 'AttractionList',
    component: () => import('@/views/town-culture/AttractionList.vue'),
    meta: { title: '景点管理', icon: 'CompassOutlined', group: '乡镇文化' }
  },
  {
    path: '/town-culture/specialties',
    name: 'SpecialtyList',
    component: () => import('@/views/town-culture/SpecialtyList.vue'),
    meta: { title: '特产管理', icon: 'ShoppingOutlined', group: '乡镇文化' }
  },
  {
    path: '/town-culture/banners',
    name: 'TownBannerList',
    component: () => import('@/views/town-culture/TownBannerList.vue'),
    meta: { title: '文化轮播图', icon: 'PictureOutlined', group: '乡镇文化' }
  },
  {
    path: '/housekeeping/companies',
    name: 'HousekeepingCompanyList',
    component: () => import('@/views/housekeeping/CompanyList.vue'),
    meta: { title: '家政公司', icon: 'ShopOutlined', group: '家政服务' }
  },
  {
    path: '/housekeeping/categories',
    name: 'HousekeepingCategoryList',
    component: () => import('@/views/housekeeping/CategoryList.vue'),
    meta: { title: '服务分类', icon: 'AppstoreOutlined', group: '家政服务' }
  },
  {
    path: '/housekeeping/staff',
    name: 'HousekeepingStaffList',
    component: () => import('@/views/housekeeping/StaffList.vue'),
    meta: { title: '服务人员', icon: 'TeamOutlined', group: '家政服务' }
  },
  {
    path: '/housekeeping/bookings',
    name: 'HousekeepingBookingList',
    component: () => import('@/views/housekeeping/BookingList.vue'),
    meta: { title: '预约订单', icon: 'OrderedListOutlined', group: '家政服务' }
  },
  // {
  //   path: '/express/packages',
  //   name: 'ExpressPackageList',
  //   component: () => import('@/views/express/PackageList.vue'),
  //   meta: { title: '快递管理', icon: 'InboxOutlined', group: '物流快递' }
  // },
  {
    path: '/anti-fraud/categories',
    name: 'AntiFraudCategoryList',
    component: () => import('@/views/anti-fraud/CategoryList.vue'),
    meta: { title: '诈骗分类', icon: 'TagsOutlined', group: '反诈骗' }
  },
  {
    path: '/anti-fraud/cases',
    name: 'AntiFraudCaseList',
    component: () => import('@/views/anti-fraud/CaseList.vue'),
    meta: { title: '诈骗案例', icon: 'WarningOutlined', group: '反诈骗' }
  },
  {
    path: '/anti-fraud/tips',
    name: 'AntiFraudTipList',
    component: () => import('@/views/anti-fraud/TipList.vue'),
    meta: { title: '防骗技巧', icon: 'SafetyCertificateOutlined', group: '反诈骗' }
  },
  {
    path: '/images',
    name: 'ImageLibrary',
    component: () => import('@/views/image/ImageLibrary.vue'),
    meta: { title: '图片资源', icon: 'PictureOutlined' }
  },
  {
    path: '/elderly/appointments',
    name: 'ElderlyAppointmentList',
    component: () => import('@/views/elderly/AppointmentList.vue'),
    meta: { title: '养老预约', icon: 'ScheduleOutlined', group: '民生服务' }
  },
  {
    path: '/elderly/institutions',
    name: 'ElderlyInstitutionList',
    component: () => import('@/views/elderly/InstitutionList.vue'),
    meta: { title: '养老机构', icon: 'HomeOutlined', group: '民生服务' }
  },
  {
    path: '/children-assistance',
    name: 'ChildrenAssistanceList',
    component: () => import('@/views/children-assistance/ApplicationList.vue'),
    meta: { title: '儿童援助', icon: 'SmileOutlined', group: '民生服务' }
  },
  {
    path: '/feedback',
    name: 'FeedbackList',
    component: () => import('@/views/feedback/FeedbackList.vue'),
    meta: { title: '用户反馈', icon: 'MessageOutlined', group: '运营管理' }
  },
  {
    path: '/venue-booking',
    name: 'VenueBookingList',
    component: () => import('@/views/venue-booking/BookingList.vue'),
    meta: { title: '场馆预订', icon: 'CalendarOutlined', group: '运营管理' }
  },
  {
    path: '/insurance/products',
    name: 'InsuranceProductList',
    component: () => import('@/views/insurance/ProductList.vue'),
    meta: { title: '保险产品', icon: 'SafetyOutlined', group: '保险' }
  },
  {
    path: '/insurance/policies',
    name: 'InsurancePolicyList',
    component: () => import('@/views/insurance/PolicyList.vue'),
    meta: { title: '保单管理', icon: 'FileProtectOutlined', group: '保险' }
  },
  {
    path: '/insurance/claims',
    name: 'InsuranceClaimList',
    component: () => import('@/views/insurance/ClaimList.vue'),
    meta: { title: '理赔审核', icon: 'AuditOutlined', group: '保险' }
  },
  {
    path: '/recruitment/jobs',
    name: 'RecruitmentJobList',
    component: () => import('@/views/recruitment/JobList.vue'),
    meta: { title: '职位管理', icon: 'IdcardOutlined', group: '招聘' }
  },
  {
    path: '/recruitment/applications',
    name: 'JobApplicationList',
    component: () => import('@/views/recruitment/ApplicationList.vue'),
    meta: { title: '求职申请', icon: 'SolutionOutlined', group: '招聘' }
  }
]

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/Register.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: BasicLayout,
    redirect: '/dashboard',
    children: adminMenuRoutes
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/common/NotFound.vue'),
    meta: { public: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()
  if (to.meta?.public) {
    if (to.name === 'Login' && userStore.isLoggedIn) {
      return next({ path: '/dashboard' })
    }
    return next()
  }
  if (!userStore.isLoggedIn) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }
  next()
})

router.afterEach(to => {
  const base = import.meta.env.VITE_APP_TITLE || '后台管理'
  const t = (to.meta?.title as string) || ''
  document.title = t ? `${t} · ${base}` : base
})

export default router
