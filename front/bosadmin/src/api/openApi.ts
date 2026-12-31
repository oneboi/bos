import request from './request'
import type { ApiResponse } from '@/types/api'

export interface OpenApiItem {
  fid?: number
  apiNo: string
  apiName: string
  apiPath: string
  apiMethod?: string
  apiDesc?: string
  apiResultExp?: string
  apiAuth?: boolean
  apiSign?: string
  apiSignedField?: string
  apiVerifyFields?: string
  apiAppIdField?: string
  apiTimestampField?: string
  apiBizContent?: string
  creator?: number
  createTime?: string
  lastEditor?: number
  lastEditTime?: string
  handlerType?: number
  handlerMark?: string
  enable?: boolean
  apiDataMake?: number
  apiEncipher?: string
  apiEncipherField?: string
  appEncipherField?: string
  appEncipherDatal?: string
  appEncipherHeader?: string
}

export interface OpenApiQuery {
  current?: number
  size?: number
  keyword?: string
  enable?: boolean
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export function getOpenApiPage(params: OpenApiQuery) {
  return request.get<never, ApiResponse<PageResult<OpenApiItem>>>('/bos/open-api/page', { params })
}

export function getOpenApi(fid: number) {
  return request.get<never, ApiResponse<OpenApiItem>>(`/bos/open-api/${fid}`)
}

export function createOpenApi(data: OpenApiItem) {
  return request.post<never, ApiResponse<OpenApiItem>>('/bos/open-api', data)
}

export function updateOpenApi(data: OpenApiItem) {
  return request.put<never, ApiResponse<OpenApiItem>>('/bos/open-api', data)
}

export function deleteOpenApi(fid: number) {
  return request.delete<never, ApiResponse<unknown>>(`/bos/open-api/${fid}`)
}
