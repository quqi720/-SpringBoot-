/**
 * 信息源实体
 */
export interface InfoSource {
  id: number
  name: string
  url: string
  icon: string
  description: string
  category: string
  crawlInterval: number
  lastCrawlTime: string
  status: number
  isSubscribed: boolean
  subscriberCount: number
  createdTime: string
  updatedTime: string
}

/**
 * 信息源列表查询参数
 */
export interface SourceListParams {
  current: number
  size: number
  category?: string
  keyword?: string
  status?: number
}

/**
 * 信息源列表响应
 */
export interface SourceListResponse {
  records: InfoSource[]
  total: number
  size: number
  current: number
  pages: number
}

/**
 * 订阅信息源请求
 */
export interface SubscribeSourceRequest {
  sourceId: number
  notifyType: string
}

/**
 * 信息源统计信息
 */
export interface SourceStats {
  sourceId: number
  sourceName: string
  totalInfos: number
  todayInfos: number
  weekInfos: number
  monthInfos: number
  avgCrawlInterval: number
  successRate: number
}

/**
 * 热门信息源
 */
export interface HotSource {
  source: InfoSource
  infoCount: number
  subscriberCount: number
  lastCrawlTime: string
}