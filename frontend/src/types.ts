// Types matching backend DTOs

export type Role = 'ADMIN' | 'TEACHER' | 'PARENT'

// user-service
export interface User {
    id: number
    email: string
    firstName: string
    lastName: string
    phone?: string | null
    role: Role
}

export interface Person {
    id: number
    name: string
}

export interface SchoolGroup {
    id: number
    name: string
    description?: string | null
    teachers: Person[]
}

export interface Child {
    id: number
    firstName: string
    lastName: string
    dateOfBirth?: string | null
    notes?: string | null
    classId?: number | null
    className?: string | null
    guardians: Person[]
    teachers: Person[]
    parentIds: number[]
    teacherIds: number[]
}

// schedule-service

export interface ScheduleEntry {
    id?: number | null
    entryDate: string
    dropOffTime: string | null
    pickUpTime: string | null
    note?: string | null
}

export interface Schedule {
    id: number | null
    childId: number
    weekStartDate: string
    updatedAt: string | null
    entries: ScheduleEntry[]
}

export interface Attendance {
  id: number
  childId: number
  date: string
  checkedInAt: string | null
  checkedOutAt: string | null
}

export interface TodayRow {
  childId: number
  childName: string
  className: string | null
  plannedDropOff: string | null
  plannedPickUp: string | null
  checkedInAt: string | null
  checkedOutAt: string | null
  absence: AbsenceType | null
}

export type AbsenceType = 'SICK' | 'DAY_OFF'

export interface Absence {
  id: number
  childId: number
  fromDate: string
  toDate: string
  type: AbsenceType
  note: string | null
  reportedByName: string | null
  createdAt: string
}

// ----- communication-service (Person C) -----
export type TargetType = 'ALL' | 'SCHOOL_GROUP' | 'GROUP'

export interface Announcement {
  id: number
  title: string
  content: string
  targetType: TargetType
  targetId: number | null
  targetName: string | null
  authorId: number
  authorName: string
  createdAt: string
}

export interface Group {
  id: number
  name: string
  description: string | null
  memberIds: number[]
}

export interface BlogPost {
  id: number
  childId: number
  title: string
  content: string
  imageUrl: string | null
  authorId: number
  authorName: string
  createdAt: string
}

export interface AppNotification {
  id: number
  title: string
  message: string
  link: string | null
  read: boolean
  createdAt: string
}
