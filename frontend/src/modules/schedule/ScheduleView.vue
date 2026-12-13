<script setup lang="ts">
// Person B: fliken "Schema" - välj barn, ändra veckoschema och sjukanmäl
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { Child } from '../../types'
import { userApi } from '../users/api'
import WeekSchedule from './WeekSchedule.vue'
import AbsenceForm from './AbsenceForm.vue'

const route = useRoute()
const router = useRouter()
const children = ref<Child[]>([])
const error = ref('')
const reloadKey = ref(0)

const selectedId = computed(() => Number(route.query.child) || children.value[0]?.id)
const selected = computed(() => children.value.find((c) => c.id === selectedId.value))

function select(id: number) {
  router.replace({ query: { child: id } })
}

onMounted(async () => {
  try {
    children.value = await userApi.children()
  } catch (e) {
    error.value = (e as Error).message
  }
})
</script>

<template>
  <h1>Schema</h1>
  <div v-if="error" class="error">{{ error }}</div>
  <p v-if="!error && children.length === 0" class="muted">Inga barn att visa.</p>

  <div v-if="children.length > 1" class="tabs">
    <button
      v-for="c in children"
      :key="c.id"
      :class="{ active: c.id === selectedId }"
      @click="select(c.id)"
    >
      {{ c.firstName }} {{ c.lastName }}
    </button>
  </div>

  <template v-if="selected">
    <WeekSchedule :key="`w${selected.id}-${reloadKey}`" :child-id="selected.id" :child-name="selected.firstName" />
    <AbsenceForm :child-id="selected.id" :child-name="selected.firstName" @changed="reloadKey++" />
  </template>
</template>
