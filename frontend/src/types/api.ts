export interface ApiError {
  error: string
  message?: string
}

export interface DailyStats {
  totalSessions: number
  totalDuration: number
  averageAttentionScore: number
  totalDistractions: number
}

export interface WeeklyStats {
  totalSessions: number
  totalDuration: number
  averageAttentionScore: number
  distractionBreakdown: Record<string, number>
}

