import { auth, setUser } from '../auth'

/**
 * Gemensam fetch-funktion. Alla anrop går till /api/... (API Gateway) på samma adress
 * som sidan, så webbläsaren skickar automatiskt med sessionscookien.
 */
export async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers)
  if (options.body) headers.set('Content-Type', 'application/json')

  const res = await fetch(path, { ...options, headers, credentials: 'same-origin' })

  // Sessionen har gått ut -> tillbaka till inloggningen
  if (res.status === 401 && auth.user) {
    setUser(null)
    window.location.href = '/login'
  }
  if (!res.ok) {
    throw new Error(await errorMessage(res))
  }
  const text = await res.text()
  return (text ? JSON.parse(text) : undefined) as T
}

async function errorMessage(res: Response): Promise<string> {
  try {
    const body = await res.json()
      if (body?.message) return body.message
      if (body?.detail) return body.detail
  } catch {
    /* tomt svar */
  }
  if (res.status === 401) return 'Du är inte inloggad'
  if (res.status === 403) return 'Du saknar behörighet'
  if (res.status === 404) return 'Hittades inte'
  if (res.status >= 500) return 'Tjänsten svarar inte just nu'
  return `Fel (${res.status})`
}

export const get = <T>(path: string) => request<T>(path)
export const post = <T>(path: string, body?: unknown) =>
  request<T>(path, { method: 'POST', body: body === undefined ? undefined : JSON.stringify(body) })
export const put = <T>(path: string, body?: unknown) =>
  request<T>(path, { method: 'PUT', body: body === undefined ? undefined : JSON.stringify(body) })
export const del = (path: string) => request<void>(path, { method: 'DELETE' })
