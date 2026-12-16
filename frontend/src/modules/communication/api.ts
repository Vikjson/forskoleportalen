import { del, get, post, put, request } from '../../api/http'
import type { Announcement, AppNotification, BlogPost, Group, TargetType } from '../../types'

export interface NewAnnouncement {
  title: string
  content: string
  targetType: TargetType
  targetId: number | null
  targetName: string | null
}

export const commApi = {
  announcements: () => get<Announcement[]>('/api/announcements'),
  createAnnouncement: (data: NewAnnouncement) => post<Announcement>('/api/announcements', data),
  deleteAnnouncement: (id: number) => del(`/api/announcements/${id}`),

  groups: () => get<Group[]>('/api/groups'),
  createGroup: (name: string, description: string, memberIds: number[]) =>
    post<Group>('/api/groups', { name, description, memberIds }),
  deleteGroup: (id: number) => del(`/api/groups/${id}`),

  blog: (childId: number) => get<BlogPost[]>(`/api/blog/child/${childId}`),
  createBlogPost: (childId: number, title: string, content: string, imageUrl: string | null) =>
    post<BlogPost>('/api/blog', { childId, title, content, imageUrl }),
  deleteBlogPost: (id: number) => del(`/api/blog/${id}`),

    uploadBlogImage: (childId: number, file: File) => {
        const body = new FormData()
        body.append('childId', String(childId))
        body.append('file', file)
        return request<{ url: string }>('/api/blog/images', { method: 'POST', body })
    },

  notifications: () => get<AppNotification[]>('/api/notifications'),
  unreadCount: () => get<{ count: number }>('/api/notifications/unread-count'),
  markRead: (id: number) => put<AppNotification>(`/api/notifications/${id}/read`),
  markAllRead: () => put<void>('/api/notifications/read-all'),
}
