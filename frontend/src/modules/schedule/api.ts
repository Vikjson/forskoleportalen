// Person B: anrop till schedule-service (via gatewayen)
import { del, get, post, put } from '../../api/http'
import type { Absence, AbsenceType, Attendance, Schedule, ScheduleEntry, TodayRow } from '../../types'

export const scheduleApi = {
  getWeek: (childId: number, week: string) => get<Schedule>(`/api/schedules/child/${childId}?week=${week}`),
  saveWeek: (childId: number, weekStart: string, entries: ScheduleEntry[]) =>
    put<Schedule>(`/api/schedules/child/${childId}`, { weekStart, entries }),

  today: () => get<TodayRow[]>('/api/attendance/today'),
  history: (childId: number) => get<Attendance[]>(`/api/attendance/child/${childId}`),
  checkIn: (childId: number) => post<Attendance>(`/api/attendance/${childId}/check-in`),
  checkOut: (childId: number) => post<Attendance>(`/api/attendance/${childId}/check-out`),

  /** Pågående/kommande frånvaro, eller den som berör en viss vecka. */
  absences: (childId: number, week?: string) =>
    get<Absence[]>(`/api/absences/child/${childId}${week ? `?week=${week}` : ''}`),
  reportAbsence: (childId: number, fromDate: string, toDate: string, type: AbsenceType, note: string | null) =>
    post<Absence>('/api/absences', { childId, fromDate, toDate, type, note }),
  deleteAbsence: (id: number) => del(`/api/absences/${id}`),
}
