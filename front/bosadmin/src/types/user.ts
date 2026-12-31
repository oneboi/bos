export interface LoginParams {
  userName: string
  passWord: string
}

export interface LoginRequest {
  userName: string
  passWord: string
}

export interface UserInfo {
  id: number
  userName: string
  age?: number
  email?: string | null
  createTime?: string
}

export interface LoginResult {
  access_token: string
  user: UserInfo
}
