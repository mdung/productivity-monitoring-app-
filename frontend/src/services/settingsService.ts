import api from './api'

export interface Settings {
  id: number
  userId: number
  detectionSensitivity: number
  alertThreshold: number
  privacyMode: boolean
  notificationsEnabled: boolean
}

export const settingsService = {
  getSettings: async (): Promise<Settings> => {
    const response = await api.get<Settings>('/settings')
    return response.data
  },

  updateSettings: async (settings: Partial<Settings>): Promise<Settings> => {
    const response = await api.put<Settings>('/settings', settings)
    return response.data
  },
}

