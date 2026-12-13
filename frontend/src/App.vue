<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { auth, hasRole, logout } from './auth'
import { commApi } from './modules/communication/api'

const route = useRoute()
const router = useRouter()
const unread = ref(0)
let timer: number | undefined

async function refreshUnread() {
  if (!auth.user) return
  try {
    unread.value = (await commApi.unreadCount()).count
  } catch {
    /* communication-service kanske inte är igång - visa ingen siffra */
  }
}

async function signOut() {
  await logout()
  router.push('/login')
}

const roleLabel: Record<string, string> = { ADMIN: 'Admin', TEACHER: 'Personal', PARENT: 'Vårdnadshavare' }

watch(() => route.fullPath, refreshUnread)
onMounted(() => {
  refreshUnread()
  timer = window.setInterval(refreshUnread, 30000)
})
onUnmounted(() => window.clearInterval(timer))
</script>

<template>
  <header v-if="auth.user" class="topbar">
    <RouterLink to="/" class="brand">🌱 Förskoleportalen</RouterLink>
    <nav>
      <RouterLink to="/">Start</RouterLink>
      <RouterLink to="/schedule">Schema</RouterLink>
      <RouterLink to="/attendance">Närvaro</RouterLink>
      <RouterLink to="/feed">Information</RouterLink>
      <RouterLink to="/notifications">
        Notiser <span v-if="unread > 0" class="badge">{{ unread }}</span>
      </RouterLink>
      <RouterLink v-if="hasRole('ADMIN')" to="/admin">Admin</RouterLink>
    </nav>
    <div class="who">
      <span>{{ auth.user.firstName }} · {{ auth.user.roles.map((r) => roleLabel[r]).join(', ') }}</span>
      <button class="link" @click="signOut">Logga ut</button>
    </div>
  </header>
  <main class="container">
    <RouterView />
  </main>
</template>
