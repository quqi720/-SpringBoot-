export interface User {
  id: number
  username: string
  nickname: string
  email: string
  phone?: string
  avatar?: string
  role: number  // 0: 普通用户, 1: 管理员
  status: number  // 0: 禁用, 1: 正常
  lastLoginTime?: string
  lastLoginIp?: string
  createdTime: string
  updatedTime: string
  deleted: number
}

export interface LoginResponse {
  code: number
  message: string
  data: {
    user: User
    token: string
  }
}
