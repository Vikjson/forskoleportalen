<script setup lang="ts">
// Person B: närvarohistorik för ett barn
import { ref, watch } from 'vue'
import type { Attendance } from '../../types'
import { scheduleApi } from './api'
import { time, weekdayName } from '../../utils'

const props = defineProps<{ childId: number }>()
const rows = ref<Attendance[]>([])
const error = ref('')

watch(
  () => props.childId,
  async (id) => {
    try {
      rows.value = await scheduleApi.history(id)
    } catch (e) {
      error.value = (e as Error).message
    }
  },
  { immediate: true },
)
</script>

<template>
  <section class="card">
    <h2>Närvarohistorik</h2>
    <div v-if="error" class="error">{{ error }}</div>
    <p v-else-if="rows.length === 0" class="muted">Ingen närvaro registrerad ännu.</p>
    <table v-else>
      <thead><tr><th>Datum</th><th>Incheckad</th><th>Utcheckad</th></tr></thead>
      <tbody>
        <tr v-for="r in rows" :key="r.id">
          <td style="text-transform: capitalize">{{ weekdayName(r.date) }}</td>
          <td>{{ time(r.checkedInAt) }}</td>
          <td>{{ time(r.checkedOutAt) }}</td>
        </tr>
      </tbody>
    </table>
  </section>
</template>
