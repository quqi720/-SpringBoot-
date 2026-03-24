import request from '@/utils/request'
import type { Info, InfoListParams, InfoListResponse } from '@/types/info'

/**
 * 获取信息列表
 */
export function getInfoList(params: InfoListParams): Promise<InfoListResponse> {
  return request({
    url: '/info/list',
    method: 'get',
    params
  })
}

/**
 * 获取信息详情
 */
export function getInfoDetail(id: number): Promise<Info> {
  return request({
    url: `/info/detail/${id}`,
    method: 'get'
  })
}

/**
 * 切换收藏状态
 */
export function toggleFavorite(id: number): Promise<void> {
  return request({
    url: `/info/${id}/favorite`,
    method: 'post'
  })
}

/**
 * 设置提醒
 */
export function setReminder(infoId: number, advanceDays: number, remindType: string): Promise<void> {
  return request({
    url: '/reminder/set',
    method: 'post',
    data: {
      infoId,
      advanceDays,
      remindType
    }
  })
}

/**
 * 取消提醒
 */
export function cancelReminder(reminderId: number): Promise<void> {
  return request({
    url: `/reminder/cancel/${reminderId}`,
    method: 'post'
  })
}

/**
 * 获取用户收藏列表
 */
export function getFavoriteList(params: { current: number; size: number }): Promise<InfoListResponse> {
  return request({
    url: '/info/favorites',
    method: 'get',
    params
  })
}

/**
 * 获取热门标签
 */
export function getHotTags(): Promise<Array<{ name: string; count: number }>> {
  return request({
    url: '/info/hot-tags',
    method: 'get'
  })
}

/**
 * 获取推荐信息
 */
export function getRecommendList(): Promise<Info[]> {
  return request({
    url: '/info/recommend-list',
    method: 'get'
  })
}

/**
 * 获取用户提醒列表
 */
export function getReminderList(): Promise<Array<{
  id: number
  infoId: number
  title: string
  remindTime: string
  infoTitle: string
  infoSource: string
  advanceDays: number
  remindType: string
  status: number
}>> {
  return request({
    url: '/reminder/list',
    method: 'get',
    params: {
      current: 1,
      size: 100 // 获取所有提醒，日历需要全部数据
    }
  }).then(response => {
    // 后端返回的是分页数据，我们需要提取records
    return response.records || []
  })
}
