// Person A: anrop till user-service (via gatewayen)
import {del, get, post, put} from '../../api/http'
import type {Child, Role, SchoolClass, User} from '../../types'

export interface NewStaff {
    email: string
    password: string
    firstName: string
    lastName: string
    phone?: string
    role: Extract<Role, 'ADMIN' | 'TEACHER'>
}

export interface NewGuardian {
    firstName: string
    lastName: string
    email: string
    phone?: string
    password: string
}

/** Barn + vårdnadshavare: befintliga (parentIds) och/eller nya (newParents). Minst en krävs. */
export interface ChildForm {
    firstName: string
    lastName: string
    dateOfBirth?: string | null
    notes?: string | null
    classId: number | null
    parentIds: number[]
    newParents: NewGuardian[]
}

export const userApi = {
    login: (email: string, password: string) => post<User>('/api/auth/login', {
        email,
        password
    }),
    me: () => get<User>('/api/users/me'),

    users: (role?: Role) => get<User[]>(role ? `/api/users?role=${role}` : '/api/users'),
    createStaff: (data: NewStaff) => post<User>('/api/users', data),
    deleteUser: (id: number) => del(`/api/users/${id}`),

    classes: () => get<SchoolClass[]>('/api/classes'),
    createClass: (name: string, description: string) => post<SchoolClass>('/api/classes', {
        name,
        description
    }),
    deleteClass: (id: number) => del(`/api/classes/${id}`),
    addTeacher: (classId: number, teacherId: number) =>
        post<SchoolClass>(`/api/classes/${classId}/teachers/${teacherId}`),
    removeTeacher: (classId: number, teacherId: number) =>
        del(`/api/classes/${classId}/teachers/${teacherId}`),

    children: () => get<Child[]>('/api/children'),
    child: (id: number) => get<Child>(`/api/children/${id}`),
    createChild: (data: ChildForm) => post<Child>('/api/children', data),
    updateChild: (id: number, data: ChildForm) => put<Child>(`/api/children/${id}`, data),
    deleteChild: (id: number) => del(`/api/children/${id}`),
}
