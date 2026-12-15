<script setup lang="ts">
// Person B: visa och registrera barnets veckoschema
import { computed, ref, watch } from 'vue'
import type { Absence, Child } from '../../types'
import { scheduleApi } from './api'
import { userApi } from '../users/api'
import { hasRole } from '../../auth'
import { addDays, mondayOf, toIsoDate, weekdayName } from '../../utils'

const props = defineProps<{ childId: number; childName?: string }>()
const emit = defineEmits<{ saved: [] }>()

interface DayRow {
  date: string
  absent: boolean
  dropOff: string
  pickUp: string
  note: string
}

const DEFAULT_DROP = '08:00'
const DEFAULT_PICK = '16:00'

const week = ref(mondayOf(new Date()))
const days = ref<DayRow[]>([])
const absences = ref<Absence[]>([])
const updatedAt = ref<string | null>(null)
const scheduleId = ref<number | null>(null)
const siblings = ref<Child[]>([])
const copyTo = ref<number[]>([])
const error = ref('')
const message = ref('')
const saving = ref(false)
const deleting = ref(false)

const isParent = computed(() => hasRole('PARENT'))
const today = toIsoDate(new Date())
const weekPassed = computed(() => addDays(week.value, 4) < today)

async function load() {
  error.value = ''
  message.value = ''

  try {
    const [schedule, abs] = await Promise.all([
      scheduleApi.getWeek(props.childId, week.value),
      scheduleApi.absences(props.childId, week.value),
    ])

    absences.value = abs
    updatedAt.value = schedule.updatedAt
    scheduleId.value = schedule.id ?? null

    const hasSchedule = scheduleId.value !== null

    days.value = [0, 1, 2, 3, 4].map((i) => {
      const date = addDays(week.value, i)
      const entry = schedule.entries.find((e) => e.entryDate === date)

      // Inget sparat schema: utgå från att barnet är där alla dagar 08–16
      const absent = hasSchedule && !entry

      return {
        date,
        absent,
        dropOff: absent ? '' : entry?.dropOffTime?.slice(0, 5) ?? DEFAULT_DROP,
        pickUp: absent ? '' : entry?.pickUpTime?.slice(0, 5) ?? DEFAULT_PICK,
        note: entry?.note ?? '',
      }
    })
  } catch (e) {
    error.value = (e as Error).message
  }
}

/** Frånvarande -> tiderna nollställs. Avbockat -> standardtider igen. */
function toggleAbsent(d: DayRow) {
  if (d.absent) {
    d.dropOff = ''
    d.pickUp = ''
    d.note = ''
  } else {
    d.dropOff = DEFAULT_DROP
    d.pickUp = DEFAULT_PICK
  }
}

/** Sjuk-/ledighetsanmälan som berör en viss dag. */
function absenceOn(date: string) {
  return absences.value.find((a) => a.fromDate <= date && a.toDate >= date)
}

async function save() {
  error.value = ''
  message.value = ''
  saving.value = true

  try {
    const entries = days.value
        .filter((d) => !d.absent)
        .map((d) => ({
          entryDate: d.date,
          dropOffTime: d.dropOff,
          pickUpTime: d.pickUp,
          note: d.note || null,
        }))

    const targets = [props.childId, ...copyTo.value]

    for (const id of targets) {
      await scheduleApi.saveWeek(id, week.value, entries)
    }

    const names = siblings.value
        .filter((s) => copyTo.value.includes(s.id))
        .map((s) => s.firstName)

    copyTo.value = []

    await load()

    message.value =
        'Schemat sparades' +
        (names.length ? ` även för ${names.join(' och ')}` : '') +
        ' – pedagogerna får en notis.'

    emit('saved')
  } catch (e) {
    error.value = (e as Error).message
  } finally {
    saving.value = false
  }
}

/** Ta bort hela veckoschemat. */
async function deleteSchedule() {
  if (scheduleId.value === null) return

  const confirmed = window.confirm(
      `Vill du verkligen ta bort schemat för veckan ${week.value}?`,
  )

  if (!confirmed) return

  error.value = ''
  message.value = ''
  deleting.value = true

  try {
    await scheduleApi.deleteSchedule(scheduleId.value)

    await load()

    message.value = 'Veckoschemat har tagits bort.'
    emit('saved')
  } catch (e) {
    error.value = (e as Error).message
  } finally {
    deleting.value = false
  }
}

function changeWeek(delta: number) {
  week.value = addDays(week.value, delta * 7)
}

watch([() => props.childId, week], load, { immediate: true })

watch(
    () => props.childId,
    async (id) => {
      copyTo.value = []

      if (!isParent.value) return

      try {
        siblings.value = (await userApi.children()).filter((c) => c.id !== id)
      } catch {
        siblings.value = []
      }
    },
    { immediate: true },
)
</script>

<template>
  <section class="card">
    <div class="spread">
      <h2>Schema{{ childName ? ` – ${childName}` : '' }}</h2>

      <div class="row">
        <button
            type="button"
            class="secondary"
            aria-label="Föregående vecka"
            @click="changeWeek(-1)"
        >
          ←
        </button>

        <span>Vecka från {{ week }}</span>

        <button
            type="button"
            class="secondary"
            aria-label="Nästa vecka"
            @click="changeWeek(1)"
        >
          →
        </button>
      </div>
    </div>

    <div v-if="error" class="error">{{ error }}</div>
    <div v-if="message" class="success">{{ message }}</div>

    <form @submit.prevent="save">
      <table>
        <thead>
        <tr>
          <th>Dag</th>
          <th>Frånvarande</th>
          <th>Lämnas</th>
          <th>Hämtas</th>
          <th>Kommentar</th>
        </tr>
        </thead>

        <tbody>
        <tr
            v-for="d in days"
            :key="d.date"
            :class="{ 'absent-row': d.absent }"
        >
          <td style="text-transform: capitalize">
            {{ weekdayName(d.date) }}

            <span v-if="absenceOn(d.date)" class="pill out">
                {{
                absenceOn(d.date)!.type === 'SICK'
                    ? 'Sjukanmäld'
                    : 'Ledig'
              }}
              </span>
          </td>

          <td>
            <input
            <input
                v-model="d.absent"
                type="checkbox"
                style="width: auto"
                :disabled="d.date < today"
                @change="toggleAbsent(d)"
            />
            />
          </td>

          <td>
            <input
                v-model="d.dropOff"
                type="time"
                :disabled="d.absent || d.date < today"
                :required="!d.absent"
            />
          </td>

          <td>
            <input
                v-model="d.pickUp"
                type="time"
                :disabled="d.absent || d.date < today"
                :required="!d.absent"
            />
          </td>

          <td>
            <input
                v-model="d.note"
                :disabled="d.absent || d.date < today"
                placeholder="T.ex. mormor hämtar"
            />
          </td>
        </tr>
        </tbody>
      </table>

      <div v-if="isParent && siblings.length" class="copy">
        <span class="muted">Spara samma schema även för:</span>

        <label v-for="s in siblings" :key="s.id" class="row">
          <input
              v-model="copyTo"
              type="checkbox"
              :value="s.id"
              style="width: auto"
          />
          {{ s.firstName }}
        </label>
      </div>

      <div class="spread" style="margin-top: .75rem">
        <span class="muted">
          {{
            updatedAt
                ? `Senast ändrat ${updatedAt.replace('T', ' ').slice(0, 16)}`
                : 'Inget schema sparat för veckan – förifyllt med 08–16'
          }}
        </span>

        <div class="row">
          <button
              v-if="scheduleId !== null && week >= today"
              type="button"
              class="secondary"
              :disabled="saving || deleting"
              @click="deleteSchedule"
          >
            {{ deleting ? 'Tar bort...' : 'Ta bort schema' }}
          </button>

          <button :disabled="saving || deleting || weekPassed">
            {{ saving ? 'Sparar...' : 'Spara schema' }}
          </button>
        </div>
      </div>
    </form>
  </section>
</template>

<style scoped>
.absent-row td {
  color: var(--muted);
}

.copy {
  display: flex;
  gap: 1rem;
  align-items: center;
  flex-wrap: wrap;
  margin-top: .75rem;
}

.copy label {
  margin: 0;
  color: var(--text);
  font-size: .95rem;
}
</style>