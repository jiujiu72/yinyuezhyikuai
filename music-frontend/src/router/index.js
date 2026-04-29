import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Home from '../views/Home.vue'
import PlaylistSquare from '../views/PlaylistSquare.vue'
import RankPage from '../views/RankPage.vue'
import Profile from '../views/Profile.vue'
import LikedSongs from '../views/LikedSongs.vue'
import PlayHistory from '../views/PlayHistory.vue'
import MyPlaylists from '../views/MyPlaylists.vue'
import PlaylistDetail from '../views/PlaylistDetail.vue'
import DailyRecommend from '../views/DailyRecommend.vue'
import AdminLogin from '../views/AdminLogin.vue'
import AdminLayout from '../views/admin/AdminLayout.vue'
import AdminDashboard from '../views/admin/AdminDashboard.vue'
import AdminUser from '../views/admin/AdminUser.vue'
import AdminSong from '../views/admin/AdminSong.vue'
import AdminRank from '../views/admin/AdminRank.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: { title: '首页' }
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { title: '登录', guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: { title: '注册', guest: true }
  },
  {
    path: '/playlist',
    name: 'PlaylistSquare',
    component: PlaylistSquare,
    meta: { title: '歌单广场' }
  },
  {
    path: '/playlist/:id',
    name: 'PlaylistDetail',
    component: PlaylistDetail,
    meta: { title: '歌单详情' }
  },
  {
    path: '/rank',
    name: 'RankPage',
    component: RankPage,
    meta: { title: '排行榜' }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: Profile,
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/liked',
    name: 'LikedSongs',
    component: LikedSongs,
    meta: { title: '我喜欢的音乐', requiresAuth: true }
  },
  {
    path: '/history',
    name: 'PlayHistory',
    component: PlayHistory,
    meta: { title: '播放历史', requiresAuth: true }
  },
  {
    path: '/my-playlists',
    name: 'MyPlaylists',
    component: MyPlaylists,
    meta: { title: '我的歌单', requiresAuth: true }
  },
  {
    path: '/daily-recommend',
    name: 'DailyRecommend',
    component: DailyRecommend,
    meta: { title: '每日推荐', requiresAuth: true }
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: AdminLogin,
    meta: { title: '管理员登录', adminGuest: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: AdminLayout,
    meta: { title: '后台管理', requiresAdmin: true },
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: AdminDashboard,
        meta: { title: '控制台', requiresAdmin: true }
      },
      {
        path: 'user',
        name: 'AdminUser',
        component: AdminUser,
        meta: { title: '用户管理', requiresAdmin: true }
      },
      {
        path: 'song',
        name: 'AdminSong',
        component: AdminSong,
        meta: { title: '歌曲管理', requiresAdmin: true }
      },
      {
        path: 'rank',
        name: 'AdminRank',
        component: AdminRank,
        meta: { title: '排行榜管理', requiresAdmin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const isAuthenticated = !!localStorage.getItem('token')
  const isAdminAuthenticated = !!localStorage.getItem('adminToken')
  const adminRole = localStorage.getItem('adminRole')
  const isAdmin = adminRole === '1'
  
  document.title = to.meta.title ? `${to.meta.title} - 音乐平台` : '音乐平台'
  
  if (to.meta.requiresAdmin) {
    if (!isAdminAuthenticated || !isAdmin) {
      next('/admin/login')
    } else {
      next()
    }
  } else if (to.meta.adminGuest && isAdminAuthenticated && isAdmin) {
    next('/admin')
  } else if (to.meta.requiresAuth && !isAuthenticated) {
    next('/login')
  } else if (to.meta.guest && isAuthenticated) {
    next('/')
  } else {
    next()
  }
})

export default router
