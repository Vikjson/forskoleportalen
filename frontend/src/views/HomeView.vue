<script setup lang="ts">
// Gemensam startsida: hämtar data från alla tre tjänsterna
import { onMounted, ref } from 'vue'
import { auth, isStaff } from '../auth'
import { userApi } from '../modules/users/api'
import { scheduleApi } from '../modules/schedule/api'
import { commApi } from '../modules/communication/api'
import type { Announcement, Child, TodayRow } from '../types'
import { dateTime, time } from '../utils'

const children = ref<Child[]>([])
const today = ref<Record<number, TodayRow>>({})
const news = ref<Announcement[]>([])
const errors = ref<string[]>([])

// Varje tjänst laddas för sig - om en tjänst är nere fungerar resten av sidan ändå.
async function safe<T>(label: string, fn: () => Promise<T>): Promise<T | undefined> {
  try {
    return await fn()
  } catch (e) {
    errors.value.push(`${label}: ${(e as Error).message}`)
  }
}

onMounted(async () => {
  const [c, t, n] = await Promise.all([
    safe('Barn', userApi.children),
    safe('Närvaro', scheduleApi.today),
    safe('Information', commApi.announcements),
  ])
  children.value = c ?? []
  today.value = Object.fromEntries((t ?? []).map((row) => [row.childId, row]))
  news.value = (n ?? []).slice(0, 3)
})

function status(childId: number) {
  const row = today.value[childId]
  if (row?.checkedOutAt) return { text: `Hämtad ${time(row.checkedOutAt)}`, cls: 'out' }
  if (row?.checkedInAt) {
    const sick = row.absence === 'SICK' ? ' · Sjukanmäld' : ''
    return { text: `På förskolan sedan ${time(row.checkedInAt)}${sick}`, cls: '' }
  }  if (row?.absence) return { text: row.absence === 'SICK' ? 'Sjukanmäld i dag' : 'Ledig i dag', cls: 'out' }
  if (row?.plannedDropOff) return { text: `Schemalagd ${time(row.plannedDropOff)}–${time(row.plannedPickUp)}`, cls: 'none' }
  return { text: 'Inget schema i dag', cls: 'none' }
}
</script>

<template>
  <h1>Hej {{ auth.user?.firstName }}!</h1>
  <div v-for="e in errors" :key="e" class="error">{{ e }}</div>

  <section>
    <div class="spread">
      <h2>{{ isStaff() ? 'Barn på mina avdelningar' : 'Mina barn' }}</h2>
      <RouterLink to="/attendance">Till närvaro →</RouterLink>
    </div>
    <p v-if="children.length === 0" class="muted">Inga barn kopplade ännu.</p>
    <div class="grid">
      <div v-for="c in children" :key="c.id" class="card child-card">
        <RouterLink :to="`/children/${c.id}`" class="child-name">
          <h3>{{ c.firstName }} {{ c.lastName }}</h3>
        </RouterLink>
        <p class="muted">{{ c.className ?? 'Ingen avdelning' }}</p>
        <span class="pill" :class="status(c.id).cls">{{ status(c.id).text }}</span>
        <div class="row" style="margin-top: .75rem">
          <RouterLink :to="`/schedule?child=${c.id}`">Schema & sjukanmälan</RouterLink>
          <span class="muted">·</span>
          <RouterLink :to="`/children/${c.id}`">Blogg</RouterLink>
        </div>
      </div>
    </div>
  </section>

  <section class="card" style="margin-top: 1rem">
    <div class="spread">
      <h2>Senaste information</h2>
      <RouterLink to="/feed">Visa allt →</RouterLink>
    </div>
    <p v-if="news.length === 0" class="muted">Ingen information ännu.</p>
    <article v-for="a in news" :key="a.id" class="post">
      <strong>{{ a.title }}</strong>
      <div class="muted">{{ a.authorName }} · {{ a.targetName }} · {{ dateTime(a.createdAt) }}</div>
      <p>{{ a.content }}</p>
    </article>
  </section>
</template>

<style scoped>
.child-card { margin-bottom: 0; }
.child-name { text-decoration: none; color: inherit; }
.child-name:hover h3 { color: var(--primary); }
</style>
