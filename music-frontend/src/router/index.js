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
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const isAuthenticated = !!localStorage.getItem('token')
  
  document.title = to.meta.title ? `${to.meta.title} - 音乐平台` : '音乐平台'
  
  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/login')
  } else if (to.meta.guest && isAuthenticated) {
    next('/')
  } else {
    next()
  }
})

export default router
