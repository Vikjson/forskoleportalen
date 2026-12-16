import {auth, setUser} from '../auth'

/**
 * Gemensam fetch-funktion. Alla anrop går till /api/... (API Gateway) på samma adress
 * som sidan, så webbläsaren skickar automatiskt med sessionscookien.
 */
export async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
    const headers = new Headers(options.headers)
    if (options.body && !(options.body instanceof FormData)) headers.set('Content-Type', 'application/json')

    const res = await fetch(path, {...options, headers, credentials: 'same-origin'})

    // Sessionen har gått ut -> tillbaka till inloggningen
    if (res.status === 401 && auth.user) {
        setUser(null)
        window.location.href = '/login'
    }
    if (!res.ok) {
        throw new Error(await errorMessage(res, path))
    }
    const text = await res.text()
    return (text ? JSON.parse(text) : undefined) as T
}

async function errorMessage(res: Response, path: string): Promise<string> {
    let body: Record<string, unknown> | null = null
    try {
        body = await res.json()
    } catch {
        /* tomt svar */
    }
    if (body) {
        console.error(`[API Error] ${path} (${res.status})`, {
            title: body.title,
            detail: body.detail,
            message: body.message,
            body,
        })
    } else {
        console.error(`[API Error] ${path} (${res.status})`)
    }

    const title = typeof body?.title === 'string' ? body.title : ''
    const detail = typeof body?.detail === 'string' ? body.detail : ''
    if (title || detail) {
        return [title, detail].filter(Boolean).join(': ')
    }

    if (typeof body?.message === 'string' && body.message) return body.message
    if (res.status === 400) return 'Någon information är inkorrekt. ' +
        'Kontrollera felstavningar, obligatoriska värden och dupliceringar.'
    if (res.status === 401) return 'Du är inte inloggad'
    if (res.status === 403) return 'Du saknar behörighet'
    if (res.status === 404) return 'Hittades inte'
    if (res.status === 409) return 'Det går inte att utföra operationen. Något är troligtvis beroende av det du försöker ändra på.'
    if (res.status >= 500) return 'Tjänsten svarar inte just nu'
    return `Fel (${res.status})`
}

export const get = <T>(path: string) => request<T>(path)
export const post = <T>(path: string, body?: unknown) =>
    request<T>(path, {method: 'POST', body: body === undefined ? undefined : JSON.stringify(body)})
export const put = <T>(path: string, body?: unknown) =>
    request<T>(path, {method: 'PUT', body: body === undefined ? undefined : JSON.stringify(body)})
export const del = (path: string) => request<void>(path, {method: 'DELETE'})