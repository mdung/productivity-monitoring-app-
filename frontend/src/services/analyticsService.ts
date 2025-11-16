import api from './api'
import { DailyStats, WeeklyStats } from '../types/api'

export const analyticsService = {
  getDailyStats: async (date?: string): Promise<DailyStats> => {
    const params = date ? { date } : {}
    const response = await api.get<DailyStats>('/analytics/daily', { params })
    return response.data
  },

  getWeeklyStats: async (startDate?: string): Promise<WeeklyStats> => {
    const params = startDate ? { startDate } : {}
    const response = await api.get<WeeklyStats>('/analytics/weekly', { params })
    return response.data
  },
}

