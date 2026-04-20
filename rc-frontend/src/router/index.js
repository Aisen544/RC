import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAdminStore } from '@/stores/admin'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/movie/:id',
    name: 'MovieDetail',
    component: () => import('@/views/MovieDetail.vue'),
    meta: { title: '电影详情' }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('@/views/Favorites.vue'),
    meta: { title: '我的收藏', requiresAuth: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('@/views/Search.vue'),
    meta: { title: '搜索' }
  },
  {
    path: '/movies',
    name: 'MovieList',
    component: () => import('@/views/MovieList.vue'),
    meta: { title: '电影列表' }
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/AdminLogin.vue'),
    meta: { title: '管理后台登录' }
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAdmin: true },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '系统首页' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: {
          title: '用户管理'
        }
      },
      {
        path: 'movies',
        name: 'AdminMovies',
        component: () => import('@/views/admin/MovieManagement.vue'),
        meta: {
          title: '影片管理'
        }
      },
      {
        path: 'genres',
        name: 'AdminGenres',
        component: () => import('@/views/admin/GenreManagement.vue'),
        meta: {
          title: '类型管理'
        }
      },
      {
        path: 'directors',
        name: 'AdminDirectors',
        component: () => import('@/views/admin/DirectorManagement.vue'),
        meta: {
          title: '导演管理'
        }
      },
      {
        path: 'actors',
        name: 'AdminActors',
        component: () => import('@/views/admin/ActorManagement.vue'),
        meta: {
          title: '演员管理'
        }
      },
      {
        path: 'comments',
        name: 'AdminComments',
        component: () => import('@/views/admin/CommentManagement.vue'),
        meta: {
          title: '评论管理'
        }
      },
      {
        path: 'ratings',
        name: 'AdminRatings',
        component: () => import('@/views/admin/RatingManagement.vue'),
        meta: {
          title: '评分管理'
        }
      },
      {
        path: 'favorites',
        name: 'AdminFavorites',
        component: () => import('@/views/admin/FavoriteManagement.vue'),
        meta: {
          title: '收藏管理'
        }
      },
      {
        path: 'audit-logs',
        name: 'AdminAuditLogs',
        component: () => import('@/views/admin/AuditLogManagement.vue'),
        meta: {
          title: '审计日志'
        }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '404' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title || '智能电影推荐系统'

  const adminStore = useAdminStore()
  adminStore.restoreFromStorage()

  const needsAdmin = to.matched.some((record) => record.meta.requiresAdmin)

  if ((needsAdmin || to.name === 'AdminLogin') && adminStore.token) {
    const valid = await adminStore.ensureValidSession()
    if (!valid && needsAdmin) {
      next({
        name: 'AdminLogin',
        query: { redirect: to.fullPath }
      })
      return
    }
  }

  if (to.name === 'AdminLogin' && adminStore.token) {
    const red = to.query.redirect
    const target =
      typeof red === 'string' && red.startsWith('/admin') && red !== '/admin/login'
        ? red
        : '/admin'
    next(target)
    return
  }

  if (needsAdmin && !adminStore.token) {
    next({
      name: 'AdminLogin',
      query: { redirect: to.fullPath }
    })
    return
  }

  const userStore = useUserStore()
  userStore.restoreUser()

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }

  next()
})

export default router