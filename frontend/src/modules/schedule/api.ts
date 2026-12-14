// Person B: anrop till schedule-service (via gatewayen)
import {del, get, post, put} from '../../api/http'
import type {
    Absence,
    AbsenceType,
    Attendance,
    Schedule,
    ScheduleEntry,
    TodayRow,
} from '../../types'

interface SaveScheduleEntry {
    entryDate: string
    dropOffTime: string
    pickUpTime: string
    note: string | null
}

export const scheduleApi = {
    getWeek: (childId: number, week: string) =>
        get<Schedule>(`/api/schedules/child/${childId}?dayOfWeek=${week}`),

    saveWeek: (childId: number, weekStart: string, entries: SaveScheduleEntry[]) =>
        put<Schedule>(`/api/schedules/child/${childId}`, {weekStart, entries}),

    deleteSchedule: (scheduleId: number) => del(`/api/schedules/${scheduleId}`),

    today: () => get<TodayRow[]>('/api/attendance/today'),

    history: (childId: number) =>
        get<Attendance[]>(`/api/attendance/child/${childId}/history`),

    checkIn: (childId: number) =>
        post<Attendance>(`/api/attendance/${childId}/check-in`),

    checkOut: (childId: number) =>
        post<Attendance>(`/api/attendance/${childId}/check-out`),

    absences: (childId: number, week?: string) =>
        get<Absence[]>(`/api/absences/child/${childId}${week ? `?week=${week}` : ''}`),

    reportAbsence: (
        childId: number,
        fromDate: string,
        toDate: string,
        type: AbsenceType,
        note: string | null,
    ) => post<Absence>('/api/absences', {
        childId,
        fromDate,
        toDate,
        type,
        note
    }),

    deleteAbsence: (id: number) => del(`/api/absences/${id}`),
}
