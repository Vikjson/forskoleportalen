import { reactive } from 'vue'
import type { Role, User } from './types'

/**
 * Inloggningsstatus i frontend.
 * Själva inloggningen är en HttpOnly-sessionscookie som webbläsaren skickar automatiskt -
 * JavaScript kan inte läsa den, och här sparas ingen token.
 * Vid start frågar vi /api/users/me om sessionen fortfarande gäller.
 * Backend kontrollerar ALLTID behörighet själv - rollerna här styr bara vad som visas.
 */
export const auth = reactive({
  user: null as User | null,
  checked: false,
})

let pending: Promise<void> | null = null

/** Körs en gång vid start (från routern): finns det en giltig session? */
export function initAuth(): Promise<void> {
  if (!pending) {
    pending = fetch('/api/users/me')
      .then(async (res) => {
        auth.user = res.ok ? ((await res.json()) as User) : null
      })
      .catch(() => {
        auth.user = null
      })
      .finally(() => {
        auth.checked = true
      })
  }
  return pending
}

export function setUser(user: User | null) {
  auth.user = user
}

export async function logout() {
  try {
    await fetch('/api/auth/logout', { method: 'POST' }) //TODO add session cookie header
  } finally {
    auth.user = null
  }
}

export function hasRole(...roles: Role[]): boolean {
  return !!auth.user && auth.user.roles.some((r) => roles.includes(r))
}

export const isStaff = () => hasRole('TEACHER', 'ADMIN')
