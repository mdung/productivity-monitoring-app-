import api from './api'
import { Session } from '../types/session'

export const sessionService = {
  startSession: async (): Promise<Session> => {
    const response = await api.post<Session>('/sessions/start')
    return response.data
  },

  endSession: async (sessionId: number): Promise<Session> => {
    const response = await api.post<Session>(`/sessions/${sessionId}/end`)
    return response.data
  },

  getSessions: async (): Promise<Session[]> => {
    const response = await api.get<Session[]>('/sessions')
    return response.data
  },

  getActiveSession: async (): Promise<Session | null> => {
    try {
      const response = await api.get<Session>('/sessions/active')
      return response.data
    } catch (error: any) {
      if (error.response?.status === 404) {
        return null
      }
      throw error
    }
  },
}

