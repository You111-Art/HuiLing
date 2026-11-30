import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { authApi } from '@/api/auth'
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
    meta: { title: '产业发展' }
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
  // {
  //   path: '/express/packages',
  //   name: 'ExpressPackageList',
  //   component: () => import('@/views/express/PackageList.vue'),
  //   meta: { title: '快递管理', icon: 'InboxOutlined', group: '物流快递' }
  // },
  {
    path: '/images',
    name: 'ImageLibrary',
    component: () => import('@/views/image/ImageLibrary.vue'),
    meta: { title: '图片资源', icon: 'PictureOutlined' }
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

const scopedRoutes: Record<string, string[]> = {
  CUSTOMER_SERVICE: ['/feedback'],
  TOWN_CULTURE: ['/industry'],
  GOVERNMENT_SERVICE: ['/government-directory', '/investment']
}

export function canOpen(role: unknown, path: string) {
  return role === 'SUPER_ADMIN' || (role === 'ADMIN' && path !== '/admin-accounts') ||
    (typeof role === 'string' && scopedRoutes[role]?.includes(path))
}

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

router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()
  if (!to.meta.public && userStore.isLoggedIn && userStore.userInfo?.role) {
    try {
      const current = await authApi.adminMe()
      userStore.setAuth(userStore.token, { ...current })
    } catch {
      return next(false)
    }
  }
  const role = userStore.userInfo?.role
  const home = typeof role === 'string' ? scopedRoutes[role]?.[0] || '/dashboard' : '/dashboard'
  if (userStore.isLoggedIn && !canOpen(role, home)) {
    await userStore.logout()
    return to.name === 'Login' ? next() : next('/login')
  }
  if (to.meta?.public) {
    if (to.name === 'Login' && userStore.isLoggedIn) {
      return next({ path: home })
    }
    return next()
  }
  if (!userStore.isLoggedIn) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }
  if (!canOpen(role, to.path)) return next(home)
  next()
})

router.afterEach(to => {
  const base = import.meta.env.VITE_APP_TITLE || '后台管理'
  const t = (to.meta?.title as string) || ''
  document.title = t ? `${t} · ${base}` : base
})

export default router
