<script setup lang="ts">
// Person C: informationsflöde, nya utskick och föräldragrupper
import { onMounted, reactive, ref } from 'vue'
import type { Announcement, Group, SchoolGroup, TargetType, User } from '../../types'
import { commApi } from './api'
import { userApi } from '../users/api'
import { auth, hasRole, isStaff } from '../../auth'
import { dateTime } from '../../utils'

const items = ref<Announcement[]>([])
const classes = ref<SchoolGroup[]>([])
const groups = ref<Group[]>([])
const parents = ref<User[]>([])
const error = ref('')
const message = ref('')

const form = reactive({ title: '', content: '', targetType: 'ALL' as TargetType, targetId: null as number | null })
const groupForm = reactive({ name: '', description: '', memberIds: [] as number[] })

const targetLabel: Record<TargetType, string> = { ALL: 'Alla', SCHOOL_GROUP: 'Avdelning', GROUP: 'Grupp' }

async function load() {
  try {
    items.value = await commApi.announcements()
    if (isStaff()) {
      ;[classes.value, groups.value, parents.value] = await Promise.all([
        userApi.classes(),
        commApi.groups(),
        userApi.users('PARENT'),
      ])
    }
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function publish() {
  error.value = ''
  message.value = ''
  try {
    const targetName =
      form.targetType === 'SCHOOL_GROUP' ? classes.value.find((c) => c.id === form.targetId)?.name ?? null : null
    await commApi.createAnnouncement({ ...form, targetId: form.targetType === 'ALL' ? null : form.targetId, targetName })
    Object.assign(form, { title: '', content: '', targetType: 'ALL', targetId: null })
    message.value = 'Informationen publicerades'
    await load()
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function removeAnnouncement(a: Announcement) {
  if (!confirm(`Ta bort "${a.title}"?`)) return
  try {
    await commApi.deleteAnnouncement(a.id)
    await load()
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function createGroup() {
  error.value = ''
  try {
    await commApi.createGroup(groupForm.name, groupForm.description, groupForm.memberIds)
    Object.assign(groupForm, { name: '', description: '', memberIds: [] })
    message.value = 'Gruppen skapades'
    await load()
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function removeGroup(g: Group) {
  if (!confirm(`Ta bort gruppen ${g.name}?`)) return
  await commApi.deleteGroup(g.id)
  await load()
}

const parentName = (id: number) => {
  const p = parents.value.find((u) => u.id === id)
  return p ? `${p.firstName} ${p.lastName}` : `#${id}`
}

const canDelete = (a: Announcement) => hasRole('ADMIN') || a.authorId === auth.user?.id

onMounted(load)
</script>

<template>
  <h1>Information</h1>
  <div v-if="error" class="error">{{ error }}</div>
  <div v-if="message" class="success">{{ message }}</div>

  <section v-if="isStaff()" class="card">
    <h2>Skriv ny information</h2>
    <form class="form" @submit.prevent="publish">
      <input v-model="form.title" placeholder="Rubrik" required />
      <textarea v-model="form.content" placeholder="Text" required />
      <div class="form-row">
        <div>
          <label>Mottagare</label>
          <select v-model="form.targetType" @change="form.targetId = null">
            <option value="ALL">Alla föräldrar</option>
            <option value="SCHOOL_GROUP">En avdelning</option>
            <option value="GROUP">En grupp</option>
          </select>
        </div>
        <div v-if="form.targetType === 'SCHOOL_GROUP'">
          <label>Avdelning</label>
          <select v-model="form.targetId" required>
            <option v-for="c in classes" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
        </div>
        <div v-if="form.targetType === 'GROUP'">
          <label>Grupp</label>
          <select v-model="form.targetId" required>
            <option v-for="g in groups" :key="g.id" :value="g.id">{{ g.name }}</option>
          </select>
        </div>
      </div>
      <div><button>Publicera</button></div>
    </form>
  </section>

  <section class="card">
    <p v-if="items.length === 0" class="muted">Ingen information ännu.</p>
    <article v-for="a in items" :key="a.id" class="post">
      <div class="spread">
        <strong>{{ a.title }}</strong>
        <span class="pill">{{ targetLabel[a.targetType] }}{{ a.targetType !== 'ALL' ? `: ${a.targetName}` : '' }}</span>
      </div>
      <div class="muted">{{ a.authorName }} · {{ dateTime(a.createdAt) }}</div>
      <p>{{ a.content }}</p>
      <button v-if="canDelete(a)" class="link" @click="removeAnnouncement(a)">Ta bort</button>
    </article>
  </section>

  <section v-if="isStaff()" class="card">
    <h2>Föräldragrupper</h2>
    <p class="muted">T.ex. "Utflykt fredag" – används för att skicka information till utvalda föräldrar.</p>
    <article v-for="g in groups" :key="g.id" class="post">
      <div class="spread">
        <strong>{{ g.name }}</strong>
        <button class="link" @click="removeGroup(g)">Ta bort</button>
      </div>
      <div class="muted">{{ g.memberIds.map(parentName).join(', ') || 'Inga medlemmar' }}</div>
    </article>
    <form class="form" style="margin-top: 1rem" @submit.prevent="createGroup">
      <div class="form-row">
        <input v-model="groupForm.name" placeholder="Gruppnamn" required />
        <input v-model="groupForm.description" placeholder="Beskrivning" />
      </div>
      <div class="row">
        <label v-for="p in parents" :key="p.id" class="row" style="margin-right: 1rem">
          <input v-model="groupForm.memberIds" type="checkbox" :value="p.id" style="width: auto" />
          {{ p.firstName }} {{ p.lastName }}
        </label>
      </div>
      <div><button>Skapa grupp</button></div>
    </form>
  </section>
</template>
