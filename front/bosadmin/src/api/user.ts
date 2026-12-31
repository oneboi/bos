import request from './request'
import type { ApiResponse } from '@/types/api'
import type { LoginRequest, LoginResult } from '@/types/user'

export function login(params: LoginRequest) {
  return request.post<never, ApiResponse<LoginResult>>('/sys/login', params)
}
