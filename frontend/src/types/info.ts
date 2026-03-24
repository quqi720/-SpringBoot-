import type { InfoSource } from './source'

/**
 * 信息实体
 */
export interface Info {
  id: number
  title: string
  summary: string
  content: string
  url: string
  sourceId: number
  source?: InfoSource
  category: string
  tags: string[]
  publishTime: string
  deadline?: string
  viewCount: number
  favoriteCount: number
  isFavorited: boolean
  hasReminder: boolean
  status: number
  createdTime: string
  updatedTime: string
}

/**
 * 信息列表查询参数
 */
export interface InfoListParams {
  current: number
  size: number
  sourceId?: number
  category?: string
  tag?: string
  keyword?: string
  startTime?: string
  endTime?: string
}

/**
 * 信息列表响应
 */
export interface InfoListResponse {
  records: Info[]
  total: number
  size: number
  current: number
  pages: number
}

/**
 * 信息详情响应
 */
export interface InfoDetailResponse {
  info: Info
  relatedInfos: Info[]
  sourceInfo: InfoSource
}

/**
 * 热门标签
 */
export interface HotTag {
  name: string
  count: number
  type: string
}

/**
 * 推荐信息
 */
export interface RecommendInfo {
  id: number
  title: string
  summary: string
  source?: InfoSource
  publishTime: string
  viewCount: number
}