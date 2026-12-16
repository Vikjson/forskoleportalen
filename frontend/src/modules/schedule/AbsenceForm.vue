<script setup lang="ts">
// Person B: sjukanmälan / frånvaroanmälan
import { reactive, ref, watch } from 'vue'
import type { Absence, AbsenceType } from '../../types'
import { scheduleApi } from './api'
import { toIsoDate } from '../../utils'

const props = defineProps<{ childId: number; childName: string }>()
const emit = defineEmits<{ changed: [] }>()

const today = toIsoDate(new Date())
const form = reactive({ type: 'SICK' as AbsenceType, fromDate: today, toDate: today, note: '' })
const list = ref<Absence[]>([])
const error = ref('')
const message = ref('')

const typeLabel: Record<AbsenceType, string> = { SICK: 'Sjuk', DAY_OFF: 'Ledig / annan frånvaro' }

async function load() {
  try {
    list.value = await scheduleApi.absences(props.childId)
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function submit() {
  error.value = ''
  message.value = ''
  try {
    await scheduleApi.reportAbsence(props.childId, form.fromDate, form.toDate, form.type, form.note || null)
    message.value = `${props.childName} är ${form.type === 'SICK' ? 'sjukanmäld' : 'frånvaroanmäld'} – pedagogerna har fått en notis.`
    Object.assign(form, { type: 'SICK', fromDate: today, toDate: today, note: '' })
    await load()
    emit('changed')
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function remove(a: Absence) {
  if (!confirm('Ta bort anmälan?')) return
  await scheduleApi.deleteAbsence(a.id)
  await load()
  emit('changed')
}

watch(() => props.childId, load, { immediate: true })
watch(() => form.fromDate, (from) => {
  if (form.toDate < from) form.toDate = from
})
</script>

<template>
  <section class="card">
    <h2>Sjukanmäl / frånvaroanmäl {{ childName }}</h2>
    <div v-if="error" class="error">{{ error }}</div>
    <div v-if="message" class="success">{{ message }}</div>
    <form class="form" @submit.prevent="submit">
      <div class="form-row">
        <div>
          <label>Typ</label>
          <select v-model="form.type">
            <option value="SICK">Sjuk</option>
            <option value="DAY_OFF">Ledig / annan frånvaro</option>
          </select>
        </div>
        <div>
          <label>Från och med</label>
          <input v-model="form.fromDate" type="date" :min="today" required />
        </div>
        <div>
          <label>Till och med</label>
          <input v-model="form.toDate" type="date" :min="form.fromDate" required />
        </div>
      </div>
      <input v-model="form.note" placeholder="Kommentar (valfritt), t.ex. feber" />
      <div><button>Skicka anmälan</button></div>
    </form>

    <div v-if="list.length" style="margin-top: 1rem">
      <h3>Aktuella anmälningar</h3>
      <table>
        <tbody>
          <tr v-for="a in list" :key="a.id">
            <td><span class="pill out">{{ typeLabel[a.type] }}</span></td>
            <td>{{ a.fromDate === a.toDate ? a.fromDate : `${a.fromDate} – ${a.toDate}` }}</td>
            <td class="muted">{{ a.note }}</td>
            <td class="muted">{{ a.reportedByName }}</td>
            <td><button class="link" @click="remove(a)">Ta bort</button></td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
