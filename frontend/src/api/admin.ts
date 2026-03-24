import request from '@/utils/request'
import type { PageResult } from '@/types/common'
import type { User } from '@/types/user'
import type { Info } from '@/types/info'
import type { InfoSource } from '@/types/source'

// 系统统计
export function getSystemStats() {
  return request.get<{
    userCount: number
    todayNewUsers: number
    infoCount: number
    todayNewInfo: number
    sourceCount: number
    reminderCount: number
    pendingReminders: number
  }>('/admin/stats')
}

// 用户管理
export function getUserList(params: {
  current?: number
  size?: number
  keyword?: string
  role?: number
  status?: number
}) {
  return request.get<PageResult<User>>('/admin/users', { params })
}

export function getUserDetail(id: number) {
  return request.get<User>(`/admin/users/${id}`)
}

export function updateUser(id: number, data: Partial<User>) {
  return request.put<string>(`/admin/users/${id}`, data)
}

export function deleteUser(id: number) {
  return request.delete<string>(`/admin/users/${id}`)
}

// 信息管理
export function getInfoList(params: {
  current?: number
  size?: number
  sourceId?: number
  status?: number
  keyword?: string
}) {
  return request.get<PageResult<Info>>('/admin/info', { params })
}

export function updateInfo(id: number, data: Partial<Info>) {
  return request.put<string>(`/admin/info/${id}`, data)
}

export function deleteInfo(id: number) {
  return request.delete<string>(`/admin/info/${id}`)
}

// 数据源管理
export function getSourceList() {
  return request.get<InfoSource[]>('/admin/sources')
}

// 提醒管理
export function getReminderList(params: {
  current?: number
  size?: number
  status?: number
}) {
  return request.get<PageResult<any>>('/admin/reminders', { params })
}

// 爬虫管理
export function getCrawlLogList(params: {
  current?: number
  size?: number
}) {
  return request.get<PageResult<any>>('/admin/crawl-logs', { params })
}

export function executeCrawlTask(maxItems?: number) {
  return request.post<string>('/admin/crawl/execute', null, {
    params: { maxItems: maxItems || 0 }
  })
}

export function getCrawlConfig() {
  return request.get<{
    cron: string
    description: string
  }>('/admin/crawl/config')
}

export function updateCrawlConfig(data: { cron: string }) {
  return request.put<string>('/admin/crawl/config', data)
}

// 系统设置
export function getSystemSettings() {
  return request.get<Record<string, any>>('/admin/system/settings')
}

export function updateSystemSettings(data: Record<string, any>) {
  return request.put<string>('/admin/system/settings', data)
}