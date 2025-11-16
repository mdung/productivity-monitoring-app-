export interface MonitoringData {
  sessionId: number
  attentionScore: number
  faceDetected: boolean
  eyesDetected: boolean
  headPose: string
  frameData?: string
}

export interface DistractionEvent {
  id: number
  sessionId: number
  eventType: 'LOOKING_AWAY' | 'EYES_CLOSED' | 'MULTIPLE_FACES' | 'NO_FACE'
  timestamp: string
  durationSeconds?: number
  severity: 'LOW' | 'MEDIUM' | 'HIGH'
}

