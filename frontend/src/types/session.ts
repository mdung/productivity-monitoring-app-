export interface Session {
  id: number
  userId: number
  startTime: string
  endTime?: string
  durationSeconds?: number
  averageAttentionScore?: number
  totalDistractions?: number
  status: 'ACTIVE' | 'COMPLETED' | 'PAUSED'
}

