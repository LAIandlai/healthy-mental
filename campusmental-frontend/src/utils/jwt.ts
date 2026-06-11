export interface JwtPayload {
  userId?: number
  studentId?: string
  role?: string
  [key: string]: unknown
}

export function parseJwt(token: string): JwtPayload | null {
  try {
    const payload = token.split('.')[1]
    if (!payload) {
      return null
    }
    const base64 = payload.replace(/-/g, '+').replace(/_/g, '/')
    const decoded = decodeURIComponent(
      atob(base64)
        .split('')
        .map((char) => `%${`00${char.charCodeAt(0).toString(16)}`.slice(-2)}`)
        .join('')
    )
    return JSON.parse(decoded) as JwtPayload
  } catch (error) {
    console.error('JWT parse failed', error)
    return null
  }
}
