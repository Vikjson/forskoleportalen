<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { setUser } from '../../auth'
import { userApi } from './api'

const router = useRouter()
const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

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
  </div>
</template>

<style scoped>
.login { max-width: 420px; margin: 3rem auto; }
</style>
