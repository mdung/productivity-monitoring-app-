import api from './api'
import { MonitoringData } from '../types/monitoring'

export const monitoringService = {
  sendMonitoringData: async (data: MonitoringData) => {
    const response = await api.post('/monitoring/data', data)
    return response.data
  },

  finalizeSession: async (sessionId: number) => {
    const response = await api.post(`/monitoring/sessions/${sessionId}/finalize`)
    return response.data
  },
}

