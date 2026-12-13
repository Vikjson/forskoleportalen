<script setup lang="ts">
// Person A: inloggning mot user-service (session-cookie)
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { setUser } from '../../auth'
import { userApi } from './api'

const router = useRouter()
const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

const demoAccounts = [
  { label: 'Admin', email: 'admin@forskola.se' },
  { label: 'Lärare (Blåbär)', email: 'lisa@forskola.se' },
  { label: 'Förälder (Elsa & Noah)', email: 'petra@exempel.se' },
]

async function submit() {
  error.value = ''
  loading.value = true
  try {
    // Servern svarar med en HttpOnly-sessionscookie + användarens uppgifter
    setUser(await userApi.login(email.value, password.value))
    router.push('/')
  } catch (e) {
    error.value = (e as Error).message
  } finally {
    loading.value = false
  }
}

function useDemo(demoEmail: string) {
  email.value = demoEmail
  password.value = 'password123'
}
</script>

<template>
  <div class="login">
    <div class="card">
      <h1>🌱 Förskoleportalen</h1>
      <p class="muted">Logga in för att se schema, närvaro och information.</p>
      <div v-if="error" class="error">{{ error }}</div>
      <form class="form" @submit.prevent="submit">
        <div>
          <label for="email">E-post</label>
          <input id="email" v-model="email" type="email" autocomplete="username" required />
        </div>
        <div>
          <label for="password">Lösenord</label>
          <input id="password" v-model="password" type="password" autocomplete="current-password" required />
        </div>
        <button :disabled="loading">{{ loading ? 'Loggar in…' : 'Logga in' }}</button>
      </form>
    </div>
    <div class="card">
      <h3>Testkonton</h3>
      <p class="muted">Lösenord för alla: password123</p>
      <div class="row">
        <button v-for="d in demoAccounts" :key="d.email" class="secondary" @click="useDemo(d.email)">
          {{ d.label }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login { max-width: 420px; margin: 3rem auto; }
</style>
