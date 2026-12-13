<script setup lang="ts">
// Person C: personliga blogginlägg om ett enskilt barn
import { reactive, ref, watch } from 'vue'
import type { BlogPost } from '../../types'
import { commApi } from './api'
import { auth, hasRole, isStaff } from '../../auth'
import { dateTime } from '../../utils'

const props = defineProps<{ childId: number; childName: string }>()
const posts = ref<BlogPost[]>([])
const error = ref('')
const form = reactive({ title: '', content: '', imageUrl: '' })

async function load() {
  try {
    posts.value = await commApi.blog(props.childId)
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function publish() {
  error.value = ''
  try {
    await commApi.createBlogPost(props.childId, form.title, form.content, form.imageUrl || null)
    Object.assign(form, { title: '', content: '', imageUrl: '' })
    await load()
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function remove(p: BlogPost) {
  if (!confirm(`Ta bort "${p.title}"?`)) return
  await commApi.deleteBlogPost(p.id)
  await load()
}

watch(() => props.childId, load, { immediate: true })
</script>

<template>
  <section class="card">
    <h2>{{ childName }}s blogg</h2>
    <div v-if="error" class="error">{{ error }}</div>

    <form v-if="isStaff()" class="form" style="margin-bottom: 1rem" @submit.prevent="publish">
      <input v-model="form.title" placeholder="Rubrik, t.ex. Dagens pyssel" required />
      <textarea v-model="form.content" :placeholder="`Berätta om ${childName}s dag…`" required />
      <input v-model="form.imageUrl" placeholder="Bildlänk (valfritt)" />
      <div><button>Publicera inlägg</button></div>
    </form>

    <p v-if="posts.length === 0" class="muted">Inga inlägg ännu.</p>
    <article v-for="p in posts" :key="p.id" class="post">
      <strong>{{ p.title }}</strong>
      <div class="muted">{{ p.authorName }} · {{ dateTime(p.createdAt) }}</div>
      <p>{{ p.content }}</p>
      <img v-if="p.imageUrl" :src="p.imageUrl" alt="" class="blog-img" />
      <button v-if="hasRole('ADMIN') || p.authorId === auth.user?.id" class="link" @click="remove(p)">Ta bort</button>
    </article>
  </section>
</template>

<style scoped>
.blog-img { max-width: 100%; max-height: 320px; border-radius: 8px; display: block; margin: .5rem 0; }
</style>
