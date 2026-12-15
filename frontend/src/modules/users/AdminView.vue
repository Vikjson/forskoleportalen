<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import type { Child, SchoolGroup, User } from '../../types'
import { userApi, type ChildForm, type NewGuardian, type NewStaff } from './api'

type Tab = 'children' | 'classes' | 'staff'
const tab = ref<Tab>('children')

const staff = ref<User[]>([])
const guardians = ref<User[]>([])
const classes = ref<SchoolGroup[]>([])
const children = ref<Child[]>([])
const error = ref('')
const message = ref('')

const teachers = computed(() => staff.value.filter((u: User) => u.role === 'TEACHER'))

async function load() {
  try {
    const [all, cls, kids] = await Promise.all([userApi.users(), userApi.classes(), userApi.children()])
    staff.value = all.filter((u) => u.role === 'ADMIN' || u.role === 'TEACHER')
    guardians.value = all.filter((u) => u.role === 'PARENT')
    classes.value = cls
    children.value = kids
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function run(action: () => Promise<unknown>, success: string): Promise<boolean> {
  error.value = ''
  message.value = ''
  try {
    await action()
    message.value = success
    await load()
    return true
  } catch (e) {
    error.value = (e as Error).message
    return false
  }
}

function remove(kind: 'user' | 'class' | 'child', id: number, name: string) {
  if (!confirm(`Ta bort ${name}?`)) return
  const action = kind === 'user' ? userApi.deleteUser : kind === 'class' ? userApi.deleteClass : userApi.deleteChild
  run(() => action(id), `${name} togs bort`)
}

function normalizePhone(phone?: string | null): string | null {
  const trimmed = phone?.trim()
  return trimmed ? trimmed : null
}

// ---------------- Barn ----------------
const emptyChild = (): ChildForm => ({
  firstName: '', lastName: '', dateOfBirth: null, notes: '', classId: null, parentIds: [], newParents: [],
})
const childForm = reactive<ChildForm>(emptyChild())
const editingId = ref<number | null>(null)
const guardianFilter = ref('')

const filteredGuardians = computed(() => {
  const q = guardianFilter.value.toLowerCase()
  return guardians.value.filter(
    (g) => !q || `${g.firstName} ${g.lastName} ${g.email}`.toLowerCase().includes(q) || childForm.parentIds.includes(g.id),
  )
})
const guardianCount = computed(() => childForm.parentIds.length + childForm.newParents.length)

function addNewGuardian() {
  const g: NewGuardian = { firstName: '', lastName: childForm.lastName, email: '', phone: '', password: '' }
  childForm.newParents.push(g)
}

function startEdit(c: Child) {
  editingId.value = c.id
  Object.assign(childForm, {
    firstName: c.firstName, lastName: c.lastName, dateOfBirth: c.dateOfBirth ?? null, notes: c.notes ?? '',
    classId: c.classId ?? null, parentIds: [...c.parentIds], newParents: [],
  })
  window.scrollTo({ top: document.getElementById('child-form')?.offsetTop ?? 0, behavior: 'smooth' })
}

function resetChildForm() {
  editingId.value = null
  Object.assign(childForm, emptyChild())
}

async function saveChild() {
  if (guardianCount.value === 0) {
    error.value = 'Barnet måste ha minst en vårdnadshavare'
    return
  }
  const data: ChildForm = {
    ...childForm,
    dateOfBirth: childForm.dateOfBirth || null,
    newParents: childForm.newParents.map((g) => ({
      ...g,
      phone: normalizePhone(g.phone),
    })),
  }
  const name = childForm.firstName
  const ok = editingId.value
    ? await run(() => userApi.updateChild(editingId.value!, data), `${name} uppdaterades`)
    : await run(() => userApi.createChild(data), `${name} registrerades`)
  if (ok) resetChildForm()
}

// ---------------- Avdelningar ----------------
const newClass = reactive({ name: '', description: '' })
const teacherToAdd = reactive<Record<number, number>>({})

const createClass = () =>
  run(async () => {
    await userApi.createClass(newClass.name, newClass.description)
    Object.assign(newClass, { name: '', description: '' })
  }, 'Avdelningen skapades')

function availableTeachers(c: SchoolGroup) {
  return teachers.value.filter((t) => !c.teachers.some((ct) => ct.id === t.id))
}

async function addTeacher(c: SchoolGroup) {
  const teacherId = teacherToAdd[c.id]
  if (!teacherId) return
  await run(() => userApi.addTeacher(c.id, teacherId), `Läraren lades till på ${c.name}`)
  delete teacherToAdd[c.id]
}

function removeTeacher(c: SchoolGroup, teacherId: number, name: string) {
  run(() => userApi.removeTeacher(c.id, teacherId), `${name} togs bort från ${c.name}`)
}

// ---------------- Personal ----------------
const newStaff = reactive<NewStaff>({ email: '', password: '', firstName: '', lastName: '', phone: '', role: 'TEACHER' })
const createStaff = () =>
  run(async () => {
    await userApi.createStaff({
      ...newStaff,
      phone: normalizePhone(newStaff.phone),
    })
    Object.assign(newStaff, { email: '', password: '', firstName: '', lastName: '', phone: '', role: 'TEACHER' })
  }, 'Personalen skapades')

function switchTab(t: Tab) {
  tab.value = t
  error.value = ''
  message.value = ''
}


onMounted(load)
</script>

<template>
  <h1>Administration</h1>

  <div class="tabs">
    <button :class="{ active: tab === 'children' }" @click="switchTab('children')">Barn & vårdnadshavare</button>
    <button :class="{ active: tab === 'classes' }" @click="switchTab('classes')">Avdelningar & lärare</button>
    <button :class="{ active: tab === 'staff' }" @click="switchTab('staff')">Personal</button>
  </div>

  <div v-if="error" class="error">{{ error }}</div>
  <div v-if="message" class="success">{{ message }}</div>

  <!-- ================= BARN ================= -->
  <template v-if="tab === 'children'">
    <section class="card">
      <h2>Barn</h2>
      <table>
        <thead><tr><th>Namn</th><th>Avdelning</th><th>Vårdnadshavare</th><th></th></tr></thead>
        <tbody>
          <tr v-for="c in children" :key="c.id">
            <td><RouterLink :to="`/children/${c.id}`">{{ c.firstName }} {{ c.lastName }}</RouterLink></td>
            <td>{{ c.className ?? '–' }}</td>
            <td>{{ c.guardians.map((g) => g.name).join(', ') || '–' }}</td>
            <td class="row">
              <button class="link" @click="startEdit(c)">Redigera</button>
              <button class="link" @click="remove('child', c.id, c.firstName)">Ta bort</button>
            </td>
          </tr>
        </tbody>
      </table>
    </section>

    <section id="child-form" class="card">
      <h2>{{ editingId ? `Redigera ${childForm.firstName}` : 'Registrera barn' }}</h2>
      <form class="form" @submit.prevent="saveChild">
        <div class="form-row">
          <div><label>Förnamn</label><input v-model="childForm.firstName" required /></div>
          <div><label>Efternamn</label><input v-model="childForm.lastName" required /></div>
          <div><label>Födelsedatum</label><input v-model="childForm.dateOfBirth" type="date" /></div>
          <div>
            <label>Avdelning</label>
            <select v-model="childForm.classId" required>
              <option :value="null" disabled>Välj avdelning</option>
              <option v-for="c in classes" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
        </div>
        <div><label>Viktigt att veta (t.ex. allergier)</label><input v-model="childForm.notes" /></div>

        <fieldset>
          <legend>Vårdnadshavare ({{ guardianCount }}) – minst en krävs</legend>

          <p class="hint">Finns vårdnadshavaren redan, t.ex. förälder till ett syskon? Bocka i här:</p>
          <input v-if="guardians.length > 6" v-model="guardianFilter" placeholder="Sök vårdnadshavare…" style="margin: .5rem 0" />
          <div class="checklist" style="margin: .5rem 0 1rem">
            <label v-for="g in filteredGuardians" :key="g.id">
              <input v-model="childForm.parentIds" type="checkbox" :value="g.id" />
              {{ g.firstName }} {{ g.lastName }} <span class="muted">({{ g.email }})</span>
            </label>
            <span v-if="guardians.length === 0" class="muted">Inga vårdnadshavare finns ännu.</span>
          </div>

          <div v-for="(g, i) in childForm.newParents" :key="i" class="new-guardian">
            <div class="spread">
              <strong>Ny vårdnadshavare {{ i + 1 }}</strong>
              <button type="button" class="link" @click="childForm.newParents.splice(i, 1)">Ta bort</button>
            </div>
            <div class="form-row">
              <input v-model="g.firstName" placeholder="Förnamn" required />
              <input v-model="g.lastName" placeholder="Efternamn" required />
              <input v-model="g.email" type="email" placeholder="E-post (inloggning)" required />
              <input v-model="g.phone" placeholder="Telefon" />
              <input v-model="g.password" type="password" placeholder="Tillfälligt lösenord (minst 8 tecken)" minlength="8" required />
            </div>
          </div>
          <button type="button" class="secondary" @click="addNewGuardian">+ Skapa ny vårdnadshavare</button>
        </fieldset>

        <div class="row">
          <button>{{ editingId ? 'Spara ändringar' : 'Registrera barn' }}</button>
          <button v-if="editingId" type="button" class="secondary" @click="resetChildForm">Avbryt</button>
        </div>
      </form>
    </section>
  </template>

  <!-- ================= AVDELNINGAR ================= -->
  <template v-if="tab === 'classes'">
    <section class="card">
      <h2>Avdelningar</h2>
      <table>
        <thead><tr><th>Avdelning</th><th>Lärare</th><th>Lägg till lärare</th><th></th></tr></thead>
        <tbody>
          <tr v-for="c in classes" :key="c.id">
            <td><strong>{{ c.name }}</strong><div class="muted">{{ c.description }}</div></td>
            <td>
              <span v-for="t in c.teachers" :key="t.id" class="pill teacher">
                {{ t.name }}
                <button class="link remove" :aria-label="`Ta bort ${t.name}`" @click="removeTeacher(c, t.id, t.name)">×</button>
              </span>
              <span v-if="c.teachers.length === 0" class="muted">Ingen lärare</span>
            </td>
            <td>
              <div class="row" style="flex-wrap: nowrap">
                <select v-model.number="teacherToAdd[c.id]">
                  <option :value="undefined" disabled>Välj lärare</option>
                  <option v-for="t in availableTeachers(c)" :key="t.id" :value="t.id">{{ t.firstName }} {{ t.lastName }}</option>
                </select>
                <button :disabled="!teacherToAdd[c.id]" @click="addTeacher(c)">Lägg till</button>
              </div>
            </td>
            <td><button class="link" @click="remove('class', c.id, c.name)">Ta bort</button></td>
          </tr>
        </tbody>
      </table>
    </section>
    <section class="card">
      <h2>Ny avdelning</h2>
      <form class="form-row" @submit.prevent="createClass">
        <input v-model="newClass.name" placeholder="Namn, t.ex. Blåbär" required />
        <input v-model="newClass.description" placeholder="Beskrivning, t.ex. Barn 1-3 år" />
        <button>Skapa avdelning</button>
      </form>
    </section>
  </template>

  <!-- ================= PERSONAL ================= -->
  <template v-if="tab === 'staff'">
    <section class="card">
      <h2>Personal</h2>
      <p class="hint">Vårdnadshavare skapas när ett barn registreras, under fliken Barn & vårdnadshavare.</p>
      <table>
        <thead><tr><th>Namn</th><th>E-post</th><th>Roll</th><th></th></tr></thead>
        <tbody>
          <tr v-for="u in staff" :key="u.id">
            <td>{{ u.firstName }} {{ u.lastName }}</td>
            <td>{{ u.email }}</td>
            <td>{{ u.role === 'ADMIN' ? 'Admin' : 'Lärare' }}</td>
            <td><button class="link" @click="remove('user', u.id, u.firstName)">Ta bort</button></td>
          </tr>
        </tbody>
      </table>
    </section>
    <section class="card">
      <h2>Lägg till personal</h2>
      <form class="form" @submit.prevent="createStaff">
        <div class="form-row">
          <input v-model="newStaff.firstName" placeholder="Förnamn" autocomplete="given-name" required />
          <input v-model="newStaff.lastName" placeholder="Efternamn" autocomplete="family-name" required />
          <input v-model="newStaff.email" type="email" placeholder="E-post" autocomplete="off" required />
          <input v-model="newStaff.phone" type="tel" placeholder="Telefon" autocomplete="tel" />
          <input v-model="newStaff.password" type="password" placeholder="Lösenord" autocomplete="new-password" required />
          <select v-model="newStaff.role">
            <option value="TEACHER">Lärare</option>
            <option value="ADMIN">Admin</option>
          </select>
        </div>
        <div><button>Lägg till personal</button></div>
      </form>
    </section>
  </template>
</template>

<style scoped>
.new-guardian { border-top: 1px dashed var(--border); padding: .75rem 0; display: grid; gap: .5rem; }
.pill.teacher { margin: 0 .3rem .3rem 0; }
.remove { margin-left: .3rem; text-decoration: none; font-weight: 700; color: var(--primary-dark); }
</style>
