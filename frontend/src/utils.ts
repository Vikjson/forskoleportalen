// Små hjälpfunktioner för datum och tid (lokal tid, inte UTC).

const pad = (n: number) => String(n).padStart(2, '0')

export function toIsoDate(d: Date): string {
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

export function parseIsoDate(s: string): Date {
  const [y, m, d] = s.split('-').map(Number)
  return new Date(y, m - 1, d)
}

export function mondayOf(d: Date): string {
  const copy = new Date(d.getFullYear(), d.getMonth(), d.getDate())
  const day = (copy.getDay() + 6) % 7 // måndag = 0
  copy.setDate(copy.getDate() - day)
  return toIsoDate(copy)
}

export function addDays(isoDate: string, days: number): string {
  const d = parseIsoDate(isoDate)
  d.setDate(d.getDate() + days)
  return toIsoDate(d)
}

export function weekdayName(isoDate: string): string {
  return parseIsoDate(isoDate).toLocaleDateString('sv-SE', { weekday: 'long', day: 'numeric', month: 'short' })
}

/** "2026-11-30T07:45:12" -> "07:45" */
export function time(value: string | null | undefined): string {
  if (!value) return '–'
  const t = value.includes('T') ? value.split('T')[1] : value
  return t.slice(0, 5)
}

export function dateTime(value: string): string {
  return new Date(value).toLocaleString('sv-SE', { dateStyle: 'medium', timeStyle: 'short' })
}
