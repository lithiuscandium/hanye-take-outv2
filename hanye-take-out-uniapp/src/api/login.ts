import type { Login } from '@/types/login'
import { http } from '@/utils/http'
import { riderLoginAPI } from '@/api/rider'

/**
 * 用户登录
 */
export const loginAPI = (code: string) => {
  return http<Login>({
    method: 'POST',
    url: '/user/user/login',
    data: { code },
  })
}

/**
 * 统一登录入口
 */
export const roleLoginAPI = (params: { code: string, role: 'USER' | 'RIDER', riderId?: number, bindCode?: string }) => {
  if (params.role === 'RIDER') {
    return riderLoginAPI(params.code, Number(params.riderId), params.bindCode)
  }
  return loginAPI(params.code)
}

/**
 * H5 账号密码登录
 */
export const h5RoleLoginAPI = (params: { role: 'USER' | 'RIDER', phone: string, password: string }) => {
  return http<Login>({
    method: 'POST',
    url: '/h5/auth/login',
    data: params,
  })
}

/**
 * H5 账号注册
 */
export const h5RoleRegisterAPI = (params: { role: 'USER' | 'RIDER', name?: string, phone: string, password: string }) => {
  return http<Login>({
    method: 'POST',
    url: '/h5/auth/register',
    data: params,
  })
}
