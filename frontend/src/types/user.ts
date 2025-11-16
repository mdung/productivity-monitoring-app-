export interface User {
  id: number
  username: string
  email: string
  role: 'USER' | 'ADMIN' | 'MANAGER'
}

export interface AuthResponse {
  token: string
  type: string
  id: number
  username: string
  email: string
}

