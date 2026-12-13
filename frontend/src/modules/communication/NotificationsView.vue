<script setup lang="ts">
// Person C: notiser (skapas bl.a. från ActiveMQ-händelser)
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { AppNotification } from '../../types'
import { commApi } from './api'
import { dateTime } from '../../utils'

const router = useRouter()
const items = ref<AppNotification[]>([])
const error = ref('')

async function load() {
  try {
    items.value = await commApi.notifications()
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function open(n: AppNotification) {
  if (!n.read) await commApi.markRead(n.id)
  if (n.link) router.push(n.link)
  else await load()
}

async function readAll() {
  await commApi.markAllRead()
  await load()
}

onMounted(load)
</script>

<template>
  <div class="spread">
    <h1>Notiser</h1>
    <button class="secondary" :disabled="!items.some((n) => !n.read)" @click="readAll">Markera alla som lästa</button>
  </div>
  <div v-if="error" class="error">{{ error }}</div>
  <p v-if="items.length === 0" class="muted">Inga notiser.</p>
  <div v-for="n in items" :key="n.id" class="card notification" :class="{ unread: !n.read }" @click="open(n)">
    <div class="spread">
      <strong>{{ n.title }}</strong>
      <span class="muted">{{ dateTime(n.createdAt) }}</span>
    </div>
    <div>{{ n.message }}</div>
  </div>
</template>

<style scoped>
.notification { cursor: pointer; padding: .9rem 1.1rem; }
.notification:hover { border-color: var(--primary); }
</style>
