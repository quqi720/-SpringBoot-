import request from '@/utils/request'
import type { User } from '@/types/user'

export interface LoginResponse {
  token: string
  user: User
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  nickname?: string
  email?: string
  phone?: string
}

// 登录
export const login = (data: LoginRequest): Promise<LoginResponse> => {
  return request.post('/auth/login', data)
}

// 注册
export const register = (data: RegisterRequest): Promise<User> => {
  return request.post('/auth/register', data)
}

// 登出
export const logout = (): Promise<void> => {
  return request.post('/auth/logout')
}

// 获取当前用户信息
export const getCurrentUser = (): Promise<User> => {
  return request.get('/auth/current')
}

// 修改密码
export const changePassword = (oldPassword: string, newPassword: string): Promise<void> => {
  return request.post('/auth/change-password', { oldPassword, newPassword })
}

// 更新用户信息
export const updateProfile = (data: {
  nickname?: string
  avatar?: string
  email?: string
  phone?: string
}): Promise<User> => {
  return request.post('/auth/update-profile', data)
}
