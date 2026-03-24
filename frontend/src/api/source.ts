import request from '@/utils/request'
import type { InfoSource } from '@/types/source'

/**
 * 获取信息源列表
 */
export function getInfoSources(): Promise<InfoSource[]> {
  return request({
    url: '/source/list',
    method: 'get'
  })
}

/**
 * 订阅信息源
 */
export function subscribeSource(sourceId: number): Promise<void> {
  return request({
    url: `/source/${sourceId}/subscribe`,
    method: 'post'
  })
}

/**
 * 取消订阅信息源
 */
export function unsubscribeSource(sourceId: number): Promise<void> {
  return request({
    url: `/source/${sourceId}/unsubscribe`,
    method: 'post'
  })
}

/**
 * 获取用户订阅的信息源列表
 */
export function getUserSubscriptions(): Promise<InfoSource[]> {
  return request({
    url: '/source/subscriptions',
    method: 'get'
  })
}

/**
 * 获取热门信息源
 */
export function getHotSources(): Promise<InfoSource[]> {
  return request({
    url: '/source/hot',
    method: 'get'
  })
}