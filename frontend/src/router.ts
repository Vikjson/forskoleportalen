import { createRouter, createWebHistory } from 'vue-router'
import { auth, hasRole, initAuth } from './auth'
import type { Role } from './types'

// Gemensamma sidor
import HomeView from './views/HomeView.vue'
import ChildView from './views/ChildView.vue'
// Person A
import LoginView from './modules/users/LoginView.vue'
import AdminView from './modules/users/AdminView.vue'
// Person B
import AttendanceView from './modules/schedule/AttendanceView.vue'
import ScheduleView from './modules/schedule/ScheduleView.vue'
// Person C
import FeedView from './modules/communication/FeedView.vue'
import NotificationsView from './modules/communication/NotificationsView.vue'

declare module 'vue-router' {
  interface RouteMeta {
    public?: boolean
    role?: Role
  }
}

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView, meta: { public: true } },
    { path: '/', component: HomeView },
    { path: '/children/:id', component: ChildView, props: (r) => ({ id: Number(r.params.id) }) },
    { path: '/schedule', component: ScheduleView },
    { path: '/attendance', component: AttendanceView },
    { path: '/feed', component: FeedView },
    { path: '/notifications', component: NotificationsView },
    { path: '/admin', component: AdminView, meta: { role: 'ADMIN' } }, //TODO check use
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
})

// Skicka till inloggning om man inte är inloggad, och hem om man saknar rätt roll.
router.beforeEach(async (to) => {
  await initAuth() // kollar en gång om sessionscookien fortfarande gäller
  if (!to.meta.public && !auth.user) return '/login'
  if (to.path === '/login' && auth.user) return '/'
  if (to.meta.role && !hasRole(to.meta.role)) return '/' //TODO check use
})
