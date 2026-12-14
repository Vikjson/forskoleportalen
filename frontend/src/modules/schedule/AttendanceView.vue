<script setup lang="ts">
// Person B: dagens närvaro med in- och utcheckning
import { computed, onMounted, ref } from 'vue'
import type { TodayRow } from '../../types'
import { scheduleApi } from './api'
import { isStaff } from '../../auth'
import { time } from '../../utils'

const rows = ref<TodayRow[]>([])
const error = ref('')
const busy = ref<number | null>(null)

const present = computed(() => rows.value.filter((r) => r.checkedInAt && !r.checkedOutAt).length)

async function load() {
  try {
    rows.value = await scheduleApi.today()
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function check(row: TodayRow, direction: 'in' | 'out') {
  error.value = ''
  busy.value = row.childId
  try {
    if (direction === 'in') await scheduleApi.checkIn(row.childId)
    else await scheduleApi.checkOut(row.childId)
    await load()
  } catch (e) {
    error.value = (e as Error).message
  } finally {
    busy.value = null
  }
}

onMounted(load)
</script>

<template>
  <div class="spread">
    <h1>Närvaro i dag</h1>
    <span v-if="isStaff()" class="pill">{{ present }} av {{ rows.length }} på plats</span>
  </div>
  <div v-if="error" class="error">{{ error }}</div>
  <section class="card">
    <p v-if="rows.length === 0" class="muted">Inga barn att visa.</p>
    <table v-else>
      <tbody>
      <tr v-for="r in rows" :key="r.childId">
        <td>
          <RouterLink :to="`/children/${r.childId}`">
            {{ r.childName }}
          </RouterLink>
        </td>

        <td>{{ r.className ?? '–' }}</td>

        <td>
          {{ r.plannedDropOff
            ? `${time(r.plannedDropOff)}–${time(r.plannedPickUp)}`
            : 'Ledig' }}
        </td>

        <td>{{ time(r.checkedInAt) }}</td>
        <td>{{ time(r.checkedOutAt) }}</td>

        <!-- Status -->
        <td>
      <span v-if="r.absence === 'SICK'" class="pill out">
        Frånvarande – Sjukanmäld
      </span>

          <span v-else-if="r.absence === 'DAY_OFF'" class="pill out">
        Frånvarande – Ledig
      </span>

          <span v-else-if="r.checkedInAt && !r.checkedOutAt" class="pill">
        På plats
      </span>

          <span v-else-if="r.checkedOutAt" class="pill out">
        Hämtad
      </span>

          <span v-else class="muted">
        Ej ankommen
      </span>
        </td>

        <!-- Actions -->
        <td>
          <button
              v-if="!r.absence && !r.checkedInAt"
              :disabled="busy === r.childId"
              @click="check(r, 'in')"
          >
            Checka in
          </button>

          <button
              v-else-if="!r.absence && r.checkedInAt && !r.checkedOutAt"
              class="secondary"
              :disabled="busy === r.childId"
              @click="check(r, 'out')"
          >
            Checka ut
          </button>
        </td>
      </tr>
      </tbody>
      <tbody>
        <tr v-for="r in rows" :key="r.childId">
          <td><RouterLink :to="`/children/${r.childId}`">{{ r.childName }}</RouterLink></td>
          <td>{{ r.className ?? '–' }}</td>
          <td>{{ r.plannedDropOff ? `${time(r.plannedDropOff)}–${time(r.plannedPickUp)}` : 'Ledig' }}</td>
          <td>{{ time(r.checkedInAt) }}</td>
          <td>{{ time(r.checkedOutAt) }}</td>
          <td>
            <span v-if="r.absence && !r.checkedInAt" class="pill out">{{ r.absence === 'SICK' ? 'Sjukanmäld' : 'Ledig' }}</span>
            <button v-else-if="!r.checkedInAt" :disabled="busy === r.childId" @click="check(r, 'in')">Checka in</button>
            <button v-else-if="!r.checkedOutAt" class="secondary" :disabled="busy === r.childId" @click="check(r, 'out')">
              Checka ut
            </button>
            <span v-else class="pill out">Hämtad</span>
          </td>
        </tr>
      </tbody>
    </table>
  </section>
</template>
