// 菜品列表
export type Login = {
  id: number
  openid: string
  token: string
  role?: 'USER' | 'RIDER'
  name?: string
  phone?: string
  riderName?: string
  riderPhone?: string
}
