<script setup lang="ts">
// Gemensam barnsida: info (Person A), schema + närvaro (Person B), blogg (Person C)
import { ref, watch } from 'vue'
import type { Child } from '../types'
import { userApi } from '../modules/users/api'
import WeekSchedule from '../modules/schedule/WeekSchedule.vue'
import AttendanceHistory from '../modules/schedule/AttendanceHistory.vue'
import AbsenceForm from '../modules/schedule/AbsenceForm.vue'
import BlogList from '../modules/communication/BlogList.vue'

const props = defineProps<{ id: number }>()
const child = ref<Child | null>(null)
const error = ref('')
const reloadKey = ref(0)

watch(
  () => props.id,
  async (id) => {
    error.value = ''
    child.value = null
    try {
      child.value = await userApi.child(id)
    } catch (e) {
      error.value = (e as Error).message
    }
  },
  { immediate: true },
)
</script>

<template>
  <div v-if="error" class="error">{{ error }}</div>
  <template v-if="child">
    <h1>{{ child.firstName }} {{ child.lastName }}</h1>
    <section class="card">
      <div class="form-row">
        <div><label>Avdelning</label>{{ child.className ?? '–' }}</div>
        <div><label>Född</label>{{ child.dateOfBirth ?? '–' }}</div>
        <div><label>Vårdnadshavare</label>{{ child.parents.map((p) => p.name).join(', ') || '–' }}</div>
        <div><label>Pedagoger</label>{{ child.teachers.map((t) => t.name).join(', ') || '–' }}</div>
      </div>
      <p v-if="child.notes"><strong>Viktigt:</strong> {{ child.notes }}</p>
    </section>

    <WeekSchedule :key="`w${child.id}-${reloadKey}`" :child-id="child.id" />
    <AbsenceForm :child-id="child.id" :child-name="child.firstName" @changed="reloadKey++" />
    <BlogList :child-id="child.id" :child-name="child.firstName" />
    <AttendanceHistory :child-id="child.id" />
  </template>
</template>
